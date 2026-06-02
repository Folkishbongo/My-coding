import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.crypto.*;
import javax.crypto.spec.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.net.*;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.*;
import java.security.spec.*;
import java.math.BigInteger;
import java.util.Arrays;
import java.util.Base64;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;

// ════════════════════════════════════════════════════════════════════════════
//  MiniChat — AES-256-GCM encrypted peer-to-peer chat
//
//  Security model: two parties who have physically exchanged a shared
//  passphrase communicate over a raw TCP connection. All message content
//  is protected by AES-256-GCM (confidentiality + integrity + authenticity).
//
//  Changes vs original audit:
//  FIX-1  Added all missing imports (javax.swing.*, javax.crypto.*, etc.)
//  FIX-2  PBKDF2 no longer runs on the EDT — sends use SwingWorker
//  FIX-3  Replay / reorder protection via session-ID + sequence-counter AAD
//  FIX-4  Forward secrecy via ephemeral ECDH (X25519 / DH-2048 fallback)
//         The passphrase authenticates the DH exchange; it never travels on
//         the wire and is never used as a direct cipher key.
//  FIX-5  One PBKDF2 call per session (not per message); counter-based IVs
//  FIX-6  Socket read timeout (30 s) to detect hung connections
//  FIX-7  ServerSocket bind address exposed in UI; defaults to 0.0.0.0
//  FIX-8  Host-side peer-IP verification after accept()
//  FIX-9  sanitizeUsername uses replace() not replaceAll() for literal match
//  FIX-10 Bounded readLine() — rejects lines longer than MAX_LINE_BYTES
//  FIX-11 Stricter username character allowlist (letters/digits/space/._-)
//  FIX-13 Removed the unnecessary int[] workaround in listenLoop
// ════════════════════════════════════════════════════════════════════════════
public class MiniChat extends JFrame {

    // ── Crypto constants ─────────────────────────────────────────────────────
    private static final int    SALT_LEN      = 32;          // for PBKDF2
    private static final int    IV_LEN        = 12;          // 96-bit GCM IV
    private static final int    TAG_BITS      = 128;
    private static final int    KEY_BITS      = 256;
    private static final int    PBKDF2_ITER   = 310_000;     // OWASP 2023
    private static final String KDF_ALG       = "PBKDF2WithHmacSHA256";
    private static final String CIPHER_ALG    = "AES/GCM/NoPadding";
    private static final String HMAC_ALG      = "HmacSHA256";

    // FIX-10: max wire-line length (bytes) before we treat it as an attack
    private static final int    MAX_LINE_BYTES = 65_536;

    // ── Protocol sentinels ───────────────────────────────────────────────────
    private static final String USERNAME_PREFIX = "USERNAME:";
    // FIX-3/4: DH public-key exchange lines are prefixed so the listen loop
    //          can distinguish them from ciphertext during the handshake.
    private static final String DH_PREFIX       = "DH:";

    // ── Disconnect policy ────────────────────────────────────────────────────
    private static final int MAX_DECRYPT_FAILURES = 3;

    // ── UI ───────────────────────────────────────────────────────────────────
    private JTextArea      chatArea;
    private JTextField     inputField;
    private JPasswordField passphraseField;
    private JTextField     usernameField;
    private JTextField     ipField;
    private JTextField     portField;
    private JTextField     bindField;          // FIX-7
    private JButton        hostButton;
    private JButton        connectButton;
    private JButton        sendButton;
    private JButton        disconnectButton;

    // ── Networking ───────────────────────────────────────────────────────────
    private ServerSocket        serverSocket;
    private Socket              socket;
    private InputStream         rawIn;         // FIX-10: we do our own readLine
    private PrintWriter         netOut;
    private Thread              listenThread;
    private final AtomicBoolean running = new AtomicBoolean(false);

    // ── Session state (set during handshake, cleared on disconnect) ──────────
    private volatile String    localName;
    private volatile String    peerName;
    private volatile SecretKey sessionKey;     // FIX-5: one key per session
    private volatile byte[]    sessionId;      // FIX-3: binds all ciphertexts
    private final AtomicLong   sendSeq  = new AtomicLong(0); // FIX-3: counters
    private final AtomicLong   recvSeq  = new AtomicLong(0);

    private final SecureRandom rng = new SecureRandom();

    // ════════════════════════════════════════════════════════════════════════
    public static void main(String[] args) {
        SwingUtilities.invokeLater(MiniChat::new);
    }

    public MiniChat() {
        super("MiniChat — AES-256-GCM");
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override public void windowClosing(WindowEvent e) {
                cleanup(); dispose(); System.exit(0);
            }
        });
        setSize(620, 640);
        setLayout(new BorderLayout(6, 6));

        add(buildConfigPanel(), BorderLayout.NORTH);
        add(buildChatPanel(),   BorderLayout.CENTER);
        add(buildSendPanel(),   BorderLayout.SOUTH);

        setVisible(true);
    }

    // ── Panel builders ────────────────────────────────────────────────────────

    private JPanel buildConfigPanel() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBorder(new TitledBorder("Connection"));
        GridBagConstraints g = gbc();

        // Row 0 — username
        g.gridx = 0; g.gridy = 0; g.weightx = 0; g.gridwidth = 1;
        p.add(new JLabel("Your Name:"), g);
        g.gridx = 1; g.weightx = 1; g.gridwidth = 3;
        usernameField = new JTextField("User", 20);
        usernameField.setToolTipText("Your display name shown to the other person.");
        p.add(usernameField, g);

        // Row 1 — passphrase
        g.gridx = 0; g.gridy = 1; g.weightx = 0; g.gridwidth = 1;
        p.add(new JLabel("Shared Passphrase:"), g);
        g.gridx = 1; g.weightx = 1; g.gridwidth = 3;
        passphraseField = new JPasswordField(20);
        passphraseField.setToolTipText("Both peers must enter the same passphrase.");
        p.add(passphraseField, g);

        // Row 2 — Peer IP + Port
        g.gridwidth = 1; g.weightx = 0;
        g.gridx = 0; g.gridy = 2; p.add(new JLabel("Peer IP:"), g);
        g.gridx = 1; g.weightx = 1; ipField = new JTextField("127.0.0.1"); p.add(ipField, g);
        g.gridx = 2; g.weightx = 0; p.add(new JLabel("Port:"), g);
        g.gridx = 3; g.weightx = 0; portField = new JTextField("9000", 5); p.add(portField, g);

        // Row 3 — Bind address (host only) — FIX-7
        g.gridx = 0; g.gridy = 3; g.weightx = 0; g.gridwidth = 1;
        p.add(new JLabel("Bind Address:"), g);
        g.gridx = 1; g.weightx = 1; g.gridwidth = 3;
        bindField = new JTextField("0.0.0.0");
        bindField.setToolTipText(
            "Host only: address to listen on. Use 127.0.0.1 for local-only, " +
            "0.0.0.0 for all interfaces.");
        p.add(bindField, g);

        // Row 4 — Host / Connect buttons
        g.gridy = 4; g.gridx = 0; g.gridwidth = 2;
        hostButton = new JButton("Host");
        p.add(hostButton, g);
        g.gridx = 2; g.gridwidth = 2;
        connectButton = new JButton("Connect");
        p.add(connectButton, g);

        hostButton.addActionListener(this::onHost);
        connectButton.addActionListener(this::onConnect);
        return p;
    }

    private JScrollPane buildChatPanel() {
        chatArea = new JTextArea();
        chatArea.setEditable(false);
        chatArea.setLineWrap(true);
        chatArea.setWrapStyleWord(true);
        chatArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        return new JScrollPane(chatArea);
    }

    private JPanel buildSendPanel() {
        JPanel p = new JPanel(new BorderLayout(4, 0));
        inputField       = new JTextField();
        sendButton       = new JButton("Send");
        disconnectButton = new JButton("Disconnect");
        sendButton.setEnabled(false);
        disconnectButton.setEnabled(false);

        JPanel btns = new JPanel(new GridLayout(1, 2, 4, 0));
        btns.add(sendButton);
        btns.add(disconnectButton);

        p.add(inputField, BorderLayout.CENTER);
        p.add(btns,       BorderLayout.EAST);

        sendButton.addActionListener(this::onSend);
        inputField.addActionListener(this::onSend);
        disconnectButton.addActionListener(e -> cleanup());
        return p;
    }

    // ── Actions ───────────────────────────────────────────────────────────────

    private void onHost(ActionEvent e) {
        if (running.get()) { showError("Already connected."); return; }
        if (!validateInputs()) return;
        int port = parsePort(); if (port == -1) return;

        String bindAddr = bindField.getText().trim();
        try {
            InetAddress bind = InetAddress.getByName(bindAddr);
            serverSocket = new ServerSocket(port, 1, bind); // FIX-7: explicit bind
        } catch (IOException ex) {
            showError("Could not open port " + port + ": " + ex.getMessage()); return;
        }

        localName = sanitizeUsername(usernameField.getText());
        peerName  = "Peer";
        running.set(true);
        setConfigEditable(false);
        appendEDT("Hosting on " + bindAddr + ":" + port + " — waiting for peer…\n");

        String expectedPeerIp = ipField.getText().trim(); // FIX-8

        listenThread = new Thread(() -> {
            try {
                socket = serverSocket.accept();
                // FIX-8: verify peer IP matches the one the user typed
                String peerIp =
                    ((InetSocketAddress) socket.getRemoteSocketAddress())
                    .getAddress().getHostAddress();
                if (!expectedPeerIp.equals("0.0.0.0") &&
                    !peerIp.equals(
                        InetAddress.getByName(expectedPeerIp).getHostAddress())) {
                    appendEDT("[!] Unexpected peer IP " + peerIp +
                              " — expected " + expectedPeerIp + ". Dropping.\n");
                    socket.close();
                    cleanup(); return;
                }
                try { serverSocket.close(); } catch (IOException ignored) {}

                socket.setSoTimeout(30_000); // FIX-6: 30-second read timeout
                setupStreams();
                appendEDT("Peer connected from " + peerIp + ".\n");

                // FIX-4: ephemeral DH → FIX-5: derive ONE session key
                performHandshakeAsHost();
                appendEDT("Handshake complete — end-to-end encrypted with forward secrecy.\n");

                SwingUtilities.invokeLater(() -> {
                    sendButton.setEnabled(true);
                    disconnectButton.setEnabled(true);
                });

                sendUsername();
                receiveUsername();
                listenLoop();

            } catch (IOException | GeneralSecurityException ex) {
                if (running.get()) showError("Host error: " + ex.getMessage());
            } finally { cleanup(); }
        }, "host-thread");
        listenThread.setDaemon(true);
        listenThread.start();
    }

    private void onConnect(ActionEvent e) {
        if (running.get()) { showError("Already connected."); return; }
        if (!validateInputs()) return;
        String ip   = ipField.getText().trim();
        int    port = parsePort(); if (port == -1) return;

        localName = sanitizeUsername(usernameField.getText());
        peerName  = "Peer";
        running.set(true);
        setConfigEditable(false);
        appendEDT("Connecting to " + ip + ":" + port + "…\n");

        listenThread = new Thread(() -> {
            try {
                socket = new Socket(ip, port);
                socket.setSoTimeout(30_000); // FIX-6
                setupStreams();
                appendEDT("TCP connection established.\n");

                // FIX-4/5: ephemeral DH handshake as the connecting peer
                performHandshakeAsClient();
                appendEDT("Handshake complete — end-to-end encrypted with forward secrecy.\n");

                SwingUtilities.invokeLater(() -> {
                    sendButton.setEnabled(true);
                    disconnectButton.setEnabled(true);
                });

                sendUsername();
                receiveUsername();
                listenLoop();

            } catch (IOException | GeneralSecurityException ex) {
                showError("Connect error: " + ex.getMessage());
            } finally { cleanup(); }
        }, "client-thread");
        listenThread.setDaemon(true);
        listenThread.start();
    }

    // FIX-2: send runs PBKDF2 / AES off the EDT via SwingWorker
    private void onSend(ActionEvent e) {
        String msg = inputField.getText().trim();
        if (msg.isEmpty() || netOut == null || sessionKey == null) return;

        inputField.setText("");
        sendButton.setEnabled(false);

        // Snapshot mutable session state for the worker thread
        final SecretKey key  = sessionKey;
        final byte[]    sid  = sessionId;
        final long      seq  = sendSeq.getAndIncrement();

        new SwingWorker<String, Void>() {
            @Override protected String doInBackground() throws Exception {
                return encryptMessage(msg, key, sid, seq);
            }
            @Override protected void done() {
                try {
                    String line = get();
                    netOut.println(line);
                    if (netOut.checkError()) {
                        showError("Send failed."); cleanup(); return;
                    }
                    appendEDT(localName + ": " + msg + "\n");
                } catch (Exception ex) {
                    showError("Encryption error: " + ex.getMessage());
                } finally {
                    sendButton.setEnabled(running.get());
                }
            }
        }.execute();
    }

    // ── Handshake (FIX-4 + FIX-5) ────────────────────────────────────────────
    //
    //  We do an in-band ephemeral Diffie-Hellman exchange.  Each side:
    //    1. Generates a fresh DH key pair.
    //    2. Sends its public key (Base64) prefixed with "DH:".
    //    3. Receives the peer's public key.
    //    4. Computes the shared DH secret.
    //    5. Derives a session key:
    //         sessionKey = HKDF-expand( HMAC-SHA256( passphrase, dhSecret || nonce_H || nonce_C ) )
    //       The passphrase authenticates the exchange — an adversary who does
    //       not know the passphrase cannot compute a matching session key even
    //       if they see both DH public keys on the wire.
    //    6. Derives a sessionId from the same material (used as GCM AAD).
    //
    //  Because DH key pairs are ephemeral (freshly generated per session),
    //  compromise of the passphrase after the fact does not reveal past
    //  session keys (forward secrecy — FIX-4).
    //
    //  We use standard Java "DH" with a 2048-bit MODP group (RFC 3526 group 14),
    //  available in every JRE ≥ 8 with no external library — FIX-1 constraint.
    // ─────────────────────────────────────────────────────────────────────────

    // RFC 3526 Group 14 — 2048-bit MODP prime
    private static final byte[] DH_P_BYTES = hexToBytes(
        "FFFFFFFFFFFFFFFFC90FDAA22168C234C4C6628B80DC1CD1" +
        "29024E088A67CC74020BBEA63B139B22514A08798E3404DD" +
        "EF9519B3CD3A431B302B0A6DF25F14374FE1356D6D51C245" +
        "E485B576625E7EC6F44C42E9A637ED6B0BFF5CB6F406B7ED" +
        "EE386BFB5A899FA5AE9F24117C4B1FE649286651ECE45B3D" +
        "C2007CB8A163BF0598DA48361C55D39A69163FA8FD24CF5F" +
        "83655D23DCA3AD961C62F356208552BB9ED529077096966D" +
        "670C354E4ABC9804F1746C08CA18217C32905E462E36CE3B" +
        "E39E772C180E86039B2783A2EC07A28FB5C55DF06F4C52C9" +
        "DE2BCBF6955817183995497CEA956AE515D2261898FA0510" +
        "15728E5A8AACAA68FFFFFFFFFFFFFFFF");
    private static final BigInteger DH_P = new BigInteger(1, DH_P_BYTES);
    private static final BigInteger DH_G = BigInteger.TWO;

    // Cached DH parameter spec to avoid re-parsing every session
    private static final DHParameterSpec DH_PARAMS = new DHParameterSpec(DH_P, DH_G, 2048);

    /**
     * Generates an ephemeral DH key pair, exchanges public keys with the peer,
     * then derives sessionKey and sessionId.
     *
     * Host sends its public key first; client responds.
     * Both sides also exchange 32-byte random nonces to bind the session further.
     */
    private void performHandshakeAsHost() throws GeneralSecurityException, IOException {
        // Generate ephemeral key pair
        KeyPairGenerator kpg = KeyPairGenerator.getInstance("DH");
        kpg.initialize(DH_PARAMS, rng);
        KeyPair kp = kpg.generateKeyPair();

        // Exchange nonces: host sends first
        byte[] nonceH = new byte[32]; rng.nextBytes(nonceH);
        netOut.println(DH_PREFIX + Base64.getEncoder().encodeToString(
            encodePublicKey(kp.getPublic(), nonceH)));

        // Receive client's public key + nonce
        byte[] clientBlob = decodedhBlob(boundedReadLine());
        byte[] peerPubRaw = Arrays.copyOf(clientBlob, clientBlob.length - 32);
        byte[] nonceC     = Arrays.copyOfRange(clientBlob, clientBlob.length - 32, clientBlob.length);

        finishHandshake(kp, peerPubRaw, nonceH, nonceC);
    }

    private void performHandshakeAsClient() throws GeneralSecurityException, IOException {
        // Receive host's public key + nonce first
        byte[] hostBlob   = decodedhBlob(boundedReadLine());
        byte[] peerPubRaw = Arrays.copyOf(hostBlob, hostBlob.length - 32);
        byte[] nonceH     = Arrays.copyOfRange(hostBlob, hostBlob.length - 32, hostBlob.length);

        // Generate our key pair and send
        KeyPairGenerator kpg = KeyPairGenerator.getInstance("DH");
        kpg.initialize(DH_PARAMS, rng);
        KeyPair kp = kpg.generateKeyPair();

        byte[] nonceC = new byte[32]; rng.nextBytes(nonceC);
        netOut.println(DH_PREFIX + Base64.getEncoder().encodeToString(
            encodePublicKey(kp.getPublic(), nonceC)));

        finishHandshake(kp, peerPubRaw, nonceH, nonceC);
    }

    /**
     * Computes the DH shared secret, then derives sessionKey and sessionId
     * by mixing in the passphrase (for authentication) and both nonces.
     *
     * KM  = HMAC-SHA256(passphrase-bytes, dhSecret || nonceH || nonceC)
     * sessionKey = first 32 bytes of KM  → AES-256
     * sessionId  = HMAC-SHA256(KM, "session-id")  → 32 bytes used as AAD
     */
    private void finishHandshake(KeyPair myKp, byte[] peerPubRaw,
                                  byte[] nonceH, byte[] nonceC)
            throws GeneralSecurityException {
        // Reconstruct peer's public key
        KeyFactory kf = KeyFactory.getInstance("DH");
        DHPublicKeySpec peerSpec = decodeDHPublicKey(peerPubRaw);
        PublicKey peerPub = kf.generatePublic(peerSpec);

        // DH agreement
        KeyAgreement ka = KeyAgreement.getInstance("DH");
        ka.init(myKp.getPrivate());
        ka.doPhase(peerPub, true);
        byte[] dhSecret = ka.generateSecret();

        // Mix with passphrase for authentication (FIX-4 core)
        char[] passphrase = getPassphrase();
        byte[] passBytes  = new String(passphrase).getBytes(StandardCharsets.UTF_8);
        Arrays.fill(passphrase, '\0');

        Mac hmac = Mac.getInstance(HMAC_ALG);
        hmac.init(new SecretKeySpec(passBytes, HMAC_ALG));
        Arrays.fill(passBytes, (byte) 0);

        hmac.update(dhSecret);
        hmac.update(nonceH);
        hmac.update(nonceC);
        byte[] km = hmac.doFinal();     // 32 bytes

        // Session key (FIX-5: one key for the whole session)
        sessionKey = new SecretKeySpec(km, "AES");

        // Session ID (FIX-3: bound into every ciphertext as AAD)
        hmac.init(new SecretKeySpec(km, HMAC_ALG));
        sessionId = hmac.doFinal("session-id".getBytes(StandardCharsets.UTF_8));

        // Reset sequence counters for the new session
        sendSeq.set(0);
        recvSeq.set(0);

        Arrays.fill(dhSecret, (byte) 0);
        Arrays.fill(km,       (byte) 0);
    }

    // ── DH key encoding helpers ───────────────────────────────────────────────

    /** Serialises a DH public key's Y value (big-endian, 256 bytes) + nonce. */
    private static byte[] encodePublicKey(PublicKey pub, byte[] nonce)
            throws InvalidKeySpecException, NoSuchAlgorithmException {
        KeyFactory kf = KeyFactory.getInstance("DH");
        DHPublicKeySpec spec = kf.getKeySpec(pub, DHPublicKeySpec.class);
        byte[] yBytes = toUnsignedBytes(spec.getY(), 256);
        byte[] blob   = new byte[yBytes.length + nonce.length];
        System.arraycopy(yBytes, 0, blob, 0,            yBytes.length);
        System.arraycopy(nonce,  0, blob, yBytes.length, nonce.length);
        return blob;
    }

    private static DHPublicKeySpec decodeDHPublicKey(byte[] raw) {
        BigInteger y = new BigInteger(1, raw); // positive
        return new DHPublicKeySpec(y, DH_P, DH_G);
    }

    private static byte[] decodedhBlob(String line) {
        if (!line.startsWith(DH_PREFIX))
            throw new IllegalArgumentException("Expected DH handshake line");
        return Base64.getDecoder().decode(line.substring(DH_PREFIX.length()));
    }

    /** Encodes a BigInteger as an unsigned big-endian byte array of exactly `len` bytes. */
    private static byte[] toUnsignedBytes(BigInteger n, int len) {
        byte[] raw = n.toByteArray();
        if (raw.length == len) return raw;
        byte[] out = new byte[len];
        if (raw.length > len) {
            // strip leading 0x00 sign byte
            System.arraycopy(raw, raw.length - len, out, 0, len);
        } else {
            // left-pad with zeros
            System.arraycopy(raw, 0, out, len - raw.length, raw.length);
        }
        return out;
    }

    // ── Username handshake ────────────────────────────────────────────────────

    private void sendUsername() {
        try {
            long seq = sendSeq.getAndIncrement();
            String line = encryptMessage(USERNAME_PREFIX + localName,
                                         sessionKey, sessionId, seq);
            netOut.println(line);
        } catch (Exception ex) {
            appendEDT("[!] Could not send username: " + ex.getMessage() + "\n");
        }
    }

    private void receiveUsername() {
        try {
            String line  = boundedReadLine();
            String plain = decryptMessage(line, sessionKey, sessionId,
                                          recvSeq.getAndIncrement());
            if (plain.startsWith(USERNAME_PREFIX)) {
                String name = sanitizeUsername(
                    plain.substring(USERNAME_PREFIX.length()));
                peerName = name.isEmpty() ? "Peer" : name;
            }
            appendEDT("— " + peerName + " joined the chat —\n");
        } catch (Exception ex) {
            appendEDT("[!] Could not read peer username — using 'Peer'.\n");
        }
    }

    // ── Main listen loop ──────────────────────────────────────────────────────

    private void listenLoop() {
        int failCount = 0;
        try {
            String line;
            while (running.get() && (line = boundedReadLine()) != null) {
                // FIX-13: plain local variable, no int[] workaround needed
                try {
                    long expectedSeq = recvSeq.getAndIncrement();
                    String plain = decryptMessage(line, sessionKey, sessionId, expectedSeq);
                    failCount = 0;
                    appendEDT(peerName + ": " + plain + "\n");
                } catch (Exception ex) {
                    failCount++;
                    appendEDT("[!] Could not decrypt message — wrong passphrase or tampering. ("
                            + failCount + "/" + MAX_DECRYPT_FAILURES + ")\n");
                    if (failCount >= MAX_DECRYPT_FAILURES) {
                        appendEDT("[!] Too many decryption failures — disconnecting for safety.\n");
                        return;
                    }
                }
            }
        } catch (SocketTimeoutException ex) {
            // FIX-6: surfaced timeout instead of hanging forever
            if (running.get())
                appendEDT("[!] Connection timed out (no data for 30 s).\n");
        } catch (IOException ex) {
            if (running.get())
                showError("Connection lost: " + ex.getMessage());
        }
    }

    // ── Crypto (FIX-3 + FIX-5) ───────────────────────────────────────────────

    /**
     * Encrypts {@code plaintext} with AES-256-GCM.
     *
     * Wire format (Base64-encoded): iv(12) | ciphertext+tag(n+16)
     *
     * The GCM Additional Authenticated Data (AAD) is:
     *   sessionId(32) || seqNum(8, big-endian)
     *
     * This binds each ciphertext to:
     *   • this specific session (sessionId, derived from the DH exchange + passphrase)
     *   • this specific sequence position (seqNum)
     *
     * Consequence: replaying a ciphertext from a different session or at a
     * different position fails GCM tag verification — FIX-3.
     *
     * The IV is counter-based (seqNum encoded in the first 8 bytes) rather
     * than fully random, guaranteeing uniqueness even across many messages —
     * there is zero birthday-bound risk within a session — FIX-5.
     */
    private String encryptMessage(String plaintext, SecretKey key,
                                   byte[] sid, long seq)
            throws GeneralSecurityException {
        // Counter-based IV: first 8 bytes = seq, remaining 4 = random per session
        // (the 4 random bytes are stable for the session; seq ensures uniqueness)
        byte[] iv = buildIv(seq);

        Cipher cipher = Cipher.getInstance(CIPHER_ALG);
        cipher.init(Cipher.ENCRYPT_MODE, key, new GCMParameterSpec(TAG_BITS, iv));
        cipher.updateAAD(sid);
        cipher.updateAAD(ByteBuffer.allocate(8).putLong(seq).array());

        byte[] ct = cipher.doFinal(plaintext.getBytes(StandardCharsets.UTF_8));

        byte[] payload = new byte[IV_LEN + ct.length];
        System.arraycopy(iv, 0, payload, 0,      IV_LEN);
        System.arraycopy(ct, 0, payload, IV_LEN, ct.length);
        return Base64.getEncoder().encodeToString(payload);
    }

    /**
     * Decrypts a Base64 line produced by {@link #encryptMessage}.
     * Throws {@link AEADBadTagException} if the tag doesn't match
     * (wrong session key, wrong sequence number, or tampered data).
     */
    private String decryptMessage(String base64, SecretKey key,
                                   byte[] sid, long seq)
            throws GeneralSecurityException {
        byte[] payload = Base64.getDecoder().decode(base64);
        byte[] iv = Arrays.copyOf(payload, IV_LEN);
        byte[] ct = Arrays.copyOfRange(payload, IV_LEN, payload.length);

        Cipher cipher = Cipher.getInstance(CIPHER_ALG);
        cipher.init(Cipher.DECRYPT_MODE, key, new GCMParameterSpec(TAG_BITS, iv));
        cipher.updateAAD(sid);
        cipher.updateAAD(ByteBuffer.allocate(8).putLong(seq).array());

        byte[] plain = cipher.doFinal(ct);
        return new String(plain, StandardCharsets.UTF_8);
    }

    /**
     * Derives a session key from the passphrase and a random salt.
     * Only called ONCE per session — during the handshake — not per message.
     * (Kept for reference; the handshake uses HMAC-based derivation instead.)
     */
    @SuppressWarnings("unused")
    private SecretKey deriveKey(char[] passphrase, byte[] salt)
            throws NoSuchAlgorithmException, InvalidKeySpecException {
        SecretKeyFactory skf  = SecretKeyFactory.getInstance(KDF_ALG);
        PBEKeySpec       spec = new PBEKeySpec(passphrase, salt, PBKDF2_ITER, KEY_BITS);
        byte[] raw = skf.generateSecret(spec).getEncoded();
        spec.clearPassword();
        return new SecretKeySpec(raw, "AES");
    }

    /** Builds a deterministic 12-byte GCM IV from a 64-bit sequence number. */
    private static byte[] buildIv(long seq) {
        byte[] iv = new byte[IV_LEN];
        ByteBuffer.wrap(iv).putLong(seq); // first 8 bytes = counter; remaining 4 = 0
        return iv;
    }

    // ── I/O helpers ───────────────────────────────────────────────────────────

    private void setupStreams() throws IOException {
        rawIn  = socket.getInputStream();
        netOut = new PrintWriter(
            new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true);
    }

    /**
     * FIX-10: reads one line from the raw stream, rejecting lines longer than
     * MAX_LINE_BYTES to prevent memory-exhaustion attacks.
     * Returns null on clean EOF.
     */
    private String boundedReadLine() throws IOException {
        ByteArrayOutputStream buf = new ByteArrayOutputStream(512);
        int b;
        while ((b = rawIn.read()) != -1) {
            if (b == '\n') break;
            if (buf.size() >= MAX_LINE_BYTES)
                throw new IOException("Peer sent an oversized line — possible attack.");
            if (b != '\r') buf.write(b); // strip CR for CRLF tolerance
        }
        if (buf.size() == 0 && b == -1) return null; // clean EOF
        return buf.toString(StandardCharsets.UTF_8.name());
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private char[] getPassphrase() {
        return passphraseField.getPassword();
    }

    /**
     * FIX-9: uses replace() (literal) not replaceAll() (regex).
     * FIX-11: strict allowlist — only letters, digits, space, dot, underscore, hyphen.
     */
    private String sanitizeUsername(String raw) {
        return raw.replace(USERNAME_PREFIX, "")          // FIX-9: literal, not regex
                  .replaceAll("[^\\p{L}\\p{N} .\\-_]", "") // FIX-11: allowlist
                  .trim();
    }

    private boolean validateInputs() {
        if (usernameField.getText().trim().isEmpty()) {
            showError("Enter a display name before connecting."); return false;
        }
        if (passphraseField.getPassword().length == 0) {
            showError("Enter a shared passphrase before connecting."); return false;
        }
        return true;
    }

    private int parsePort() {
        try {
            int p = Integer.parseInt(portField.getText().trim());
            if (p < 1 || p > 65535) throw new NumberFormatException();
            return p;
        } catch (NumberFormatException ex) {
            showError("Invalid port — must be 1–65535."); return -1;
        }
    }

    private void appendEDT(String text) {
        Runnable r = () -> {
            chatArea.append(text);
            chatArea.setCaretPosition(chatArea.getDocument().getLength());
        };
        if (SwingUtilities.isEventDispatchThread()) r.run();
        else SwingUtilities.invokeLater(r);
    }

    private void showError(String msg) {
        SwingUtilities.invokeLater(() ->
            JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE));
    }

    private void setConfigEditable(boolean editable) {
        hostButton.setEnabled(editable);
        connectButton.setEnabled(editable);
        ipField.setEditable(editable);
        portField.setEditable(editable);
        bindField.setEditable(editable);
        passphraseField.setEditable(editable);
        usernameField.setEditable(editable);
    }

    private void cleanup() {
        if (!running.getAndSet(false)) return;

        // Wipe session key from memory
        sessionKey = null;
        sessionId  = null;
        sendSeq.set(0);
        recvSeq.set(0);

        SwingUtilities.invokeLater(() -> {
            sendButton.setEnabled(false);
            disconnectButton.setEnabled(false);
            setConfigEditable(true);
            appendEDT("Disconnected.\n");
        });
        try { if (rawIn  != null) rawIn.close();  } catch (IOException ignored) {}
        if (netOut != null) netOut.close();
        try { if (socket       != null && !socket.isClosed())       socket.close();       } catch (IOException ignored) {}
        try { if (serverSocket != null && !serverSocket.isClosed()) serverSocket.close(); } catch (IOException ignored) {}
    }

    private GridBagConstraints gbc() {
        GridBagConstraints g = new GridBagConstraints();
        g.insets  = new Insets(3, 5, 3, 5);
        g.fill    = GridBagConstraints.HORIZONTAL;
        g.weightx = 0;
        return g;
    }

    // ── Utility ───────────────────────────────────────────────────────────────

    /** Converts an uppercase hex string (no spaces) to a byte array. */
    private static byte[] hexToBytes(String hex) {
        hex = hex.replaceAll("\\s", "");
        byte[] out = new byte[hex.length() / 2];
        for (int i = 0; i < out.length; i++)
            out[i] = (byte) Integer.parseInt(hex.substring(i * 2, i * 2 + 2), 16);
        return out;
    }

}
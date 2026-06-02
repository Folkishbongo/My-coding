const clients = new Set<WebSocket>();

Bun.serve({
  port: 3000,

  fetch(req, server) {
    const url = new URL(req.url);

    // websocket endpoint
    if (url.pathname === "/ws") {
      server.upgrade(req);
      return;
    }

    // serve the UI
    return new Response(Bun.file("./index.html"));
  },

  websocket: {
    open(ws) {
      clients.add(ws);

      ws.send("Connected!");
    },

    message(ws, message) {
      const text = message.toString();

      // send message to everyone
      for (const client of clients) {
        client.send(text);
      }
    },

    close(ws) {
      clients.delete(ws);
    },
  },
});

console.log("Running on http://localhost:3000");
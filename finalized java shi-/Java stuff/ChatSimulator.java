import java.util.*;
public class ChatSimulator {
    static int messag;
    static int user;
    static String[] usernames = {"shakira", "masterbaiter", "67kidoriginal", "Folkishbongo", "epsteinfiles123", "rubius67", "jordiprofe"};
    static String[] messages = {"Hey", "yooo", "W", "HELL YEAH", "ts pmo", "W", "W SPEED", "SPEED BEST YESSSS", "PLS SCREENSHOT", "donated: 2$, 'say hello'"};
    static Random rand = new Random();
    public static void sleep(long millis) {
        try {
        Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
    public static void chatmessage() {
        messag = rand.nextInt(0, messages.length - 1);
        user = rand.nextInt(0, usernames.length);
        System.out.println(usernames[user] + ": "+messages[messag]);
        sleep(rand.nextInt(50, 200));
    }
    public static void main(String[] args) {
        while (true) {
            chatmessage();
            System.out.println();
        }
    }
}
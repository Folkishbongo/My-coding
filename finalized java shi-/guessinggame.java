import java.util.*;
public class guessinggame {
    static Scanner scan = new Scanner(System.in);
    static Random rand = new Random();
    static int numbertoguess = rand.nextInt(1, 100);
    static int userinput;
    static int attempts;
    static boolean contin = true;
    public static void main(String[] args) {
        System.out.println("say a number between 1 and 100!");
        while (contin == true) {
            userinput = scan.nextInt();
            if (userinput == numbertoguess) {
                System.out.println("Correct!");
                attempts ++;
                contin = false;
            } else if (userinput > numbertoguess) {
                System.out.println("Too high");
                attempts++;
            } else if (userinput < numbertoguess) {
                System.out.println("Too low");
                attempts++;
            }
        }
        System.out.println("You did this in "+attempts+" attempts!");
    }
}

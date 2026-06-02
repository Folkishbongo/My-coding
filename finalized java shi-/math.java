import java.util.*;
public class math {
    static int x = 0;
    static int y = 0;
    static int mathmode = 0;
    static int result = 0;
    public static void datacollection() {
        Scanner scan = new Scanner(System.in);
        System.out.println("What do you wanna do? (1=sum, 2=subs, 3=mult and 4 =div)");
        mathmode = scan.nextInt();
        System.out.println("What's your first number?");
        x = scan.nextInt();
        System.out.println("What's your second number?");
        y = scan.nextInt();
        scan.close();
    }
    public static void actualmath() {
        if (mathmode == 1) {
            result = x + y;
            System.out.println("Result : " + result);
        } else if (mathmode == 2) {
            result = x - y;
            System.out.println("Result : " + result);
        } else if (mathmode == 3) {
            result = x * y;
            System.out.println("Result : " + result);
        } else if (mathmode == 4) {
            if (y != 0) {
                if (x != 0) {
                    result = x / y;
                    System.out.println("Result : " + result);
                } else {
                    System.out.println("CANT DIVIDE BY 0");
                }
            } else {
                System.out.println("CANT DIVIDE BY 0");
            }
        } else {
            System.out.println("???");
        }
    }
    public static void main(String[] args) {
        datacollection();
        actualmath();
    }
}
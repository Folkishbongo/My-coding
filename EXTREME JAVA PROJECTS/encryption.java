import java.util.InputMismatchException;
import java.util.Scanner;

public class encryption {

    static Scanner scan = new Scanner(System.in);
    static String word = "";
    static char currentletter;
    static String outputString = "";
    static int currentletterindex;
    static int keyfinderpointerhelper;

    static char[] array = {
        'a','b','c','d','e','f','g','h','i','j','k','l','m','n','o','p','q','r','s','t','u','v','w','x','y','z',
        'A','B','C','D','E','F','G','H','I','J','K','L','M','N','O','P','Q','R','S','T','U','V','W','X','Y','Z',
        '0','1','2','3','4','5','6','7','8','9',
        '.', ',', '!', '?', ':', ';', '-', '_', '(', ')', '[', ']', '{', '}', '"', '\'', '/', '\\',
        '@', '#', '$', '%', '&', '*', '+', '=', '<', '>',
        ' '
    };

    static int key;
    static boolean encrypting = false;

    public static void inputs() throws NullPointerException, InputMismatchException, NumberFormatException {
        System.out.println("Do you wanna decrypt(0) or encrypt(1)");
        int en = scan.nextInt();
        scan.nextLine();

        if (en == 1) {
            encrypting = true;
        } else {
            encrypting = false;
        }

        System.out.println("Type input");
        word = scan.nextLine();

        System.out.println("And what's the key?");
        key = scan.nextInt();
    }

    public static void main(String[] args) {
        while (true) {
            try {
                inputs();
            } catch (NullPointerException | InputMismatchException | NumberFormatException e) {
                System.out.println("System failed");
                break;
            }

            outputString = "";

            if (encrypting == true) {
                for (int i = 0; i < word.length(); i++) {
                    currentletter = word.charAt(i);

                    for (int j = 0; j < array.length; j++) {
                        if (currentletter == array[j]) {
                            currentletterindex = j;
                            keyfinderpointerhelper = j;
                            break;
                        }
                    }

                    for (int k = 0; k != key; k++) {
                        keyfinderpointerhelper++;
                        if (keyfinderpointerhelper >= array.length) {
                            keyfinderpointerhelper = 0;
                        }
                    }

                    outputString += array[keyfinderpointerhelper];
                }

                System.out.println(outputString);
                break;

            } else {
                for (int i = 0; i < word.length(); i++) {
                    currentletter = word.charAt(i);

                    for (int j = 0; j < array.length; j++) {
                        if (currentletter == array[j]) {
                            currentletterindex = j;
                            keyfinderpointerhelper = j;
                            break;
                        }
                    }

                    for (int k = 0; k != key; k++) {
                        keyfinderpointerhelper--;
                        if (keyfinderpointerhelper < 0) {
                            keyfinderpointerhelper = array.length - 1;
                        }
                    }

                    outputString += array[keyfinderpointerhelper];
                }

                System.out.println("decryption: " + outputString);
                break;
            }
        }
    }
}

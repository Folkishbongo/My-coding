import java.util.*;

public class randomgame {
    static int numeroaendevinar = 0;
    static int userinput = 0;
    static int attempts = 0;
    static boolean continuar = true;
    public static void preparacio() {
        Random rand = new Random();
        numeroaendevinar = rand.nextInt(1, 100);
        System.out.println("Escriu un nombre del 1 al 100");
    }
    public static void joc() {
        Scanner scan = new Scanner(System.in);
        userinput = scan.nextInt();
        if (userinput == numeroaendevinar) {
            System.out.println("Correcte!");
            attempts ++;
            continuar = false;
        } else if (userinput > numeroaendevinar) {
            System.out.println("Massa gran");
            attempts ++;
        } else if (userinput < numeroaendevinar) {
            System.out.println("Massa petit");
            attempts ++;
        }
    }
    public static void main(String[] args) {
        preparacio();
        while (continuar != false) {
            joc();
        }
        System.out.println("Has guanyat en "+attempts+" intents! Enhorabona!");
    }
}
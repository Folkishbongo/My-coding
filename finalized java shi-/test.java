import java.util.*;

public class test {
    static List<Double> notes = new ArrayList<>();
    static double notaaficar = 0;
    static double mitjana = 0;
    static int quantesnotes = 0;
    static double sumatotal = 0;

    public static void enumerador() {
        Scanner scan = new Scanner(System.in);
        System.out.println("Quantes notes tens?");
        quantesnotes = scan.nextInt();
        // scanner stays open for recolector()
    }

    public static void recolector() {
        Scanner scan = new Scanner(System.in);
        System.out.println("Ves ficant les teves notes (si tens un enter, escriu el decimal ex: 10.0, 2.0, etc.)");
        while (quantesnotes != 0) {
            notaaficar = scan.nextDouble();
            notes.add(notaaficar);
            System.out.println("Registrada! Seguent!");
            quantesnotes--;
        }
        scan.close();
    }

    public static void mitjana() {
        sumatotal = 0;
        for (int i = 0; i < notes.size(); i++) {
            sumatotal += notes.get(i);
        }
        mitjana = sumatotal / notes.size();
        System.out.println("La teva mitjana es: " + mitjana);
    }

    public static void main(String[] args) {
        enumerador();
        recolector();
        mitjana();
    }
}
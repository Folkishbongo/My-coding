import java.util.*;

public class ecuaciones2grado {
    static int a = 0;
    static int b = 0;
    static int c = 0;
    static int divididopor = 0;
    static int Bnegativo = 0;
    static int Bcuadrado = 0;
    static int cuatrocuadrado = 0;
    static double loquehayqueraizcuadrada = 0;
    static double resultadoraiz = 0;
    static double solucionpositiva = 0;
    static double solucionnegativa = 0;
    public static void datacollection() {
        Scanner scan = new Scanner(System.in);
        System.out.println("Escribe la A:");
        a = scan.nextInt();
        System.out.println("Escribe la B:");
        b = scan.nextInt();
        System.out.println("Escribe la C:");
        c = scan.nextInt();
        scan.close();
    }
    public static void numbersetup() {
        divididopor = a * 2;
        Bnegativo = b * -1;
        Bcuadrado = b * b;
        cuatrocuadrado = 4 * a * c;
        loquehayqueraizcuadrada = Bcuadrado - cuatrocuadrado;
        resultadoraiz = Math.sqrt(loquehayqueraizcuadrada);
    }
    public static void actualmath() {
        solucionpositiva = (Bnegativo + resultadoraiz) / divididopor;
        solucionnegativa = (Bnegativo - resultadoraiz) / divididopor;
        System.out.println("El resultado de X positivo es: "+solucionpositiva);
        System.out.println("El resultado de X negativo es: "+solucionnegativa);
    }
    public static void main(String[] args) {
        datacollection();
        numbersetup();
        actualmath();
    }
}

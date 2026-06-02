import java.util.*;

public class VM {
    static ArrayList<String> codes = new ArrayList<>();
    static ArrayList<Double> registers = new ArrayList<>(Arrays.asList(0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0));
    static String CI = "";
    static double Ppointer = 0;
    static double length;

    public static void code() {
        codes.add("PUT 0 20");
        codes.add("PUT 1 4");
        codes.add("PUT 2 0");
        codes.add("DIV 0 1 2");
        codes.add("OUT 2");
    }

    public static void Tokenizer() {
        while (true) {
            for (double j = 0; j != 3; j++) {
                CI += codes.get((int) Ppointer).charAt((int) j);
            }

            String[] parts = codes.get((int) Ppointer).split(" ");

            switch (CI) {
            case "PUT":
                double adrr = Double.parseDouble(parts[1]);
                double num  = Double.parseDouble(parts[2]);
                registers.set((int) adrr, num);
                Ppointer++;
                break;
            case "ADD":
                double a    = Double.parseDouble(parts[1]);
                double b    = Double.parseDouble(parts[2]);
                double dest = Double.parseDouble(parts[3]);
                registers.set((int) dest, registers.get((int) a) + registers.get((int) b));
                Ppointer++;
                break;
            case "OUT":
                double addr = Double.parseDouble(parts[1]);
                System.out.println(registers.get((int) addr));
                Ppointer++;
                break;
            case "SUB":
                double a2    = Double.parseDouble(parts[1]);
                double b2    = Double.parseDouble(parts[2]);
                double dest2 = Double.parseDouble(parts[3]);
                registers.set((int) dest2, registers.get((int) a2) - registers.get((int) b2));
                Ppointer++;
                break;
            case "LOP":
                double Pointer     = Double.parseDouble(parts[1]);
                double Conditional = Double.parseDouble(parts[2]);
                if (registers.get((int) Conditional) > 0) {
                    Ppointer = Pointer;
                } else {
                    Ppointer++;
                }
                break;
            case "PAS":
                double register = Double.parseDouble(parts[1]);
                double adress   = Double.parseDouble(parts[2]);
                registers.set((int) adress, registers.get((int) register));
                Ppointer++;
                break;
            case "MUL":
                double a3    = Double.parseDouble(parts[1]);
                double b3    = Double.parseDouble(parts[2]);
                double dest3 = Double.parseDouble(parts[3]);
                registers.set((int) dest3, registers.get((int) a3) * registers.get((int) b3));
                Ppointer++;
                break;
            case "DIV":
                double a4    = Double.parseDouble(parts[1]);
                double b4    = Double.parseDouble(parts[2]);
                double dest4 = Double.parseDouble(parts[3]);
                registers.set((int) dest4, registers.get((int) a4) / registers.get((int) b4));
                Ppointer++;
                break;
            }

            System.out.println();
            CI = "";

            if (Ppointer >= length) {
                System.out.println("pointer didn't find more code");
                System.out.println();
                break;
            }
        }
        System.out.println("EXECUTION DONE!");
        System.out.println();
    }

    public static void main(String[] args) {
        System.out.println();
        code();
        try {
            Tokenizer();
        } catch (Exception ArithmeticException) {
            System.out.println("FATAL ERROR");
        }
    }
}
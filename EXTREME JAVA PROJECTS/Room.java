import java.util.Scanner;
public class Room {
    static int[][] originalroom = {
        {0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0},
        {0, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 0},
        {0, 2, 0, 0, 0, 0, 0, 0, 0, 0, 0, 2, 0},
        {0, 2, 0, 0, 0, 0, 0, 0, 0, 0, 0, 2, 0},
        {0, 2, 0, 0, 0, 0, 0, 0, 0, 0, 0, 2, 0},
        {0, 2, 0, 0, 0, 0, 0, 0, 0, 0, 0, 2, 0},
        {0, 2, 0, 0, 0, 0, 0, 0, 0, 0, 0, 2, 0},
        {0, 2, 0, 0, 0, 0, 0, 0, 0, 0, 0, 2, 0},
        {0, 2, 0, 0, 0, 0, 0, 0, 0, 0, 0, 2, 0},
        {0, 2, 0, 0, 0, 0, 0, 0, 0, 0, 0, 2, 0},
        {0, 2, 0, 0, 0, 0, 0, 0, 0, 0, 0, 2, 0},
        {0, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 0},
        {0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0},
    };
    static Scanner scan = new Scanner(System.in);

    static int[][] gameroom = new int[13][13];

    static int X = 6;
    static int Y = 3;

    public static void render() {
        for (int i = 0; i < originalroom.length; i++) {
            for (int j = 0; j < originalroom[i].length; j++) {
                gameroom[i][j] = originalroom[i][j];
            }
            
        }

        gameroom[Y][X] = 1;
        int rowStart = Math.max(0, Y - 2);
        int rowEnd   = Math.min(originalroom.length, Y + 3);
        int colStart = Math.max(0, X - 2);
        int colEnd   = Math.min(originalroom[0].length, X + 3);

        for (int k = rowStart; k < rowEnd; k++) {  
            System.out.println();
            for (int j = colStart; j < colEnd; j++) {
                System.out.print(gameroom[k][j] + " ");
            }
        }
        System.out.println();
    }

    public static void player() {
        System.out.println("Input(WASD)");
        String input = scan.nextLine();
        boolean hascollided = false;

        switch(input) {
            case "w":
                Y--;
                if (gameroom[Y][X] == 2) {  // Fix 2: [Y][X] not [X][Y]
                    Y++;
                    hascollided = true;
                }
                break;  // Fix 1: break added
            case "a":
                X--;
                if (gameroom[Y][X] == 2) {  // Fix 2
                   X++;
                    hascollided = true;
                }
                break;  // Fix 1
            case "s":
                Y++;
                if (gameroom[Y][X] == 2) {  // Fix 2
                    Y--;
                    hascollided = true;
                }
                break;  // Fix 1
            case "d":
                X++;
                if (gameroom[Y][X] == 2) {  // Fix 2
                    X--;
                    hascollided = true;
                }
                break;  // Fix 1
            }

            if (hascollided) {
                System.out.println("Your character has bounced!");
            }
        }       
    
    public static void main(String[] args) {
        render();
        while (true) {
            try {
                player();
            } catch (IllegalArgumentException e) {
                System.out.println("INVALID INPUT");
            }
            render();
        }
    }
}
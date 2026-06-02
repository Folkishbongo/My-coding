import java.util.Scanner;
public class littlesnake {
    static int[][] grid = { {0, 0, 0}, //made like this for better understanding
                            {0, 0, 0},    
                            {0, 0, 0} };
    static int tailX = 0;
    static int tailY = 0;
    static int bodyX = 1;
    static int bodyY = 0;
    static int headX = 1;
    static int headY = 1;
    static int usermove = 0;
    static Scanner scan = new Scanner(System.in); // cool

    public static void render() { //does the placing snake parts and displays result

        // Clear cache
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                grid[i][j] = 0;
            }
        }

        // boundary check (fix)
        if (headX < 0 || headX >= 3 || headY < 0 || headY >= 3) {
            System.out.println("Game Over!");
            System.exit(0);
        }

        grid[tailX][tailY] = 3; //render tail
        grid[bodyX][bodyY] = 2; //render body
        grid[headX][headY] = 1; //render head ;D

        for (int i = 0; i != 3; i++) { //showing
            System.out.print("[");
            for (int j = 0; j != 3; j++) {
                System.out.print(" ");
                System.out.print(grid[i][j]);
            }
            System.out.print(" ]");
            System.out.println("");
        }
    }

    public static void userinput() {
    System.out.println("W, A, S, D");
    String input = scan.next();       // read input as text
    char move = input.charAt(0);      // take first letter

        if (move == 'w' || move == 'W') {
         tailX = bodyX;
         tailY = bodyY;
         bodyX = headX;
         bodyY = headY;
         headX --;
        } else if (move == 'a' || move == 'A') {
            tailX = bodyX;
            tailY = bodyY;
            bodyX = headX;
            bodyY = headY;
            headY --;
        } else if (move == 's' || move == 'S') {
            tailX = bodyX;
            tailY = bodyY;
            bodyX = headX;
            bodyY = headY;
            headX ++;
        } else if (move == 'd' || move == 'D') {
            tailX = bodyX;
            tailY = bodyY;
            bodyX = headX;
            bodyY = headY;
            headY ++;
        }
    }

    public static void main(String[] args) {
        render();
        while(true) {
            userinput();
            render();
        }
    }
}
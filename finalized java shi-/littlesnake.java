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
    static Scanner scan = new Scanner(System.in); // moved here

    public static void render() { //does the placing snake parts and displays result

        // CLEAR GRID FIRST (fix)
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
        System.out.println("W(1), A(2), S(3), D(4)");
        usermove = scan.nextInt();

        if (usermove == 1) {
            tailX = bodyX;
            tailY = bodyY;
            bodyX = headX;
            bodyY = headY;
            headX --;
        } else if (usermove == 2) {
            tailX = bodyX;
            tailY = bodyY;
            bodyX = headX;
            bodyY = headY;
            headY --;
        } else if (usermove == 3) {
            tailX = bodyX;
            tailY = bodyY;
            bodyX = headX;
            bodyY = headY;
            headX ++;
        } else if (usermove == 4) {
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
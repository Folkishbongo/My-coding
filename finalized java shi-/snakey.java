import java.util.*;
public class snakey {
    static int[][] grid = {{0, 0, 0, 0, 0},  //map
                           {0, 0, 0, 0, 0},  
                           {0, 0, 0, 0, 0},
                           {0, 0, 0, 0, 0},
                           {0, 0, 0, 0, 0}};
    static int[]  bodypartsX = {1, 1, 1, 1};
    static int[]  bodypartsY = {3, 2, 1, 0};
    static int headX = bodypartsX[0];
    static int headY = bodypartsY[0];
    static int ancestor_i;
    static int bodylenght_nonloop = bodypartsX.length;
    static int bodylenght_movement_helper_X = bodypartsX.length; 
    static int bodylenght_movement_helper_Y = bodypartsX.length; 
    static int bodylenght = bodypartsX.length;
    static Scanner scan = new Scanner(System.in);
    static int gridlenght = grid.length;
    static String userinput;
    static int currentbodypointer = bodylenght;
    static int delayedbodypointer = bodylenght-1;

    public static void firstrender() {
        bodylenght = bodypartsX.length;
        bodylenght_nonloop = bodypartsX.length;
        for (int x = 0; x != bodylenght; x++) { //clear
            grid[bodypartsX[x]][bodypartsY[x]] = bodylenght_nonloop;
            bodylenght_nonloop --;
        }
        for (int i = 0; i != gridlenght; i++) {
            System.out.println("");
            for (int j = 0; j != gridlenght; j++) {
                System.out.print(grid[i][j]);
                System.out.print(" ");
            }
        }
        System.out.println();
    }
    
    public static void render() {
        for (int i = 0; i != gridlenght; i++) { //clear
            for (int j = 0; j != gridlenght; j++) {
                grid[i][j] = 0;
            }
        }

        bodylenght_nonloop = bodypartsX.length;
        bodylenght = bodypartsX.length;
        for (int x = 0; x != bodylenght; x++) {
            grid[bodypartsX[x]][bodypartsY[x]] = bodylenght_nonloop;
            bodylenght_nonloop --;
        }

        for (int i = 0; i != gridlenght; i++) {
            System.out.println("");
            for (int j = 0; j != gridlenght; j++) {
                System.out.print(grid[i][j]);
                System.out.print(" ");
            }
        }
        System.out.println();
    }

    public static void userinput() {
        currentbodypointer = bodylenght - 1;
        delayedbodypointer = bodylenght - 2;
        for (int l = 0; l != bodylenght-1; l++) {
            bodypartsX[currentbodypointer] = bodypartsX[delayedbodypointer];
            currentbodypointer --;
            delayedbodypointer --;
        }

        currentbodypointer = bodylenght - 1;
        delayedbodypointer = bodylenght - 2;
        for (int l = 0; l != bodylenght-1; l++) {
            bodypartsY[currentbodypointer] = bodypartsY[delayedbodypointer];
            currentbodypointer --;
            delayedbodypointer --;
        }

        System.out.println("w, a, s, d");

        userinput = scan.next(); // FIXED

        if (userinput.equals("w")) {          // FIXED
            headX --;
        } else if (userinput.equals("a")) {   // FIXED
            headY --;
        } else if (userinput.equals("s")) {   // FIXED
            headX ++;
        } else if (userinput.equals("d")) {   // FIXED
            headY ++;
        } else {
            System.out.println("?????");
        }

        bodypartsX[0] = headX;
        bodypartsY[0] = headY;
    }

    public static void main(String[] args) {
        firstrender();
        while (true) {
            userinput();
            render();
        }
    }
}
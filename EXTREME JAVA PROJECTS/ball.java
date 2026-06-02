import java.util.concurrent.TimeUnit;

public class ball {

    // simple rectangular box (10 rows, 12 columns)
    static String[][] box = new String[10][12];

    static int y = 5;   // start position
    static int x = 3;
    static int[] Ys = {6, 7, 8, 9, 8, 7, 6, 5, 4};
    static int[] Xs = {4, 5, 6, 7, 8, 9, 10, 11, 10};

    static boolean goingRight = true;
    static boolean goingUp = true;

    public static void render() {

        // fill with dots
        for (int i = 0; i < 10; i++)
            for (int j = 0; j < 12; j++)
                box[i][j] = ".";

        // place ball
        box[y][x] = "0";
        for (int i = 0; i != Ys.length; i++) {
            box[Ys[i]][Xs[i]] = "0";
        }

        // print
        for (int i = 0; i < 10; i++) {
            System.out.println();
            for (int j = 0; j < 12; j++)
                System.out.print(box[i][j] + " ");
        }
        System.out.println();
    }

    public static void main(String[] args) throws InterruptedException {

        while (true) {
            TimeUnit.MILLISECONDS.sleep(150);

            for (int i = Ys.length - 1; i != 0; i--) {
                Ys[i] = Ys[i-1];
                Xs[i] = Xs[i-1];
            }
            Ys[0] = y;
            Xs[0] = x;

            // move
            if (goingRight) x++; else x--;
            if (goingUp)    y--; else y++;

            // bounce left/right
            if (x == 0) goingRight = true;
            if (x == 11) goingRight = false;

            // bounce top/bottom
            if (y == 0) goingUp = false;
            if (y == 9) goingUp = true;



            render();
        }
    }
}

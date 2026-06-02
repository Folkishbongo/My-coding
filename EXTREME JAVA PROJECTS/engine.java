public class engine {
    static int big = 8;
    static int[][] grid = new int[big][big];

    static int input;

    public static void buildG() {
        for (int i = 0; i < big; i++) {
            for (int j = 0; j < big; j++) {
                grid[i][j] = 0;
            }
        }
        for (int i = 0; i < big; i++) {
            grid[i][big-1] = 1;
        }
    }

    public static void render() {
        for (int i = 0; i < big; i++) {
            System.out.println();
            for (int j = 0; j < big; j++) {
                System.out.print(grid[j][i] + " ");
            }
        }
        System.out.println();
    }

    public static class particle {
        int SX, SY, X, Y;

        void setup() {
            grid[SX][SY] = 2;
            X = SX;
            Y = SY;
        }

        void fall() {
            int newY = Y + 1;

            // 1. Try falling straight down
            if (newY < big && grid[X][newY] == 0) {
                grid[X][Y] = 0;
                Y = newY;
                grid[X][Y] = 2;
                return;
            }

            // 2. Try falling down-left
            int EX = X - 1;
            int EY = Y + 1;

            if (EX >= 0 && EY < big && grid[EX][EY] == 0) {
                grid[X][Y] = 0;
                X = EX;
                Y = EY;
                grid[X][Y] = 2;
                return;
            }

            // 3. Try falling down-right
            EX = X + 1;
            EY = Y + 1;

            if (EX < big && EY < big && grid[EX][EY] == 0) {
                grid[X][Y] = 0;
                X = EX;
                Y = EY;
                grid[X][Y] = 2;
                return;
            }

    // 4. Otherwise: stuck, do nothing
        }

    }

    public static void main(String[] args) {
        buildG();
        particle p = new particle();
        particle h = new particle();
        p.SX = 5;
        h.SX = 5;
        p.SY = 0;
        h.SY = 1;
        p.setup();
        h.setup();
        render();
        
        for (int i = 0; i != 10; i++) {
            p.fall();
            h.fall();
            render();
        }
    }
}

public class grid {
    public static void main(String[] args) {
        int[][] numbers = {{1, 2, 3}, //0, 0 on top left
                           {2, 3, 4}, 
                           {3, 4, 5}};
        for (int i = 0; i != 3; i++) {
            for (int j = 0; j != 3; j++) {
                System.out.print("["+numbers[i][j]+"]");
            }
            System.out.println("");
        }
    }
}
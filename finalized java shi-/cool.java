public class cool {
    static int[] mylist = {3, 7, 1, 9, 4};
    static int maxnumber;
    public static void main(String[] args) {
        for (int i = 0; i <= mylist.length-1; i++) {
            if (mylist[i] > maxnumber) {
                maxnumber = mylist[i];
            }
        }
        System.out.println(maxnumber);
    }
}

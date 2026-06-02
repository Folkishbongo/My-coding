#include <stdio.h>

int main() {
    long int a = 0;
    long int b = 1;
    long int result;
    int steps;
    printf("How many steps do you want: ");
    scanf("%d", &steps);
    for (int i = 0; i <= steps; i++) {
        result = a + b;
        printf("Step %d: %d \n", i, result);
        a = b;
        b = result;
    }
    printf("Successfuly calculated fibbonacci in %d steps!", steps);
    return 0;
}
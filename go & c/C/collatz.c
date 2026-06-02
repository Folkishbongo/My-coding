#include <stdio.h>

int main() {
    int number;
    printf("Type input (number): ");
    scanf("%d", &number);
    printf("Number: %d \n", number);
    while (number != 1) {
        if (number % 2 == 0) {
            number /= 2;
        } else {
            number *= 3;
            number++;
        }
        printf("Number: %d \n", number);
    }
    printf("Done! \n");


    return 0;
}
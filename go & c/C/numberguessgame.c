#include <stdio.h>
#include <stdlib.h>
#include <time.h>

int main() {
    srand(time(NULL));
    char input;
    int num = (rand() % 100) + 1;
    int attempts = 0;
    int input;
    printf("Welcome! Type a number from 1 to 100! \n");
    while (1) {
        if (scanf("%d", &input) != 1) {
            printf("Invalid input \n");
            while (getchar() != '\n');
            continue;

        }
        if (num == input) {
            printf("Correct! \n");
            break;
        } else if (num < input) {
            printf("Too big \n");
        } else if (num > input) {
            printf("Too small \n");
        }
        attempts++;
    }
    printf("You have completed this in %d attempts!", attempts);
    return 0;
}

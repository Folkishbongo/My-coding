#include <stdio.h>

int main() {
    int mode, one, two, result;
    printf("Type mode, 1=sum, 2=res, 3=mult, 4=div: ");
    scanf("%d", &mode);
    printf("Type first number: ");
    scanf("%d", &one);
    printf("Type second: ");
    scanf("%d", &two);
    if (mode == 1) {
        result = one + two;
    } else if (mode == 2) {
        result = one - two;
    } else if (mode == 3) {
        result = one * two;
    } else {
        result = one / two;
    }

    printf("The result is: %d \n", result);

    return 0;
}
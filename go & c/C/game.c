#include <stdio.h>
#include <stdlib.h>

int grid[3][3] = {{0, 0, 0}, {0, 0, 0}, {0, 0, 0}};
int X[] = {0, 1, 2};
int Y[] = {1, 1, 1};
int newx = 2;
int newy = 1;
int lenght = sizeof(X) / sizeof(X[0]);
char input;

void render() {
    for (int i = 0; i < 3; i++) {
        for (int j = 0; j < 3; j++) {
            grid[i][j] = 0;
        }
    }
    for (int i = 0; i < lenght; i++) {
        grid[X[i]][Y[i]] = 1;
    }
    for (int i = 0; i < 3; i++) {
        printf("\n");
        for (int j = 0; j < 3; j++) {
            printf("%d", grid[j][i]);
            printf(" ");
        }
    }
}

void logic() {
    printf("Type input: ");
    scanf(" %c", &input);
    if (input != 'w' && input != 'a' && input != 's' && input != 'd') {
        printf("Not an input");
        exit(0);
    } else if (input == 'w') {
        newy--;
    } else if (input == 'a') {
        newx--;
    } else if (input == 's') {
        newy++;
    } else if (input == 'd') {
        newx++;
    }
    for (int i = 0; i < lenght - 1; i++) {
        X[i] = X[i+1];
        Y[i] = Y[i+1];
    }
    X[lenght-1] = newx;
    Y[lenght-1] = newy;
}

int main() {
    printf("Type every input in lowercase, inputs are wasd, good luck! \n");
    render();
    while (1) {
        logic();
        render();
    }
    return 0;
}
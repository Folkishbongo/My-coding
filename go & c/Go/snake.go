package main

import "fmt"

var grid = [][]string{ {".",".",".",".",".","."}, 
				       {".",".",".",".",".","."}, 
				       {".",".",".",".",".","."}, 
				       {".",".",".",".",".","."}, 
				       {".",".",".",".",".","."}, 
				       {".",".",".",".",".","."},}
var Glenght = len(grid)
var uinput string

var newX = 5
var newY = 1
var Xpos = []int{0, 1, 2, 3, 4, 5}
var Ypos = []int{1, 1, 1, 1, 1, 1}
var Slenght = len(Xpos)

func render() {
	for i := 0; i < Glenght; i++ {
		for j := 0; j < Glenght; j++ {
			grid[i][j] = "."
		}
	}
	
	for i := 0; i < Slenght; i++ {
		grid[Xpos[i]][Ypos[i]] = "1"
	}

	for i := 0; i < Glenght; i++ {
		fmt.Println()
		for j := 0; j < Glenght; j++ {
			fmt.Print(grid[j][i], " ")
		}
	}
}

func logic() {
	fmt.Println("Input(w,a,s,d): ")
	fmt.Scan(&uinput)
	switch uinput {
	case "w":
		newY--
	case "a":
		newX--
	case "s":
		newY++
	case "d":
		newX++
	default:
		println("???")
	}
	for i := 1; i < Slenght; i++ {
		Xpos[i-1] = Xpos[i]
		Ypos[i-1] = Ypos[i]
	}
	Xpos[Slenght-1] = newX
	Ypos[Slenght-1] = newY
}

func main() {
	render()
	for {
		logic()
		render()
	}
}
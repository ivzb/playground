package advent_of_code._2026

import Task
import readInput

object Task03 : Task {

    override fun partA(): Int = parseInput()
        .let {
            val rows = it.size
            val cols = it[0].length
            var squares = 0

            for (i in 0 until rows) {
                for (j in 0 until cols) {
                    if (it[i][j] != '#') {
                        continue
                    }

                    for (side in 1 until minOf(rows - i, cols - j)) {
                        if (it[i][j + side] == '#' && it[i + side][j] == '#' && it[i + side][j + side] == '#') {
                            squares++
                        }
                    }
                }
            }

            squares
        }

    override fun partB(): Int = parseInput()
        .let {
            val rows = it.size
            val cols = it[0].length
            var squares = 0

            fun isTree(i: Int, j: Int): Boolean {
                return i in 0 until rows && j in 0 until cols && it[i][j] == '#'
            }

            for (i in 0 until rows) {
                for (j in 0 until cols) {
                    if (it[i][j] != '#') {
                        continue
                    }

                    val size = maxOf(rows, cols)

                    for (a in 1 .. size) {
                        for (b in 0 .. size) {
                            if (isTree(i + b, j + a) &&
                                isTree(i + a + b, j + a - b) &&
                                isTree(i + a, j - b)
                            ) {
                                squares++
                            }
                        }
                    }
                }
            }

            squares
        }

    private fun parseInput() = readInput("_2026/03")
        .lines()

}
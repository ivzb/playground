package advent_of_code._2026

import Task
import readInput

object Task02 : Task {

    private const val WAYPOINTS = "roygbv"
    private const val SIZE = WAYPOINTS.length

    override fun partA(): Int = travel(parseInput())

    override fun partB(): Int = travel(rearrange(parseInput()))

    private fun travel(waypoints: String): Int {
        var position = 0
        var sum = 0

        waypoints.forEach { instruction ->
            val (distance, index) = distance(instruction, position)

            sum += distance
            position = index
        }

        return sum
    }

    private fun rearrange(waypoints: String): String {
        val remaining = waypoints.toMutableList()
        val rearranged = mutableListOf<Char>()
        var current = 'r'

        while (remaining.isNotEmpty()) {
            val index = WAYPOINTS.indexOf(current)

            val (char) = remaining
                .map { char ->
                    val (distance) = distance(char, index)
                    char to distance
                }
                .maxBy { (_, distance) -> distance }

            current = char
            remaining.remove(char)
            rearranged.add(char)
        }

        return rearranged.joinToString("")
    }

    private fun distance(instruction: Char, position: Int): Pair<Int, Int> {
        val index = WAYPOINTS.indexOf(instruction)
        val distance = when {
            index > position -> index - position
            index == position -> SIZE
            else -> SIZE - position + index
        }

        return distance to index
    }

    private fun parseInput() = readInput("_2026/02")

}
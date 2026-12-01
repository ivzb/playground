package advent_of_code._2026

import Task
import readInput

object Task01 : Task {

    private const val LIMIT = 3

    private val byOccurrences = compareBy<Map.Entry<String, Int>> { (_, occurrences) -> occurrences }

    override fun partA(): Int = calculate(byOccurrences.reversed())

    override fun partB(): Int = calculate(byOccurrences)

    private fun calculate(comparator: Comparator<Map.Entry<String, Int>>): Int = parseInput()
        .groupingBy { it }
        .eachCount()
        .entries
        .sortedWith(comparator)
        .take(LIMIT)
        .fold(1) { result, (id, _) -> result * id.toInt() }

    private fun parseInput() = readInput("_2026/01")
        .lines()

}
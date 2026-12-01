package advent_of_code._2026

import Task
import readInput

object Task01 : Task {

    private const val LIMIT = 3

    override fun partA(): Int = parseInput()
        .let {
            val map = mutableMapOf<String, Int>()

            it.forEach { id ->
                val old = map.getOrDefault(id, 0)
                map[id] = old + 1
            }

            map
                .entries
                .sortedByDescending { (_, occurrences) -> occurrences }
                .take(LIMIT)
                .map { (id) -> id.toInt() }
                .fold(1) { acc, i -> acc * i }
        }

    override fun partB(): Int = parseInput()
        .let {
            val map = mutableMapOf<String, Int>()

            it.forEach { id ->
                val old = map.getOrDefault(id, 0)
                map[id] = old + 1
            }

            map
                .entries
                .sortedBy { (_, occurrences) -> occurrences }
                .take(LIMIT)
                .map { (id) -> id.toInt() }
                .fold(1) { acc, i -> acc * i }
        }

    private fun parseInput() = readInput("_2026/01")
        .lines()

}
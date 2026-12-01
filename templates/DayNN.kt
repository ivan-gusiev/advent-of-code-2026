package days

import inputLines
import log

object DayNN : Day {
    val input: List<String> by lazy {
        val lines = this.inputLines()
        log("Input", lines)
    }

    override fun part1() {
        val lines = input

        log("Result", lines.size)
    }

    override fun part2() {
        val lines = input

        log("Result", lines.size)
    }
}

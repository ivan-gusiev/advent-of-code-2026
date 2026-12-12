package days

import inputLines
import log

object DayNN : Day {
    fun input(): List<String> {
        val lines = this.inputLines()
        return log("Input", lines)
    }

    override fun part1() {
        val lines = input()

        log("Result", lines.size)
    }

    override fun part2() {
        val lines = input()

        log("Result", lines.size)
    }
}

package days

import bottom
import histo
import inputLines
import log
import top

object Day01 : Day {
    val input: List<Int> by lazy {
        val ids = this.inputLines().map { it.toInt() }
        log("Input", ids)
        ids
    }

    override fun part1() {
        val ids = input

        val counts = histo(ids)
        val top3 = top(counts, 3)
        val product = top3.map { it.first }.reduce(Int::times)

        log("Top 3", top3.toMap())
        log("Result", product)
    }

    override fun part2() {
        val ids = input

        val counts = histo(ids)
        val bottom3 = bottom(counts, 3)
        val product = bottom3.map { it.first }.reduce(Int::times)

        log("Top 3", bottom3.toMap())
        log("Result", product)
    }
}

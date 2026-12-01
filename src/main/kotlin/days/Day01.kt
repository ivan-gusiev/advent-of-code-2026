package days

import InputKind
import histo
import inputLines
import inputString
import log

object Day01: Day {
    override fun part1(inputKind: InputKind) {
        val ids = this
            .inputLines(inputKind)
            .map { it.toInt() }

        val counts = histo(ids)
        val top3 = counts.toList().sortedBy { -it.second }.take(3)
        val product = top3.map { it.first }.reduce { a, b -> a * b }

        log("Input", ids)
        log("Top 3", top3.toMap())
        log("Result", product)
    }

    override fun part2(inputKind: InputKind) {
        val ids = this
            .inputLines(inputKind)
            .map { it.toInt() }

        val counts = histo(ids)
        val top3 = counts.toList().sortedBy { it.second }.take(3)
        val product = top3.map { it.first }.reduce { a, b -> a * b }

        log("Input", ids)
        log("Top 3", top3.toMap())
        log("Result", product)
    }


}
package days

import inputLines
import log
import split2

object Day08 : Day {
    data class Input(val seed: String, val start: Int, val length: Int)

    fun input(): Input {
        val lines = this.inputLines()
        val seed = parse(lines[0])
        val start = parse(lines[1]).toInt()
        val length = parse(lines[2]).toInt()
        return log("Input", Input(seed, start, length))
    }

    fun parse(line: String): String = line.split2(":").second

    fun mkPassword(start: Int, length: Int, seed: String): String {
        val minTotalLength = start + length
        var step = 0
        var pw = seed
        while (pw.length < minTotalLength) {
            step += 1
            val substr = pw.substring((step - 1)..<step + step - 1)
            val rev = substr.reversed()
            pw += rev
            log("Step $step", pw, full = true)
        }
        return pw
    }

    override fun part1() {
        val (seed, start, length) = input()

        val pw = mkPassword(start, length, seed)

        val result = pw.substring(start - 1, start + length - 1)
        log("Result", result)
    }


    override fun part2() {
        val (seed, start, length) = input()

        val pw = mkPassword(start, length,
            (0..10).take(seed.length).joinToString("") { it.toString() })

        val result = pw.substring(start - 1, start + length - 1)
        log("Result", result)
    }
}

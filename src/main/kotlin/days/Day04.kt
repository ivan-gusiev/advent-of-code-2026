package days

import inputLines
import log

object Day04 : Day {

    const val COLORS = "roygbv"

    fun input(): List<String> {
        val lines = this.inputLines()
        return log("Input", lines)
    }

    fun matchesTarget(program: String, target: String): Boolean {
        for ((i, element) in target.withIndex()) {
            val programIndex = i % program.length
            val programChar = program[programIndex]
            if (programChar != element && element != '?' && programChar != '?') return false
        }
        return true
    }

    fun substituteQuestionMark(program: String): Sequence<String> {
        if (!program.contains("?")) {
            return sequenceOf(program)
        }

        val qindex = program.indexOf("?")
        val before = program.substring(0, qindex)
        val after = program.substring(qindex + 1, program.length)
        val allAfters = substituteQuestionMark(after)
        val allBefores = COLORS.asSequence().map { c -> before + c }
        return allBefores.flatMap { b -> allAfters.map { a -> b + a } }
    }

    fun allPossibleInstructions(target: String): Sequence<String> =
        target.indices.asSequence().flatMap { targetLen ->
            val subTarget = target.substring(0..<targetLen + 1)
            if (matchesTarget(subTarget, target)) {
                substituteQuestionMark(subTarget)
            } else {
                sequenceOf()
            }
        }

    fun optimalInstruction(string: String): String =
        allPossibleInstructions(string)
            .first { program -> matchesTarget(program, string) }
            .let { program -> log("Program for $string", program) }

    fun merge(l: String, r: String): String? {
        if (l.length < r.length) {
            log("Merge", "$l is shorter than $r")
            null
        }

        return l.indices
            .mapNotNull { i ->
                val lc = l[i]
                val rc = r.getOrElse(i) { '?' }
                when {
                    lc == rc -> lc
                    lc == '?' -> rc
                    rc == '?' -> lc
                    else -> return null
                }
            }
            .joinToString("")
    }

    override fun part1() {
        val lines = input()

        val results = lines.map {
            optimalInstruction(it).length
        }

        log("Result", results.reduce(Int::plus).toString())
    }

    override fun part2() {
        val lines = input()
        val target = lines.joinToString("")

        val result =
            target.indices
                .map { i ->
                    val chunks = target.chunked(i + 1)
                    chunks.fold("?".repeat(i + 1) as String?) { acc, chunk ->
                        if (acc != null) {
                            merge(acc, chunk)
                        } else acc
                    }
                }
                .first { it != null }

        log("Result", result)
        log("Len", result?.length?.toString() ?: "N/A")
    }
}

package days

import inputString
import java.util.TreeMap
import log
import nthCross
import pivot

object Day05 : Day {
    fun input(): String {
        return log("Input", this.inputString())
    }

    sealed interface Button {
        fun apply(input: String): String
    }

    data class NumButton(val num: String) : Button {
        override fun apply(input: String): String = if (input == "0") num else input + num

        override fun toString(): String = "[$num]"
    }

    data class TimesButton(val times: Int) : Button {
        override fun apply(input: String): String = (input.toInt() * times).toString()

        override fun toString(): String = "[*$times]"
    }

    data class DivButton(val div: Int) : Button {
        override fun apply(input: String): String = (input.toInt() / div).toString()

        override fun toString(): String = "[/$div]"
    }

    data class SwapButton(val from: String, val to: String) : Button {
        override fun apply(input: String): String = input.replace(from, to)

        override fun toString(): String = "[$from->$to]"
    }

    data object OctButton : Button {
        override fun apply(input: String): String = input.toInt().toString(8)

        override fun toString(): String = "[oct]"
    }

    data object BackspaceButton : Button {
        override fun apply(input: String): String {
            val result = input.substring(0, input.length - 1)
            return result.ifBlank { "0" }
        }

        override fun toString(): String = "[bksp]"
    }

    fun justNumber(input: String): String = input.replace("""\D""".toRegex(), "")

    fun swap(input: List<String>) = SwapButton(input[0], input[1])

    fun parse(input: String): List<Button> =
        input.trim().split(" ").map { btn ->
            when {
                btn == "[bksp]" -> BackspaceButton
                btn == "[oct]" -> OctButton
                btn.startsWith("[*") -> TimesButton(justNumber(btn).toInt())
                btn.startsWith("[/") -> DivButton(justNumber(btn).toInt())
                btn.contains("->") ->
                    swap(
                        btn.split("->").map { justNumber(it) },
                    )
                else -> NumButton(justNumber(btn))
            }
        }

    fun pushButtons(buttons: List<Button>, start: String = "0"): String {
        return buttons.fold(start, { acc, button -> button.apply(acc) })
    }

    override fun part1() {
        val str = input()
        val buttons = log("Parsed", parse(str))

        val combos = (0..3).flatMap { i -> nthCross(buttons, i) }
        val results = combos.map { it to pushButtons(it) }
        val items =
            pivot(results).map { e -> e.key.toInt() to e.value.minBy { x -> x.size } }.toMap()
        val sm = TreeMap(items)
        log("Combos", sm)
        log("Result", sm.keys.reduce(Int::plus))
    }

    fun microwave(buttons: Sequence<Button>, start: String = "0"): String {
        return buttons.fold(start) { acc, button ->
            val candidate = button.apply(acc)
            if (candidate.length > 4) acc else candidate
        }
    }

    override fun part2() {
        val str = input()
        val buttons = parse(str)
        val knownCombos = TreeMap<Int, List<Button>>()

        // not pressing anything gets you 0
        knownCombos[0] = listOf()

        var iterations = 0
        while (true) {
            val prevSize = knownCombos.size
            val newCombos = TreeMap<Int, List<Button>>()

            for (btn in buttons) {
                for ((num, program) in knownCombos) {
                    val newProgram = program + btn
                    val newNum = microwave(newProgram.asSequence(), "0").toInt()

                    if (knownCombos.containsKey(newNum)) {
                        continue
                    }

                    newCombos[newNum] = newProgram
                    log("New combo", "$newNum -> $newProgram", full = true)
                }
            }

            knownCombos += newCombos
            iterations += 1
            log("NEW LEVEL", iterations)
            if (prevSize == knownCombos.size) break
        }

        log("Result", knownCombos.keys.reduce(Int::plus))
    }
}

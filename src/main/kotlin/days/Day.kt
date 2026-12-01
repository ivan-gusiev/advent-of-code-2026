package days

import InputKind

sealed interface Day {
    fun part1(inputKind: InputKind) {
        println("Part 1: Not implemented yet")
    }
    fun part2(inputKind: InputKind) {
        println("Part 2: Not implemented yet")
    }

    fun name(): String {
        return "Day ${canonicalIndex()}"
    }

    fun canonicalIndex(): String =
        num().toString().padStart(2, '0')

    fun num(): Int {
        val simpleName = this.javaClass.simpleName
        return Integer.parseInt(simpleName.replace("Day", ""))
    }
}
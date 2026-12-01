enum class InputKind {
    TEST,
    CHALLENGE,
}

enum class Part {
    FIRST,
    SECOND,
    BOTH;

    fun runFirst(): Boolean = this == FIRST || this == BOTH
    fun runSecond(): Boolean = this == SECOND || this == BOTH
}

sealed interface Day {
    fun part1(inputKind: InputKind)
    fun part2(inputKind: InputKind)

    fun name(): String {
        val paddedNum = num().toString().padStart(2, '0')
        return "Day $paddedNum"
    }

    fun num(): Int {
        val simpleName = this.javaClass.simpleName
        return Integer.parseInt(simpleName.replace("Day", ""))
    }
}
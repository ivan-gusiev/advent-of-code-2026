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

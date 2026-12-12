import kotlin.math.min

enum class TermColor(val ansi: Int) {
    // Standard Colors (30-37)
    BLACK(30),
    RED(31),
    GREEN(32),
    YELLOW(33),
    BLUE(34),
    MAGENTA(35),
    CYAN(36),
    WHITE(37),

    // Light / Bright Colors (90-97)
    LIGHT_BLACK(90), // Often rendered as Dark Gray
    LIGHT_RED(91),
    LIGHT_GREEN(92),
    LIGHT_YELLOW(93),
    LIGHT_BLUE(94),
    LIGHT_MAGENTA(95),
    LIGHT_CYAN(96),
    LIGHT_WHITE(97); // Bright White

    /** Foreground escape sequence (e.g., "\u001B[97m") */
    val fg: String
        get() = "\u001B[${ansi}m"

    /** Background escape sequence (e.g., "\u001B[107m") */
    val bg: String
        get() = "\u001B[${ansi + 10}m"
}

const val RESET = "\u001b[0m"

const val ITER_LIMIT = 31

fun colorize(string: String, color: TermColor): String = "${color.fg}$string${RESET}"

fun green(string: String): String = colorize(string, TermColor.GREEN)

fun lightBlue(string: String): String = colorize(string, TermColor.LIGHT_BLUE)

fun <K, V> mapping(k: K, v: V) = "$k ${lightBlue("->")} $v"

fun <T> log(msg: String, value: Iterable<T>): Iterable<T> {
    val vals = value.take(ITER_LIMIT)
    if (vals.count() == ITER_LIMIT) {
        println("${green(msg)}: [${vals.joinToString(separator = ", ", postfix = " ...")}]")
    } else {
        println("${green(msg)}: $value")
    }
    return value
}

fun <T> log(msg: String, value: Sequence<T>): Sequence<T> {
    val vals = value.take(ITER_LIMIT)
    if (vals.count() == ITER_LIMIT) {
        println("${green(msg)}: [${vals.joinToString(separator = ", ", postfix = " ...")}]")
    } else {
        println("${green(msg)}: $value")
    }
    return value
}

fun <T> log(msg: String, value: List<T>): List<T> {
    val vals = value.take(ITER_LIMIT)
    if (vals.count() == ITER_LIMIT) {
        println("${green(msg)}: [${vals.joinToString(separator = ", ", postfix = " ...")}]")
    } else {
        println("${green(msg)}: $value")
    }
    return value
}

fun <K, V> log(msg: String, value: Map<K, V>): Map<K, V> {
    val vals = value.toList().take(ITER_LIMIT)

    println("${green(msg)}:")
    for (i in 0..min(vals.count() - 1, ITER_LIMIT - 1)) {
        val (k, v) = vals[i]
        println(mapping(k, v))
    }

    if (vals.count() == 11) {
        println("...")
    }
    return value
}

fun log(msg: String, value: String, full: Boolean = false): String {
    val fixedValue = if (value.length > 50 && !full) value.substring(0..47) + "..." else value
    println("${green(msg)}: $fixedValue")
    return value
}

fun <T> log(msg: String, value: T): T {
    println("${green(msg)}: $value")
    return value
}

fun <T> logGrid(
    main: Grid<T>,
    overlays: List<Pair<Grid<Boolean>, TermColor>> = listOf(),
    mainColor: TermColor = TermColor.WHITE,
    colw: Int = 1,
) {
    val space = if (colw == 1) "" else " "
    fun loadRepr(value: T?): String {
        if (value == null) return " ".repeat(colw) + space
        return value.toString().take(colw).padStart(colw) + space
    }


    for (y in 0..<main.height) {
        for (x in 0..<main.width) {
            val coord = Vector(x, y)
            val curRepr = loadRepr(main[coord])
            val (item, color) =
                overlays.fold(curRepr to mainColor) { state, (g, color) ->
                    if (coord in g) {
                        if (g[coord]) curRepr to color else state
                    } else {
                        state
                    }
                }
            print(colorize(item, color))
        }
        println()
    }
}

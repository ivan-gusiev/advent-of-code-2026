import java.nio.file.Paths
import kotlin.reflect.KClass
import kotlin.reflect.KProperty1
import kotlin.reflect.KVisibility
import kotlin.reflect.full.memberProperties
import kotlin.reflect.full.primaryConstructor
import org.jline.reader.EndOfFileException
import org.jline.reader.LineReader
import org.jline.reader.LineReaderBuilder
import org.jline.reader.UserInterruptException
import org.jline.terminal.TerminalBuilder

/** One line typed by the user, with helpers for parsing it and printing results. */
class ReplInput(val line: String) {
    /** Whitespace-separated tokens. */
    val words: List<String> = line.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }

    /** First word, handy as a command name. */
    val command: String
        get() = words.firstOrNull() ?: ""

    /** Words after [command]. */
    val args: List<String>
        get() = words.drop(1)

    /** All integers in the line, including negative ones. */
    fun ints(): List<Int> = Regex("-?\\d+").findAll(line).map { it.value.toInt() }.toList()

    /** All integers paired up as vectors: "1,2 3,-4" -> [(1, 2), (3, -4)]. */
    fun vectors(): List<Vector> = ints().chunked(2).filter { it.size == 2 }.map { (x, y) -> Vector(x, y) }

    fun out(value: Any?) = println(value)

    /** Prints [rows] as an aligned table, with an optional [header] row. */
    fun table(rows: List<List<Any?>>, header: List<String>? = null) {
        val all = (listOfNotNull(header) + rows).map { row -> row.map { it.toString() } }
        if (all.isEmpty()) return println("(empty)")
        val columns = all.maxOf { it.size }
        val widths = (0..<columns).map { c -> all.maxOf { it.getOrNull(c)?.length ?: 0 } }
        fun render(row: List<String>) =
            widths.indices.joinToString(" | ") { c -> (row.getOrNull(c) ?: "").padEnd(widths[c]) }.trimEnd()

        if (header != null) {
            println(green(render(all.first())))
            println(widths.joinToString("-+-") { "-".repeat(it) })
        }
        all.drop(if (header != null) 1 else 0).forEach { println(render(it)) }
    }

    /** Prints a map as a two-column key/value table. */
    fun table(map: Map<*, *>, header: List<String>? = null) =
        table(map.map { (k, v) -> listOf(k, v) }, header)

    /**
     * Prints [items] as a table with one column per public property. Data class properties come in
     * constructor order, the rest alphabetically. Simple values (strings, numbers, enums...) get a
     * single `value` column.
     */
    inline fun <reified T : Any> table(items: List<T>) = propertyTable(items, T::class)

    @PublishedApi
    internal fun <T : Any> propertyTable(items: List<T>, kclass: KClass<T>) {
        val simple =
            kclass == Any::class ||
                listOf(CharSequence::class, Number::class, Boolean::class, Char::class, Enum::class)
                    .any { it.java.isAssignableFrom(kclass.java) }
        val props = if (simple) emptyList() else publicProperties(kclass)
        if (props.isEmpty()) {
            return table(items.map { listOf(it) }, header = listOf("value"))
        }
        table(items.map { item -> props.map { it.get(item) } }, header = props.map { it.name })
    }

    private fun <T : Any> publicProperties(kclass: KClass<T>): List<KProperty1<T, *>> {
        val ctorOrder = kclass.primaryConstructor?.parameters?.mapNotNull { it.name } ?: emptyList()
        return kclass.memberProperties
            .filter { it.visibility == KVisibility.PUBLIC }
            .sortedWith(
                compareBy(
                    { ctorOrder.indexOf(it.name).let { i -> if (i < 0) Int.MAX_VALUE else i } },
                    { it.name },
                )
            )
    }
}

/**
 * Reads lines from the terminal forever, running [body] on each with the line as `this`.
 *
 * Uses JLine, so arrow keys browse history and Ctrl-R searches it. History is kept in
 * `./.repl_history` across runs. Stops on Ctrl-D or when the user types `exit` or `quit`; Ctrl-C
 * clears the current line. Exceptions thrown by [body] are printed and the loop continues.
 */
fun repl(prompt: String = "> ", body: ReplInput.() -> Unit) {
    TerminalBuilder.builder().system(true).dumb(true).build().use { terminal ->
        val reader =
            LineReaderBuilder.builder()
                .terminal(terminal)
                .variable(LineReader.HISTORY_FILE, Paths.get(".repl_history"))
                .variable(LineReader.HISTORY_SIZE, 10_000)
                .option(LineReader.Option.HISTORY_IGNORE_DUPS, true)
                .build()
        val coloredPrompt = lightBlue(prompt)

        while (true) {
            val line =
                try {
                    reader.readLine(coloredPrompt)
                } catch (_: UserInterruptException) {
                    continue
                } catch (_: EndOfFileException) {
                    break
                }
            if (line.trim() in setOf("exit", "quit")) break
            if (line.isBlank()) continue
            try {
                ReplInput(line).body()
            } catch (e: Exception) {
                println(colorize("Error: $e", TermColor.RED))
            }
        }
        reader.history.save()
    }
}

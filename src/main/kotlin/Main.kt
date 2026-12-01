import com.xenomachina.argparser.ArgParser
import com.xenomachina.argparser.mainBody

fun <R> safe(block: () -> R) {
    try {
        block()
    } catch (e: Exception) {
        println(e)
        println(e.stackTrace.joinToString("\n"))
    }
}

fun main(args: Array<String>) = mainBody {
    val parsedArgs = ArgParser(args).parseInto(::Args)
    val part = parsedArgs.part
    val daysToRun = parsedArgs.day?.let { listOf(getDay(it)) } ?: (allDays().map { getDay(it) })

    INPUT_KIND = parsedArgs.inputKind
    daysToRun.forEach {
        println("Running ${it.name()}")

        if (part.runFirst()) {
            println("--- Part 1 ---------")
            safe { it.part1() }
        }

        if (part == Part.BOTH) {
            println()
        }

        if (part.runSecond()) {
            println("--- Part 2 ---------")
            safe { it.part2() }
        }

        println("====================")
    }
}

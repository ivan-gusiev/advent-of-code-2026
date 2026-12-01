import com.xenomachina.argparser.ArgParser
import com.xenomachina.argparser.mainBody

fun main(args: Array<String>) = mainBody {
    val parsedArgs = ArgParser(args).parseInto(::Args)
    val part = parsedArgs.part
    val daysToRun = parsedArgs.day?.let { listOf(getDay(it)) } ?: (allDays().map { getDay(it) })

    daysToRun.forEach {
        println("Running ${it.name()}")

        if (part.runFirst()) {
            println("Part 1")
            println("--------------------")
        }

        if (part.runSecond()) {
            println("Part 2")
            println("--------------------")
        }

        println("====================")
    }
}
import com.xenomachina.argparser.ArgParser
import com.xenomachina.argparser.default
import kotlin.text.toInt

class Args(parser: ArgParser) {
    val inputKind: InputKind by
        parser
            .storing(
                "-k",
                "--input-kind",
                help = "input kind: CHALLENGE, TEST (default)",
                transform = InputKind::valueOf,
            )
            .default { InputKind.TEST }

    val day: Int? by
        parser
            .storing(
                "-d",
                "--day",
                help = "select day to run, all by default",
            ) {
                toInt()
            }
            .default { null }

    val part: Part by
        parser
            .storing(
                "-p",
                "--part",
                help = "select part to run: FIRST, SECOND, BOTH (default)",
                transform = Part::valueOf,
            )
            .default { Part.BOTH }

    override fun toString(): String {
        return "days.Day: ${day ?: "ALL"}, Part: ${part}, Input: $inputKind"
    }
}

import days.Day
import java.io.File

var INPUT_KIND = InputKind.TEST

val Day.inputPath: String
    get() = "./inputs/${this.canonicalIndex()}/${INPUT_KIND.name}"

fun Day.inputString(): String {
    val path = "${this.inputPath}.txt"
    if (!File(path).exists()) {
        println("File does not exist: $path")
    }
    return File(path).readText(Charsets.UTF_8).trimEnd()
}

fun Day.inputLines(): List<String> {
    val path = "${this.inputPath}.txt"
    if (!File(path).exists()) {
        println("File does not exist: $path")
    }
    return File(path).readLines(Charsets.UTF_8)
}

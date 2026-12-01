import days.Day
import java.io.File

fun Day.inputPath(inputKind: InputKind): String =
    "./inputs/${this.canonicalIndex()}/${inputKind.name}"

fun Day.inputString(inputKind: InputKind): String {
    val path = "${this.inputPath(inputKind)}.txt"
    if (!File(path).exists()) {
        println("File does not exist: $path")
    }
    return File(path).readText(Charsets.UTF_8)
}

fun Day.inputLines(inputKind: InputKind): List<String> {
    val path = "${this.inputPath(inputKind)}.txt"
    if (!File(path).exists()) {
        println("File does not exist: $path")
    }
    return File(path).readLines(Charsets.UTF_8)
}
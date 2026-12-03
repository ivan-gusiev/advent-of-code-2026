import days.Day
import java.io.File

var INPUT_KIND = InputKind.TEST
var INPUT_ID = ""

fun Day.listInputIds(): List<String> {
    val path = "./inputs/${this.canonicalIndex()}"
    val inputPrefix = INPUT_KIND.name
    return File(path)
        .listFiles { f -> f.name.startsWith(inputPrefix) }!!
        .map { f -> f.nameWithoutExtension.replace(inputPrefix, "") }
        .sorted()
}

fun Day.inputPath(): String {
    return "./inputs/${canonicalIndex()}/${INPUT_KIND.name}$INPUT_ID"
}

fun txt(day: Day): File {
    val path = "${day.inputPath()}.txt"
    if (!File(path).exists()) {
        println("File does not exist: $path")
    }
    return File(path)
}

fun Day.inputString(): String = txt(this).readText(Charsets.UTF_8).trimEnd()

fun Day.inputLines(): List<String> = txt(this).readLines(Charsets.UTF_8)

fun Day.inputGrid(): Grid<Char> = Grid.create(txt(this).readLines(Charsets.UTF_8))

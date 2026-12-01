import kotlin.math.max
import kotlin.math.min

fun <T> log(msg: String, value: Iterable<T>) {
    val vals = value.take(11)
    if (vals.count() == 11) {
        println("$msg: [${vals.joinToString(separator = ",", postfix = "...")}]")
    } else {
        println("$msg: $value")
    }
}

fun <K, V> log(msg: String, value: Map<K, V>) {
    val vals = value.toList().take(11)

    println("$msg:")
    for (i in 0..min(vals.count() - 1, 9)) {
        println(vals[i])
    }

    if (vals.count() == 11) {
        println("...")
    }

    println("---")
}

fun log(msg: String, value: Any?) {
    println("$msg: $value")
}
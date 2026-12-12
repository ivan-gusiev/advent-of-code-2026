fun <T> histo(xs: List<T>): Map<T, Int> {
    val map = mutableMapOf<T, Int>()
    for (x in xs) {
        map[x] = map.getOrDefault(x, 0) + 1
    }
    return map.toMap()
}

fun <K, V> pivot(xs: Iterable<Pair<K, V>>): Map<V, List<K>> {
    val map = mutableMapOf<V, List<K>>()
    for ((k, v) in xs) {
        map[v] = map.getOrDefault(v, listOf()) + k
    }
    return map.toMap()
}

fun <T> top(hist: Map<T, Int>, n: Int): List<Pair<T, Int>> =
    hist.toList().sortedBy { -it.second }.take(n)

fun <T> bottom(hist: Map<T, Int>, n: Int): List<Pair<T, Int>> =
    hist.toList().sortedBy { it.second }.take(n)

fun <T : Comparable<T>> top(list: List<T>, n: Int) = list.sortedDescending().take(n)

fun <T : Comparable<T>> bottom(list: List<T>, n: Int) = list.sorted().take(n)

fun <T, U, R> cross(ts: List<T>, us: List<U>, combine: (T, U) -> R): List<R> = ts.flatMap { t ->
    us.map { u -> combine(t, u) }
}

fun <T> nthCross(ts: List<T>, n: Int): List<List<T>> {
    if (n == 0) return listOf(emptyList())

    return cross(ts, nthCross(ts, n - 1)) { a, b -> b + a }
}

fun String.split2(separator: String = " "): Pair<String, String> {
    val splitResult = split(separator)
    if (splitResult.size != 2) throw IllegalArgumentException("Invalid input")
    return splitResult[0].trim() to splitResult[1].trim()
}


fun String.split3(separator1: String, separator2: String): Triple<String, String, String> {
    val (a, bc) = split2(separator1)
    val (b, c) = bc.split2(separator2)
    return Triple(a, b, c)
}
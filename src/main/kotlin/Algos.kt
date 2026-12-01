fun <T> histo(xs: List<T>): Map<T, Int> {
    val map = mutableMapOf<T, Int>()
    for (x in xs) {
        map[x] = map.getOrDefault(x, 0) + 1
    }
    return map.toMap()
}

fun <T> top(hist: Map<T, Int>, n: Int): List<Pair<T, Int>> =
    hist.toList().sortedBy { -it.second }.take(n)

fun <T> bottom(hist: Map<T, Int>, n: Int): List<Pair<T, Int>> =
    hist.toList().sortedBy { it.second }.take(n)

fun <T : Comparable<T>> top(list: List<T>, n: Int) = list.sortedDescending().take(n)

fun <T : Comparable<T>> bottom(list: List<T>, n: Int) = list.sorted().take(n)

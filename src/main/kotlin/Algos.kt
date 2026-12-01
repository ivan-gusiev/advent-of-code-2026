fun <T> histo(xs: List<T>): Map<T, Int> {
    val map = mutableMapOf<T, Int>()
    for (x in xs) {
        map[x] = map.getOrDefault(x, 0) + 1
    }
    return map.toMap()
}
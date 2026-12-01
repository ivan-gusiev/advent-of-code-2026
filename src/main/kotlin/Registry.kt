import days.Day

private val days: Map<Int, Day> by lazy {
    Day::class.sealedSubclasses
        .map { it.objectInstance!! }
        .associateBy { it.num() }
}

fun allDays(): List<Int> = days.keys.sorted()

fun getDay(day: Int): Day = days[day]!!

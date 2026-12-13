import kotlin.math.max

data class Vector(val x: Int, val y: Int) {
    operator fun plus(v: Vector) = Vector(x + v.x, y + v.y)

    operator fun minus(v: Vector) = Vector(x - v.x, y - v.y)

    operator fun times(scalar: Int) = Vector(x * scalar, y * scalar)

    operator fun div(scalar: Int) = Vector(x / scalar, y / scalar)

    fun isDiagonal() = x == y || x == -y

    fun rotate90() = Vector(y, -x)

    override fun toString(): String {
        return "($x, $y)"
    }

    companion object {
        fun zero() = Vector(0, 0)

        fun max(v1: Vector, v2: Vector) = Vector(x = max(v1.x, v2.x), y = max(v1.y, v2.y))
    }
}

data class Polygon(val vectors: Set<Vector>) : Set<Vector> by vectors

class Grid<T> private constructor(val data: Array<Array<T>>) {
    val height: Int = data.size
    val width: Int = data[0].size
    val size = Vector(width, height)

    operator fun get(x: Int, y: Int): T = data[y][x]

    operator fun get(v: Vector): T = data[v.y][v.x]

    operator fun set(x: Int, y: Int, value: T) {
        data[y][x] = value
    }

    operator fun set(v: Vector, value: T) {
        data[v.y][v.x] = value
    }

    operator fun contains(v: Vector): Boolean = v.x in 0..<width && v.y in 0..<height

    /** Grids are equal when they have the same size and equal values at every point. */
    override fun equals(other: Any?): Boolean =
        this === other || (other is Grid<*> && data.contentDeepEquals(other.data))

    override fun hashCode(): Int = data.contentDeepHashCode()

    override fun toString(): String = "Grid$size"

    fun row(rowIndex: Int): List<Vector> = (0..<width).map { x -> Vector(x, rowIndex) }

    fun col(colIndex: Int): List<Vector> = (0..<height).map { y -> Vector(colIndex, y) }

    fun points(): Sequence<Vector> =
        (0..<height).asSequence().flatMap { y ->
            (0..<width).asSequence().map { x -> Vector(x, y) }
        }

    fun copy(): Grid<T> =
        Grid(data.copyOf().apply { indices.forEach { this[it] = this[it].copyOf() } })

    companion object {
        fun <T> create(data: Array<Array<T>>): Grid<T> {
            if (data.isNotEmpty()) {
                val width = data[0].size
                data.forEach { assert(it.size == width) }
            }
            return Grid(data)
        }

        fun create(data: Iterable<String>): Grid<Char> =
            create(data.map { row -> row.toCharArray().toTypedArray() }.toTypedArray())

        inline fun <reified T> create(width: Int, height: Int, zero: T): Grid<T> =
            create(Array(height) { Array(width) { zero } })
    }
}

inline fun <A, reified B> Grid<A>.map(transform: (A) -> B): Grid<B> =
    Grid.create(this.data.map { row -> row.map { transform(it) }.toTypedArray() }.toTypedArray())

inline fun <A, reified B> Grid<A>.map(transform: (A, Vector) -> B): Grid<B> =
    Grid.create(
        this.data
            .mapIndexed { y, row ->
                row.mapIndexed { x, col -> transform(col, Vector(x, y)) }.toTypedArray()
            }
            .toTypedArray(),
    )

/**
 * The two operations used by [multiply]. `zero` is the identity for `plus` (the starting value of
 * each cell's sum).
 *
 * Ordinary arithmetic is (0, +, *). For shortest distances use [minPlus]: `plus` is min and `times`
 * is +.
 */
data class Semiring<T>(val zero: T, val plus: (T, T) -> T, val times: (T, T) -> T) {
    companion object {
        val intArithmetic = Semiring(0, Int::plus, Int::times)
        val longArithmetic = Semiring(0L, Long::plus, Long::times)

        /** Shortest paths. [Long.MAX_VALUE] means "no edge" and doesn't overflow when added. */
        val minPlus =
            Semiring(
                zero = Long.MAX_VALUE,
                plus = ::minOf,
                times = { a, b ->
                    if (a == Long.MAX_VALUE || b == Long.MAX_VALUE) Long.MAX_VALUE else a + b
                },
            )
    }
}

/**
 * Matrix product using the given operations: `result[x, y] = plus over k of times(this[k, y],
 * other[x, k])`. `this` is treated as a matrix with `height` rows and `width` columns.
 */
inline fun <reified T> Grid<T>.multiply(other: Grid<T>, ops: Semiring<T>): Grid<T> {
    require(width == other.height) {
        "Cannot multiply $this by $other: width $width != height ${other.height}"
    }
    val result = Grid.create(other.width, height, ops.zero)
    for (y in 0..<height) {
        for (x in 0..<other.width) {
            var acc = ops.zero
            for (k in 0..<width) {
                acc = ops.plus(acc, ops.times(this[k, y], other[x, k]))
            }
            result[x, y] = acc
        }
    }
    return result
}

@JvmName("timesInt")
operator fun Grid<Int>.times(other: Grid<Int>): Grid<Int> = multiply(other, Semiring.intArithmetic)

@JvmName("timesLong")
operator fun Grid<Long>.times(other: Grid<Long>): Grid<Long> =
    multiply(other, Semiring.longArithmetic)

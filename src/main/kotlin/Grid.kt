import kotlin.math.max

data class Vector(val x: Int, val y: Int) {
    operator fun plus(v: Vector) = Vector(x + v.x, y + v.y)

    operator fun minus(v: Vector) = Vector(x - v.x, y - v.y)

    operator fun times(scalar: Int) = Vector(x * scalar, y * scalar)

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

    override fun toString(): String {
        return "Grid$size"
    }

    fun points(): Sequence<Vector> =
        (0..<height).asSequence().flatMap { y ->
            (0..<width).asSequence().map { x -> Vector(x, y) }
        }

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

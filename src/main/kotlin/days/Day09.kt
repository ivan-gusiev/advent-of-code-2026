package days

import Grid
import Vector
import inputGrid
import log
import logGrid
import map

object Day09 : Day {
    fun input(): Grid<Char> {
        val lines = this.inputGrid()
        return log("Input", lines)
    }

    val COSTS =
        mapOf(
            '|' to 2,
            '-' to 3,
            'F' to 5,
            '7' to 7,
            'L' to 11,
            'J' to 13,
        )

    fun estimateCost(grid: Grid<Char>): Long {
        return grid
            .points()
            .map { v ->
                val cost: Long = (COSTS[grid[v]] ?: 0).toLong()
                val positionFactor = 1L + v.y + v.x * 1000
                cost * positionFactor
            }
            .reduce(Long::plus)
    }

    enum class Direction {
        UP,
        DOWN,
        LEFT,
        RIGHT,
    }

    enum class Possibility {
        YES,
        NO,
        MAYBE;

        companion object {
            fun fromBoolean(possibility: Boolean?) =
                when (possibility) {
                    true -> YES
                    false -> NO
                    null -> MAYBE
                }
        }
    }

    val DIRECTIONS: Map<Direction, Vector> =
        mapOf(
            Direction.UP to Vector(0, -1),
            Direction.DOWN to Vector(0, 1),
            Direction.LEFT to Vector(-1, 0),
            Direction.RIGHT to Vector(1, 0),
        )

    val INV_DIRECTIONS = DIRECTIONS.map { (k, v) -> v to k }.toMap()

    fun trace(a: Direction, b: Direction): Char =
        when (a to b) {
            Direction.UP to Direction.DOWN -> '|'
            Direction.UP to Direction.LEFT -> 'J'
            Direction.UP to Direction.RIGHT -> 'L'
            Direction.DOWN to Direction.UP -> '|'
            Direction.DOWN to Direction.LEFT -> '7'
            Direction.DOWN to Direction.RIGHT -> 'F'
            Direction.LEFT to Direction.UP -> 'J'
            Direction.LEFT to Direction.DOWN -> '7'
            Direction.LEFT to Direction.RIGHT -> '-'
            Direction.RIGHT to Direction.UP -> 'L'
            Direction.RIGHT to Direction.DOWN -> 'F'
            Direction.RIGHT to Direction.LEFT -> '-'
            else -> log("Impossible trace from $a to $b", '.')
        }

    fun getNeighbors(v: Vector): Map<Direction, Vector> {
        return DIRECTIONS.mapValues { (_, d) -> v + d }
    }

    fun solveKnown(grid: Grid<Char>): Grid<Char> {
        fun isPossibleConnection(grid: Grid<Char>, from: Vector, to: Vector): Boolean? {
            if (to !in grid) return false

            val toValue = grid[to]
            if (toValue == '#') return false
            if (toValue == '.') return null

            return if (from.y == to.y) {
                when {
                    to.x > from.x -> toValue == '-' || toValue == '7' || toValue == 'J'
                    to.x < from.x -> toValue == '-' || toValue == 'L' || toValue == 'F'
                    else -> false
                }
            } else if (from.x == to.x) {
                when {
                    to.y > from.y -> toValue == '|' || toValue == 'J' || toValue == 'L'
                    to.y < from.y -> toValue == '|' || toValue == '7' || toValue == 'F'
                    else -> false
                }
            } else false
        }

        val newGrid = grid.copy()
        newGrid.points().forEach { pt ->
            if (newGrid[pt] != '.') return@forEach

            val neighbors = getNeighbors(pt)

            val possible = neighbors.mapValues { (_, v) ->
                Possibility.fromBoolean(
                    isPossibleConnection(newGrid, pt, v),
                )
            }

            val yess = possible.filter { it.value == Possibility.YES }
            val nos = possible.filter { it.value == Possibility.NO }
            val maybes = possible.filter { it.value == Possibility.MAYBE }

            if (yess.size == 2 || nos.size == 2) {
                val (x, y) = yess.keys.toList() + maybes.keys.toList()
                newGrid[pt] = trace(x, y)
            }
        }
        return newGrid
    }

    override fun part1() {
        val grid = input()

        log("Before", grid.size)
        logGrid(grid)

        var bestGrid = solveKnown(grid)
        while (true) {
            val cur = bestGrid
            bestGrid = solveKnown(cur)

            if (bestGrid == cur) break
        }
        log("After", bestGrid.size)
        logGrid(bestGrid)
        log("Unknowns", bestGrid.points().count { bestGrid[it] == '.' })
        log("Result", estimateCost(bestGrid))
    }

    override fun part2() {
        val lines = input()

        log("Result", lines.size)
    }
}

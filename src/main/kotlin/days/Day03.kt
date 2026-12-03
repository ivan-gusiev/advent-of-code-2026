package days

import Grid
import Polygon
import Vector
import inputGrid
import log
import logGrid

object Day03 : Day {
    fun input(): Grid<Char> {
        val grid = this.inputGrid()
        log("Input", grid)
        if (grid.width + grid.height < 100) {
            logGrid(grid)
        }
        return grid
    }

    override fun part1() {
        val grid = input()

        val subgrids =
            grid
                .points()
                .flatMap { p1 -> grid.points().map { p2 -> Pair(p1, p2) } }
                .filter { (p1, p2) -> p1.x > p2.x && p1.y > p2.y }

        fun validSubgrid(p1: Vector, p2: Vector): Boolean {
            val (x1, y1) = p1
            val (x2, y2) = p2
            return grid[p1] == '#' && grid[p2] == '#' && grid[x1, y2] == '#' && grid[x2, y1] == '#'
        }

        val validSubgrids = subgrids.filter { (p1, p2) -> validSubgrid(p1, p2) }
        val squares = validSubgrids.filter { (p1, p2) -> (p1 - p2).isDiagonal() }

        log("Result", squares.count())
    }

    override fun part2() {
        val grid = input()

        val sides =
            grid
                .points()
                .flatMap { p1 -> grid.points().map { p2 -> Pair(p1, p2) } }
                .filter { (p1, p2) -> p1.x <= p2.x && p1.y <= p2.y && p1 != p2 }

        fun mkSquare(p1: Vector, p2: Vector): Polygon {
            val s1 = p2 - p1
            val s2 = s1.rotate90()
            val p3 = p2 + s2
            val p4 = p3 - s1

            return Polygon(setOf(p1, p2, p3, p4))
        }

        fun validSquare(poly: Polygon): Boolean {
            return poly.all { it in grid && grid[it] == '#' }
        }

        val squares =
            sides
                .map { (p1, p2) -> mkSquare(p1, p2) }
                .filter {
                    validSquare(it)
                }

        log("Result", squares.distinct().count())
    }
}

package days

import Grid
import inputLines
import log
import logGrid
import map
import multiply
import times

object Day06 : Day {
    fun input(): List<String> {
        val lines = this.inputLines()
        return log("Input", lines)
    }

    data class Adjacency(val id: Int, val adjacent: Set<Int>)

    fun parse(line: String): Adjacency {
        val (id, adj) = line.split("-")
        val adjs = adj.split(",")
        return Adjacency(id.toInt(), adjs.map { it.toInt() }.toSet())
    }

    fun testDiffs(ids: Set<Int>, testIds: Set<Int>) {
        val diff = (ids - testIds) + (testIds - ids)
        for (d in diff) {
            log("$d", if (d in ids) "present" else "absent")
        }
    }

    override fun part1() {
        val lines = input()
        val adjacencyList = lines.map(Day06::parse)
        val ids = adjacencyList.flatMap { it.adjacent + it.id }.toSet()
        val max = log("Max ID", ids.max())

        val grid = Grid.create(max, max, 5000)

        for (i in 0..<max) {
            grid[i, i] = 0
        }
        for ((a, b) in adjacencyList.flatMap<Adjacency, Pair<Int, Int>> { a -> a.adjacent.map { b -> a.id to b } }) {
            grid[a - 1, b - 1] = 1
            grid[b - 1, a - 1] = 1
        }
        //logGrid(grid)


        var dm = grid.map { it.toLong() }
        val original = grid.map { it.toLong() }
        repeat(max) {
            log("${dm[0,0]}", original[0,0])
            dm = dm.multiply(original, ops = Semiring.minPlus)
            //log("distances", "")
            //logGrid(dm, colw=8)
        }
        val distanceMatrix = dm
        log("distances", "")
        logGrid(distanceMatrix)

        log("Result", lines.size)
    }

    override fun part2() {
        val lines = input()

        log("Result", lines.size)
    }
}

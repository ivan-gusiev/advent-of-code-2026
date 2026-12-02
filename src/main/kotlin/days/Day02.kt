package days

import histo
import inputString
import log

object Day02 : Day {
    const val WAYPOINTS = "roygbv"
    const val MODULUS = WAYPOINTS.length
    val indices = WAYPOINTS
        .mapIndexed { index, ch -> Pair(ch, index) }
        .toMap()

    fun distance(arg: Pair<Char, Char>): Int {
        val (w1, w2) = arg
        return distance(w1, w2)
    }

    fun distance(w1: Char, w2: Char): Int {
        val (i1, i2) = Pair(indices[w1]!!, indices[w2]!!)
        val approx = ((i2 - i1) + MODULUS) % MODULUS
        return if (approx == 0) MODULUS else approx
    }

    val input: String by lazy {
        val str = this.inputString()
        log("Input", str)
    }

    override fun part1() {
        val lines = input

        val finalState = lines.fold(Pair('r', 0), { state, target ->
            val (prev, travelled) = state
            val len = distance(prev to target)
            val result = Pair(target, travelled + len)
            log("Step", "state=$state, target=$target, len=$len -> $result")
            result
        })

        log("Result", finalState.second)
    }

    typealias Wps = Map<Char, Int>
    override fun part2() {
        val lines = input
        val initialWaypoints = histo(lines.toList())

        fun consumeBest(waypoints: Wps, cur: Char): Pair<Wps, Char>? {
            if (waypoints.isEmpty()) return null

            val candidates = waypoints.keys.toSet()
            val best = candidates.maxByOrNull { distance(cur to it) }!!
            val countOfBest = waypoints[best]!! - 1

            val newWaypoints = if (countOfBest <= 0) {
                waypoints - best
            } else {
                waypoints + mapOf(best to countOfBest)
            }
            return Pair(newWaypoints, best)
        }

        data class State(
            val remainingWaypoints: Map<Char, Int>,
            val waypoint: Char,
            val distance: Int,)

        val initialState = State(initialWaypoints, 'r', 0)
        val seq = generateSequence(initialState) { state ->
            val result = consumeBest(state.remainingWaypoints, state.waypoint)
            if (result == null) {
                null
            } else {
                val (newWaypoints, best) = result
                val newDistance = distance(state.waypoint to best)
                State(newWaypoints, best, state.distance + newDistance)
            }
        }

        var last: State? = null
        seq.forEach {
            last = log("Step", it)
        }

        log("Result", last?.distance)
    }
}

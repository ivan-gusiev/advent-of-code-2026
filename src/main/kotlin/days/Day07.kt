package days

import Vector
import days.Day07.Id.Companion.id
import drawGraph
import drawPoints
import inputLines
import log
import repl
import split2
import split3
import java.util.Locale
import java.util.Locale.getDefault
import java.util.stream.IntStream

object Day07 : Day {
    fun input(): List<String> {
        val lines = this.inputLines()
        return log("Input", lines)
    }

    data class Id(val value: String): CharSequence by value {
        override fun chars(): IntStream {
            return value.chars()
        }

        override fun codePoints(): IntStream {
            return value.codePoints()
        }

        override fun toString() = value

        companion object {
            val SHOVEL = Id("SHOVEL")

            fun String.id(): Id = Id(uppercase(getDefault()))
        }
    }

    typealias World = MutableMap<Id, Vector>

    sealed interface Instruction {
        val id: Id

        fun refersTo(): Set<Id>

        fun doesReferTo(id: Id): Boolean = id in refersTo()
    }

    data class At(override val id: Id, val value: Vector): Instruction {
        override fun toString(): String {
            return "$id is at $value"
        }

        override fun refersTo(): Set<Id> = setOf(id)
    }

    data class From(override val id: Id, val from: Id, val value: Vector): Instruction {
        override fun toString(): String {
            return "$id is $value from $from"
        }

        override fun refersTo(): Set<Id> = setOf(id, from)
    }

    data class Between(override val id: Id, val x: Id, val y: Id): Instruction {
        override fun toString(): String {
            return "$id is between $x and $y"
        }

        override fun refersTo(): Set<Id> = setOf(id, x, y)
    }

    fun parse(line: String): Instruction {
        fun vparse(str: String): Vector {
            val (x, y) = str.split2(",")
            return Vector(x.toInt(), y.toInt())
        }

        return when {
            line.contains("is at") ->  {
                val (id, coord) = line.split2("is at")
                At(id.id(), vparse(coord))
            }
            line.contains("from") -> {
                // C is -91,+60 from D
                val (id, relative) = line.split2("is") // C, -91,+60 from D
                val (value, from) = relative.split2("from") // -91,+60, D
                From(id.id(), from.id(),vparse(value))
            }
            line.contains("is between") -> {
                // BPJHC is between KTP and GDKKW
                val (id, x, y) = line.split3("is between", "and")
                Between(id.id(), x.id(), y.id())
            }
            else -> throw IllegalArgumentException("Unknown instruction: $line")
        }
    }

    override fun part1() {
        val lines = input()
        val instructions = lines.map(Day07::parse)
        val map = instructions.associateBy { it.id }
        val cache = mutableMapOf<Id, Vector>()

        fun find(id: Id): Vector {
            if (cache.containsKey(id)) return cache[id]!!

            val instruction = map[log("Looking for", id)]!!
            val result = when (instruction) {
                is At -> instruction.value
                is From -> find(instruction.from) + instruction.value
                is Between -> {
                    val x = find(instruction.x)
                    val y = find(instruction.y)
                    val mid = (y - x) / 2
                    x + mid
                }
            }
            cache[id] = result
            return result
        }

        log("Result", find(Id.SHOVEL))
    }

    fun subnetwork(instructions: List<Instruction>, target: Id): Set<Id> {
        val result = mutableSetOf<Id>()
        val affectedInstructions = mutableSetOf<Instruction>()
        val queue = ArrayDeque<Id>()
        queue.add(target)

        while (queue.isNotEmpty()) {
            val id = queue.removeFirst()
            val relevantInstructions = instructions.filter { it.doesReferTo(id) }
            val relevantIds = relevantInstructions.flatMap { it.refersTo() }

            log(id.toString(), relevantInstructions - affectedInstructions)
            affectedInstructions.addAll(relevantInstructions)

            relevantIds.forEach { id ->
                if (id !in result) {
                    result.add(id)
                    queue.add(id)
                }
            }
        }

        return result
    }

    override fun part2() {
        val lines = input()
        val instructionsList = lines.map(Day07::parse)
        val map = mutableMapOf<Id, Vector>()
        val X = "X".id()

        fun find(id: Id): Vector = map[id]!!
        fun known(id: Id): Boolean = map.containsKey(id)
        fun known(id1: Id, id2: Id): Boolean = known(id1) && known(id2)


        val instructions = instructionsList.toMutableSet()

        fun find(items: List<String>): List<Pair<Id, Vector?>> {
            val ids = items.map { it.id() }
            return ids.map { it to map[it] }
        }

        fun search(id: Id): Vector? {
            if (known(id)) return find(id)

            val subnetwork = subnetwork(instructionsList, id)
            val subInstructions = instructionsList.filter { it.refersTo().intersect(subnetwork).isNotEmpty() }
            val instructions = subInstructions.toMutableSet()


            while (instructions.isNotEmpty()) {
                val found = mutableSetOf<Id>()

                fun mark(id: Id, at: Vector) {
                    if (known(id) && find(id) != at) {
                        log("Duplicate coord for $id", "${map[id]} -> $at")
                    }
                    map[id] = at
                    found.add(id)
                }

                instructions.forEach {
                    when (it) {
                        is At -> mark(it.id, it.value)
                        is From if known(it.from) -> mark(it.id, find(it.from) + it.value)
                        is From if known(it.id) -> mark(it.from, find(it.id) - it.value)
                        is Between if known(it.x, it.y) -> {
                            val x = find(it.x)
                            val y = find(it.y)
                            val mid = (y - x) / 2
                            mark(it.id, x + mid)
                        }

                        is Between if known(it.id, it.x) -> {
                            val x = find(it.x)
                            val b = find(it.id)
                            val mid = b - x
                            mark(it.y, b + mid)
                        }

                        is Between if known(it.id, it.y) -> {
                            val y = find(it.y)
                            val b = find(it.id)
                            val mid = y - b
                            mark(it.x, b - mid)
                        }

                        else -> {}
                    }
                }

                if (found.isEmpty() && instructions.isNotEmpty()) {
                    log("Could not process instructions", instructions)

                    val xinstr = instructions.filter { x -> x.doesReferTo(id) }
                    if (xinstr.isNotEmpty()) {
                        log("Could not process $id, instructions left", xinstr)
                    }
                    break
                }
                log("Resolved ${found.size} instructions", found)
                instructions.removeAll { x -> x.id in found }
            }

            return map[id]
        }

        fun refs(id: Id): List<Instruction> =
            instructionsList.filter { x -> x.doesReferTo(id) }

        fun reqs(id: Id): List<Pair<Id, String>> {
            val result = mutableListOf<Pair<Id, String>>()
            val queue = ArrayDeque<Id>()
            val processed = mutableSetOf<Id>()
            queue.add(id)

            while (queue.isNotEmpty()) {
                val current = queue.removeFirst()

                if (current in processed) {
                    continue
                }
                processed.add(current)

                if (known(current)) {
                    result.add(current to find(current).toString())
                    continue
                }
                val sub = refs(current).flatMap { it.refersTo() }.toSet() - current
                result.add(current to sub.toString())

                queue.addAll(sub)
            }
            return result
        }

        fun adj(id: Id): Map<Id, List<Id>> {
            val result = mutableMapOf<Id, List<Id>>()
            val queue = ArrayDeque<Id>()
            val processed = mutableSetOf<Id>()
            queue.add(id)

            while (queue.isNotEmpty()) {
                val current = queue.removeFirst()

                if (current in processed) {
                    continue
                }
                processed.add(current)

                if (known(current)) {
                    continue
                }
                val sub = refs(current).flatMap { it.refersTo() }
                    .toSet().filter { !known(it) } - current

                result[current] = sub

                queue.addAll(sub)
            }
            return result
        }

        repl {
            when (command) {
                "find" -> {
                    table(find(args))
                }
                "search" -> {
                    val results = args.associate { it.id() to search(it.id()) }
                    table(results, listOf("Id", "Location"))
                }
                "refs" -> {
                    val results = args.associate { it.id() to refs(it.id()) }.flatMap { (a, b) ->
                        b.map { a to b }
                    }.toMap()
                    table(results, listOf("Id", "Instruction"))
                }
                "reqs" -> {
                    val arg = args.firstOrNull() ?: log("No arg specified, substituting", "X")
                    val id = arg.id()
                    val result = reqs(id)
                    table(result.map { (a, b) -> listOf(a.toString(), b) }, listOf("Id", "Info"))
                }
                "adj" -> {
                    val arg = args.firstOrNull() ?: log("No arg specified, substituting", "X")
                    val id = arg.id()
                    val result = adj(id)
                    drawGraph("adj-$id", result
                        .map { (k, v) -> k.toString() to v.map { it.toString() } }
                        .toMap(),
                        directed = false
                    )

                }
                else -> log("Unknown command", command)
            }
        }



    }
}

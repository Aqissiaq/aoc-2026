sealed interface Comm {
    data class Add(val x: Long, val cond: Pair<String, Long>?): Comm
    data class Sub(val x: Long, val cond: Pair<String, Long>?): Comm
}
fun main() {
    fun parse(input: String): Comm {
        val tokens = input.split(" ").drop(2)
        val x = tokens[0]
        val op = tokens[1]
        val y = tokens[2]
        val cond: Pair<String, Long>? = tokens.getOrNull(5)?.let { x ->
            tokens.getOrNull(6)?.let { y -> Pair(x, y.toLong())
            }
        }
        return when (op) {
            "+" -> Comm.Add(y.toLong(), cond)
            "-" -> Comm.Sub(x.toLong(), cond)
            else -> throw IllegalArgumentException("Unknown op: $op")
        }
    }

    fun Pair<String,Long>?.evalOn(acc: Long): Boolean =
        when (this) {
            null -> true
            is Pair if this.first == "<" -> acc < this.second
            is Pair if this.first == ">" -> acc > this.second
            else -> throw IllegalArgumentException("Invalid condition $this")
    }

    fun exec(comm: Comm, acc: Long): Long =
        when (comm) {
            is Comm.Add if comm.cond.evalOn(acc) -> acc + comm.x
            is Comm.Sub if comm.cond.evalOn(acc) -> comm.x - acc
            else -> acc
        }


    fun part1(input: List<String>): Long {
        return input.fold(2026) {acc, comm -> exec(parse(comm), acc) }
    }

    fun part2(input: List<String>): List<Int> {
        return listOf()
    }

    val testInput = readInput(11, test=true)
    test(part1(testInput),3545)
    test(part2(testInput),listOf(412, 415, 416, 421, 422, 423, 424, 429, 430, 433, 438, 441, 442, 447,        448, 449, 450, 455, 456, 459, 460, 463, 464, 469, 470, 471, 472, 477, 478, 481, 486, 489, 490, 495, 496, 497, 498, 503, 504, 507))

    val input = readInput(11)
    part1(input).println()
    part2(input).size.println()
}

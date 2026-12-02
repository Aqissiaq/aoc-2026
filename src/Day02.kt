fun main() {
    fun colorToNumber(color: Char): Int =
        when (color) {
            'r' -> 0
            'o' -> 1
            'y' -> 2
            'g' -> 3
            'b' -> 4
            'v' -> 5
            else -> throw IllegalArgumentException("Unknown color $color")
        }
    fun Char.toNumber() = colorToNumber(this)

    fun numberToColor(n: Int) : Char = "roygbv"[n]
    fun Int.toColor() = numberToColor(this)

    fun distance(x: Int, y: Int) : Int = if (x == y) 6 else (y - x + 6) % 6

    fun part1(input: String): Int {
        var total = 0
        var pos = 0
        for (c in input) {
            val target = colorToNumber(c)
            val dist = distance(pos, target)
            total += dist
            pos = target
        }
        return total
    }

    fun bestRemaining(pos: Int, input: String): Int {
        return "roygbv".filter { c -> input.contains(c) }
            .associate { c -> c to distance(pos, colorToNumber(c)) }
            .maxBy { it.value }
            .key
            .toNumber()
    }

    fun part2(input: String): Int {
        var total = 0
        var pos = 0
        var remaining = input
        while (remaining.isNotEmpty()) {
            val best = bestRemaining(pos, remaining)
            total += distance(pos, best)
            pos = best
            remaining = remaining.replaceFirst("${best.toColor()}", "")
        }
        return total
    }

    //val testInput = readInput(2, test=true).first()
    //test(part1(testInput),16)
    //test(part2(testInput),32)

    val input = readInput(2).first()
    part1(input).println()
    part2(input).println()
}

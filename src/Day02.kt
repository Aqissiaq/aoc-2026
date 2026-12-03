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

    fun distance(pos: Int, target: Int) : Int =
        if (pos == target) 6 else (target - pos + 6) % 6

    fun distanceTraveled(input: String) : Int =
        input.map{ it.toNumber() }
            .fold(0 to 0) { (total, curr), target ->
                total + distance(curr, target) to target
            }.first

    fun part1(input: String): Int = distanceTraveled(input)

    fun part2(input: String): Int  =
        // it turns out that distance is monotone w.r.t distance from 0, so we can just do this
        part1(input.toList().sortedBy { x -> distance( 0, x.toNumber()) }.reversed().joinToString(""))

    //val testInput = readInput(2, test=true).first()
    //test(part1(testInput),16)
    //test(part2(testInput),32)

    val input = readInput(2).first()
    part1(input).println()
    part2(input).println()
}

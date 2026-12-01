fun main() {
    fun part1(input: List<String>): Int {
        return 1
    }

    fun part2(input: List<String>): Int {
        return 1
    }

    val testInput = readInput(1, test=true)
    test(part1(testInput),1)
    test(part2(testInput),1)

    val input = readInput(1)
    part1(input).println()
    part2(input).println()
}


fun main() {
    fun List<String>.groupAndSort() = map { it.toInt() }
        .groupingBy { it }
        .eachCount().entries
        .sortedBy{ it.value }
        .map { it.key }

    fun part1(input: List<String>): Int = input
        .groupAndSort()
        .takeLast(3)
        .reduce(Int::times)

    fun part2(input: List<String>): Int = input
        .groupAndSort()
        .take(3)
        .reduce(Int::times)

    val testInput = readInput(1, test=true)
    test(part1(testInput), 186276)
    test(part2(testInput), 193050)

    val input = readInput(1)
    part1(input).println()
    part2(input).println()
}

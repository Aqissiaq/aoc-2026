fun main() {
    fun validateChunks(chunks: List<String>) : Boolean {
        val flipped = chunks.map{ it.asSequence() }.zipNary()
        return flipped.all { chars ->
           chars.toSet().filter { it != '?' }.size <= 1
        }
    }

    fun minInstruction(code: String) : Int {
        for (stride in 1..< code.length) {
            if (validateChunks(code.chunked(stride))) return stride
        }
        return code.length
    }

    fun part1(input: List<String>): Int {
        return input.sumOf { minInstruction(it) }
    }

    fun part2(input: List<String>): Int {
        return minInstruction(input.joinToString(""))
    }

    val testInput = readInput(4, test=true)
    test(part1(testInput),16)
    test(part2(listOf("rro???g?g?????r???????g???yy?v?o???vb?g???y??v?or????r?o????????r??v?r")), 16)

    val input = readInput(4)
    part1(input).println()
    part2(input).println()
}

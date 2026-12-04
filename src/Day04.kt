fun main() {
    fun checkSolution(input: String, instruction: String) : Boolean  {
        for ((a,b) in input.zip(instruction.repeat(input.length))) {
            if (a != b && a != '?') return false
        }
        return true
    }

    fun String.indexesOf(needle: String) : List<Int> {
        val indexes = mutableListOf<Int>()
        var next = this.indexOf(needle)
        while (next >= 0) {
            indexes += next
            next = this.indexOf(needle, next+1)
        }
        return indexes
    }

    fun String.replaceQs(indices: List<Int>, replacement: String): String {
        assert(indices.size == replacement.length)
        val out = this.toMutableList()
        for ((i,j) in indices.withIndex()) {
            out[j] = replacement[i]
        }
        return out.joinToString("")
    }

    fun solveOne(input: String) : Int {
        for (i in 1..input.length) {
            val candidate = input.substring(0,i)
            val qMarks = candidate.indexesOf("?")
            for (foo in "roygbv".toList().permutationsWithReplacement(qMarks.size)) {
                val newCandidate = candidate.replaceQs(qMarks, foo.joinToString(""))
                if (checkSolution(input,newCandidate)) {
                    println("Found $newCandidate for $input")
                    return i
                }
            }
        }
        return input.length
    }

    fun part1(input: List<String>): Int {
        return input.sumOf { solveOne(it) }
    }

    fun part2(input: List<String>): Int {
        return solveOne(input.joinToString(""))
    }

    val testInput = readInput(4, test=true)
    test(part1(testInput),16)
    test(part2(listOf("rro???g?g?????r???????g???yy?v?o???vb?g???y??v?or????r?o????????r??v?r")), 16)

    val input = readInput(4)
    part1(input).println()
    part2(input).println()

}

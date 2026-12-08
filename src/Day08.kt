import kotlin.math.sqrt

fun main() {
    //just hard-coding the data here
    val testSeed = "abcde"
    val testStart = 60
    val testLength = 8

    val seed = "rdjqmwtp"
    val start = 1672
    val length = 16

    fun step(seed: String, n: Int) : String =
        seed + seed.drop(n-1).take(n).reversed()

    fun part1(seed: String, start: Int, length: Int): String {
        var soFar = seed
        var n = 1

        while (soFar.length < start + length) {
            soFar = step(soFar, n++)
        }
        return soFar.slice(start-1 ..< start-1 + length)
    }

    fun triangleNumber(n: Long) = (n * (n + 1) / 2)

    fun part2(seed: String, start: Int, length: Int): String {
        val offset = seed.length
        // this "dp" approach turns out to be necessary to not blow the stack :o
        val dp: HashMap<Long,Char> =
            seed.mapIndexed { i, c -> i.toLong() to c}.toMap(HashMap())

        fun characterAt(position: Long) : Char {
            dp[position]?.let { return it }

            // inverse trianglenumbers to figure out which iteratin produced this number
            val offsetPos = position - offset
            val iteration = ((sqrt(((8*offsetPos) + 1).toDouble()) - 1) / 2).toLong()
            val fromEnd = offsetPos - triangleNumber(iteration)
            val source = 2 * iteration - fromEnd

            return characterAt(source)
        }

        val realStart = start - 1 + 100000000000000
        return (realStart ..< realStart + length)
            .map { characterAt(it) }
            .joinToString("")
    }

    test(part1(testSeed, testStart, testLength),"dceacbed")
    test(part2(testSeed, testStart, testLength),"edebcaac")

    part1(seed, start, length).println()
    part2(seed, start, length).println()
}
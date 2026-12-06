import kotlin.io.path.Path
import kotlin.io.path.readText
import kotlin.math.abs

typealias Coord = Pair<Int,Int>
typealias Dir = Pair<Int,Int>
/**
 * Reads an input file as lines.
 * File name is constructed from year, day, and whether we are using test input
 * defaults to year=2026,test=false
 * Day = 1, test = true -> data/2026/Day01_test.txt
 * Day = 3, Year = 2025 -> data/2025/Day03.txt
 */
fun readInput(day: Int, year: Int = 2026, test: Boolean = false) : List<String>  {
    val dir = "$year/"
    val suffix = if (test) "_test" else ""
    val name = "Day${day.toString().padStart(2, '0')}"
    return Path("data/$dir$name$suffix.txt").readText().trim().lines()
}

/**
 * Throws a useful exception if the input does not match expected
 */
fun test(input: Int, expected: Int) {
    check(input == expected) { "Expected $expected, but got $input" }
}
fun test(input: Long, expected: Long) {
    check(input == expected) { "Expected $expected, but got $input" }
}

/**
 * Convert string of digits to list of digits, ignoring any non-digit characters
 */
fun String.toDigits() = mapNotNull { it.digitToIntOrNull() }

/**
 * Number formed by concatenation of digits
 */
fun List<Int>.fromDigits() : Long = this.fold(0L) { acc, digit -> acc * 10 + digit.toLong() }

/**
 * The cleaner shorthand for printing output.
 */
fun Any?.println() = println(this)

/**
 * Convert list of lines to a set of points with the given marker (defaults to #)
 */
fun List<String>.toGrid(mark: Char = '#') : Set<Coord> = flatMapIndexed { y, row ->
    row.mapIndexedNotNull { x, c -> if (c == mark) x to y else null }
}.toSet()

fun add(a: Coord, b: Dir): Coord = Coord(a.first + b.first, a.second + b.second)
fun diff(a: Coord, b: Coord) : Dir = Coord(a.first - b.first, b.second - a.second)
fun rotate90(dir: Dir) :  Dir = Dir(dir.second, dir.first)
fun manhattan(a: Coord, b: Coord): Int = abs(a.first - b.first) + abs(a.second - b.second)

/**
 * n-ary zip
 * OBS: non-standard behavior: we keep going until *all* sequences are empty
 */
fun <T> Iterable<Sequence<T>>.zipNary(): Sequence<List<T>> = sequence {
    fun <T> Iterator<T>.nextOrNull(): T? = if (hasNext()) next() else null

    val iterators = map { it.iterator() }
    if (iterators.isEmpty()) return@sequence

    while (iterators.any { it.hasNext() }) {
        yield(iterators.mapNotNull { it.nextOrNull() })
    }
}

/**
 * Regular n-ary zip
 */
fun <T> Iterable<Sequence<T>>.zip(): Sequence<List<T>> = sequence {
    fun <T> Iterator<T>.nextOrNull(): T? = if (hasNext()) next() else null

    val iterators = map { it.iterator() }
    if (iterators.isEmpty()) return@sequence

    while (iterators.all{ it.hasNext() }) {
        yield(iterators.mapNotNull { it.nextOrNull() })
    }
}
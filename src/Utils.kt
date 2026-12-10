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
fun <T> test(input: T, expected: T) {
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
operator fun Coord.plus(other: Coord): Coord = add(this, other)
fun diff(a: Coord, b: Coord) : Dir = Coord(a.first - b.first, a.second - b.second)
operator fun Coord.minus(other: Coord) : Dir = diff(this, other)
fun rotate90(dir: Dir) :  Dir = Dir(dir.second, dir.first)
fun manhattan(a: Coord, b: Coord): Int = abs(a.first - b.first) + abs(a.second - b.second)
operator fun Coord.compareTo(b: Pair<Int, Int>): Int =
    compareValuesBy(this, b, { it.first }, { it.second })
val directions = listOf(
    0 to -1 // up
    ,0 to 1 // down
    ,-1 to 0 // left
    ,1 to 0 // right
)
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
fun <T> Iterable<T>.split(delim: T): List<List<T>> {
    return sequence {
        val currentList = mutableListOf<T>()
        for (elem in this@split) {
            if (elem == delim) {
                yield(currentList.toList())
                currentList.clear()
            } else {
                currentList.add(elem)
            }
        }
        yield(currentList.toList())
    }.toList()
}

fun <T> product(vararg iterables: List<T>): Sequence<List<T>> = sequence {

    require(iterables.map { it.size.toLong() }.reduce(Long::times) <= Int.MAX_VALUE) {
        "Cartesian product function can produce result whose size does not exceed Int.MAX_VALUE"
    }

    val numberOfIterables = iterables.size
    val lstLengths = ArrayList<Int>()
    val lstRemaining = ArrayList(listOf(1))

    iterables.reversed().forEach {
        lstLengths.add(0, it.size)
        lstRemaining.add(0, it.size * lstRemaining[0])
    }

    val nProducts = lstRemaining.removeAt(0)

    (0 until nProducts).forEach { product ->
        val result = ArrayList<T>()
        (0 until numberOfIterables).forEach { iterableIndex ->
            val elementIndex = product / lstRemaining[iterableIndex] % lstLengths[iterableIndex]
            result.add(iterables[iterableIndex][elementIndex])
        }
        yield(result.toList())
    }
}

/**
 * Some matrix functions
 */
// mirror a 2d (row-first) matrix across the diagonal
fun <T> List<List<T>>.transpose() : List<List<T>> =
    (this[0].indices).map { j -> (this.indices).map { i -> this[i][j] } }
// mirror a 2d (row-first) matrix across the horizontal axis
fun <T> List<List<T>>.flip() : List<List<T>> =
    this.reversed()
// rotate a 2d (row-first) matrix 90 degrees clockwise
fun <T> List<List<T>>.rotate() = this.flip().transpose()
// generate all orientations in D_8 by rotation and mirroring
fun <T> List<List<T>>.allOrientations() : List<List<List<T>>> {
    val rots = generateSequence(this) { it.rotate() }
        .take(4)
        .toList()
    val refls = rots.map { it.flip() }
    return rots + refls
}

/**
 * Graph functions
 */
typealias Graph<T> = Map<T, Set<T>>

// Returns a map of distances from source
fun <T> dijkstra(graph: Graph<T>, source: T) : Map<T, Int> {
    val q = mutableListOf<T>()
    val dist: MutableMap<T, Int> = mutableMapOf()

    q.add(source)
    dist[source] = 0
    while (q.isNotEmpty()) {
        val u = q.filter { dist.contains(it) }.minBy { dist[it]!! }
        q.remove(u)
        for (v in graph[u]!!) {
            val alt = dist[u]!! + 1
            if (!dist.contains(v) || alt < dist[v]!!) {
                dist[v] = alt
                q.add(v)
            }
        }
    }
    return dist.toMap()
}
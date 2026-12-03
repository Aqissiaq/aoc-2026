import kotlin.math.min

val tests: List<Pair<List<String>,Int>> = listOf(
    (       "#.###\n" +
            ".##.#\n" +
            "##.##\n" +
            ".#.#.\n" +
            ".##.#\n").lines() to 1,

    (       "#...#..\n" +
            ".......\n" +
            "..#...#\n" +
            ".......\n" +
            "#...#..\n" +
            ".......\n" +
            "..#...#\n").lines() to 2,

    (       "#.#.#\n" +
            ".....\n" +
            "#.#.#\n" +
            ".....\n" +
            "#.#.#\n").lines() to 5,

    (       "#####\n" +
            "#####\n" +
            "#####\n" +
            "#####\n" +
            "#####\n").lines() to 30
)

val tests2: List<Pair<List<String>,Int>> = listOf(
    (       ".#...\n" +
            "....#\n" +
            ".....\n" +
            "#....\n" +
            "...#.\n").lines() to 1,

    (       "#..#..#\n" +
            ".......\n" +
            ".......\n" +
            "#..#..#\n" +
            ".......\n" +
            ".......\n" +
            "#..#..#\n").lines() to 6,

    (       "..#....\n" +
            "....#..\n" +
            ".#....#\n" +
            "...#...\n" +
            "#....#.\n" +
            "..#....\n" +
            "....#..\n").lines() to 6,

    (       "#######\n" +
            "#######\n" +
            "#######\n" +
            "#######\n" +
            "#######\n" +
            "#######\n" +
            "#######\n").lines() to 196
)

typealias Coord = Pair<Int,Int>
fun main() {
    fun Set<Coord>.hasSquare(corner: Coord, size: Int, rot: Int = 0) : Boolean =
        this.contains(corner.first + size to corner.second + rot)
                && this.contains(corner.first - rot to corner.second + size)
                && this.contains(corner.first + size - rot to corner.second + size + rot)

    fun List<String>.toGrid() : Set<Coord> = flatMapIndexed { y, row ->
        row.mapIndexed { x, c ->
            if (c == '#') x to y else null }
    }.filterNotNull().toSet()

    fun part1(input: List<String>): Int {
        val grid: Set<Coord> = input.toGrid()
        val bound = min(input.first().length, input.size)

        var count = 0
        for (tree in grid) {
            for (size in 1..bound) {
                if (grid.hasSquare(tree, size)) {
                    count++
                }
            }
        }
        return count
    }

    fun part2(input: List<String>): Int {
        val grid: Set<Coord> = input.toGrid()
        val bound = min(input.first().length, input.size)

        var count = 0
        for (tree in grid) {
            for (size in 1..bound) {
                for (rot in 0..bound) {
                    if (grid.hasSquare(tree, size, rot)) {
                        count++
                    }
                }
            }
        }
        return count
    }

    for ((input, answer) in tests) {
        test(part1(input), answer)
    }
    for ((input, answer) in tests2) {
        test(part2(input), answer)
    }

    val input = readInput(3)
    part1(input).println()
    part2(input).println()
}

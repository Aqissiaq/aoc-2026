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

fun main() {
    fun Set<Coord>.hasSquare(corner: Coord, size: Int, rot: Int = 0) : Boolean =
        this.contains(corner.first + size to corner.second + rot)
                && this.contains(corner.first - rot to corner.second + size)
                && this.contains(corner.first + size - rot to corner.second + size + rot)

    fun part1(input: List<String>): Int {
        val grid: Set<Coord> = input.toGrid()
        val bound = min(input.first().length, input.size)

        return grid.sumOf { tree ->
            (1..< bound).count { size ->
                grid.hasSquare(tree, size)
            }
        }
    }

    fun part2(input: List<String>): Int {
        val grid: Set<Coord> = input.toGrid()
        val bound = min(input.first().length, input.size)

        return grid.sumOf { tree ->
            (1..< bound).sumOf { size ->
                (0..< bound).count { rot ->
                    grid.hasSquare(tree, size, rot)
                }
            }
        }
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

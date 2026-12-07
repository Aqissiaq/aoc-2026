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
    fun diff(a: Coord, b: Coord) : Dir = Coord(a.first - b.first, b.second - a.second)

    fun Set<Coord>.hasSquare(topLeft: Coord, topRight: Coord) : Boolean {
        val edge = rotate90(diff(topLeft, topRight))
        return this.contains(add(topLeft, edge)) && this.contains(add(topRight, edge))
    }

    fun part1(input: List<String>): Int {
        val grid: Set<Coord> = input.toGrid()

        return grid.sumOf { topLeft ->
            grid.filter{ it.second == topLeft.second &&  it.first > topLeft.first }
                .count { grid.hasSquare(topLeft, it) }
        }
    }

    fun part2(input: List<String>): Int {
        val grid: Set<Coord> = input.toGrid()

        return grid.sumOf { topLeft ->
            grid.filter{ it.second >= topLeft.second &&  it.first > topLeft.first }
                .count { grid.hasSquare(topLeft, it) }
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

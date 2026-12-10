fun main() {
    fun List<String>.toBoard() : Map<Coord, Char>  = this.flatMapIndexed { y, row ->
        row.mapIndexed { x, c -> Coord(x, y) to c }
    }.toMap()

    fun Map<Coord, Char>.buildGraph() : Graph<Coord> =
        this.filter { it.value != '#' }.keys.associateWith { pos ->
            directions.map { pos + it }.filter { this[it] != '#' }.toSet()
        }

    fun List<String>.toGraph() = this.toBoard().buildGraph()

    fun part1(input: List<String>): List<Long> {
        fun solveOne(map: Map<Coord, Char>): Long {
            val robots = map.filterValues { it == '@' }.keys
            val shelters = map.filterValues { it == 'S' }.keys
            val graph = map.buildGraph()

            return robots.sumOf { r ->
                dijkstra(graph, r).filter { it.key in shelters }.minBy { it.value }.value
            }.toLong()
        }
        return input.split("").map { solveOne(it.toBoard()) }
    }

    fun part2(input: List<String>): List<Long> {
        fun solveOne(map: Map<Coord, Char>): Int {
            val neighbors = map.buildGraph()
            val robots = map.filterValues { it == '@' }.keys.toList()
            val shelters = map.filterValues { it == 'S' }.keys.toList()

            val distToShelters = shelters.map {dijkstra(neighbors, it) }

            // A* on implicit graph
            fun pathLength(cameFrom: Map<List<Coord>, List<Coord>>, end: List<Coord>): Int {
                var p = 0
                var current = end
                while (current in cameFrom.keys) {
                    current = cameFrom[current]!!
                    p++
                }
                return p
            }

            fun h(s: List<Coord>): Int =
                s.maxOf { p -> shelters.indices.mapNotNull { distToShelters[it][p] }.min() }

            val openSet = mutableSetOf<List<Coord>>(robots)
            val gScore = mutableMapOf<List<Coord>, Int>(robots to 0)
            val fScore = mutableMapOf<List<Coord>, Int>(robots to h(robots))
            val cameFrom = mutableMapOf<List<Coord>, List<Coord>>()

            while (openSet.isNotEmpty()) {
                val current: List<Coord> = openSet.minBy { fScore[it]!! }
                if (current.all { it in shelters }) {
                    return pathLength(cameFrom, current)
                }
                openSet.remove(current)
                val currentNeighbors = directions.map { dir ->
                    current.map{if (it + dir in neighbors[it]!!) it + dir else it}
                }
//                println("$current has neighbors:")
//                currentNeighbors.forEach { println("\t$it") }
                for (neighbor in currentNeighbors) {
                    val tentativeG = gScore[current]!! + 1
                    if (tentativeG < (gScore[neighbor] ?: Int.MAX_VALUE)) {
                        cameFrom[neighbor] = current
                        gScore[neighbor] = tentativeG
                        fScore[neighbor] = tentativeG + h(neighbor)
                        openSet.add(neighbor)
                    }
                }
            }
            return -1
        }
        return input.split("").map { solveOne(it.toBoard()).toLong() }
    }

    val testInput = readInput(10, test=true)
    //test(part1(testInput),listOf(28L,36,48))
    test(part2(testInput),listOf(21L,16,34))
    println("Test succeeded")

    val input = readInput(10)
    part1(input).reduce(Long::times).println()
    part2(input).reduce(Long::times).println()
}

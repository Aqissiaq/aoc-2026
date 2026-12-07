fun main() {
    fun parseOne(input: String) : Pair<Int, List<Int>> {
        val (fst, connections) = input.split("-")
        return Pair(fst.toInt(), connections.split(",").map { it.toInt() } )
    }

    fun dijkstra(graph: Map<Int, Set<Int>>, source: Int) : Map<Int, Int> {
        val q = mutableListOf<Int>()
        val dist: MutableMap<Int, Int> = mutableMapOf()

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

    fun List<Int>.allEqual() = this.all { it == this.first() }

    fun buildGraph(input: List<String>) : Map<Int, Set<Int>> {
        val connections : MutableMap<Int, Set<Int>> = mutableMapOf()
        for (line in input) {
            val (fst, conn) = parseOne(line)
            for (c in conn) {
                connections.compute(fst) { _, v -> v?.plus(c) ?: setOf(c) }
                connections.compute(c) { _, v -> v?.plus(fst) ?: setOf(fst) }
            }
        }
        return connections.toMap()
    }

    fun part1(input: List<String>): Int {
        val graph = buildGraph(input)
        val corners = graph.filter { it.value.size == 2 }.keys
        val distances = graph.keys.map { mapOf(it to dijkstra(graph, it)) }
            .reduce { acc, map ->
                acc + map
            }

        // The center is the (unique) light whose distance to all four corners is the same
        return graph.filter { light ->
            corners.map { corner ->
                distances[corner]!![light.key]!!
            }.allEqual()
        }.keys.toList().first()
    }

    fun Map<Int, Map<Int, Int>>.lookup(source: Int, target: Int) =
        this[source]!![target]!!

    fun List<List<Int>>.coordOf(needle: Int) : Coord = indices.firstNotNullOfOrNull { row ->
        val col = this[row].indexOf(needle)
        if (col == -1) null else Coord(col, row)
    }!!

    fun part2(input: List<String>, test: Boolean = false) : Coord {
        val graph = buildGraph(input)
        val corners = graph.filter { it.value.size == 2 }.keys
        val distance = graph.keys.map { mapOf(it to dijkstra(graph, it)) }
            .reduce { acc, map ->
                acc + map
            }

        // pick an arbitrary corner and one of its neighboring corners and designate them the top of the grid
        val topLeft = corners.first()
        val topRight: Int = corners.minus(topLeft)
            .minBy { distance.lookup(topLeft, it) }

        // construct grid by distances to top left and top right corner
        // sum stays constant across rows, and distance to the leftmost corner increases across columns
        val grid = graph.keys
            .groupBy{ distance.lookup(it, topLeft) + distance.lookup(it, topRight) }
            .toSortedMap()
            .map { (_, v) -> v.sortedBy { distance.lookup(it, topLeft) }}
            .toList()

        val p1 = if (test) Pair(11, 20) else Pair(47, 30)
        val p2 = if (test) Pair(10, 22) else Pair(29, 59)
        val p3 = if (test) Pair(12, 20) else Pair(56, 35)
        val target = if (test) 7 else 2026

        // try all orientations and see if it is offset by a fixed vector
        for (orientation in grid.allOrientations()) {
            val offset1 = diff(p1, orientation.coordOf(1))
            val offset2 = diff(p2, orientation.coordOf(2))
            val offset3 = diff(p3, orientation.coordOf(3))

            if (offset1 == offset2 && offset2 == offset3) {
                return add(orientation.coordOf(target), offset1)
            }
        }
        return Pair(-1, -1)
    }

    val testInput = readInput(6, test=true)
    test(part1(testInput),6)
    test(part2(testInput, test = true),Pair(12,22))

    val input = readInput(6)
    part1(input).println()
    part2(input).println()
}

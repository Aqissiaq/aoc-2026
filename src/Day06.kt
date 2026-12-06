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

    fun findCandidates(distances: Map<Int, Map<Int, Int>>, waypoints: List<Pair<Int, Coord>>, target: Int): List<Coord> {
        val waypointDists = waypoints.map { (id, p) ->
            val d = distances[id]!![target]
            Pair(p, d)
        }

        return (0..100).flatMap { x ->
            (0..100).mapNotNull { y ->
                if (waypointDists.all { (p, d) ->
                        manhattan(x to y, p) == d})
                    Pair(x, y)
                else
                    null
            }
        }
    }

    // restart again?
    // 1. identify one corner (done)
    // 2. identify another (non-diagonal) corner (also done)
    // 3. determine grid positions by distance from two corners?
    // 3a. mathssss
    // 4. now that we have a grid, try to rotate and flip it

    fun part2(input: List<String>, test: Boolean = false): Int {
        val graph = buildGraph(input)
        val corners = graph.filter { it.value.size == 2 }.keys
        val distances = graph.keys.map { mapOf(it to dijkstra(graph, it)) }
            .reduce { acc, map ->
                acc + map
            }

        val target = if (test) 7 else 2026
        val d1 = distances[1]!![target]
        val d2 = distances[2]!![target]
        val d3 = distances[3]!![target]

        val p1 = if (test) Pair(11, 20) else Pair(47, 30)
        val p2 = if (test) Pair(10, 22) else Pair(29, 59)
        val p3 = if (test) Pair(12, 20) else Pair(56, 35)

        findCandidates(distances, listOf(1 to p1, 2 to p2, 3 to p3), target).forEach {
            println("${it.first},${it.second}")
        }
    return 1
    }


    val testInput = readInput(6, test=true)
    test(part1(testInput),6)
    test(part2(testInput, test = true),1)

    val input = readInput(6)
    part1(input).println()
    part2(input).println()
}

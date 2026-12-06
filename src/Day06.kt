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

    fun part1(input: List<String>): Int {
        val connections : MutableMap<Int, Set<Int>> = mutableMapOf()
        for (line in input) {
            val (fst, conn) = parseOne(line)
            for (c in conn) {
                connections.compute(fst) { _, v -> v?.plus(c) ?: setOf(c) }
                connections.compute(c) { _, v -> v?.plus(fst) ?: setOf(fst) }
            }
        }

        val corners = connections.filter { it.value.size == 2 }.keys
        val distances = connections.keys.map { mapOf(it to dijkstra(connections, it)) }
            .reduce { acc, map ->
                acc + map
            }

        // The center is the (unique) light whose distance to all four corners is the same
        return connections.filter { light ->
            corners.map { corner ->
                distances[corner]!![light.key]!!
            }.allEqual()
        }.keys.toList().first()
    }

    fun part2(input: List<String>): Int {
        return 1
    }

    val testInput = readInput(6, test=true)
    test(part1(testInput),6)
    test(part2(testInput),1)

    val input = readInput(6)
    part1(input).println()
    //part2(input).println()
}

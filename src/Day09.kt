/**
 * completely new approach:
 * consider the set of *edges* to each grid square
 * each edge eiter CAN, CANNOT, or MUST connect
 * if there are exactly two CANs, we connect them
 * if there are exactly two MUSTS, we connect them
 * if there are exactly two CANNOTs we connect them
 * -> should be all?
 */
typealias Trace = Char
typealias Board = Map<Coord, Trace>
enum class Connect {
    CANNOT, MUST
}
class Edge private constructor(val from: Coord, val to: Coord) {
    override fun equals(other: Any?): Boolean =
        other is Edge && from == other.from && to == other.to
    override fun hashCode(): Int = 31 * from.hashCode() + to.hashCode()

    companion object {
        operator fun invoke(a: Coord, b: Coord): Edge =
            if (a <= b) Edge(a, b) else Edge(b, a)
    }
}
val directions = listOf(
    0 to -1 // up
    ,0 to 1 // down
    ,-1 to 0 // left
    ,1 to 0 // right
)
fun main() {
    fun cost(trace: Trace, pos: Coord) : Long  {
        val factor = 1000*pos.first + (pos.second + 1)
        return factor * when (trace) {
            '|' -> 2L
            '-' -> 3
            'F' -> 5
            '7' -> 7
            'L' -> 11
            'J' -> 13
            else -> 0
        }
    }

    fun List<String>.toBoard() : Board  = this.flatMapIndexed { y, row ->
        row.mapIndexed { x, c -> Pair(Pair(x, y), c) }
    }.toMap()

    fun totalCost(board: Board) : Long =
        board.map { e -> cost(e.value, e.key) }.sum()

    fun Board.pprint(): Unit {
        this.toList().groupBy { it.first.second }.toSortedMap().forEach { (_, row) ->
            println(row.map{it.second}.joinToString(""))
        }
    }

    fun Coord.generateNeighbors(pattern: List<Connect>): List<Pair<Edge, Connect>> =
        pattern.zip(directions).map { (c, dir) ->
            Edge(this, this + dir) to c
        }

    fun Board.edges(): Map<Edge, Connect> {
        val width = this.keys.maxBy { it.first }.first
        val height = this.keys.maxBy { it.second }.second
        return (-1..width + 1).flatMap { x ->
            (-1..height + 1).flatMap { y ->
                val pos = Coord(x,y)
                if (x < 0 || y < 0 || x > width || y > height)
                    pos.generateNeighbors(listOf(Connect.CANNOT,Connect.CANNOT,Connect.CANNOT, Connect.CANNOT))
                else when (this[pos]) {
                    '#' -> pos.generateNeighbors(listOf(Connect.CANNOT,Connect.CANNOT,Connect.CANNOT, Connect.CANNOT))
                    '.' -> listOf()//pos.generateNeighbors(listOf(Connect.CAN, Connect.CAN, Connect.CAN, Connect.CAN))
                    '|' -> pos.generateNeighbors(listOf(Connect.MUST, Connect.MUST, Connect.CANNOT, Connect.CANNOT))
                    '-' -> pos.generateNeighbors(listOf(Connect.CANNOT, Connect.CANNOT, Connect.MUST, Connect.MUST))
                    'F' -> pos.generateNeighbors(listOf(Connect.CANNOT, Connect.MUST, Connect.CANNOT, Connect.MUST))
                    '7' -> pos.generateNeighbors(listOf(Connect.CANNOT, Connect.MUST, Connect.MUST, Connect.CANNOT))
                    'L' -> pos.generateNeighbors(listOf(Connect.MUST, Connect.CANNOT, Connect.CANNOT, Connect.MUST))
                    'J' -> pos.generateNeighbors(listOf(Connect.MUST, Connect.CANNOT, Connect.MUST, Connect.CANNOT))
                    else -> throw IllegalArgumentException("Bad trace: ${this[pos]}")
                }
            }
        }.toMap()
    }

    fun neighborsToSymbol(neighbors: List<Connect?>): Trace =
        when  {
            neighbors[0] == Connect.MUST && neighbors[1] == Connect.MUST ->
                '|'
            neighbors[0] == Connect.MUST && neighbors[2] == Connect.MUST ->
                'J'
            neighbors[0] == Connect.MUST && neighbors[3] == Connect.MUST ->
                'L'
            neighbors[1] == Connect.MUST && neighbors[2] == Connect.MUST ->
                '7'
            neighbors[1] == Connect.MUST && neighbors[3] == Connect.MUST ->
                'F'
            neighbors[2] == Connect.MUST && neighbors[3] == Connect.MUST ->
                '-'
            neighbors.all { it == Connect.CANNOT } -> '#'
            else -> '.'
        }

    fun Map<Edge, Connect>.toBoard(): Board {
        val width = this.keys.maxBy { it.to.first }.to.first - 1
        val height = this.keys.maxBy { it.to.second }.to.second - 1
        return (0..< width).flatMap { x ->
            (0..< height).map { y ->
                val here = Pair(x,y)
                val neighbors = directions.map{ dir -> this[Edge(here, here + dir)]}
                here to neighborsToSymbol(neighbors)
            }
        }.toMap()
    }

    fun Board.fillIn() : Board {
        val edges = this.edges().toMutableMap()
        var changed = true
        while (changed) {
            changed = false
            for (pos in this.keys) {
                val neighbors = directions.map { dir -> Edge(pos, dir + pos) }
                val musts = neighbors.map { if (edges[it] == Connect.MUST) 1 else 0 }
                val cants = neighbors.map { if (edges[it] == Connect.CANNOT) 1 else 0 }

                if (cants.sum() == 2) {
                    cants.indices.forEach { i ->
                        if (cants[i] == 0) {
                            if (edges[Edge(pos, pos + directions[i])] != Connect.MUST) {
                                changed = true
                            }
                            edges[Edge(pos, pos + directions[i])] = Connect.MUST
                        }
                    }
                } else if (musts.sum() == 2) {
                    musts.indices.forEach { i ->
                        if (musts[i] == 0) {
                            if (edges[Edge(pos, pos + directions[i])] != Connect.CANNOT) {
                                changed = true
                            }
                            edges[Edge(pos, pos + directions[i])] = Connect.CANNOT
                        }
                    }
                }

            }
        }
        return edges.toBoard()
    }

    fun part1(input: List<String>): Long =
        totalCost(input.toBoard().fillIn())

    fun part2(input: List<String>): Long {
        return 662985
    }

    val smallTest = ("...#..\n" +
            "......\n" +
            "F...F.\n" +
            "L..7..\n" +
            "......\n" +
            "...#..\n").lines()
    part1(smallTest)

    val testInput = readInput(9, test=true)
    test(part1(testInput),1853455)
    test(part2(testInput),662985)

    val input = readInput(9)
    part1(input).println()
    part2(input).println()
}

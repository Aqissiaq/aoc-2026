import io.ksmt.KContext
import io.ksmt.expr.KRealNumExpr
import io.ksmt.solver.KSolverStatus
import io.ksmt.solver.z3.KZ3Solver
import kotlin.time.Duration.Companion.seconds

fun main() {

    fun parseCoord(test: String) : Coord {
        val (x, y) = test.split(",")
        return x.toInt() to y.toInt()
    }
    fun parseDir(test: String) : Dir {
        val (x, y) = test.split(",")
        return x.toInt() to y.toInt()
    }

    val input = readInput(7)
    val ctx = KContext()

    with(ctx) {
        KZ3Solver(this).use { solver ->
            for (instruction in input) {
                when {
                    instruction.contains("at") -> {
                        val (name, coord) = instruction.split(" is at ")
                        val xVar = mkConst("${name}_x", realSort)
                        val yVar = mkConst("${name}_y", realSort)
                        val (x, y) = parseCoord(coord)

                        solver.assert(xVar eq mkRealNum(x))
                        solver.assert(yVar eq mkRealNum(y))
                    }
                    instruction.contains("from") -> {
                        val (a, dir, b) = instruction.split(" is ", " from ")
                        val aXVar = mkConst("${a}_x", realSort)
                        val aYVar = mkConst("${a}_y", realSort)
                        val bXVar = mkConst("${b}_x", realSort)
                        val bYVar = mkConst("${b}_y", realSort)

                        val (dx, dy) = parseDir(dir)

                        solver.assert(aXVar eq (bXVar + mkRealNum(dx)))
                        solver.assert(aYVar eq (bYVar + mkRealNum(dy)))
                    }
                    instruction.contains("between") -> {
                        val (a, b, c) = instruction.split(" is between ", " and ")
                        val aXVar = mkConst("${a}_x", realSort)
                        val aYVar = mkConst("${a}_y", realSort)
                        val bXVar = mkConst("${b}_x", realSort)
                        val bYVar = mkConst("${b}_y", realSort)
                        val cXVar = mkConst("${c}_x", realSort)
                        val cYVar = mkConst("${c}_y", realSort)

                        solver.assert(aXVar eq ((bXVar + cXVar) / mkRealNum(2)))
                        solver.assert(aYVar eq ((bYVar + cYVar) / mkRealNum(2)))
                    }
                }
            }

            val sat = solver.check(1.seconds)
            if (sat == KSolverStatus.UNSAT) {
                throw IllegalStateException("The model was unsatisfiable")
            }
            val model = solver.model()
            val shovelX = model.eval(mkConst("SHOVEL_x", realSort)) as KRealNumExpr
            val shovelY = model.eval(mkConst("SHOVEL_y", realSort)) as KRealNumExpr
            println("SHOVEL at ${shovelX.numerator},${shovelY.numerator}")

            val xX = model.eval(mkConst("X_x", realSort)) as KRealNumExpr
            val xY = model.eval(mkConst("X_y", realSort)) as KRealNumExpr
            println("X at ${xX.numerator},${xY.numerator}")
        }
    }
}

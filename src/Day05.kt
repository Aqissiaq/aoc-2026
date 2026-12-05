typealias State = Long

fun main() {
    fun State.pushButton(button: String) : State {
        val res = when {
            button == "bksp" ->
                this.toString().toDigits().dropLast(1).fromDigits()

            button == "oct" ->
                // toString takes a radix - neat!
                this.toString(8).toDigits().fromDigits()

            button.startsWith("*") ->
                this * button.drop(1).toLong()

            button.startsWith("/") ->
                this / button.drop(1).toLong()

            button.contains("->") -> {
                val (from, to) = button.split("->")
                this.toString().toDigits()
                    .map { if (it == from.toInt()) to.toInt() else it }
                    .fromDigits()
            }

            button.toLongOrNull() != null ->
                this.toString().toDigits().plus(button.toInt()).fromDigits()
            else -> throw IllegalArgumentException("Unknown button")
        }
        // no change if the result has more than 4 digits
        if (res.toString().length > 4) return this
        return res
    }

    fun buttons(input: String) : List<String> =
        input.replace(Regex("""[\[\]]"""), "")
            .split(" ")

    fun part1(input: String): Long {
        val buttons = buttons(input)
        val reached = mutableSetOf<Long>(0)
        repeat (3) {
            val newNums = mutableSetOf<Long>()
            for (st in reached) {
                for (b in buttons) {
                    val new = st.pushButton(b)
                    if (!reached.contains(new)) {
                        //println("New number: $st -[$b]-> $new")
                        newNums += new
                    }
                }
            }
            if (newNums.isEmpty()) return reached.sum()
            reached += newNums
        }
        return reached.sum()
    }

    fun part2(input: String) : Long {
        val buttons = buttons(input)
        val reached = mutableSetOf<Long>(0L)
        while (true) {
            val newNums = mutableSetOf<Long>()
            for (st in reached) {
                for (b in buttons) {
                    val new = st.pushButton(b)
                    if (!reached.contains(new)) {
                        //println("New number: $st -[$b]-> $new")
                        newNums += new
                    }
                }
            }
            if (newNums.isEmpty()) return reached.sum()
            reached += newNums
        }
    }

    val testInput = readInput(5, test=true).first()
    test(part1(testInput),4268)
    test(part2(testInput),35332647)

    val input = readInput(5).first()
    part1(input).println()
    part2(input).println()
}

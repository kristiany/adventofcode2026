
fun main() {
    forLinesIn("day01/input.txt") { input ->
        val ws = input.map { it.toLong() }
            .sorted()
            .groupBy { k -> k }
            .map { it.key to it.value }
            .sortedBy { it.second.size }
        val result1 = ws
            .takeLast(3)
            .map { it.first }
            .reduce(Long::times)

        println("Part 1: $result1")

        val result2 = ws
            .take(3)
            .map { it.first }
            .reduce(Long::times)
        println("Part 2: $result2")
    }
}


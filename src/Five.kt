import java.util.LinkedList

fun main() {
    forLinesIn("day05/input.txt") { input ->
        val buttons = input.toList().first().trim()
            .replace("[", "")
            .replace("]", "")
            .split(Regex("\\s+"))
            .toList()
        println(buttons)

        val nrs = combos(buttons)
        //println(nrs)
        println("Part 1: ${nrs.sum()}")

        val nrs2 = bfs(buttons)
        //println(nrs2)
        println("Part 2: ${nrs2.sum()}")

    }

}

fun press(b: String, input: Int): Int {
    if ("bksp" == b) {
        if (input < 10) return 0
        return input.toString().dropLast(1).toInt()
    }
    if ("oct" == b) {
        return input.toString(8).toInt()
    }
    if (b.contains("->")) {
        val from = b.split("->").first()
        val to = b.split("->").last()
        return input.toString().replace(from, to).toInt()
    }
    if (b.contains("/")) {
        val denom = b.replace("/", "").toInt()
        return input / denom
    }
    if (b.contains("*")) {
        val factor = b.replace("*", "").toInt()
        return input * factor
    }
    if (input == 0) return b.toInt()
    return (input.toString() + b).toInt()
}

fun combos(buttons: List<String>): List<Int> {
    val cs = buttons.flatMap { a -> buttons.flatMap { b -> buttons.map { listOf(a, b, it) } } }
        .distinct()
    //println(cs)
    return cs.map { presses ->
        presses.fold(0) { acc, n -> press(n, acc) }
    }.distinct()
}

fun bfs(buttons: List<String>): Set<Int> {

    data class Node(val b: String, val nr: Int)
    val result = HashSet<Int>()
    val q = LinkedList(buttons.map { Node(it, 0) })

    while (!q.isEmpty()) {
        val node = q.pop()
        val res = press(node.b, node.nr)
        if (res > 9999)
            continue
        val added = result.add(res)
        if (added)
            q.addAll(buttons.map { Node(it, res) })
    }
    return result
}


fun main() {
    forLinesIn("day06/input.txt") { input ->
        val lights = input.map {
            val id = it.split("-").first().toInt()
            val connections = it.split("-").last().split(",")
                .map { nr -> nr.toInt() }
                .toList()
            Light(id, connections)
        }.toList()
        println(lights)
        val graph = HashMap<Int, Set<Int>>()
        for (light in lights) {
            //println("light $light")
            graph[light.id] = if (graph.containsKey(light.id)) {
                val newSet = HashSet(graph[light.id]!!)
                newSet.addAll(light.connects)
                newSet
            }
            else
                HashSet<Int>(light.connects)
            for (connect in light.connects) {
                if (graph.containsKey(connect)) {
                    //println("  graph ${graph[connect]}")
                    val newSet = HashSet(graph[connect]!!)
                    newSet.add(light.id)
                    graph[connect] = newSet
                    //println("  update graph[$connect] = $newSet")
                }
                else {
                    graph[connect] = HashSet(listOf(light.id))
                    //println("  new graph[$connect] = ${light.id}, res ${graph[connect]}")
                }
            }
        }
        //println("graph $graph")
        //println("nrs: ${graph.keys.sorted()}")

        val coords = coords(graph)
        //println(coords)
        /*for (y in coords.map { it.key.second }.min() .. coords.map { it.key.second }.max()) {
            for (x in coords.map { it.key.first }.min() .. coords.map { it.key.first }.max()) {
                print(if (coords.containsKey(x to y)) coords[x to y] else "-")
            }
            println()
        }*/

        val w = coords.maxOf { it.key.first } + 1
        val h = coords.maxOf { it.key.second } + 1
        println("w $w, h $h")

        val mid = coords[w / 2 to h / 2]!!
        println("Part 1: $mid")

        // TEST coords
        /*val goal1 = 11 to 20
        val goal2 = 10 to 22
        val goal3 = 12 to 20
        val goalId = 7*/

        // PROD coords
        val goal1 = 47 to 30
        val goal2 = 29 to 59
        val goal3 = 56 to 35
        val goalId = 2026

        val goal = findGoalId(coords, goal1, goal2, goal3, goalId, w, h)
        println("Part 2: pos of $goalId - ${goal.first},${goal.second}")
    }

}

private fun findGoalId(
    coords: Map<Pair<Int, Int>, Int>,
    goal1: Pair<Int, Int>,
    goal2: Pair<Int, Int>,
    goal3: Pair<Int, Int>,
    goalId: Int,
    w: Int,
    h: Int
): Pair<Int, Int> {

    var rotations = checkRotations(coords, goal1, goal2, goal3, goalId, w, h)
    if (rotations != null) return rotations
    println("flip horizontal")
    rotations = checkRotations(flipHz(coords, w, h), goal1, goal2, goal3, goalId, w, h)
    if (rotations != null) return rotations
    println("flip vertical")
    rotations = checkRotations(flipVt(coords, w, h), goal1, goal2, goal3, goalId, w, h)
    if (rotations != null) return rotations
    throw IllegalStateException("Na-a!")
}

private fun checkRotations(
    coords: Map<Pair<Int, Int>, Int>,
    goal1: Pair<Int, Int>,
    goal2: Pair<Int, Int>,
    goal3: Pair<Int, Int>,
    goalId: Int,
    w: Int,
    h: Int
): Pair<Int, Int>? {
    var cs = coords
    for (i in 0..3) {
        println("test rotation $i")
        val pos1 = cs.entries.first { it.value == 1 }.key
        val pos2 = cs.entries.first { it.value == 2 }.key
        val pos3 = cs.entries.first { it.value == 3 }.key
        val nv = goal1.first - pos1.first to goal1.second - pos1.second
        println(" vector1 $pos1, nv $nv")
        if (pos2.first + nv.first == goal2.first
            && pos2.second + nv.second == goal2.second
            && pos3.first + nv.first == goal3.first
            && pos3.second + nv.second == goal3.second
        ) {
            val goalP = cs.entries.first { it.value == goalId }.key
            return goalP.first + nv.first to goalP.second + nv.second
        }

        cs = rotate(cs, w, h)

    }
    return null
}

fun rotate(coords: Map<Pair<Int, Int>, Int>, w: Int, h: Int): Map<Pair<Int, Int>, Int> {
    val rotated = HashMap<Pair<Int, Int>, Int>()
    for (y in 0..<h) {
        for (x in 0..<w) {
            rotated[y to x] = coords[x to y]!!
        }
    }
    return rotated
}

fun flipHz(coords: Map<Pair<Int, Int>, Int>, w: Int, h: Int): Map<Pair<Int, Int>, Int> {
    val flipped = HashMap<Pair<Int, Int>, Int>()
    for (y in 0..<h) {
        for (x in 0..<w) {
            flipped[w - x - 1 to y] = coords[x to y]!!
        }
    }
    return flipped
}

fun flipVt(coords: Map<Pair<Int, Int>, Int>, w: Int, h: Int): Map<Pair<Int, Int>, Int> {
    val flipped = HashMap<Pair<Int, Int>, Int>()
    for (y in 0..<h) {
        for (x in 0..<w) {
            flipped[x to h - y - 1] = coords[x to y]!!
        }
    }
    return flipped
}

fun coords(g: Map<Int, Set<Int>>): Map<Pair<Int, Int>, Int> {
    val res = HashMap<Pair<Int, Int>, Int>()
    val corners = g.filter { it.value.size == 2 }.toList()
    val edges = g.filter { it.value.size == 3 }.toMap()
    val visited = HashSet<Int>()
    var cur = corners.first().first
    visited.add(cur)
    res[0 to 0] = cur
    var x = 0
    var y = 0
    // Upper edge to the right
    var cornersLeft = corners.map { it.first }.filter { ! visited.contains(it) }.toSet()
    while (!cornersLeft.contains(cur)) {
        println("  ${g[cur]!!}")
        val enr = g[cur]!!.first { !visited.contains(it) && (edges.containsKey(it) || cornersLeft.contains(it)) }
        visited.add(enr)
        cur = enr
        ++x
        res[x to y] = cur
    }
    // Left edge downwards
    cornersLeft = corners.map { it.first }.filter { ! visited.contains(it) }.toSet()
    while (!cornersLeft.contains(cur)) {
        val enr = g[cur]!!.first { !visited.contains(it) && (edges.containsKey(it) || cornersLeft.contains(it)) }
        visited.add(enr)
        cur = enr
        ++y
        res[x to y] = cur
    }
    // Lower edge to the left
    cornersLeft = corners.map { it.first }.filter { ! visited.contains(it) }.toSet()
    while (!cornersLeft.contains(cur)) {
        val enr = g[cur]!!.first { !visited.contains(it) && (edges.containsKey(it) || cornersLeft.contains(it)) }
        visited.add(enr)
        cur = enr
        --x
        res[x to y] = cur
    }
    // Left edge upwards
    while (cur != res[0 to 0]) {
        val enr = g[cur]!!.filter { !visited.contains(it) && edges.containsKey(it) }
        if (enr.isEmpty()) break
        visited.add(enr.first())
        cur = enr.first()
        --y
        res[x to y] = cur
    }

    // Inners
    val rightEdge = res.maxOf { it.key.first }
    val lowerEdge = res.maxOf { it.key.second }
    for (y in 1..<rightEdge) {
        for (x in 1..<lowerEdge) {
            var curLeft = res[x - 1 to y]!!
            var curUp = res[x to y - 1]!!
            val next = g[curLeft]!!.intersect(g[curUp]!!).subtract(visited).first()
            res[x to y] = next
            visited.add(next)
        }
    }

    return res
}

data class Light(val id: Int, val connects: List<Int>)

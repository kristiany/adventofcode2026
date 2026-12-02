
fun main() {
    forLinesIn("day02/input.txt") { input ->
        val program = input.first()
        val steps = traverse(program)
        println("Part 1: $steps")

        val steps2 = traverse(sort(program))
        println("Part 2: $steps2")
    }


}

fun sort(program: String): String {
    val p = "oygbvr"
    val sorted = program.toList().sortedBy { p.indexOf(it) }.reversed().joinToString("")
    //println("org $program -> sorted $sorted")
    return sorted
}

fun traverse(program: String): Int {
    val p = "roygbv"
    var reli = 0
    var steps = 0
    program.forEach { ins ->
        //println("ins $ins, reli $reli")
        val next = p.indexOf(ins)
        //println("  next $next")
        if (next <= reli) {
            steps += p.length - reli
            //println("  next < reli ($next < $reli), steps = $steps")
            reli = 0
        }
        steps += next - reli
        reli = next
        //println("  steps $steps, reli $reli")
    }
    return steps
}


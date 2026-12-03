
fun main() {
    forLinesIn("day03/input.txt") { input ->

        val map = input.toList()
        var squares = 0
        var rotated = 0
        for (y in 0..<map.size) {
            for (x in 0..<map.first().length) {
                if (map[y][x] == '#') {
                    squares += countSquares(x, y, map)
                    rotated += countRotated(x, y, map)
                }
            }
        }
        println("Part 1: $squares")

        println("Part 2: $rotated")

    }

}

fun countRotated(sx: Int, sy: Int, map: List<String>): Int {


    fun findRotation(x1: Int, y1: Int, x2: Int, y2: Int): Int {
        val dx = x2 - x1
        val dy = y2 - y1
        val corners = listOf(x2 - dy to y2 + dx, x1 - dy to y1 + dx)
            .filter {
                it.first >= 0 && it.first < map.first().length
                        && it.second >= 0 && it.second < map.size
            }
        return if (corners.size == 2 && corners
            .map { map[it.second][it.first] }
            .all { c -> c == '#' })
            1 else 0
    }
    var res = 0
    for (y in sy..<map.size) {
        for (x in sx + 1..<map.first().length) {
            if (map[y][x] == '#') {
                res += findRotation(sx, sy, x, y)
            }
        }
    }
    return res
}

fun countSquares(x: Int, y: Int, map: List<String>): Int {
    val xs = map[y].mapIndexed { i, c -> if (i > x && c == '#') i else null }.filterNotNull()
    val ys = map.mapIndexed { i, row -> if (i > y && row[x] == '#') i else null }.filterNotNull()
    //println("x = $x, y = $y, xs = $xs, ys = $ys")
    var squares = 0
    for (sx in xs) {
        for (sy in ys) {
            if (sy - y == sx - x && map[sy][sx] == '#') {
                ++squares
            }
        }
    }
    return squares
}

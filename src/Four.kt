fun main() {
    forLinesIn("day04/input.txt") { input ->

        val codes = input.toList()
        val res1 = codes.sumOf { code -> minIns(code) }
        println("Part 1: $res1")

        val res2 = minIns(codes.joinToString(""))
        println("Part 2: ${res2}")
    }
}

fun minIns(code: String): Int {
    //println("code $code")
    val mergeMap = HashMap<String, String?>()
    fun merge(a: String, b: String): String? {
        val cacheKey = "$a-$b"
        if (mergeMap.containsKey(cacheKey)) return mergeMap[cacheKey]
        var acc = ""
        for (i in a.indices) {
            if (i >= b.length) {
                acc += a.substring(i, a.length)
                break
            }
            if (a[i] != '?' && b[i] != '?' && a[i] != b[i]) return null
            acc += if (a[i] == '?') b[i] else a[i]
        }
        //println("  merge: $a - $b -> $acc")
        mergeMap[cacheKey] = acc
        return acc
    }

    fun compact(code: String): String {
        val maxLevel = code.length - 1
        var shortest = code
        for (level in maxLevel downTo 1) {
            val chunks = code.chunked(level)
            var merged = chunks.first()
            //println("level $level, chunks $chunks")
            var success = true
            for (i in 1..<chunks.size) {
                val maybeMerged = merge(merged, chunks[i])
                if (maybeMerged == null) {
                    success = false
                    break
                }
                merged = maybeMerged
            }
            if (success && merged.length < shortest.length) {
                shortest = merged
            }
        }
        return shortest
    }

    return compact(code).length
}

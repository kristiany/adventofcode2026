
fun main() {
    forLinesIn("day07/input.txt") { input ->

        val rules = input.toList()
        val ats = rules.filter { it.contains("at") }
            .map {
                val parts = it.split(Regex("\\s+"))
                val nrs = parts[3].split(Regex(","))
                N(parts[0], nrs[0].toInt() to nrs[1].toInt(), null, null, Type.AT)
            }.toList()
        val ns = rules.filter { ! it.contains("at") }
            .flatMap { line ->
            val parts = line.split(Regex("\\s+"))
            val from = parts[0]
            //println(line)
            if (line.contains("between")) {
                listOfNotNull(
                    N(from, null, parts[3], parts[5], Type.BETWEEN),
                    if (ats.any { it.from == parts[3] }) null
                    else N(parts[3], null, from, parts[5], Type.OTHER_END_OF),
                    if (ats.any { it.from == parts[5] }) null
                    else N(parts[5], null, from, parts[3], Type.OTHER_END_OF)
                )
            }
            else if (line.contains("from")) {
                val nrs = parts[2].split(",")
                val v = nrs[0].replace("+", "").toInt() to
                    nrs[1].replace("+", "").toInt()
                listOfNotNull(N(from, v, parts[4], null, Type.FROM),
                    if (ats.any { it.from == parts[4] }) null
                    else N(parts[4], -v.first to -v.second, from, null, Type.FROM_REVERSED))
            }
            else
                throw IllegalArgumentException("You erred!")
        }.toList()
        //println(ns)

        val m = (ats + ns).filter { ! setOf(Type.OTHER_END_OF, Type.FROM_REVERSED).contains(it.type) }
            .associateBy { it.from }
        val pos = find("SHOVEL", m)
        println("Part 1: ${pos.first},${pos.second}")


        val m2 = (ats + ns).groupBy { it.from }
            .mapValues { HashSet(it.value) }
            .toMutableMap()

        data class BetweenPartKey(
            val midpoint: String,
            val endpoint: String
        )
        val betweens = HashMap<Set<String>, ArrayList<String>>()
        val betweensPart = HashMap<BetweenPartKey, ArrayList<String>>()
        for (n in ns.filter { it.type == Type.BETWEEN }) {
            val key = setOf(n.a!!, n.b!!)
            if (! betweens.containsKey(key))
                betweens[key] = ArrayList()
            betweens[key]!!.add(n.from)
            betweensPart
                .getOrPut(BetweenPartKey(n.from, n.a)) { ArrayList() }
                .add(n.b)
            betweensPart
                .getOrPut(BetweenPartKey(n.from, n.b)) { ArrayList() }
                .add(n.a)
        }
        val betweenDuplicates = betweens.filter { it.value.size > 1 }.toMap()
        //println("between duplicates $betweenDuplicates")
        val betweenPartsDuplicates = betweensPart.filter { it.value.size > 1 }.toMap()
        //println("between parts duplicates $betweenPartsDuplicates")

        //println("before $m2")
        // Merge all equivalences together so the result does not depend on map iteration order.
        val parent = HashMap<String, String>()
        fun root(name: String): String {
            val p = parent[name] ?: return name
            if (p == name) return name
            val r = root(p)
            parent[name] = r
            return r
        }
        fun union(a: String, b: String) {
            val ra = root(a)
            val rb = root(b)
            if (ra == rb) return
            val keep = when {
                ra == "X" || rb == "X" -> "X"
                else -> minOf(ra, rb)
            }
            parent[if (keep == ra) rb else ra] = keep
        }
        fun mergeEquivalent(names: List<String>) {
            if (names.size > 1) names.drop(1).forEach { union(names.first(), it) }
        }
        betweenDuplicates.values.forEach(::mergeEquivalent)
        betweenPartsDuplicates.values.forEach(::mergeEquivalent)

        val mergedRules = HashMap<String, HashSet<N>>()
        for ((_, rulesForName) in m2) {
            for (rule in rulesForName) {
                val name = root(rule.from)
                mergedRules.getOrPut(name) { HashSet() }.add(
                    N(name, rule.v, rule.a?.let(::root), rule.b?.let(::root), rule.type)
                )
            }
        }
        m2.clear()
        m2.putAll(mergedRules)
        //println("substituted $m2")
        // Clean out similar betweens
        for (bwse in m2.filter { it.value.count { n -> n.type == Type.BETWEEN } > 1}) {
            val bw = bwse.value.filter { it.type == Type.BETWEEN }
            val updated = HashSet(bwse.value)
            for (i in 0..<bw.size - 1) {
                for (j in i + 1..<bw.size) {
                    val b1 = bw[i]
                    val b2 = bw[j]
                    // The normal equality is caught by equals in the set
                    if (b1.a == b2.b && b1.b == b2.a) {
                        updated.remove(b2)
                    }
                }
            }
            m2[bwse.key] = updated
        }
        var iteration = 0
        var added: Int
        do {
            added = applyRule6(m2)
            iteration++
            //println("Rule 6 iteration $iteration: added $added rules")
        } while (added > 0)
        //println("Rule 6 completed after $iteration iterations")

        /*
        println("FINAL")
        println("------------")
        m2.forEach { println(it) }
        println("------------")
        */

        val pos2 = findX(m2)
        println("Part 2: ${pos2.first},${pos2.second}")
    }
}


fun applyRule6(
    graph: MutableMap<String, HashSet<N>>
): Int {

    val allRules = graph.values.flatten()
    val betweens = allRules.filter {
        it.type == Type.BETWEEN
    }
    val froms = allRules.filter {
        (it.type == Type.FROM || it.type == Type.FROM_REVERSED) &&
                it.v != null &&
                it.a != null
    }
    // delta(A, B) means P(A) - P(B).
    val deltas = HashMap<Pair<String, String>, MutableSet<Pair<Int, Int>>>()

    fun addDelta(
        from: String,
        to: String,
        vector: Pair<Int, Int>
    ) {
        deltas.getOrPut(from to to) { HashSet() }.add(vector)
    }

    for (f in froms) {
        val v = f.v!!

        addDelta(f.from, f.a!!, v)
        addDelta(f.a, f.from, -v.first to -v.second)
    }

    val newRules = HashSet<N>()

    // Compair each pair of the BETWEEN-rules.
    for (i in betweens.indices) {
        for (j in i + 1 until betweens.size) {

            val m1 = betweens[i]
            val m2 = betweens[j]

            if (m1.from == m2.from) continue

            val a1 = m1.a!!
            val b1 = m1.b!!
            val a2 = m2.a!!
            val b2 = m2.b!!
            val endpointPairs = listOf(
                (a1 to a2) to (b1 to b2),
                (a1 to b2) to (b1 to a2)
            )

            for ((firstPair, secondPair) in endpointPairs) {
                val vectors1 = deltas[firstPair.first to firstPair.second]
                    ?: continue

                val vectors2 = deltas[secondPair.first to secondPair.second]
                    ?: continue

                val commonVectors = vectors1.intersect(vectors2)

                for (d in commonVectors) {

                    // M1 is d from M2
                    newRules.add(
                        N(
                            m1.from,
                            d,
                            m2.from,
                            null,
                            Type.FROM
                        )
                    )

                    // M2 is -d from M1
                    newRules.add(
                        N(
                            m2.from,
                            -d.first to -d.second,
                            m1.from,
                            null,
                            Type.FROM_REVERSED
                        )
                    )
                }
            }
        }
    }

    var added = 0
    for (rule in newRules) {
        val rules = graph.getOrPut(rule.from) { HashSet() }
        if (rules.add(rule)) {
            added++
        }
    }
    return added
}


fun find(what: String, m: Map<String, N>): Pair<Int, Int> {
    val cur = m[what]!!
    fun findRec(cur: N): Pair<Int, Int> {
        if (cur.type == Type.AT) {
            //println("  AT ${cur.v}")
            return cur.v!!
        }
        if (cur.type == Type.FROM) {
            val p = findRec(m[cur.a!!]!!)
            val actual = p.first + cur.v!!.first to p.second + cur.v.second
            //println("  FROM $cur, find p $p, actual $actual")
            return actual
        }
        if (cur.type == Type.BETWEEN) {
            val p1 = findRec(m[cur.a!!]!!)
            val p2 = findRec(m[cur.b!!]!!)
            val halfx = (p2.first - p1.first) / 2
            val halfy = (p2.second - p1.second) / 2
            val actual = p1.first + halfx to p1.second + halfy
            //println("  BETWEEN $cur p1 $p1, p2 $p2")
            //println("  halfx $halfx, halfy $halfy, actual $actual")
            return actual
        }
        throw IllegalArgumentException("Something wrong!")
    }
    return findRec(cur)
}

/*
https://www.reddit.com/r/adventofcode/comments/1yeuk5m/comment/19ts5hb0z7erk/
I did not solve this via any equation system, but rather extended the rules:

1. If a location is at specific coordinates, well then we know the coordinates.

2. If we know a location A's dx/dy to another location B with known coordinates, then we can work out the coordinates for A.

3. If we know location M is in the middle of A, B, and we know coordinates for two of those three locations, then we can work out the coordinates for the the third location.

4. Sometimes we find M1 is between A and B but also M2 is between A and B. Well, the coordinates for M1 and M2 are the same.

5. Similarly, sometimes we find M is between A1 and B and M is also between A2 and B. Once more we can conclude that the coordinates for A1 and A2 are the same.

6. There are cases where M1 is between A1 and B1, coordinates for M1 are known but not necessarily for A1 and B1. Another rules state that A1 is dx1/dy1 from A2 and B1 is dx2/dy2 from B2. If dx1==dx2 and dy1==dy2 and there is a rule that states M2 is between A2 and B2, then M1 is dx1/dy1 from M2. Think of it as a parallelogram. The coordinates for A1, A2, B1 and B2 don't have to be known, we can work out the coordinates for M2 from M1 because the vector from A1 to A2 is the same as the vector from B1 to B2 which is the same as the vector from M1 to M2.
 */
fun findX(m: Map<String, Set<N>>): Pair<Int, Int> {
    val visiting = HashSet<String>()
    val known = HashMap<String, Pair<Int, Int>>()

    fun resolve(name: String): Pair<Int, Int>? {
        known[name]?.let { return it }
        if (!visiting.add(name)) return null

        try {
            val rules = m[name].orEmpty().sortedBy { rule ->
                when (rule.type) {
                    Type.AT -> 0
                    Type.FROM, Type.FROM_REVERSED -> 1
                    Type.BETWEEN -> 2
                    Type.OTHER_END_OF -> 3
                }
            }

            for (rule in rules) {
                val value = when (rule.type) {
                    Type.AT -> rule.v
                    Type.FROM, Type.FROM_REVERSED -> {
                        val anchor = rule.a?.let { resolve(it) }
                        val delta = rule.v
                        if (anchor != null && delta != null)
                            anchor.first + delta.first to anchor.second + delta.second
                        else null
                    }
                    Type.BETWEEN -> {
                        val a = rule.a?.let { resolve(it) }
                        val b = rule.b?.let { resolve(it) }
                        if (a != null && b != null)
                            (a.first + b.first) / 2 to (a.second + b.second) / 2
                        else null
                    }
                    Type.OTHER_END_OF -> {
                        val midpoint = rule.a?.let { resolve(it) }
                        val otherEnd = rule.b?.let { resolve(it) }
                        if (midpoint != null && otherEnd != null)
                            2 * midpoint.first - otherEnd.first to
                                2 * midpoint.second - otherEnd.second
                        else null
                    }
                }

                if (value != null) {
                    known[name] = value
                    return value
                }
            }
            return null
        } finally {
            visiting.remove(name)
        }
    }

    return resolve("X") ?: (-1 to -1)
}

enum class Type { AT, BETWEEN, FROM, OTHER_END_OF, FROM_REVERSED }

data class N(val from: String,
             val v: Pair<Int, Int>?,
             val a: String?,
             val b: String?,
             val type: Type)

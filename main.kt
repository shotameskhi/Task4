fun main() {
  

    val words = listOf("listen", "meat", "kotlin", "silent", "team", "LISTEN")
    val groups = words
        .map { it.lowercase() }
        .groupBy { it.toCharArray().sorted().joinToString("") }
    groups.values
        .filter { it.size >= 2 }
        .forEach { println(it) }
    println("${groups.values.count { it.size >= 2 }}")
}

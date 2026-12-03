import kotlin.Unit.toString

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.

data class Student(

    val name: String, val score: Int?
) {
    val id = nextId++

    companion object {
        private var nextId = 1
    }
}

fun main() {
    val students = buildList {
        repeat(4) {
            print("Enter name")
            val name = readln().trim()
            print("Enter score:")
            val score = readln().toIntOrNull()
            add(Student(name, score))
        }
    }
    println("All students:")
    students.forEach {
        println("ID : ${it.id}, Name : ${it.name}, Score : ${it.score}")
    }

    println("Score update")
    val updatedStudents = updateStudentScore(students, 2, 75)
    printStudents(updatedStudents) { true }
    println("Statistics")
    printStatistics(students)
}

fun printStatistics(students: List<Student>) {
    val scoredStudents = students.filter { it.score != null }
    println("Registered: ${students.size}")
    println("Evaluated: ${scoredStudents.size}")

    if (scoredStudents.isNotEmpty()) {
        val average = scoredStudents.map { it.score!! }.average()
        val maxScore = scoredStudents.maxOf { it.score!! }
        val bestStudents = scoredStudents.filter { it.score == maxScore }
        println("Average score: $average")
        println("Highest Score : $maxScore")
        println("Best result: ${bestStudents.joinToString(",") { it.name }}")

    } else {
        println("No ratings")
    }
}


fun updateStudentScore(
    students: List<Student>, id: Int, newScore: Int?
): List<Student> {
    if (newScore != null && (newScore !in 0..100)) {
        println("The Score must be between 0 and 100")
        return students
    }
    val studentExists = students.any { it.id == id }
    if (!studentExists) {
        println("The Student with id $id not found")
        return students
    }
    return students.map { student ->
        if (student.id == id) {
            student.copy(score = newScore)
        } else {
            student
        }
    }
}

enum class StudentStatus {
    SHE_HANDED_IT_OVER, PRICELESS, SHE_FAILED_THE_EXAM, ALL_REGISTERED_STUDENT,
}

fun getStudentStatus(student: Student): StudentStatus {
    return when (student.score) {
        null -> StudentStatus.PRICELESS
        in 51..100 -> StudentStatus.SHE_HANDED_IT_OVER
        in 0..50 -> StudentStatus.SHE_FAILED_THE_EXAM
        else -> StudentStatus.ALL_REGISTERED_STUDENT
    }
}

fun printStudents(
    students: List<Student>, filter: (Student) -> Boolean
) {
    val filteredStudents = students.filter(filter)
    if (filteredStudents.isEmpty()) {
        println("Students could not be found")
        return
    }
    filteredStudents.forEach {
        println(
            "ID : ${it.id}, Name : ${it.name}, Score : ${it.score},Status : ${getStudentStatus(it)}"
        )
    }
}
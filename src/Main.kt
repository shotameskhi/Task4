<<<<<<< HEAD
enum class Genre {
    COMEDY, DRAMA, THRILLER
}

data class Movie(
    val id: Int,
    val title: String,
    val genre: Genre,
    val userName: String,
    val rating: Double,
    val votes: MutableSet<String> = mutableSetOf(),
)

fun main() {
    val movies = mutableListOf<Movie>()
    while (true) {
        println("Menu:")
        println("1. Add a movie")
        println("2. List of movies")
        println("3. Evaluation")
        println("4  Filter movies")
        println("5. Voting result")
        println("0. Exit")
        print("SELECT A COMMAND : ")

        when (readln().trim()) {
            "1" -> {
                print("ID:")
                val idInput = readln().trim()
                val id = idInput.toIntOrNull()
                if (id == null) {
                    println("Error: The ID must be a number.")
                    continue
                }
                if (movies.any { it.id == id }) {
                    println("Error : An ID like this already exists.")
                    continue
                }
                print("Enter the film title:")
                val title = readln().trim()
                if (title.isEmpty()) {
                    println("The title cannot be empty:")
                    continue
                }
                print("Enter username:")
                val userName = readln().trim()
                if (userName.isBlank()) {
                    println("Error: The username cannot be empty.")
                    continue
                }
                println("Select a genre:")
                println("1. COMEDY")
                println("2. DRAMA")
                println("3. THRILLER")

                val genre = when (readln().trim()) {
                    "1" -> Genre.COMEDY
                    "2" -> Genre.DRAMA
                    "3" -> Genre.THRILLER
                    else -> {
                        println("Error: incorrect genre.")
                        continue
                    }
                }
                print("Enter the rating:")
                val rating = readln().toDoubleOrNull()
                if (rating == null || rating < 0 || rating > 10) {
                    println("Error: The rating must be between 0 and 10.")
                    continue
                }
                movies.add(
                    Movie(
                        id, title, genre, userName, rating
                    )
                )
                println("Movie Added!")
            }

            "2" -> {
                if (movies.isEmpty()) {
                    println("Movies list is empty.")
                } else {
                    println("Movies list.")
                    movies.forEach {
                        println(
                            "ID : ${it.id}," + "title: ${it.title}," + "genre: ${it.genre}," + "rating: ${it.rating}," + "username :${it.userName}," + "votes: ${it.votes},"

                        )
                    }
                }
            }

            "3" -> {
                print("ID:")
                val movieId = readln().toIntOrNull()
                if (movieId == null) {
                    println("Invalid Movie ID.")
                    continue
                }
                val movie = movies.find { it.id == movieId }
                if (movie == null) {
                    println("Movie not found.")
                    continue
                }
                print("Enter username")
                val userName = readln().normalizeUserName()
                if (userName.isEmpty()) {
                    println("Error: The username cannot be empty.")
                    continue
                }
                if (!movie.votes.add(userName)) {
                    println("A vote has already been cast for this film.")
                } else {
                    println("The evaluations successfully recorded")
                    println("Total score: ${movie.votes.size}")
                }
            }

            "4" -> {
                println("Filter:")
                println("1. COMEDY")
                println("2. DRAMA")
                println("3. THRILLER")
                println("4. Rating >8")
                when (readln().trim()) {
                    "1" -> printMovies(movies) { it.genre == Genre.COMEDY }
                    "2" -> printMovies(movies) { it.genre == Genre.DRAMA }
                    "3" -> printMovies(movies) { it.genre == Genre.THRILLER }
                    "4" -> printMovies(movies) { it.rating >= 8 }
                    else -> println("Invalid filter")
                }
            }

            "5" -> {
                if (movies.isEmpty()) {
                    println("Winner not found.")
                    continue
                }
                val winner = movies.maxWithOrNull(compareBy<Movie> { it.votes.size }.thenBy { it.rating })
                if (winner == null || winner.votes.isEmpty()) {
                    println("Winner not found")
                } else {
                    val totalVotes = movies.sumOf { it.votes.size }
                    val uniqueVoters = movies.flatMap { it.votes }.toSet().size
                    println("Winner movie: ${winner.title}")
                    println("Votes received: ${winner.votes.size}")
                    println("Total votes: $totalVotes")
                    println("unique voters: $uniqueVoters")

                }
            }

            "0" -> {
                println("The End")
                break
            }

            else -> {
                println("Error: Unknown command")
            }
        }

=======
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
>>>>>>> 02bf10787145489ac58f07b2186698617044df60
    }
}


<<<<<<< HEAD
private fun String.normalizeUserName(): String {
    return this.trim().lowercase()
}

private fun printMovies(
    movies: List<Movie>, filter: (Movie) -> Boolean
) {
    movies.filter(filter).forEach {
        println(
            "ID : ${it.id}," + "title: ${it.title}, " + "Genre : ${it.genre}," + " Rating :${it.rating}," + "Username : ${it.userName}"
        )
    }
}
=======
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
>>>>>>> 02bf10787145489ac58f07b2186698617044df60

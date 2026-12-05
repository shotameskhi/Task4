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

    }
}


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

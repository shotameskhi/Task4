package com.example.homework_10

import android.os.Build
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.homework_10.databinding.ActivityMovieDetailsBinding

class MovieDetailsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMovieDetailsBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMovieDetailsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        binding.backButton.setOnClickListener {
            finish()
        }

        val movie = getMovieFromIntent()
        movie?.let { displayMovieDetails(it) }
    }

    private fun getMovieFromIntent(): Movie? {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            intent.getSerializableExtra("MOVIE_EXTRA", Movie::class.java)
        } else {
            @Suppress("DEPRECATION")
            intent.getSerializableExtra("MOVIE_EXTRA") as? Movie
        }
    }

    private fun displayMovieDetails(movie: Movie) = with(binding) {
        movieImageView.setImageResource(movie.posterResId)
        titleTextView.text = movie.title
        genreTextView.text = getString(R.string.movie_genre_format, movie.genre)
        yearTextView.text = getString(R.string.movie_year_format, movie.year)
        ratingTextView.text = getString(R.string.movie_rating_format, movie.rating.toString())
        durationTextView.text = getString(R.string.movie_duration_format, movie.duration)
        directorTextView.text = getString(R.string.movie_director_format, movie.director)
        ageRatingTextView.text = getString(R.string.movie_age_rating_format, movie.ageRating)
        descriptionTextView.text = movie.description
    }
}

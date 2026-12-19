package com.example.homework_10

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.homework_10.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var movieAdapter: MovieAdapter
    private var isListEmpty = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        setupRecyclerView()
        loadMovies()

        binding.toggleStateButton.setOnClickListener {
            isListEmpty = !isListEmpty
            loadMovies()
        }
    }

    private fun setupRecyclerView() {
        binding.moviesRecyclerView.layoutManager = LinearLayoutManager(this)
    }

    private fun loadMovies() {
        val movies = if (isListEmpty) emptyList() else MovieData.movies

        if (movies.isEmpty()) {
            binding.moviesRecyclerView.visibility = View.GONE
            binding.emptyStateView.visibility = View.VISIBLE
            binding.toggleStateButton.setText(R.string.toggle_filled_list)
        } else {
            binding.moviesRecyclerView.visibility = View.VISIBLE
            binding.emptyStateView.visibility = View.GONE
            binding.toggleStateButton.setText(R.string.toggle_empty_list)

            movieAdapter = MovieAdapter(movies) { movie ->
                onMovieClicked(movie)
            }
            binding.moviesRecyclerView.adapter = movieAdapter
        }
    }

    private fun onMovieClicked(movie: Movie) {
        val intent = Intent(this, MovieDetailsActivity::class.java).apply {
            putExtra("MOVIE_EXTRA", movie)
        }
        startActivity(intent)
    }
}

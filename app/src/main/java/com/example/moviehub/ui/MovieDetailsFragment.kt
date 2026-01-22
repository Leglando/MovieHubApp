package com.example.moviehub.ui

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.bumptech.glide.Glide
import com.example.moviehub.R
import com.example.moviehub.databinding.FragmentMovieDetailsBinding
import com.example.moviehub.model.Movie
import com.google.firebase.database.*

class MovieDetailsFragment : Fragment() {

    private var _binding: FragmentMovieDetailsBinding? = null
    private val binding get() = _binding!!

    private var currentMovie: Movie? = null
    private val databaseRef = FirebaseDatabase.getInstance().getReference("movies")

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMovieDetailsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Initialize movie from arguments (basic info)
        currentMovie = Movie(
            id = arguments?.getString("id") ?: "",
            title = arguments?.getString("title") ?: "",
            imageUrl = arguments?.getString("imageUrl") ?: "",
            description = arguments?.getString("description") ?: "",
            trailerUrl = arguments?.getString("trailerUrl") ?: "",
            isFavorite = false // default false, will be updated from Firebase
        )

        currentMovie?.let { movie ->
            // Set title, description, and image
            binding.movieTitle.text = movie.title
            binding.movieDescription.text = movie.description

            Glide.with(this)
                .load(movie.imageUrl)
                .into(binding.movieImage)

            // Load the real isFavorite state from Firebase
            databaseRef.child(movie.id).child("isFavorite")
                .get()
                .addOnSuccessListener { snapshot ->
                    movie.isFavorite = snapshot.getValue(Boolean::class.java) ?: false
                    updateFavoriteButton(movie.isFavorite)
                }
                .addOnFailureListener {
                    Log.e("MovieDetails", "Failed to load favorite state: ${it.message}")
                }

            // Favorite button click
            binding.favoriteButton.setOnClickListener {
                movie.isFavorite = !movie.isFavorite
                updateFavoriteButton(movie.isFavorite)

                // Save the favorite state in Firebase
                databaseRef.child(movie.id).child("isFavorite").setValue(movie.isFavorite)
                    .addOnSuccessListener {
                        Log.d("MovieDetails", "Favorite updated for ${movie.id}")
                    }
                    .addOnFailureListener {
                        Log.e("MovieDetails", "Failed to update favorite: ${it.message}")
                    }
            }

            // Watch button
            binding.watchButton.setOnClickListener {
                binding.watchButton.text = "🎬 Playing..."
            }

            // Play trailer
            binding.playTrailerButton.setOnClickListener {
                if (movie.trailerUrl.isNotEmpty()) {
                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(movie.trailerUrl))
                    startActivity(intent)
                }
            }
        }

        // Back button
        binding.backButton.setOnClickListener {
            parentFragmentManager.popBackStack()
        }
    }

    // Helper function to update favorite button icon
    private fun updateFavoriteButton(isFavorite: Boolean) {
        binding.favoriteButton.setImageResource(
            if (isFavorite) R.drawable.baseline_favorite_24
            else R.drawable.baseline_favorite_border_24
        )
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

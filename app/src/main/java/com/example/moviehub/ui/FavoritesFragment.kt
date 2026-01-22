package com.example.moviehub.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.moviehub.R
import com.example.moviehub.databinding.FragmentFavoritesBinding
import com.example.moviehub.model.Movie
import com.google.firebase.database.*

class FavoritesFragment : Fragment() {

    private var _binding: FragmentFavoritesBinding? = null
    private val binding get() = _binding!!

    private val favoriteMovies = mutableListOf<Movie>()
    private lateinit var adapter: MovieAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentFavoritesBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.recyclerView.layoutManager = LinearLayoutManager(requireContext())
        binding.backButton.setOnClickListener {
            parentFragmentManager.popBackStack()
        }

        adapter = MovieAdapter(favoriteMovies) { movie ->
            val fragment = MovieDetailsFragment().apply {
                arguments = Bundle().apply {
                    putString("id", movie.id)
                    putString("title", movie.title)
                    putString("imageUrl", movie.imageUrl)
                    putString("description", movie.description)
                    putString("trailerUrl", movie.trailerUrl)
                    putBoolean("isFavorite", movie.isFavorite)
                }
            }

            parentFragmentManager.beginTransaction()
                .replace(R.id.fragmentContainer, fragment)
                .addToBackStack(null)
                .commit()
        }

        binding.recyclerView.adapter = adapter

        loadFavorites()
    }

    private fun loadFavorites() {
        val ref = FirebaseDatabase.getInstance().getReference("movies")

        ref.orderByChild("isFavorite")
            .equalTo(true)
            .addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    favoriteMovies.clear()
                    for (movieSnapshot in snapshot.children) {
                        val movie = movieSnapshot.getValue(Movie::class.java)
                        if (movie != null) {
                            favoriteMovies.add(movie)
                        }
                    }
                    adapter.notifyDataSetChanged()
                }

                override fun onCancelled(error: DatabaseError) {}
            })
    }


    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

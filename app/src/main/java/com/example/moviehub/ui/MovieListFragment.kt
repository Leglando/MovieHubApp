package com.example.moviehub.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.moviehub.R
import com.example.moviehub.databinding.FragmentMovieListBinding
import com.example.moviehub.model.Movie
import com.google.firebase.database.*

class MovieListFragment : Fragment() {

    private var _binding: FragmentMovieListBinding? = null
    private val binding get() = _binding!!

    private val movieList = mutableListOf<Movie>()
    private val filteredList = mutableListOf<Movie>()
    private lateinit var adapter: MovieAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMovieListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.recyclerView.layoutManager = LinearLayoutManager(requireContext())

        adapter = MovieAdapter(filteredList) { movie ->
            openMovieDetails(movie)
        }
        binding.recyclerView.adapter = adapter

        // Firebase
        val ref = FirebaseDatabase.getInstance().getReference("movies")
        ref.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                movieList.clear()
                for (movieSnapshot in snapshot.children) {
                    val movie = movieSnapshot.getValue(Movie::class.java)
                    if (movie != null) {
                        movie.id = movieSnapshot.key ?: ""
                        movieList.add(movie)
                    }
                }
                filteredList.clear()
                filteredList.addAll(movieList)
                adapter.notifyDataSetChanged()
            }

            override fun onCancelled(error: DatabaseError) {}
        })

        // Search bar
        binding.searchView.setOnQueryTextListener(object :
            androidx.appcompat.widget.SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean = false

            override fun onQueryTextChange(newText: String?): Boolean {
                filteredList.clear()
                if (!newText.isNullOrEmpty()) {
                    val search = newText.lowercase()
                    filteredList.addAll(movieList.filter {
                        it.title.lowercase().contains(search)
                    })
                } else {
                    filteredList.addAll(movieList)
                }
                adapter.notifyDataSetChanged()
                return true
            }
        })

        // Favorites button click
        binding.favoritesButton.setOnClickListener {
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragmentContainer, FavoritesFragment())
                .addToBackStack(null)
                .commit()
        }
    }

    private fun openMovieDetails(movie: Movie) {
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

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

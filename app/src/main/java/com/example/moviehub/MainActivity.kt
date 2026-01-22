package com.example.moviehub

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.moviehub.databinding.ActivityMainBinding
import com.example.moviehub.ui.MovieListFragment

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        if (savedInstanceState == null) {
            supportFragmentManager.beginTransaction()
                .replace(binding.fragmentContainer.id, MovieListFragment())
                .commit()
        }
    }
}

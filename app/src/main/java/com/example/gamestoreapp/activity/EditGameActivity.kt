package com.example.gamestoreapp.activity

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.Toast
import androidx.activity.viewModels
import androidx.lifecycle.Observer
import com.example.gamestoreapp.databinding.ActivityEditGameBinding
import com.example.gamestoreapp.viewmodel.AppViewModel

class EditGameActivity : AppCompatActivity() {

    private lateinit var binding: ActivityEditGameBinding
    private val viewModel: AppViewModel by viewModels()
    private var currentGameId: Long = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityEditGameBinding.inflate(layoutInflater)
        setContentView(binding.root)

        currentGameId = intent.getLongExtra("GAME_ID", -1)

        if (currentGameId == -1L) {
            Toast.makeText(this, "Game not found!", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Edit Game"

        loadGameData()
        setupClickListeners()
    }

    private fun loadGameData() {
        viewModel.getGameById(currentGameId).observe(this, Observer { game ->
            game?.let {
                binding.etTitle.setText(it.title)
                binding.etDescription.setText(it.description)
                binding.etGenre.setText(it.genre)
                binding.etPrice.setText(it.price.toString())
                binding.etImageUrl.setText(it.imageUrl)
            }
        })
    }

    private fun setupClickListeners() {
        binding.btnSave.setOnClickListener {
            updateGame()
        }

        binding.btnCancel.setOnClickListener {
            finish()
        }
    }

    private fun updateGame() {
        val title = binding.etTitle.text.toString().trim()
        val description = binding.etDescription.text.toString().trim()
        val genre = binding.etGenre.text.toString().trim()
        val priceText = binding.etPrice.text.toString().trim()
        val imageUrl = binding.etImageUrl.text.toString().trim()

        if (title.isEmpty() || description.isEmpty() || genre.isEmpty() || priceText.isEmpty()) {
            Toast.makeText(this, "Please fill all required fields!", Toast.LENGTH_SHORT).show()
            return
        }

        val price = try {
            priceText.toDouble()
        } catch (e: NumberFormatException) {
            Toast.makeText(this, "Please enter a valid price!", Toast.LENGTH_SHORT).show()
            return
        }

        viewModel.getGameById(currentGameId).observe(this, Observer { game ->
            game?.let {
                val updatedGame = it.copy(
                    title = title,
                    description = description,
                    genre = genre,
                    price = price,
                    imageUrl = imageUrl
                )
                viewModel.updateGame(updatedGame)
                Toast.makeText(this, "Game updated successfully!", Toast.LENGTH_SHORT).show()
                finish()
            }
        })
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}
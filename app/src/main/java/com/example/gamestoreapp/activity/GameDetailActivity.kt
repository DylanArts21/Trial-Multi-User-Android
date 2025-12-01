package com.example.gamestoreapp.activity

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.view.MenuItem
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import com.bumptech.glide.Glide
import com.example.gamestoreapp.R
import com.example.gamestoreapp.data.Game
import com.example.gamestoreapp.databinding.ActivityGameDetailBinding
import com.example.gamestoreapp.viewmodel.AppViewModel

class GameDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityGameDetailBinding
    private val viewModel: AppViewModel by viewModels()
    private var currentGame: Game? = null

    companion object {
        const val EXTRA_GAME_ID = "extra_game_id"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityGameDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        val gameId = intent.getLongExtra(EXTRA_GAME_ID, -1)
        if (gameId == -1L) {
            finish()
            return
        }

        observeGameDetails(gameId)
        setupUserRoleButtons()
    }

    private fun observeGameDetails(gameId: Long) {
        viewModel.getGameById(gameId).observe(this) { game ->
            game?.let {
                currentGame = it // Store the current game
                supportActionBar?.title = it.title
                binding.tvGameTitle.text = it.title
                binding.tvGameGenre.text = it.genre
                binding.tvGamePrice.text = "Rp ${it.price}"
                binding.tvGameDescription.text = it.description

                if (it.imageUrl.isNotBlank()) {
                    binding.ivGameDetailImage.visibility = View.VISIBLE
                    Glide.with(this)
                        .load(it.imageUrl)
                        .into(binding.ivGameDetailImage)
                } else {
                    binding.ivGameDetailImage.visibility = View.GONE
                }
                
                setupButtonListeners(it) // Setup listeners after game data is loaded
            }
        }
    }

    private fun setupUserRoleButtons() {
        val currentUser = AppViewModel.currentUser.value
        val isAdmin = currentUser?.role == "admin"

        if (isAdmin) {
            binding.btnEditGame.visibility = View.VISIBLE
            binding.btnDeleteGame.visibility = View.VISIBLE
            binding.btnInstall.visibility = View.GONE
        } else {
            binding.btnInstall.visibility = View.VISIBLE
            binding.btnEditGame.visibility = View.GONE
            binding.btnDeleteGame.visibility = View.GONE
        }
    }

    private fun setupButtonListeners(game: Game) {
        binding.btnInstall.setOnClickListener {
            Toast.makeText(this, "Installing ${game.title}...", Toast.LENGTH_SHORT).show()
            // In a real app, you'd trigger actual installation logic here
        }

        binding.btnEditGame.setOnClickListener {
            val intent = Intent(this, EditGameActivity::class.java)
            intent.putExtra("GAME_ID", game.id)
            startActivity(intent)
        }

        binding.btnDeleteGame.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle(R.string.delete_confirmation_title)
                .setMessage(getString(R.string.delete_confirmation_message))
                .setPositiveButton("Yes") { dialog, _ ->
                    viewModel.deleteGame(game)
                    Toast.makeText(this, "Game deleted: ${game.title}", Toast.LENGTH_SHORT).show()
                    dialog.dismiss()
                    finish() // Close detail screen after deletion
                }
                .setNegativeButton("No") { dialog, _ ->
                    dialog.dismiss()
                }
                .show()
        }
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            android.R.id.home -> {
                onBackPressed()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }
}

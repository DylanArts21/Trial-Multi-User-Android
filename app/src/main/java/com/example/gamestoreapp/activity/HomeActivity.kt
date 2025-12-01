package com.example.gamestoreapp.activity

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.widget.Toast
import androidx.activity.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.gamestoreapp.R
import com.example.gamestoreapp.adapter.GameAdapter
import com.example.gamestoreapp.data.Game
import com.example.gamestoreapp.databinding.ActivityHomeBinding
import com.example.gamestoreapp.viewmodel.AppViewModel

class HomeActivity : AppCompatActivity() {

    private lateinit var binding: ActivityHomeBinding
    private val viewModel: AppViewModel by viewModels()

    companion object {
        const val EXTRA_USER_ID = "extra_user_id"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityHomeBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.title = "Game Store"

        val userId = intent.getLongExtra(EXTRA_USER_ID, -1)
        if (userId == -1L) {
            // No user ID passed, finish and go back to login
            finish()
            return
        }

        setupRecyclerView()
        observeData(userId)
        setupClickListeners()
    }

    private fun setupRecyclerView() {
        binding.rvGames.layoutManager = LinearLayoutManager(this@HomeActivity)
    }

    private fun observeData(userId: Long) {
        viewModel.getUserById(userId).observe(this) { user ->
            if (user == null) {
                // User not found in DB, something is wrong
                finish()
                return@observe
            }

            AppViewModel.currentUser.value = user // Set the static user for other potential components
            supportActionBar?.subtitle = "Welcome, ${user.username} (${user.role})"
            val isAdmin = user.role == "admin"
            binding.fabAddGame.visibility = if (isAdmin) android.view.View.VISIBLE else android.view.View.GONE

            // Create the adapter with the correct admin status
            val newAdapter = GameAdapter(
                emptyList(),
                isAdmin = isAdmin,
                onEditClick = { game -> editGame(game) },
                onDeleteClick = { game -> deleteGame(game) },
                onItemClick = { game -> showGameDetails(game) }
            )
            binding.rvGames.adapter = newAdapter

            // After setting the correct adapter, observe the games
            viewModel.allGames.observe(this) { games ->
                (binding.rvGames.adapter as? GameAdapter)?.updateGames(games)
                binding.tvEmpty.visibility = if (games.isEmpty()) android.view.View.VISIBLE else android.view.View.GONE
            }
        }
    }

    private fun setupClickListeners() {
        binding.fabAddGame.setOnClickListener {
            val intent = Intent(this, AddGameActivity::class.java)
            startActivity(intent)
        }
    }

    private fun showGameDetails(game: Game) {
        val intent = Intent(this, GameDetailActivity::class.java)
        intent.putExtra(GameDetailActivity.EXTRA_GAME_ID, game.id)
        startActivity(intent)
    }

    private fun editGame(game: Game) {
        val intent = Intent(this, EditGameActivity::class.java)
        intent.putExtra("GAME_ID", game.id)
        startActivity(intent)
    }

    private fun deleteGame(game: Game) {
        viewModel.deleteGame(game)
        Toast.makeText(this, "Game deleted: ${game.title}", Toast.LENGTH_SHORT).show()
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.menu_home, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.menu_logout -> {
                AppViewModel.currentUser.value = null
                val intent = Intent(this, MainActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }
}
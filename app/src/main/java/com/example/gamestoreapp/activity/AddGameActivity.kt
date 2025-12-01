package com.example.gamestoreapp.activity

import android.content.Intent
import android.net.Uri
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import com.bumptech.glide.Glide
import com.example.gamestoreapp.data.Game
import com.example.gamestoreapp.databinding.ActivityAddGameBinding
import com.example.gamestoreapp.viewmodel.AppViewModel

class AddGameActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddGameBinding
    private val viewModel: AppViewModel by viewModels()
    private var imageUri: Uri? = null

    private val imagePickerLauncher = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            // Take persistable URI permission
            val contentResolver = applicationContext.contentResolver
            val takeFlags: Int = Intent.FLAG_GRANT_READ_URI_PERMISSION
            contentResolver.takePersistableUriPermission(it, takeFlags)

            imageUri = it
            Glide.with(this)
                .load(it)
                .into(binding.ivImagePreview)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddGameBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Add New Game"

        binding.btnSelectImage.setOnClickListener {
            imagePickerLauncher.launch("image/*")
        }

        binding.btnSave.setOnClickListener {
            addGame()
        }

        binding.btnCancel.setOnClickListener {
            finish()
        }
    }

    private fun addGame() {
        val title = binding.etTitle.text.toString().trim()
        val description = binding.etDescription.text.toString().trim()
        val genre = binding.etGenre.text.toString().trim()
        val priceText = binding.etPrice.text.toString().trim()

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

        val game = Game(
            title = title,
            description = description,
            genre = genre,
            price = price,
            imageUrl = imageUri?.toString() ?: ""
        )

        viewModel.addGame(game)
        Toast.makeText(this, "Game added successfully!", Toast.LENGTH_SHORT).show()
        finish()
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}
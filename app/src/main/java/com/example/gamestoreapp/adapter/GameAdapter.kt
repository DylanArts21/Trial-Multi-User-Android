package com.example.gamestoreapp.adapter

import android.net.Uri
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.gamestoreapp.R
import com.example.gamestoreapp.data.Game

class GameAdapter(
    private var games: List<Game>,
    private val isAdmin: Boolean = false,
    private val onEditClick: (Game) -> Unit = {},
    private val onDeleteClick: (Game) -> Unit = {},
    private val onItemClick: (Game) -> Unit = {}
) : RecyclerView.Adapter<GameAdapter.GameViewHolder>() {

    class GameViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val ivGameImage: ImageView = itemView.findViewById(R.id.ivGameImage)
        val tvTitle: TextView = itemView.findViewById(R.id.tvTitle)
        val tvGenre: TextView = itemView.findViewById(R.id.tvGenre)
        val tvPrice: TextView = itemView.findViewById(R.id.tvPrice)
        val tvDescription: TextView = itemView.findViewById(R.id.tvDescription)
        val btnEdit: Button? = itemView.findViewById(R.id.btnEdit)
        val btnDelete: Button? = itemView.findViewById(R.id.btnDelete)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): GameViewHolder {
        val layout = if (isAdmin) R.layout.item_game_admin else R.layout.item_game
        val view = LayoutInflater.from(parent.context).inflate(layout, parent, false)
        return GameViewHolder(view)
    }

    override fun onBindViewHolder(holder: GameViewHolder, position: Int) {
        val game = games[position]
        holder.tvTitle.text = game.title
        holder.tvGenre.text = game.genre
        holder.tvPrice.text = "Rp ${game.price}"
        holder.tvDescription.text = game.description

        if (game.imageUrl.isNotBlank()) {
            holder.ivGameImage.visibility = View.VISIBLE
            Glide.with(holder.itemView.context)
                .load(Uri.parse(game.imageUrl))
                .into(holder.ivGameImage)
        } else {
            holder.ivGameImage.visibility = View.GONE
        }

        if (isAdmin) {
            holder.btnEdit?.setOnClickListener {
                onEditClick(game)
            }
            holder.btnDelete?.setOnClickListener {
                onDeleteClick(game)
            }
        }

        holder.itemView.setOnClickListener {
            onItemClick(game)
        }
    }

    override fun getItemCount(): Int = games.size

    fun updateGames(newGames: List<Game>) {
        games = newGames
        notifyDataSetChanged()
    }
}
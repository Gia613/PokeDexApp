package com.example.pokedexapp

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView // Import ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide // Import Glide
import com.example.pokedexapp.R // Replace with your package name

class PokemonAdapter(private var pokemonList: List<PokemonEntry>) :
    RecyclerView.Adapter<PokemonAdapter.PokemonViewHolder>() {

    class PokemonViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val nameTextView: TextView = itemView.findViewById(R.id.textViewName)
        val idTextView: TextView = itemView.findViewById(R.id.textViewId)
        val urlTextView: TextView = itemView.findViewById(R.id.textViewUrl)
        val spriteImageView: ImageView = itemView.findViewById(R.id.imageViewSprite) // New: ImageView
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PokemonViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.list_item_pokemon, parent, false)
        return PokemonViewHolder(view)
    }

    override fun onBindViewHolder(holder: PokemonViewHolder, position: Int) {
        val pokemon = pokemonList[position]

        // ... (existing TextView bindings)

        // Piece of Data 1: Name
        holder.nameTextView.text = pokemon.name.capitalize()

        // Piece of Data 3: URL
        holder.urlTextView.text = "URL: ${pokemon.url}"

        // Calculate ID from URL and display it
        // Example URL: https://pokeapi.co/api/v2/pokemon/1/
        val idString = pokemon.url.trimEnd('/').substringAfterLast('/')
        val id = idString.toIntOrNull()
        holder.idTextView.text = "ID: #${idString}"

        // **New: Load Pokémon Image (Sprite)**
        if (id != null) {
            // PokeAPI sprite URL structure
            val imageUrl = "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/${id}.png"

            // Use Glide to load the image from the URL into the ImageView
            Glide.with(holder.itemView.context)
                .load(imageUrl)
                .centerCrop() // Keep the image scaled properly
                .into(holder.spriteImageView)
        } else {
            // Clear image if ID is invalid
            holder.spriteImageView.setImageDrawable(null)
        }

        // Click Listener: Show Toast/Snackbar
        holder.itemView.setOnClickListener {
            Toast.makeText(holder.itemView.context,
                "Clicked on: ${pokemon.name.capitalize()}",
                Toast.LENGTH_SHORT).show()
        }
    }

    override fun getItemCount(): Int = pokemonList.size

    fun updateList(newList: List<PokemonEntry>) {
        pokemonList = newList
        notifyDataSetChanged()
    }
}
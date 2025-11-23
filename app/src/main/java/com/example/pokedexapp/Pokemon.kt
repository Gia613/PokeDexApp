package com.example.pokedexapp

data class PokemonListResponse(
    // The "results" key in the JSON is a list of PokemonEntry objects
    val results: List<PokemonEntry>
)

// This data class models an individual entry within the "results" list.
data class PokemonEntry(
    // The name of the Pokémon
    val name: String,
    // The URL for fetching detailed data about this specific Pokémon
    val url: String
)
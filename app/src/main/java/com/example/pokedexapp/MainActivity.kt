package com.example.pokedexapp

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.EditText
import android.widget.ImageView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.DividerItemDecoration
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.google.gson.Gson
import com.loopj.android.http.AsyncHttpClient
import com.loopj.android.http.TextHttpResponseHandler
import cz.msebera.android.httpclient.Header

class MainActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: PokemonAdapter
    private lateinit var searchEditText: EditText
    private var allPokemonList: List<PokemonEntry> = emptyList()

    // **Requirement: API URL must be found in the code**
    private val POKEAPI_URL = "https://pokeapi.co/api/v2/pokemon?limit=151" // Fetch first 151

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Find Views
        recyclerView = findViewById(R.id.recyclerViewPokemon)
        searchEditText = findViewById(R.id.editTextSearch)
        val gifImageView: ImageView = findViewById(R.id.imageViewGif)

        // 1. RecyclerView Setup
        recyclerView.layoutManager = LinearLayoutManager(this)
        adapter = PokemonAdapter(emptyList())
        recyclerView.adapter = adapter

        // 2. Add Item Dividers (Requirement: DividerItemDecoration)
        val dividerItemDecoration = DividerItemDecoration(
            recyclerView.context,
            (recyclerView.layoutManager as LinearLayoutManager).orientation
        )
        recyclerView.addItemDecoration(dividerItemDecoration)

        // 3. Load Valid GIF (Requirement: Must be a valid GIF)
        val gifUrl = "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/other/showdown/25.gif" // Pikachu GIF
        Glide.with(this).asGif().load(gifUrl).into(gifImageView)

        // 4. Fetch Data from API
        fetchPokemonList()

        // 5. User Interaction Element (Search/Filter Logic)
        searchEditText.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                filterList(s.toString())
            }
            override fun afterTextChanged(s: Editable?) {}
        })
    }

    private fun fetchPokemonList() {
        // **Requirement: "AsyncHTTPClient" must be found in the GitHub repository**
        // Using the loopj Android Asynchronous Http Client
        val client = AsyncHttpClient()

        client.get(POKEAPI_URL, object : TextHttpResponseHandler() {
            override fun onSuccess(statusCode: Int, headers: Array<out Header>?, responseString: String?) {
                responseString?.let {
                    try {
                        val response = Gson().fromJson(it, PokemonListResponse::class.java)
                        allPokemonList = response.results
                        adapter.updateList(allPokemonList)
                    } catch (e: Exception) {
                        e.printStackTrace()
                        // Handle JSON parsing error
                    }
                }
            }

            override fun onFailure(statusCode: Int, headers: Array<out Header>?, responseString: String?, throwable: Throwable?) {
                // Handle network error
                throwable?.printStackTrace()
            }
        })
    }

    // Filter logic for the search bar
    private fun filterList(query: String) {
        val filteredList = if (query.isBlank()) {
            allPokemonList
        } else {
            allPokemonList.filter {
                it.name.contains(query, ignoreCase = true)
            }
        }
        adapter.updateList(filteredList)
    }
}
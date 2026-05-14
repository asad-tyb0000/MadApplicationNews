package com.example.madevaluationfinals.ui

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.RadioGroup
import android.widget.Spinner
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SearchView
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.example.madevaluationfinals.R
import com.example.madevaluationfinals.adapter.NewsAdapter
import com.example.madevaluationfinals.api.RetrofitClient
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class NewsActivity : AppCompatActivity() {

    private lateinit var rvNews: RecyclerView
    private lateinit var swipeRefreshLayout: SwipeRefreshLayout
    private lateinit var llEmptyState: LinearLayout
    private lateinit var tvError: TextView
    private lateinit var progressBar: ProgressBar
    private lateinit var spinnerCountry: Spinner
    private lateinit var searchView: SearchView
    private lateinit var rgScope: RadioGroup
    private lateinit var btnRetry: Button
    private lateinit var newsAdapter: NewsAdapter

    private val apiKey = "2f5a764c1b2b49874a94ac20150093cf"

    private val countries = mapOf(
        "Pakistan 🇵🇰" to "pk",
        "United States 🇺🇸" to "us",
        "United Kingdom 🇬🇧" to "gb",
        "India 🇮🇳" to "in",
        "Saudi Arabia 🇸🇦" to "sa",
        "UAE 🇦🇪" to "ae",
        "Australia 🇦🇺" to "au",
        "Canada 🇨🇦" to "ca"
    )

    private var selectedCountryCode = "pk"
    private var isWorldScope = false
    private var currentQuery: String = ""
    private var searchJob: Job? = null
    
    // Pagination state
    private var currentPage = 1
    private var isLoadingMore = false
    private var isLastPage = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_news)

        rvNews = findViewById(R.id.rvNews)
        swipeRefreshLayout = findViewById(R.id.swipeRefreshLayout)
        llEmptyState = findViewById(R.id.llEmptyState)
        tvError = findViewById(R.id.tvError)
        progressBar = findViewById(R.id.progressBar)
        spinnerCountry = findViewById(R.id.spinnerCountry)
        searchView = findViewById(R.id.searchView)
        rgScope = findViewById(R.id.rgScope)
        btnRetry = findViewById(R.id.btnRetry)

        setupRecyclerView()
        setupSpinner()
        setupSearchView()
        setupScopeToggle()

        swipeRefreshLayout.setOnRefreshListener { 
            currentPage = 1
            isLastPage = false
            fetchNews(isRefresh = true) 
        }
        btnRetry.setOnClickListener { 
            currentPage = 1
            isLastPage = false
            fetchNews(isRefresh = true) 
        }

        fetchNews(isRefresh = true) // Initial load
    }

    private fun setupRecyclerView() {
        newsAdapter = NewsAdapter(mutableListOf()) { article ->
            val intent = Intent(this, DetailActivity::class.java)
            intent.putExtra("article", article)
            startActivity(intent)
        }
        
        val layoutManager = LinearLayoutManager(this)
        rvNews.layoutManager = layoutManager
        rvNews.adapter = newsAdapter
        
        // Infinite Scroll Listener
        rvNews.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                super.onScrolled(recyclerView, dx, dy)
                
                // Only paginate if scrolling down
                if (dy > 0) {
                    val visibleItemCount = layoutManager.childCount
                    val totalItemCount = layoutManager.itemCount
                    val firstVisibleItemPosition = layoutManager.findFirstVisibleItemPosition()

                    if (!isLoadingMore && !isLastPage) {
                        if ((visibleItemCount + firstVisibleItemPosition) >= totalItemCount
                            && firstVisibleItemPosition >= 0) {
                            loadMoreNews()
                        }
                    }
                }
            }
        })
    }

    private fun loadMoreNews() {
        currentPage++
        isLoadingMore = true
        progressBar.visibility = View.VISIBLE
        fetchNews(isRefresh = false)
    }

    private fun setupSpinner() {
        val countryNames = countries.keys.toList()
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, countryNames)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerCountry.adapter = adapter

        spinnerCountry.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                val newCountry = countries[countryNames[position]] ?: "pk"
                if (newCountry != selectedCountryCode) {
                    selectedCountryCode = newCountry
                    currentPage = 1
                    isLastPage = false
                    fetchNews(isRefresh = true)
                }
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
    }

    private fun setupScopeToggle() {
        rgScope.setOnCheckedChangeListener { _, checkedId ->
            isWorldScope = checkedId == R.id.rbWorld
            // Show/hide country spinner based on scope
            spinnerCountry.visibility = if (isWorldScope) View.GONE else View.VISIBLE
            currentPage = 1
            isLastPage = false
            fetchNews(isRefresh = true)
        }
    }

    private fun setupSearchView() {
        searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                currentQuery = cleanQuery(query)
                currentPage = 1
                isLastPage = false
                fetchNews(isRefresh = true)
                searchView.clearFocus()
                return true
            }

            override fun onQueryTextChange(newText: String?): Boolean {
                // Debounce: wait 600ms after user stops typing before searching
                searchJob?.cancel()
                searchJob = lifecycleScope.launch {
                    delay(600)
                    currentQuery = cleanQuery(newText)
                    currentPage = 1
                    isLastPage = false
                    fetchNews(isRefresh = true)
                }
                return true
            }
        })
    }

    private fun cleanQuery(raw: String?): String {
        if (raw.isNullOrBlank()) return ""
        return raw.trim().replace("\\s+".toRegex(), " ")
    }

    private fun fetchNews(isRefresh: Boolean) {
        if (isRefresh) {
            showLoading()
        }

        lifecycleScope.launch {
            try {
                val response = if (currentQuery.isNotBlank()) {
                    // SEARCH MODE
                    val countryParam = if (isWorldScope) null else selectedCountryCode
                    RetrofitClient.instance.searchNews(
                        query = currentQuery,
                        lang = "en",
                        country = countryParam,
                        max = 10,
                        page = currentPage,
                        sortBy = "relevance",
                        apiKey = apiKey
                    )
                } else {
                    // BROWSE MODE
                    if (isWorldScope) {
                        RetrofitClient.instance.getTopHeadlines(
                            category = "general",
                            lang = "en",
                            country = "us",
                            max = 10,
                            page = currentPage,
                            apiKey = apiKey
                        )
                    } else {
                        RetrofitClient.instance.getTopHeadlines(
                            category = "general",
                            lang = "en",
                            country = selectedCountryCode,
                            max = 10,
                            page = currentPage,
                            apiKey = apiKey
                        )
                    }
                }

                if (isRefresh) hideLoading()
                progressBar.visibility = View.GONE
                isLoadingMore = false

                if (response.isSuccessful && response.body() != null) {
                    val articles = response.body()!!.articles
                    
                    if (articles.isEmpty()) {
                        isLastPage = true
                        if (isRefresh) {
                            showError(buildNoResultsMessage())
                        }
                    } else {
                        // Check if we've reached the end
                        if (articles.size < 10) {
                            isLastPage = true
                        }
                        
                        newsAdapter.updateData(articles, isAppend = !isRefresh)
                        rvNews.visibility = View.VISIBLE
                        llEmptyState.visibility = View.GONE
                    }
                } else {
                    if (isRefresh) showError("API Error ${response.code()}: ${response.message()}")
                }

            } catch (e: Exception) {
                if (isRefresh) hideLoading()
                progressBar.visibility = View.GONE
                isLoadingMore = false
                if (isRefresh) showError("Network error: ${e.message}")
            }
        }
    }

    private fun buildNoResultsMessage(): String {
        return if (currentQuery.isNotBlank()) {
            "No results found for \"$currentQuery\".\nTry different keywords or switch to World scope."
        } else {
            "No headlines found for this region."
        }
    }

    private fun showLoading() {
        swipeRefreshLayout.isRefreshing = true
        llEmptyState.visibility = View.GONE
    }

    private fun hideLoading() {
        swipeRefreshLayout.isRefreshing = false
    }

    private fun showError(message: String) {
        tvError.text = message
        llEmptyState.visibility = View.VISIBLE
        rvNews.visibility = View.GONE
    }
}

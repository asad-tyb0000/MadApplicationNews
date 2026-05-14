package com.example.madevaluationfinals.ui

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.example.madevaluationfinals.R
import com.example.madevaluationfinals.model.Article

class DetailActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Make the activity draw behind the status bar for immersive hero image
        window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_LAYOUT_STABLE or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
        window.statusBarColor = android.graphics.Color.TRANSPARENT

        setContentView(R.layout.activity_detail)

        val article = intent.getSerializableExtra("article") as? Article ?: return

        // Set up the Toolbar back button
        val toolbar = findViewById<androidx.appcompat.widget.Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.setDisplayShowTitleEnabled(false)
        toolbar.setNavigationOnClickListener { onBackPressed() }

        val ivDetailImage = findViewById<ImageView>(R.id.ivDetailImage)
        val tvDetailTitle = findViewById<TextView>(R.id.tvDetailTitle)
        val tvDetailSource = findViewById<TextView>(R.id.tvDetailSource)
        val tvDetailDate = findViewById<TextView>(R.id.tvDetailDate)
        val tvDetailDescription = findViewById<TextView>(R.id.tvDetailDescription)
        val tvDetailContent = findViewById<TextView>(R.id.tvDetailContent)
        val btnReadFull = findViewById<Button>(R.id.btnReadFull)
        val btnShare = findViewById<Button>(R.id.btnShare)

        tvDetailTitle.text = article.title
        tvDetailSource.text = article.source.name.uppercase()
        
        // Format date properly
        val dateStr = article.publishedAt.substringBefore("T")
        tvDetailDate.text = dateStr
        
        tvDetailDescription.text = article.description ?: "No description available."
        tvDetailContent.text = article.content ?: "No content preview available."

        Glide.with(this)
            .load(article.image)
            .placeholder(android.R.drawable.ic_menu_gallery)
            .into(ivDetailImage)

        btnReadFull.setOnClickListener {
            val browserIntent = Intent(Intent.ACTION_VIEW, Uri.parse(article.url))
            startActivity(browserIntent)
        }

        btnShare.setOnClickListener {
            val shareIntent = Intent().apply {
                action = Intent.ACTION_SEND
                putExtra(Intent.EXTRA_TEXT, "Check out this news: ${article.title}\n${article.url}")
                type = "text/plain"
            }
            startActivity(Intent.createChooser(shareIntent, "Share News via"))
        }
    }
}

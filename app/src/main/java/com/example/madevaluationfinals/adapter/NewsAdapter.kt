package com.example.madevaluationfinals.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.madevaluationfinals.R
import com.example.madevaluationfinals.model.Article

class NewsAdapter(
    private val articles: MutableList<Article>,
    private val onArticleClick: (Article) -> Unit
) : RecyclerView.Adapter<NewsAdapter.NewsViewHolder>() {

    class NewsViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val ivNewsImage: ImageView = view.findViewById(R.id.ivNewsImage)
        val tvNewsTitle: TextView = view.findViewById(R.id.tvNewsTitle)
        val tvSourceBadge: TextView = view.findViewById(R.id.tvSourceBadge)
        val tvPublishedDate: TextView = view.findViewById(R.id.tvPublishedDate)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): NewsViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_news, parent, false)
        return NewsViewHolder(view)
    }

    override fun onBindViewHolder(holder: NewsViewHolder, position: Int) {
        val article = articles[position]
        holder.tvNewsTitle.text = article.title
        holder.tvSourceBadge.text = article.source.name.uppercase()
        
        // Format date properly if needed, for now just use the string
        val dateStr = article.publishedAt.substringBefore("T")
        holder.tvPublishedDate.text = dateStr

        Glide.with(holder.itemView.context)
            .load(article.image)
            .placeholder(android.R.drawable.ic_menu_gallery)
            .into(holder.ivNewsImage)

        holder.itemView.setOnClickListener {
            onArticleClick(article)
        }
    }

    override fun getItemCount(): Int = articles.size

    fun updateData(newArticles: List<Article>, isAppend: Boolean = false) {
        if (!isAppend) {
            articles.clear()
        }
        val startPosition = articles.size
        articles.addAll(newArticles)
        if (isAppend) {
            notifyItemRangeInserted(startPosition, newArticles.size)
        } else {
            notifyDataSetChanged()
        }
    }
}

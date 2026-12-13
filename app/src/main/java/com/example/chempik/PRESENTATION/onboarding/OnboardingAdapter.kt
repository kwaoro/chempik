package com.example.chempik.PRESENTATION.onboarding

import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.chempik.R

data class OnboardingPage(val imageResId: Int, val title: String, val description: String, val isLastPage: Boolean = false)

class OnboardingAdapter(
    private val pages: List<OnboardingPage>,
    private val onSkipClick: () -> Unit,
    private val onFinishClick: () -> Unit
) : RecyclerView.Adapter<OnboardingAdapter.ViewHolder>() {

    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val image: ImageView = view.findViewById(R.id.ivOnboardingImage)
        val title: TextView = view.findViewById(R.id.tvTitle)
        val description: TextView = view.findViewById(R.id.tvDescription)
        val skip: TextView = view.findViewById(R.id.tvSkip)

    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        Log.d("OnboardingAdapter", "Создание ViewHolder для страницы")
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_onboarding_page, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val page = pages[position]
        holder.image.setImageResource(page.imageResId)
        holder.title.text = page.title
        holder.description.text = page.description

        if (page.isLastPage) {
            holder.skip.visibility = View.GONE
        } else {
            holder.skip.visibility = View.VISIBLE
            holder.skip.setOnClickListener { onSkipClick() }
        }
    }
    override fun getItemCount(): Int {
        Log.d("OnboardingAdapter", "Количество страниц: ${pages.size}")
        return pages.size
    }
}
package com.example.tacekcuaca

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.tacekcuaca.models.DailyForecast

class DailyAdapter(private val forecasts: List<DailyForecast>) :
    RecyclerView.Adapter<DailyAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvDate: TextView = view.findViewById(R.id.tvDailyDate)
        val tvTempMax: TextView = view.findViewById(R.id.tvDailyTempMax)
        val tvTempMin: TextView = view.findViewById(R.id.tvDailyTempMin)
        val tvDesc: TextView = view.findViewById(R.id.tvDailyDesc)
        val ivIcon: ImageView = view.findViewById(R.id.ivDailyIcon)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.activity_daily_item, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val forecast = forecasts[position]
        holder.tvDate.text = forecast.date
        holder.tvTempMax.text = "${forecast.tempMax.toInt()}°"
        holder.tvTempMin.text = "${forecast.tempMin.toInt()}°"
        holder.tvDesc.text = forecast.description

        // Set icon berdasarkan kondisi cuaca
        val iconRes = when {
            forecast.icon.contains("01") -> R.raw.sun
            forecast.icon.contains("02") || forecast.icon.contains("03") || forecast.icon.contains("04") -> R.raw.cloudy
            forecast.icon.contains("09") || forecast.icon.contains("10") -> R.raw.rainy
            forecast.icon.contains("11") -> R.raw.petir
            forecast.icon.contains("13") -> R.raw.location
            else -> R.raw.sun
        }

        // Placeholder icon
        holder.ivIcon.setImageResource(android.R.drawable.ic_menu_gallery)

        // 🎬 Animate items when they appear
        holder.itemView.alpha = 0f
        holder.itemView.translationX = 100f
        holder.itemView.animate()
            .alpha(1f)
            .translationX(0f)
            .setDuration(500)
            .setStartDelay((position * 100).toLong())
            .setInterpolator(android.view.animation.DecelerateInterpolator())
            .start()
    }

    override fun getItemCount() = forecasts.size
}
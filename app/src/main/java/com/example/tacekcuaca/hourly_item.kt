//package com.example.tacekcuaca
//
//import android.view.LayoutInflater
//import android.view.View
//import android.view.ViewGroup
//import android.widget.ImageView
//import android.widget.TextView
//import androidx.recyclerview.widget.RecyclerView
//import com.example.tacekcuaca.models.HourlyForecast
//
//class HourlyAdapter(private val forecasts: List<HourlyForecast>) :
//    RecyclerView.Adapter<HourlyAdapter.ViewHolder>() {
//
//    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
//        val tvTime: TextView = view.findViewById(R.id.tvHourlyTime)
//        val tvTemp: TextView = view.findViewById(R.id.tvHourlyTemp)
//        val tvDesc: TextView = view.findViewById(R.id.tvHourlyDesc)
//        val ivIcon: ImageView = view.findViewById(R.id.ivHourlyIcon)
//    }
//
//    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
//        val view = LayoutInflater.from(parent.context)
//            .inflate(R.layout.activity_hourly_item, parent, false)
//        return ViewHolder(view)
//    }
//
//    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
//        val forecast = forecasts[position]
//        holder.tvTime.text = forecast.time
//        holder.tvTemp.text = "${forecast.temp.toInt()}°"
//        holder.tvDesc.text = forecast.description
//
//        // Set icon berdasarkan kondisi cuaca
//        val iconRes = when {
//            forecast.icon.contains("01") -> R.raw.sun // Clear
//            forecast.icon.contains("02") || forecast.icon.contains("03") || forecast.icon.contains("04") -> R.raw.cloudy // Clouds
//            forecast.icon.contains("09") || forecast.icon.contains("10") -> R.raw.rainy // Rain
//            forecast.icon.contains("11") -> R.raw.petir // Thunderstorm
//            forecast.icon.contains("13") -> R.raw.location // Snow (ganti dengan icon snow kalau ada)
//            else -> R.raw.sun
//        }
//
//        // Untuk sementara pakai placeholder karena ImageView butuh drawable
//        // Nanti bisa diganti dengan Glide untuk load icon dari URL
//        holder.ivIcon.setImageResource(android.R.drawable.ic_menu_gallery)
//    }
//
//    override fun getItemCount() = forecasts.size
//}
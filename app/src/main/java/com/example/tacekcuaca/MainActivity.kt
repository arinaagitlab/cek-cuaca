package com.example.tacekcuaca

import android.Manifest
import android.annotation.SuppressLint
import android.content.pm.PackageManager
import android.location.Location
import android.os.Bundle
import android.view.animation.DecelerateInterpolator
import android.view.animation.OvershootInterpolator
import android.view.inputmethod.InputMethodManager
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.airbnb.lottie.LottieAnimationView
import com.example.tacekcuaca.models.DailyForecast
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.material.appbar.AppBarLayout
import kotlin.math.abs
import org.json.JSONObject
import java.net.URL
import java.text.SimpleDateFormat
import java.util.*
import kotlin.concurrent.thread

class MainActivity : AppCompatActivity() {

    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private lateinit var tvCity: TextView
    private lateinit var tvTemp: TextView
    private lateinit var tvCondition: TextView
    private lateinit var tvTime: TextView
    private lateinit var tvHumidity: TextView
    private lateinit var tvWind: TextView
    private lateinit var tvPressure: TextView
    private lateinit var lottieWeather: LottieAnimationView
    private lateinit var etSearchLocation: EditText
    private lateinit var btnSearch: ImageView
    private lateinit var rvDaily: RecyclerView

    private val apiKey = "5e7feb8853be1bf6123b222cdaf5777a" // ⬅️ GANTI DENGAN API KEY KAMU!

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Initialize views
        tvCity = findViewById(R.id.tvCity)
        tvTemp = findViewById(R.id.tvTemp)
        tvCondition = findViewById(R.id.tvCondition)
        tvTime = findViewById(R.id.tvTime)
        tvHumidity = findViewById(R.id.tvHumidity)
        tvWind = findViewById(R.id.tvWind)
        tvPressure = findViewById(R.id.tvPressure)
        lottieWeather = findViewById(R.id.lottieWeather)
        etSearchLocation = findViewById(R.id.etSearchLocation)
        btnSearch = findViewById(R.id.btnSearch)
        rvDaily = findViewById(R.id.rvDaily)

        // Setup RecyclerView
        rvDaily.layoutManager = LinearLayoutManager(this)

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)

        startClock()
        setupSearchListener()
        setupInitialAnimations()
        requestLocationPermission()
    }

    // 🎨 Setup Initial Animations (hide elements first)
    private fun setupInitialAnimations() {
        tvCity.alpha = 0f
        tvTemp.alpha = 0f
        tvCondition.alpha = 0f
        lottieWeather.alpha = 0f
        tvHumidity.alpha = 0f
        tvWind.alpha = 0f
        tvPressure.alpha = 0f

        tvTemp.scaleX = 0.3f
        tvTemp.scaleY = 0.3f
        lottieWeather.scaleX = 0.5f
        lottieWeather.scaleY = 0.5f
    }

    // 🎬 Animate UI Elements (premium entrance animations)
    private fun animateUIElements() {
        // City name - fade + slide from top
        tvCity.animate()
            .alpha(1f)
            .translationYBy(-30f)
            .setDuration(600)
            .setInterpolator(DecelerateInterpolator())
            .start()

        // Lottie weather - scale + fade with bounce
        lottieWeather.postDelayed({
            lottieWeather.animate()
                .alpha(1f)
                .scaleX(1f)
                .scaleY(1f)
                .setDuration(800)
                .setInterpolator(OvershootInterpolator(1.2f))
                .start()
        }, 200)

        // Temperature - BIG scale-in effect
        tvTemp.postDelayed({
            tvTemp.animate()
                .alpha(1f)
                .scaleX(1f)
                .scaleY(1f)
                .setDuration(700)
                .setInterpolator(OvershootInterpolator(1.5f))
                .start()
        }, 400)

        // Condition - fade in
        tvCondition.postDelayed({
            tvCondition.animate()
                .alpha(1f)
                .translationYBy(-20f)
                .setDuration(500)
                .setInterpolator(DecelerateInterpolator())
                .start()
        }, 600)

        // Weather details - staggered fade
        tvHumidity.postDelayed({
            tvHumidity.animate()
                .alpha(1f)
                .translationXBy(-20f)
                .setDuration(500)
                .setInterpolator(DecelerateInterpolator())
                .start()
        }, 800)

        tvWind.postDelayed({
            tvWind.animate()
                .alpha(1f)
                .setDuration(500)
                .setInterpolator(DecelerateInterpolator())
                .start()
        }, 950)

        tvPressure.postDelayed({
            tvPressure.animate()
                .alpha(1f)
                .translationXBy(20f)
                .setDuration(500)
                .setInterpolator(DecelerateInterpolator())
                .start()
        }, 1100)
    }

    // 🔍 Setup Search Listener
    private fun setupSearchListener() {
        btnSearch.setOnClickListener {
            val location = etSearchLocation.text.toString().trim()
            if (location.isNotEmpty()) {
                searchWeatherByCity(location)
                val imm = getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager
                imm.hideSoftInputFromWindow(etSearchLocation.windowToken, 0)
            } else {
                tvCity.text = "Masukkan nama lokasi"
            }
        }

        etSearchLocation.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == android.view.inputmethod.EditorInfo.IME_ACTION_SEARCH) {
                btnSearch.performClick()
                true
            } else {
                false
            }
        }
    }

    // 🌍 Search Weather by City Name
    private fun searchWeatherByCity(cityName: String) {
        tvCity.text = "Mencari $cityName..."
        thread {
            try {
                val currentUrl = "https://api.openweathermap.org/data/2.5/weather?q=$cityName&appid=$apiKey&units=metric&lang=id"
                val currentResponse = URL(currentUrl).readText()
                val currentJson = JSONObject(currentResponse)

                val lat = currentJson.getJSONObject("coord").getDouble("lat")
                val lon = currentJson.getJSONObject("coord").getDouble("lon")

                val forecastUrl = "https://api.openweathermap.org/data/2.5/forecast?lat=$lat&lon=$lon&appid=$apiKey&units=metric&lang=id"
                val forecastResponse = URL(forecastUrl).readText()
                val forecastJson = JSONObject(forecastResponse)

                runOnUiThread {
                    updateCurrentWeather(currentJson)
                    setupForecast(forecastJson)
                    animateUIElements()
                }

            } catch (e: Exception) {
                e.printStackTrace()
                runOnUiThread {
                    tvCity.text = "Lokasi tidak ditemukan"
                }
            }
        }
    }

    // 🕒 Real-Time Clock
    private fun startClock() {
        val handler = android.os.Handler(mainLooper)
        val runnable = object : Runnable {
            override fun run() {
                val sdf = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
                tvTime.text = sdf.format(Date())
                handler.postDelayed(this, 1000)
            }
        }
        handler.post(runnable)
    }

    // 📍 Permission Launcher
    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) getLastLocation()
        else tvCity.text = "Izin lokasi ditolak"
    }

    // 🔐 Request Location Permission
    private fun requestLocationPermission() {
        when {
            ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED -> {
                getLastLocation()
            }
            else -> permissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
        }
    }

    // 🎯 Get Last Location
    @SuppressLint("MissingPermission")
    private fun getLastLocation() {
        fusedLocationClient.lastLocation.addOnSuccessListener { location: Location? ->
            location?.let {
                fetchWeather(it.latitude, it.longitude)
            } ?: run {
                tvCity.text = "Lokasi tidak ditemukan"
            }
        }
    }

    // 🌤️ Fetch Weather from API
    private fun fetchWeather(lat: Double, lon: Double) {
        thread {
            try {
                val currentUrl = "https://api.openweathermap.org/data/2.5/weather?lat=$lat&lon=$lon&appid=$apiKey&units=metric&lang=id"
                val currentResponse = URL(currentUrl).readText()
                val currentJson = JSONObject(currentResponse)

                val forecastUrl = "https://api.openweathermap.org/data/2.5/forecast?lat=$lat&lon=$lon&appid=$apiKey&units=metric&lang=id"
                val forecastResponse = URL(forecastUrl).readText()
                val forecastJson = JSONObject(forecastResponse)

                runOnUiThread {
                    updateCurrentWeather(currentJson)
                    setupForecast(forecastJson)
                    animateUIElements()
                }

            } catch (e: Exception) {
                e.printStackTrace()
                runOnUiThread {
                    tvCity.text = "Gagal memuat data"
                }
            }
        }
    }

    // 🌡️ Update Current Weather
    private fun updateCurrentWeather(json: JSONObject) {
        val city = json.getString("name")
        val temp = json.getJSONObject("main").getDouble("temp")
        val condition = json.getJSONArray("weather").getJSONObject(0).getString("main")
        val description = json.getJSONArray("weather").getJSONObject(0).getString("description")
        val humidity = json.getJSONObject("main").getInt("humidity")
        val wind = json.getJSONObject("wind").getDouble("speed")
        val pressure = json.getJSONObject("main").getInt("pressure")

        tvCity.text = city
        tvTemp.text = "${temp.toInt()}°C"
        tvCondition.text = description.replaceFirstChar { it.uppercase() }
        tvHumidity.text = "💧 $humidity%"
        tvWind.text = "💨 ${wind} m/s"
        tvPressure.text = "🌡️ $pressure hPa"

        updateAnimation(condition)
    }

    // 🎨 Update Lottie Animation
    private fun updateAnimation(condition: String) {
        val animRes = when {
            condition.contains("Rain", true) -> R.raw.rainy
            condition.contains("Cloud", true) -> R.raw.cloudy
            condition.contains("Clear", true) -> R.raw.sun
            condition.contains("Thunder", true) -> R.raw.petir
            else -> R.raw.sun
        }
        lottieWeather.setAnimation(animRes)
        lottieWeather.playAnimation()
    }

    // 📊 Setup Forecast (Daily only)
    private fun setupForecast(forecastJson: JSONObject) {
        val list = forecastJson.getJSONArray("list")

        val dailyMap = mutableMapOf<String, MutableList<Double>>()
        val dailyIconMap = mutableMapOf<String, String>()
        val dailyDescMap = mutableMapOf<String, String>()

        for (i in 0 until list.length()) {
            val item = list.getJSONObject(i)
            val dt = item.getLong("dt")
            val temp = item.getJSONObject("main").getDouble("temp")
            val icon = item.getJSONArray("weather").getJSONObject(0).getString("icon")
            val desc = item.getJSONArray("weather").getJSONObject(0).getString("description")

            val calendar = Calendar.getInstance()
            calendar.timeInMillis = dt * 1000

            val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            val date = dateFormat.format(calendar.time)

            if (!dailyMap.containsKey(date)) {
                dailyMap[date] = mutableListOf()
                dailyIconMap[date] = icon
                dailyDescMap[date] = desc
            }
            dailyMap[date]?.add(temp)
        }

        val dailyList = mutableListOf<DailyForecast>()
        val dateDisplayFormat = SimpleDateFormat("EEE, dd MMM", Locale("id", "ID"))

        dailyMap.entries.take(5).forEach { entry ->
            val temps = entry.value
            val tempMin = temps.minOrNull() ?: 0.0
            val tempMax = temps.maxOrNull() ?: 0.0
            val dateStr = dateDisplayFormat.format(
                SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).parse(entry.key)!!
            )

            dailyList.add(
                DailyForecast(
                    date = dateStr,
                    tempMin = tempMin,
                    tempMax = tempMax,
                    icon = dailyIconMap[entry.key] ?: "",
                    description = dailyDescMap[entry.key]?.replaceFirstChar { it.uppercase() } ?: ""
                )
            )
        }

        rvDaily.adapter = DailyAdapter(dailyList)
    }
}
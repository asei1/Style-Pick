package com.example.ui.viewmodel

import android.annotation.SuppressLint
import android.content.Context
import android.location.Location
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.database.OutfitPostEntity
import com.example.data.database.SavedStyleEntity
import com.example.data.database.UserProfileEntity
import com.example.data.repository.FashionRepository
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

sealed interface WeatherUIState {
    object Loading : WeatherUIState
    data class Success(
        val temp: Float,
        val apparentTemp: Float,
        val humidity: Int,
        val weatherCode: Int,
        val windSpeed: Float,
        val locationName: String
    ) : WeatherUIState
    data class Error(val message: String) : WeatherUIState
}

sealed interface GeminiUIState {
    object Idle : GeminiUIState
    object Loading : GeminiUIState
    data class Success(
        val top: String,
        val bottom: String,
        val outer: String,
        val footwear: String,
        val accessory: String,
        val guide: String
    ) : GeminiUIState
    data class Error(val message: String) : GeminiUIState
}

class FashionViewModel(private val repository: FashionRepository) : ViewModel() {

    // 1. User Profile Flow
    val userProfile: StateFlow<UserProfileEntity> = repository.profileFlow
        .map { it ?: UserProfileEntity() }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = UserProfileEntity()
        )

    // 2. Weather State Flow
    private val _weatherState = MutableStateFlow<WeatherUIState>(WeatherUIState.Loading)
    val weatherState: StateFlow<WeatherUIState> = _weatherState.asStateFlow()

    // 3. Gemini Recommendation State Flow
    private val _geminiState = MutableStateFlow<GeminiUIState>(GeminiUIState.Idle)
    val geminiState: StateFlow<GeminiUIState> = _geminiState.asStateFlow()

    // 4. Style Library Database Flow
    val styleLibrary: StateFlow<List<SavedStyleEntity>> = repository.stylesFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // 5. User Outfits Log Flow
    val outfitPosts: StateFlow<List<OutfitPostEntity>> = repository.postsFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // 6. DB-based recommendation flow filtered by current temperature and user profile
    val dbRecommendations: StateFlow<List<SavedStyleEntity>> = combine(
        repository.stylesFlow,
        userProfile,
        _weatherState
    ) { styles, profile, weather ->
        if (weather is WeatherUIState.Success) {
            val currentTemp = weather.temp
            styles.filter { style ->
                // Filter by temperature range
                currentTemp >= style.tempMin && currentTemp <= style.tempMax &&
                // Filter by gender match: Common/Unisex is always fine, otherwise must match user gender
                (style.gender == "공용" || style.gender == "전체" || style.gender == profile.gender) &&
                // Filter by age match
                (style.ageGroup == "전체" || style.ageGroup == profile.ageGroup)
            }
        } else {
            emptyList()
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    init {
        viewModelScope.launch {
            // Seed default styles on first run
            repository.ensurePrepopulatedStyles()
            // Fetch initial weather for default location
            val profile = repository.getProfile() ?: UserProfileEntity()
            loadWeatherForCoordinates(profile.lastLatitude, profile.lastLongitude, profile.lastLocationName)
        }
    }

    // Update profile (gender, age) and trigger weather/Gemini refresh
    fun updateProfile(gender: String, ageGroup: String) {
        viewModelScope.launch {
            val currentProfile = repository.getProfile() ?: UserProfileEntity()
            val updated = currentProfile.copy(gender = gender, ageGroup = ageGroup)
            repository.saveProfile(updated)
            // Re-trigger recommendations when profile changes
            refreshAIStylist()
        }
    }

    // Update theme mode (SYSTEM, LIGHT, DARK)
    fun updateThemeMode(themeMode: String) {
        viewModelScope.launch {
            val currentProfile = repository.getProfile() ?: UserProfileEntity()
            val updated = currentProfile.copy(themeMode = themeMode)
            repository.saveProfile(updated)
        }
    }

    // Update location name manually
    fun updateLocationManually(cityName: String, lat: Double, lon: Double) {
        viewModelScope.launch {
            val currentProfile = repository.getProfile() ?: UserProfileEntity()
            val updated = currentProfile.copy(
                lastLocationName = cityName,
                lastLatitude = lat,
                lastLongitude = lon
            )
            repository.saveProfile(updated)
            loadWeatherForCoordinates(lat, lon, cityName)
        }
    }

    // Trigger weather reload
    fun loadWeatherForCoordinates(lat: Double, lon: Double, cityName: String) {
        viewModelScope.launch {
            _weatherState.value = WeatherUIState.Loading
            try {
                val weatherData = repository.fetchWeather(lat, lon)
                _weatherState.value = WeatherUIState.Success(
                    temp = weatherData.temperature,
                    apparentTemp = weatherData.apparentTemperature,
                    humidity = weatherData.humidity,
                    weatherCode = weatherData.weatherCode,
                    windSpeed = weatherData.windSpeed,
                    locationName = cityName
                )
                // Automatically fetch AI recommendation on successful weather load
                fetchAIOutfitRecommendation(weatherData.temperature, weatherData.weatherCode)
            } catch (e: Exception) {
                Log.e("FashionViewModel", "Error fetching weather: ", e)
                _weatherState.value = WeatherUIState.Error("날씨 정보를 가져오는 데 실패했습니다: ${e.localizedMessage}")
            }
        }
    }

    // Refresh using GPS (actual device location)
    @SuppressLint("MissingPermission")
    fun refreshLocationWithGPS(context: Context) {
        _weatherState.value = WeatherUIState.Loading
        val fusedLocationClient = LocationServices.getFusedLocationProviderClient(context)
        
        try {
            fusedLocationClient.getCurrentLocation(Priority.PRIORITY_BALANCED_POWER_ACCURACY, null)
                .addOnSuccessListener { location: Location? ->
                    if (location != null) {
                        updateLocationWithCoordinates(location.latitude, location.longitude, "실시간 내 위치")
                    } else {
                        fusedLocationClient.lastLocation.addOnSuccessListener { lastLoc: Location? ->
                            if (lastLoc != null) {
                                updateLocationWithCoordinates(lastLoc.latitude, lastLoc.longitude, "내 주변")
                            } else {
                                // Default fallback to Seoul
                                viewModelScope.launch {
                                    val profile = repository.getProfile() ?: UserProfileEntity()
                                    loadWeatherForCoordinates(profile.lastLatitude, profile.lastLongitude, "${profile.lastLocationName} (GPS 실패)")
                                }
                            }
                        }.addOnFailureListener { e ->
                            _weatherState.value = WeatherUIState.Error("GPS 조회 실패: ${e.localizedMessage}")
                        }
                    }
                }
                .addOnFailureListener { e ->
                    _weatherState.value = WeatherUIState.Error("GPS 오류: ${e.localizedMessage}")
                }
        } catch (e: SecurityException) {
            _weatherState.value = WeatherUIState.Error("위치 권한이 거부되었습니다. 설정에서 권한을 허용해 주세요.")
        }
    }

    private fun updateLocationWithCoordinates(lat: Double, lon: Double, label: String) {
        viewModelScope.launch {
            val currentProfile = repository.getProfile() ?: UserProfileEntity()
            val updated = currentProfile.copy(
                lastLocationName = label,
                lastLatitude = lat,
                lastLongitude = lon
            )
            repository.saveProfile(updated)
            loadWeatherForCoordinates(lat, lon, label)
        }
    }

    // AI recommendation manually triggered
    fun refreshAIStylist() {
        val weather = _weatherState.value
        if (weather is WeatherUIState.Success) {
            fetchAIOutfitRecommendation(weather.temp, weather.weatherCode)
        }
    }

    private fun fetchAIOutfitRecommendation(temp: Float, weatherCode: Int) {
        viewModelScope.launch {
            _geminiState.value = GeminiUIState.Loading
            val profile = userProfile.value
            val weatherDesc = getWeatherDescription(weatherCode)
            
            try {
                val recommendationText = repository.getGeminiRecommendation(
                    temp = temp,
                    weatherDesc = weatherDesc,
                    gender = profile.gender,
                    age = profile.ageGroup
                )
                _geminiState.value = parseGeminiResponse(recommendationText)
            } catch (e: Exception) {
                _geminiState.value = GeminiUIState.Error("AI 추천을 생성하지 못했습니다: ${e.localizedMessage}")
            }
        }
    }

    // Save style to the style catalog
    fun saveCustomStyle(name: String, tempMin: Float, tempMax: Float, top: String, bottom: String, outer: String, footwear: String, accessory: String, description: String) {
        viewModelScope.launch {
            val profile = userProfile.value
            val newStyle = SavedStyleEntity(
                name = name,
                gender = profile.gender,
                ageGroup = profile.ageGroup,
                tempMin = tempMin,
                tempMax = tempMax,
                top = top,
                bottom = bottom,
                outer = outer,
                footwear = footwear,
                accessory = accessory,
                description = description,
                isCustom = true
            )
            repository.addStyle(newStyle)
        }
    }

    // Delete custom style from catalog
    fun deleteCustomStyle(id: Int) {
        viewModelScope.launch {
            repository.deleteStyleById(id)
        }
    }

    // Register today's outfit to diary log
    fun registerOutfitDiary(date: String, temp: Float, weatherDesc: String, top: String, bottom: String, outer: String, footwear: String, accessory: String, memo: String, satisfaction: Int) {
        viewModelScope.launch {
            val newPost = OutfitPostEntity(
                date = date,
                temperature = temp,
                weatherDescription = weatherDesc,
                top = top,
                bottom = bottom,
                outer = outer,
                footwear = footwear,
                accessory = accessory,
                memo = memo,
                satisfaction = satisfaction
            )
            repository.addPost(newPost)
        }
    }

    // Delete diary log
    fun deleteOutfitDiary(id: Int) {
        viewModelScope.launch {
            repository.deletePostById(id)
        }
    }

    // Parser for Gemini AI response
    private fun parseGeminiResponse(rawText: String): GeminiUIState {
        if (rawText.contains("API 키가 설정되지 않았습니다") || rawText.startsWith("Error:") || rawText.startsWith("AI 추천 생성 중 오류")) {
            return GeminiUIState.Error(rawText)
        }

        var top = ""
        var bottom = ""
        var outer = ""
        var footwear = ""
        var accessory = ""
        var guide = ""

        val lines = rawText.lines()
        for (line in lines) {
            val cleanLine = line.trim()
            when {
                cleanLine.startsWith("상의:") -> top = cleanLine.substringAfter("상의:").trim()
                cleanLine.startsWith("하의:") -> bottom = cleanLine.substringAfter("하의:").trim()
                cleanLine.startsWith("아우터:") || cleanLine.startsWith("외투:") -> outer = cleanLine.substringAfter(":").trim()
                cleanLine.startsWith("신발:") -> footwear = cleanLine.substringAfter("신발:").trim()
                cleanLine.startsWith("액세서리:") || cleanLine.startsWith("소품:") -> accessory = cleanLine.substringAfter(":").trim()
                cleanLine.startsWith("스타일리스트 가이드:") || cleanLine.startsWith("추천이유:") || cleanLine.startsWith("가이드:") -> guide = cleanLine.substringAfter(":").trim()
            }
        }

        // Fallbacks if formatting is different
        if (top.isEmpty()) top = "체형에 맞는 어울리는 상의"
        if (bottom.isEmpty()) bottom = "스타일리시한 하의"
        if (outer.isEmpty()) outer = "기온에 맞는 아우터"
        if (footwear.isEmpty()) footwear = "매칭 슈즈"
        if (accessory.isEmpty()) accessory = "패션 소품"
        if (guide.isEmpty()) {
            guide = if (rawText.length > 10) rawText else "오늘 온도와 성별에 맞춰 편안하고 멋스러운 옷차림을 준비해보세요!"
        }

        return GeminiUIState.Success(
            top = top,
            bottom = bottom,
            outer = outer,
            footwear = footwear,
            accessory = accessory,
            guide = guide
        )
    }

    // Helper for weather code mapping to Korean description
    fun getWeatherDescription(code: Int): String {
        return when (code) {
            0 -> "맑음"
            1, 2, 3 -> "구름조금/흐림"
            45, 48 -> "안개"
            51, 53, 55 -> "이슬비"
            61, 63, 65 -> "비"
            71, 73, 75 -> "눈"
            80, 81, 82 -> "소나기"
            95, 96, 99 -> "뇌우 (번개)"
            else -> "흐림"
        }
    }

    fun getWeatherEmoji(code: Int): String {
        return when (code) {
            0 -> "☀️"
            1, 2, 3 -> "⛅"
            45, 48 -> "🌫️"
            51, 53, 55 -> "🌧️"
            61, 63, 65 -> "🌧️"
            71, 73, 75 -> "❄️"
            80, 81, 82 -> "🌦️"
            95, 96, 99 -> "⚡"
            else -> "☁️"
        }
    }
}

class FashionViewModelFactory(private val repository: FashionRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(FashionViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return FashionViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

package com.example.data.repository

import android.util.Log
import com.example.BuildConfig
import com.example.data.database.*
import com.example.data.network.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class FashionRepository(
    private val userProfileDao: UserProfileDao,
    private val savedStyleDao: SavedStyleDao,
    private val outfitPostDao: OutfitPostDao
) {
    val profileFlow: Flow<UserProfileEntity?> = userProfileDao.getProfileFlow()
    val stylesFlow: Flow<List<SavedStyleEntity>> = savedStyleDao.getAllStylesFlow()
    val postsFlow: Flow<List<OutfitPostEntity>> = outfitPostDao.getAllPostsFlow()

    suspend fun getProfile(): UserProfileEntity? = withContext(Dispatchers.IO) {
        userProfileDao.getProfile()
    }

    suspend fun saveProfile(profile: UserProfileEntity) = withContext(Dispatchers.IO) {
        userProfileDao.insertOrUpdateProfile(profile)
    }

    suspend fun addStyle(style: SavedStyleEntity) = withContext(Dispatchers.IO) {
        savedStyleDao.insertStyle(style)
    }

    suspend fun deleteStyleById(id: Int) = withContext(Dispatchers.IO) {
        savedStyleDao.deleteStyleById(id)
    }

    suspend fun addPost(post: OutfitPostEntity) = withContext(Dispatchers.IO) {
        outfitPostDao.insertPost(post)
    }

    suspend fun deletePostById(id: Int) = withContext(Dispatchers.IO) {
        outfitPostDao.deletePostById(id)
    }

    suspend fun fetchWeather(lat: Double, lon: Double): CurrentWeatherData = withContext(Dispatchers.IO) {
        val response = WeatherApiService.service.getCurrentWeather(lat, lon)
        response.current
    }

    suspend fun getGeminiRecommendation(
        temp: Float,
        weatherDesc: String,
        gender: String,
        age: String
    ): String = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            return@withContext "API 키가 설정되지 않았습니다. AI Studio의 Secrets 패널에서 GEMINI_API_KEY를 구성해 주세요."
        }

        val prompt = """
            당신은 최고의 개인 패션 스타일리스트 AI입니다. 다음 세부 정보를 바탕으로 한국 사용자에게 꼭 맞는 최적의 옷차림 코디를 친근하고 위트 있는 한국어 말투로 제안해 주세요.
            
            [현재 상황 정보]
            - 현재 온도: ${temp}°C
            - 현재 날씨 상태: $weatherDesc
            - 사용자 성별: $gender
            - 사용자 나이대: $age
            
            [답변 양식]
            반드시 아래의 양식 구분을 지켜서 텍스트로만 답변을 반환해 주세요.
            
            상의: (추천할 구체적인 상의 품목과 색상 조합)
            하의: (추천할 구체적인 하의 품목)
            아우터: (추천할 외투 및 겉옷, 필요 없을 시 '없음'으로 기재)
            신발: (어울리는 신발 추천)
            액세서리: (포인트가 될 액세서리나 우산 등의 소품)
            스타일리스트 가이드: (왜 이 코디를 추천하는지 온도와 날씨 상태를 언급하며 따뜻하고 친근하게 조언해주는 2~3줄 분량의 조언)
        """.trimIndent()

        val request = GeminiRequest(
            contents = listOf(
                GeminiContent(
                    parts = listOf(GeminiPart(text = prompt))
                )
            ),
            generationConfig = GeminiGenerationConfig(temperature = 0.7f)
        )

        try {
            val response = GeminiApiService.service.generateContent(apiKey, request)
            response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
                ?: "추천 결과를 가져오지 못했습니다. 다시 시도해 주세요."
        } catch (e: Exception) {
            Log.e("FashionRepository", "Gemini API error: ", e)
            "AI 추천 생성 중 오류가 발생했습니다: ${e.localizedMessage}"
        }
    }

    suspend fun ensurePrepopulatedStyles() = withContext(Dispatchers.IO) {
        val existing = savedStyleDao.getAllStyles()
        if (existing.isEmpty()) {
            val defaultStyles = listOf(
                SavedStyleEntity(
                    name = "포근한 캐주얼 (가을/봄)",
                    gender = "공용",
                    ageGroup = "전체",
                    tempMin = 12f,
                    tempMax = 19f,
                    top = "루즈핏 맨투맨 (스웨트셔츠) 또는 스트라이프 긴팔티",
                    bottom = "내추럴 크림진 또는 편안한 세미와이드 팬츠",
                    outer = "가벼운 가디건 또는 데님 자켓",
                    footwear = "화이트 클래식 스니커즈",
                    accessory = "캔버스 숄더백, 볼캡",
                    description = "선선한 바람이 부는 완연한 봄과 가을 날씨에 잘 어울리는 기본적이고 세련된 캐주얼 스타일입니다."
                ),
                SavedStyleEntity(
                    name = "따뜻한 한파 대비 룩 (겨울)",
                    gender = "공용",
                    ageGroup = "전체",
                    tempMin = -20f,
                    tempMax = 4f,
                    top = "하이넥 터틀넥 니트, 보온 메리야스(레이어드)",
                    bottom = "안감 기모 코듀로이(골덴) 팬츠 또는 기모 슬랙스",
                    outer = "구스다운 롱패딩 또는 극세사 숏패딩",
                    footwear = "따뜻한 가죽 안감 스니커즈 또는 방한 어그부츠",
                    accessory = "두툼한 캐시미어 머플러, 가죽 스마트폰 터치 장갑",
                    description = "영하권의 칼바람에 대비하여 온몸의 열을 지켜주는 가장 따뜻한 보온 중심 스타일입니다."
                ),
                SavedStyleEntity(
                    name = "체크 레이어드 스트릿 (청년)",
                    gender = "남성",
                    ageGroup = "20대",
                    tempMin = 14f,
                    tempMax = 22f,
                    top = "그래픽 인쇄 프린팅 반팔티 & 체크 셔츠 겉에 걸침",
                    bottom = "블랙 와이드 카고 팬츠",
                    outer = "오버핏 바람막이 자켓",
                    footwear = "청키 러너 스니커즈",
                    accessory = "실버 체인 가죽 팔찌, 비니",
                    description = "트렌디하고 캐주얼한 스트릿 패션을 즐기는 10~20대 남성들을 위한 경쾌한 코디입니다."
                ),
                SavedStyleEntity(
                    name = "미니멀 세련 오피스 룩",
                    gender = "여성",
                    ageGroup = "30대",
                    tempMin = 10f,
                    tempMax = 18f,
                    top = "스탠드 카라 슬림 셔츠 또는 니트 타이 블라우스",
                    bottom = "스트레이트 핏 울 슬랙스 또는 에이치라인 스커트",
                    outer = "베이지 클래식 더블 트렌치 코트",
                    footwear = "단정한 스웨이드 힐 또는 깔끔한 가죽 로퍼",
                    accessory = "심플한 가죽 가방 (토트백), 시크한 가죽 벨트",
                    description = "직장 출근길이나 격식 있는 주말 약속에 최적화된 단정하고 우아한 미니멀 오피스 코디입니다."
                ),
                SavedStyleEntity(
                    name = "시원한 마린 룩 (한여름)",
                    gender = "공용",
                    ageGroup = "전체",
                    tempMin = 25f,
                    tempMax = 45f,
                    top = "통기성 우수한 마(린넨) 셔츠 또는 화이트 오버핏 반팔",
                    bottom = "린넨 하프 반바지 또는 시원한 아이스 실크 슬랙스",
                    outer = "없음",
                    footwear = "편안한 에스파듀 슬립온 또는 가죽 피셔맨 샌들",
                    accessory = "UV 차단 패션 선글라스, 실버 볼드 링",
                    description = "찌는 듯한 더위에도 우아한 휴양지 무드와 상쾌함을 유지할 수 있는 린넨 마린 스타일입니다."
                ),
                SavedStyleEntity(
                    name = "댄디 가을 니트 웨어 (남성)",
                    gender = "남성",
                    ageGroup = "30대",
                    tempMin = 8f,
                    tempMax = 15f,
                    top = "깔끔한 화이트 셔츠 & 베이지 브이넥 케이블 니트 레이어드",
                    bottom = "다크 그레이 세미 테이퍼드 치노 팬츠",
                    outer = "모던 네이비 울 블레이저",
                    footwear = "브라운 가죽 더비 슈즈 또는 첼시 부츠",
                    accessory = "클래식 메탈 손목시계, 사파이어 스카프",
                    description = "지적이고 댄디한 매력을 극대화하여 연출하는 남성의 대표적인 가을 데이트, 세미 비즈니스 코디입니다."
                )
            )
            for (style in defaultStyles) {
                savedStyleDao.insertStyle(style)
            }
        }
    }
}

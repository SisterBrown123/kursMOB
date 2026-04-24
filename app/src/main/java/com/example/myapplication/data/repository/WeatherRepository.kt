package com.example.myapplication.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.myapplication.data.api.CityApiService
import com.example.myapplication.data.api.WeatherApiService
import com.example.myapplication.data.model.City
import com.example.myapplication.data.model.DayWeather
import com.example.myapplication.data.model.toDayWeatherList
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "weather_prefs")

class WeatherRepository(private val context: Context) {

    private val moshi = Moshi.Builder()
        .add(KotlinJsonAdapterFactory())
        .build()

    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor(loggingInterceptor)
        .build()

    private val cityApiService: CityApiService = Retrofit.Builder()
        .baseUrl(CityApiService.BASE_URL)
        .client(okHttpClient)
        .addConverterFactory(MoshiConverterFactory.create(moshi))
        .build()
        .create(CityApiService::class.java)

    private val weatherApiService: WeatherApiService = Retrofit.Builder()
        .baseUrl(WeatherApiService.BASE_URL)
        .client(okHttpClient)
        .addConverterFactory(MoshiConverterFactory.create(moshi))
        .build()
        .create(WeatherApiService::class.java)

    private val cityListAdapter = moshi.adapter<List<City>>(
        Types.newParameterizedType(List::class.java, City::class.java)
    )

    suspend fun searchCities(name: String): List<City> {
        val results = cityApiService.searchCity(name)
        return results.map { city ->
            city.copy(displayName = getRussianName(city.name))
        }
    }

    suspend fun saveCitiesOrder(cities: List<City>) {
        context.dataStore.edit { preferences ->
            preferences[CITIES_KEY] = cityListAdapter.toJson(cities)
        }
    }

    suspend fun getWeather(latitude: Double, longitude: Double): List<DayWeather> {
        val response = weatherApiService.getWeather(latitude, longitude)
        return response.toDayWeatherList()
    }

    fun getSavedCities(): Flow<List<City>> {
        return context.dataStore.data.map { preferences ->
            val json = preferences[CITIES_KEY]
            if (json == null) {
                DEFAULT_CITIES
            } else {
                cityListAdapter.fromJson(json) ?: emptyList()
            }
        }
    }

    suspend fun initializeDefaultCities() {
        context.dataStore.edit { preferences ->
            if (preferences[CITIES_KEY] == null) {
                preferences[CITIES_KEY] = cityListAdapter.toJson(DEFAULT_CITIES)
            }
        }
    }

    suspend fun saveCity(city: City) {
        context.dataStore.edit { preferences ->
            val currentJson = preferences[CITIES_KEY] ?: "[]"
            val currentList = cityListAdapter.fromJson(currentJson)?.toMutableList() ?: mutableListOf()
            if (currentList.none { it.name == city.name && it.country == city.country }) {
                currentList.add(city)
                preferences[CITIES_KEY] = cityListAdapter.toJson(currentList)
            }
        }
    }

    suspend fun removeCity(city: City) {
        context.dataStore.edit { preferences ->
            val currentJson = preferences[CITIES_KEY] ?: "[]"
            val currentList = cityListAdapter.fromJson(currentJson)?.toMutableList() ?: mutableListOf()
            currentList.removeIf { it.name == city.name && it.country == city.country }
            preferences[CITIES_KEY] = cityListAdapter.toJson(currentList)
        }
    }

    companion object {
        private val CITIES_KEY = stringPreferencesKey("saved_cities")

        val DEFAULT_CITIES = listOf(
            City(name = "Izhevsk", latitude = 56.8519, longitude = 53.2114, country = "RU", displayName = "Ижевск"),
            City(name = "Votkinsk", latitude = 57.0519, longitude = 53.9894, country = "RU", displayName = "Воткинск"),
            City(name = "Sarapul", latitude = 56.4692, longitude = 53.7978, country = "RU", displayName = "Сарапул"),
            City(name = "Moscow", latitude = 55.7558, longitude = 37.6173, country = "RU", displayName = "Москва"),
            City(name = "Saint Petersburg", latitude = 59.9375, longitude = 30.3086, country = "RU", displayName = "Санкт-Петербург")
        )

        private val RUSSIAN_CITY_NAMES = mapOf(
            "moscow" to "Москва",
            "saint petersburg" to "Санкт-Петербург",
            "izhevsk" to "Ижевск",
            "votkinsk" to "Воткинск",
            "sarapul" to "Сарапул",
            "kazan" to "Казань",
            "novosibirsk" to "Новосибирск",
            "yekaterinburg" to "Екатеринбург",
            "nizhny novgorod" to "Нижний Новгород",
            "chelyabinsk" to "Челябинск",
            "samara" to "Самара",
            "omsk" to "Омск",
            "rostov-on-don" to "Ростов-на-Дону",
            "ufa" to "Уфа",
            "krasnoyarsk" to "Красноярск",
            "voronezh" to "Воронеж",
            "perm" to "Пермь",
            "volgograd" to "Волгоград",
            "krasnodar" to "Краснодар",
            "tyumen" to "Тюмень",
            "saratov" to "Саратов",
            "tolyatti" to "Тольятти",
            "izhevsk" to "Ижевск",
            "barnaul" to "Барнаул",
            "ulyanovsk" to "Ульяновск",
            "irkutsk" to "Иркутск",
            "vladivostok" to "Владивосток",
            "yaroslavl" to "Ярославль",
            "khabarovsk" to "Хабаровск",
            "makhachkala" to "Махачкала",
            "tomsk" to "Томск",
            "orenburg" to "Оренбург",
            "kemerovo" to "Кемерово",
            "novokuznetsk" to "Новокузнецк",
            "ryazan" to "Рязань",
            "astrakhan" to "Астрахань",
            "naberezhnye chelny" to "Набережные Челны",
            "penza" to "Пенза",
            "kirov" to "Киров",
            "lipetsk" to "Липецк",
            "cheboksary" to "Чебоксары",
            "balashikha" to "Балашиха",
            "kaliningrad" to "Калининград",
            "tula" to "Тула",
            "kursk" to "Курск",
            "sochi" to "Сочи",
            "stavropol" to "Ставрополь",
            "ulan-ude" to "Улан-Удэ",
            "tver" to "Тверь",
            "magnitogorsk" to "Магнитогорск",
            "bryansk" to "Брянск",
            "ivanovo" to "Иваново",
            "belgorod" to "Белгород",
            "surgut" to "Сургут",
            "vladimir" to "Владимир",
            "nizhny tagil" to "Нижний Тагил",
            "arkhangelsk" to "Архангельск",
            "chita" to "Чита",
            "kaluga" to "Калуга",
            "smolensk" to "Смоленск",
            "volzhsky" to "Волжский",
            "kurgan" to "Курган",
            "cherepovets" to "Череповец",
            "orel" to "Орёл",
            "saransk" to "Саранск",
            "vologda" to "Вологда",
            "yakutsk" to "Якутск",
            "vladikavkaz" to "Владикавказ",
            "murmansk" to "Мурманск",
            "tambov" to "Тамбов",
            "grozny" to "Грозный",
            "kostroma" to "Кострома",
            "novorossiysk" to "Новороссийск",
            "petrozavodsk" to "Петрозаводск",
            "yoshkar-ola" to "Йошкар-Ола",
            "sterlitamak" to "Стерлитамак",
            "taganrog" to "Таганрог",
            "komsomolsk-on-amur" to "Комсомольск-на-Амуре",
            "syktyvkar" to "Сыктывкар",
            "nalchik" to "Нальчик",
            "nizhnevartovsk" to "Нижневартовск",
            "shakhty" to "Шахты",
            "dzerzhinsk" to "Дзержинск",
            "orsk" to "Орск",
            "bratsk" to "Братск",
            "angarsk" to "Ангарск",
            "engels" to "Энгельс",
            "blagoveshchensk" to "Благовещенск",
            "stary oskol" to "Старый Оскол",
            "veliky novgorod" to "Великий Новгород",
            "korolev" to "Королёв",
            "pskov" to "Псков"
        )

        fun getRussianName(englishName: String): String {
            return RUSSIAN_CITY_NAMES[englishName.lowercase()] ?: englishName
        }
    }
}

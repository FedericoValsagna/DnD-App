package com.valsagnapps.dndapp

import android.util.Log
import com.valsagnapps.dndapp.data.CharacterRepository
import com.valsagnapps.dndapp.data.CombatRepository
import com.valsagnapps.dndapp.data.ConditionRepository
import com.valsagnapps.dndapp.data.RemoteCharacterRepository
import com.valsagnapps.dndapp.data.RemoteCombatRepository
import com.valsagnapps.dndapp.data.RemoteConditionRepository
import com.valsagnapps.dndapp.data.RemoteSpellRepository
import com.valsagnapps.dndapp.data.RemoteSpellcastingRepository
import com.valsagnapps.dndapp.data.SpellRepository
import com.valsagnapps.dndapp.data.SpellcastingRepository
import com.valsagnapps.dndapp.data.remote.CharacterApi
import com.valsagnapps.dndapp.data.remote.CombatApi
import com.valsagnapps.dndapp.data.remote.ConditionApi
import com.valsagnapps.dndapp.data.remote.SpellApi
import com.valsagnapps.dndapp.data.remote.SpellcastingApi
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

/** Creates the app's long-lived dependencies once (manual dependency injection). */
class AppContainer(baseUrl: String = BuildConfig.BASE_URL) {

    private val json = Json { ignoreUnknownKeys = true }

    // In debug, every request, response and connection error goes to Logcat (filter: tag:DnDHttp).
    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor(
            HttpLoggingInterceptor { message -> Log.d(HTTP_LOG_TAG, message) }.apply {
                level = if (BuildConfig.DEBUG) {
                    HttpLoggingInterceptor.Level.BODY
                } else {
                    HttpLoggingInterceptor.Level.NONE
                }
            },
        )
        .build()

    private val retrofit = Retrofit.Builder()
        .baseUrl(baseUrl)
        .client(okHttpClient)
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .build()

    val characterRepository: CharacterRepository =
        RemoteCharacterRepository(
            api = retrofit.create(CharacterApi::class.java),
            json = json,
            logFailure = { e -> Log.w(REPOSITORY_LOG_TAG, "Request failed", e) },
        )

    val combatRepository: CombatRepository =
        RemoteCombatRepository(
            api = retrofit.create(CombatApi::class.java),
            json = json,
            logFailure = { e -> Log.w(REPOSITORY_LOG_TAG, "Request failed", e) },
        )

    val conditionRepository: ConditionRepository =
        RemoteConditionRepository(
            api = retrofit.create(ConditionApi::class.java),
            json = json,
            logFailure = { e -> Log.w(REPOSITORY_LOG_TAG, "Request failed", e) },
        )

    val spellcastingRepository: SpellcastingRepository =
        RemoteSpellcastingRepository(
            api = retrofit.create(SpellcastingApi::class.java),
            json = json,
            logFailure = { e -> Log.w(REPOSITORY_LOG_TAG, "Request failed", e) },
        )

    val spellRepository: SpellRepository =
        RemoteSpellRepository(
            api = retrofit.create(SpellApi::class.java),
            json = json,
            logFailure = { e -> Log.w(REPOSITORY_LOG_TAG, "Request failed", e) },
        )

    private companion object {
        const val HTTP_LOG_TAG = "DnDHttp"
        const val REPOSITORY_LOG_TAG = "DnDRepository"
    }
}

package `in`.motionlite.data.remote

import android.content.Context
import `in`.motionlite.data.session.MotionSessionStore
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.Response as OkHttpResponse
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object MotionApiClient {
    const val BASE_URL = "https://learning.motion.ac.in/motioneducation/api/v1/"

    @Volatile
    private var apiInstance: MotionApi? = null

    fun api(context: Context): MotionApi {
        return apiInstance ?: synchronized(this) {
            apiInstance ?: buildApi(context.applicationContext).also {
                apiInstance = it
            }
        }
    }

    private fun buildApi(context: Context): MotionApi {
        val sessionStore = MotionSessionStore(context)
        val authInterceptor = Interceptor { chain ->
            val original = chain.request()
            val token = sessionStore.readAccessToken()

            val request = original.newBuilder()
                .header("Accept", "application/json")
                .apply {
                    if (!token.isNullOrBlank()) {
                        header("Authorization", "Bearer $token")
                    }
                }
                .build()

            val response: OkHttpResponse = chain.proceed(request)
            if (response.code == 401) {
                sessionStore.clear()
            }
            response
        }

        val client = OkHttpClient.Builder()
            .addInterceptor(authInterceptor)
            .connectTimeout(20, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .retryOnConnectionFailure(true)
            .build()

        return Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(MotionApi::class.java)
    }

    @Synchronized
    fun reset() {
        apiInstance = null
    }
}

package `in`.motionlite.data

import com.google.gson.JsonElement
import com.google.gson.JsonObject
import `in`.motionlite.data.remote.MotionApi
import `in`.motionlite.data.session.MotionSessionStore
import retrofit2.Response
import java.io.IOException
import java.util.concurrent.CancellationException

sealed interface MotionApiResult<out T> {
    data class Success<T>(
        val body: T?,
        val httpCode: Int
    ) : MotionApiResult<T>

    data class HttpError(
        val httpCode: Int,
        val errorBody: String?
    ) : MotionApiResult<Nothing>

    data class NetworkError(
        val message: String
    ) : MotionApiResult<Nothing>
}

/**
 * Repository boundary used by ViewModels. It exposes the Motion endpoints
 * without guessing undocumented JSON fields or response wrappers.
 */
class MotionRepository(
    private val api: MotionApi,
    private val sessionStore: MotionSessionStore
) {
    suspend fun verifyOtp(payload: JsonObject): MotionApiResult<JsonElement> =
        execute { api.verifyOtp(payload) }

    suspend fun getTestSeries(
        query: Map<String, String> = emptyMap()
    ): MotionApiResult<JsonElement> = execute { api.getTestSeries(query) }

    suspend fun getInstructions(
        query: Map<String, String> = emptyMap()
    ): MotionApiResult<JsonElement> = execute { api.getInstructions(query) }

    suspend fun getTestDetails(
        query: Map<String, String> = emptyMap()
    ): MotionApiResult<JsonElement> = execute { api.getTestDetails(query) }

    suspend fun saveExamAnswer(
        payload: JsonObject
    ): MotionApiResult<JsonElement> = execute { api.saveExamAnswer(payload) }

    suspend fun submitExam(
        payload: JsonObject
    ): MotionApiResult<JsonElement> = execute { api.submitExam(payload) }

    suspend fun getExamSummary(
        query: Map<String, String> = emptyMap()
    ): MotionApiResult<JsonElement> = execute { api.getExamSummary(query) }

    fun storeAccessToken(token: String) = sessionStore.saveAccessToken(token)

    fun clearSession() = sessionStore.clear()

    fun hasSession(): Boolean = sessionStore.hasSession()

    private suspend fun execute(
        request: suspend () -> Response<JsonElement>
    ): MotionApiResult<JsonElement> {
        return try {
            val response = request()
            if (response.isSuccessful) {
                MotionApiResult.Success(response.body(), response.code())
            } else {
                MotionApiResult.HttpError(
                    httpCode = response.code(),
                    errorBody = response.errorBody()?.string()
                )
            }
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (io: IOException) {
            MotionApiResult.NetworkError(
                io.message ?: "Unable to connect to Motion. Check your internet connection."
            )
        } catch (exception: Exception) {
            MotionApiResult.NetworkError(
                exception.message ?: "Unexpected error while contacting Motion."
            )
        }
    }
}

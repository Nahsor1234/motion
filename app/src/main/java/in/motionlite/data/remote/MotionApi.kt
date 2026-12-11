package `in`.motionlite.data.remote

import com.google.gson.JsonElement
import com.google.gson.JsonObject
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Headers
import retrofit2.http.POST
import retrofit2.http.QueryMap

/**
 * API paths recovered from the supplied Motion Learning APK.
 *
 * Request fields and response envelopes are deliberately kept as JSON until
 * the exact DTO contracts can be verified against a real signed-in session.
 */
interface MotionApi {
    @Headers("Accept: application/json")
    @POST("auth/verify-otp")
    suspend fun verifyOtp(
        @Body payload: JsonObject
    ): Response<JsonElement>

    @Headers("Accept: application/json")
    @GET("get/freepaidspt/tests")
    suspend fun getTestSeries(
        @QueryMap query: Map<String, String>
    ): Response<JsonElement>

    @Headers("Accept: application/json")
    @GET("get/instruction")
    suspend fun getInstructions(
        @QueryMap query: Map<String, String>
    ): Response<JsonElement>

    @Headers("Accept: application/json")
    @GET("testdetails")
    suspend fun getTestDetails(
        @QueryMap query: Map<String, String>
    ): Response<JsonElement>

    @Headers("Accept: application/json")
    @POST("exam_single_save")
    suspend fun saveExamAnswer(
        @Body payload: JsonObject
    ): Response<JsonElement>

    @Headers("Accept: application/json")
    @POST("exam_submit")
    suspend fun submitExam(
        @Body payload: JsonObject
    ): Response<JsonElement>

    @Headers("Accept: application/json")
    @GET("exam_summary")
    suspend fun getExamSummary(
        @QueryMap query: Map<String, String>
    ): Response<JsonElement>
}

package com.example.data.remote

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import retrofit2.http.GET
import retrofit2.http.Path

@JsonClass(generateAdapter = true)
data class ErApiResponse(
    @Json(name = "result") val result: String?,
    @Json(name = "provider") val provider: String?,
    @Json(name = "time_last_update_unix") val timeLastUpdateUnix: Long?,
    @Json(name = "time_next_update_unix") val timeNextUpdateUnix: Long?,
    @Json(name = "base_code") val baseCode: String?,
    @Json(name = "rates") val rates: Map<String, Double>?
)

interface ExchangeRateApiService {
    @GET("v6/latest/{base}")
    suspend fun getLatestRates(@Path("base") base: String = "BDT"): ErApiResponse
}

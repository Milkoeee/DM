package com.emile.DM.data

import kotlinx.serialization.json.JsonObject
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Path

interface PageWebService {
    @GET("feed/v1/wikipedia/en/featured/{year}/{month}/{day}")
    suspend fun fetchPage(@Path("year") year: Int, @Path("month") month: String, @Path("day") day: String): JsonObject
}
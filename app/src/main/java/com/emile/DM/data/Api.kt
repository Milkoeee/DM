package com.emile.DM.data

import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit

object Api {
    private const val TOKEN = "eyJ0eXAiOiJKV1QiLCJhbGciOiJSUzI1NiJ9.eyJhdWQiOiJiOTM1MzBjZGE1YTEyYmQ4ODEwYjJmNTU1YWJiZjRkOSIsImp0aSI6IjJlNzhjMzk2ODRiZjhmNjlmMWRjOWNiMDlkMjllNThmNDFmNWQzMjE5NTVhMzczZjQwNjA0OTg1YWMzMzM2ODhkNDBmYWQwMjc1NDhkODM0IiwiaWF0IjoxNzY4MjA4MzY5LjYzMjI3NCwibmJmIjoxNzY4MjA4MzY5LjYzMjI3NiwiZXhwIjozMzMyNTExNzE2OS42MzAzOCwic3ViIjoiODE4MDAzOTUiLCJpc3MiOiJodHRwczovL21ldGEud2lraW1lZGlhLm9yZyIsInJhdGVsaW1pdCI6eyJyZXF1ZXN0c19wZXJfdW5pdCI6NTAwMCwidW5pdCI6IkhPVVIifSwic2NvcGVzIjpbImJhc2ljIl19.AknJgtMgRSrje_3lwohL7jeRtBvndowIwcKWJ9PG9UrzyB2SE8cVm0obP_iRMJxG7726eELJ9slLxgF3yxhzMcEFFB8nSnCV6hWMzgNS1TnkKattqx5CEHIn37K0jaZBMLSk7IDcKS08SLpSVIZTOUHHkRPB91lm--7ZarQsVI0W0vujFq5RjrZBEplju4eCCnSs_bfDqkEHt4MQSqoH_GXGWy0WA4SAdb24ofj-6f1rS-BMKatXi85Xh-dNCLRGZ2a59dWHHW-X2hvSLobiEvYwNN7ogy3WI9O7Qc1_IV0LpQY31-i2LOT-z2y-xs_E_x9WOCS3cgq5ZGbJ64wv_BC8ymopB-iZb_Z3Jq8CdIhxJkZhZNuLmQK5jkap5KcnIngdN7E_FJL8EsVEsoKjbAURYgod9ZXL9G_qCJgkTDasy-45NELtpE1LnvUzIkQDrlz-XkfhfTxzsTmT7aYl8W1u1d3JFO_9-hdt3P-IqS2sJZZVo-TfhUhxw8mrxQ0z1YY7jKCd7S3uXrRSrfyqeioHsTRluWHc6jYy-hilWHiWXnUky6QRiSx_4qKsGio3RYjokgrzLBpbMOgcRKTNTX5mMsUR4yhSBZawMBKIVZdQcEPue05rFv2kOZh2ZO4EiN-ON0xmWTNGgwGHNfKWOQNH_NQuAu8GAln4LQOAwKI"

    private val retrofit by lazy {
        // client HTTP
        val okHttpClient = OkHttpClient.Builder()
            .addInterceptor(HttpLoggingInterceptor().setLevel(HttpLoggingInterceptor.Level.BODY))
            .addInterceptor { chain ->
                // intercepteur qui ajoute le `header` d'authentification avec votre token:
                val newRequest = chain.request().newBuilder()
                    .addHeader("Authorization", "Bearer $TOKEN")
                    .build()
                chain.proceed(newRequest)
            }
            .build()

        // transforme le JSON en objets kotlin et inversement
        val jsonSerializer = Json {
            ignoreUnknownKeys = true
            coerceInputValues = true
            encodeDefaults = true
        }

        // instance retrofit pour implémenter les webServices:
        Retrofit.Builder()
            .baseUrl("https://api.todoist.com/")
            .client(okHttpClient)
            .addConverterFactory(jsonSerializer.asConverterFactory("application/json".toMediaType()))
            .build()
    }

    val userWebService : UserWebService by lazy {
        retrofit.create(UserWebService::class.java)
    }
}
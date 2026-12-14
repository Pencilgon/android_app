package com.example.lma.data.remote

import android.content.Context
import com.example.lma.data.local.TokenManager
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {

    private const val BASE_URL = "http://127.0.0.1:8000/"

    @Volatile
    private var retrofit: Retrofit? = null

    fun getRetrofit(context: Context): Retrofit {
        return retrofit ?: synchronized(this) {
            retrofit ?: run {
                val tokenManager = TokenManager(context.applicationContext)

                val client = OkHttpClient.Builder()
                    .addInterceptor(AuthInterceptor(tokenManager))
                    .build()

                Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .client(client)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build()
                    .also { retrofit = it }
            }
        }
    }

    fun getArchiveApi(context: Context): ArchiveApiService =
        getRetrofit(context).create(ArchiveApiService::class.java)

    fun getAuthApi(context: Context): AuthApiService =
        getRetrofit(context).create(AuthApiService::class.java)
}
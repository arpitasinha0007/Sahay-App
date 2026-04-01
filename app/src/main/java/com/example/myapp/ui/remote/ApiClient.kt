package com.example.myapp.ui.remote


import okhttp3.Dns
import okhttp3.OkHttpClient
import java.net.Inet4Address
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object ApiClient {


    private const val BASE_URL =

        "https://sahay-uz39.onrender.com/"

    private const val AUTH_URL="http://172.16.3.41:8000"

    val emailApi: EmailApi by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)

            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(EmailApi::class.java)
    }

    val authApi : AuthApi by lazy {

        val retrofit = Retrofit.Builder()
            .baseUrl(AUTH_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        retrofit.create(AuthApi::class.java)
    }
}

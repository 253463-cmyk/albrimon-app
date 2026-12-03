package com.albrimon.app.core.di

import com.albrimon.app.BuildConfig
import com.albrimon.app.data.remote.AlbrimonApi
import com.albrimon.app.data.remote.AuthInterceptor
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import java.util.concurrent.TimeUnit
import javax.inject.Singleton
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

/**
 * **Qué es:** Módulo Hilt.
 * **Función principal:** Indica a Hilt cómo crear OkHttp, Retrofit y la interfaz AlbrimonApi (una sola instancia).
 */
@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    @Provides
    @Singleton
    fun provideOkHttpClient(authInterceptor: AuthInterceptor): OkHttpClient =
        OkHttpClient.Builder()
            .addInterceptor(authInterceptor)
            .addInterceptor(HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BASIC })
            // Un servidor gratuito "dormido" tarda hasta ~1 min en despertar: se espera antes de mostrar el error
            .connectTimeout(60, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .build()

    @Provides
    @Singleton
    fun provideRetrofit(client: OkHttpClient): Retrofit =
        Retrofit.Builder()
            .baseUrl(BuildConfig.BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

    @Provides
    @Singleton
    fun provideAlbrimonApi(retrofit: Retrofit): AlbrimonApi =
        retrofit.create(AlbrimonApi::class.java)
}

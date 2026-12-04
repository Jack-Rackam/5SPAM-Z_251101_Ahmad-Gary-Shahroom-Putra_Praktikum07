package com.veltix.praktikum7

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface FilmApi {

    // suspend: fungsi mengembalikan hasil, bukan menerima Callback.
    @GET("films")
    suspend fun getFilms(
        @Query("limit") limit: Int,
        @Query("offset") offset: Int
    ): ApiResponse<FilmListData>

    @GET("films/{id}")
    suspend fun getFilm(@Path("id") id: Int): ApiResponse<Film>

    // Endpoint terlindungi: dijawab 401 bila token member sudah tidak berlaku.
    @GET("auth/member/me")
    suspend fun me(): ApiResponse<Member>

    // Registrasi member: tanpa Bearer, pemilik ditentukan service_token.
    @POST("auth/member/register")
    suspend fun register(@Body body: RegisterRequest): ApiResponse<LoginData>

    @POST("auth/member/login")
    suspend fun login(@Body body: LoginRequest): ApiResponse<LoginData>

    // Body jawaban logout tidak dibaca; Response<Unit> cukup untuk kode status.
    @POST("auth/member/logout")
    suspend fun logout(): Response<Unit>
}
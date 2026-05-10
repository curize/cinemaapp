package com.example.kinomobile.network

import com.example.kinomobile.models.*
import retrofit2.Call
import retrofit2.http.*

interface CinemaApi {

    // ===== АВТОРИЗАЦИЯ =====
    @FormUrlEncoded
    @POST("login")
    fun login(
        @Field("email") email: String,
        @Field("password") password: String
    ): Call<LoginResponse>

    // ===== РЕГИСТРАЦИЯ КЛИЕНТА =====
    @POST("register")
    fun register(@Body clientData: Map<String, String>): Call<RegisterResponse>

    // ===== СЕАНСЫ =====
    @GET("seances")
    fun getSeances(@Header("Authorization") token: String): Call<List<Seance>>

    // ===== СХЕМА ЗАЛА =====
    @GET("hall-layout/{seanceId}")
    fun getHallLayout(
        @Header("Authorization") token: String,
        @Path("seanceId") seanceId: Int
    ): Call<List<List<Seat>>>

    // ===== ПРОДАЖА БИЛЕТА =====
    @POST("sell-ticket")
    fun sellTicket(
        @Header("Authorization") token: String,
        @Body request: TicketRequest
    ): Call<TicketResponse>

    // ===== МОИ БИЛЕТЫ (история клиента) =====
    @GET("my-tickets/{clientId}")
    fun getMyTickets(
        @Header("Authorization") token: String,
        @Path("clientId") clientId: Int
    ): Call<List<TicketHistory>>

    // ===== ПОИСК КЛИЕНТА (для кассира) =====
    @GET("client/search")
    fun searchClient(
        @Header("Authorization") token: String,
        @Query("q") query: String
    ): Call<Client>

    // ===== СТАТИСТИКА ДНЯ (для админа) =====
    @GET("admin/stats/daily")
    fun getDailyStats(@Header("Authorization") token: String): Call<DailyStats>

    // ===== ВОЗВРАТ БИЛЕТА (для кассира) =====
    @PUT("tickets/{ticketId}/cancel")
    fun cancelTicket(
        @Header("Authorization") token: String,
        @Path("ticketId") ticketId: Int
    ): Call<Void>
}

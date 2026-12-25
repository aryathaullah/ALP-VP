package com.example.canibuy.service

import com.example.canibuy.model.*
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

/**
 * Every endpoint of the CanIBuy backend. The access token is added by [ApiClient],
 * so the calls here don't take one.
 */
interface CanIBuyApiService {

    @POST("auth/login")
    suspend fun login(@Body body: CredentialsDto): AuthDto

    @POST("auth/register")
    suspend fun register(@Body body: RegistrationDto): AuthDto

    // ---- Transactions ----

    @GET("transactions")
    suspend fun listTransactions(
        @Query("type") type: String? = null,
        @Query("limit") limit: Int = 50,
        @Query("offset") offset: Int = 0,
        @Query("from") from: String? = null,
        @Query("to") to: String? = null
    ): TransactionListDto

    @GET("transactions/summary")
    suspend fun cashflowSummary(
        @Query("recent") recent: Int = 5,
        @Query("from") from: String? = null,
        @Query("to") to: String? = null
    ): CashflowSummaryDto

    @POST("transactions")
    suspend fun createTransaction(@Body body: NewTransactionDto): TransactionDto

    @PATCH("transactions/{id}")
    suspend fun updateTransaction(@Path("id") id: String, @Body body: TransactionPatchDto): TransactionDto

    @DELETE("transactions/{id}")
    suspend fun deleteTransaction(@Path("id") id: String): Response<Unit>

    // ---- Budget prediction ----

    @GET("budget/today")
    suspend fun budgetToday(): BudgetTodayDto

    @POST("budget/simulate")
    suspend fun simulate(@Body body: SimulationRequestDto): SimulationDto

    // ---- Upcoming payments ----

    @GET("upcoming-payments")
    suspend fun listUpcomingPayments(): UpcomingPaymentListDto

    @POST("upcoming-payments")
    suspend fun createUpcomingPayment(@Body body: NewUpcomingPaymentDto): UpcomingPaymentDto

    @PATCH("upcoming-payments/{id}")
    suspend fun updateUpcomingPayment(@Path("id") id: String, @Body body: UpcomingPaymentPatchDto): UpcomingPaymentDto

    @DELETE("upcoming-payments/{id}")
    suspend fun deleteUpcomingPayment(@Path("id") id: String): Response<Unit>

    // ---- Profile ----

    @GET("profile")
    suspend fun profile(): ProfileDto

    @PATCH("profile")
    suspend fun updateProfile(@Body body: ProfilePatchDto): ProfileDto
}

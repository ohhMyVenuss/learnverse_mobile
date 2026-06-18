package com.vku.learnverse.data.remote

import com.google.gson.annotations.SerializedName
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST

interface LearnVerseApi {
    @GET("api/courses")
    suspend fun getCourses(): List<CourseDto>

    @POST("api/auth/login")
    suspend fun login(@Body request: LoginRequestDto): LoginResponseDto

    @POST("api/payments")
    suspend fun createPayment(
        @Header("Authorization") authorization: String,
        @Body request: PaymentRequestDto
    ): PaymentResponseDto

    @GET("api/payments/history")
    suspend fun getPaymentHistory(
        @Header("Authorization") authorization: String
    ): List<PaymentHistoryDto>
}

data class CourseDto(
    val id: Long,
    val title: String?,
    val description: String?,
    val price: Double?,
    val thumbnail: String?,
    val category: String?,
    val level: String?,
    val overview: String?,
    val includes: String?,
    @SerializedName(value = "instructor", alternate = ["teacher"])
    val instructor: InstructorDto?
)

data class InstructorDto(
    val fullName: String?
)

data class LoginRequestDto(
    val email: String,
    val password: String
)

data class LoginResponseDto(
    val token: String
)

data class PaymentRequestDto(
    val courseId: Long,
    val amount: Double
)

data class PaymentResponseDto(
    val paymentId: Long,
    val status: String,
    val checkoutUrl: String,
    @SerializedName(value = "qrCode", alternate = ["QrCode"])
    val qrCode: String
)

data class PaymentHistoryDto(
    val id: Long,
    val status: String,
    val course: PaymentCourseDto?
)

data class PaymentCourseDto(
    val id: Long?
)

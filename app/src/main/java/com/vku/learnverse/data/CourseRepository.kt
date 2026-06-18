package com.vku.learnverse.data

import androidx.compose.ui.graphics.Color
import com.vku.learnverse.data.model.CoursePayment
import com.vku.learnverse.data.model.CourseSummary
import com.vku.learnverse.data.model.PaymentState
import com.vku.learnverse.data.remote.LearnVerseApi
import com.vku.learnverse.data.remote.LoginRequestDto
import com.vku.learnverse.data.remote.PaymentRequestDto
import okhttp3.OkHttpClient
import retrofit2.HttpException
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object CourseRepository {
    private const val BASE_URL = "http://10.0.2.2:8080/"
    private const val DEMO_EMAIL = "student1@learnverse.com"
    private const val DEMO_PASSWORD = "student123"

    private val api: LearnVerseApi by lazy {
        val client = OkHttpClient.Builder()
            .connectTimeout(12, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .writeTimeout(20, TimeUnit.SECONDS)
            .build()

        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(LearnVerseApi::class.java)
    }

    private var cachedToken: String? = null

    suspend fun loadCourses(): List<CourseSummary> {
        return runCatching {
            api.getCourses()
                .mapIndexed { index, course ->
                    CourseSummary(
                        id = course.id,
                        title = course.title.orEmpty().ifBlank { "Khóa học LearnVerse" },
                        description = course.description.orEmpty()
                            .ifBlank { "Học theo lộ trình thực hành, dễ hiểu và có bài tập." },
                        price = course.price ?: 2_000.0,
                        thumbnail = course.thumbnail,
                        category = course.category.orEmpty().ifBlank { "Lập trình" },
                        level = normalizeLevel(course.level),
                        overview = cleanMarkdown(course.overview),
                        includes = parseIncludes(course.includes),
                        instructorName = course.instructor?.fullName ?: "Đội ngũ LearnVerse",
                        rating = 4.6 + (index % 4) * 0.1,
                        studentCount = 680 + index * 137,
                        durationHours = 5 + index % 8,
                        accentColors = courseColors[index % courseColors.size]
                    )
                }
                .sortedBy { it.id }
        }.getOrElse { demoCourses }
    }

    suspend fun createPayment(course: CourseSummary): CoursePayment {
        val token = ensureToken()
        return try {
            val response = api.createPayment(
                authorization = "Bearer $token",
                request = PaymentRequestDto(
                    courseId = course.id,
                    amount = course.price
                )
            )
            CoursePayment(
                paymentId = response.paymentId,
                status = response.status.toPaymentState(),
                checkoutUrl = response.checkoutUrl,
                qrCode = response.qrCode
            )
        } catch (error: HttpException) {
            if (error.code() == 401 || error.code() == 403) {
                cachedToken = null
            }
            throw IllegalStateException(
                when (error.code()) {
                    401, 403 -> "Phiên đăng nhập đã hết hạn. Vui lòng thử lại."
                    500 -> "Không thể tạo mã PayOS. Có thể bạn đã sở hữu khóa học này."
                    else -> "Máy chủ trả về lỗi ${error.code()}."
                },
                error
            )
        }
    }

    suspend fun refreshPaymentStatus(paymentId: Long): PaymentState {
        val token = ensureToken()
        val payment = api.getPaymentHistory("Bearer $token")
            .firstOrNull { it.id == paymentId }
        return payment?.status?.toPaymentState() ?: PaymentState.PENDING
    }

    private suspend fun ensureToken(): String {
        cachedToken?.let { return it }
        val token = api.login(LoginRequestDto(DEMO_EMAIL, DEMO_PASSWORD)).token
        cachedToken = token
        return token
    }

    private fun normalizeLevel(level: String?): String = when (level?.lowercase()) {
        "easy" -> "Cơ bản"
        "medium" -> "Trung cấp"
        "hard" -> "Nâng cao"
        else -> level.orEmpty().ifBlank { "Mọi cấp độ" }
    }

    private fun cleanMarkdown(value: String?): String {
        return value.orEmpty()
            .replace("#", "")
            .replace(Regex("\\n{2,}"), "\n")
            .trim()
            .ifBlank {
                "Khóa học tập trung vào kiến thức nền tảng, ví dụ trực quan và dự án thực tế."
            }
    }

    private fun parseIncludes(value: String?): List<String> {
        val parsed = value.orEmpty()
            .lineSequence()
            .map { it.trim().removePrefix("-").trim() }
            .filter { it.isNotBlank() }
            .toList()
        return parsed.ifEmpty {
            listOf("Video bài giảng HD", "Tài liệu thực hành", "Chứng nhận hoàn thành")
        }
    }

    private fun String.toPaymentState(): PaymentState = when (uppercase()) {
        "SUCCESS" -> PaymentState.SUCCESS
        "FAILED" -> PaymentState.FAILED
        else -> PaymentState.PENDING
    }

    private val courseColors = listOf(
        listOf(Color(0xFF7348DE), Color(0xFFC51A78)),
        listOf(Color(0xFF2878C8), Color(0xFF58B4C9)),
        listOf(Color(0xFFF08B45), Color(0xFFE44C6A)),
        listOf(Color(0xFF345D61), Color(0xFF69A98E)),
        listOf(Color(0xFF614A9F), Color(0xFF9684DA))
    )

    val demoCourses = listOf(
        CourseSummary(
            id = 1,
            title = "Java cơ bản",
            description = "Nắm chắc cú pháp Java và lập trình hướng đối tượng từ con số 0.",
            price = 2_000.0,
            thumbnail = null,
            category = "Lập trình",
            level = "Cơ bản",
            overview = "Lộ trình thực hành Java ngắn gọn, dễ theo dõi, phù hợp cho người mới bắt đầu.",
            includes = listOf("7 bài học thực hành", "Code mẫu", "Chứng nhận hoàn thành"),
            instructorName = "TS. Nguyễn Văn An",
            rating = 4.9,
            studentCount = 1_284,
            durationHours = 8,
            accentColors = courseColors[0]
        ),
        CourseSummary(
            id = 2,
            title = "Python cho người mới",
            description = "Học Python qua ví dụ thực tế và xây dựng ứng dụng đầu tiên.",
            price = 2_200.0,
            thumbnail = null,
            category = "Lập trình",
            level = "Cơ bản",
            overview = "Từ biến, vòng lặp đến xử lý dữ liệu và dự án Python hoàn chỉnh.",
            includes = listOf("Video HD", "Bài tập cuối chương", "Tài liệu PDF"),
            instructorName = "Đội ngũ LearnVerse",
            rating = 4.8,
            studentCount = 936,
            durationHours = 7,
            accentColors = courseColors[1]
        ),
        CourseSummary(
            id = 3,
            title = "Thiết kế REST API",
            description = "Xây dựng API rõ ràng, an toàn và dễ mở rộng với Spring Boot.",
            price = 2_500.0,
            thumbnail = null,
            category = "Backend",
            level = "Nâng cao",
            overview = "Học cách thiết kế resource, xác thực JWT, validation và xử lý lỗi chuẩn.",
            includes = listOf("Dự án REST API", "Source code", "Checklist production"),
            instructorName = "TS. Nguyễn Văn An",
            rating = 4.9,
            studentCount = 742,
            durationHours = 10,
            accentColors = courseColors[2]
        ),
        CourseSummary(
            id = 4,
            title = "HTML & CSS Foundation",
            description = "Tự tay xây dựng giao diện responsive đẹp trên mọi thiết bị.",
            price = 2_100.0,
            thumbnail = null,
            category = "Web",
            level = "Cơ bản",
            overview = "Làm chủ HTML semantic, Flexbox, Grid và responsive design.",
            includes = listOf("5 mini project", "Template giao diện", "Chứng nhận"),
            instructorName = "Đội ngũ LearnVerse",
            rating = 4.7,
            studentCount = 1_560,
            durationHours = 6,
            accentColors = courseColors[3]
        )
    )
}

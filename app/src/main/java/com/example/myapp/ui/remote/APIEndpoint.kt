package com.example.myapp.ui.remote



import com.example.myapp.ui.views.ApiResponse
import com.example.myapp.ui.views.AssessmentListResponse
import com.example.myapp.ui.views.DeleteAllUserResponse
import com.example.myapp.ui.views.DeleteAssessmentResponse
import com.example.myapp.ui.views.DeleteUserRequest
import com.example.myapp.ui.views.LoginRequest
import com.example.myapp.ui.views.QuizReportDto
import com.example.myapp.ui.views.RegisterRequest
import com.example.myapp.ui.views.RegisterResponse
import retrofit2.Call

//object EmailApi {
//
//    // 🔴 REPLACE with your Railway public URL
//    private const val BASE_URL = "https://sahay-production-1d90.up.railway.app/"
//
//    suspend fun sendQuizReport(report: QuizReportDto) {
//        KtorClientProvider.client.post("$BASE_URL/send-report") {
//            contentType(ContentType.Application.Json)
//            setBody(report)
//        }.body<Unit>()
//    }
//}

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

interface EmailApi {

    @POST("send-report")
    suspend fun sendQuizReport(
        @Body report: QuizReportDto
    ): Response<Unit>
}

interface AuthApi {



        @POST("/register-user")
        suspend fun register(
            @Body request: RegisterRequest
        ): Response<RegisterResponse>


    @POST("/login-user")
    fun login(
        @Body request: LoginRequest
    ): Call<ApiResponse>


    @GET("/api/student/{student_id}/assessments")
    suspend fun getStudentAssessments(
        @Path("student_id") studentId: String
    ): Response<AssessmentListResponse>

    @DELETE("/api/assessment/{assessment_id}")   // no leading slash
    suspend fun deleteAssessment(
        @Path("assessment_id") id: Int
    ): Response<DeleteAssessmentResponse>       // ← was Response<ApiResponse>

    @DELETE("/api/student/delete-all/{registration_id}")
    suspend fun deleteAllUserData(
        @Path("registration_id") registrationId: String
    ): Response<DeleteAllUserResponse>
}
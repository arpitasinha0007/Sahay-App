package com.example.myapp.ui.views

import com.google.gson.annotations.SerializedName

data class RegisterRequest(
    val registration_id: String,
    val password: String,
    val name: String,
    val gender: String,
    val email: String,
    val age:Int,
    val roll_no:String
)
// Define this ONCE, either in its own file or at the top of your ViewModel file
sealed class DeleteState {
    object Idle : DeleteState()
    object Loading : DeleteState()
    data class Success(val message: String) : DeleteState()
    data class Error(val message: String) : DeleteState()
}


data class LoginRequest(
    val registration_id: String,
    val password: String
)

data class ApiResponse(
    val token: String,
    val name: String,
    val gender: String,
    val email: String,
    val age:Int
)
data class RegisterResponse(
    val message: String
)

data class DeleteUserRequest(
    val anonymousId: String
)


data class AssessmentListResponse(
    @SerializedName("success") val success: Boolean,
    @SerializedName("student_id") val studentId: String,
    @SerializedName("total_assessments") val totalAssessments: Int,
    @SerializedName("assessments") val assessments: List<Assessment_Data>
)

data class Assessment_Data(
    @SerializedName("id") val id: Int,
    @SerializedName("assessment_score") val anxietyPrediction: Float?,

    @SerializedName("gad7_score") val gad7Score: Float?,
    @SerializedName("questionnaire_score") val questionnaireScore: Float?,
    @SerializedName("created_at") val createdAt: String,
    @SerializedName("video_count") val videoCount: Int
)

// ── Delete all user data ──────────────────────────────────────────────────────

data class DeleteAllUserResponse(
    @SerializedName("success") val success: Boolean,
    @SerializedName("message") val message: String,
    @SerializedName("deleted_summary") val deletedSummary: DeleteAllSummary
)

data class DeleteAllSummary(
    @SerializedName("student_id") val studentId: String,
    @SerializedName("user_record_deleted") val userRecordDeleted: Boolean,
    @SerializedName("assessments_deleted") val assessmentsDeleted: Int,
    @SerializedName("videos_deleted") val videosDeleted: Int,
    @SerializedName("files_deleted") val filesDeleted: Int
)

// ── Delete specific assessment ────────────────────────────────────────────────

data class DeleteAssessmentResponse(
    @SerializedName("success") val success: Boolean,
    @SerializedName("message") val message: String,
    @SerializedName("files_deleted") val filesDeleted: Int
)

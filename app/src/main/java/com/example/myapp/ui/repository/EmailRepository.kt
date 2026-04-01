package com.example.myapp.ui.repository

import com.example.myapp.ui.views.QuizReportDto
import com.example.myapp.ui.remote.ApiClient

class EmailRepository {

    suspend fun sendReport(report: QuizReportDto) {
        val response = ApiClient.emailApi.sendQuizReport(report)
        if (!response.isSuccessful) {
            throw Exception("Failed to send email")
        }
    }
}

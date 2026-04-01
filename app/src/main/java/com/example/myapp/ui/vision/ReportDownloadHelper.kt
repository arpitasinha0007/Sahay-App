package com.example.myapp.vision

import android.content.Context
import android.graphics.*
import android.graphics.pdf.PdfDocument
import android.os.Environment
import android.util.Log
import com.example.myapp.vision.NotificationHelper
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.*

object ReportDownloadHelper {
    private const val TAG = "ReportDownloadHelper"

    data class AiPredictionData(
        val anxietyPrediction: String,
        val anxietyScore: Float,
        val anxietyConfidence: Float
    )

    data class ResultStateData(
        val title: String,
        val message: String,
        val emoji: String,
        val color: Int
    )

    fun generateReport(
        context: Context,
        score: Int,
        resultState: ResultStateData,
        aiData: AiPredictionData?,
        anonymousId: String = "user"
    ): String? {
        return try {
            // Create directory in Downloads
            val downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
            val appFolder = File(downloadsDir, "Sahay")
            val reportsFolder = File(appFolder, "Reports")

            if (!reportsFolder.exists()) {
                reportsFolder.mkdirs()
            }

            // Generate filename with timestamp
            val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
            val fileName = "sahay_ai_assessment_${timestamp}.pdf"
            val pdfFile = File(reportsFolder, fileName)

            // Create PDF document
            val document = PdfDocument()
            val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create() // A4 size
            val page = document.startPage(pageInfo)
            val canvas = page.canvas

            // Professional color palette
            val primaryColor = Color.parseColor("#2C3E50")      // Dark blue-gray
            val accentColor = Color.parseColor("#3498DB")       // Professional blue
            val textPrimary = Color.parseColor("#2C3E50")       // Dark blue-gray
            val textSecondary = Color.parseColor("#7F8C8D")     // Gray
            val borderColor = Color.parseColor("#ECF0F1")       // Light gray
            val successColor = Color.parseColor("#27AE60")      // Green
            val warningColor = Color.parseColor("#F39C12")      // Orange
            val alertColor = Color.parseColor("#E74C3C")        // Red
            val aiColor = Color.parseColor("#8E44AD")           // Purple for AI section

            // Paint configurations - Professional typography
            val headerLargePaint = Paint().apply {
                color = primaryColor
                textSize = 24f
                typeface = Typeface.create("sans-serif-light", Typeface.NORMAL)
            }

            val headerMediumPaint = Paint().apply {
                color = primaryColor
                textSize = 18f
                typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
            }

            val headerSmallPaint = Paint().apply {
                color = primaryColor
                textSize = 14f
                typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
            }

            val bodyTextPaint = Paint().apply {
                color = textPrimary
                textSize = 11f
                typeface = Typeface.create("sans-serif", Typeface.NORMAL)
            }

            val bodyTextBoldPaint = Paint().apply {
                color = textPrimary
                textSize = 11f
                typeface = Typeface.create("sans-serif", Typeface.BOLD)
            }

            val secondaryTextPaint = Paint().apply {
                color = textSecondary
                textSize = 10f
                typeface = Typeface.create("sans-serif", Typeface.NORMAL)
            }

            val smallTextPaint = Paint().apply {
                color = textSecondary
                textSize = 8f
                typeface = Typeface.create("sans-serif", Typeface.NORMAL)
            }

            var yPosition = 50f
            val leftMargin = 50f
            val rightMargin = 545f
            val contentWidth = rightMargin - leftMargin

            // Draw header with logo and title
            try {
                // Load and draw logo (Sahay logo)
                val logoBitmap = BitmapFactory.decodeStream(context.assets.open("img.png"))
                val scaledLogo = Bitmap.createScaledBitmap(logoBitmap, 80, 80, false)
                canvas.drawBitmap(scaledLogo, leftMargin, yPosition - 40f, null)
                scaledLogo.recycle()
                logoBitmap.recycle()
            } catch (e: Exception) {
                Log.e(TAG, "Logo not found, continuing without it")
                // Draw a simple rectangle as placeholder if logo not found
                val logoPlaceholder = Paint().apply {
                    color = accentColor
                    style = Paint.Style.FILL
                }
                canvas.drawRect(leftMargin, yPosition - 40f, leftMargin + 80f, yPosition + 40f, logoPlaceholder)

                val logoTextPaint = Paint().apply {
                    color = Color.WHITE
                    textSize = 30f
                    typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
                    textAlign = Paint.Align.CENTER
                }
                canvas.drawText("S", leftMargin + 40f, yPosition + 10f, logoTextPaint)
            }

            // Title and subtitle
            canvas.drawText("SAHAY", leftMargin + 100f, yPosition - 15f, headerLargePaint)
            canvas.drawText("AI-Powered Mental Health Assessment", leftMargin + 100f, yPosition + 5f, secondaryTextPaint)

            // Date and reference number on the right
            val dateFormat = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
            val timeFormat = SimpleDateFormat("HH:mm", Locale.getDefault())
            val currentDate = Date()

            canvas.drawText("Report ID: SAH-AI-${timestamp}", rightMargin - 150f, yPosition - 15f, smallTextPaint)
            canvas.drawText("Date: ${dateFormat.format(currentDate)}", rightMargin - 150f, yPosition + 5f, smallTextPaint)
            canvas.drawText("Time: ${timeFormat.format(currentDate)}", rightMargin - 150f, yPosition + 20f, smallTextPaint)

            yPosition += 60f

            // Horizontal divider
            val dividerPaint = Paint().apply {
                color = borderColor
                strokeWidth = 1f
            }
            canvas.drawLine(leftMargin, yPosition, rightMargin, yPosition, dividerPaint)
            yPosition += 25f

            // Assessment Summary Section
            canvas.drawText("ASSESSMENT SUMMARY", leftMargin, yPosition, headerMediumPaint)
            yPosition += 25f

            // Severity indicator - Professional box with color coding - USING TITLE WITHOUT EMOJI
            val severityColor = when {
                score <= 4 -> successColor
                score <= 9 -> accentColor
                score <= 14 -> warningColor
                else -> alertColor
            }

            // Draw severity box
            val severityRectPaint = Paint().apply {
                color = severityColor
                alpha = 20
                style = Paint.Style.FILL
            }
            canvas.drawRect(leftMargin, yPosition - 5f, rightMargin, yPosition + 80f, severityRectPaint)

            // Severity indicator bar
            val severityBarPaint = Paint().apply {
                color = severityColor
                style = Paint.Style.FILL
            }
            canvas.drawRect(leftMargin, yPosition - 5f, leftMargin + 5f, yPosition + 80f, severityBarPaint)

            // Severity text (without emoji)
            val severityTitlePaint = Paint().apply {
                color = severityColor
                textSize = 28f
                typeface = Typeface.create("sans-serif-light", Typeface.NORMAL)
            }

            // Clean title without emoji
            val cleanTitle = resultState.title.replace(Regex("[🟢🔵🟠🔴😊🙂😟😰]"), "").trim()
            canvas.drawText(cleanTitle, leftMargin + 20f, yPosition + 25f, severityTitlePaint)

            // Classification (without score)
            val classificationText = when {
                score <= 4 -> "Minimal Anxiety - Maintaining Wellbeing"
                score <= 9 -> "Mild Anxiety - Early Signs Detected"
                score <= 14 -> "Moderate Anxiety - Further Assessment Recommended"
                else -> "Severe Anxiety - Professional Support Recommended"
            }

            val classificationPaint = Paint().apply {
                color = severityColor
                textSize = 14f
                typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
            }
            canvas.drawText(classificationText, leftMargin + 20f, yPosition + 50f, classificationPaint)

            yPosition += 100f

            // QUESTIONNAIRE ASSESSMENT Section (GAD-7)
            canvas.drawText("QUESTIONNAIRE ASSESSMENT", leftMargin, yPosition, headerSmallPaint)
            yPosition += 20f

            val questionnaireBoxPaint = Paint().apply {
                color = borderColor
                alpha = 30
                style = Paint.Style.FILL
            }
            canvas.drawRect(leftMargin, yPosition - 5f, rightMargin, yPosition + 60f, questionnaireBoxPaint)

            // Use the message but clean it up (remove any potential emojis)
            val cleanMessage = resultState.message.replace(Regex("[🟢🔵🟠🔴😊🙂😟😰]"), "").trim()
            val interpretationLines = wrapText(cleanMessage, 85)
            var interpretationY = yPosition + 5f
            interpretationLines.forEach { line ->
                canvas.drawText(line, leftMargin + 10f, interpretationY, bodyTextPaint)
                interpretationY += 18f
            }

            yPosition = interpretationY + 15f

            // AI Analysis Section (if available)
            if (aiData != null) {
                canvas.drawText("AI FACIAL ANALYSIS", leftMargin, yPosition, headerSmallPaint)
                yPosition += 20f

                val aiBoxPaint = Paint().apply {
                    color = aiColor
                    alpha = 15  // Very light purple background
                    style = Paint.Style.FILL
                }

                // Calculate height based on content
                val aiBoxHeight = 70f
                canvas.drawRect(leftMargin, yPosition - 5f, rightMargin, yPosition + aiBoxHeight, aiBoxPaint)

                // Add subtle purple bar on left
                val aiBarPaint = Paint().apply {
                    color = aiColor
                    style = Paint.Style.FILL
                }
                canvas.drawRect(leftMargin, yPosition - 5f, leftMargin + 3f, yPosition + aiBoxHeight, aiBarPaint)

                // AI prediction with clear labeling
                canvas.drawText("AI Model Analysis:", leftMargin + 15f, yPosition + 8f, bodyTextBoldPaint)

                val aiPredictionText = when {
                    aiData.anxietyPrediction.contains("Anxiety", ignoreCase = true) ->
                        "Anxiety indicators detected in facial expressions"
                    else ->
                        "No significant anxiety indicators detected in facial expressions"
                }
                canvas.drawText("• $aiPredictionText", leftMargin + 15f, yPosition + 28f, bodyTextPaint)

                canvas.drawText("• Analysis based on computer vision analysis of facial expression patterns",
                    leftMargin + 15f, yPosition + 48f, secondaryTextPaint)

                canvas.drawText("Note: AI analysis is experimental and should be considered alongside questionnaire responses",
                    leftMargin + 15f, yPosition + 68f, smallTextPaint)

                yPosition += aiBoxHeight + 20f
            }

            // Recommendations Section
            canvas.drawText("RECOMMENDATIONS", leftMargin, yPosition, headerSmallPaint)
            yPosition += 20f

            val recommendations = getRecommendations(score, aiData)
            val recBoxHeight = (recommendations.size * 45f) + 15f

            val recBoxPaint = Paint().apply {
                color = borderColor
                alpha = 30
                style = Paint.Style.FILL
            }
            canvas.drawRect(leftMargin, yPosition - 5f, rightMargin, yPosition + recBoxHeight, recBoxPaint)

            var recYPos = yPosition + 5f
            recommendations.forEach { rec ->
                // Recommendation title with bullet
                canvas.drawText("• ${rec.title}", leftMargin + 10f, recYPos, bodyTextBoldPaint)
                recYPos += 18f

                // Recommendation description (wrapped)
                val descLines = wrapText(rec.description, 75)
                descLines.forEach { line ->
                    canvas.drawText("  $line", leftMargin + 20f, recYPos, bodyTextPaint)
                    recYPos += 16f
                }
                recYPos += 8f
            }

            yPosition = recYPos + 15f

            // Self-Care Strategies
            canvas.drawText("SELF-CARE STRATEGIES", leftMargin, yPosition, headerSmallPaint)
            yPosition += 20f

            val selfCareStrategies = getSelfCareStrategies(score)
            val strategiesHeight = (selfCareStrategies.size * 30f) + 15f

            val strategiesBoxPaint = Paint().apply {
                color = borderColor
                alpha = 30
                style = Paint.Style.FILL
            }
            canvas.drawRect(leftMargin, yPosition - 5f, rightMargin, yPosition + strategiesHeight, strategiesBoxPaint)

            var strategyYPos = yPosition + 5f
            selfCareStrategies.forEach { strategy ->
                canvas.drawText("• $strategy", leftMargin + 10f, strategyYPos, bodyTextPaint)
                strategyYPos += 25f
            }

            yPosition = strategyYPos + 15f

            // Check if we need a new page
            if (yPosition > 700) {
                document.finishPage(page)
                val pageInfo2 = PdfDocument.PageInfo.Builder(595, 842, 2).create()
                val page2 = document.startPage(pageInfo2)
                val canvas2 = page2.canvas
                yPosition = 50f

                // Continue on second page
                drawResourcesSection(canvas2, leftMargin, rightMargin, yPosition, smallTextPaint, bodyTextPaint, bodyTextBoldPaint, headerSmallPaint, borderColor)
            } else {
                drawResourcesSection(canvas, leftMargin, rightMargin, yPosition, smallTextPaint, bodyTextPaint, bodyTextBoldPaint, headerSmallPaint, borderColor)
            }

            // Finish the last page
            document.finishPage(page)

            // Write to file
            val fileOutputStream = FileOutputStream(pdfFile)
            document.writeTo(fileOutputStream)
            document.close()
            fileOutputStream.close()

            Log.d(TAG, "AI Assessment report saved: ${pdfFile.absolutePath}")
            NotificationHelper.showDownloadSuccessNotification(context, pdfFile.absolutePath)

            pdfFile.absolutePath

        } catch (e: Exception) {
            Log.e(TAG, "Error generating AI assessment report: ${e.message}")
            e.printStackTrace()
            NotificationHelper.showDownloadErrorNotification(context, e.message ?: "Unknown error")
            null
        }
    }

    private fun drawResourcesSection(
        canvas: Canvas,
        leftMargin: Float,
        rightMargin: Float,
        yPosition: Float,
        smallTextPaint: Paint,
        bodyTextPaint: Paint,
        bodyTextBoldPaint: Paint,
        headerSmallPaint: Paint,
        borderColor: Int
    ) {
        var yPos = yPosition

        // Support Resources
        canvas.drawText("SUPPORT RESOURCES", leftMargin, yPos, headerSmallPaint)
        yPos += 20f

        val resourcesBoxPaint = Paint().apply {
            color = borderColor
            alpha = 30
            style = Paint.Style.FILL
        }
        canvas.drawRect(leftMargin, yPos - 5f, rightMargin, yPos + 90f, resourcesBoxPaint)

        canvas.drawText("• National Crisis Hotline: 988 (24/7, Confidential)", leftMargin + 10f, yPos + 5f, bodyTextPaint)
        canvas.drawText("• Crisis Text Line: Text HOME to 741741", leftMargin + 10f, yPos + 25f, bodyTextPaint)
        canvas.drawText("• Emergency Services: 911 (For immediate danger)", leftMargin + 10f, yPos + 45f, bodyTextPaint)
        canvas.drawText("• SAMHSA National Helpline: 1-800-662-4357", leftMargin + 10f, yPos + 65f, bodyTextPaint)
        canvas.drawText("• Find a Therapist: Psychology Today or BetterHelp", leftMargin + 10f, yPos + 85f, bodyTextPaint)

        yPos += 110f

        // Footer with disclaimer
        val footerPaint = Paint().apply {
            color = Color.parseColor("#95A5A6")
            textSize = 7f
            textAlign = Paint.Align.CENTER
        }

        val disclaimerPaint = Paint().apply {
            color = Color.parseColor("#BDC3C7")
            textSize = 6f
            textAlign = Paint.Align.CENTER
        }

        canvas.drawText("CONFIDENTIAL: This report contains sensitive health information.",
            297.5f, yPos, footerPaint)
        canvas.drawText("This AI-assisted assessment is for informational purposes only and does not constitute a medical diagnosis.",
            297.5f, yPos + 10f, footerPaint)
        canvas.drawText("AI facial analysis is experimental and should be interpreted with caution.",
            297.5f, yPos + 20f, footerPaint)
        canvas.drawText("Always consult with qualified mental health professionals for proper evaluation and treatment.",
            297.5f, yPos + 30f, footerPaint)
        canvas.drawText("© Sahay Mental Health | Generated on ${SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())}",
            297.5f, yPos + 45f, disclaimerPaint)
    }

    private data class Recommendation(
        val title: String,
        val description: String
    )

    private fun getRecommendations(score: Int, aiData: AiPredictionData?): List<Recommendation> {
        val recommendations = mutableListOf<Recommendation>()

        // Add AI-specific recommendation if applicable
        if (aiData != null) {
            if (aiData.anxietyPrediction.contains("Anxiety", ignoreCase = true)) {
                recommendations.add(
                    Recommendation(
                        "AI-Detected Indicators",
                        "Facial expression analysis identified patterns consistent with anxiety. This observation may provide additional context for your self-assessment."
                    )
                )
            }
        }

        // Add questionnaire-based recommendations
        recommendations.addAll(
            when {
                score <= 4 -> listOf(
                    Recommendation(
                        "Maintain Current Practices",
                        "Your responses indicate effective anxiety management. Continue your existing self-care routines."
                    ),
                    Recommendation(
                        "Preventive Monitoring",
                        "Consider periodic self-assessments to track any changes in your anxiety levels over time."
                    )
                )
                score <= 9 -> listOf(
                    Recommendation(
                        "Stress Management Techniques",
                        "Incorporate brief stress-reduction practices into your daily routine, such as deep breathing or short walks."
                    ),
                    Recommendation(
                        "Lifestyle Balance",
                        "Evaluate sleep, exercise, and caffeine intake - small adjustments can help manage mild anxiety."
                    )
                )
                score <= 14 -> listOf(
                    Recommendation(
                        "Professional Consultation Recommended",
                        "Consider speaking with a mental health professional to develop personalized coping strategies."
                    ),
                    Recommendation(
                        "Structured Support",
                        "Identify trusted individuals you can reach out to when feeling overwhelmed."
                    )
                )
                else -> listOf(
                    Recommendation(
                        "Professional Support Strongly Recommended",
                        "We encourage you to connect with a mental health professional for comprehensive evaluation and support."
                    ),
                    Recommendation(
                        "Crisis Resources Available",
                        "Save crisis hotline numbers in your phone. Help is available 24/7."
                    ),
                    Recommendation(
                        "Safety Planning",
                        "Consider developing a safety plan with a trusted person or professional."
                    )
                )
            }
        )

        return recommendations
    }

    private fun getSelfCareStrategies(score: Int): List<String> {
        return when {
            score <= 4 -> listOf(
                "Morning mindfulness: 5-minute meditation or deep breathing exercises",
                "Regular physical activity: 30-minute walks 3-4 times weekly",
                "Digital boundaries: Screen-free time before bed",
                "Social connection: Regular contact with supportive individuals"
            )
            score <= 9 -> listOf(
                "Breathing technique: Practice diaphragmatic breathing when experiencing stress",
                "Gentle movement: Stretching or yoga 10-15 minutes daily",
                "Sleep hygiene: Maintain consistent sleep/wake schedule",
                "Reflective journaling: Write thoughts to process emotions"
            )
            score <= 14 -> listOf(
                "Structured relaxation: 20-minute guided relaxation or meditation daily",
                "Anxiety tracking: Monitor triggers and effective coping strategies",
                "Nature exposure: Spend time outdoors when possible",
                "Grounding techniques: Practice sensory awareness during acute anxiety"
            )
            else -> listOf(
                "Crisis resources: Save 988 crisis hotline in your phone contacts",
                "Safety planning: Identify safe environments and trusted contacts",
                "Basic needs: Prioritize regular meals and adequate rest",
                "Support network: Maintain daily contact with a trusted individual"
            )
        }
    }

    private fun wrapText(text: String, maxCharsPerLine: Int): List<String> {
        val words = text.split(" ")
        val lines = mutableListOf<String>()
        var currentLine = StringBuilder()

        for (word in words) {
            if (currentLine.length + word.length + 1 <= maxCharsPerLine) {
                if (currentLine.isNotEmpty()) currentLine.append(" ")
                currentLine.append(word)
            } else {
                if (currentLine.isNotEmpty()) {
                    lines.add(currentLine.toString())
                    currentLine = StringBuilder(word)
                } else {
                    // Word is longer than maxCharsPerLine
                    val chunks = word.chunked(maxCharsPerLine)
                    lines.addAll(chunks.dropLast(1))
                    currentLine = StringBuilder(chunks.last())
                }
            }
        }
        if (currentLine.isNotEmpty()) {
            lines.add(currentLine.toString())
        }
        return lines
    }
}
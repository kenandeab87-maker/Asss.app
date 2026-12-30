package com.example.data.repository

import kotlinx.coroutines.delay

/**
 * Single AI repository interface for Point & Edit (Live API + Nano Banana).
 * Currently backed by PlaceholderAiRepository because Firebase setup was declined.
 * Connect Firebase AI Logic here once Firebase is enabled.
 */
interface AiRepository {
    val isLiveConnected: Boolean

    suspend fun requestPointEdit(request: PointEditRequest): PointEditResult
}

data class PointEditRequest(
    val normalizedX: Float,
    val normalizedY: Float,
    val radiusFraction: Float,
    val instruction: String,
    val usedVoice: Boolean
)

data class PointEditResult(
    val isSamplePreview: Boolean,
    val liveTranscript: String,
    val nanoBananaSummary: String,
    val targetDescription: String,
    val suggestedNextSteps: List<String>
)

class PlaceholderAiRepository : AiRepository {
    override val isLiveConnected: Boolean = false

    override suspend fun requestPointEdit(request: PointEditRequest): PointEditResult {
        delay(650)
        val xPct = (request.normalizedX * 100f).toInt().coerceIn(0, 100)
        val yPct = (request.normalizedY * 100f).toInt().coerceIn(0, 100)
        val radiusPct = (request.radiusFraction * 100f).toInt().coerceIn(5, 40)
        val regionHint = inferCarRegionArabic(request.normalizedX, request.normalizedY)
        val sourceLabel = if (request.usedVoice) "مدخل صوتي" else "مدخل نصي"

        return PointEditResult(
            isSamplePreview = true,
            targetDescription = "منطقة مقترحة: $regionHint (الإحداثيات X: $xPct% ، Y: $yPct% ، نطاق $radiusPct%)",
            liveTranscript = "[رد نموذجي — Live API غير متصل]\n" +
                "تم استلام ($sourceLabel): \"${request.instruction.trim()}\".\n" +
                "عند تفعيل Firebase AI Logic، سيتحدث المساعد الصوتي معك مباشرة لتأكيد درجة اللون والإضاءة والانتمـاء البصري حول النقطة المحددة.",
            nanoBananaSummary = "[معاينة نموذجية — Nano Banana يتطلب Firebase]\n" +
                "سيُرسل جزء الصورة المحدد ($regionHint — X:$xPct%, Y:$yPct%) مع وصفك لتعديل البكسلات بدقة مع الحفاظ على باقي الصورة كما هي.",
            suggestedNextSteps = listOf(
                "اضبط حجم حلقة التحديد لتغطي الجزء المطلوب بدقة.",
                "جرّب تحديد نقطة أخرى مثل المصابيح أو الجنط أو الطلاء.",
                "فعّل Firebase لاحقاً لربط Gemini Live API و Nano Banana للتعديل الفعلي."
            )
        )
    }

    private fun inferCarRegionArabic(x: Float, y: Float): String {
        return when {
            y > 0.62f && x in 0.40f..0.72f -> "العجلة الأمامية / الجنط"
            y > 0.56f && x < 0.25f -> "العجلة الخلفية"
            y in 0.42f..0.60f && x > 0.62f -> "المصباح الأمامي / الشبك"
            y in 0.28f..0.44f && x in 0.20f..0.62f -> "النوافذ / السقف"
            y in 0.40f..0.65f && x in 0.18f..0.45f -> "الباب / هيكل السيارة الجانبي"
            y < 0.28f -> "خلفية وإضاءة الصالة"
            else -> "نقطة محددة على الصورة"
        }
    }
}

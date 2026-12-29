package com.kemcho.keyboard

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import java.io.File
import java.io.FileOutputStream
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Generates vibrant, high-res graphical PNG Stickers and real looping
 * animated GIF89a Stickers completely on-device (zero URLs, zero API keys,
 * zero setup required). Outputs are cached in cacheDir/media_cache/ for
 * instant sharing via InputConnectionCompat.commitContent().
 */
class StickerGifGenerator(context: Context) {

    data class BuiltInSticker(
        val id: String,
        val title: String,
        val subtitle: String,
        val emoji: String,
        val category: String,
        val colorStart: Int,
        val colorEnd: Int,
        val accentColor: Int,
        val isGif: Boolean
    )

    private val cacheDir = File(context.applicationContext.cacheDir, "media_cache").apply { mkdirs() }

    val categories: List<String> = listOf("All", "Gujarati", "Greetings", "Fun", "Love", "Wishes")

    val stickers: List<BuiltInSticker> = listOf(
        BuiltInSticker("st_kemcho", "કેમ છો!", "Kem cho?", "😄", "Gujarati", 0xFF0B5D6B.toInt(), 0xFF14919B.toInt(), 0xFFFDE047.toInt(), false),
        BuiltInSticker("st_majama", "મજામાં છું", "Majama chu!", "💯", "Gujarati", 0xFF1D4ED8.toInt(), 0xFF3B82F6.toInt(), 0xFFFEF08A.toInt(), false),
        BuiltInSticker("st_mast", "બહુ મસ્ત!", "Bahu mast!", "🔥", "Fun", 0xFFEA580C.toInt(), 0xFFF97316.toInt(), 0xFFFEF08A.toInt(), false),
        BuiltInSticker("st_aabhar", "આભાર", "Thank you!", "🙏", "Gujarati", 0xFF047857.toInt(), 0xFF10B981.toInt(), 0xFFD1FAE5.toInt(), false),
        BuiltInSticker("st_jsk", "જય શ્રી કૃષ્ણ", "Jai Shri Krishna", "🦚", "Greetings", 0xFF4338CA.toInt(), 0xFF7C3AED.toInt(), 0xFFFDE047.toInt(), false),
        BuiltInSticker("st_savar", "શુભ સવાર", "Good Morning!", "☀️", "Greetings", 0xFFD97706.toInt(), 0xFFF59E0B.toInt(), 0xFFFFFFFF.toInt(), false),
        BuiltInSticker("st_ratri", "શુભ રાત્રી", "Good Night", "🌙", "Greetings", 0xFF1E1B4B.toInt(), 0xFF3730A3.toInt(), 0xFFFDE68A.toInt(), false),
        BuiltInSticker("st_chai", "ચાલો ચા પીએ", "Chai Time!", "☕", "Fun", 0xFF7C2D12.toInt(), 0xFFB45309.toInt(), 0xFFFDE68A.toInt(), false),
        BuiltInSticker("st_bday", "હેપ્પી બર્થડે", "Happy Birthday!", "🎉", "Wishes", 0xFFBE185D.toInt(), 0xFFEC4899.toInt(), 0xFFFEF08A.toInt(), false),
        BuiltInSticker("st_abhinandan", "અભિનંદન!", "Congrats!", "🎊", "Wishes", 0xFF6D28D9.toInt(), 0xFFA855F7.toInt(), 0xFFFDE047.toInt(), false),
        BuiltInSticker("st_tension", "ટેન્શન ના લો", "No Tension!", "👍", "Gujarati", 0xFF0F766E.toInt(), 0xFF2DD4BF.toInt(), 0xFFFFFFFF.toInt(), false),
        BuiltInSticker("st_allgood", "ઓલ ગુડ!", "All Good!", "👌", "Fun", 0xFF0369A1.toInt(), 0xFF0EA5E9.toInt(), 0xFFFEF08A.toInt(), false),
        BuiltInSticker("st_love", "લવ યુ", "Love You!", "❤️", "Love", 0xFF9F1239.toInt(), 0xFFE11D48.toInt(), 0xFFFECDD3.toInt(), false),
        BuiltInSticker("st_miss", "યાદ આવે છે", "Miss You!", "🥰", "Love", 0xFF831843.toInt(), 0xFFDB2777.toInt(), 0xFFFCE7F3.toInt(), false),
        BuiltInSticker("st_namaste", "नमस्ते दोस्त", "Namaste!", "🙏", "Greetings", 0xFF9A3412.toInt(), 0xFFEA580C.toInt(), 0xFFFEF08A.toInt(), false),
        BuiltInSticker("st_shukriya", "शुक्रिया!", "Shukriya!", "✨", "Wishes", 0xFF155E75.toInt(), 0xFF0891B2.toInt(), 0xFFCFFAFE.toInt(), false),
        BuiltInSticker("st_best", "ઓલ ધ બેસ્ટ", "All The Best!", "💪", "Wishes", 0xFF166534.toInt(), 0xFF22C55E.toInt(), 0xFFFEF08A.toInt(), false),
        BuiltInSticker("st_sorry", "સોરી યાર", "Sorry!", "🥺", "Love", 0xFF334155.toInt(), 0xFF64748B.toInt(), 0xFFE2E8F0.toInt(), false)
    )

    val gifs: List<BuiltInSticker> = listOf(
        BuiltInSticker("gif_kemcho", "KEM CHO!", "કેમ છો ભાઈ?", "😄", "Gujarati", 0xFF0B5D6B.toInt(), 0xFF06B6D4.toInt(), 0xFFFDE047.toInt(), true),
        BuiltInSticker("gif_majama", "MAJAMA!", "બિલકુલ મજામાં", "🔥", "Gujarati", 0xFFDC2626.toInt(), 0xFFF97316.toInt(), 0xFFFEF08A.toInt(), true),
        BuiltInSticker("gif_gm", "GOOD MORNING", "શુભ સવાર", "☀️", "Greetings", 0xFFD97706.toInt(), 0xFFFBBF24.toInt(), 0xFFFFFFFF.toInt(), true),
        BuiltInSticker("gif_gn", "GOOD NIGHT", "શુભ રાત્રી", "🌙", "Greetings", 0xFF1E1B4B.toInt(), 0xFF4F46E5.toInt(), 0xFFFDE68A.toInt(), true),
        BuiltInSticker("gif_bday", "HAPPY B'DAY!", "જન્મદિન મુબારક", "🎉", "Wishes", 0xFFBE185D.toInt(), 0xFFA855F7.toInt(), 0xFFFDE047.toInt(), true),
        BuiltInSticker("gif_thanks", "THANK YOU!", "ખૂબ ખૂબ આભાર", "🙏", "Wishes", 0xFF047857.toInt(), 0xFF14B8A6.toInt(), 0xFFFFFFFF.toInt(), true),
        BuiltInSticker("gif_love", "LOVE YOU!", "બહુ પ્રેમ ❤️", "❤️", "Love", 0xFF9F1239.toInt(), 0xFFFB7185.toInt(), 0xFFFFFFFF.toInt(), true),
        BuiltInSticker("gif_funny", "HAHAHA!", "બહુ ફની છે!", "🤣", "Fun", 0xFF7C2D12.toInt(), 0xFFEA580C.toInt(), 0xFFFEF08A.toInt(), true),
        BuiltInSticker("gif_allgood", "ALL GOOD!", "ઓલ ગુડ ભાઈ!", "😎", "Fun", 0xFF1D4ED8.toInt(), 0xFF0EA5E9.toInt(), 0xFFFDE047.toInt(), true),
        BuiltInSticker("gif_jsk", "JAY SHRI KRISHNA", "જય શ્રી કૃષ્ણ", "🦚", "Greetings", 0xFF3730A3.toInt(), 0xFF7C3AED.toInt(), 0xFFFDE047.toInt(), true),
        BuiltInSticker("gif_best", "ALL THE BEST", "શુભેચ્છાઓ!", "💪", "Wishes", 0xFF15803D.toInt(), 0xFF10B981.toInt(), 0xFFFEF08A.toInt(), true),
        BuiltInSticker("gif_chai", "CHAI TIME!", "ચાલો ચા પીએ!", "☕", "Fun", 0xFF78350F.toInt(), 0xFFD97706.toInt(), 0xFFFEF3C7.toInt(), true)
    )

    fun renderPreviewBitmap(item: BuiltInSticker, width: Int = 240, height: Int = 120): Bitmap {
        val bmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        drawFrame(Canvas(bmp), item, width, height, framePhase = 0.0, showGifBadge = item.isGif)
        return bmp
    }

    fun getOrCreateStickerPng(item: BuiltInSticker): File {
        val file = File(cacheDir, "${item.id}.png")
        if (file.exists() && file.length() > 0L) return file

        val width = 512
        val height = 360
        val bmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        drawFrame(Canvas(bmp), item, width, height, framePhase = 0.0, showGifBadge = false)
        FileOutputStream(file).use { out ->
            bmp.compress(Bitmap.CompressFormat.PNG, 95, out)
        }
        bmp.recycle()
        return file
    }

    fun getOrCreateAnimatedGif(item: BuiltInSticker): File {
        val file = File(cacheDir, "${item.id}.gif")
        if (file.exists() && file.length() > 0L) return file

        val width = 320
        val height = 220
        val frameCount = 8
        val bmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)

        FileOutputStream(file).use { out ->
            val encoder = AnimatedGifEncoder(out, width, height, delayCs = 11)
            encoder.start()
            for (f in 0 until frameCount) {
                val phase = (f.toDouble() / frameCount.toDouble()) * (2.0 * PI)
                canvas.drawColor(Color.WHITE)
                drawFrame(canvas, item, width, height, framePhase = phase, showGifBadge = false)
                encoder.addFrame(bmp)
            }
            encoder.finish()
        }
        bmp.recycle()
        return file
    }

    private fun drawFrame(
        canvas: Canvas,
        item: BuiltInSticker,
        width: Int,
        height: Int,
        framePhase: Double,
        showGifBadge: Boolean
    ) {
        val pad = width * 0.03f
        val rect = RectF(pad, pad, width - pad, height - pad)
        val radius = height * 0.16f

        // Smooth diagonal gradient card
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, width.toFloat(), height.toFloat(),
                item.colorStart, item.colorEnd, Shader.TileMode.CLAMP
            )
        }
        canvas.drawRoundRect(rect, radius, radius, bgPaint)

        // Subtle animated border glow
        val pulse = ((sin(framePhase) + 1.0) * 0.5).toFloat()
        val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            color = item.accentColor
            alpha = (90 + (pulse * 110).toInt()).coerceIn(0, 255)
            strokeWidth = (height * 0.022f).coerceAtLeast(2f)
        }
        canvas.drawRoundRect(rect, radius, radius, strokePaint)

        // Floating sparkles / confetti particles
        val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = item.accentColor
        }
        for (i in 0 until 6) {
            val angle = framePhase + (i * PI / 3.0)
            val cx = width * (0.14f + 0.72f * (i / 5f)) + (cos(angle) * width * 0.025f).toFloat()
            val cy = height * (if (i % 2 == 0) 0.18f else 0.82f) + (sin(angle) * height * 0.045f).toFloat()
            dotPaint.alpha = (110 + (sin(angle) * 80).toInt()).coerceIn(40, 220)
            canvas.drawCircle(cx, cy, height * (0.022f + 0.01f * pulse), dotPaint)
        }

        // Bouncing emoji
        val bounceY = (sin(framePhase * 2.0) * height * 0.032f).toFloat()
        val emojiPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textAlign = Paint.Align.CENTER
            textSize = height * 0.28f
        }
        canvas.drawText(item.emoji, width * 0.5f, height * 0.36f + bounceY, emojiPaint)

        // Bold title with subtle scale pulse
        val titleScale = 1.0f + (pulse * 0.055f)
        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textSize = (height * 0.175f * titleScale)
            setShadowLayer(height * 0.025f, 0f, height * 0.012f, 0x66000000)
        }
        val maxTextWidth = width * 0.82f
        val measured = titlePaint.measureText(item.title)
        if (measured > maxTextWidth && measured > 0f) {
            titlePaint.textSize *= (maxTextWidth / measured)
        }
        canvas.drawText(item.title, width * 0.5f, height * 0.64f, titlePaint)

        // Subtitle pill text
        val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = item.accentColor
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textSize = height * 0.10f
        }
        val measuredSub = subPaint.measureText(item.subtitle)
        if (measuredSub > maxTextWidth && measuredSub > 0f) {
            subPaint.textSize *= (maxTextWidth / measuredSub)
        }
        canvas.drawText(item.subtitle, width * 0.5f, height * 0.82f, subPaint)

        // Compact "GIF" badge on thumbnails inside the keyboard grid
        if (showGifBadge) {
            val bw = width * 0.21f
            val bh = height * 0.21f
            val badgeRect = RectF(width - pad - bw - 6f, pad + 6f, width - pad - 6f, pad + 6f + bh)
            val badgeBg = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xCC000000.toInt() }
            canvas.drawRoundRect(badgeRect, bh * 0.35f, bh * 0.35f, badgeBg)

            val badgeText = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.WHITE
                textAlign = Paint.Align.CENTER
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                textSize = bh * 0.58f
            }
            canvas.drawText(
                "GIF",
                badgeRect.centerX(),
                badgeRect.centerY() - ((badgeText.descent() + badgeText.ascent()) / 2f),
                badgeText
            )
        }
    }
}

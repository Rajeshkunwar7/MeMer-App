package org.app.create_meme.meme_editor.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.net.Uri
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.compose.ui.unit.IntSize
import androidx.core.graphics.withTranslation
import creatememe.shared.generated.resources.Res
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import okio.use
import org.app.create_meme.meme_editor.domain.MemeExporter
import org.app.create_meme.meme_editor.domain.SaveToStorageStrategy
import org.app.create_meme.meme_editor.presentation.MemeText
import org.app.create_meme.meme_editor.presentation.utils.MemeRenderCalculator
import org.app.create_meme.meme_editor.presentation.utils.ScaledMemeText
import java.io.File
import java.io.FileOutputStream
import android.content.ContentValues
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import java.io.IOException

actual class PlatformMemeExporter(
    private val context: Context,
) : MemeExporter {

    private val memeRenderCalculator = MemeRenderCalculator(
        density = context.resources.displayMetrics.density
    )

    private val impactTypeface: Typeface by lazy { loadImpactTypeface() }

    private fun loadImpactTypeface(): Typeface {
        return try {
            val assetPath = Uri.parse(Res.getUri("font/impact.ttf"))
                .path
                ?.removePrefix("/android_asset/")
                ?: return Typeface.DEFAULT_BOLD
            Typeface.createFromAsset(context.assets, assetPath)
        } catch (_: Exception) {
            Typeface.DEFAULT_BOLD
        }
    }

    actual override suspend fun exportMeme(
        backgroundImageBytes: ByteArray,
        memeTexts: List<MemeText>,
        templateSize: IntSize,
        saveToStorageStrategy: SaveToStorageStrategy,
        fileName: String,
        isSaveToDevice: Boolean,
    ) = withContext(Dispatchers.IO) {
        var bitmap: Bitmap? = null
        var outputBitmap: Bitmap? = null
        try {
            bitmap = BitmapFactory.decodeByteArray(
                backgroundImageBytes,
                0,
                backgroundImageBytes.size
            )
            outputBitmap = renderMeme(
                background = bitmap,
                memeTexts = memeTexts,
                templateSize = templateSize
            )


            val savedPath = if (isSaveToDevice) {
                saveBitmapToGallery(outputBitmap, fileName)
            } else {
                val filePath = saveToStorageStrategy.getFilePath(fileName)
                val file = File(filePath)
                FileOutputStream(file).use { out ->
                    outputBitmap.compress(Bitmap.CompressFormat.JPEG, 90, out)
                }
                file.absolutePath
            }

            Result.success(savedPath)
        } catch (e: Exception) {
            coroutineContext.ensureActive()
            Result.failure(e)
        } finally {
            bitmap?.recycle()
            outputBitmap?.recycle()
        }
    }

    private suspend fun renderMeme(
        background: Bitmap,
        memeTexts: List<MemeText>,
        templateSize: IntSize,
    ): Bitmap = withContext(Dispatchers.Default) {
        val output = background.copy(
            Bitmap.Config.ARGB_8888,
            true
        )
        val canvas = Canvas(output)

        val scaleFactors = memeRenderCalculator.calculateScaleFactors(
            bitmapWidth = background.width,
            bitmapHeight = background.height,
            templateSize = templateSize
        )

        val scaledMemeTexts = memeTexts.map {
            memeRenderCalculator.calculateScaledMemeText(
                memeText = it,
                scaleFactors = scaleFactors,
                templateSize = templateSize
            )
        }

        scaledMemeTexts.forEach { scaledMemeText ->
            drawText(canvas, scaledMemeText)
        }

        output
    }

    private fun drawText(canvas: Canvas, memeText: ScaledMemeText) {
        val styledTypeface = typefaceFor(memeText.originalText)
        val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = memeText.strokeWidth
            textSize = memeText.scaledFontSizePx
            typeface = styledTypeface
            color = memeText.originalText.textColor.toStrokeArgb()
        }
        val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
            textSize = memeText.scaledFontSizePx
            typeface = styledTypeface
            color = memeText.originalText.textColor.toArgb()
        }

        val strokeLayout = StaticLayout.Builder.obtain(
            memeText.text,
            0,
            memeText.text.length,
            TextPaint(strokePaint),
            memeText.constraintWidth
        )
            .setAlignment(Layout.Alignment.ALIGN_CENTER)
            .setIncludePad(false)
            .build()

        val fillLayout = StaticLayout.Builder.obtain(
            memeText.text,
            0,
            memeText.text.length,
            TextPaint(fillPaint),
            memeText.constraintWidth
        )
            .setAlignment(Layout.Alignment.ALIGN_CENTER)
            .setIncludePad(false)
            .build()

        val textHeight = strokeLayout.height.toFloat()
        val textWidth = (0 until strokeLayout.lineCount)
            .maxOfOrNull { strokeLayout.getLineWidth(it) }
            ?: 0f

        val boxWidth = textWidth + memeText.textPaddingX * 2
        val boxHeight = textHeight + memeText.textPaddingY * 2

        val centerX = memeText.scaledOffset.x + boxWidth / 2f
        val centerY = memeText.scaledOffset.y + boxHeight / 2f

        canvas.withTranslation(centerX, centerY) {
            scale(memeText.scale, memeText.scale)
            rotate(memeText.rotation)

            val textCenteringOffset = (memeText.constraintWidth - textWidth) / 2f
            translate(
                -boxWidth / 2f + memeText.textPaddingX - textCenteringOffset,
                -boxHeight / 2f + memeText.textPaddingY
            )

            strokeLayout.draw(this)
            fillLayout.draw(this)
        }
    }


    /**
     * Impact is heavy even at "normal" weight — Thin uses sans-serif-light so it reads lighter.
     * Bold/italic on Impact are synthesized from the single font file.
     */
    private fun typefaceFor(memeText: MemeText): Typeface {
        if (memeText.isThin) {
            val lightBase = Typeface.create("sans-serif-light", Typeface.NORMAL)
            return if (memeText.isItalic) {
                Typeface.create(lightBase, Typeface.ITALIC)
            } else {
                lightBase
            }
        }
        val style = when {
            memeText.isBold && memeText.isItalic -> Typeface.BOLD_ITALIC
            memeText.isBold -> Typeface.BOLD
            memeText.isItalic -> Typeface.ITALIC
            else -> Typeface.NORMAL
        }
        return Typeface.create(impactTypeface, style)
    }

    private fun saveBitmapToGallery(bitmap: Bitmap, fileName: String): String {
        val resolver = context.contentResolver
        val contentValues = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, fileName)
            put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                put(
                    MediaStore.Images.Media.RELATIVE_PATH,
                    "${Environment.DIRECTORY_PICTURES}/CreateMeme"
                )
                put(MediaStore.Images.Media.IS_PENDING, 1)
            }
        }
        val imageUri = resolver.insert(
            MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
            contentValues
        ) ?: throw IOException("Failed to create gallery entry")
        resolver.openOutputStream(imageUri)?.use { out ->
            if (!bitmap.compress(Bitmap.CompressFormat.JPEG, 90, out)) {
                throw IOException("Failed to compress bitmap")
            }
        } ?: throw IOException("Failed to open gallery output stream")
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            contentValues.clear()
            contentValues.put(MediaStore.Images.Media.IS_PENDING, 0)
            resolver.update(imageUri, contentValues, null, null)
        }
        return imageUri.toString()
    }

}
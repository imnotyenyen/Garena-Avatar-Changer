package io.github.yakayna.garenaavatar

import android.app.Application
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.ImageDecoder
import android.graphics.Paint
import android.graphics.Rect
import android.net.Uri
import android.os.Build
import android.util.Base64
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.nio.ByteBuffer
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

data class CaptchaPrompt(
    val handle: Long,
    val image: ImageBitmap,
    val errorCode: String? = null,
)

class MainViewModel(application: Application) : AndroidViewModel(application) {
    var username by mutableStateOf("")
        private set
    var password by mutableStateOf("")
        private set
    var previewImage by mutableStateOf<ImageBitmap?>(null)
        private set
    var imageReady by mutableStateOf(false)
        private set
    var imageBusy by mutableStateOf(false)
        private set
    var busy by mutableStateOf(false)
        private set
    var errorCode by mutableStateOf<String?>(null)
        private set
    var captcha by mutableStateOf<CaptchaPrompt?>(null)
        private set
    var captchaBusy by mutableStateOf(false)
        private set
    var successVisible by mutableStateOf(false)
        private set

    private var imageBytes: ByteArray? = null
    private var pendingHandle: Long = 0L

    fun onUsernameChange(value: String) {
        if (busy) return
        username = value
        if (errorCode != null) errorCode = null
    }

    fun onPasswordChange(value: String) {
        if (busy) return
        password = value
        if (errorCode != null) errorCode = null
    }

    fun reportPickerError() {
        if (!busy) errorCode = "image_picker_unavailable"
    }

    fun onImagePicked(uri: Uri) {
        if (busy || imageBusy) return
        imageBusy = true
        errorCode = null
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) { loadImage(uri) }
            when (result) {
                is ImageLoadResult.Ready -> {
                    imageBytes = result.bytes
                    previewImage = result.preview
                    imageReady = true
                    errorCode = null
                }
                is ImageLoadResult.Failed -> {
                    errorCode = result.code
                }
            }
            imageBusy = false
        }
    }

    fun submit() {
        if (busy || imageBusy) return
        val account = username.trim()
        val pass = password
        val image = imageBytes
        if (account.isEmpty()) {
            errorCode = "missing_username"
            return
        }
        if (pass.isEmpty()) {
            errorCode = "missing_password"
            return
        }
        if (image == null || !imageReady) {
            errorCode = "missing_image"
            return
        }

        errorCode = null
        busy = true
        viewModelScope.launch {
            val json = withContext(Dispatchers.IO) {
                safeNativeCall {
                    Native.changeAvatar(account, pass, image, Build.MODEL.ifBlank { "Android" })
                }
            }
            handleResponse(json, fromCaptcha = false)
        }
    }

    fun submitCaptcha(answer: String) {
        val prompt = captcha ?: return
        if (captchaBusy) return
        val trimmed = answer.trim()
        if (trimmed.isEmpty()) {
            captcha = prompt.copy(errorCode = "captcha_empty")
            return
        }
        captchaBusy = true
        captcha = prompt.copy(errorCode = null)
        viewModelScope.launch {
            val json = withContext(Dispatchers.IO) {
                safeNativeCall { Native.continueCaptcha(prompt.handle, trimmed) }
            }
            captchaBusy = false
            handleResponse(json, fromCaptcha = true)
        }
    }

    fun clearCaptchaInputError() {
        val prompt = captcha ?: return
        if (prompt.errorCode == "captcha_empty") {
            captcha = prompt.copy(errorCode = null)
        }
    }

    fun cancelCaptcha() {
        if (captchaBusy) return
        val handle = captcha?.handle ?: pendingHandle
        captcha = null
        pendingHandle = 0L
        busy = false
        captchaBusy = false
        errorCode = null
        if (handle > 0L) {
            viewModelScope.launch(Dispatchers.IO) {
                runCatching { Native.cancel(handle) }
            }
        }
    }

    fun dismissSuccess() {
        successVisible = false
    }

    private fun handleResponse(json: String, fromCaptcha: Boolean) {
        val parsed = parseResponse(json)
        if (parsed.ok) {
            captcha = null
            pendingHandle = 0L
            busy = false
            captchaBusy = false
            errorCode = null
            password = ""
            successVisible = true
            return
        }

        if (parsed.code == "captcha_required" && parsed.handle > 0L && parsed.captchaBase64 != null) {
            val captchaBitmap = decodeBase64Bitmap(parsed.captchaBase64)
            if (captchaBitmap != null) {
                pendingHandle = parsed.handle
                busy = true
                captcha = CaptchaPrompt(
                    handle = parsed.handle,
                    image = captchaBitmap.asImageBitmap(),
                    errorCode = if (fromCaptcha) "captcha_wrong" else null,
                )
                return
            }
        }

        pendingHandle = 0L
        captcha = null
        busy = false
        captchaBusy = false
        errorCode = if (parsed.code == "captcha_required" && parsed.captchaBase64 != null) {
            "captcha_fetch_failed"
        } else {
            parsed.code.ifBlank { "internal_error" }
        }
    }

    override fun onCleared() {
        val handle = captcha?.handle ?: pendingHandle
        if (handle > 0L) runCatching { Native.cancel(handle) }
        super.onCleared()
    }

    private fun loadImage(uri: Uri): ImageLoadResult {
        val raw = try {
            readImageBytes(uri)
        } catch (_: ImageTooLargeException) {
            return ImageLoadResult.Failed("image_too_large")
        } catch (_: IOException) {
            return ImageLoadResult.Failed("image_unreadable")
        } catch (_: SecurityException) {
            return ImageLoadResult.Failed("image_unreadable")
        } catch (_: Exception) {
            return ImageLoadResult.Failed("image_unreadable")
        }

        val prepared = try {
            prepareImage(raw)
        } catch (_: IllegalArgumentException) {
            return ImageLoadResult.Failed("image_loading")
        } catch (_: RuntimeException) {
            return ImageLoadResult.Failed("internal_error")
        } catch (_: UnsatisfiedLinkError) {
            return ImageLoadResult.Failed("internal_error")
        }

        val bitmap = try {
            BitmapFactory.decodeByteArray(prepared, 0, prepared.size)
        } catch (_: OutOfMemoryError) {
            null
        }
        if (bitmap == null) return ImageLoadResult.Failed("image_loading")
        return ImageLoadResult.Ready(prepared, bitmap.asImageBitmap())
    }

    private fun prepareImage(raw: ByteArray): ByteArray {
        try {
            return Native.prepareImage(raw)
        } catch (first: IllegalArgumentException) {
            // Let Android's decoder handle HEIC/HEIF and very large photos,
            // which the pure-Rust image path intentionally does not accept.
            val fallback = normalizeWithAndroid(raw) ?: throw first
            return try {
                Native.prepareImage(fallback)
            } catch (_: IllegalArgumentException) {
                throw first
            }
        }
    }

    private fun normalizeWithAndroid(raw: ByteArray): ByteArray? {
        return try {
            val source = ImageDecoder.createSource(ByteBuffer.wrap(raw))
            val decoded = ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
                val width = info.size.width
                val height = info.size.height
                if (width > 0 && height > 0) {
                    val largest = max(width, height)
                    if (largest > 2048) {
                        val scale = 2048f / largest
                        decoder.setTargetSize(
                            max(1, (width * scale).roundToInt()),
                            max(1, (height * scale).roundToInt()),
                        )
                    }
                }
                decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
                decoder.memorySizePolicy = ImageDecoder.MEMORY_POLICY_LOW_RAM
            }
            val side = min(decoded.width, decoded.height)
            val left = (decoded.width - side) / 2
            val top = (decoded.height - side) / 2
            val output = Bitmap.createBitmap(512, 512, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(output)
            canvas.drawColor(android.graphics.Color.WHITE)
            val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
            canvas.drawBitmap(
                decoded,
                Rect(left, top, left + side, top + side),
                Rect(0, 0, 512, 512),
                paint,
            )
            if (decoded !== output) decoded.recycle()
            val stream = ByteArrayOutputStream()
            output.compress(Bitmap.CompressFormat.PNG, 100, stream)
            output.recycle()
            stream.toByteArray()
        } catch (_: Exception) {
            null
        }
    }

    private fun readImageBytes(uri: Uri): ByteArray {
        val resolver = getApplication<Application>().contentResolver
        val input = resolver.openInputStream(uri) ?: throw IOException("empty stream")
        input.use { stream ->
            val output = ByteArrayOutputStream()
            val buffer = ByteArray(16 * 1024)
            var total = 0
            while (true) {
                val read = stream.read(buffer)
                if (read < 0) break
                total += read
                if (total > MAX_IMAGE_BYTES) throw ImageTooLargeException()
                output.write(buffer, 0, read)
            }
            if (total == 0) throw IOException("empty image")
            return output.toByteArray()
        }
    }

    private fun parseResponse(json: String): ParsedResponse {
        return try {
            val obj = JSONObject(json)
            ParsedResponse(
                ok = obj.optBoolean("ok", false),
                code = obj.optString("code", "internal_error"),
                handle = obj.optLong("handle", 0L),
                captchaBase64 = if (obj.has("captcha_image")) obj.optString("captcha_image") else null,
            )
        } catch (_: Exception) {
            ParsedResponse(ok = false, code = "internal_error", handle = 0L, captchaBase64 = null)
        }
    }

    private fun decodeBase64Bitmap(value: String): Bitmap? {
        return try {
            val bytes = Base64.decode(value, Base64.DEFAULT)
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
        } catch (_: Exception) {
            null
        }
    }

    private fun safeNativeCall(block: () -> String?): String {
        return try {
            block() ?: INTERNAL_ERROR_JSON
        } catch (_: Throwable) {
            INTERNAL_ERROR_JSON
        }
    }

    private data class ParsedResponse(
        val ok: Boolean,
        val code: String,
        val handle: Long,
        val captchaBase64: String?,
    )

    private sealed interface ImageLoadResult {
        data class Ready(val bytes: ByteArray, val preview: ImageBitmap) : ImageLoadResult
        data class Failed(val code: String) : ImageLoadResult
    }

    private class ImageTooLargeException : Exception()

    private companion object {
        const val MAX_IMAGE_BYTES = 32 * 1024 * 1024
        const val INTERNAL_ERROR_JSON = "{\"ok\":false,\"code\":\"internal_error\"}"
    }
}


package com.example.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import android.util.Base64
import android.util.LruCache
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import kotlin.math.max
import kotlin.math.min

private val decodedBitmapCache = LruCache<String, ImageBitmap>(48)

private fun cacheKeyForBase64(base64: String): String {
  val len = base64.length
  val prefix = base64.take(24)
  val suffix = base64.takeLast(24)
  return "$len:$prefix:$suffix"
}

fun decodeBase64ToImageBitmap(base64: String?): ImageBitmap? {
  if (base64.isNullOrBlank()) return null
  val key = cacheKeyForBase64(base64)
  decodedBitmapCache.get(key)?.let { return it }
  return runCatching {
    val bytes = Base64.decode(base64, Base64.NO_WRAP)
    val bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.size) ?: return null
    val imageBitmap = bitmap.asImageBitmap()
    decodedBitmapCache.put(key, imageBitmap)
    imageBitmap
  }.getOrNull()
}

suspend fun encodeUriToCompressedBase64(
  context: Context,
  uri: Uri,
  maxDimensionPx: Int,
  jpegQuality: Int,
  maxBase64Chars: Int,
  squareCrop: Boolean = false
): Result<String> = withContext(Dispatchers.IO) {
  runCatching {
    val resolver = context.contentResolver

    // 1. Read bounds only to compute safe inSampleSize
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    resolver.openInputStream(uri)?.use { stream ->
      BitmapFactory.decodeStream(stream, null, bounds)
    } ?: error("निवडलेला फोटो उघडता आला नाही.")

    val srcWidth = bounds.outWidth
    val srcHeight = bounds.outHeight
    if (srcWidth <= 0 || srcHeight <= 0) {
      error("अवैध फोटो फॉरमॅट. कृपया दुसरा फोटो निवडा.")
    }

    var sampleSize = 1
    while (max(srcWidth / sampleSize, srcHeight / sampleSize) > maxDimensionPx * 2) {
      sampleSize *= 2
    }

    // 2. Decode downsampled bitmap
    val decodeOpts = BitmapFactory.Options().apply {
      inSampleSize = sampleSize
      inPreferredConfig = Bitmap.Config.ARGB_8888
    }
    var bitmap = resolver.openInputStream(uri)?.use { stream ->
      BitmapFactory.decodeStream(stream, null, decodeOpts)
    } ?: error("फोटो लोड करता आला नाही. कृपया पुन्हा प्रयत्न करा.")

    // 3. Apply EXIF orientation rotation when present
    val rotationDegrees = runCatching {
      resolver.openInputStream(uri)?.use { stream ->
        when (ExifInterface(stream).getAttributeInt(
          ExifInterface.TAG_ORIENTATION,
          ExifInterface.ORIENTATION_NORMAL
        )) {
          ExifInterface.ORIENTATION_ROTATE_90 -> 90f
          ExifInterface.ORIENTATION_ROTATE_180 -> 180f
          ExifInterface.ORIENTATION_ROTATE_270 -> 270f
          else -> 0f
        }
      } ?: 0f
    }.getOrDefault(0f)

    if (rotationDegrees != 0f) {
      val matrix = Matrix().apply { postRotate(rotationDegrees) }
      val rotated = Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
      if (rotated != bitmap) bitmap.recycle()
      bitmap = rotated
    }

    // 4. Optional center square crop for crisp profile avatars
    if (squareCrop && bitmap.width != bitmap.height) {
      val side = min(bitmap.width, bitmap.height)
      val xOffset = (bitmap.width - side) / 2
      val yOffset = (bitmap.height - side) / 2
      val cropped = Bitmap.createBitmap(bitmap, xOffset, yOffset, side, side)
      if (cropped != bitmap) bitmap.recycle()
      bitmap = cropped
    }

    // 5. Resize so longest edge <= maxDimensionPx
    var working = scaleDownIfNeeded(bitmap, maxDimensionPx)
    if (working != bitmap) bitmap.recycle()

    // 6. Compress to JPEG iteratively until within Firestore size cap
    var quality = jpegQuality.coerceIn(35, 90)
    var currentEdge = maxDimensionPx
    var encoded = ""

    while (true) {
      val out = ByteArrayOutputStream()
      working.compress(Bitmap.CompressFormat.JPEG, quality, out)
      encoded = Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP)

      if (encoded.length <= maxBase64Chars) {
        break
      }

      if (quality > 42) {
        quality -= 10
      } else if (currentEdge > 220) {
        currentEdge = (currentEdge * 3) / 4
        val smaller = scaleDownIfNeeded(working, currentEdge)
        if (smaller != working) working.recycle()
        working = smaller
        quality = 58
      } else {
        working.recycle()
        error("फोटोचा आकार खूप मोठा आहे. कृपया लहान आकाराचा फोटो निवडा.")
      }
    }

    working.recycle()
    encoded
  }
}

private fun scaleDownIfNeeded(source: Bitmap, maxEdge: Int): Bitmap {
  val width = source.width
  val height = source.height
  val longest = max(width, height)
  if (longest <= maxEdge) return source

  val ratio = maxEdge.toFloat() / longest.toFloat()
  val targetWidth = max(1, (width * ratio).toInt())
  val targetHeight = max(1, (height * ratio).toInt())
  return Bitmap.createScaledBitmap(source, targetWidth, targetHeight, true)
}

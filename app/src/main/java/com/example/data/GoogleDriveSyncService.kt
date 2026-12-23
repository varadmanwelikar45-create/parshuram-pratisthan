package com.example.data

import android.app.PendingIntent
import android.content.Context
import android.util.Log
import com.google.android.gms.auth.api.identity.AuthorizationRequest
import com.google.android.gms.auth.api.identity.Identity
import com.google.android.gms.common.api.Scope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

private const val TAG = "GoogleDriveSync"
private const val DRIVE_FILE_SCOPE = "https://www.googleapis.com/auth/drive.file"
private const val SHEETS_SCOPE = "https://www.googleapis.com/auth/spreadsheets"
private const val DEFAULT_DRIVE_API_BASE = "https://www.googleapis.com/drive/v3"
private const val DEFAULT_SHEETS_API_BASE = "https://sheets.googleapis.com/v4/spreadsheets"

sealed interface DriveAuthOutcome {
  data class Authorized(val accessToken: String) : DriveAuthOutcome
  data class NeedsResolution(val pendingIntent: PendingIntent) : DriveAuthOutcome
  data class Failure(val message: String) : DriveAuthOutcome
}

data class LinkedSpreadsheetInfo(
  val folderId: String,
  val spreadsheetId: String,
  val spreadsheetName: String,
  val spreadsheetUrl: String,
  val firstSheetTitle: String,
  val headerInitialized: Boolean
)

data class SheetAppendResult(
  val appendedRows: Int,
  val skippedDuplicates: Int,
  val sheetTitle: String = ""
)

class GoogleSheetsSyncClient(
  private val driveApiBase: String = DEFAULT_DRIVE_API_BASE,
  private val sheetsApiBase: String = DEFAULT_SHEETS_API_BASE,
  private val httpExecutor: (method: String, urlStr: String, accessToken: String, jsonBody: String?) -> Pair<Int, String> =
    ::defaultHttpRequest
) {

  suspend fun findExistingSpreadsheetByName(
    accessToken: String,
    targetName: String = CENTRAL_SPREADSHEET_NAME
  ): Result<LinkedSpreadsheetInfo> = withContext(Dispatchers.IO) {
    try {
      val cleanTarget = targetName.trim()
      require(cleanTarget.isNotEmpty()) { "स्प्रेडशीटचे नाव आवश्यक आहे." }

      val escapedName = cleanTarget.replace("\\", "\\\\").replace("'", "\\'")
      val query = "name = '$escapedName' and mimeType = 'application/vnd.google-apps.spreadsheet' and trashed = false"
      val encodedQuery = URLEncoder.encode(query, "UTF-8")
      val url = "$driveApiBase/files?q=$encodedQuery&fields=files(id,name,webViewLink,parents)&supportsAllDrives=true&includeItemsFromAllDrives=true&pageSize=10"

      val (code, body) = httpExecutor("GET", url, accessToken, null)
      if (code !in 200..299) {
        return@withContext Result.failure(
          IllegalStateException(mapHttpError("Google Drive मध्ये शीट शोधताना त्रुटी", code, body))
        )
      }

      val files = JSONObject(body).optJSONArray("files")
      if (files == null || files.length() == 0) {
        return@withContext Result.failure(
          IllegalStateException(
            "'$cleanTarget' ही विद्यमान शीट Google Drive शोधामध्ये आढळली नाही. (हाताने तयार केलेल्या शीटसाठी खाली शीटची Google Sheets लिंक किंवा ID पेस्ट करून 'विद्यमान शीट तपासा व जोडा' वर टॅप करा.)"
          )
        )
      }

      val firstFile = files.getJSONObject(0)
      val spreadsheetId = firstFile.getString("id")
      val parents = firstFile.optJSONArray("parents")
      val folderId = if (parents != null && parents.length() > 0) {
        parents.optString(0).ifBlank { "existing_sheet" }
      } else {
        "existing_sheet"
      }

      connectExistingSpreadsheet(
        accessToken = accessToken,
        spreadsheetInput = spreadsheetId,
        knownFolderId = folderId
      )
    } catch (e: Exception) {
      Log.e(TAG, "findExistingSpreadsheetByName failed", e)
      Result.failure(e)
    }
  }

  suspend fun connectExistingSpreadsheet(
    accessToken: String,
    spreadsheetInput: String,
    knownFolderId: String? = null
  ): Result<LinkedSpreadsheetInfo> = withContext(Dispatchers.IO) {
    try {
      val spreadsheetId = GoogleDriveSyncService.extractSpreadsheetId(spreadsheetInput)
      require(spreadsheetId.matches(Regex("^[a-zA-Z0-9_\\-]{15,128}$"))) {
        "कृपया वैध Google Sheet लिंक किंवा Spreadsheet ID टाका."
      }

      // Read metadata of the EXISTING spreadsheet (never creates a new spreadsheet)
      val metaUrl = "$sheetsApiBase/$spreadsheetId?fields=properties.title,spreadsheetUrl,sheets.properties(title,sheetId)"
      val (metaCode, metaBody) = httpExecutor("GET", metaUrl, accessToken, null)
      if (metaCode !in 200..299) {
        return@withContext Result.failure(
          IllegalStateException(mapHttpError("विद्यमान Google Sheet तपासताना त्रुटी", metaCode, metaBody))
        )
      }

      val metaJson = JSONObject(metaBody)
      val title = metaJson.optJSONObject("properties")?.optString("title").orEmpty()
        .ifBlank { CENTRAL_SPREADSHEET_NAME }
      val spreadsheetUrl = metaJson.optString(
        "spreadsheetUrl",
        "https://docs.google.com/spreadsheets/d/$spreadsheetId/edit"
      ).ifBlank { "https://docs.google.com/spreadsheets/d/$spreadsheetId/edit" }

      val sheetsArray = metaJson.optJSONArray("sheets")
      val firstSheetTitle = if (sheetsArray != null && sheetsArray.length() > 0) {
        sheetsArray.getJSONObject(0)
          .optJSONObject("properties")
          ?.optString("title")
          .orEmpty()
          .ifBlank { "Sheet1" }
      } else {
        "Sheet1"
      }

      val resolvedFolderId = knownFolderId?.takeIf { it.length >= 5 }
        ?: fetchSpreadsheetParentFolderId(accessToken, spreadsheetId)

      val headerResult = ensureSheetHeaders(accessToken, spreadsheetId, firstSheetTitle)
      if (headerResult.isFailure) {
        return@withContext Result.failure(
          headerResult.exceptionOrNull() ?: IllegalStateException("शीट हेडर्स तपासताना त्रुटी आली.")
        )
      }

      Result.success(
        LinkedSpreadsheetInfo(
          folderId = resolvedFolderId,
          spreadsheetId = spreadsheetId,
          spreadsheetName = title,
          spreadsheetUrl = spreadsheetUrl,
          firstSheetTitle = firstSheetTitle,
          headerInitialized = headerResult.getOrDefault(false)
        )
      )
    } catch (e: Exception) {
      Log.e(TAG, "connectExistingSpreadsheet failed", e)
      Result.failure(e)
    }
  }

  private fun fetchSpreadsheetParentFolderId(accessToken: String, spreadsheetId: String): String {
    return runCatching {
      val url = "$driveApiBase/files/$spreadsheetId?fields=parents&supportsAllDrives=true"
      val (code, body) = httpExecutor("GET", url, accessToken, null)
      if (code in 200..299) {
        val parents = JSONObject(body).optJSONArray("parents")
        if (parents != null && parents.length() > 0) {
          parents.optString(0).takeIf { it.length >= 5 }
        } else null
      } else null
    }.getOrNull() ?: "existing_sheet"
  }

  /**
   * Writes the exact 7-column English header row ONLY when rows 1..10 (A1:AZ10) are completely empty.
   * Existing headers, title rows, spacer columns, or registration data are NEVER overwritten.
   * Returns true if headers were freshly written, false if the sheet already had content.
   */
  suspend fun ensureSheetHeaders(
    accessToken: String,
    spreadsheetId: String,
    sheetTitle: String
  ): Result<Boolean> = withContext(Dispatchers.IO) {
    try {
      val headerReadRange = encodeRange(GoogleDriveSyncService.formatSheetRange(sheetTitle, "A1:AZ10"))
      val (readCode, readBody) = httpExecutor(
        "GET",
        "$sheetsApiBase/$spreadsheetId/values/$headerReadRange",
        accessToken,
        null
      )
      if (readCode !in 200..299) {
        return@withContext Result.failure(
          IllegalStateException(mapHttpError("शीट हेडर्स वाचताना त्रुटी", readCode, readBody))
        )
      }

      val existingValues = JSONObject(readBody).optJSONArray("values")
      val hasAnyContent = existingValues != null && (0 until existingValues.length()).any { rIdx ->
        val row = existingValues.optJSONArray(rIdx)
        row != null && (0 until row.length()).any { cIdx ->
          row.optString(cIdx, "").isNotBlank()
        }
      }

      if (hasAnyContent) {
        return@withContext Result.success(false)
      }

      val headerWriteRange = encodeRange(GoogleDriveSyncService.formatSheetRange(sheetTitle, "A1:G1"))
      val headerBody = JSONObject().apply {
        put("values", JSONArray().apply {
          put(JSONArray(GoogleDriveSyncService.SHEET_HEADERS))
        })
      }
      val (putCode, putBody) = httpExecutor(
        "PUT",
        "$sheetsApiBase/$spreadsheetId/values/$headerWriteRange?valueInputOption=USER_ENTERED",
        accessToken,
        headerBody.toString()
      )
      if (putCode !in 200..299) {
        return@withContext Result.failure(
          IllegalStateException(mapHttpError("शीट हेडर्स लिहिताना त्रुटी", putCode, putBody))
        )
      }

      Result.success(true)
    } catch (e: Exception) {
      Result.failure(e)
    }
  }

  suspend fun appendRegistrationRows(
    accessToken: String,
    spreadsheetId: String,
    registration: ParikramaRegistrationRecord,
    travellers: List<ParikramaTravellerRecord>,
    knownSheetTitle: String? = null
  ): Result<SheetAppendResult> = withContext(Dispatchers.IO) {
    try {
      require(spreadsheetId.isNotBlank()) { "Google Sheet ID उपलब्ध नाही." }
      if (travellers.isEmpty()) {
        return@withContext Result.success(SheetAppendResult(0, 0, knownSheetTitle.orEmpty()))
      }

      // 1. Dynamically resolve the real first tab title, sheetId, and row capacity
      var sheetTitle = knownSheetTitle?.takeIf { it.isNotBlank() } ?: ""
      var sheetId: Int? = null
      var currentRowCount = 1000

      val metaUrl = "$sheetsApiBase/$spreadsheetId?fields=sheets.properties(title,sheetId,gridProperties.rowCount)"
      val (metaCode, metaBody) = httpExecutor("GET", metaUrl, accessToken, null)
      if (metaCode in 200..299) {
        val sheetsArray = JSONObject(metaBody).optJSONArray("sheets")
        if (sheetsArray != null && sheetsArray.length() > 0) {
          val targetProps = (0 until sheetsArray.length())
            .mapNotNull { sheetsArray.optJSONObject(it)?.optJSONObject("properties") }
            .firstOrNull { props ->
              sheetTitle.isBlank() || props.optString("title") == sheetTitle
            } ?: sheetsArray.optJSONObject(0)?.optJSONObject("properties")
          if (targetProps != null) {
            if (sheetTitle.isBlank()) {
              sheetTitle = targetProps.optString("title").ifBlank { "Sheet1" }
            }
            if (targetProps.has("sheetId")) {
              sheetId = targetProps.optInt("sheetId")
            }
            val rc = targetProps.optJSONObject("gridProperties")?.optInt("rowCount", 0) ?: 0
            if (rc > 0) {
              currentRowCount = rc
            }
          }
        }
      } else if (sheetTitle.isBlank()) {
        return@withContext Result.failure(
          IllegalStateException(mapHttpError("शीट टॅब माहिती वाचताना त्रुटी", metaCode, metaBody))
        )
      }
      if (sheetTitle.isBlank()) sheetTitle = "Sheet1"

      // 2. Ensure column headers exist if the sheet is brand new/empty (never overwrites!)
      val headerCheck = ensureSheetHeaders(accessToken, spreadsheetId, sheetTitle)
      if (headerCheck.isFailure) {
        return@withContext Result.failure(
          headerCheck.exceptionOrNull() ?: IllegalStateException("शीट हेडर्स तपासताना त्रुटी आली.")
        )
      }

      // 3. Read rows 1..10 across A1:AZ10 to locate the REAL header row (supports spacer/merged columns & title rows)
      val headerReadRange = encodeRange(GoogleDriveSyncService.formatSheetRange(sheetTitle, "A1:AZ10"))
      val (hdrCode, hdrResp) = httpExecutor(
        "GET",
        "$sheetsApiBase/$spreadsheetId/values/$headerReadRange",
        accessToken,
        null
      )
      if (hdrCode !in 200..299) {
        return@withContext Result.failure(
          IllegalStateException(mapHttpError("शीट कॉलम हेडर्स वाचताना त्रुटी", hdrCode, hdrResp))
        )
      }

      val hdrRowsArray = JSONObject(hdrResp).optJSONArray("values")
      var headerRowIndex = 0
      var bestHeaders: List<String> = GoogleDriveSyncService.SHEET_HEADERS
      var bestMapping: List<SheetColumnField?> = GoogleDriveSyncService.resolveSheetColumnMapping(bestHeaders)
      var bestScore = -1

      if (hdrRowsArray != null) {
        for (rIdx in 0 until hdrRowsArray.length()) {
          val rowArr = hdrRowsArray.optJSONArray(rIdx) ?: continue
          val cells = (0 until rowArr.length()).map { rowArr.optString(it, "") }
          val mapping = GoogleDriveSyncService.resolveSheetColumnMapping(cells)
          val distinctMatches = mapping.filterNotNull().toSet().size
          if (distinctMatches > bestScore) {
            bestScore = distinctMatches
            headerRowIndex = rIdx
            bestHeaders = cells
            bestMapping = mapping
          }
        }
      }

      if (bestScore < 2) {
        return@withContext Result.failure(
          IllegalStateException(
            "Google Sheet मधील कॉलम हेडर्स (Registration ID, Date, Full Name, Mobile No., Address, Age, Medical Condition) अचूक ओळखता आले नाहीत. कृपया शीटमधील पहिली ओळ तपासा."
          )
        )
      }

      val lastMappedIdx = bestMapping.indexOfLast { it != null }
      val columnCount = (lastMappedIdx + 1).coerceAtLeast(1)
      val columnFields = bestMapping.take(columnCount)
      val lastColLetter = GoogleDriveSyncService.columnIndexToLetter(columnCount - 1)

      val regIdColIdx = columnFields.indexOf(SheetColumnField.REGISTRATION_ID)
      val travNumColIdx = columnFields.indexOf(SheetColumnField.TRAVELLER_NUMBER)
      val fullNameColIdx = columnFields.indexOf(SheetColumnField.FULL_NAME)
      val mobileColIdx = columnFields.indexOf(SheetColumnField.MOBILE_NUMBER)

      // 4. Read ALL existing rows across A:{lastColLetter} to find the exact next row & prevent duplicates
      val readRange = encodeRange(GoogleDriveSyncService.formatSheetRange(sheetTitle, "A:$lastColLetter"))
      val (readCode, readResponse) = httpExecutor(
        "GET",
        "$sheetsApiBase/$spreadsheetId/values/$readRange",
        accessToken,
        null
      )

      if (readCode !in 200..299) {
        return@withContext Result.failure(
          IllegalStateException(mapHttpError("विद्यमान शीट वाचताना त्रुटी", readCode, readResponse))
        )
      }

      val existingKeys = mutableSetOf<String>()
      val readJson = JSONObject(readResponse)
      val existingRows = readJson.optJSONArray("values")
      var lastNonEmptyRowZeroBased = headerRowIndex

      if (existingRows != null) {
        for (i in 0 until existingRows.length()) {
          val row = existingRows.optJSONArray(i) ?: continue
          val rowHasData = (0 until row.length()).any { cIdx ->
            row.optString(cIdx, "").trim().isNotEmpty()
          }
          if (rowHasData && i > lastNonEmptyRowZeroBased) {
            lastNonEmptyRowZeroBased = i
          }
          if (i > headerRowIndex && regIdColIdx >= 0) {
            val existingRegId = row.optString(regIdColIdx, "").trim().removePrefix("'")
            if (existingRegId.isEmpty()) continue
            if (travNumColIdx >= 0) {
              val existingTravNum = row.optString(travNumColIdx, "").trim().removePrefix("'")
              if (existingTravNum.isNotEmpty()) {
                existingKeys.add("$existingRegId#$existingTravNum")
              }
            } else {
              val existingName = if (fullNameColIdx >= 0) {
                row.optString(fullNameColIdx, "").trim().removePrefix("'").lowercase()
              } else ""
              val existingMob = if (mobileColIdx >= 0) {
                row.optString(mobileColIdx, "").filter { it.isDigit() }
              } else ""
              existingKeys.add("$existingRegId|$existingName|$existingMob")
            }
          }
        }
      }

      // 5. Build one separate row per traveller, strictly placing EVERY field at its exact header column index
      val rowsToWrite = JSONArray()
      var skipped = 0
      travellers.sortedBy { it.travellerNumber }.forEach { t ->
        val cleanNameForKey = GoogleDriveSyncService.sanitizeForSheetCell(t.fullName).removePrefix("'").lowercase()
        val cleanMobileForKey = t.mobileNumber.filter { it.isDigit() }
        val dedupeKey = if (travNumColIdx >= 0) {
          "${registration.registrationId}#${t.travellerNumber}"
        } else {
          "${registration.registrationId}|$cleanNameForKey|$cleanMobileForKey"
        }

        if (dedupeKey in existingKeys) {
          skipped += 1
        } else {
          val medSummary = formatMedicalDisplay(t.medicalCondition, t.medicalDetails)
          val dateText = t.registrationDateText.ifBlank { registration.registrationDateText }

          val rowArray = JSONArray()
          for (colIdx in 0 until columnCount) {
            val field = columnFields.getOrNull(colIdx)
            val cellValue: Any = when (field) {
              SheetColumnField.REGISTRATION_ID -> GoogleDriveSyncService.sanitizeForSheetCell(registration.registrationId)
              SheetColumnField.DATE -> GoogleDriveSyncService.sanitizeForSheetCell(dateText)
              SheetColumnField.TRAVELLER_NUMBER -> t.travellerNumber
              SheetColumnField.FULL_NAME -> GoogleDriveSyncService.sanitizeForSheetCell(t.fullName)
              SheetColumnField.MOBILE_NUMBER -> "'${t.mobileNumber.filter { it.isDigit() }}"
              SheetColumnField.ADDRESS -> GoogleDriveSyncService.sanitizeForSheetCell(t.address)
              SheetColumnField.AGE -> t.age
              SheetColumnField.AADHAAR_NUMBER -> "'${t.aadhaarNumber.filter { it.isDigit() }}"
              SheetColumnField.MEDICAL_CONDITION -> GoogleDriveSyncService.sanitizeForSheetCell(medSummary)
              SheetColumnField.TOTAL_TRAVELLERS -> registration.totalTravellers
              null -> ""
            }
            rowArray.put(cellValue)
          }
          rowsToWrite.put(rowArray)
        }
      }

      if (rowsToWrite.length() == 0) {
        return@withContext Result.success(
          SheetAppendResult(appendedRows = 0, skippedDuplicates = skipped, sheetTitle = sheetTitle)
        )
      }

      // 6. Compute EXACT 1-based row range anchored at Column A so Google Sheets NEVER shifts columns
      val nextRow1Based = lastNonEmptyRowZeroBased + 2
      val endRow1Based = nextRow1Based + rowsToWrite.length() - 1

      // Expand sheet rows only if needed before writing
      if (endRow1Based > currentRowCount && sheetId != null) {
        val rowsToAdd = (endRow1Based - currentRowCount).coerceAtLeast(100)
        val resizeBody = JSONObject().apply {
          put("requests", JSONArray().apply {
            put(JSONObject().apply {
              put("appendDimension", JSONObject().apply {
                put("sheetId", sheetId)
                put("dimension", "ROWS")
                put("length", rowsToAdd)
              })
            })
          })
        }
        val (resizeCode, resizeResp) = httpExecutor(
          "POST",
          "$sheetsApiBase/$spreadsheetId:batchUpdate",
          accessToken,
          resizeBody.toString()
        )
        if (resizeCode !in 200..299) {
          return@withContext Result.failure(
            IllegalStateException(mapHttpError("शीटमध्ये नवीन ओळी वाढवताना त्रुटी", resizeCode, resizeResp))
          )
        }
      }

      val writeRange = encodeRange(
        GoogleDriveSyncService.formatSheetRange(sheetTitle, "A$nextRow1Based:$lastColLetter$endRow1Based")
      )
      val writeBody = JSONObject().apply {
        put("range", GoogleDriveSyncService.formatSheetRange(sheetTitle, "A$nextRow1Based:$lastColLetter$endRow1Based"))
        put("majorDimension", "ROWS")
        put("values", rowsToWrite)
      }
      val (putCode, putResp) = httpExecutor(
        "PUT",
        "$sheetsApiBase/$spreadsheetId/values/$writeRange?valueInputOption=USER_ENTERED",
        accessToken,
        writeBody.toString()
      )

      if (putCode !in 200..299) {
        return@withContext Result.failure(
          IllegalStateException(mapHttpError("शीटमध्ये नोंद जोडताना त्रुटी", putCode, putResp))
        )
      }

      val reportedUpdatedRows = runCatching {
        JSONObject(putResp).optInt("updatedRows", rowsToWrite.length())
      }.getOrDefault(rowsToWrite.length())

      Result.success(
        SheetAppendResult(
          appendedRows = reportedUpdatedRows.coerceAtLeast(rowsToWrite.length()),
          skippedDuplicates = skipped,
          sheetTitle = sheetTitle
        )
      )
    } catch (e: Exception) {
      Log.e(TAG, "appendRegistrationRows failed", e)
      Result.failure(e)
    }
  }

  private fun encodeRange(a1Range: String): String {
    return URLEncoder.encode(a1Range, "UTF-8").replace("+", "%20")
  }

  private fun mapHttpError(prefix: String, code: Int, body: String): String {
    val apiMessage = runCatching {
      JSONObject(body).optJSONObject("error")?.optString("message").orEmpty()
    }.getOrDefault("")

    return when (code) {
      401 -> "$prefix (401): Google Sheets परवानगी कालबाह्य झाली आहे. कृपया पुन्हा जोडा."
      403 -> "$prefix (403): या शीटसाठी संपादन (Editor) परवानगी नाही किंवा Google Sheets API बंद आहे. $apiMessage".trim()
      404 -> "$prefix (404): दिलेली Google Sheet सापडली नाही. कृपया लिंक/ID पुन्हा तपासा."
      429 -> "$prefix (429): मर्यादा ओलांडली आहे. कृपया थोड्या वेळाने पुन्हा प्रयत्न करा."
      else -> "$prefix ($code): ${apiMessage.ifBlank { "सर्व्हर त्रुटी" }}"
    }
  }
}

enum class SheetColumnField {
  REGISTRATION_ID,
  DATE,
  TRAVELLER_NUMBER,
  FULL_NAME,
  MOBILE_NUMBER,
  ADDRESS,
  AGE,
  AADHAAR_NUMBER,
  MEDICAL_CONDITION,
  TOTAL_TRAVELLERS
}

object GoogleDriveSyncService {

  val SHEET_HEADERS = listOf(
    "Registration ID",
    "Date",
    "Full Name",
    "Mobile Number",
    "Address",
    "Age",
    "Medical Condition"
  )

  fun resolveSheetColumnMapping(headerRow: List<String>): List<SheetColumnField?> {
    val usedFields = mutableSetOf<SheetColumnField>()
    return headerRow.map { raw ->
      val key = raw
        .replace('\u00A0', ' ')
        .trim()
        .lowercase()
        .replace(Regex("[^a-z0-9]+"), " ")
        .trim()
      val matched: SheetColumnField? = when {
        key.isEmpty() -> null
        key == "registration id" || key == "reg id" || key == "registrationid" || key == "reg no" ||
          key == "registration no" || key == "id" ||
          (key.contains("registration") && (key.contains("id") || key.contains("no"))) -> SheetColumnField.REGISTRATION_ID
        key == "date" || key == "registration date" || key == "reg date" ||
          key == "registered date" || key.contains("date") -> SheetColumnField.DATE
        key == "traveller number" || key == "traveler number" || key == "traveller no" ||
          key == "traveler no" || key == "sr no" || key == "sr" ||
          key.contains("traveller num") || key.contains("traveler num") -> SheetColumnField.TRAVELLER_NUMBER
        key == "full name" || key == "fullname" || key == "name" ||
          key == "traveller name" || key == "traveler name" ||
          (key.contains("full") && key.contains("name")) -> SheetColumnField.FULL_NAME
        key == "mobile number" || key == "mobile no" || key == "mobile" || key == "mob no" ||
          key == "phone" || key == "phone number" || key == "phone no" || key == "contact" ||
          key == "contact number" || key == "contact no" ||
          key.contains("mobile") || key.contains("phone") -> SheetColumnField.MOBILE_NUMBER
        key == "address" || key == "full address" || key == "location" ||
          key.contains("address") -> SheetColumnField.ADDRESS
        key == "age" -> SheetColumnField.AGE
        key == "aadhaar number" || key == "aadhaar no" || key == "aadhaar" ||
          key == "aadhar number" || key == "aadhar no" || key == "aadhar" ||
          key.contains("aadhaar") || key.contains("aadhar") -> SheetColumnField.AADHAAR_NUMBER
        key == "medical condition" || key == "medical" || key == "medical details" ||
          key == "health" || key == "health condition" || key.contains("medical") ||
          key.contains("health") -> SheetColumnField.MEDICAL_CONDITION
        key == "total travellers" || key == "total travelers" ||
          key.contains("total traveller") || key.contains("total traveler") -> SheetColumnField.TOTAL_TRAVELLERS
        else -> null
      }
      if (matched != null && usedFields.add(matched)) matched else null
    }
  }

  fun columnIndexToLetter(zeroBasedIndex: Int): String {
    var index = zeroBasedIndex.coerceAtLeast(0)
    val sb = StringBuilder()
    while (index >= 0) {
      val rem = index % 26
      sb.append(('A' + rem))
      index = (index / 26) - 1
    }
    return sb.reverse().toString()
  }

  private val defaultClient = GoogleSheetsSyncClient()

  fun extractSpreadsheetId(rawInput: String): String {
    val trimmed = rawInput.trim()
    if (trimmed.isEmpty()) return ""
    val regex = Regex("""/spreadsheets/d/([a-zA-Z0-9_\-]+)""")
    val match = regex.find(trimmed)
    if (match != null) {
      return match.groupValues[1]
    }
    return trimmed.substringBefore("?").substringBefore("#").substringBefore("/").trim()
  }

  fun extractFolderId(rawInput: String): String {
    val trimmed = rawInput.trim()
    if (trimmed.isEmpty()) return ""
    val regex = Regex("""/folders/([a-zA-Z0-9_\-]+)""")
    val match = regex.find(trimmed)
    if (match != null) {
      return match.groupValues[1]
    }
    return trimmed.substringBefore("?").substringBefore("/").trim()
  }

  fun formatSheetRange(sheetTitle: String, cellRange: String): String {
    val escaped = sheetTitle.trim().ifBlank { "Sheet1" }.replace("'", "''")
    return "'$escaped'!$cellRange"
  }

  fun sanitizeForSheetCell(raw: String): String {
    val cleaned = raw.replace("\r", " ").replace("\n", " ").trim()
    if (cleaned.isEmpty()) return ""
    val first = cleaned[0]
    return if (first == '=' || first == '+' || first == '-' || first == '@') {
      "'$cleaned"
    } else {
      cleaned
    }
  }

  private fun escapeCsvCell(raw: String): String {
    val neutralized = sanitizeForSheetCell(raw)
    val escaped = neutralized.replace("\"", "\"\"")
    return "\"$escaped\""
  }

  fun buildCsvExport(
    entries: List<Pair<ParikramaRegistrationRecord, List<ParikramaTravellerRecord>>>
  ): String {
    val sb = StringBuilder()
    sb.appendLine(SHEET_HEADERS.joinToString(",") { escapeCsvCell(it) })
    entries.forEach { (reg, travellers) ->
      travellers.sortedBy { it.travellerNumber }.forEach { t ->
        val med = formatMedicalDisplay(t.medicalCondition, t.medicalDetails)
        val row = listOf(
          reg.registrationId,
          t.registrationDateText.ifBlank { reg.registrationDateText },
          t.fullName,
          t.mobileNumber,
          t.address,
          t.age.toString(),
          med
        )
        sb.appendLine(row.joinToString(",") { escapeCsvCell(it) })
      }
    }
    return sb.toString()
  }

  suspend fun requestDriveAuthorization(context: Context): DriveAuthOutcome {
    return try {
      val request = AuthorizationRequest.builder()
        .setRequestedScopes(listOf(Scope(DRIVE_FILE_SCOPE), Scope(SHEETS_SCOPE)))
        .build()

      val result = Identity.getAuthorizationClient(context)
        .authorize(request)
        .await()

      when {
        result.hasResolution() && result.pendingIntent != null -> {
          DriveAuthOutcome.NeedsResolution(result.pendingIntent!!)
        }
        !result.accessToken.isNullOrBlank() -> {
          DriveAuthOutcome.Authorized(result.accessToken!!)
        }
        else -> {
          DriveAuthOutcome.Failure("Google Sheets परवानगी टोकन मिळाले नाही. कृपया पुन्हा प्रयत्न करा.")
        }
      }
    } catch (e: Exception) {
      Log.e(TAG, "Drive authorization failed", e)
      DriveAuthOutcome.Failure(
        "Google Sheets जोडताना अडचण आली: ${e.localizedMessage ?: "अज्ञात त्रुटी"}"
      )
    }
  }

  suspend fun requestSilentDriveAuthorization(context: Context): String? {
    return when (val outcome = requestDriveAuthorization(context)) {
      is DriveAuthOutcome.Authorized -> outcome.accessToken
      else -> null
    }
  }

  suspend fun findExistingSpreadsheetByName(
    accessToken: String,
    targetName: String = CENTRAL_SPREADSHEET_NAME
  ): Result<LinkedSpreadsheetInfo> =
    defaultClient.findExistingSpreadsheetByName(accessToken, targetName)

  suspend fun connectExistingSpreadsheet(
    accessToken: String,
    spreadsheetInput: String
  ): Result<LinkedSpreadsheetInfo> =
    defaultClient.connectExistingSpreadsheet(accessToken, spreadsheetInput)

  suspend fun appendRegistrationRows(
    accessToken: String,
    spreadsheetId: String,
    registration: ParikramaRegistrationRecord,
    travellers: List<ParikramaTravellerRecord>,
    knownSheetTitle: String? = null
  ): Result<SheetAppendResult> =
    defaultClient.appendRegistrationRows(
      accessToken = accessToken,
      spreadsheetId = spreadsheetId,
      registration = registration,
      travellers = travellers,
      knownSheetTitle = knownSheetTitle
    )
}

private fun defaultHttpRequest(
  method: String,
  urlStr: String,
  accessToken: String,
  jsonBody: String?
): Pair<Int, String> {
  val connection = (URL(urlStr).openConnection() as HttpURLConnection).apply {
    requestMethod = method
    connectTimeout = 20_000
    readTimeout = 25_000
    setRequestProperty("Authorization", "Bearer $accessToken")
    setRequestProperty("Accept", "application/json")
    if (jsonBody != null) {
      doOutput = true
      setRequestProperty("Content-Type", "application/json; charset=UTF-8")
    }
  }

  try {
    if (jsonBody != null) {
      OutputStreamWriter(connection.outputStream, Charsets.UTF_8).use { writer ->
        writer.write(jsonBody)
        writer.flush()
      }
    }

    val statusCode = connection.responseCode
    val stream = if (statusCode in 200..299) {
      connection.inputStream
    } else {
      connection.errorStream
    }
    val responseText = if (stream != null) {
      BufferedReader(InputStreamReader(stream, Charsets.UTF_8)).use { it.readText() }
    } else {
      ""
    }
    return statusCode to responseText
  } finally {
    connection.disconnect()
  }
}

package com.example

import com.example.data.CENTRAL_SPREADSHEET_NAME
import com.example.data.GoogleDriveSyncService
import com.example.data.GoogleSheetsSyncClient
import com.example.data.MedicalConditionOption
import com.example.data.ParikramaRegistrationRecord
import com.example.data.ParikramaTravellerRecord
import com.example.data.formatSequentialRegistrationId
import com.example.data.resolveMedicalConditionCode
import kotlinx.coroutines.test.runTest
import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.net.URLDecoder

@RunWith(RobolectricTestRunner::class)
class GoogleSheetsSyncClientTest {

  private data class RecordedCall(
    val method: String,
    val url: String,
    val body: String?
  )

  private val validSheetId = "1AbCdEfGhIjKlMnOpQrStUvWxYz0123456789"

  @Test
  fun formatSequentialRegistrationId_generatesFiveCharByPrefixedIds() {
    assertEquals("BY001", formatSequentialRegistrationId(1L))
    assertEquals("BY002", formatSequentialRegistrationId(2L))
    assertEquals("BY003", formatSequentialRegistrationId(3L))
    assertEquals("BY004", formatSequentialRegistrationId(4L))
    assertEquals("BY010", formatSequentialRegistrationId(10L))
    assertEquals("BY999", formatSequentialRegistrationId(999L))
  }

  @Test
  fun resolveMedicalConditionCode_mapsNoneAndFreeTextCorrectly() {
    assertEquals(MedicalConditionOption.NONE.code, resolveMedicalConditionCode("काही नाही"))
    assertEquals(MedicalConditionOption.NONE.code, resolveMedicalConditionCode("None"))
    assertEquals(MedicalConditionOption.OTHER.code, resolveMedicalConditionCode("BP आहे, रोज गोळी"))
  }

  @Test
  fun extractSpreadsheetId_handlesUrlsAndRawIds() {
    assertEquals(
      validSheetId,
      GoogleDriveSyncService.extractSpreadsheetId("https://docs.google.com/spreadsheets/d/$validSheetId/edit#gid=0")
    )
    assertEquals(
      validSheetId,
      GoogleDriveSyncService.extractSpreadsheetId("https://docs.google.com/spreadsheets/d/$validSheetId/edit?usp=sharing")
    )
    assertEquals(
      validSheetId,
      GoogleDriveSyncService.extractSpreadsheetId("https://docs.google.com/spreadsheets/d/$validSheetId")
    )
    assertEquals(
      validSheetId,
      GoogleDriveSyncService.extractSpreadsheetId("  $validSheetId  ")
    )
  }

  @Test
  fun findExistingSpreadsheet_linksWithoutCreatingNewSheetAndInitializesSevenEnglishHeaders() = runTest {
    val calls = mutableListOf<RecordedCall>()
    val client = GoogleSheetsSyncClient(
      driveApiBase = "https://mock.drive/v3",
      sheetsApiBase = "https://mock.sheets/v4/spreadsheets",
      httpExecutor = { method, url, _, body ->
        calls.add(RecordedCall(method, url, body))
        when {
          method == "GET" && url.startsWith("https://mock.drive/v3/files?q=") -> {
            200 to JSONObject().put(
              "files",
              JSONArray().put(
                JSONObject()
                  .put("id", validSheetId)
                  .put("name", CENTRAL_SPREADSHEET_NAME)
                  .put("webViewLink", "https://docs.google.com/spreadsheets/d/$validSheetId/edit")
                  .put("parents", JSONArray().put("folder_123456"))
              )
            ).toString()
          }
          method == "GET" && url.contains("fields=properties.title") -> {
            200 to JSONObject()
              .put("properties", JSONObject().put("title", CENTRAL_SPREADSHEET_NAME))
              .put("spreadsheetUrl", "https://docs.google.com/spreadsheets/d/$validSheetId/edit")
              .put(
                "sheets",
                JSONArray().put(
                  JSONObject().put("properties", JSONObject().put("title", "Parikrama Data").put("sheetId", 0))
                )
              ).toString()
          }
          method == "GET" && url.contains("/values/") -> {
            200 to JSONObject().put("range", "'Parikrama Data'!A1:AZ10").toString()
          }
          method == "PUT" && url.contains("/values/") -> {
            200 to JSONObject().put("updatedRows", 1).toString()
          }
          else -> 404 to "{}"
        }
      }
    )

    val result = client.findExistingSpreadsheetByName("fake-test-token", CENTRAL_SPREADSHEET_NAME)
    assertTrue(result.isSuccess)
    val info = result.getOrThrow()
    assertEquals(validSheetId, info.spreadsheetId)
    assertEquals("Parikrama Data", info.firstSheetTitle)
    assertTrue(info.headerInitialized)
    assertTrue(calls.none { it.method == "POST" && it.url.contains("/drive/") })

    val putCall = calls.first { it.method == "PUT" }
    val writtenRow = JSONObject(putCall.body!!).getJSONArray("values").getJSONArray(0)
    val headers = (0 until writtenRow.length()).map { writtenRow.getString(it) }
    assertEquals(
      listOf(
        "Registration ID",
        "Date",
        "Full Name",
        "Mobile Number",
        "Address",
        "Age",
        "Medical Condition"
      ),
      headers
    )
  }

  @Test
  fun connectExistingSpreadsheet_neverOverwritesExistingHeaders() = runTest {
    val calls = mutableListOf<RecordedCall>()
    val client = GoogleSheetsSyncClient(
      driveApiBase = "https://mock.drive/v3",
      sheetsApiBase = "https://mock.sheets/v4/spreadsheets",
      httpExecutor = { method, url, _, body ->
        calls.add(RecordedCall(method, url, body))
        when {
          method == "GET" && url.contains("fields=properties.title") -> {
            200 to JSONObject()
              .put("properties", JSONObject().put("title", CENTRAL_SPREADSHEET_NAME))
              .put("spreadsheetUrl", "https://docs.google.com/spreadsheets/d/$validSheetId/edit")
              .put(
                "sheets",
                JSONArray().put(
                  JSONObject().put("properties", JSONObject().put("title", "Sheet1").put("sheetId", 0))
                )
              ).toString()
          }
          method == "GET" && url.contains("fields=parents") -> {
            403 to """{"error":{"message":"file not created by app"}}"""
          }
          method == "GET" && url.contains("/values/") -> {
            200 to JSONObject().put(
              "values",
              JSONArray().put(JSONArray(GoogleDriveSyncService.SHEET_HEADERS))
            ).toString()
          }
          else -> 500 to "{}"
        }
      }
    )

    val result = client.connectExistingSpreadsheet(
      accessToken = "fake-test-token",
      spreadsheetInput = "https://docs.google.com/spreadsheets/d/$validSheetId/edit#gid=0"
    )
    assertTrue(result.isSuccess)
    assertFalse(result.getOrThrow().headerInitialized)
    assertTrue(calls.none { it.method == "PUT" })
  }

  @Test
  fun appendRegistrationRows_handlesExactSpacedRealSheetHeadersWithoutColumnShift() = runTest {
    // Exact header layout from user's uploaded BHARGAV DARSHAN 2027 CSV:
    // A=REGISTRATION ID, D=DATE, F=FULL NAME, H=MOBILE NO., J=ADDRESS, N=AGE, P=AADHAR, R=MEDICAL CONDITION
    val realHeaders = mutableListOf(
      "    REGISTRATION ID", "", "", "    DATE", "", "  FULL NAME", "", "MOBILE NO.", "",
      "   ADDRESS", "", "", "", "AGE", "", "AADHAR", "", "MEDICAL CONDITION"
    )
    val sheetRows = mutableListOf(
      mutableListOf("BHARGAV DARSHAN 2027"), // Title row above headers
      realHeaders,
      mutableListOf(
        "BY001", "", "", "19-12-2026 10:00", "", "Prior Devotee", "", "'9876543210", "",
        "Ahilyanagar", "", "", "", "50", "", "'111122223333", "", "काही नाही"
      )
    )
    val putUrls = mutableListOf<String>()
    val postAppendUrls = mutableListOf<String>()

    val client = GoogleSheetsSyncClient(
      driveApiBase = "https://mock.drive/v3",
      sheetsApiBase = "https://mock.sheets/v4/spreadsheets",
      httpExecutor = { method, url, _, body ->
        val decoded = URLDecoder.decode(url, "UTF-8")
        when {
          method == "GET" && url.contains("fields=sheets.properties") -> {
            200 to JSONObject().put(
              "sheets",
              JSONArray().put(
                JSONObject().put(
                  "properties",
                  JSONObject()
                    .put("title", "Sheet1")
                    .put("sheetId", 0)
                    .put("gridProperties", JSONObject().put("rowCount", 1000))
                )
              )
            ).toString()
          }
          method == "GET" && decoded.contains("!A1:AZ10") -> {
            val top = JSONArray()
            sheetRows.take(10).forEach { r -> top.put(JSONArray(r)) }
            200 to JSONObject().put("values", top).toString()
          }
          method == "GET" && decoded.contains("!A:R") -> {
            val all = JSONArray()
            sheetRows.forEach { r -> all.put(JSONArray(r)) }
            200 to JSONObject().put("values", all).toString()
          }
          method == "POST" && url.contains(":append") -> {
            postAppendUrls.add(url)
            500 to "should never use :append"
          }
          method == "PUT" && url.contains("/values/") -> {
            putUrls.add(decoded)
            val values = JSONObject(body!!).getJSONArray("values")
            for (i in 0 until values.length()) {
              val arr = values.getJSONArray(i)
              sheetRows.add((0 until arr.length()).map { arr.optString(it) }.toMutableList())
            }
            200 to JSONObject().put("updatedRows", values.length()).toString()
          }
          else -> 404 to "{}"
        }
      }
    )

    val reg = ParikramaRegistrationRecord(
      registrationId = "BY002",
      userId = "user_1",
      primaryName = "राजेश कुलकर्णी",
      primaryMobile = "9822012345",
      totalTravellers = 1L,
      registrationDateText = "20-12-2026 09:20"
    )
    val travellers = listOf(
      ParikramaTravellerRecord(
        registrationId = "BY002",
        userId = "user_1",
        travellerNumber = 1L,
        fullName = "राजेश कुलकर्णी",
        mobileNumber = "9822012345",
        address = "दिल्ली गेट, अहिल्यानगर",
        age = 46L,
        aadhaarNumber = "123456789012",
        medicalCondition = MedicalConditionOption.OTHER.code,
        medicalDetails = "BP आहे, रोज गोळी घेतो",
        totalTravellers = 1L,
        registrationDateText = "20-12-2026 09:20"
      )
    )

    val firstRun = client.appendRegistrationRows("fake-token", validSheetId, reg, travellers)
    assertTrue(firstRun.isSuccess)
    assertEquals(1, firstRun.getOrThrow().appendedRows)
    assertTrue("Must NEVER use values:append table guessing", postAppendUrls.isEmpty())
    assertTrue(putUrls.single().contains("'Sheet1'!A4:R4"))

    val written = sheetRows[3]
    assertEquals(18, written.size)
    assertEquals("BY002", written[0])                        // A: REGISTRATION ID
    assertEquals("", written[1])                             // B: blank spacer
    assertEquals("", written[2])                             // C: blank spacer
    assertEquals("20-12-2026 09:20", written[3])             // D: DATE
    assertEquals("", written[4])                             // E: blank spacer
    assertEquals("राजेश कुलकर्णी", written[5])               // F: FULL NAME
    assertEquals("", written[6])                             // G: blank spacer
    assertEquals("'9822012345", written[7])                  // H: MOBILE NO.
    assertEquals("", written[8])                             // I: blank spacer
    assertEquals("दिल्ली गेट, अहिल्यानगर", written[9])        // J: ADDRESS
    assertEquals("", written[10])                            // K: blank spacer
    assertEquals("", written[11])                            // L: blank spacer
    assertEquals("", written[12])                            // M: blank spacer
    assertEquals("46", written[13])                          // N: AGE
    assertEquals("", written[14])                            // O: blank spacer
    assertEquals("'123456789012", written[15])               // P: AADHAR
    assertEquals("", written[16])                            // Q: blank spacer
    assertEquals("BP आहे, रोज गोळी घेतो", written[17])       // R: MEDICAL CONDITION

    // Duplicate prevention on retry
    val secondRun = client.appendRegistrationRows("fake-token", validSheetId, reg, travellers)
    assertTrue(secondRun.isSuccess)
    assertEquals(0, secondRun.getOrThrow().appendedRows)
    assertEquals(1, secondRun.getOrThrow().skippedDuplicates)
  }

  @Test
  fun appendRegistrationRows_mapsCompactSevenColumnsStrictlyAndPreventsDuplicates() = runTest {
    val sheetRows = mutableListOf(
      mutableListOf(
        "registration ID",
        "date",
        "full name",
        "Mobile number",
        "address",
        "age",
        "medical condition"
      ),
      mutableListOf(
        "BY001", "19-12-2026 10:00", "Prior Devotee", "'9876543210",
        "Ahilyanagar", "50", "काही नाही"
      )
    )
    val putUrls = mutableListOf<String>()

    val client = GoogleSheetsSyncClient(
      driveApiBase = "https://mock.drive/v3",
      sheetsApiBase = "https://mock.sheets/v4/spreadsheets",
      httpExecutor = { method, url, _, body ->
        val decoded = URLDecoder.decode(url, "UTF-8")
        when {
          method == "GET" && url.contains("fields=sheets.properties") -> {
            200 to JSONObject().put(
              "sheets",
              JSONArray().put(JSONObject().put("properties", JSONObject().put("title", "BHARGAV 2027").put("sheetId", 0)))
            ).toString()
          }
          method == "GET" && decoded.contains("!A1:AZ10") -> {
            200 to JSONObject().put("values", JSONArray().put(JSONArray(sheetRows.first()))).toString()
          }
          method == "GET" && decoded.contains("!A:G") -> {
            val all = JSONArray()
            sheetRows.forEach { r -> all.put(JSONArray(r)) }
            200 to JSONObject().put("values", all).toString()
          }
          method == "PUT" && url.contains("/values/") -> {
            putUrls.add(decoded)
            val values = JSONObject(body!!).getJSONArray("values")
            for (i in 0 until values.length()) {
              val arr = values.getJSONArray(i)
              sheetRows.add((0 until arr.length()).map { arr.optString(it) }.toMutableList())
            }
            200 to JSONObject().put("updatedRows", values.length()).toString()
          }
          else -> 404 to "{}"
        }
      }
    )

    val reg = ParikramaRegistrationRecord("BY002", "u1", "राजेश कुलकर्णी", "9822012345", 2L, "20-12-2026 09:20")
    val travellers = listOf(
      ParikramaTravellerRecord(
        registrationId = "BY002", userId = "u1", travellerNumber = 1L,
        fullName = "=राजेश कुलकर्णी", mobileNumber = "9822012345", address = "दिल्ली गेट, अहिल्यानगर",
        age = 46L, aadhaarNumber = "123456789012",
        medicalCondition = MedicalConditionOption.OTHER.code, medicalDetails = "BP आहे",
        totalTravellers = 2L, registrationDateText = "20-12-2026 09:20"
      ),
      ParikramaTravellerRecord(
        registrationId = "BY002", userId = "u1", travellerNumber = 2L,
        fullName = "सुनीता कुलकर्णी", mobileNumber = "9822012346", address = "दिल्ली गेट, अहिल्यानगर",
        age = 42L, aadhaarNumber = "234567890123",
        medicalCondition = MedicalConditionOption.NONE.code, medicalDetails = "काही नाही",
        totalTravellers = 2L, registrationDateText = "20-12-2026 09:20"
      )
    )

    val firstRun = client.appendRegistrationRows("fake-token", validSheetId, reg, travellers)
    assertTrue(firstRun.isSuccess)
    assertEquals(2, firstRun.getOrThrow().appendedRows)
    assertTrue(putUrls.single().contains("'BHARGAV 2027'!A3:G4"))

    assertEquals("BY002", sheetRows[2][0])
    assertEquals("20-12-2026 09:20", sheetRows[2][1])
    assertEquals("'=राजेश कुलकर्णी", sheetRows[2][2])
    assertEquals("'9822012345", sheetRows[2][3])
    assertEquals("दिल्ली गेट, अहिल्यानगर", sheetRows[2][4])
    assertEquals("46", sheetRows[2][5])
    assertEquals("BP आहे", sheetRows[2][6])

    val secondRun = client.appendRegistrationRows("fake-token", validSheetId, reg, travellers)
    assertTrue(secondRun.isSuccess)
    assertEquals(0, secondRun.getOrThrow().appendedRows)
    assertEquals(2, secondRun.getOrThrow().skippedDuplicates)
  }

  @Test
  fun connectExistingSpreadsheet_maps403PermissionErrorClearly() = runTest {
    val client = GoogleSheetsSyncClient(
      driveApiBase = "https://mock.drive/v3",
      sheetsApiBase = "https://mock.sheets/v4/spreadsheets",
      httpExecutor = { _, _, _, _ ->
        403 to """{"error":{"message":"The caller does not have permission"}}"""
      }
    )

    val result = client.connectExistingSpreadsheet("fake-token", validSheetId)
    assertTrue(result.isFailure)
    val msg = result.exceptionOrNull()?.message.orEmpty()
    assertTrue(msg.contains("403"))
    assertTrue(msg.contains("परवानगी"))
  }
}

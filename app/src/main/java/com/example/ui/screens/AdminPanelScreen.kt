package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.DriveConfigRecord
import com.example.data.DriveSyncStatus
import com.example.data.MedicalConditionOption
import com.example.data.ParikramaData
import com.example.data.ParikramaRegistrationRecord
import com.example.data.ParikramaTravellerRecord
import com.example.data.ParshuramSevakRecord
import com.example.data.maskAadhaarForDisplay
import com.example.ui.state.AdminDashboardState
import com.example.ui.theme.PratishthanThemeTokens

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminPanelScreen(
  adminState: AdminDashboardState,
  driveConfig: DriveConfigRecord?,
  isDriveConnected: Boolean,
  currentUserId: String,
  onSearchChanged: (String) -> Unit,
  onSelectRegistration: (ParikramaRegistrationRecord?) -> Unit,
  onConnectDriveClicked: () -> Unit,
  onFindExistingSheetClicked: () -> Unit,
  onConnectExistingSheetByUrlClicked: (String) -> Unit,
  onSyncPendingClicked: () -> Unit,
  onExportCsvClicked: () -> Unit,
  onAddAdmin: (uid: String, email: String, name: String) -> Unit,
  onRemoveAdmin: (uid: String) -> Unit,
  onBack: () -> Unit
) {
  BackHandler(onBack = onBack)

  val colors = PratishthanThemeTokens.colors
  val context = LocalContext.current
  var selectedTabIndex by rememberSaveable { mutableIntStateOf(0) }

  Column(
    modifier = Modifier
      .fillMaxSize()
      .background(colors.creamBackground)
  ) {
    // Top Header
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .background(
          Brush.verticalGradient(
            colors = listOf(colors.saffronTint.copy(alpha = 0.92f), colors.creamBackground)
          )
        )
        .statusBarsPadding()
        .padding(horizontal = 8.dp, vertical = 10.dp)
    ) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .widthIn(max = 720.dp)
          .align(Alignment.Center),
        verticalAlignment = Alignment.CenterVertically
      ) {
        IconButton(
          onClick = onBack,
          modifier = Modifier.testTag("admin_back_button")
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
            contentDescription = "मागे जा",
            tint = colors.maroonHeading
          )
        }
        Icon(
          imageVector = Icons.Filled.AdminPanelSettings,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.primary,
          modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = "प्रशासन पॅनेल (Admin)",
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
            color = colors.maroonHeading
          )
          Text(
            text = "नोंदण्या, सेवक व Google Drive सिंक व्यवस्थापन",
            style = MaterialTheme.typography.bodySmall,
            color = colors.mutedBrown
          )
        }
      }
    }

    if (adminState.isCheckingAdmin) {
      Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
      }
      return@Column
    }

    if (!adminState.isAdmin) {
      Box(
        modifier = Modifier
          .fillMaxSize()
          .padding(24.dp),
        contentAlignment = Alignment.Center
      ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
          Icon(
            imageVector = Icons.Filled.Lock,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.error,
            modifier = Modifier.size(48.dp)
          )
          Spacer(modifier = Modifier.height(12.dp))
          Text(
            text = "हे पॅनेल फक्त अधिकृत प्रशासकांसाठी राखीव आहे.",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = colors.maroonHeading,
            textAlign = TextAlign.Center
          )
          Spacer(modifier = Modifier.height(6.dp))
          Text(
            text = "तुमचा User UID: $currentUserId",
            style = MaterialTheme.typography.bodySmall,
            color = colors.mutedBrown,
            textAlign = TextAlign.Center
          )
        }
      }
      return@Column
    }

    val tabTitles = listOf("परिक्रमा", "सेवक", "Google Drive")
    TabRow(
      selectedTabIndex = selectedTabIndex,
      containerColor = colors.whiteCard,
      contentColor = MaterialTheme.colorScheme.primary
    ) {
      tabTitles.forEachIndexed { idx, title ->
        Tab(
          selected = selectedTabIndex == idx,
          onClick = { selectedTabIndex = idx },
          modifier = Modifier.testTag("admin_tab_$idx"),
          text = {
            Text(
              text = title,
              style = MaterialTheme.typography.labelLarge.copy(
                fontWeight = if (selectedTabIndex == idx) FontWeight.Bold else FontWeight.Medium
              )
            )
          }
        )
      }
    }

    when (selectedTabIndex) {
      0 -> AdminParikramaTab(
        adminState = adminState,
        onSearchChanged = onSearchChanged,
        onSelectRegistration = onSelectRegistration
      )
      1 -> AdminSevakTab(sevaks = adminState.allSevaks)
      2 -> AdminDriveAndRolesTab(
        adminState = adminState,
        driveConfig = driveConfig,
        isDriveConnected = isDriveConnected,
        currentUserId = currentUserId,
        context = context,
        onConnectDriveClicked = onConnectDriveClicked,
        onFindExistingSheetClicked = onFindExistingSheetClicked,
        onConnectExistingSheetByUrlClicked = onConnectExistingSheetByUrlClicked,
        onSyncPendingClicked = onSyncPendingClicked,
        onExportCsvClicked = onExportCsvClicked,
        onAddAdmin = onAddAdmin,
        onRemoveAdmin = onRemoveAdmin
      )
    }
  }

  // Detail Bottom Sheet showing all individual travellers (with Aadhaar & medical details)
  val selectedReg = adminState.selectedRegistration
  if (selectedReg != null) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
      onDismissRequest = { onSelectRegistration(null) },
      sheetState = sheetState,
      containerColor = colors.creamBackground,
      shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
      AdminTravellerDetailSheet(
        registration = selectedReg,
        travellers = adminState.selectedTravellers,
        isLoading = adminState.isLoadingTravellers,
        onClose = { onSelectRegistration(null) }
      )
    }
  }
}

@Composable
private fun AdminParikramaTab(
  adminState: AdminDashboardState,
  onSearchChanged: (String) -> Unit,
  onSelectRegistration: (ParikramaRegistrationRecord) -> Unit
) {
  val colors = PratishthanThemeTokens.colors
  val totalTravellers = adminState.allRegistrations.sumOf { it.totalTravellers }
  val pendingCount = adminState.allRegistrations.count {
    it.driveSyncStatus != DriveSyncStatus.SYNCED.code
  }
  val query = adminState.searchQuery.trim()
  val filtered = if (query.isEmpty()) {
    adminState.allRegistrations
  } else {
    adminState.allRegistrations.filter {
      it.registrationId.contains(query, ignoreCase = true) ||
        it.primaryName.contains(query, ignoreCase = true) ||
        it.primaryMobile.contains(query)
    }
  }

  LazyColumn(
    modifier = Modifier
      .fillMaxSize()
      .navigationBarsPadding(),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp)
  ) {
    item {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        AdminStatPill(
          label = "नोंदण्या",
          value = ParikramaData.toDevanagariDigits(adminState.allRegistrations.size),
          modifier = Modifier.weight(1f)
        )
        AdminStatPill(
          label = "एकूण प्रवासी",
          value = ParikramaData.toDevanagariDigits(totalTravellers.toInt()),
          modifier = Modifier.weight(1f)
        )
        AdminStatPill(
          label = "सिंक बाकी",
          value = ParikramaData.toDevanagariDigits(pendingCount),
          highlight = pendingCount > 0,
          modifier = Modifier.weight(1f)
        )
      }
    }

    item {
      OutlinedTextField(
        value = adminState.searchQuery,
        onValueChange = onSearchChanged,
        label = { Text("Registration ID किंवा नाव शोधा") },
        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
        singleLine = true,
        shape = RoundedCornerShape(18.dp),
        colors = OutlinedTextFieldDefaults.colors(
          focusedBorderColor = MaterialTheme.colorScheme.primary,
          unfocusedBorderColor = colors.goldenBorder,
          focusedContainerColor = colors.whiteCard,
          unfocusedContainerColor = colors.whiteCard
        ),
        modifier = Modifier
          .fillMaxWidth()
          .testTag("admin_search_input")
      )
    }

    if (filtered.isEmpty()) {
      item {
        Text(
          text = if (query.isEmpty()) "अजून कोणतीही परिक्रमा नोंदणी नाही." else "शोधलेला तपशील सापडला नाही.",
          style = MaterialTheme.typography.bodyMedium,
          color = colors.mutedBrown,
          modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 24.dp),
          textAlign = TextAlign.Center
        )
      }
    } else {
      items(items = filtered, key = { it.registrationId }) { reg ->
        val syncStatus = DriveSyncStatus.fromCode(reg.driveSyncStatus)
        Surface(
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable { onSelectRegistration(reg) }
            .testTag("admin_reg_item_${reg.registrationId}"),
          shape = RoundedCornerShape(18.dp),
          color = colors.whiteCard,
          border = BorderStroke(1.dp, colors.goldenBorder)
        ) {
          Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Text(
                text = reg.registrationId,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.primary
              )
              Surface(
                shape = RoundedCornerShape(50),
                color = when (syncStatus) {
                  DriveSyncStatus.SYNCED -> colors.successTint
                  DriveSyncStatus.FAILED -> MaterialTheme.colorScheme.errorContainer
                  else -> colors.saffronTint
                }
              ) {
                Text(
                  text = syncStatus.labelMarathi,
                  style = MaterialTheme.typography.labelSmall,
                  color = when (syncStatus) {
                    DriveSyncStatus.SYNCED -> colors.success
                    DriveSyncStatus.FAILED -> MaterialTheme.colorScheme.error
                    else -> colors.maroonHeading
                  },
                  modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
              }
            }
            Text(
              text = "${reg.primaryName} • ${reg.primaryMobile}",
              style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
              color = colors.maroonHeading
            )
            Text(
              text = "एकूण प्रवासी: ${ParikramaData.toDevanagariDigits(reg.totalTravellers.toInt())} • ${reg.registrationDateText}",
              style = MaterialTheme.typography.bodySmall,
              color = colors.mutedBrown
            )
          }
        }
      }
    }
  }
}

@Composable
private fun AdminSevakTab(sevaks: List<ParshuramSevakRecord>) {
  val colors = PratishthanThemeTokens.colors
  LazyColumn(
    modifier = Modifier
      .fillMaxSize()
      .navigationBarsPadding(),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp)
  ) {
    item {
      AdminStatPill(
        label = "एकूण परशुराम सेवक",
        value = ParikramaData.toDevanagariDigits(sevaks.size),
        modifier = Modifier.fillMaxWidth()
      )
    }

    if (sevaks.isEmpty()) {
      item {
        Text(
          text = "अजून कोणतीही परशुराम सेवक नोंदणी नाही.",
          style = MaterialTheme.typography.bodyMedium,
          color = colors.mutedBrown,
          modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 24.dp),
          textAlign = TextAlign.Center
        )
      }
    } else {
      items(items = sevaks, key = { it.sevakId }) { sevak ->
        Surface(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(18.dp),
          color = colors.whiteCard,
          border = BorderStroke(1.dp, colors.goldenBorder)
        ) {
          Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
          ) {
            Text(
              text = sevak.fullName,
              style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
              color = colors.maroonHeading
            )
            Text(
              text = "${sevak.mobileNumber}${sevak.email?.let { " • $it" }.orEmpty()}",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.primary
            )
            Text(
              text = "${sevak.address}, ${sevak.city}, जि. ${sevak.district}",
              style = MaterialTheme.typography.bodySmall,
              color = colors.warmBrownBody
            )
            Text(
              text = "योगदान: ${sevak.contributionAreas.joinToString(", ")}",
              style = MaterialTheme.typography.labelSmall,
              color = colors.mutedBrown
            )
            if (!sevak.otherContributionNote.isNullOrBlank()) {
              Text(
                text = "टीप: ${sevak.otherContributionNote}",
                style = MaterialTheme.typography.labelSmall,
                color = colors.mutedBrown
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun AdminDriveAndRolesTab(
  adminState: AdminDashboardState,
  driveConfig: DriveConfigRecord?,
  isDriveConnected: Boolean,
  currentUserId: String,
  context: Context,
  onConnectDriveClicked: () -> Unit,
  onFindExistingSheetClicked: () -> Unit,
  onConnectExistingSheetByUrlClicked: (String) -> Unit,
  onSyncPendingClicked: () -> Unit,
  onExportCsvClicked: () -> Unit,
  onAddAdmin: (uid: String, email: String, name: String) -> Unit,
  onRemoveAdmin: (uid: String) -> Unit
) {
  val colors = PratishthanThemeTokens.colors
  var sheetInput by rememberSaveable { mutableStateOf(driveConfig?.spreadsheetUrl.orEmpty()) }
  var newAdminUid by rememberSaveable { mutableStateOf("") }
  var newAdminEmail by rememberSaveable { mutableStateOf("") }
  var newAdminName by rememberSaveable { mutableStateOf("") }

  LazyColumn(
    modifier = Modifier
      .fillMaxSize()
      .navigationBarsPadding(),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp)
  ) {
    // 1. OAuth Connection Card
    item {
      Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = colors.whiteCard,
        border = BorderStroke(1.dp, colors.goldenBorder)
      ) {
        Column(
          modifier = Modifier.padding(16.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
              imageVector = if (isDriveConnected) Icons.Filled.CloudDone else Icons.Filled.CloudUpload,
              contentDescription = null,
              tint = if (isDriveConnected) colors.success else MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = if (isDriveConnected) "Google Sheets जोडलेले आहे" else "Google Sheets जोडा",
              style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
              color = colors.maroonHeading
            )
          }

          Text(
            text = "सुरक्षित OAuth द्वारे आपल्या विद्यमान '${com.example.data.CENTRAL_SPREADSHEET_NAME}' Google Sheet मध्ये सर्व नोंदण्या थेट जोडण्यासाठी परवानगी द्या. कोणतीही नवीन शीट तयार केली जाणार नाही.",
            style = MaterialTheme.typography.bodySmall,
            color = colors.warmBrownBody
          )

          Button(
            onClick = onConnectDriveClicked,
            modifier = Modifier
              .fillMaxWidth()
              .height(48.dp)
              .testTag("admin_connect_drive_button"),
            shape = RoundedCornerShape(24.dp),
            colors = ButtonDefaults.buttonColors(
              containerColor = if (isDriveConnected) colors.success else MaterialTheme.colorScheme.primary,
              contentColor = Color.White
            )
          ) {
            Text(
              text = if (isDriveConnected) "पुन्हा अधिकृत करा (Sheets Connected)" else "Google Sheets परवानगी द्या",
              style = MaterialTheme.typography.labelLarge
            )
          }
        }
      }
    }

    // 2. Link Existing "BHARGAV DARSHAN 2027" Spreadsheet (Never creates a new sheet)
    item {
      Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = colors.whiteCard,
        border = BorderStroke(1.dp, colors.goldenBorder)
      ) {
        Column(
          modifier = Modifier.padding(16.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
          Text(
            text = "विद्यमान '${com.example.data.CENTRAL_SPREADSHEET_NAME}' शीट जोडा",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = colors.maroonHeading
          )

          Text(
            text = "ही प्रणाली नवीन स्प्रेडशीट तयार करत नाही. खालीलपैकी कोणत्याही एका पद्धतीने तुमची विद्यमान शीट जोडा — सर्व ७ कॉलम्स आपोआप जुळवले जातील आणि जुना डेटा कधीही ओव्हरराईट होणार नाही.",
            style = MaterialTheme.typography.bodySmall,
            color = colors.warmBrownBody
          )

          OutlinedButton(
            onClick = onFindExistingSheetClicked,
            enabled = isDriveConnected && !adminState.isCreatingSheet,
            modifier = Modifier
              .fillMaxWidth()
              .height(48.dp)
              .testTag("admin_find_existing_sheet_button"),
            shape = RoundedCornerShape(24.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary)
          ) {
            Icon(Icons.Filled.Search, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("'${com.example.data.CENTRAL_SPREADSHEET_NAME}' शोधा व जोडा")
          }

          OutlinedTextField(
            value = sheetInput,
            onValueChange = { sheetInput = it },
            label = { Text("विद्यमान Google Sheet लिंक किंवा Spreadsheet ID") },
            placeholder = { Text("https://docs.google.com/spreadsheets/d/...") },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
              .fillMaxWidth()
              .testTag("admin_existing_sheet_input")
          )

          Button(
            onClick = { onConnectExistingSheetByUrlClicked(sheetInput) },
            enabled = isDriveConnected && !adminState.isCreatingSheet && sheetInput.isNotBlank(),
            modifier = Modifier
              .fillMaxWidth()
              .height(48.dp)
              .testTag("admin_link_existing_sheet_button"),
            shape = RoundedCornerShape(24.dp)
          ) {
            if (adminState.isCreatingSheet) {
              CircularProgressIndicator(modifier = Modifier.size(18.dp), color = Color.White, strokeWidth = 2.dp)
              Spacer(modifier = Modifier.width(8.dp))
              Text("विद्यमान शीट तपासत आहे...")
            } else {
              Text("विद्यमान शीट तपासा व जोडा")
            }
          }

          if (driveConfig != null && driveConfig.spreadsheetId.isNotBlank()) {
            HorizontalDivider(color = colors.goldenBorder.copy(alpha = 0.5f))
            Text(
              text = "जोडलेली शीट: ${driveConfig.spreadsheetName}",
              style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
              color = colors.success
            )
            Text(
              text = "Spreadsheet ID: ${driveConfig.spreadsheetId}",
              style = MaterialTheme.typography.labelSmall,
              color = colors.mutedBrown
            )
            OutlinedButton(
              onClick = {
                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(driveConfig.spreadsheetUrl))
                runCatching { context.startActivity(intent) }
              },
              modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
              shape = RoundedCornerShape(24.dp),
              border = BorderStroke(1.dp, colors.goldenBorder)
            ) {
              Icon(Icons.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(18.dp))
              Spacer(modifier = Modifier.width(6.dp))
              Text("Google Sheet उघडा")
            }
          }
        }
      }
    }

    // 3. One-Tap Sync & CSV Backup
    item {
      Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = colors.whiteCard,
        border = BorderStroke(1.dp, colors.goldenBorder)
      ) {
        Column(
          modifier = Modifier.padding(16.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
          val syncedCount = adminState.allRegistrations.count { it.driveSyncStatus == DriveSyncStatus.SYNCED.code }
          val failedCount = adminState.allRegistrations.count { it.driveSyncStatus == DriveSyncStatus.FAILED.code }
          val pendingCount = adminState.allRegistrations.size - syncedCount
          Text(
            text = "Google Sheets सिंक व बॅकअप",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = colors.maroonHeading
          )
          Text(
            text = "सिंक झालेल्या: ${ParikramaData.toDevanagariDigits(syncedCount)} • प्रतीक्षेत: ${ParikramaData.toDevanagariDigits(pendingCount)} • त्रुटी: ${ParikramaData.toDevanagariDigits(failedCount)}",
            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
            color = colors.warmBrownBody
          )
          Text(
            text = "प्रत्येक प्रवाशाची नोंद स्वतंत्र ओळीत (एकाच Registration ID सह) जुन्या ओळींखालीच जोडली जाते; डुप्लिकेट नोंदी आपोआप टाळल्या जातात.",
            style = MaterialTheme.typography.labelSmall,
            color = colors.mutedBrown
          )

          Button(
            onClick = onSyncPendingClicked,
            enabled = isDriveConnected && !adminState.isSyncingDrive && !driveConfig?.spreadsheetId.isNullOrBlank(),
            modifier = Modifier
              .fillMaxWidth()
              .height(48.dp)
              .testTag("admin_sync_drive_button"),
            shape = RoundedCornerShape(24.dp)
          ) {
            if (adminState.isSyncingDrive) {
              CircularProgressIndicator(modifier = Modifier.size(18.dp), color = Color.White, strokeWidth = 2.dp)
              Spacer(modifier = Modifier.width(8.dp))
              Text("सिंक सुरू आहे...")
            } else {
              Icon(Icons.Filled.Sync, contentDescription = null, modifier = Modifier.size(18.dp))
              Spacer(modifier = Modifier.width(6.dp))
              Text("सर्व प्रतीक्षेत नोंदण्या शीटमध्ये सिंक करा")
            }
          }

          OutlinedButton(
            onClick = onExportCsvClicked,
            enabled = !adminState.isExportingCsv,
            modifier = Modifier
              .fillMaxWidth()
              .height(48.dp)
              .testTag("admin_export_csv_button"),
            shape = RoundedCornerShape(24.dp),
            border = BorderStroke(1.dp, colors.goldenBorder)
          ) {
            Icon(Icons.Filled.Download, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("CSV बॅकअप शेअर करा")
          }
        }
      }
    }

    // Status / Error banners
    if (adminState.driveStatusMessage != null) {
      item {
        Surface(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(14.dp),
          color = colors.successTint
        ) {
          Text(
            text = adminState.driveStatusMessage,
            style = MaterialTheme.typography.bodyMedium,
            color = colors.maroonHeading,
            modifier = Modifier.padding(14.dp)
          )
        }
      }
    }

    if (adminState.driveErrorMessage != null) {
      item {
        Surface(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(14.dp),
          color = MaterialTheme.colorScheme.errorContainer
        ) {
          Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.ErrorOutline, contentDescription = null, tint = MaterialTheme.colorScheme.error)
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = adminState.driveErrorMessage,
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onErrorContainer
            )
          }
        }
      }
    }

    // 4. Institute Admins Management (Bootstrapped owner only)
    if (adminState.isOwner) {
      item {
        Surface(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(20.dp),
          color = colors.whiteCard,
          border = BorderStroke(1.dp, colors.goldenBorder)
        ) {
          Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
          ) {
            Text(
              text = "संस्थेचे प्रशासक व्यवस्थापन (४–५ प्रशासक)",
              style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
              color = colors.maroonHeading
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
              Text(
                text = "तुमचा UID: $currentUserId",
                style = MaterialTheme.typography.bodySmall,
                color = colors.mutedBrown,
                modifier = Modifier.weight(1f)
              )
              IconButton(
                onClick = {
                  val cb = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                  cb?.setPrimaryClip(ClipData.newPlainText("UID", currentUserId))
                  Toast.makeText(context, "UID कॉपी केला!", Toast.LENGTH_SHORT).show()
                }
              ) {
                Icon(Icons.Filled.ContentCopy, contentDescription = "UID कॉपी करा", modifier = Modifier.size(18.dp))
              }
            }

            adminState.admins.forEach { admin ->
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .background(colors.creamBackground, RoundedCornerShape(12.dp))
                  .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
              ) {
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = admin.displayName?.takeIf { it.isNotBlank() } ?: admin.email,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                    color = colors.maroonHeading
                  )
                  Text(
                    text = "${admin.email} • ${admin.userId}",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.mutedBrown
                  )
                }
                IconButton(onClick = { onRemoveAdmin(admin.userId) }) {
                  Icon(
                    imageVector = Icons.Filled.Delete,
                    contentDescription = "प्रशासक काढा",
                    tint = MaterialTheme.colorScheme.error
                  )
                }
              }
            }

            OutlinedTextField(
              value = newAdminUid,
              onValueChange = { newAdminUid = it },
              label = { Text("नवीन प्रशासक User UID") },
              singleLine = true,
              modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
              value = newAdminEmail,
              onValueChange = { newAdminEmail = it },
              label = { Text("प्रशासक ईमेल") },
              singleLine = true,
              modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
              value = newAdminName,
              onValueChange = { newAdminName = it },
              label = { Text("नाव (ऐच्छिक)") },
              singleLine = true,
              modifier = Modifier.fillMaxWidth()
            )
            Button(
              onClick = {
                onAddAdmin(newAdminUid, newAdminEmail, newAdminName)
                newAdminUid = ""
                newAdminEmail = ""
                newAdminName = ""
              },
              enabled = newAdminUid.isNotBlank() && newAdminEmail.isNotBlank(),
              modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
              shape = RoundedCornerShape(24.dp)
            ) {
              Icon(Icons.Filled.PersonAdd, contentDescription = null, modifier = Modifier.size(18.dp))
              Spacer(modifier = Modifier.width(6.dp))
              Text("प्रशासक जोडा")
            }
          }
        }
      }
    }
  }
}

@Composable
private fun AdminStatPill(
  label: String,
  value: String,
  modifier: Modifier = Modifier,
  highlight: Boolean = false
) {
  val colors = PratishthanThemeTokens.colors
  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(16.dp),
    color = if (highlight) colors.saffronTint else colors.whiteCard,
    border = BorderStroke(1.dp, if (highlight) MaterialTheme.colorScheme.primary else colors.goldenBorder)
  ) {
    Column(
      modifier = Modifier.padding(vertical = 12.dp, horizontal = 8.dp),
      horizontalAlignment = Alignment.CenterHorizontally
    ) {
      Text(
        text = value,
        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
        color = if (highlight) MaterialTheme.colorScheme.primary else colors.maroonHeading
      )
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        color = colors.mutedBrown,
        textAlign = TextAlign.Center
      )
    }
  }
}

@Composable
private fun AdminTravellerDetailSheet(
  registration: ParikramaRegistrationRecord,
  travellers: List<ParikramaTravellerRecord>,
  isLoading: Boolean,
  onClose: () -> Unit
) {
  val colors = PratishthanThemeTokens.colors
  Column(
    modifier = Modifier
      .fillMaxWidth()
      .navigationBarsPadding()
      .padding(horizontal = 20.dp)
      .padding(bottom = 24.dp),
    verticalArrangement = Arrangement.spacedBy(10.dp)
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically
    ) {
      Column {
        Text(
          text = registration.registrationId,
          style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
          color = MaterialTheme.colorScheme.primary
        )
        Text(
          text = "${registration.registrationDateText} • ${ParikramaData.toDevanagariDigits(registration.totalTravellers.toInt())} प्रवासी",
          style = MaterialTheme.typography.bodySmall,
          color = colors.mutedBrown
        )
      }
      IconButton(onClick = onClose) {
        Icon(Icons.Filled.Close, contentDescription = "बंद करा", tint = colors.maroonHeading)
      }
    }

    if (isLoading) {
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .padding(24.dp),
        contentAlignment = Alignment.Center
      ) {
        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
      }
    } else {
      LazyColumn(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
      ) {
        items(items = travellers, key = { it.travellerNumber }) { t ->
          Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = colors.whiteCard,
            border = BorderStroke(1.dp, colors.goldenBorder)
          ) {
            Column(
              modifier = Modifier.padding(14.dp),
              verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
              Text(
                text = "प्रवासी ${ParikramaData.toDevanagariDigits(t.travellerNumber.toInt())}: ${t.fullName} (वय ${ParikramaData.toDevanagariDigits(t.age.toInt())})",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = colors.maroonHeading
              )
              Text("मोबाईल: ${t.mobileNumber}", style = MaterialTheme.typography.bodySmall, color = colors.warmBrownBody)
              Text("आधार: ${maskAadhaarForDisplay(t.aadhaarNumber)}", style = MaterialTheme.typography.bodySmall, color = colors.maroonHeading)
              Text("पत्ता: ${t.address}", style = MaterialTheme.typography.bodySmall, color = colors.warmBrownBody)
              val medLabel = com.example.data.formatMedicalDisplay(t.medicalCondition, t.medicalDetails)
              Text("आरोग्य: $medLabel", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
            }
          }
        }
      }
    }
  }
}

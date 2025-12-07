package com.example.alistwithdetails.profile.ui

import android.Manifest
import android.app.TimePickerDialog
import android.content.Context
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import coil.compose.rememberAsyncImagePainter
import com.example.alistwithdetails.profile.BuildConfig
import com.example.alistwithdetails.profile.data.ProfileData
import com.example.alistwithdetails.profile.notifications.NotificationScheduler
import java.io.File
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun EditProfileScreen(
    navController: NavController,
    viewModel: ProfileViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val profile by viewModel.profileState.collectAsState()
    val scheduler = remember { NotificationScheduler(context) }

    var fullName by remember(profile.fullName) { mutableStateOf(profile.fullName) }
    var resumeUrl by remember(profile.resumeUrl) { mutableStateOf(profile.resumeUrl) }
    var avatarUri by remember(profile.avatarUri) { mutableStateOf(profile.avatarUri) }
    var favoriteTime by remember(profile.favoriteTime) { mutableStateOf(profile.favoriteTime) }

    val isTimeValid = remember(favoriteTime) { isTimeFormatValid(favoriteTime) }
    var showDialog by remember { mutableStateOf(false) }
    var tempImageUri by remember { mutableStateOf<Uri?>(null) }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { /* No specific action on result needed for now */ }
    )

    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    val timePickerDialog = TimePickerDialog(
        context,
        { _, hour, minute -> favoriteTime = String.format(Locale.US, "%02d:%02d", hour, minute) },
        Calendar.getInstance().get(Calendar.HOUR_OF_DAY),
        Calendar.getInstance().get(Calendar.MINUTE), true
    )

    val galleryLauncher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) { avatarUri = uri.toString() }
    }

    val cameraLauncher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { success ->
        if (success) { tempImageUri?.let { avatarUri = it.toString() } }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
        if (isGranted) {
            tempImageUri = createImageUri(context)
            cameraLauncher.launch(tempImageUri)
        } else {
            navController.popBackStack()
        }
    }

    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text("Choose photo source") },
            confirmButton = { TextButton(onClick = { showDialog = false; galleryLauncher.launch("image/*") }) { Text("Gallery") } },
            dismissButton = { TextButton(onClick = { showDialog = false; cameraPermissionLauncher.launch(Manifest.permission.CAMERA) }) { Text("Camera") } }
        )
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Image(
            painter = if (avatarUri.isNotEmpty()) rememberAsyncImagePainter(avatarUri) else painterResource(id = android.R.drawable.ic_menu_gallery),
            contentDescription = "Avatar",
            modifier = Modifier.size(120.dp).clip(CircleShape).clickable { showDialog = true },
            contentScale = ContentScale.Crop
        )

        OutlinedTextField(value = fullName, onValueChange = { fullName = it }, label = { Text("Full Name") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = resumeUrl, onValueChange = { resumeUrl = it }, label = { Text("Resume URL") }, modifier = Modifier.fillMaxWidth())

        OutlinedTextField(
            value = favoriteTime,
            onValueChange = { favoriteTime = it },
            label = { Text("Time of favorite class (HH:mm)") },
            trailingIcon = { IconButton(onClick = { timePickerDialog.show() }) { Icon(Icons.Default.Schedule, contentDescription = "Select time") } },
            isError = !isTimeValid && favoriteTime.isNotEmpty(),
            supportingText = { if (!isTimeValid && favoriteTime.isNotEmpty()) Text("Invalid time format") },
            modifier = Modifier.fillMaxWidth()
        )

        Button(
            onClick = {
                val updatedProfile = ProfileData(fullName, avatarUri, resumeUrl, favoriteTime)
                viewModel.saveProfile(updatedProfile.fullName, updatedProfile.avatarUri, updatedProfile.resumeUrl, updatedProfile.favoriteTime)
                scheduler.scheduleNotification(updatedProfile)
                navController.popBackStack()
            },
            enabled = isTimeValid || favoriteTime.isEmpty(),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Done")
        }
    }
}

private fun isTimeFormatValid(time: String): Boolean {
    if (time.isEmpty()) return true
    return "^([01]?[0-9]|2[0-3]):[0-5][0-9]$".toRegex().matches(time)
}

private fun createImageUri(context: Context): Uri {
    val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
    val image = File.createTempFile("JPEG_${timeStamp}_", ".jpg", context.cacheDir)
    return FileProvider.getUriForFile(context, "${BuildConfig.APPLICATION_ID}.fileprovider", image)
}

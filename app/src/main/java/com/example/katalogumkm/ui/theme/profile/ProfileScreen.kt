package com.example.katalogumkm.ui.theme.profile

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage

@Composable
fun ProfileScreen(vm: ProfileViewModel, onDone: () -> Unit) {
    val state by vm.state.collectAsState()
    val context = LocalContext.current

    var nama by remember(state.profile) { mutableStateOf(state.profile?.nama ?: "") }
    var imageUri by remember { mutableStateOf<Uri?>(null) }

    val picker = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { imageUri = it }

    LaunchedEffect(state.saved) {
        if (state.saved) { vm.resetSaved(); onDone() }
    }

    Column(
        Modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        AsyncImage(
            model = imageUri ?: state.profile?.fotoUrl,
            contentDescription = "Foto profil",
            contentScale = ContentScale.Crop,
            modifier = Modifier.size(120.dp).clip(CircleShape)
        )
        OutlinedButton(onClick = {
            picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
        }) { Text("Pilih foto") }

        OutlinedTextField(nama, { nama = it }, label = { Text("Nama") },
            modifier = Modifier.fillMaxWidth())

        state.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }

        Button(
            enabled = !state.isLoading,
            onClick = {
                val bytes = imageUri?.let {
                    context.contentResolver.openInputStream(it)?.use { s -> s.readBytes() }
                }
                vm.save(nama, bytes)
            }
        ) { Text(if (state.isLoading) "Menyimpan..." else "Simpan") }
    }
}
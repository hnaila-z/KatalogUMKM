package com.example.katalogumkm.ui.product

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage

@Composable
fun AddProductScreen(vm: ProductViewModel, onDone: () -> Unit) {
    val state by vm.state.collectAsState()
    val context = LocalContext.current

    var nama by remember { mutableStateOf("") }
    var harga by remember { mutableStateOf("") }
    var deskripsi by remember { mutableStateOf("") }
    var imageUri by remember { mutableStateOf<Uri?>(null) }

    val picker = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { imageUri = it }

    LaunchedEffect(state.saved) {
        if (state.saved) { vm.resetSaved(); onDone() }
    }

    Column(
        Modifier.fillMaxSize().padding(16.dp).verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        OutlinedTextField(nama, { nama = it }, label = { Text("Nama produk") },
            modifier = Modifier.fillMaxWidth())
        OutlinedTextField(harga, { harga = it.filter(Char::isDigit) }, label = { Text("Harga") },
            modifier = Modifier.fillMaxWidth())
        OutlinedTextField(deskripsi, { deskripsi = it }, label = { Text("Deskripsi") },
            modifier = Modifier.fillMaxWidth())

        imageUri?.let {
            AsyncImage(it, null, Modifier.height(160.dp).fillMaxWidth(),
                contentScale = ContentScale.Crop)
        }
        OutlinedButton(onClick = {
            picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
        }) { Text("Pilih foto") }

        state.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }

        Button(
            enabled = !state.isLoading && nama.isNotBlank() && harga.isNotBlank(),
            onClick = {
                val bytes = imageUri?.let {
                    context.contentResolver.openInputStream(it)?.use { s -> s.readBytes() }
                }
                vm.addProduct(nama, harga.toInt(), deskripsi, bytes)
            }
        ) { Text(if (state.isLoading) "Menyimpan..." else "Simpan") }
    }
}
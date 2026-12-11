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
fun EditProductScreen(productId: String, vm: ProductViewModel, onDone: () -> Unit) {
    val state by vm.state.collectAsState()
    val context = LocalContext.current
    val product = state.products.find { it.id == productId }

    if (product == null) {
        Text("Produk tidak ditemukan", Modifier.padding(16.dp))
        return
    }

    var nama by remember { mutableStateOf(product.nama) }
    var harga by remember { mutableStateOf(product.harga.toString()) }
    var deskripsi by remember { mutableStateOf(product.deskripsi ?: "") }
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

        AsyncImage(
            model = imageUri ?: product.imageUrl,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.height(160.dp).fillMaxWidth()
        )
        OutlinedButton(onClick = {
            picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
        }) { Text("Ganti foto") }

        state.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }

        Button(
            enabled = !state.isLoading && nama.isNotBlank() && harga.isNotBlank(),
            onClick = {
                val bytes = imageUri?.let {
                    context.contentResolver.openInputStream(it)?.use { s -> s.readBytes() }
                }
                vm.updateProduct(product.id, nama, harga.toInt(), deskripsi, bytes, product.imageUrl)
            }
        ) { Text(if (state.isLoading) "Menyimpan..." else "Simpan perubahan") }
    }
}
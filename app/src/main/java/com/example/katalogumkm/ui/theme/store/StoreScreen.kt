package com.example.katalogumkm.ui.theme.store

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
fun StoreScreen (vm: StoreViewModel, onAddClick: () -> Unit){
    val state by vm.state.collectAsState()

    Box(Modifier.fillMaxSize()) {
        LazyColumn(
            contentPadding = PaddingValues(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(state.stores, key = { it.id }) { s ->
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(12.dp)) {
                        Text(
                            s.nama, fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleMedium
                        )
                        s.alamat?.takeIf { it.isNotBlank() }?.let { Text(it) }
                        s.deskripsi?.takeIf { it.isNotBlank() }?.let {
                            Text(it, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }
        if (state.isLoading) CircularProgressIndicator(Modifier.align(Alignment.Center))
        state.error?.let {
            Text(it, color = MaterialTheme.colorScheme.error,
                modifier = Modifier.align(Alignment.TopCenter).padding(16.dp))
        }

        FloatingActionButton(
            onClick = onAddClick,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 16.dp, bottom = 48.dp)
        ) { Icon(Icons.Default.Add, "Tambah toko") }
    }
}

@Composable
fun AddStoreScreen(vm: StoreViewModel, onDone: () -> Unit) {
    val state by vm.state.collectAsState()
    var nama by remember { mutableStateOf("") }
    var alamat by remember { mutableStateOf("") }
    var deskripsi by remember { mutableStateOf("") }

    LaunchedEffect(state.saved) {
        if (state.saved) { vm.resetSaved(); onDone() }
    }

    Column(
        Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        OutlinedTextField(nama, { nama = it }, label = { Text("Nama toko") },
            modifier = Modifier.fillMaxWidth())
        OutlinedTextField(alamat, { alamat = it }, label = { Text("Alamat") },
            modifier = Modifier.fillMaxWidth())
        OutlinedTextField(deskripsi, { deskripsi = it }, label = { Text("Deskripsi") },
            modifier = Modifier.fillMaxWidth())

        state.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }

        Button(
            enabled = !state.isLoading && nama.isNotBlank(),
            onClick = { vm.addStore(nama, alamat, deskripsi) }
        ) { Text(if (state.isLoading) "Menyimpan..." else "Simpan") }
    }
}
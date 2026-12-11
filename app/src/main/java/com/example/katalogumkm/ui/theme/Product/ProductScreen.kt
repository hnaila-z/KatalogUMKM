package com.example.katalogumkm.ui.product

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.katalogumkm.data.SupabaseClient
import com.example.katalogumkm.ui.favorite.FavoriteViewModel
import io.github.jan.supabase.auth.auth

@Composable
fun ProductScreen(
    vm: ProductViewModel,
    favVm: FavoriteViewModel,
    onAddClick: () -> Unit,
    onProductClick: (String) -> Unit,
    onEditClick: (String) -> Unit
) {
    val state by vm.state.collectAsState()
    val favState by favVm.state.collectAsState()
    val myId = SupabaseClient.client.auth.currentUserOrNull()?.id

    var query by remember { mutableStateOf("") }
    var deleteId by remember { mutableStateOf<String?>(null) }
    val filtered = state.products.filter { it.nama.contains(query, ignoreCase = true) }

    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize()) {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                label = { Text("Cari produk") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().padding(12.dp)
            )

            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(filtered, key = { it.id }) { p ->
                    val isFav = p.id in favState.favoriteIds
                    Card(Modifier.clickable { onProductClick(p.id) }) {
                        Column {
                            AsyncImage(
                                model = p.imageUrl,
                                contentDescription = p.nama,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxWidth().height(140.dp)
                            )
                            Column(Modifier.padding(8.dp)) {
                                Text(p.nama, fontWeight = FontWeight.Bold, maxLines = 1)
                                Text("Rp ${p.harga}")
                                Row {
                                    TextButton(onClick = { favVm.toggle(p.id) }) {
                                        Text(if (isFav) "♥" else "♡")
                                    }
                                    if (p.ownerId == myId) {
                                        TextButton(onClick = { onEditClick(p.id) }) { Text("Edit") }
                                        TextButton(onClick = { deleteId = p.id }) { Text("Hapus") }
                                    }
                                }
                            }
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
        ) { Icon(Icons.Default.Add, "Tambah produk") }
    }

    deleteId?.let { id ->
        AlertDialog(
            onDismissRequest = { deleteId = null },
            title = { Text("Hapus produk?") },
            text = { Text("Produk yang dihapus tidak bisa dikembalikan.") },
            confirmButton = {
                TextButton(onClick = { vm.deleteProduct(id); deleteId = null }) { Text("Hapus") }
            },
            dismissButton = {
                TextButton(onClick = { deleteId = null }) { Text("Batal") }
            }
        )
    }
}
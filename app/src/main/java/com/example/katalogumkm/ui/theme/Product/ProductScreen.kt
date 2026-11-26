package com.example.katalogumkm.ui.product

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage

@Composable
fun ProductScreen(
    vm: ProductViewModel,
    onAddClick: () -> Unit,
    onProductClick: (String) -> Unit
) {
    val state by vm.state.collectAsState()

    Box(Modifier.fillMaxSize()) {
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            contentPadding = PaddingValues(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(state.products, key = { it.id }) { p ->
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
}
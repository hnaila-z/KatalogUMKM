package com.example.katalogumkm.ui.favorite

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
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
import com.example.katalogumkm.ui.product.ProductViewModel

@Composable
fun FavoriteScreen(
    favVm: FavoriteViewModel,
    productVm: ProductViewModel,
    onProductClick: (String) -> Unit
) {
    val favState by favVm.state.collectAsState()
    val productState by productVm.state.collectAsState()
    val items = productState.products.filter { it.id in favState.favoriteIds }

    Box(Modifier.fillMaxSize()) {
        if (items.isEmpty() && !favState.isLoading) {
            Text("Belum ada produk favorit", Modifier.align(Alignment.Center))
        }
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            contentPadding = PaddingValues(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(items, key = { it.id }) { p ->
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
                            TextButton(onClick = { favVm.toggle(p.id) }) { Text("♥ Hapus favorit") }
                        }
                    }
                }
            }
        }
        if (favState.isLoading) CircularProgressIndicator(Modifier.align(Alignment.Center))
    }
}
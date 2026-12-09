package com.example.katalogumkm.ui.product

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.katalogumkm.ui.review.ReviewViewModel

@Composable
fun ProductDetailScreen(
    productId: String,
    productVm: ProductViewModel,
    reviewVm: ReviewViewModel = viewModel()
) {
    val productState by productVm.state.collectAsState()
    val reviewState by reviewVm.state.collectAsState()
    val product = productState.products.find { it.id == productId }

    var rating by rememberSaveable { mutableIntStateOf(5) }
    var komentar by rememberSaveable { mutableStateOf("") }

    LaunchedEffect(productId) { reviewVm.load(productId) }

    // Form dikosongkan hanya kalau ulasan berhasil tersimpan
    LaunchedEffect(reviewState.saved) {
        if (reviewState.saved) {
            rating = 5
            komentar = ""
            reviewVm.resetSaved()
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            if (product != null) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    AsyncImage(
                        model = product.imageUrl,
                        contentDescription = product.nama,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxWidth().height(220.dp)
                    )
                    Text(
                        product.nama,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text("Rp ${product.harga}", style = MaterialTheme.typography.titleMedium)
                    Text(product.deskripsi.orEmpty())
                }
            } else if (productState.isLoading) {
                CircularProgressIndicator()
            } else {
                Text(productState.error ?: "Produk tidak ditemukan")
            }
        }

        if (product != null) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    HorizontalDivider(Modifier.padding(vertical = 8.dp))
                    Text("Tulis ulasan", style = MaterialTheme.typography.titleMedium)
                    Row {
                        for (i in 1..5) {
                            IconButton(onClick = { rating = i }) {
                                Icon(
                                    imageVector = if (i <= rating) Icons.Filled.Star else Icons.Outlined.StarBorder,
                                    contentDescription = "Bintang $i",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                    OutlinedTextField(
                        value = komentar,
                        onValueChange = { komentar = it },
                        label = { Text("Komentar") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(
                        onClick = { reviewVm.addReview(productId, rating, komentar) },
                        enabled = !reviewState.isSending && komentar.isNotBlank()
                    ) {
                        Text(if (reviewState.isSending) "Mengirim..." else "Kirim Ulasan")
                    }

                    HorizontalDivider(Modifier.padding(vertical = 8.dp))
                    Text(
                        "Ulasan (${reviewState.reviews.size})",
                        style = MaterialTheme.typography.titleMedium
                    )
                    if (reviewState.isLoading) CircularProgressIndicator()
                    reviewState.error?.let {
                        Text(it, color = MaterialTheme.colorScheme.error)
                        TextButton(onClick = { reviewVm.load(productId) }) { Text("Muat ulang") }
                    }
                    if (!reviewState.isLoading && reviewState.error == null && reviewState.reviews.isEmpty()) {
                        Text("Belum ada ulasan")
                    }
                }
            }

            items(reviewState.reviews, key = { it.id }) { review ->
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(12.dp)) {
                        Row {
                            for (i in 1..5) {
                                Icon(
                                    imageVector = if (i <= review.rating) Icons.Filled.Star else Icons.Outlined.StarBorder,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                        Text(review.komentar.orEmpty())
                    }
                }
            }
        }
    }
}
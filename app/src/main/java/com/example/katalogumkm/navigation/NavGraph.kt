package com.example.katalogumkm.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.katalogumkm.data.SupabaseClient
import com.example.katalogumkm.ui.auth.AuthScreen
import com.example.katalogumkm.ui.favorite.FavoriteScreen
import com.example.katalogumkm.ui.favorite.FavoriteViewModel
import com.example.katalogumkm.ui.product.AddProductScreen
import com.example.katalogumkm.ui.product.EditProductScreen
import com.example.katalogumkm.ui.product.ProductDetailScreen
import com.example.katalogumkm.ui.product.ProductScreen
import com.example.katalogumkm.ui.product.ProductViewModel
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.status.SessionStatus
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NavGraph() {
    val auth = SupabaseClient.client.auth
    val nav = rememberNavController()
    val scope = rememberCoroutineScope()
    val productVm: ProductViewModel = viewModel()
    val favVm: FavoriteViewModel = viewModel()

    // Cek sesi login di awal aplikasi
    var startDest by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(Unit) {
        val status = auth.sessionStatus.first { it !is SessionStatus.Initializing }
        startDest = if (status is SessionStatus.Authenticated) "products" else "auth"
    }

    val start = startDest
    if (start == null) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    val backStack by nav.currentBackStackEntryAsState()
    val route = backStack?.destination?.route
    val isMainPage = route == "products"

    Scaffold(
        topBar = {
            if (route != null && route != "auth") {
                TopAppBar(
                    title = { Text("Katalog UMKM") },
                    navigationIcon = {
                        if (!isMainPage) {
                            IconButton(onClick = { nav.popBackStack() }) {
                                Icon(Icons.AutoMirrored.Filled.ArrowBack, "Kembali")
                            }
                        }
                    },
                    actions = {
                        TextButton(onClick = { nav.navigate("favorites") }) {
                            Text("Favorit")
                        }
                        TextButton(onClick = {
                            scope.launch {
                                auth.signOut()
                                nav.navigate("auth") { popUpTo(0) }
                            }
                        }) {
                            Text("Keluar")
                        }
                    }
                )
            }
        }
    ) { padding ->
        NavHost(nav, startDestination = start, modifier = Modifier.padding(padding)) {
            composable("auth") {
                AuthScreen(onSuccess = {
                    productVm.loadProducts()
                    favVm.load()
                    nav.navigate("products") { popUpTo("auth") { inclusive = true } }
                })
            }
            composable("products") {
                ProductScreen(
                    vm = productVm,
                    favVm = favVm,
                    onAddClick = { nav.navigate("add_product") },
                    onProductClick = { id -> nav.navigate("product/$id") },
                    onEditClick = { id -> nav.navigate("edit_product/$id") }
                )
            }
            composable("add_product") {
                AddProductScreen(vm = productVm, onDone = { nav.popBackStack() })
            }
            composable("product/{id}") { entry ->
                ProductDetailScreen(
                    productId = entry.arguments?.getString("id").orEmpty(),
                    productVm = productVm
                )
            }
            composable("edit_product/{id}") { entry ->
                EditProductScreen(
                    productId = entry.arguments?.getString("id").orEmpty(),
                    vm = productVm,
                    onDone = { nav.popBackStack() }
                )
            }
            composable("favorites") {
                FavoriteScreen(
                    favVm = favVm,
                    productVm = productVm,
                    onProductClick = { id -> nav.navigate("product/$id") }
                )
            }
        }
    }
}
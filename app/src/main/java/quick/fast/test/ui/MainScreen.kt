package quick.fast.test.ui

import android.util.Log
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.retain.retain
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.compose.viewmodel.koinViewModel
import quick.fast.test.model.Product

@Composable
fun MainScreen() {
    val viewModel: MainViewModel = koinViewModel<MainViewModel>()

    val coffeeData by viewModel.dataState.collectAsStateWithLifecycle()
    val coffeeProducts by viewModel.coffeeProducts.collectAsStateWithLifecycle(initialValue = emptyList())

    val itemsListState = rememberLazyListState()

    var page by retain { mutableIntStateOf(0) }
    var canLoadMore by retain { mutableStateOf(false) }
    Scaffold { pv ->
        Column(Modifier
            .padding(pv)
            .fillMaxSize(), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Row(Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Button(onClick = {
                    page += 1
                }, enabled = canLoadMore || coffeeProducts.isEmpty()) {
                    Text("Get some more")
                }

                if (!canLoadMore && coffeeProducts.isNotEmpty()) {
                    Text("Can't load more", color = Color.Red)
                }
            }
            when(coffeeData) {
                is UIState.GotError -> ShowMessage((coffeeData as UIState.GotError).err.message ?: "Unknown Error")
                is UIState.HaveData -> {
                    canLoadMore = (coffeeData as UIState.HaveData).canLoadMore
                    if (coffeeProducts.isNotEmpty()) {
                        LazyColumn(Modifier.fillMaxWidth(), state = itemsListState) {
                            items(coffeeProducts, key = ({ product -> product.id })) { prod ->
                                CoffeeProduct(prod)
                            }
                        }
                    }
                }
                UIState.Loading -> ShowMessage("Loading data")
                UIState.NoData -> {
                    if (coffeeProducts.isEmpty()) {
                        ShowMessage("No products available")
                    } else {
                        Log.i("KPU","No more data")
                    }
                }
                else -> Unit
            }
        }
    }

    LaunchedEffect(page) {
        viewModel.makeCall(page)
    }
}

@Composable
fun ShowMessage(message: String,modifier: Modifier = Modifier) {
    Text(message, modifier = modifier.fillMaxWidth(), textAlign = TextAlign.Center, style = MaterialTheme.typography.bodyLarge)
}

@Composable
fun CoffeeProduct(product: Product, modifier: Modifier = Modifier) {
    Card(modifier.padding(horizontal = 10.dp, vertical = 6.dp)) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(product.name, style = MaterialTheme.typography.titleLarge)
            Text(product.category, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
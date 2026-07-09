package quick.fast.test.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import org.koin.core.annotation.KoinViewModel
import quick.fast.test.model.CoffeeRespone
import quick.fast.test.model.Product
import quick.fast.test.net.NetManager

@KoinViewModel
class MainViewModel(private val netManager: NetManager): ViewModel() {

    private val trigger = MutableSharedFlow<Int>(extraBufferCapacity = 1)

    val coffeeProducts = MutableStateFlow<List<Product>>(emptyList())

    @OptIn(ExperimentalCoroutinesApi::class)
    val dataState = trigger.flatMapLatest { page ->
        flow {
            val data = netManager.client.get("https://valentinos-coffee.herokuapp.com/products") {
                parameter("page", page)
            }.body<CoffeeRespone>()

            emit(if (data.products.isNullOrEmpty() && (data.currentPage == data.totalPages || data.currentPage == 0)) {
                UIState.NoData
            } else {
                coffeeProducts.update { old -> data.products?.let { old + it } ?: old }
                UIState.HaveData(canLoadMore = data.currentPage < data.totalPages)
            })
        }.catch {
            emit(UIState.GotError(it))
        }.onStart { emit(UIState.Loading) }
    }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UIState.Idle)

    fun makeCall(page: Int = 0) {
        trigger.tryEmit(page)
    }
}

sealed class UIState {
    data object Idle: UIState()
    data object Loading: UIState()
    data class HaveData(val canLoadMore: Boolean = true): UIState()
    data object NoData: UIState()
    data class GotError(val err: Throwable): UIState()
}
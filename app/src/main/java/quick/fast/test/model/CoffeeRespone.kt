package quick.fast.test.model


import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class CoffeeRespone(
    @SerialName("currentPage")
    val currentPage: Int,
    @SerialName("products")
    val products: List<Product>?,
    @SerialName("totalPages")
    val totalPages: Int,
    @SerialName("totalResults")
    val totalResults: Int
)
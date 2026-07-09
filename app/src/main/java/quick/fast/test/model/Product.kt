package quick.fast.test.model


import androidx.compose.runtime.Immutable
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Immutable
@Serializable
data class Product(
    @SerialName("category")
    val category: String,
    @SerialName("id")
    val id: Int,
    @SerialName("isAvailable")
    val isAvailable: Boolean,
    @SerialName("name")
    val name: String
)
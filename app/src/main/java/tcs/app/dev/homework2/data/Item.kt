package tcs.app.dev.homework2.data

import kotlinx.serialization.Serializable

@Serializable
data class Item(val id: ItemId, val name: String, val price: Euro)

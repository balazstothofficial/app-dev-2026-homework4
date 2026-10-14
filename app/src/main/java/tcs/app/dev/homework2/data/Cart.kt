package tcs.app.dev.homework2.data

import kotlin.getValue
import kotlinx.serialization.Serializable

@Serializable
data class Cart(
    val shop: Shop,
    val items: Map<ItemId, UInt> = emptyMap(),
    // Keep every selected offer; the best bundle can change with the quantity.
    val discounts: List<Discount> = emptyList()
) {
    init {
        require(shop.itemIds.containsAll(items.keys))
    }

    val effectiveDiscounts: List<Discount>
        get() = discounts.effectiveFor(this)

    val price: Euro by lazy {
        val price = items
            .map { (itemId, amount) -> shop.item(itemId).price * amount }
            .fold(0u.euro, Euro::plus)

        effectiveDiscounts
            .fold(price) { total, price -> price.apply(this, total) }
    }

    val itemCount: UInt
        get() = items.values.sum()

    val discountsCount: UInt
        get() = discounts.size.toUInt()

    val totalCount: UInt
        get() = discountsCount + itemCount

    companion object {
        val Empty = Cart(Shop(emptyList()))
    }
}

fun Cart.update(other: Pair<ItemId, UInt>): Cart = copy(items = items + other)

operator fun Cart.plus(other: Pair<ItemId, UInt>): Cart {
    val (itemId, amount) = other

    val currentAmount = items[itemId] ?: 0u
    val pair = other.copy(second = amount + currentAmount)

    return copy(items = items + pair)
}

operator fun Cart.plus(other: ItemId): Cart = this + (other to 1u)

operator fun Cart.plus(other: Discount): Cart = copy(discounts = this.discounts + other)

operator fun Cart.plus(other: List<Discount>): Cart = copy(discounts = this.discounts + other)

operator fun Cart.minus(other: ItemId): Cart = copy(items = this.items - other)

operator fun Cart.minus(other: Discount): Cart = copy(discounts = this.discounts - other)

val Cart.isReadyForCheckout
    get() = 0u < itemCount

fun Cart.discountApplicable(discount: Discount): Boolean = discount !in discounts &&
    (discount !is Discount.Bundle || discount.itemId in shop.itemIds)

fun Cart.clear(): Cart = copy(items = emptyMap(), discounts = emptyList())

/** Refresh prices while keeping quantities and discounts for items still available. */
fun Cart.initializeShop(availableItems: List<Item>): Cart {
    val newShop = Shop(availableItems)
    return copy(
        shop = newShop,
        items = items.filterKeys { it in newShop.itemIds },
        discounts = discounts.filter { it !is Discount.Bundle || it.itemId in newShop.itemIds }
    )
}

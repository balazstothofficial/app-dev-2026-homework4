package tcs.app.dev.homework2.solution.full

import androidx.datastore.core.DataStore
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import tcs.app.dev.homework2.ImageState
import tcs.app.dev.homework2.data.Cart
import tcs.app.dev.homework2.data.Cart.Companion.Empty as EmptyCart
import tcs.app.dev.homework2.data.Discount
import tcs.app.dev.homework2.data.ItemId
import tcs.app.dev.homework2.data.Item
import tcs.app.dev.homework2.data.clear
import tcs.app.dev.homework2.data.discountApplicable
import tcs.app.dev.homework2.data.getAvailableDiscounts
import tcs.app.dev.homework2.data.getAvailableItems
import tcs.app.dev.homework2.data.getImage
import tcs.app.dev.homework2.data.initializeShop
import tcs.app.dev.homework2.data.minus
import tcs.app.dev.homework2.data.plus
import tcs.app.dev.homework2.data.update
import tcs.app.dev.homework2.solution.full.ShopViewModel.State
import tcs.app.dev.homework2.solution.full.ShopViewModel.State.PageCount.All
import tcs.app.dev.homework2.solution.full.ShopViewModel.State.PageCount.NoCart
import tcs.app.dev.homework2.solution.full.ShopViewModel.UIItem
import tcs.app.dev.homework2.view.full.ShopPage
import tcs.app.dev.homework2.view.full.ShopPage.Cart
import tcs.app.dev.homework2.view.full.ShopPage.Shop

typealias CartUIItems = List<Pair<UIItem, UInt>>

/**
 * # Homework 2 — Shop ViewModel
 *
 * Fill in the holes in the implementation if you decided to use the template.
 * Otherwise also adapt the ViewModel to fit your needs.
 *
 * ## Tasks
 *
 * 1. **Expose derived state for the UI**
 *    - Fill the TODOs in `ShopViewModel.State`.
 *
 * 2. **Observe DataStore**
 *    - Observe changes of the persistently stored cart in the `init`-block.
 *
 * 3. **Load items & images**
 *    - Implement `loadItems()`: fetch available items, update the cart’s shop. UI items are derived from it.
 *    - Observe item IDs with `collectLatest` and load missing images in parallel.
 *    - Use `ImageState.Loading` until a request finishes, then publish `Loaded` or `Failed`.
 *      Let coroutine cancellation propagate; it is not an image failure.
 *
 * 4. **Cart mutations**
 *    - Implement `addToCart`, `updateCart(itemId, amount)`, `removeFromCart`
 *      using the private `updateCart { cart -> … }` which persists via DataStore.
 *
 *  ## Hints
 *  - Always keep `cart.shop` intact when updating items.
 *  - Use `viewModelScope.launch { … }` for calling suspending functions.
 *
 * ## Resources
 *
 * - [ViewModels](https://developer.android.com/topic/libraries/architecture/viewmodel)
 * - [Coroutine dispatchers](https://kotlinlang.org/docs/coroutines-basics.html#coroutine-dispatchers)
 * - [Coroutines](https://kotlinlang.org/docs/coroutines-guide.html)
 * - [ViewModel scope](https://developer.android.com/topic/libraries/architecture/coroutines#viewmodelscope)
 * - [StateFlow in ViewModels](https://developer.android.com/kotlin/flow/stateflow-and-sharedflow#stateflow)
 * - [StateFlow](https://kotlinlang.org/api/kotlinx.coroutines/kotlinx-coroutines-core/kotlinx.coroutines.flow/-state-flow/)
 * - [Flow](https://kotlinlang.org/docs/flow.html)
 * - [DataStore](https://developer.android.com/topic/libraries/architecture/datastore)
 *
 */
class ShopViewModel(private val cartDataStore: DataStore<Cart>) : ViewModel() {
    data class UIItem(val item: Item, val image: ImageState = ImageState.Loading)

    data class State(
        val images: Map<ItemId, ImageState> = emptyMap(),
        val discounts: List<Discount> = emptyList(),
        val cart: Cart = EmptyCart,
        val page: ShopPage = Shop,
        val pageCount: PageCount = NoCart
    ) {
        enum class PageCount(val value: Int) {
            All(ShopPage.entries.size), NoCart(ShopPage.entries.size - 1)
        }

        val itemIds get() = cart.shop.itemIds

        val uiItems get() = cart.shop.items.map { item -> UIItem(item, images[item.id] ?: ImageState.Loading) }

        val cartUIItems: CartUIItems
            get() = cart.items.map { (itemId, amount) ->
                UIItem(cart.shop.item(itemId), images[itemId] ?: ImageState.Loading) to amount
            }
    }

    private val mutableState = MutableStateFlow(State())
    val state = mutableState.asStateFlow()

    init {
        viewModelScope.launch {
            cartDataStore.data
                .distinctUntilChanged()
                .collect { cart ->
                    mutableState.update { state ->
                        state.copy(cart = cart, images = state.images.filterKeys { it in cart.shop.itemIds })
                    }
                }
        }

        viewModelScope.launch {
            state.map { it.itemIds }
                .distinctUntilChanged()
                .collectLatest { itemIds -> loadImages(itemIds) }
        }
    }

    fun loadItems() {
        viewModelScope.launch {
            val items = getAvailableItems().getOrNull() ?: return@launch

            updateCart { cart -> cart.initializeShop(items) }
        }
    }

    fun loadDiscounts() {
        viewModelScope.launch {
            val discounts = getAvailableDiscounts().getOrNull() ?: return@launch

            mutableState.update { state -> state.copy(discounts = discounts) }
        }
    }

    private suspend fun loadImages(itemIds: List<ItemId>) = coroutineScope {
        itemIds.filterNot { it in state.value.images }.forEach { itemId ->
            launch {
                val image = getImage(itemId).fold(
                    onSuccess = { ImageState.Loaded(it) },
                    onFailure = { ImageState.Failed }
                )
                mutableState.update { state -> state.updateImage(itemId, image) }
            }
        }
    }

    fun addToCart(itemId: ItemId) {
        updateCart { cart -> cart + itemId }
    }

    fun updateCart(itemId: ItemId, amount: UInt) {
        updateCart { cart -> cart.update(itemId to amount) }
    }

    fun addToCart(discount: Discount) {
        updateCart { cart -> if (cart.discountApplicable(discount)) cart + discount else cart }
    }

    fun removeFromCart(discount: Discount) {
        updateCart { cart -> cart - discount }
    }

    fun removeFromCart(itemId: ItemId) {
        updateCart { cart -> cart - itemId }
    }

    fun finishedProgrammaticScroll() {
        mutableState.update { state ->
            if (!state.cart.showCheckout) state.copy(pageCount = NoCart)
            else state
        }
    }

    fun updatePage(page: ShopPage) {
        mutableState.update { state -> state.copy(page = page) }
    }

    fun pay() {
        updateCart { cart -> cart.clear() }
        updatePage(Shop)
    }

    private fun updateCart(update: (Cart) -> Cart) {
        fun Cart.onCartUpdate() {
            if (!showCheckout) {
                mutableState
                    .update { state -> if (state.page == Cart) state.copy(page = Shop) else state }
            } else {
                mutableState.update { state -> state.copy(pageCount = All) }
            }
        }

        viewModelScope.launch {
            val newCart = cartDataStore.updateData { cart -> update(cart) }
            newCart.onCartUpdate()
        }
    }
}

val Cart.showCheckout
    get() = items.isNotEmpty()

private fun State.updateImage(itemId: ItemId, image: ImageState): State =
    copy(images = images + (itemId to image))

package tcs.app.dev.homework2

import androidx.datastore.core.DataStore
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import tcs.app.dev.homework2.ShopViewModel.State
import tcs.app.dev.homework2.ShopViewModel.UIItem
import tcs.app.dev.homework2.data.Cart
import tcs.app.dev.homework2.data.Cart.Companion.Empty as EmptyCart
import tcs.app.dev.homework2.data.ItemId
import tcs.app.dev.homework2.data.Item
import tcs.app.dev.homework2.data.clear
import tcs.app.dev.homework2.data.getAvailableItems
import tcs.app.dev.homework2.data.getImage
import tcs.app.dev.homework2.data.initializeShop
import tcs.app.dev.homework2.view.ShopPage
import tcs.app.dev.homework2.view.ShopPage.Shop

typealias CartUIItems = List<Pair<UIItem, UInt>>

/**
 * # Homework 4 — Shop ViewModel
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
 *  - Pass `ItemId` values for cart operations. Names and prices belong to `Item` in the shop.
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
        val cart: Cart = EmptyCart,
        val page: ShopPage = Shop
    ) {

        /**
         * TODO: Derive the list of item IDs from `cart.shop`.
         */
        val itemIds: List<ItemId>
            get() = TODO()

        /**
         * TODO: Wrap each item in `cart.shop.items` with its image state from [images].
         * Use [ImageState.Loading] when no result is available yet.
         */
        val uiItems: List<UIItem>
            get() = TODO()

        /**
         * TODO: Use `cart.items`, `cart.shop` and [images] to produce
         *  a list of ([UIItem], amount), defaulting missing image states to [ImageState.Loading].
         */
        val cartUIItems: CartUIItems
            get() = TODO()
    }

    private val mutableState = MutableStateFlow(State())
    val state = mutableState.asStateFlow()

    /**
     * TODO: Collect `cartDataStore.data` and update the cart in the state.
     * Keep images for IDs still in the shop.
     * In a second coroutine, observe `state.map { it.itemIds }.distinctUntilChanged()`
     * and use `collectLatest { itemIds -> loadImages(itemIds) }`.
     * This cancels old image downloads when the catalogue changes.
     */
    init {
        viewModelScope.launch {
            // TODO
        }
    }

    /**
     * TODO: Fetch the shop items using [getAvailableItems] and
     *  update the persisted cart with [Cart.initializeShop].
     * The UI items are derived from the cart; existing images stay in the state.
     */
    fun loadItems() {
        // TODO
    }

    /**
     * TODO: For each item, load its image asynchronously using [getImage].
     *  Publish [ImageState.Loaded] on success and
     *  [ImageState.Failed] on failure. Let coroutine cancellation propagate.
     *
     * Hint: [State.updateImage] can be helpful.
     */
    private suspend fun loadImages(itemIds: List<ItemId>): Unit = coroutineScope {
        itemIds.filterNot { it in state.value.images }.forEach { itemId ->
            launch {
                // TODO
            }
        }
    }

    /**
     * TODO: Use [updateCart] to add [itemId] to the cart
     */
    fun addToCart(itemId: ItemId) {
        // TODO
    }

    /**
     * TODO: Use [updateCart] to change the amount of [itemId] in the cart
     */
    fun updateCart(itemId: ItemId, amount: UInt) {
        // TODO
    }

    /**
     * TODO: Use [updateCart] to remove [itemId] from the cart
     */
    fun removeFromCart(itemId: ItemId) {
        // TODO
    }

    /**
     * Update the page in the state.
     */
    fun updatePage(page: ShopPage) {
        mutableState.update { state -> state.copy(page = page) }
    }

    /**
     * Simulate payment.
     */
    fun pay() {
        updateCart { cart -> cart.clear() }
        updatePage(Shop)
    }

    /**
     * Update the cart in the [cartDataStore].
     */
    private fun updateCart(update: (Cart) -> Cart) {
        viewModelScope.launch {
            cartDataStore.updateData(update)
        }
    }
}

// Here are some useful helpers.

val Cart.showCheckout
    get() = items.isNotEmpty()

private fun State.updateImage(itemId: ItemId, image: ImageState): State =
    copy(images = images + (itemId to image))

package tcs.app.dev.homework2.solution.view

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import tcs.app.dev.homework2.data.ItemId
import tcs.app.dev.homework2.solution.CartUIItems
import tcs.app.dev.homework2.view.CartItemRow
import tcs.app.dev.homework2.view.DismissibleRow
import tcs.app.dev.homework2.view.LoadingBitmapImage

fun LazyListScope.cartList(
    cartUIItems: CartUIItems,
    shape: Shape,
    onRemoveItem: (ItemId) -> Unit = {},
    onUpdateItemAmount: (ItemId, UInt) -> Unit = { _, _ -> }
) {
    items(
        items = cartUIItems,
        key = { (uiItem, _) -> uiItem.item.id }
    ) { (uiItem, amount) ->
        DismissibleRow(
            shape = shape,
            onDismiss = { onRemoveItem(uiItem.item.id) }
        ) {
            CartItemRow(
                item = uiItem.item,
                amount = amount,
                image = { modifier ->
                    LoadingBitmapImage(
                        modifier = modifier,
                        state = uiItem.image,
                        contentDescription = null
                    )
                },
                modifier = Modifier.fillMaxWidth(),
                shape = shape
            ) { amount -> onUpdateItemAmount(uiItem.item.id, amount) }
        }
    }
}

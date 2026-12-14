package tcs.app.dev.homework2.view.full

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.res.stringResource
import tcs.app.dev.R
import tcs.app.dev.homework2.data.Discount
import tcs.app.dev.homework2.data.ItemId
import tcs.app.dev.homework2.data.Shop
import tcs.app.dev.homework2.solution.full.CartUIItems

fun LazyListScope.cartList(
    shop: Shop,
    cartUIItems: CartUIItems,
    cartDiscounts: List<Discount>,
    shape: Shape,
    onRemoveItem: (ItemId) -> Unit = {},
    onRemoveDiscount: (Discount) -> Unit = {},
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

    items(items = cartDiscounts, key = { it.toString() }) { discount ->
        DismissibleRow(
            shape = shape,
            onDismiss = { onRemoveDiscount(discount) }
        ) {
            DiscountRow(
                text = discount.text(shop),
                modifier = Modifier.fillMaxWidth(),
                shape = shape,
                onClick = { onRemoveDiscount(discount) },
                buttonIcon = {
                    Icon(
                        imageVector = Icons.Outlined.Delete,
                        contentDescription = stringResource(R.string.description_remove_from_cart)
                    )
                },
                buttonColors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error,
                    contentColor = MaterialTheme.colorScheme.onError
                )
            )
        }
    }
}

package tcs.app.dev.homework2.solution.view

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import tcs.app.dev.homework2.data.ItemId
import tcs.app.dev.homework2.solution.ShopViewModel.UIItem
import tcs.app.dev.homework2.view.ItemRow
import tcs.app.dev.homework2.view.LoadingBitmapImage

fun LazyListScope.itemList(
    uiItems: List<UIItem>,
    shape: Shape,
    onAddToCart: (ItemId) -> Unit = {}
) {
    items(
        items = uiItems,
        key = { it.item.id }
    ) { uiItem ->
        ItemRow(
            item = uiItem.item,
            image = { modifier ->
                LoadingBitmapImage(
                    modifier = modifier,
                    state = uiItem.image,
                    contentDescription = null
                )
            },
            shape = shape,
            modifier = Modifier.fillMaxWidth()
        ) { onAddToCart(uiItem.item.id) }
    }
}

package tcs.app.dev.homework2.data

import android.graphics.Bitmap
import java.net.URL
import kotlin.Result.Companion.success
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import tcs.app.dev.util.ImageDownloader

suspend fun getAvailableItems(): Result<List<Item>> = withContext(Dispatchers.IO) {
    success(
        listOf(
            Item(ItemId("apple"), "Apple", 60u.cents),
            Item(ItemId("banana"), "Banana", 90u.cents),
            Item(ItemId("golden_fig"), "Golden Fig", 16u.euro + 80u.cents),
            Item(ItemId("bread"), "Bread", 1u.euro + 90u.cents),
            Item(ItemId("chair"), "Chair", 49u.euro + 99u.cents),
            Item(ItemId("computer"), "Computer", 1499u.euro + 99u.cents),
            Item(ItemId("knives"), "Knives", 40u.euro),
            Item(ItemId("onion"), "Onion", 40u.cents),
            Item(ItemId("scissor"), "Scissor", 3u.euro + 50u.cents),
            Item(ItemId("spaghetti"), "Spaghetti", 1u.euro),
            Item(ItemId("table"), "Table", 400u.euro),
            Item(ItemId("tomato"), "Tomato", 50u.cents)
        )
    )
}

suspend fun getAvailableDiscounts(): Result<List<Discount>> = withContext(Dispatchers.IO) {
    success(
        listOf(
            Discount.Fixed(3u.euro),
            Discount.Percentage(10u),
            Discount.Bundle(ItemId("apple"), 5u, 3u),
            Discount.Bundle(ItemId("banana"), 3u, 2u)
        )
    )
}

private const val imageBaseUrl = "https://www.tcs.ifi.lmu.de/user/pages/img/app-dev"

suspend fun getImage(itemId: ItemId): Result<Bitmap> =
    ImageDownloader.TCSAppDevImages.getImage(
        url = URL("${imageBaseUrl}/${itemId.value}.png"),
        targetHeight = 64,
        targetWidth = 64
    )

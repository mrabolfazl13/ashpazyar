package ir.ashpazyar.app.ui.components

/**
 * نقشهٔ عکس‌های آفلاین: هر نوع ظرف به چند فایل در assets/food نگاشت می‌شود.
 *
 * این بخش عمداً هیچ وابستگی اندرویدی ندارد تا در تست‌های JVM قابل بررسی باشد.
 * نام فایل‌ها باید با محتوای assets/food هم‌خوان بماند.
 */
object FoodPhotoSlots {

    val slots: Map<DishKind, List<String>> = mapOf(
        DishKind.RICE to listOf("rice_1", "rice_2", "rice_4"),
        DishKind.STEW to listOf("stew_1", "stew_2", "stew_3", "stew_4"),
        DishKind.KABAB to listOf("kabab_1", "kabab_2", "kabab_4"),
        DishKind.SOUP to listOf("soup_1", "soup_3"),
        DishKind.SALAD to listOf("salad_2", "salad_4"),
        DishKind.DESSERT to listOf("dessert_1", "dessert_2"),
        DishKind.DRINK to listOf("drink_1", "drink_3"),
        DishKind.BREAKFAST to listOf("breakfast_1", "breakfast_3"),
        DishKind.APPETIZER to listOf("appetizer_1", "appetizer_2"),
        DishKind.BREAD to listOf("bread_1"),
        DishKind.PASTA to listOf("pasta_1"),
        DishKind.PIZZA to listOf("pizza_1"),
        DishKind.SEAFOOD to listOf("seafood_1"),
        DishKind.GENERIC to listOf("rice_4", "stew_4", "kabab_1")
    )

    /** انتخاب قطعیِ یک عکس برای دستور، بر پایهٔ نوع ظرف و شناسه. */
    fun slotFor(kind: DishKind, seed: Int): String? {
        val list = slots[kind] ?: return null
        if (list.isEmpty()) return null
        val index = ((seed % list.size) + list.size) % list.size
        return list[index]
    }

    /** همهٔ نام‌های فایل مورد انتظار، برای بررسی هم‌خوانی با assets. */
    fun allSlots(): List<String> = slots.values.flatten()
}

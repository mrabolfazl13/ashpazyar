package ir.ashpazyar.app.ui.components

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class FoodPhotoSlotsTest {

    @Test
    fun everyDishKindHasAtLeastOnePhoto() {
        for (kind in DishKind.entries) {
            val list = FoodPhotoSlots.slots[kind]
            assertNotNull("no photo slot registered for $kind", list)
            assertTrue("empty photo list for $kind", !list.isNullOrEmpty())
        }
    }

    @Test
    fun slotSelectionIsDeterministic() {
        for (kind in DishKind.entries) {
            val first = FoodPhotoSlots.slotFor(kind, 42)
            val second = FoodPhotoSlots.slotFor(kind, 42)
            assertEquals(first, second)
        }
    }

    @Test
    fun slotSelectionHandlesNegativeSeeds() {
        for (seed in -50..50) {
            val slot = FoodPhotoSlots.slotFor(DishKind.RICE, seed)
            assertNotNull("null slot for seed $seed", slot)
            assertTrue("unexpected slot $slot", slot!! in FoodPhotoSlots.slots.getValue(DishKind.RICE))
        }
    }

    @Test
    fun slotNamesAreUniqueWithinEachKind() {
        // عکسها میتوانند بین دو نوع ظرف مشترک باشند (مثلاً برنج هم با غذای عمومی)،
        // ولی نباید درون یک نوع تکرار شوند.
        for ((kind, list) in FoodPhotoSlots.slots) {
            assertEquals("duplicate photo slot in $kind", list.size, list.toSet().size)
        }
    }

    @Test
    fun differentSeedsSpreadAcrossAvailablePhotos() {
        val seen = (0 until 40).mapNotNull { FoodPhotoSlots.slotFor(DishKind.STEW, it) }.toSet()
        assertTrue("expected several distinct stew photos, got $seen", seen.size > 1)
    }
}

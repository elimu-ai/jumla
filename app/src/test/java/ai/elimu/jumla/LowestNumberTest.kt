package ai.elimu.jumla

import ai.elimu.model.v2.gson.content.NumberGson
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class LowestNumberTest {

    @Test
    fun returnsNumberWithLowestValue() {
        val numberGsons = listOf(number(3), number(1), number(2))

        assertEquals(1, lowestNumber(numberGsons)?.value)
    }

    @Test
    fun returnsNullForEmptyList() {
        assertNull(lowestNumber(emptyList()))
    }

    private fun number(value: Int) = NumberGson().also { it.value = value }
}

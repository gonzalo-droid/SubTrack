package com.gondroid.subtrack.core.util

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class AmountInputTest {
    @Test fun acceptsDotOrComma() {
        assertEquals("45.90", amountInputOrNull("45.90"))
        assertEquals("45.90", amountInputOrNull("45,90"))
        assertEquals("", amountInputOrNull(""))
    }

    @Test fun rejectsWhatIsNotAnAmount() {
        assertNull(amountInputOrNull("4.5.9"))
        assertNull(amountInputOrNull("4,5.9"))
        assertNull(amountInputOrNull("S/ 45"))
        assertNull(amountInputOrNull("-4"))
    }
}

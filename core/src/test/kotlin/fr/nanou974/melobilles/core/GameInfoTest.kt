package fr.nanou974.melobilles.core

import kotlin.test.Test
import kotlin.test.assertEquals

class GameInfoTest {
    @Test
    fun theBoardHasSevenSlots() {
        assertEquals(7, GameInfo.BOARD_SLOTS)
    }

    @Test
    fun theCurrencyIsTheBillet() {
        assertEquals("Billet", GameInfo.CURRENCY)
    }
}

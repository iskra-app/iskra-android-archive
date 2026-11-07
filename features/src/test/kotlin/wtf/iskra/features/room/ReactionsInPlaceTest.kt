package wtf.iskra.features.room

import wtf.iskra.core.timeline.MessageReaction
import kotlin.test.Test
import kotlin.test.assertEquals

class ReactionsInPlaceTest {
    private fun reaction(key: String, count: Int = 1) = MessageReaction(key, count, isMine = false)

    @Test
    fun aLeavingOneKeepsItsPlace() {
        val shown = listOf(reaction("a"), reaction("b"), reaction("c"))
        val current = listOf(reaction("a"), reaction("c"))
        assertEquals(shown, reactionsInPlace(shown, current))
    }

    @Test
    fun theLastOneStaysUntilItIsGone() {
        val shown = listOf(reaction("a"))
        assertEquals(shown, reactionsInPlace(shown, emptyList()))
    }

    @Test
    fun aNewOneGoesWhereTheStoreSays() {
        val current = listOf(reaction("a"), reaction("b"))
        assertEquals(current, reactionsInPlace(listOf(reaction("a")), current))
    }

    @Test
    fun aFreshCountWins() {
        assertEquals(listOf(reaction("a", 2)), reactionsInPlace(listOf(reaction("a", 1)), listOf(reaction("a", 2))))
    }

    @Test
    fun aSecondPassChangesNothing() {
        val shown = listOf(reaction("a"), reaction("b"), reaction("c"), reaction("d"))
        val current = listOf(reaction("b"), reaction("e"))
        val once = reactionsInPlace(shown, current)
        assertEquals(once, reactionsInPlace(once, current))
    }
}

package wtf.iskra.design

import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ReactionClusterTest {
    @Test
    fun anEmojisTiltIsBoundedAndStaysPut() {
        val seeds = (0 until 200).map { "\$event$it👍" }
        val tilts = seeds.map(Theme.Reaction::tilt)
        assertTrue(tilts.all { abs(it) <= Theme.Reaction.MAX_TILT })
        assertTrue(tilts.toSet().size > 10)
        assertEquals(tilts, seeds.map(Theme.Reaction::tilt))
    }

    @Test
    fun theTiltMatchesIos() {
        // FNV-1a по UTF-8, посчитано независимо по формуле `Theme.Reaction.tilt(for:)`.
        assertEquals(TILT_OF_EVENT, Theme.Reaction.tilt("\$event0👍"))
        assertEquals(TILT_OF_A, Theme.Reaction.tilt("a"))
    }

    @Test
    fun aRunStartsFromTheCornerOfItsSide() {
        assertEquals(4, reactionRunStart(isOwn = true, width = 100, run = 30, inset = 4))
        assertEquals(66, reactionRunStart(isOwn = false, width = 100, run = 30, inset = 4))
    }

    @Test
    fun aLongRunGoesPastTheFarEdge() {
        assertEquals(-50, reactionRunStart(isOwn = true, width = 100, run = 150, inset = 4))
        assertEquals(0, reactionRunStart(isOwn = false, width = 100, run = 150, inset = 4))
    }

    private companion object {
        const val TILT_OF_EVENT = -3f
        const val TILT_OF_A = -14f
    }
}

package wtf.iskra.features.room

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import wtf.iskra.core.timeline.Message
import wtf.iskra.core.timeline.MessageKind
import wtf.iskra.core.timeline.MessageReaction
import wtf.iskra.design.IskraTheme
import java.time.Instant
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

/** Кружки на настоящем пузыре: нажатие за его границей, TalkBack, первая и последняя реакция. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [36], qualifiers = "ru-w360dp-h640dp-xhdpi")
class BubbleReactionsTest {
    @get:Rule
    val compose = createComposeRule()

    private val thumb = MessageReaction("👍", 1, isMine = false)
    private val plain = Message(
        id = "\$one", kind = MessageKind.Text("Привет"), senderId = "@a:x", senderName = "Аня",
        senderAvatarUrl = null, isOwn = false, timestamp = Instant.EPOCH, delivery = null,
    )
    private var message by mutableStateOf(plain)
    private val pressed = mutableListOf<String>()

    private fun show(first: Message) {
        message = first
        compose.setContent {
            IskraTheme {
                Surface { Column { Bubble(message, showsSender = true, onReact = { pressed += it }, onReply = {}, onEdit = {}, onDelete = {}) } }
            }
        }
    }

    /** С остановленными часами снимок сам не применится. */
    private fun change(to: Message) {
        message = to
        Snapshot.sendApplyNotifications()
    }

    private fun pixels() = compose.onRoot().captureToImage().toPixelMap().let { p ->
        List(p.width * p.height) { p[it % p.width, it / p.width] }
    }

    private fun circle() = compose.onNodeWithContentDescription("👍 1")

    @Test
    fun aPressOnTheHangingCircleIsTheCircles() {
        show(plain.copy(reactions = listOf(thumb)))
        circle().performClick()
        assertEquals(listOf("👍"), pressed)
    }

    @Test
    fun theMessageStaysOneSentenceBesideAPressableCircle() {
        show(plain.copy(reactions = listOf(thumb)))
        val press = SemanticsMatcher.keyIsDefined(SemanticsActions.OnClick)
        circle().assert(press)
        compose.onNodeWithContentDescription("Привет", substring = true).assert(press.not())
    }

    @Test
    fun theFirstOneArrivesInTheRowThatIsAlreadyThere() {
        show(plain)
        compose.mainClock.autoAdvance = false
        change(plain.copy(reactions = listOf(thumb)))
        compose.mainClock.advanceTimeByFrame()
        compose.mainClock.advanceTimeByFrame()
        val arriving = pixels().size
        compose.mainClock.advanceTimeBy(SETTLED)
        val settled = pixels().size
        // Высота догоняет реакцию, а не прыгает к ней в первом же кадре.
        assertTrue(arriving < settled, "$arriving < $settled")
        circle().assertExists()
    }

    @Test
    fun theLastOneLeavesAndLeavesNothing() {
        show(plain)
        val untouched = pixels()
        compose.mainClock.autoAdvance = false
        change(plain.copy(reactions = listOf(thumb)))
        compose.mainClock.advanceTimeBy(SETTLED)
        assertNotEquals(untouched, pixels())
        change(plain)
        compose.mainClock.advanceTimeByFrame()
        compose.mainClock.advanceTimeByFrame()
        // Для скринридера уже ушла, хотя на экране ещё докатывается.
        compose.onAllNodesWithContentDescription("👍 1").assertCountEquals(0)
        val leaving = pixels()
        assertNotEquals(untouched, leaving)
        compose.mainClock.advanceTimeBy(SETTLED)
        val gone = pixels()
        assertEquals(untouched, gone)
    }

    private companion object {
        const val SETTLED = 1000L
    }
}

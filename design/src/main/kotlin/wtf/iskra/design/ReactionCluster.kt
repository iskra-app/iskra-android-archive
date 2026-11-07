package wtf.iskra.design

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.Constraints
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * Эмодзи сообщения вдоль подножия его пузыря (`ReactionCluster`): от правого нижнего угла под чужим,
 * от левого под своим.
 *
 * Лежит поверх пузыря и отвечает его же размером, поэтому пузырь формы не меняет. Отступы между
 * эмодзи — в [reactionSlot]. Когда их больше, чем пузырь широк, ряд уходит за дальний край, в пустую
 * сторону строки.
 */
@Composable
fun ReactionCluster(isOwn: Boolean, modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Layout(content, modifier) { measurables, constraints ->
        val slots = measurables.map { it.measure(Constraints()) }
        val inset = (Theme.Reaction.edgeInset - Theme.Spacing.tight / 2).roundToPx()
        val bottom = constraints.maxHeight + Theme.Reaction.overhang.roundToPx()
        layout(constraints.maxWidth, constraints.maxHeight) {
            var x = reactionRunStart(isOwn, constraints.maxWidth, slots.sumOf { it.width }, inset)
            slots.forEach { slot ->
                slot.placeRelative(x, bottom - slot.height)
                x += slot.width
            }
        }
    }
}

/** С какого x начинается ряд шириной [run] на пузыре шириной [width]. */
internal fun reactionRunStart(isOwn: Boolean, width: Int, run: Int, inset: Int): Int =
    if (isOwn) min(inset, width - run) else max(width - inset, run) - run

/**
 * Место одной реакции в [ReactionCluster]. [presence] — насколько она здесь: от
 * [Theme.Reaction.SCALE_FROM] до единицы. Вместе с масштабом растёт и занятая ширина, поэтому
 * соседи разъезжаются той же пружиной. Читается на раскладке и размещении, без рекомпозиции.
 * Половина зазора с каждой стороны: уходящей реакции нечего оставлять после себя.
 */
fun Modifier.reactionSlot(leaving: Boolean, presence: () -> Float): Modifier = layout { measurable, constraints ->
    val content = measurable.measure(constraints)
    val full = content.width + Theme.Spacing.tight.roundToPx()
    val width = max(0, (full * presence()).roundToInt())
    layout(width, content.height) {
        content.placeRelativeWithLayer((width - content.width) / 2, 0) {
            val shown = presence()
            scaleX = shown
            scaleY = shown
            // Гаснет только уходя: прячет последнюю крупинку кружка.
            if (leaving) alpha = shown.coerceIn(0f, 1f)
        }
    }
}

package net.wapic.wpcmod.config.components.slider

import io.github.notenoughupdates.moulconfig.GuiTextures
import io.github.notenoughupdates.moulconfig.common.IMinecraft
import io.github.notenoughupdates.moulconfig.common.KeyboardConstants
import io.github.notenoughupdates.moulconfig.common.text.StructuredText
import io.github.notenoughupdates.moulconfig.gui.GuiComponent
import io.github.notenoughupdates.moulconfig.gui.GuiImmediateContext
import io.github.notenoughupdates.moulconfig.gui.KeyboardEvent
import io.github.notenoughupdates.moulconfig.gui.MouseEvent
import io.github.notenoughupdates.moulconfig.observer.GetSetter
import net.minecraft.util.Mth.clamp
import kotlin.math.round
import kotlin.math.roundToInt

class SliderComponentWithText(
	val value: GetSetter<Float>,
	val minValue: Float,
	val maxValue: Float,
	val minStep: Float
) : GuiComponent() {
	var clicked: Boolean = false

	override fun getWidth(): Int {
		return 64
	}

	override fun getHeight(): Int {
		return 28
	}

	override fun render(context: GuiImmediateContext) {
		if (clicked) {
			setValueFromContext(context)
		}

		val fr = IMinecraft.INSTANCE.defaultFontRenderer
		val sliderHeight = (height / 2f) - 2f

		context.renderContext.drawTexturedRect(
			GuiTextures.TOGGLE_BAR,
			0f,
			sliderHeight,
			context.width.toFloat(),
			sliderHeight
		)

		val value: Float = value.get()
		val sliderPosition =
			((value.coerceIn(minValue..maxValue) - minValue) / (maxValue - minValue) * context.width).toInt()

		context.renderContext.drawTexturedRect(
			GuiTextures.SLIDER_BUTTON,
			sliderPosition - 4f,
			sliderHeight,
			8f,
			sliderHeight,
		)

		val text = StructuredText.of(value.toString().removeSuffix(".0"))
		context.renderContext.drawStringCenteredScaledMaxWidth(
			text,
			fr,
			sliderPosition.toFloat(),
			sliderHeight - 4f,
			true,
			16,
			0xAEFBAD
		)
	}

	fun setValueFromContext(context: GuiImmediateContext) {
		val v: Float = context.mouseX * (maxValue - minValue) / (context.width) + minValue
		val newValue = (clamp(v, minValue, maxValue) / minStep).roundToInt() * minStep
		value.set(round(newValue * 100) / 100)
	}

	override fun mouseEvent(mouseEvent: MouseEvent, context: GuiImmediateContext): Boolean {
		if (!context.renderContext.isMouseButtonDown(IMinecraft.INSTANCE.mouseConstants.left())) clicked = false
		if (context.isHovered && mouseEvent is MouseEvent.Click && mouseEvent.mouseState && mouseEvent.mouseButton == IMinecraft.INSTANCE.mouseConstants.left()) {
			clicked = true
		}
		if (clicked) {
			setValueFromContext(context)
			return true
		}
		return false
	}

	override fun keyboardEvent(event: KeyboardEvent, context: GuiImmediateContext): Boolean {
		if (event is KeyboardEvent.KeyPressed && context.isHovered && event.pressed) {
			when (event.keycode) {
				KeyboardConstants.left -> {
					val newValue = clamp(value.get() - minStep, minValue, maxValue)
					value.set(round(newValue * 100) / 100)
					return true
				}

				KeyboardConstants.right -> {
					val newValue = clamp(value.get() + minStep, minValue, maxValue)
					value.set(round(newValue * 100) / 100)
					return true
				}
			}
		}
		return super.keyboardEvent(event, context)
	}
}
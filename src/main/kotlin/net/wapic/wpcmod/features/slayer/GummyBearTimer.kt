package net.wapic.wpcmod.features.slayer

import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.client.gui.screens.Screen
import net.minecraft.client.gui.screens.inventory.ContainerScreen
import net.minecraft.network.chat.Component
import net.minecraft.util.CommonColors
import net.minecraft.world.inventory.ChestMenu
import net.minecraft.world.item.Items
import net.wapic.wpcmod.WpcMod
import net.wapic.wpcmod.events.GuiEvents
import net.wapic.wpcmod.hud.SimpleHudElement
import net.wapic.wpcmod.util.RunOnStartup
import net.wapic.wpcmod.util.MC
import net.wapic.wpcmod.util.lore
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo

object GummyBearTimer : SimpleHudElement("Gummy Bear Timer", 110, 11) {

	private val config get() = WpcMod.config.slayer
	override val isEnabled: Boolean get() = config.gummyBearTimer.enable

	private const val GUMMY_BEAR_LENGTH = 3_600_000
	private const val GUMMY_BEAR_MESSAGE = "You ate a Re-heated Gummy Polar Bear!"

	private var endTime: Long = -1

	private var handledScreen: ChestMenu? = null

	@RunOnStartup
	fun init() {
		ClientReceiveMessageEvents.GAME.register(::onMessageReceived)
		GuiEvents.OPEN.register(::onScreenInit)
		GuiEvents.RENDER.register(::onScreenRender)
	}

	private fun onMessageReceived(message: Component, actionBar: Boolean) {
		if (actionBar) return
		if (message.string == GUMMY_BEAR_MESSAGE) {
			if (endTime < 0)
				endTime = System.currentTimeMillis() + GUMMY_BEAR_LENGTH
			else
				endTime += GUMMY_BEAR_LENGTH
		}
	}

	fun onScreenInit(screen: Screen) {
		if (!isEnabled && screen.title.string != "Active Effects") return
		handledScreen = (screen as? ContainerScreen)?.menu
	}

	private fun onScreenRender(
		screen: Screen,
		drawContext: GuiGraphicsExtractor,
		mouseX: Int,
		mouseY: Int,
		deltaTicks: Float,
		cir: CallbackInfo
	) {
		if (!isEnabled && screen.title.string != "Active Effects") return

		handledScreen?.container?.takeIf { it.containerSize >= 54 }?.let {
			it.withIndex().forEach { (i, stack) ->
				if (i in 9..44 && stack.item == Items.POTION && stack.customName?.string?.contains("Smoldering Polarization") == true) {
					val remaining = stack.lore.find { line -> line.string.startsWith("Remaining: ") }?.string?.replace("Remaining: ", "") ?: return
					val seconds = convertTimeToSeconds(remaining)
					endTime = System.currentTimeMillis() + seconds*1000
				}
			}
		}
	}

	override fun render(drawContext: GuiGraphicsExtractor, deltaTicks: Float) {
		if (!isEnabled) return

		val timeLeft = ((endTime - System.currentTimeMillis()) / 1000).toInt()
		if (timeLeft < 0) {
			if (endTime.toInt() != -1) endTime = -1
			if (!config.gummyBearTimer.showExpired) return
		}

		val matrixStack = drawContext.pose()
		matrixStack.pushMatrix()
		applyTransformations(matrixStack)

		val s = if (timeLeft < 0) "§cDepleted" else convertSecondsToTime(timeLeft)
		drawContext.text(MC.font, "§fGummy Bear: §a${s}", 0, 0, CommonColors.WHITE)

		matrixStack.popMatrix()
	}

	fun convertSecondsToTime(seconds: Int): String {
		val hours = (seconds / 3600)
		val minutes = (seconds % 3600) / 60
		val remainingSeconds = seconds % 60
		return String.format("%02d:%02d:%02d", hours, minutes, remainingSeconds)
	}

	fun convertTimeToSeconds(time: String): Int {
		var multiplier = 1

		return time.split(":")
			.reversed()
			.sumOf {
				val seconds = it.toInt() * multiplier
				multiplier *= 60
				seconds
			}
	}
}

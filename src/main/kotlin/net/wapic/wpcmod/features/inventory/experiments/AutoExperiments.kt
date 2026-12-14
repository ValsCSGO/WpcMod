package net.wapic.wpcmod.features.inventory.experiments

import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.client.gui.screens.Screen
import net.minecraft.client.gui.screens.inventory.ContainerScreen
import net.minecraft.world.Container
import net.minecraft.world.inventory.ChestMenu
import net.minecraft.world.inventory.ContainerInput
import net.minecraft.world.item.Items
import net.wapic.wpcmod.WpcMod
import net.wapic.wpcmod.events.GuiEvents
import net.wapic.wpcmod.util.Island
import net.wapic.wpcmod.util.MC
import net.wapic.wpcmod.util.RunOnStartup
import net.wapic.wpcmod.util.Utils
import com.mojang.blaze3d.platform.InputConstants
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo

object AutoExperiments {

	private val config get() = WpcMod.config.inventory.experiments

	private var currentExperiment = ExperimentType.NONE

	private var ultrasequencerOrder = HashMap<Int, Int>()
	private val chronomatronOrder = ArrayList<Int>(28)

	private var hasAdded = false
	private var lastAdded = 0

	private var clicks = 0
	private var lastClickTime = 0L

	private var handledScreen: ChestMenu? = null

	private val ultraSequenceItems = listOf(
		Items.DYE.white,
		Items.DYE.brown,
		Items.DYE.black,
		Items.DYE.blue,
		Items.DYE.gray,
		Items.DYE.lightGray,
		Items.BONE_MEAL,
		Items.LAPIS_LAZULI,
		Items.DYE.red,
		Items.DYE.green,
		Items.DYE.cyan,
		Items.DYE.lightBlue,
		Items.DYE.lime,
		Items.DYE.magenta,
		Items.DYE.orange,
		Items.DYE.pink,
		Items.DYE.purple,
		Items.DYE.yellow
	)

	@RunOnStartup
	fun init() {
		GuiEvents.OPEN.register(::onScreenInit)
		GuiEvents.RENDER.register(::onScreenRender)
	}

	private fun reset() {
		currentExperiment = ExperimentType.NONE
		ultrasequencerOrder.clear()
		chronomatronOrder.clear()
		hasAdded = false
		lastAdded = 0
	}

	private fun onScreenInit(screen: Screen) {
		reset()

		if (Utils.getLocation() != Island.PRIVATE_ISLAND || !config.autoExperiments) return
		handledScreen = (screen as? ContainerScreen)?.menu ?: return

		currentExperiment = when {
			screen.title.string.startsWith("Chronomatron") -> ExperimentType.CHRONOMATRON
			screen.title.string.startsWith("Ultrasequencer") -> ExperimentType.ULTRASEQUENCER
			else -> ExperimentType.NONE
		}
	}

	private fun onScreenRender(
		screen: Screen,
		drawContext: GuiGraphicsExtractor,
		mouseX: Int,
		mouseY: Int,
		deltaTicks: Float,
		cir: CallbackInfo
	) {
		if (Utils.getLocation() != Island.PRIVATE_ISLAND || !config.autoExperiments) return

		handledScreen?.container?.takeIf { it.containerSize >= 54 }?.let {
			when (currentExperiment) {
				ExperimentType.CHRONOMATRON -> solveChronomatron(it)
				ExperimentType.ULTRASEQUENCER -> solveUltrasequencer(it)
				else -> return
			}
		}
	}

	private fun solveChronomatron(inventory: Container) {
		if (inventory.getItem(49).item == Items.GLOWSTONE && !inventory.getItem(lastAdded).hasFoil()) {
			hasAdded = false
			if (config.autoClose && chronomatronOrder.size > 11 - config.serumCount) MC.screen?.onClose()
		}

		if (!hasAdded && inventory.getItem(49).item == Items.CLOCK) {
			inventory.withIndex().find { (i, stack) -> i in 9..44 && stack.hasFoil() }?.let {
				chronomatronOrder.add(it.index)
				lastAdded = it.index
				hasAdded = true
				clicks = 0
			}
		}

		if (hasAdded && inventory.getItem(49).item == Items.CLOCK && chronomatronOrder.size > clicks && System.currentTimeMillis() - lastClickTime > config.clickDelay) {
			handledScreen?.let {
				MC.clickSlot(
					it.containerId,
					chronomatronOrder[clicks],
					InputConstants.MOUSE_BUTTON_MIDDLE,
					ContainerInput.CLONE
				)
				lastClickTime = System.currentTimeMillis()
				clicks++
			}
		}
	}

	private fun solveUltrasequencer(inventory: Container) {
		if (inventory.getItem(49).item == Items.CLOCK) hasAdded = false

		if (!hasAdded && inventory.getItem(49).item == Items.GLOWSTONE) {
			if (inventory.getItem(44).item == Items.AIR) return
			ultrasequencerOrder.clear()
			inventory.withIndex().forEach { (i, stack) ->
				if (i in 9..44 && ultraSequenceItems.contains(stack.item)) ultrasequencerOrder[stack.count - 1] = i
			}
			hasAdded = true
			clicks = 0
			if (config.autoClose && ultrasequencerOrder.size > 9 - config.serumCount) MC.screen?.onClose()
		}

		if (inventory.getItem(49).item == Items.CLOCK && ultrasequencerOrder.contains(clicks) && System.currentTimeMillis() - lastClickTime > config.clickDelay) {
			handledScreen?.let {
				ultrasequencerOrder[clicks]?.let { slot ->
					MC.clickSlot(it.containerId, slot, InputConstants.MOUSE_BUTTON_MIDDLE, ContainerInput.CLONE)
				}
				lastClickTime = System.currentTimeMillis()
				clicks++
			}
		}
	}

	private enum class ExperimentType {
		CHRONOMATRON,
		ULTRASEQUENCER,
		NONE
	}
}
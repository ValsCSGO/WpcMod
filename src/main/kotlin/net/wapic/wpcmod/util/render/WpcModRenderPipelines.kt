package net.wapic.wpcmod.util.render

import com.mojang.blaze3d.vertex.DefaultVertexFormat
import com.mojang.renderpearl.api.pipeline.BlendFunction
import com.mojang.renderpearl.api.pipeline.ColorTargetState
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology
import com.mojang.renderpearl.api.pipeline.RenderPipeline
import net.minecraft.client.renderer.RenderPipelines
import net.minecraft.client.renderer.rendertype.LayeringTransform
import net.minecraft.client.renderer.rendertype.RenderSetup
import net.minecraft.client.renderer.rendertype.RenderType
import net.wapic.wpcmod.WpcMod
import java.util.*

object WpcModRenderPipelines {

	val LINES: RenderPipeline = RenderPipelines.register(
		RenderPipeline.builder(RenderPipelines.LINES_SNIPPET)
			.withLocation(WpcMod.Identifier("pipeline/wpcmod_lines"))
			.withColorTargetState(ColorTargetState.DEFAULT)
			.withDepthStencilState(Optional.empty())
			.build()
	)

	val LINES_TYPE: RenderType = RenderType.create(
		"wpcmod_lines",
		RenderSetup.builder(LINES)
			.setLayeringTransform(LayeringTransform.VIEW_OFFSET_Z_LAYERING)
			.createRenderSetup()
	)

	val QUADS: RenderPipeline = RenderPipelines.register(
		RenderPipeline.builder(RenderPipelines.MATRICES_FOG_SNIPPET)
			.withLocation(WpcMod.Identifier("pipeline/wpcmod_quads"))
			.withVertexShader("core/position_color")
			.withFragmentShader("core/position_color")
			.withVertexBinding(0, DefaultVertexFormat.POSITION_COLOR)
			.withPrimitiveTopology(PrimitiveTopology.QUADS)
			.withColorTargetState(ColorTargetState(BlendFunction.TRANSLUCENT))
			.withDepthStencilState(Optional.empty())
			.withCull(false)
			.build()
	)

	val QUADS_TYPE: RenderType = RenderType.create(
		"wpcmod_quads",
		RenderSetup.builder(QUADS)
			.sortOnUpload()
			.setLayeringTransform(LayeringTransform.VIEW_OFFSET_Z_LAYERING)
			.createRenderSetup()
	)

	val TEXT: RenderPipeline = RenderPipelines.register(
		RenderPipeline.builder(RenderPipelines.WORLD_TEXT_SNIPPET)
			.withLocation(WpcMod.Identifier("pipeline/wpcmod_text"))
			.withVertexShader("core/text")
			.withFragmentShader("core/text")
			.withShaderDefine("IS_SEE_THROUGH")
			.withDepthStencilState(Optional.empty())
			.build()
	)

	val GUI_CUSTOM: RenderPipeline = RenderPipelines.register(
		RenderPipeline.builder(RenderPipelines.GUI_TEXTURED_SNIPPET)
			.withLocation(WpcMod.Identifier("pipeline/wpcmod_gui_rounded"))
			.withVertexShader(WpcMod.Identifier("core/rendertype_rr"))
			.withFragmentShader(WpcMod.Identifier("core/rendertype_rr"))
			.withColorTargetState(ColorTargetState(BlendFunction.TRANSLUCENT))
			.withVertexBinding(0, CustomVertexFormat.ROUNDED_RECTANGLE)
			.withPrimitiveTopology(PrimitiveTopology.QUADS)
			.withCull(true)
			.build()
	)
}
package net.wapic.wpcmod.util.render.renderer

import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.blaze3d.vertex.VertexConsumer
import com.mojang.renderpearl.api.pipeline.RenderPipeline
import net.minecraft.client.Camera
import net.wapic.wpcmod.util.render.state.RenderState

interface Renderer<S : RenderState> {

	val pipeline: RenderPipeline
	fun submit(state: S, pose: PoseStack.Pose, camera: Camera, consumer: VertexConsumer)
}
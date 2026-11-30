package io.github.profetgit.veinminer.client.render;

//? if >=1.21.11 {
import com.mojang.blaze3d.vertex.PoseStack;
import io.github.profetgit.veinminer.core.StandKeys;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.MovingBlockRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ColorResolver;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;

/**
 * Draws a chain stand-in as a moving block over the real level, the way a piston draws the block it moves. Terrain's own
 * mesher then lights it: the same face shading, ambient occlusion, neighbour light and tint as the chunk mesh that showed the
 * block a tick before, and under a shader pack the same program (Iris maps the moving-block pipelines to its terrain
 * program), so the swap from the real block shows no colour step. {@link ShaderPack} adds the block id Iris gives chunk
 * meshes, so an ore keeps its pack's glow (26.2+).
 */
public final class StandDraw extends MovingBlockRenderState {
    private ClientLevel world;

    /**
     * @param origin the pose's origin: the block's corner (block display) or its centre (item display)
     * @param cell the mark of the stand-in (the cell it stands in, so the block is that far back)
     * @return false when there is no level or block (the vanilla path draws it)
     */
    public static boolean submit(BlockState block, double x, double y, double z, int mark, boolean centred, PoseStack poseStack,
                                 SubmitNodeCollector collector, int outlineColor) {
        ClientLevel level = Minecraft.getInstance().level;
        if (block == null || level == null || block.isAir()) return false;
//? if <26.2 {
/*        // a moving block has no shader-pack block id here (no ore glow): under a pack the display entity stays
        if (ShaderPack.active()) return false;
*///?}
        int[] n = StandKeys.cell(mark);
        BlockPos pos = BlockPos.containing(Math.round(x) - n[0] + 0.5, Math.round(y) - n[1] + 0.5, Math.round(z) - n[2] + 0.5);
        StandDraw s = new StandDraw();
        s.world = level;
        s.blockPos = pos;
        s.randomSeedPos = pos;
        s.blockState = block;
        s.biome = level.getBiome(pos);
//? if >=26.1 {
        s.cardinalLighting = level.cardinalLighting();
        s.lightEngine = level.getLightEngine();
//?} else {
/*        s.level = level;
*///?}
        poseStack.pushPose();
        if (centred) poseStack.translate(-0.5f, -0.5f, -0.5f);
//? if >=26.2 {
        collector.submitMovingBlock(poseStack, s, outlineColor);
//?} else {
/*        collector.submitMovingBlock(poseStack, s);
*///?}
        poseStack.popPose();
        return true;
    }

    @Override
    public BlockState getBlockState(BlockPos pos) {
        return pos.equals(this.blockPos) ? this.blockState : world.getBlockState(pos);
    }

    @Override
    public FluidState getFluidState(BlockPos pos) {
        return getBlockState(pos).getFluidState();
    }

    @Override
    public int getBlockTint(BlockPos pos, ColorResolver color) {
        return world.getBlockTint(pos, color);
    }

    @Override
    public int getHeight() {
        return world.getHeight();
    }

    @Override
    public int getMinY() {
        return world.getMinY();
    }
}
//?} else {
/*import com.mojang.blaze3d.vertex.PoseStack;
import io.github.profetgit.veinminer.core.StandKeys;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.ColorResolver;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.lighting.LevelLightEngine;
import net.minecraft.world.level.material.FluidState;

/^*
 * Draws a chain stand-in over the real level, the way a piston draws the block it moves: the same face shading, ambient
 * occlusion, neighbour light and tint as the chunk mesh that showed the block a tick before, so the swap from the real block
 * shows no colour step.
 ^/
public final class StandDraw implements BlockAndTintGetter {
    private final ClientLevel level;
    private final BlockPos pos;
    private final BlockState block;

    private StandDraw(ClientLevel level, BlockPos pos, BlockState block) {
        this.level = level;
        this.pos = pos;
        this.block = block;
    }

    /^*
     * @param origin the pose's origin: the block's corner (block display) or its centre (item display)
     * @param cell the mark of the stand-in (the cell it stands in, so the block is that far back)
     * @return false when there is no level or block model (the vanilla path draws it)
     ^/
    public static boolean submit(BlockState block, double x, double y, double z, int mark, boolean centred, PoseStack poseStack,
                                 MultiBufferSource buffers) {
        ClientLevel level = Minecraft.getInstance().level;
        // under a shader pack a moving block has no block id here (no ore glow): the display entity stays
        if (block == null || level == null || block.isAir() || block.getRenderShape() != RenderShape.MODEL || ShaderPack.active()) return false;
        int[] n = StandKeys.cell(mark);
        BlockPos pos = BlockPos.containing(Math.round(x) - n[0] + 0.5, Math.round(y) - n[1] + 0.5, Math.round(z) - n[2] + 0.5);
        // all quads share one buffer, also a model's see-through overlay: opaque pixels look the same in the cutout layer
        RenderType type = ItemBlockRenderTypes.getMovingBlockRenderType(block);
        if (type == RenderType.solid()) type = RenderType.cutoutMipped();
        poseStack.pushPose();
        if (centred) poseStack.translate(-0.5f, -0.5f, -0.5f);
        Minecraft.getInstance().getBlockRenderer().renderBatched(block, pos, new StandDraw(level, pos, block), poseStack,
            buffers.getBuffer(type), false, RandomSource.create());
        poseStack.popPose();
        return true;
    }

    @Override
    public BlockState getBlockState(BlockPos p) {
        return p.equals(pos) ? block : level.getBlockState(p);
    }

    @Override
    public FluidState getFluidState(BlockPos p) {
        return getBlockState(p).getFluidState();
    }

    @Override
    public BlockEntity getBlockEntity(BlockPos p) {
        return null;
    }

    @Override
    public float getShade(Direction direction, boolean shade) {
        return level.getShade(direction, shade);
    }

    @Override
    public LevelLightEngine getLightEngine() {
        return level.getLightEngine();
    }

    @Override
    public int getBlockTint(BlockPos p, ColorResolver color) {
        return level.getBlockTint(p, color);
    }

    @Override
    public int getHeight() {
        return level.getHeight();
    }

    @Override
    public int getMinBuildHeight() {
        return level.getMinBuildHeight();
    }
}
*///?}

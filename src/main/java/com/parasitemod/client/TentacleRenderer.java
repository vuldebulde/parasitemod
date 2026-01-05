package com.parasitemod.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.parasitemod.infection.InfectionHelper;
import com.parasitemod.infection.MutationTier;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.joml.Matrix4f;

import java.util.Random;

/**
 * Renders animated tentacles on infected mobs
 * Phase 3+: Infected mobs grow tentacles
 * Phase 5: Everything has tentacles
 */
@OnlyIn(Dist.CLIENT)
public class TentacleRenderer {

    private static final Random RANDOM = new Random();

    // Tentacle configuration by tier
    private static final int[] TENTACLE_COUNT = {
        0,  // HEALTHY - no tentacles
        0,  // EXPOSED - no tentacles
        0,  // INFECTED - no tentacles
        2,  // MUTATING - 2 small tentacles
        4,  // TRANSFORMED - 4 medium tentacles
        8   // FULLY_PARASITIC - 8 large tentacles
    };

    private static final float[] TENTACLE_LENGTH = {
        0.0f,  // HEALTHY
        0.0f,  // EXPOSED
        0.0f,  // INFECTED
        0.5f,  // MUTATING - small
        1.0f,  // TRANSFORMED - medium
        1.5f   // FULLY_PARASITIC - large
    };

    private static final float[] TENTACLE_WIDTH = {
        0.0f,   // HEALTHY
        0.0f,   // EXPOSED
        0.0f,   // INFECTED
        0.05f,  // MUTATING - thin
        0.08f,  // TRANSFORMED - medium
        0.12f   // FULLY_PARASITIC - thick
    };

    /**
     * Render tentacles on an entity
     * Call this from entity renderer
     */
    public static void renderTentacles(LivingEntity entity, PoseStack poseStack,
                                      MultiBufferSource bufferSource, int packedLight,
                                      float partialTicks) {

        MutationTier tier = InfectionHelper.getMutationTier(entity);

        // Only render for Tier 3+
        if (tier.ordinal() < MutationTier.MUTATING.ordinal()) {
            return;
        }

        int tentacleCount = TENTACLE_COUNT[tier.ordinal()];
        float tentacleLength = TENTACLE_LENGTH[tier.ordinal()];
        float tentacleWidth = TENTACLE_WIDTH[tier.ordinal()];

        // Get vertex consumer for tentacle rendering
        VertexConsumer vertexConsumer = bufferSource.getBuffer(RenderType.entityCutoutNoCull(
            getTentacleTexture(tier)
        ));

        // Render each tentacle
        for (int i = 0; i < tentacleCount; i++) {
            renderSingleTentacle(entity, poseStack, vertexConsumer, packedLight,
                               i, tentacleCount, tentacleLength, tentacleWidth, partialTicks);
        }
    }

    /**
     * Render a single tentacle
     */
    private static void renderSingleTentacle(LivingEntity entity, PoseStack poseStack,
                                            VertexConsumer vertexConsumer, int packedLight,
                                            int tentacleIndex, int totalTentacles,
                                            float length, float width, float partialTicks) {

        poseStack.pushPose();

        // Position tentacle around entity
        float angle = (float) (2 * Math.PI * tentacleIndex / totalTentacles);
        float radius = entity.getBbWidth() * 0.5f;

        // Attachment point on entity
        float attachX = Mth.cos(angle) * radius;
        float attachZ = Mth.sin(angle) * radius;
        float attachY = entity.getBbHeight() * 0.3f; // Lower on body

        poseStack.translate(attachX, attachY, attachZ);

        // Animate tentacle wave
        long time = entity.level().getGameTime();
        float wave = (float) Math.sin((time + tentacleIndex * 10) * 0.1f + partialTicks * 0.1f);

        // Rotate tentacle outward and down
        poseStack.mulPose(com.mojang.math.Axis.YP.rotationDegrees(angle * Mth.RAD_TO_DEG));
        poseStack.mulPose(com.mojang.math.Axis.XP.rotationDegrees(45 + wave * 20)); // Wave motion

        // Draw tentacle segments
        int segments = 8;
        for (int seg = 0; seg < segments; seg++) {
            float segmentStart = (float) seg / segments;
            float segmentEnd = (float) (seg + 1) / segments;

            float startY = segmentStart * length;
            float endY = segmentEnd * length;

            // Taper width toward tip
            float startWidth = width * (1.0f - segmentStart * 0.5f);
            float endWidth = width * (1.0f - segmentEnd * 0.5f);

            // Add curl to tentacle
            float curl = (float) Math.sin(segmentStart * Math.PI) * 0.2f;

            drawTentacleSegment(poseStack, vertexConsumer, packedLight,
                              startY, endY, startWidth, endWidth, curl);
        }

        poseStack.popPose();
    }

    /**
     * Draw a single segment of tentacle
     */
    private static void drawTentacleSegment(PoseStack poseStack, VertexConsumer vertexConsumer,
                                           int packedLight, float startY, float endY,
                                           float startWidth, float endWidth, float curl) {

        Matrix4f matrix = poseStack.last().pose();

        // Purple color for tentacles
        float r = 0.6f;
        float g = 0.2f;
        float b = 0.8f;
        float a = 0.9f;

        // Draw quad (4 vertices)
        // Front face
        vertexConsumer.addVertex(matrix, -startWidth, startY, curl)
            .setColor(r, g, b, a)
            .setUv(0, 0)
            .setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY)
            .setLight(packedLight)
            .setNormal(0, 1, 0);

        vertexConsumer.addVertex(matrix, startWidth, startY, curl)
            .setColor(r, g, b, a)
            .setUv(1, 0)
            .setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY)
            .setLight(packedLight)
            .setNormal(0, 1, 0);

        vertexConsumer.addVertex(matrix, endWidth, endY, curl)
            .setColor(r, g, b, a)
            .setUv(1, 1)
            .setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY)
            .setLight(packedLight)
            .setNormal(0, 1, 0);

        vertexConsumer.addVertex(matrix, -endWidth, endY, curl)
            .setColor(r, g, b, a)
            .setUv(0, 1)
            .setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY)
            .setLight(packedLight)
            .setNormal(0, 1, 0);
    }

    /**
     * Get tentacle texture based on tier
     * Returns default texture for now - can be replaced with custom textures
     */
    private static net.minecraft.resources.ResourceLocation getTentacleTexture(MutationTier tier) {
        // For now, use a vanilla texture
        // TODO: Create custom tentacle textures
        return net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("minecraft", "textures/entity/squid.png");
    }

    /**
     * Render ground tentacles at a position
     * For Phase 5 apocalypse - tentacles emerge from ground
     */
    public static void renderGroundTentacles(PoseStack poseStack, MultiBufferSource bufferSource,
                                            Vec3 position, int packedLight, float partialTicks) {

        VertexConsumer vertexConsumer = bufferSource.getBuffer(RenderType.entityTranslucent(
            getTentacleTexture(MutationTier.FULLY_PARASITIC)
        ));

        poseStack.pushPose();
        poseStack.translate(position.x, position.y, position.z);

        // 3-5 tentacles emerging from ground
        int tentacleCount = 3 + RANDOM.nextInt(3);

        for (int i = 0; i < tentacleCount; i++) {
            renderGroundTentacle(poseStack, vertexConsumer, packedLight, i, tentacleCount, partialTicks);
        }

        poseStack.popPose();
    }

    /**
     * Render single ground tentacle
     */
    private static void renderGroundTentacle(PoseStack poseStack, VertexConsumer vertexConsumer,
                                            int packedLight, int index, int total, float partialTicks) {

        poseStack.pushPose();

        // Random position offset
        float offsetX = (RANDOM.nextFloat() - 0.5f) * 2.0f;
        float offsetZ = (RANDOM.nextFloat() - 0.5f) * 2.0f;
        poseStack.translate(offsetX, 0, offsetZ);

        // Animate emergence
        long time = System.currentTimeMillis();
        float emerge = (float) Math.sin((time + index * 500) * 0.001f) * 0.5f + 0.5f;

        float length = 2.0f * emerge; // Extend up to 2 blocks
        float width = 0.15f;

        // Draw segments
        int segments = 10;
        for (int seg = 0; seg < segments; seg++) {
            float segStart = (float) seg / segments;
            float segEnd = (float) (seg + 1) / segments;

            float startY = segStart * length;
            float endY = segEnd * length;

            float startWidth = width * (1.0f - segStart * 0.3f);
            float endWidth = width * (1.0f - segEnd * 0.3f);

            // Writhing motion
            float writhe = (float) Math.sin((time + index * 300 + seg * 100) * 0.002f) * 0.3f;

            drawTentacleSegment(poseStack, vertexConsumer, packedLight,
                              startY, endY, startWidth, endWidth, writhe);
        }

        poseStack.popPose();
    }

    /**
     * Check if entity should have tentacles
     */
    public static boolean shouldRenderTentacles(LivingEntity entity) {
        MutationTier tier = InfectionHelper.getMutationTier(entity);
        return tier.ordinal() >= MutationTier.MUTATING.ordinal();
    }

    /**
     * Get tentacle count for entity
     */
    public static int getTentacleCount(LivingEntity entity) {
        MutationTier tier = InfectionHelper.getMutationTier(entity);
        if (tier.ordinal() < TENTACLE_COUNT.length) {
            return TENTACLE_COUNT[tier.ordinal()];
        }
        return 0;
    }
}

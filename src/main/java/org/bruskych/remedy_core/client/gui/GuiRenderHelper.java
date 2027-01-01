package org.bruskych.remedy_core.client.gui;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.Util;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.joml.Matrix4f;

/**
 * Renders a scalable GUI element (window or panel) using Nine-Slice (Nine-Patch) technology.
 * Splits the texture into 9 parts and batches all geometry into a single GPU draw call:
 * - 4 corners remain fixed in size and do not distort when scaled.
 * - 4 edges stretch (or tile) in only one direction (horizontally or vertically).
 * - The center stretches (or tiles) in all directions, filling the remaining space.
 */
public class GuiRenderHelper {

    private static final float INV_TEXTURE_SIZE = 1.0F / 256.0F;

    /**
     * Renders a scalable GUI element using stretched Nine-Slice (Nine-Patch) technology in a single draw call.
     *
     * @param graphics     Minecraft rendering context
     * @param texture      Path to the PNG texture file
     * @param x            X coordinate of the top-left corner on the screen
     * @param y            Y coordinate of the top-left corner on the screen
     * @param width        Total width of the entire panel
     * @param height       Total height of the entire panel
     * @param u            Starting X (U) on the PNG texture itself
     * @param v            Starting Y (V) on the PNG texture itself
     * @param cornerLength Size of the unscalable corner (in pixels)
     * @param centerLength Size of the central section on the PNG before stretching
     */
    public static void renderNineSlice(
            GuiGraphics graphics,
            ResourceLocation texture,
            int x,
            int y,
            int width,
            int height,
            int u,
            int v,
            int cornerLength,
            int centerLength
    ) {
        if (width <= 0 || height <= 0) {
            return;
        }

        int cornerAndCenter = cornerLength + centerLength;
        int innerWidth = Math.max(0, width - cornerLength * 2);
        int innerHeight = Math.max(0, height - cornerLength * 2);
        int cornerPlusInnerWidth = cornerLength + innerWidth;
        int cornerPlusInnerHeight = cornerLength + innerHeight;

        RenderSystem.setShaderTexture(0, texture);
        RenderSystem.setShader(GameRenderer::getPositionTexShader);
        Matrix4f matrix = graphics.pose().last().pose();
        BufferBuilder buffer = Tesselator.getInstance().getBuilder();
        buffer.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX);

        // Top row
        addQuad(buffer, matrix, x, y, cornerLength, cornerLength, u, v, cornerLength, cornerLength);
        addQuad(buffer, matrix, x + cornerLength, y, innerWidth, cornerLength, u + cornerLength, v, centerLength, cornerLength);
        addQuad(buffer, matrix, x + cornerPlusInnerWidth, y, cornerLength, cornerLength, u + cornerAndCenter, v, cornerLength, cornerLength);

        // Middle row
        addQuad(buffer, matrix, x, y + cornerLength, cornerLength, innerHeight, u, v + cornerLength, cornerLength, centerLength);
        addQuad(buffer, matrix, x + cornerLength, y + cornerLength, innerWidth, innerHeight, u + cornerLength, v + cornerLength, centerLength, centerLength);
        addQuad(buffer, matrix, x + cornerPlusInnerWidth, y + cornerLength, cornerLength, innerHeight, u + cornerAndCenter, v + cornerLength, cornerLength, centerLength);

        // Bottom row
        addQuad(buffer, matrix, x, y + cornerPlusInnerHeight, cornerLength, cornerLength, u, v + cornerAndCenter, cornerLength, cornerLength);
        addQuad(buffer, matrix, x + cornerLength, y + cornerPlusInnerHeight, innerWidth, cornerLength, u + cornerLength, v + cornerAndCenter, centerLength, cornerLength);
        addQuad(buffer, matrix, x + cornerPlusInnerWidth, y + cornerPlusInnerHeight, cornerLength, cornerLength, u + cornerAndCenter, v + cornerAndCenter, cornerLength, cornerLength);

        BufferUploader.drawWithShader(buffer.end());
    }

    /**
     * Renders a scalable GUI element using Tiled Nine-Slice technology in a single batched draw call.
     * Unlike {@link #renderNineSlice}, the edges and center are repeated (tiled) at 1:1 pixel scale
     * instead of stretched, preserving pixel patterns such as checkerboards and gradients.
     *
     * @param graphics     Minecraft rendering context
     * @param texture      Path to the PNG texture file
     * @param x            X coordinate of the top-left corner on the screen
     * @param y            Y coordinate of the top-left corner on the screen
     * @param width        Total width of the entire panel
     * @param height       Total height of the entire panel
     * @param u            Starting X (U) on the PNG texture itself
     * @param v            Starting Y (V) on the PNG texture itself
     * @param cornerLength Size of the unscalable corner (in pixels)
     * @param centerLength Size of the repeating tile unit on the PNG (e.g., 2 for a 2px checkerboard)
     */
    public static void renderTiledNineSlice(
            GuiGraphics graphics,
            ResourceLocation texture,
            int x,
            int y,
            int width,
            int height,
            int u,
            int v,
            int cornerLength,
            int centerLength
    ) {
        if (width <= 0 || height <= 0) {
            return;
        }

        int cornerAndCenter = cornerLength + centerLength;
        int innerWidth = Math.max(0, width - cornerLength * 2);
        int innerHeight = Math.max(0, height - cornerLength * 2);
        int cornerPlusInnerWidth = cornerLength + innerWidth;
        int cornerPlusInnerHeight = cornerLength + innerHeight;

        RenderSystem.setShaderTexture(0, texture);
        RenderSystem.setShader(GameRenderer::getPositionTexShader);
        Matrix4f matrix = graphics.pose().last().pose();
        BufferBuilder buffer = Tesselator.getInstance().getBuilder();
        buffer.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX);

        // Top row
        addQuad(buffer, matrix, x, y, cornerLength, cornerLength, u, v, cornerLength, cornerLength);
        addTiledQuads(buffer, matrix, x + cornerLength, y, innerWidth, cornerLength, u + cornerLength, v, centerLength, cornerLength);
        addQuad(buffer, matrix, x + cornerPlusInnerWidth, y, cornerLength, cornerLength, u + cornerAndCenter, v, cornerLength, cornerLength);

        // Middle row
        addTiledQuads(buffer, matrix, x, y + cornerLength, cornerLength, innerHeight, u, v + cornerLength, cornerLength, centerLength);
        addTiledQuads(buffer, matrix, x + cornerLength, y + cornerLength, innerWidth, innerHeight, u + cornerLength, v + cornerLength, centerLength, centerLength);
        addTiledQuads(buffer, matrix, x + cornerPlusInnerWidth, y + cornerLength, cornerLength, innerHeight, u + cornerAndCenter, v + cornerLength, cornerLength, centerLength);

        // Bottom row
        addQuad(buffer, matrix, x, y + cornerPlusInnerHeight, cornerLength, cornerLength, u, v + cornerAndCenter, cornerLength, cornerLength);
        addTiledQuads(buffer, matrix, x + cornerLength, y + cornerPlusInnerHeight, innerWidth, cornerLength, u + cornerLength, v + cornerAndCenter, centerLength, cornerLength);
        addQuad(buffer, matrix, x + cornerPlusInnerWidth, y + cornerPlusInnerHeight, cornerLength, cornerLength, u + cornerAndCenter, v + cornerAndCenter, cornerLength, cornerLength);

        BufferUploader.drawWithShader(buffer.end());
    }

    /**
     * Appends a single textured quad to the active {@link BufferBuilder} without issuing a draw call.
     */
    private static void addQuad(
            BufferBuilder buffer,
            Matrix4f matrix,
            int x,
            int y,
            int width,
            int height,
            int u,
            int v,
            int uWidth,
            int vHeight
    ) {
        if (width <= 0 || height <= 0 || uWidth <= 0 || vHeight <= 0) {
            return;
        }
        float x1 = x;
        float x2 = x + width;
        float y1 = y;
        float y2 = y + height;
        float u1 = u * INV_TEXTURE_SIZE;
        float u2 = (u + uWidth) * INV_TEXTURE_SIZE;
        float v1 = v * INV_TEXTURE_SIZE;
        float v2 = (v + vHeight) * INV_TEXTURE_SIZE;

        buffer.vertex(matrix, x1, y1, 0.0F).uv(u1, v1).endVertex();
        buffer.vertex(matrix, x1, y2, 0.0F).uv(u1, v2).endVertex();
        buffer.vertex(matrix, x2, y2, 0.0F).uv(u2, v2).endVertex();
        buffer.vertex(matrix, x2, y1, 0.0F).uv(u2, v1).endVertex();
    }

    /**
     * Appends repeated 1:1 pixel tiles across the target rectangle into the active {@link BufferBuilder},
     * cleanly clipping the final row or column when the area is not an exact multiple of the tile size.
     */
    private static void addTiledQuads(
            BufferBuilder buffer,
            Matrix4f matrix,
            int x,
            int y,
            int width,
            int height,
            int u,
            int v,
            int tileW,
            int tileH
    ) {
        if (width <= 0 || height <= 0 || tileW <= 0 || tileH <= 0) {
            return;
        }
        for (int dy = 0; dy < height; dy += tileH) {
            int drawH = Math.min(tileH, height - dy);
            for (int dx = 0; dx < width; dx += tileW) {
                int drawW = Math.min(tileW, width - dx);
                addQuad(buffer, matrix, x + dx, y + dy, drawW, drawH, u, v, drawW, drawH);
            }
        }
    }

    /**
     * A standard scrolling text display made publicly available for screens.
     */
    public static void renderScrollingString(GuiGraphics graphics, Font font, Component text, int minX, int minY, int maxX, int maxY, int color, boolean dropShadow) {
        int textWidth = font.width(text);
        int yCenter = (minY + maxY - 9) / 2 + 1;
        int boxWidth = maxX - minX;

        if (textWidth > boxWidth) {
            // Text doesn't fit ...
            int overflow = textWidth - boxWidth;
            double time = (double) Util.getMillis() / 1000.0D;
            double scrollSpeed = Math.max((double) overflow * 0.5D, 3.0D);
            double sine = Math.sin((Math.PI / 2D) * Math.cos((Math.PI * 2D) * time / scrollSpeed)) / 2.0D + 0.5D;
            double offset = Mth.lerp(sine, 0.0D, (double) overflow);

            graphics.enableScissor(minX, minY, maxX, maxY);
            graphics.drawString(font, text, minX - (int) offset, yCenter, color, dropShadow);
            graphics.disableScissor();
        } else {
            // Text fit
            int centeredX = (minX + maxX) / 2 - textWidth / 2;
            graphics.drawString(font, text, centeredX, yCenter, color, dropShadow);
        }
    }
}
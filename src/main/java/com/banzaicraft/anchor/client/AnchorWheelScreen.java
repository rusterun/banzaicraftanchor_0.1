package com.banzaicraft.anchor.client;

import com.banzaicraft.anchor.network.SelectAnchorPayload;
import com.banzaicraft.anchor.network.WheelEntry;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.List;

/** Колесо якорей: сектора по кругу, ник владельца в каждом, ЛКМ — телепорт, Esc — закрыть. */
public class AnchorWheelScreen extends Screen {

    private static final int INNER_RADIUS = 52;
    private static final int OUTER_RADIUS = 120;

    private final List<WheelEntry> entries;
    private int hovered = -1;

    private AnchorWheelScreen(List<WheelEntry> entries) {
        super(Component.translatable("gui.banzaicraftanchor.anchor_wheel.title"));
        this.entries = entries;
    }

    public static void open(List<WheelEntry> entries) {
        Minecraft.getInstance().setScreen(new AnchorWheelScreen(entries));
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        int cx = this.width / 2;
        int cy = this.height / 2;
        int n = this.entries.size();
        if (n == 0) {
            return;
        }
        float step = 360.0F / n;

        graphics.fill(0, 0, this.width, this.height, 0x80000000);

        this.hovered = hitTest(mouseX, mouseY, cx, cy, n, step);

        for (int i = 0; i < n; i++) {
            float angle = -90.0F + step * i;
            boolean hov = i == this.hovered;
            drawWedge(graphics, cx, cy, angle, step, hov ? 0xE02A6FB5 : 0xC0122033);

            WheelEntry entry = this.entries.get(i);
            Component label = entry.isHub()
                    ? Component.translatable("gui.banzaicraftanchor.anchor_wheel.hub")
                    : Component.literal(entry.name());
            double rad = Math.toRadians(angle);
            double mid = (INNER_RADIUS + OUTER_RADIUS) / 2.0;
            int tx = (int) Math.round(cx + Math.cos(rad) * mid);
            int ty = (int) Math.round(cy + Math.sin(rad) * mid);
            graphics.drawCenteredString(this.font, label, tx, ty - 4, hov ? 0xFFFFE066 : 0xFFFFFFFF);
        }

        graphics.drawCenteredString(this.font, this.title, cx, cy - 10, 0xFFFFFFFF);
        graphics.drawCenteredString(this.font,
                Component.translatable("gui.banzaicraftanchor.anchor_wheel.hint"), cx, cy + 2, 0xFFAAAAAA);
    }

    private static void drawWedge(GuiGraphics graphics, int cx, int cy, float angle, float step, int color) {
        int slices = 10;
        PoseStack pose = graphics.pose();
        pose.pushPose();
        pose.translate(cx, cy, 0);
        pose.mulPose(Axis.ZP.rotationDegrees(angle));
        double halfTan = Math.tan(Math.toRadians(step / 2.0)) * 0.94;
        for (int s = 0; s < slices; s++) {
            float r0 = INNER_RADIUS + (OUTER_RADIUS - INNER_RADIUS) * s / (float) slices;
            float r1 = INNER_RADIUS + (OUTER_RADIUS - INNER_RADIUS) * (s + 1) / (float) slices;
            int half = (int) Math.floor(r0 * halfTan);
            graphics.fill((int) r0, -half, (int) Math.ceil(r1) + 1, half, color);
        }
        pose.popPose();
    }

    private static int hitTest(int mouseX, int mouseY, int cx, int cy, int n, float step) {
        double dx = mouseX - cx;
        double dy = mouseY - cy;
        double dist = Math.sqrt(dx * dx + dy * dy);
        if (dist < INNER_RADIUS || dist > OUTER_RADIUS) {
            return -1;
        }
        double angle = Math.toDegrees(Math.atan2(dy, dx));
        double rel = angle + 90.0;
        int idx = (int) Math.round(rel / step);
        return ((idx % n) + n) % n;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            int n = this.entries.size();
            if (n > 0) {
                int idx = hitTest((int) mouseX, (int) mouseY, this.width / 2, this.height / 2, n, 360.0F / n);
                if (idx >= 0) {
                    PacketDistributor.sendToServer(new SelectAnchorPayload(this.entries.get(idx).owner()));
                    this.onClose();
                    return true;
                }
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }
}
package com.aegis.visual;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.util.math.MathHelper;

public final class AegisHud {

    private static final int PANEL = 0xD9000000;
    private static final int BORDER = 0xFFE6E6E6;
    private static final int WHITE = 0xFFFFFFFF;

    private AegisHud() {
    }

    public static void render(DrawContext ctx) {
        MinecraftClient mc = MinecraftClient.getInstance();

        if (mc.player == null || mc.options.hudHidden) {
            return;
        }

        int width = mc.getWindow().getScaledWidth();
        int height = mc.getWindow().getScaledHeight();
        int center = width / 2;

        ctx.getMatrices().push();

        if (DedylkaVisualClient.stretchHud) {
            ctx.getMatrices().translate(center, 0, 0);
            ctx.getMatrices().scale(1.18f, 1.0f, 1.0f);
            ctx.getMatrices().translate(-center, 0, 0);
        }

        // Верхняя панель
        panel(ctx, center - 76, 8, center + 76, 48);

        text(ctx, "◆ DEDYLKA ◆", center - 39, 13, WHITE);
        text(ctx, mc.getSession().getUsername(),
                center - 32, 29, WHITE);

        // FPS и координаты
        ClientPlayerEntity player = mc.player;

        String fps = "FPS " + mc.getCurrentFps();

        String coords = String.format(
                java.util.Locale.ROOT,
                "XYZ %.1f  %.1f  %.1f",
                player.getX(),
                player.getY(),
                player.getZ()
        );

        panel(ctx, 8, 8, 116, 31);
        text(ctx, fps, 16, 14, WHITE);

        panel(ctx, 8, 35, 178, 58);
        text(ctx, coords, 16, 41, WHITE);

        // Компас
        String direction = direction(player.getYaw());

        text(
                ctx,
                direction,
                center - 4,
                height / 2 - 28,
                WHITE
        );

        ctx.getMatrices().pop();
    }

    private static String direction(float yaw) {
        String[] directions = {
                "Ю", "ЮЗ", "З", "СЗ",
                "С", "СВ", "В", "ЮВ"
        };

        int index = MathHelper.floor(yaw / 45.0f + 0.5f) & 7;

        return directions[index];
    }

    private static void panel(
            DrawContext ctx,
            int x1,
            int y1,
            int x2,
            int y2
    ) {
        ctx.fill(x1, y1, x2, y2, PANEL);

        ctx.fill(x1, y1, x2, y1 + 1, BORDER);
        ctx.fill(x1, y2 - 1, x2, y2, BORDER);

        ctx.fill(x1, y1, x1 + 1, y2, BORDER);
        ctx.fill(x2 - 1, y1, x2, y2, BORDER);
    }

    private static void text(
            DrawContext ctx,
            String value,
            int x,
            int y,
            int color
    ) {
        ctx.drawTextWithShadow(
                MinecraftClient.getInstance().textRenderer,
                value,
                x,
                y,
                color
        );
    }
}
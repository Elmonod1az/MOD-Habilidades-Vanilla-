package com.habilidades.client;

import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawableHelper;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.text.OrderedText;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;

/** Borde morado con un brillo que lo recorre, como el de los objetos encantados. */
final class Glint {
    private static final int DARK = 0x5A189A, LIGHT = 0xD291FF;

    static void border(MatrixStack m, int x, int y, int w, int h) {
        double time = (System.currentTimeMillis() % 1_000_000L) / 450.0;
        DrawableHelper.fill(m, x, y, x + w, y + 1, 0xFF10001F);
        DrawableHelper.fill(m, x, y + h - 1, x + w, y + h, 0xFF10001F);
        DrawableHelper.fill(m, x, y, x + 1, y + h, 0xFF10001F);
        DrawableHelper.fill(m, x + w - 1, y, x + w, y + h, 0xFF10001F);
        for (int i = 1; i < w - 1; i += 4) {
            int end = Math.min(x + w - 1, x + i + 4);
            DrawableHelper.fill(m, x + i, y + 1, end, y + 3, color(i + y, time));
            DrawableHelper.fill(m, x + i, y + h - 3, end, y + h - 1, color(i + y + h, time));
        }
        for (int i = 3; i < h - 3; i += 4) {
            int end = Math.min(y + h - 3, y + i + 4);
            DrawableHelper.fill(m, x + 1, y + i, x + 3, end, color(x + i, time));
            DrawableHelper.fill(m, x + w - 3, y + i, x + w - 1, end, color(x + w + i, time));
        }
    }

    private static int color(int position, double time) {
        double k = 0.5 + 0.5 * Math.sin(position * 0.07 - time);
        int result = 0xFF000000;
        for (int shift = 0; shift <= 16; shift += 8) {
            int a = DARK >> shift & 0xFF, b = LIGHT >> shift & 0xFF;
            result |= (int) (a + (b - a) * k) << shift;
        }
        return result;
    }

    /** Cuadro de descripción propio, con líneas ajustadas y siempre dentro de la pantalla. */
    static void tooltip(MatrixStack m, TextRenderer font, List<Text> lines, int mouseX, int mouseY, int screenW, int screenH) {
        List<OrderedText> wrapped = new ArrayList<>();
        for (Text line : lines) wrapped.addAll(font.wrapLines(line, 170));
        int w = 0;
        for (OrderedText line : wrapped) w = Math.max(w, font.getWidth(line));
        w += 14;
        int h = wrapped.size() * 11 + 11;
        int x = mouseX + 12 + w > screenW ? mouseX - 8 - w : mouseX + 12;
        x = Math.max(2, x);
        int y = Math.max(2, Math.min(mouseY - 10, screenH - h - 2));

        m.push();
        m.translate(0, 0, 400);
        DrawableHelper.fill(m, x + 2, y + 2, x + w - 2, y + h - 2, 0xF0140022);
        border(m, x, y, w, h);
        for (int i = 0; i < wrapped.size(); i++) {
            font.drawWithShadow(m, wrapped.get(i), x + 7, y + 7 + i * 11, 0xFFFFFF);
        }
        m.pop();
    }
}

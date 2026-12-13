package de.lowestnodrop;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

import java.util.function.BooleanSupplier;

/** Button im Ozean-Look: Wasser-Verlauf, türkiser Rand, kleine animierte Welle. Gleich in allen Designs. */
public class OceanButton extends ButtonWidget {
    private final BooleanSupplier active;

    public OceanButton(int x, int y, int w, int h, Text label, BooleanSupplier active, PressAction onPress) {
        super(x, y, w, h, label, onPress, DEFAULT_NARRATION_SUPPLIER);
        this.active = active;
    }

    private static int mix(int c1, int c2, float f) {
        int r = (int) (((c1 >> 16) & 255) * (1 - f) + ((c2 >> 16) & 255) * f);
        int g = (int) (((c1 >> 8) & 255) * (1 - f) + ((c2 >> 8) & 255) * f);
        int b = (int) ((c1 & 255) * (1 - f) + (c2 & 255) * f);
        return 0xFF000000 | (r << 16) | (g << 8) | b;
    }

    @Override
    public void renderWidget(DrawContext ctx, int mouseX, int mouseY, float delta) {
        int x = getX(), y = getY(), w = getWidth(), h = getHeight();
        boolean on = active == null || active.getAsBoolean();
        boolean hover = isHovered();

        int top = on ? 0xFF1AA6B7 : 0xFF0E3550;
        int bottom = on ? 0xFF0A5C8A : 0xFF06192B;
        if (hover) {
            top = mix(top, 0xFFFFFFFF, 0.18f);
            bottom = mix(bottom, 0xFFFFFFFF, 0.12f);
        }
        ctx.fillGradient(x, y, x + w, y + h, top, bottom);

        // Glanzstreifen oben
        ctx.fill(x + 1, y + 1, x + w - 1, y + 2, 0x44FFFFFF);

        // animierte Welle am unteren Rand
        double t = System.currentTimeMillis() / 400.0;
        for (int i = 2; i < w - 2; i += 2) {
            int off = (int) Math.round(Math.sin(t + i * 0.25));
            ctx.fill(x + i, y + h - 5 + off, x + i + 2, y + h - 4 + off, on ? 0x66CFF8FF : 0x3399D8F0);
        }

        // Rand
        int border = hover ? 0xFFFFFFFF : (on ? 0xFF7FE9FF : 0xFF2F6F8F);
        ctx.drawBorder(x, y, w, h, border);

        int textColor = on ? 0xFFFFFFFF : 0xFFB5CFE0;
        var tr = MinecraftClient.getInstance().textRenderer;
        ctx.drawCenteredTextWithShadow(tr, getMessage(), x + w / 2, y + (h - 8) / 2, textColor);
    }
}

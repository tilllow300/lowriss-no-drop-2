package de.lowestnodrop;

import de.lowestnodrop.mixin.HandledScreenAccessor;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.screen.slot.Slot;

public final class LockOverlay {
    private static final int OUTLINE = 0xFF000000, RED = 0xFFE53935, GREEN = 0xFF43A047;

    private LockOverlay() {}

    public static void render(HandledScreen<?> screen, DrawContext ctx) {
        if (!LndConfig.data.showLock) return;
        HandledScreenAccessor acc = (HandledScreenAccessor) screen;
        for (Slot slot : screen.getScreenHandler().slots) {
            Protectable p = LndConfig.lockIconFor(slot.getStack());
            if (p == null) continue;
            drawLock(ctx, acc.schutz$getX() + slot.x + 10, acc.schutz$getY() + slot.y - 1,
                    LndConfig.tempUnlocked.contains(p));
        }
    }

    private static void drawLock(DrawContext ctx, int x, int y, boolean open) {
        int col = open ? GREEN : RED;
        ctx.fill(x, y + 3, x + 7, y + 8, OUTLINE);          // Körper-Umriss
        ctx.fill(x + 1, y + 4, x + 6, y + 7, col);          // Körper
        ctx.fill(x + 1, y, x + 6, y + 1, OUTLINE);          // Bügel oben
        ctx.fill(x + 1, y + 1, x + 2, y + 3, OUTLINE);      // Bügel links
        if (!open) ctx.fill(x + 5, y + 1, x + 6, y + 3, OUTLINE); // rechts nur wenn zu
    }

    public static boolean hitIcon(HandledScreenAccessor acc, Slot slot) {
        var client = MinecraftClient.getInstance();
        var win = client.getWindow();
        double mx = client.mouse.getX() * win.getScaledWidth() / win.getWidth();
        double my = client.mouse.getY() * win.getScaledHeight() / win.getHeight();
        int x = acc.schutz$getX() + slot.x + 10;
        int y = acc.schutz$getY() + slot.y - 1;
        return mx >= x - 1 && mx <= x + 8 && my >= y - 1 && my <= y + 9;
    }
}

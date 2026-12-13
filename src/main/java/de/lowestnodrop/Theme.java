package de.lowestnodrop;

import net.minecraft.client.gui.DrawContext;

public enum Theme {
    GALAXY("Galaxy", 0xFF0B0622, 0xFF2A0F55, 0xFFB388FF),
    SONNE("Sonne", 0xFFFF9A3C, 0xFFFFE066, 0xFFFFFFFF),
    NETHER("Nether", 0xFF2B0505, 0xFF7A1208, 0xFFFF6A00),
    OZEAN("Ozean", 0xFF031B34, 0xFF0A5C8A, 0xFF7FE9FF),
    NEON("Neon", 0xFF0A0A12, 0xFF1A1A33, 0xFF39FF14),
    EIS("Eis", 0xFF9ED8F5, 0xFFE8F8FF, 0xFFFFFFFF);

    public final String label;
    public final int top, bottom, accent;

    Theme(String label, int top, int bottom, int accent) {
        this.label = label;
        this.top = top;
        this.bottom = bottom;
        this.accent = accent;
    }

    public static Theme current() {
        try {
            return valueOf(LndConfig.data.theme);
        } catch (Exception e) {
            return OZEAN;
        }
    }

    public Theme next() {
        Theme[] all = values();
        return all[(ordinal() + 1) % all.length];
    }

    private static int alpha(int color, int a) {
        return (Math.max(0, Math.min(255, a)) << 24) | (color & 0xFFFFFF);
    }

    /** Zeichnet den animierten Hintergrund des Panels (x, y, Breite, Höhe). */
    public void draw(DrawContext ctx, int x, int y, int w, int h) {
        ctx.fillGradient(x, y, x + w, y + h, top, bottom);
        double t = System.currentTimeMillis() / 1000.0;

        // wandernde Lichtbahn
        int sweepX = x + (int) ((t * 40) % (w + 60)) - 30;
        for (int i = 0; i < 30; i++) {
            int a = 40 - Math.abs(i - 15) * 2;
            if (a <= 0) continue;
            int px = sweepX + i;
            if (px >= x && px < x + w) ctx.fill(px, y, px + 1, y + h, alpha(accent, a));
        }

        // kleine Partikel (Sterne / Blasen / Funken je nach Design)
        for (int i = 0; i < 26; i++) {
            double seed = i * 12.9898;
            int px = x + (int) (Math.abs(Math.sin(seed) * 43758.5453) % w);
            double speed = 6 + (i % 5) * 3;
            int py;
            if (this == OZEAN || this == EIS) {
                py = y + h - (int) ((t * speed + i * 17) % h);          // steigen auf
                px += (int) (Math.sin(t + i) * 3);
            } else if (this == NETHER || this == SONNE) {
                py = y + h - (int) ((t * speed * 1.5 + i * 11) % h);    // Funken
            } else {
                py = y + (int) (Math.abs(Math.cos(seed) * 9999) % h);   // Sterne funkeln
            }
            int tw = (int) (110 + 100 * Math.sin(t * 2 + i));
            int size = (i % 4 == 0) ? 2 : 1;
            ctx.fill(px, py, px + size, py + size, alpha(accent, tw));
        }

        // Rahmen
        int bc = alpha(accent, 200);
ctx.fill(x, y, x + w, y + 1, bc);
ctx.fill(x, y + h - 1, x + w, y + h, bc);
ctx.fill(x, y + 1, x + 1, y + h - 1, bc);
ctx.fill(x + w - 1, y + 1, x + w, y + h - 1, bc);
    }
}

package de.lowestnodrop;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;

public class LndScreen extends Screen {
    private static final int PANEL_W = 260;
    private int panelX, panelY, panelH;
    private final List<Runnable> refreshers = new ArrayList<>();

    public LndScreen() {
        super(Text.literal("Lowriss No Drop"));
    }

    private static Text onOff(String name, boolean on) {
        return Text.literal(name + ": " + (on ? "AN" : "AUS"));
    }

    private OceanButton add(int x, int y, int w, Text label, java.util.function.BooleanSupplier active,
                            java.util.function.Supplier<Text> labelSupplier, Runnable action) {
        OceanButton[] ref = new OceanButton[1];
        ref[0] = new OceanButton(x, y, w, 20, label, active, b -> {
            action.run();
            if (labelSupplier != null) ref[0].setMessage(labelSupplier.get());
        });
        addDrawableChild(ref[0]);
        return ref[0];
    }

    @Override
    protected void init() {
        Protectable[] items = Protectable.values();
        int rows = (items.length + 1) / 2;
        panelH = 30 + 3 * 24 + 16 + rows * 24 + 12 + 24;
        panelX = (width - PANEL_W) / 2;
        panelY = Math.max(6, (height - panelH) / 2);

        int y = panelY + 30;
        int full = PANEL_W - 20;
        int left = panelX + 10;

        add(left, y, full, onOff("Schutzmodus", LndConfig.data.enabled), () -> LndConfig.data.enabled,
                () -> onOff("Schutzmodus", LndConfig.data.enabled),
                () -> { LndConfig.data.enabled = !LndConfig.data.enabled; LndConfig.save(); });
        y += 24;

        int half = (full - 4) / 2;
        add(left, y, half, onOff("Schloss", LndConfig.data.showLock), () -> LndConfig.data.showLock,
                () -> onOff("Schloss", LndConfig.data.showLock),
                () -> { LndConfig.data.showLock = !LndConfig.data.showLock; LndConfig.save(); });
        add(left + half + 4, y, half, Text.literal("Design: " + Theme.current().label), () -> true,
                () -> Text.literal("Design: " + Theme.current().label),
                () -> { LndConfig.data.theme = Theme.current().next().name(); LndConfig.save(); });
        y += 24;

        add(left, y, full, onOff("Elytra im Armor-Stand", LndConfig.data.allowArmorStand), () -> LndConfig.data.allowArmorStand,
                () -> onOff("Elytra im Armor-Stand", LndConfig.data.allowArmorStand),
                () -> { LndConfig.data.allowArmorStand = !LndConfig.data.allowArmorStand; LndConfig.save(); });
        y += 24 + 16;

        for (int i = 0; i < items.length; i++) {
            Protectable p = items[i];
            int bx = left + (i % 2) * (half + 4);
            add(bx, y, half, onOff(p.label, LndConfig.isSelected(p)), () -> LndConfig.isSelected(p),
                    () -> onOff(p.label, LndConfig.isSelected(p)),
                    () -> LndConfig.toggleSelected(p));
            if (i % 2 == 1) y += 24;
        }
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        ctx.fill(0, 0, width, height, 0x88000000);
        Theme.current().draw(ctx, panelX, panelY, PANEL_W, panelH);
        ctx.drawCenteredTextWithShadow(textRenderer, Text.literal("Lowriss No Drop"), width / 2, panelY + 10, 0xFFFFFFFF);
        ctx.drawTextWithShadow(textRenderer, Text.literal("Geschützte Items"), panelX + 12, panelY + 30 + 3 * 24 + 4, 0xFFFFFFFF);
        super.render(ctx, mouseX, mouseY, delta);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}

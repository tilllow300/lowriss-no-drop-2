package de.lowestnodrop;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

public enum Protectable {
    HELMET(Items.NETHERITE_HELMET, "Netherite-Helm"),
    CHESTPLATE(Items.NETHERITE_CHESTPLATE, "Netherite-Brustplatte"),
    LEGGINGS(Items.NETHERITE_LEGGINGS, "Netherite-Hose"),
    BOOTS(Items.NETHERITE_BOOTS, "Netherite-Schuhe"),
    SWORD(Items.NETHERITE_SWORD, "Netherite-Schwert"),
    END_CRYSTAL(Items.END_CRYSTAL, "End Crystals"),
    ELYTRA(Items.ELYTRA, "Elytra"),
    MACE(Items.MACE, "Mace"),
    TOTEM(Items.TOTEM_OF_UNDYING, "Totem");

    public final Item item;
    public final String label;

    Protectable(Item item, String label) {
        this.item = item;
        this.label = label;
    }

    public static Protectable of(ItemStack stack) {
        if (stack == null || stack.isEmpty()) return null;
        for (Protectable p : values()) {
            if (stack.isOf(p.item)) return p;
        }
        return null;
    }
}

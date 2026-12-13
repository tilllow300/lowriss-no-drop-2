package de.lowestnodrop;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.item.ItemStack;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.Set;

public class LndConfig {
    public static class Data {
        public boolean enabled = true;
        public boolean showLock = true;
        public boolean allowArmorStand = false; // darf geschützte Elytra in einen Armor-Stand?
        public String theme = "OZEAN";
        public Set<String> locked = new HashSet<>();
    }

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    public static Data data = new Data();
    /** Items, die man im Inventar per Schloss-Klick kurz entsperrt hat (nur bis Neustart). */
    public static final Set<Protectable> tempUnlocked = EnumSet.noneOf(Protectable.class);

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("lowestnodrop.json");
    }

    public static void load() {
        try {
            if (Files.exists(file())) {
                Data d = GSON.fromJson(Files.readString(file()), Data.class);
                if (d != null) data = d;
            } else {
                // Standard: alles geschützt
                for (Protectable p : Protectable.values()) data.locked.add(p.name());
                save();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void save() {
        try {
            Files.writeString(file(), GSON.toJson(data));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static boolean isSelected(Protectable p) {
        return data.locked.contains(p.name());
    }

    public static void toggleSelected(Protectable p) {
        if (!data.locked.remove(p.name())) data.locked.add(p.name());
        tempUnlocked.remove(p);
        save();
    }

    /** Welches Schloss gehört zu diesem Stack (null = Item ist nicht geschützt). */
    public static Protectable lockIconFor(ItemStack stack) {
        if (!data.enabled) return null;
        Protectable p = Protectable.of(stack);
        return (p != null && isSelected(p)) ? p : null;
    }

    public static boolean isBlocked(ItemStack stack) {
        Protectable p = lockIconFor(stack);
        return p != null && !tempUnlocked.contains(p);
    }

    public static void toggleTempUnlock(Protectable p) {
        if (!tempUnlocked.remove(p)) tempUnlocked.add(p);
    }

    /** Elytra darf nicht in den Armor-Stand, solange sie geschützt ist und die Option aus ist. */
    public static boolean blocksArmorStand(ItemStack stack) {
        return !data.allowArmorStand
                && stack.isOf(Protectable.ELYTRA.item)
                && isBlocked(stack);
    }
}

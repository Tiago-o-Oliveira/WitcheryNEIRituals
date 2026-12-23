package tiago.witcheryneirituals.nei;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.item.ItemStack;
import net.minecraft.util.StatCollector;

import com.emoniph.witchery.ritual.Circle;
import com.emoniph.witchery.ritual.Rite;
import com.emoniph.witchery.ritual.RiteRegistry;
import com.emoniph.witchery.ritual.RitualTraits;
import com.emoniph.witchery.ritual.Sacrifice;
import com.emoniph.witchery.ritual.SacrificeItem;
import com.emoniph.witchery.ritual.SacrificeLiving;
import com.emoniph.witchery.ritual.SacrificeMultiple;
import com.emoniph.witchery.ritual.SacrificeOptionalItem;
import com.emoniph.witchery.ritual.SacrificePower;
import com.emoniph.witchery.ritual.rites.RiteSummonCreature;
import com.emoniph.witchery.ritual.rites.RiteSummonItem;

import tiago.witcheryneirituals.WitcheryNEIRituals;

/**
 * Everything the NEI pages show about Witchery's rituals, read once from Witchery's ritual registry. Witchery keeps
 * most of this in package-private fields, so they are read by reflection; a field that can't be read only leaves its
 * part of the page empty.
 */
public final class RitualData {

    /** Glyph colours, as Witchery's chalks draw them. */
    public static final int WHITE = 0, PURPLE = 1, RED = 2;

    public static final class CircleInfo {

        /** 16 (small, radius 3), 28 (medium, radius 5) or 40 (large, radius 7) glyphs. */
        public final int glyphs;
        public final int ritual, otherwhere, infernal;

        CircleInfo(int ritual, int otherwhere, int infernal) {
            this.ritual = ritual;
            this.otherwhere = otherwhere;
            this.infernal = infernal;
            this.glyphs = ritual + otherwhere + infernal;
        }

        /** The colour most of the glyphs have (Witchery's circles are all one colour). */
        public int color() {
            if (otherwhere >= ritual && otherwhere >= infernal) return otherwhere > 0 ? PURPLE : WHITE;
            return infernal > ritual ? RED : WHITE;
        }

        /** 0 small, 1 medium, 2 large. */
        public int size() {
            return glyphs >= 40 ? 2 : glyphs >= 28 ? 1 : 0;
        }

        public boolean uses(int color) {
            return color == WHITE ? ritual > 0 : color == PURPLE ? otherwhere > 0 : infernal > 0;
        }
    }

    public static final class Ritual {

        public final int id;
        public final String title;
        public final String description;
        public final boolean inBook;
        public final List<ItemStack> items = new ArrayList<>();
        public final List<ItemStack> optionalItems = new ArrayList<>();
        public final List<String> creatures = new ArrayList<>();
        public float power;
        public final List<CircleInfo> circles = new ArrayList<>();
        public final EnumSet<RitualTraits> traits = EnumSet.noneOf(RitualTraits.class);
        public boolean usesChargedAttunedStone, usesNecroStone;
        public ItemStack output;
        public String summons;

        Ritual(int id, String name, boolean inBook) {
            this.id = id;
            this.inBook = inBook;
            String[] lines = name.split("\n", 2);
            this.title = lines[0].trim();
            this.description = lines.length > 1 ? lines[1].trim() : "";
        }

        public boolean usesColor(int color) {
            for (CircleInfo c : circles) if (c.uses(color)) return true;
            return false;
        }
    }

    private static List<Ritual> rituals;

    private RitualData() {}

    public static synchronized List<Ritual> all() {
        if (rituals == null) rituals = Collections.unmodifiableList(load());
        return rituals;
    }

    private static List<Ritual> load() {
        List<Ritual> out = new ArrayList<>();
        for (RiteRegistry.Ritual r : RiteRegistry.instance()
            .getSortedRituals()) {
            try {
                out.add(read(r));
            } catch (Throwable t) {
                WitcheryNEIRituals.LOG.warn("Could not read Witchery ritual {}", r.getRitualID(), t);
            }
        }
        WitcheryNEIRituals.LOG.info("Read {} Witchery rituals", out.size());
        return out;
    }

    private static Ritual read(RiteRegistry.Ritual r) {
        Ritual out = new Ritual(r.getRitualID(), r.getLocalizedName(), r.showInBook());
        Sacrifice sacrifice = get(RiteRegistry.Ritual.class, r, "initialSacrifice");
        addSacrifice(out, sacrifice);
        EnumSet<RitualTraits> traits = get(RiteRegistry.Ritual.class, r, "traits");
        if (traits != null) out.traits.addAll(traits);
        Circle[] circles = get(RiteRegistry.Ritual.class, r, "circles");
        if (circles != null) {
            for (Circle c : circles) {
                Integer ritual = get(Circle.class, c, "numRitualGlyphs");
                Integer other = get(Circle.class, c, "numOtherwhereGlyphs");
                Integer infernal = get(Circle.class, c, "numInfernalGlyphs");
                out.circles.add(
                    new CircleInfo(
                        ritual == null ? 0 : ritual,
                        other == null ? 0 : other,
                        infernal == null ? 0 : infernal));
            }
        }
        out.usesChargedAttunedStone = r.isConsumeAttunedStoneCharged();
        out.usesNecroStone = r.isConsumeNecroStone();
        Rite rite = r.rite;
        if (rite instanceof RiteSummonItem) {
            ItemStack s = get(RiteSummonItem.class, rite, "itemToSummon");
            if (s != null) out.output = s.copy();
        } else if (rite instanceof RiteSummonCreature) {
            Class<? extends Entity> c = get(RiteSummonCreature.class, rite, "creatureToSummon");
            if (c != null) out.summons = entityName(c);
        }
        return out;
    }

    private static void addSacrifice(Ritual out, Sacrifice s) {
        if (s == null) return;
        if (s instanceof SacrificeMultiple) {
            Sacrifice[] all = get(SacrificeMultiple.class, s, "sacrifices");
            if (all != null) for (Sacrifice each : all) addSacrifice(out, each);
        } else if (s instanceof SacrificeItem) {
            ItemStack[] stacks = get(SacrificeItem.class, s, "itemstacks");
            if (stacks != null) {
                for (ItemStack st : stacks) {
                    if (st != null) (s instanceof SacrificeOptionalItem ? out.optionalItems : out.items).add(st.copy());
                }
            }
        } else if (s instanceof SacrificeLiving) {
            Class<? extends Entity> c = get(SacrificeLiving.class, s, "entityLivingClass");
            if (c != null) out.creatures.add(entityName(c));
        } else if (s instanceof SacrificePower) {
            out.power += ((SacrificePower) s).powerRequired;
        }
    }

    @SuppressWarnings("unchecked")
    static String entityName(Class<? extends Entity> c) {
        Object name = EntityList.classToStringMapping.get(c);
        if (name == null) return c.getSimpleName();
        String key = "entity." + name + ".name";
        return StatCollector.canTranslate(key) ? StatCollector.translateToLocal(key) : name.toString();
    }

    @SuppressWarnings("unchecked")
    private static <T> T get(Class<?> owner, Object instance, String field) {
        try {
            Field f = owner.getDeclaredField(field);
            f.setAccessible(true);
            return (T) f.get(instance);
        } catch (Throwable t) {
            WitcheryNEIRituals.LOG.debug("No field {}.{}", owner.getSimpleName(), field);
            return null;
        }
    }
}

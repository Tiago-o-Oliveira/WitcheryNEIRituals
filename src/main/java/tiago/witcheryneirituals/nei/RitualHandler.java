package tiago.witcheryneirituals.nei;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.StatCollector;

import org.lwjgl.opengl.GL11;

import com.emoniph.witchery.Witchery;
import com.emoniph.witchery.ritual.RitualTraits;

import codechicken.nei.NEIServerUtils;
import codechicken.nei.PositionedStack;
import codechicken.nei.recipe.TemplateRecipeHandler;
import tiago.witcheryneirituals.config.RitualsConfig;

/**
 * One page per Witchery ritual: the circles drawn like the Book of Circle Magic draws them, the items to drop in the
 * circle, and the creatures, altar power and conditions the ritual needs.
 */
public class RitualHandler extends TemplateRecipeHandler {

    public static final String ID = "witcheryneirituals.rituals";
    public static final int WIDTH = 166, HEIGHT = 158;

    /** Witchery's own circle overlays (the book's), indexed [colour][size]: 84x84 in the top-left of a 256 sheet. */
    private static final ResourceLocation[][] CIRCLES = new ResourceLocation[3][3];
    static {
        String[] colors = { "white", "blue", "red" };
        String[] sizes = { "small", "medium", "large" };
        for (int c = 0; c < 3; c++) {
            for (int s = 0; s < 3; s++) {
                CIRCLES[c][s] = new ResourceLocation(
                    "witchery",
                    "textures/gui/circle_" + colors[c] + "_" + sizes[s] + ".png");
            }
        }
    }
    private static final ResourceLocation SLOT = new ResourceLocation("textures/gui/container/generic_54.png");

    private static final int CIRCLE_SIZE = 63; // 84 * 0.75
    private static final int ITEMS_X = 70, ITEMS_COLUMNS = 5;

    public class CachedRitual extends CachedRecipe {

        final RitualData.Ritual ritual;
        final List<PositionedStack> ingredients = new ArrayList<>();
        final List<PositionedStack> others = new ArrayList<>();
        PositionedStack result;
        /** Slot positions used, gaps included. */
        int slots;
        /** Where the text block starts. */
        final int textY;

        CachedRitual(RitualData.Ritual ritual) {
            this.ritual = ritual;
            int i = 0;
            List<ItemStack> required = new ArrayList<>(ritual.items);
            if (ritual.usesChargedAttunedStone) required.add(generic(11));
            if (ritual.usesNecroStone) required.add(generic(64));
            for (ItemStack s : required) {
                ingredients
                    .add(new PositionedStack(s, ITEMS_X + 1 + (i % ITEMS_COLUMNS) * 18, 12 + (i / ITEMS_COLUMNS) * 18));
                i++;
            }
            // optional items get a row of their own
            if (!ritual.optionalItems.isEmpty() && i % ITEMS_COLUMNS != 0) i += ITEMS_COLUMNS - i % ITEMS_COLUMNS;
            for (ItemStack s : ritual.optionalItems) {
                ingredients
                    .add(new PositionedStack(s, ITEMS_X + 1 + (i % ITEMS_COLUMNS) * 18, 12 + (i / ITEMS_COLUMNS) * 18));
                i++;
            }
            slots = i;
            int rows = Math.max(1, (i + ITEMS_COLUMNS - 1) / ITEMS_COLUMNS);
            int y = 12 + rows * 18 + 2;
            if (ritual.output != null) {
                result = new PositionedStack(ritual.output, ITEMS_X + 1 + 36, y + 1);
                y += 20;
            }
            if (Witchery.Items != null && Witchery.Items.CHALK_GOLDEN != null) {
                int c = CIRCLE_SIZE / 2 - 8;
                others.add(new PositionedStack(new ItemStack(Witchery.Items.CHALK_GOLDEN), c, 12 + c));
            }
            textY = Math.max(12 + CIRCLE_SIZE + 4, y);
        }

        @Override
        public List<PositionedStack> getIngredients() {
            return getCycledIngredients(cycleticks / 20, ingredients);
        }

        @Override
        public PositionedStack getResult() {
            return result;
        }

        @Override
        public List<PositionedStack> getOtherStacks() {
            return others;
        }

        boolean isOptional(PositionedStack stack) {
            int index = ingredients.indexOf(stack);
            return index >= ingredients.size() - ritual.optionalItems.size();
        }
    }

    private static ItemStack generic(int meta) {
        return new ItemStack(Witchery.Items.GENERIC, 1, meta);
    }

    // ------------------------------------------------------------------------------------------------------------
    // Lookups
    // ------------------------------------------------------------------------------------------------------------

    private static boolean visible(RitualData.Ritual r) {
        return r.inBook || RitualsConfig.showHiddenRituals;
    }

    @Override
    public void loadCraftingRecipes(String outputId, Object... results) {
        if (ID.equals(outputId)) {
            for (RitualData.Ritual r : RitualData.all()) if (visible(r)) arecipes.add(new CachedRitual(r));
        } else {
            super.loadCraftingRecipes(outputId, results);
        }
    }

    @Override
    public void loadCraftingRecipes(ItemStack result) {
        for (RitualData.Ritual r : RitualData.all()) {
            if (visible(r) && r.output != null && NEIServerUtils.areStacksSameTypeCrafting(r.output, result)) {
                arecipes.add(new CachedRitual(r));
            }
        }
    }

    @Override
    public void loadUsageRecipes(ItemStack ingredient) {
        int chalk = chalkColor(ingredient);
        boolean heart = Witchery.Items.CHALK_GOLDEN != null && ingredient.getItem() == Witchery.Items.CHALK_GOLDEN;
        for (RitualData.Ritual r : RitualData.all()) {
            if (!visible(r)) continue;
            if (heart || (chalk >= 0 && r.usesColor(chalk)) || consumes(r, ingredient))
                arecipes.add(new CachedRitual(r));
        }
    }

    private static boolean consumes(RitualData.Ritual r, ItemStack stack) {
        for (ItemStack s : r.items) if (NEIServerUtils.areStacksSameTypeCrafting(s, stack)) return true;
        for (ItemStack s : r.optionalItems) if (NEIServerUtils.areStacksSameTypeCrafting(s, stack)) return true;
        if (stack.getItem() == Witchery.Items.GENERIC) {
            if (r.usesChargedAttunedStone && stack.getItemDamage() == 11) return true;
            if (r.usesNecroStone && stack.getItemDamage() == 64) return true;
        }
        return false;
    }

    /** The glyph colour a chalk draws, or -1. */
    static int chalkColor(ItemStack stack) {
        Item i = stack.getItem();
        if (i == null) return -1;
        if (i == Witchery.Items.CHALK_RITUAL) return RitualData.WHITE;
        if (i == Witchery.Items.CHALK_OTHERWHERE) return RitualData.PURPLE;
        if (i == Witchery.Items.CHALK_INFERNAL) return RitualData.RED;
        return -1;
    }

    // ------------------------------------------------------------------------------------------------------------
    // Drawing
    // ------------------------------------------------------------------------------------------------------------

    @Override
    public String getRecipeName() {
        return StatCollector.translateToLocal("witcheryneirituals.tab");
    }

    @Override
    public String getOverlayIdentifier() {
        return ID;
    }

    @Override
    public String getGuiTexture() {
        return SLOT.toString();
    }

    @Override
    public int recipiesPerPage() {
        return 1;
    }

    @Override
    public void loadTransferRects() {
        transferRects.add(new RecipeTransferRect(new java.awt.Rectangle(0, 12, CIRCLE_SIZE, CIRCLE_SIZE), ID));
    }

    @Override
    public void drawBackground(int recipe) {
        CachedRitual c = (CachedRitual) arecipes.get(recipe);
        GL11.glColor4f(1, 1, 1, 1);
        Minecraft mc = Minecraft.getMinecraft();

        // circles, largest first, all on the same centre like the book
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        List<RitualData.CircleInfo> circles = new ArrayList<>(c.ritual.circles);
        circles.sort((a, b) -> b.size() - a.size());
        for (RitualData.CircleInfo ci : circles) {
            mc.getTextureManager()
                .bindTexture(CIRCLES[ci.color()][ci.size()]);
            drawScaled(0, 12, CIRCLE_SIZE, 84);
        }
        GL11.glDisable(GL11.GL_BLEND);

        // slots
        mc.getTextureManager()
            .bindTexture(SLOT);
        for (PositionedStack p : c.ingredients) drawSlot(p.relx - 1, p.rely - 1);
        if (c.ingredients.isEmpty()) drawSlot(ITEMS_X, 11);
        if (c.result != null) drawSlot(c.result.relx - 1, c.result.rely - 1);
    }

    private static void drawSlot(int x, int y) {
        Gui gui = new Gui();
        gui.drawTexturedModalRect(x, y, 7, 17, 18, 18);
    }

    /** Draws the top-left size x size texels of a 256 sheet at the given size. */
    private static void drawScaled(int x, int y, int drawn, int texels) {
        float u = texels / 256F;
        Tessellator t = Tessellator.instance;
        t.startDrawingQuads();
        t.addVertexWithUV(x, y + drawn, 0, 0, u);
        t.addVertexWithUV(x + drawn, y + drawn, 0, u, u);
        t.addVertexWithUV(x + drawn, y, 0, u, 0);
        t.addVertexWithUV(x, y, 0, 0, 0);
        t.draw();
    }

    @Override
    public void drawExtras(int recipe) {
        CachedRitual c = (CachedRitual) arecipes.get(recipe);
        RitualData.Ritual r = c.ritual;
        FontRenderer font = Minecraft.getMinecraft().fontRenderer;

        String title = font.trimStringToWidth(EnumChatFormatting.getTextWithoutFormattingCodes(r.title), WIDTH);
        font.drawString(title, (WIDTH - font.getStringWidth(title)) / 2, 0, 0x404040);

        if (r.circles.isEmpty()) {
            String any = StatCollector.translateToLocal("witcheryneirituals.anycircle");
            int y = 12 + CIRCLE_SIZE / 2 - 4;
            for (String line : font.listFormattedStringToWidth(any, CIRCLE_SIZE)) {
                font.drawString(line, (CIRCLE_SIZE - font.getStringWidth(line)) / 2, y, 0x808080);
                y += 9;
            }
        }
        if (c.result != null) {
            font.drawString("→", c.result.relx - 14, c.result.rely + 4, 0x404040);
        }

        List<String> lines = new ArrayList<>();
        if (!r.circles.isEmpty()) lines.add(tr("circles", circleNames(r)));
        for (String creature : r.creatures) lines.add(tr("sacrifice", creature));
        if (r.power > 0) lines.add(tr("power", Math.round(r.power)));
        if (r.summons != null) lines.add(tr("summons", r.summons));
        for (RitualTraits t : r.traits) lines.add(
            EnumChatFormatting.DARK_RED + tr(
                "trait." + t.name()
                    .toLowerCase()));
        if (!r.optionalItems.isEmpty()) lines.add(EnumChatFormatting.GRAY + tr("optional"));
        if (!r.inBook) lines.add(EnumChatFormatting.GRAY + tr("hidden"));

        int y = c.textY;
        for (String line : lines) {
            for (String l : font.listFormattedStringToWidth(line, WIDTH)) {
                if (y > HEIGHT - 9) return;
                font.drawString(l, 0, y, 0x404040);
                y += 9;
            }
        }
        if (!r.description.isEmpty()) {
            y += 3;
            String desc = EnumChatFormatting.getTextWithoutFormattingCodes(r.description.replace("\n", " "))
                .replaceAll(" +", " ");
            for (String l : font.listFormattedStringToWidth(desc, WIDTH)) {
                if (y > HEIGHT - 9) return;
                font.drawString(l, 0, y, 0x606060);
                y += 9;
            }
        }
    }

    private static String circleNames(RitualData.Ritual r) {
        StringBuilder sb = new StringBuilder();
        List<RitualData.CircleInfo> circles = new ArrayList<>(r.circles);
        circles.sort((a, b) -> a.size() - b.size());
        for (RitualData.CircleInfo ci : circles) {
            if (sb.length() > 0) sb.append(", ");
            sb.append(tr("circle." + ci.size() + "." + ci.color()));
        }
        return sb.toString();
    }

    @Override
    public List<String> handleItemTooltip(codechicken.nei.recipe.GuiRecipe<?> gui, ItemStack stack, List<String> tip,
        int recipe) {
        if (recipe >= 0 && recipe < arecipes.size()) {
            CachedRitual c = (CachedRitual) arecipes.get(recipe);
            for (PositionedStack p : c.ingredients) {
                if (c.isOptional(p) && p.contains(stack)) {
                    tip.add(EnumChatFormatting.GRAY + tr("optional.item"));
                    break;
                }
            }
            for (PositionedStack p : c.others) {
                if (p.contains(stack)) {
                    tip.add(EnumChatFormatting.GRAY + tr("heart"));
                    break;
                }
            }
        }
        return super.handleItemTooltip(gui, stack, tip, recipe);
    }

    static String tr(String key, Object... args) {
        return StatCollector.translateToLocalFormatted("witcheryneirituals." + key, args);
    }
}

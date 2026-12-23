package tiago.witcheryneirituals.nei;

import net.minecraft.item.ItemStack;

import com.emoniph.witchery.Witchery;

import codechicken.nei.api.API;
import codechicken.nei.api.IConfigureNEI;
import tiago.witcheryneirituals.Tags;

/** Found by NEI by its name (NEI...Config). */
public class NEIWitcheryRitualsConfig implements IConfigureNEI {

    @Override
    public void loadConfig() {
        RitualHandler handler = new RitualHandler();
        API.registerRecipeHandler(handler);
        API.registerUsageHandler(handler);
        if (Witchery.Items != null) {
            API.addRecipeCatalyst(new ItemStack(Witchery.Items.CHALK_GOLDEN), RitualHandler.ID);
            API.addRecipeCatalyst(new ItemStack(Witchery.Items.CHALK_RITUAL), RitualHandler.ID);
            API.addRecipeCatalyst(new ItemStack(Witchery.Items.CHALK_OTHERWHERE), RitualHandler.ID);
            API.addRecipeCatalyst(new ItemStack(Witchery.Items.CHALK_INFERNAL), RitualHandler.ID);
        }
    }

    @Override
    public String getName() {
        return "Witchery NEI Rituals";
    }

    @Override
    public String getVersion() {
        return Tags.VERSION;
    }
}

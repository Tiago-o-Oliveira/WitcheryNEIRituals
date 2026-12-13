package witcheryneirituals;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.common.config.Configuration;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLInterModComms;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;

/** NEI pages for Witchery's rituals. Client-side only: servers don't need it. */
@Mod(modid = WitcheryNEIRituals.MOD_ID, name = "Witchery NEI Rituals", version = Tags.VERSION,
    acceptedMinecraftVersions = "[1.7.10]", acceptableRemoteVersions = "*",
    dependencies = "required-after:witchery;required-after:NotEnoughItems")
public class WitcheryNEIRituals {

    public static final String MOD_ID = "witcheryneirituals";
    public static final Logger LOG = LogManager.getLogger(MOD_ID);

    /** Also list the rituals the book leaves out (the portable and expensive variants). */
    public static boolean showHidden = false;

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        Configuration c = new Configuration(event.getSuggestedConfigurationFile());
        c.load();
        showHidden = c.getBoolean("showHiddenRituals", "general", showHidden,
            "Also show the rituals the Book of Circle Magic doesn't list (portable and other variants).");
        if (c.hasChanged()) c.save();
    }

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        NBTTagCompound tag = new NBTTagCompound();
        tag.setString("handler", RitualHandler.ID);
        tag.setString("modName", "Witchery");
        tag.setString("modId", "witchery");
        tag.setBoolean("modRequired", true);
        tag.setString("itemName", "witchery:chalkheart");
        tag.setInteger("handlerHeight", RitualHandler.HEIGHT);
        tag.setInteger("handlerWidth", RitualHandler.WIDTH);
        tag.setInteger("maxRecipesPerPage", 1);
        FMLInterModComms.sendMessage("NotEnoughItems", "registerHandlerInfo", tag);
    }
}

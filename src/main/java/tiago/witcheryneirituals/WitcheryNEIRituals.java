package tiago.witcheryneirituals;

import net.minecraft.nbt.NBTTagCompound;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.gtnewhorizon.gtnhlib.config.ConfigException;
import com.gtnewhorizon.gtnhlib.config.ConfigurationManager;

import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLInterModComms;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import tiago.witcheryneirituals.config.RitualsConfig;
import tiago.witcheryneirituals.nei.RitualHandler;

/** NEI pages for Witchery's rituals. Client-side only: servers don't need it. */
@Mod(
    modid = WitcheryNEIRituals.MODID,
    name = "Witchery NEI Rituals",
    version = Tags.VERSION,
    acceptedMinecraftVersions = "[1.7.10]",
    acceptableRemoteVersions = "*",
    dependencies = "required-after:gtnhlib@[0.11.23,);required-after:witchery;required-after:NotEnoughItems;")
public class WitcheryNEIRituals {

    public static final String MODID = "witcheryneirituals";
    public static final Logger LOG = LogManager.getLogger(MODID);

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        try {
            ConfigurationManager.registerConfig(RitualsConfig.class);
        } catch (ConfigException e) {
            throw new RuntimeException(e);
        }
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

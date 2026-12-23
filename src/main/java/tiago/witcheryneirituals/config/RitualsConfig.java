package tiago.witcheryneirituals.config;

import com.gtnewhorizon.gtnhlib.config.Config;

import tiago.witcheryneirituals.WitcheryNEIRituals;

@Config(modid = WitcheryNEIRituals.MODID)
@Config.LangKey("witcheryneirituals.config.general")
public class RitualsConfig {

    @Config.Comment("Also show the rituals the Book of Circle Magic doesn't list (portable and other variants).")
    @Config.DefaultBoolean(false)
    public static boolean showHiddenRituals;
}

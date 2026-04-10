package org.dilideguazi.no_smithing_template_neoforged;

import com.mojang.logging.LogUtils;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import org.slf4j.Logger;

@Mod(No_smithing_template_neoforged.MOD_ID)
public class No_smithing_template_neoforged {
    public static final String MOD_ID = "no_smithing_template_neoforged";
    private static final Logger LOGGER = LogUtils.getLogger();

    public No_smithing_template_neoforged(ModContainer modContainer) {
        modContainer.registerConfig(ModConfig.Type.COMMON, Config.SPEC);
        LOGGER.info("No Smithing Template NeoForged Mod Loaded - Configured with blacklists!");
    }
}

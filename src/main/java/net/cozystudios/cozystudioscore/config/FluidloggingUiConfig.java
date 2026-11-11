package net.cozystudios.cozystudioscore.config;

import me.shedaniel.autoconfig.ConfigData;
import me.shedaniel.autoconfig.annotation.Config;
import me.shedaniel.autoconfig.annotation.ConfigEntry;

@Config(name = "fluidlogging")
public class FluidloggingUiConfig implements ConfigData {

    @ConfigEntry.Gui.Tooltip(count = 3)
    public boolean enableFluidPermeability = true;

    @ConfigEntry.Gui.Tooltip(count = 2)
    public String configFile = "config/cozystudioscore-fluidlogging.json";
}

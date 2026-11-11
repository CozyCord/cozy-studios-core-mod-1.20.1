package net.cozystudios.cozystudioscore.compat.mcaccel;

import net.cozystudios.cozystudioscore.CozyStudiosCore;
import net.fabricmc.loader.api.FabricLoader;
import org.apache.logging.log4j.Level;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.core.LogEvent;
import org.apache.logging.log4j.core.Logger;
import org.apache.logging.log4j.core.filter.AbstractFilter;

public final class McAccelLogSuppressor {

    private McAccelLogSuppressor() {}

    public static void init() {
        if (!FabricLoader.getInstance().isModLoaded("mcaccel")) return;
        try {
            Logger mcaccelLogger = (Logger) LogManager.getLogger("mcaccel");
            mcaccelLogger.addFilter(new SpamFilter());
        } catch (Throwable t) {
            CozyStudiosCore.LOGGER.info("[McAccelLogSuppressor] install skipped: {}", t.toString());
        }
    }

    private static final class SpamFilter extends AbstractFilter {
        @Override
        public Result filter(LogEvent event) {
            if (event == null || event.getLevel() != Level.WARN) return Result.NEUTRAL;
            String msg = event.getMessage() == null ? null : event.getMessage().getFormattedMessage();
            if (msg == null) return Result.NEUTRAL;
            if (msg.startsWith("block.minecraft.")
                    || msg.startsWith("block.mcaccel.")
                    || msg.startsWith("Head block:")) {
                return Result.DENY;
            }
            return Result.NEUTRAL;
        }
    }
}

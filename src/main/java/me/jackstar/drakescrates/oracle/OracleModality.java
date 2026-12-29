package me.jackstar.drakescrates.oracle;

import java.util.Locale;

/**
 * Checks whether a world belongs to a Slimefun modality, matching DrakesVotes / sBank rules.
 */
public final class OracleModality {

    public static final String BLOCKED_MESSAGE =
            "<red>El Oraculo solo esta disponible en modalidades Slimefun "
                    + "(Survival, OneBlock, SkyBlock, OneChunk).</red>";

    private OracleModality() {
    }

    public static String modalityOf(String world) {
        String w = world == null ? "" : world.toLowerCase(Locale.ROOT);
        if (w.startsWith("oneblock")) return "oneblock";
        if (w.startsWith("bskyblock")) return "skyblock";
        if (w.startsWith("onechunk")) return "onechunk";
        if (w.startsWith("towny")) return "towny";
        if (w.startsWith("clasico") || w.startsWith("world_clasico")) return "clasico";
        if (w.startsWith("laboratorio") || w.startsWith("world_lab")) return "laboratorio";
        if (w.equals("spawnwarps")) return "lobby";
        return "survival";
    }

    public static boolean isSlimefunModality(String modality) {
        return "survival".equals(modality)
                || "oneblock".equals(modality)
                || "skyblock".equals(modality)
                || "onechunk".equals(modality);
    }

    public static boolean isSlimefunWorld(String world) {
        return isSlimefunModality(modalityOf(world));
    }
}

package me.jackstar.drakescrates.oracle;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class OracleFeaturesTest {

    @Test
    void bossDetectionRejectsRenamedVanillaMobsAndAcceptsPluginBosses() {
        List<String> pdc = KeySourcesListener.DEFAULT_BOSS_PDC_KEYS;
        List<String> tags = KeySourcesListener.DEFAULT_BOSS_SCOREBOARD_TAGS;

        assertFalse(KeySourcesListener.isPluginBoss(Set.of(), Set.of(), pdc, tags));
        assertFalse(KeySourcesListener.isPluginBoss(Set.of("minecraft:custom"), Set.of("boss"), pdc, tags));

        assertTrue(KeySourcesListener.isPluginBoss(Set.of("drakesbosses:boss_type"), Set.of(), pdc, tags));
        assertTrue(KeySourcesListener.isPluginBoss(Set.of("odysseia:boss_type"), Set.of(), pdc, tags));
        assertTrue(KeySourcesListener.isPluginBoss(Set.of(), Set.of("MSC_WitherStorm"), pdc, tags));
        assertTrue(KeySourcesListener.isPluginBoss(Set.of(), Set.of("msc_jackstar_boss"), pdc, tags));
    }

    @Test
    void oracleModalityMatchesDrakesVotesSlimefunRules() {
        assertTrue(OracleModality.isSlimefunWorld("world"));
        assertTrue(OracleModality.isSlimefunWorld("world_nether"));
        assertTrue(OracleModality.isSlimefunWorld("oneblock_world"));
        assertTrue(OracleModality.isSlimefunWorld("bskyblock_world"));
        assertTrue(OracleModality.isSlimefunWorld("onechunk_world"));

        assertFalse(OracleModality.isSlimefunWorld("clasico"));
        assertFalse(OracleModality.isSlimefunWorld("world_clasico"));
        assertFalse(OracleModality.isSlimefunWorld("SpawnWarps"));
        assertFalse(OracleModality.isSlimefunWorld("laboratorio"));
        assertFalse(OracleModality.isSlimefunWorld("towny"));
    }

    @Test
    void atomicExchangeNeverDebitsPartiallyAndPreventsDoubleSpend(@TempDir Path dir) {
        OracleRepository repo = new OracleRepository(dir.resolve("oracle.db").toFile());
        UUID player = UUID.randomUUID();

        // 20 hercules -> 1 atenea
        repo.addKeys(player, "hercules", 20);
        assertTrue(repo.exchange(player, Map.of("hercules", 20), "atenea", 1));
        assertEquals(0, repo.balance(player, "hercules"));
        assertEquals(1, repo.balance(player, "atenea"));
        // Double click fails cleanly
        assertFalse(repo.exchange(player, Map.of("hercules", 20), "atenea", 1));

        // 5 atenea + 5 hefesto -> 1 zeus (fails atomically if hefesto < 5)
        repo.addKeys(player, "atenea", 4); // total 5
        repo.addKeys(player, "hefesto", 4); // insufficient
        assertFalse(repo.exchange(player, Map.of("atenea", 5, "hefesto", 5), "zeus", 1));
        assertEquals(5, repo.balance(player, "atenea"));
        assertEquals(4, repo.balance(player, "hefesto"));
        assertEquals(0, repo.balance(player, "zeus"));

        repo.addKeys(player, "hefesto", 1); // now 5
        assertTrue(repo.exchange(player, Map.of("atenea", 5, "hefesto", 5), "zeus", 1));
        assertEquals(0, repo.balance(player, "atenea"));
        assertEquals(0, repo.balance(player, "hefesto"));
        assertEquals(1, repo.balance(player, "zeus"));

        // 3 zeus + 10 hefesto -> 1 titanes
        repo.addKeys(player, "zeus", 2); // total 3
        repo.addKeys(player, "hefesto", 10);
        assertTrue(repo.exchange(player, Map.of("zeus", 3, "hefesto", 10), "titanes", 1));
        assertEquals(0, repo.balance(player, "zeus"));
        assertEquals(0, repo.balance(player, "hefesto"));
        assertEquals(1, repo.balance(player, "titanes"));
    }
}

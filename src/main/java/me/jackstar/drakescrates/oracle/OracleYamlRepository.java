package me.jackstar.drakescrates.oracle;

import me.jackstar.drakescraft.utils.MessageUtils;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;
import java.io.File;
import java.util.*;

public final class OracleYamlRepository {
    private final JavaPlugin plugin;
    private final Map<String, Relicary> relicaries = new LinkedHashMap<>();
    private final Map<String, OracleExchange> exchanges = new LinkedHashMap<>();

    public OracleYamlRepository(JavaPlugin plugin) {
        this.plugin = plugin;
        if (!new File(plugin.getDataFolder(), "oracle.yml").exists()) plugin.saveResource("oracle.yml", false);
        reload();
    }

    public void reload() {
        relicaries.clear();
        exchanges.clear();
        YamlConfiguration y = YamlConfiguration.loadConfiguration(new File(plugin.getDataFolder(), "oracle.yml"));
        ConfigurationSection all = y.getConfigurationSection("relicaries");
        if (all != null) {
            for (String id : all.getKeys(false)) {
                ConfigurationSection s = all.getConfigurationSection(id);
                if (s == null) continue;
                List<OracleReward> rewards = new ArrayList<>();
                ConfigurationSection rs = s.getConfigurationSection("rewards");
                if (rs != null) {
                    for (String rid : rs.getKeys(false)) {
                        ConfigurationSection r = rs.getConfigurationSection(rid);
                        if (r == null) continue;
                        rewards.add(new OracleReward(rid, r.getString("name", rid), r.getString("rarity", "COMUN"),
                                Math.max(.01, r.getDouble("weight", 1)), material(r.getString("material"), Material.CHEST),
                                r.getStringList("commands")));
                    }
                }
                if (!rewards.isEmpty()) {
                    relicaries.put(id.toLowerCase(Locale.ROOT),
                            new Relicary(id.toLowerCase(Locale.ROOT), s.getString("name", id), s.getString("key-name", "Ofrenda"),
                                    material(s.getString("material"), Material.ENDER_CHEST), List.copyOf(rewards)));
                }
            }
        }
        loadExchanges(y.getConfigurationSection("exchanges"));
    }

    private void loadExchanges(ConfigurationSection sec) {
        if (sec == null) {
            registerDefaultExchanges();
            return;
        }
        for (String id : sec.getKeys(false)) {
            ConfigurationSection e = sec.getConfigurationSection(id);
            if (e == null) continue;
            String output = e.getString("output", id).toLowerCase(Locale.ROOT);
            int outputAmount = Math.max(1, e.getInt("output-amount", 1));
            ConfigurationSection costSec = e.getConfigurationSection("cost");
            if (costSec == null) continue;
            Map<String, Integer> costs = new LinkedHashMap<>();
            for (String reqId : costSec.getKeys(false)) {
                int amt = costSec.getInt(reqId, 0);
                if (amt > 0) {
                    costs.put(reqId.toLowerCase(Locale.ROOT), amt);
                }
            }
            if (!costs.isEmpty() && relicaries.containsKey(output)) {
                String key = id.toLowerCase(Locale.ROOT);
                exchanges.put(key, new OracleExchange(key, e.getString("name", key), output, outputAmount, Map.copyOf(costs)));
            }
        }
    }

    private void registerDefaultExchanges() {
        addDefaultExchange("atenea", "Forjar 1x Sabiduria de Atenea", "atenea", 1, Map.of("hercules", 20));
        addDefaultExchange("zeus", "Forjar 1x Rayo del Olimpo (Zeus)", "zeus", 1, Map.of("atenea", 5, "hefesto", 5));
        addDefaultExchange("titanes", "Forjar 1x Lagrima del Caos (Titanes)", "titanes", 1, Map.of("zeus", 3, "hefesto", 10));
    }

    private void addDefaultExchange(String id, String name, String output, int amount, Map<String, Integer> costs) {
        if (relicaries.containsKey(output)) {
            exchanges.put(id, new OracleExchange(id, name, output, amount, costs));
        }
    }

    private Material material(String value, Material fallback) { try { return Material.valueOf(value == null ? fallback.name() : value.toUpperCase(Locale.ROOT)); } catch (IllegalArgumentException ex) { return fallback; } }
    /** oracle.yml completo (para secciones como key-sources). */
    public YamlConfiguration raw() { return YamlConfiguration.loadConfiguration(new File(plugin.getDataFolder(), "oracle.yml")); }
    public Collection<Relicary> all() { return Collections.unmodifiableCollection(relicaries.values()); }
    public Relicary get(String id) { return relicaries.get(id.toLowerCase(Locale.ROOT)); }
    public Collection<OracleExchange> exchanges() { return Collections.unmodifiableCollection(exchanges.values()); }
    public OracleExchange exchange(String id) { return exchanges.get(id.toLowerCase(Locale.ROOT)); }
}

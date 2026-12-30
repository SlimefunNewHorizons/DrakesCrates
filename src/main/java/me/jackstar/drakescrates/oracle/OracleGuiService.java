package me.jackstar.drakescrates.oracle;

import me.jackstar.drakescraft.utils.ItemBuilder;
import me.jackstar.drakescraft.utils.MessageUtils;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public final class OracleGuiService implements Listener {
    private static final int[] RELICARY_SLOTS = {10, 12, 14, 16, 29, 31, 33};
    private static final int[] EXCHANGE_SLOTS = {11, 13, 15, 29, 31, 33};
    private static final int EXCHANGE_BUTTON_SLOT = 49;
    private static final int BACK_BUTTON_SLOT = 49;

    private final JavaPlugin plugin;
    private final OracleService service;
    private final OracleYamlRepository relicaries;

    public OracleGuiService(JavaPlugin plugin, OracleService service, OracleYamlRepository relicaries) {
        this.plugin = plugin;
        this.service = service;
        this.relicaries = relicaries;
    }

    public void open(Player p) {
        if (!OracleModality.isSlimefunWorld(p.getWorld().getName())) {
            MessageUtils.send(p, OracleModality.BLOCKED_MESSAGE);
            return;
        }
        Inventory i = Bukkit.createInventory(new Holder(), 54, MessageUtils.parse("<dark_blue><b>The Oracle of Delphi</b></dark_blue>"));
        ItemStack frame = new ItemBuilder(Material.BLUE_STAINED_GLASS_PANE).name("<dark_blue>✦</dark_blue>").build();
        for (int s = 0; s < 54; s++) i.setItem(s, frame);
        int n = 0;
        for (Relicary r : relicaries.all()) {
            if (n >= RELICARY_SLOTS.length) break;
            int keys = service.balance(p.getUniqueId(), r.id());
            int pity = service.pity(p.getUniqueId(), r.id());
            i.setItem(RELICARY_SLOTS[n++], new ItemBuilder(r.material())
                    .name("<gold><b>" + r.name() + "</b></gold>")
                    .lore("<gray>Offering: <yellow>" + r.keyName(),
                            "<gray>Virtual keys: <aqua>" + keys,
                            "<gray>Divine Grace: <light_purple>" + pity + "/40",
                            "",
                            "<green>Left click: 1 summon",
                            "<green>Shift + click: up to 10",
                            "<yellow>Right click: view rewards")
                    .glowing()
                    .build());
        }
        i.setItem(EXCHANGE_BUTTON_SLOT, new ItemBuilder(Material.ANVIL)
                .name("<gold><b>Canjear Llaves / Key Exchange</b></gold>")
                .lore("<gray>Forja llaves superiores combinando",
                        "<gray>llaves menores en una transaccion atomica.",
                        "",
                        "<yellow>Click para abrir el altar de canje")
                .glowing()
                .build());
        p.openInventory(i);
    }

    public void openExchange(Player p) {
        if (!OracleModality.isSlimefunWorld(p.getWorld().getName())) {
            MessageUtils.send(p, OracleModality.BLOCKED_MESSAGE);
            return;
        }
        Inventory i = Bukkit.createInventory(new ExchangeHolder(), 54, MessageUtils.parse("<dark_purple><b>Altar de Canje del Oraculo</b></dark_purple>"));
        ItemStack frame = new ItemBuilder(Material.PURPLE_STAINED_GLASS_PANE).name("<dark_purple>✦</dark_purple>").build();
        for (int s = 0; s < 54; s++) i.setItem(s, frame);
        int n = 0;
        for (OracleExchange ex : service.exchanges()) {
            if (n >= EXCHANGE_SLOTS.length) break;
            Relicary out = relicaries.get(ex.outputRelicary());
            Material mat = out != null ? out.material() : Material.NETHER_STAR;
            List<String> lore = new ArrayList<>();
            lore.add("<gray>Recibes: <aqua>" + ex.outputAmount() + "x <yellow>" + (out != null ? out.keyName() : ex.outputRelicary()));
            lore.add("");
            lore.add("<gray>Costo:");
            boolean canAfford = true;
            for (Map.Entry<String, Integer> cost : ex.costs().entrySet()) {
                Relicary req = relicaries.get(cost.getKey());
                String reqName = req != null ? req.keyName() : cost.getKey();
                int have = service.balance(p.getUniqueId(), cost.getKey());
                int need = cost.getValue();
                if (have < need) canAfford = false;
                String color = have >= need ? "<green>" : "<red>";
                lore.add("  " + color + have + "/" + need + " <gray>" + reqName);
            }
            lore.add("");
            lore.add(canAfford ? "<green>Click para canjear" : "<red>Llaves insuficientes");
            ItemBuilder builder = new ItemBuilder(mat).name("<gold><b>" + ex.name() + "</b></gold>").lore(lore);
            if (canAfford) builder.glowing();
            i.setItem(EXCHANGE_SLOTS[n++], builder.build());
        }
        i.setItem(BACK_BUTTON_SLOT, new ItemBuilder(Material.ARROW)
                .name("<yellow>Volver al Oraculo")
                .build());
        p.openInventory(i);
    }

    @EventHandler
    public void click(InventoryClickEvent e) {
        if (!(e.getWhoClicked() instanceof Player p)) return;
        InventoryHolder holder = e.getView().getTopInventory().getHolder();
        if (holder instanceof PreviewHolder) {
            // The preview is read-only: a click here must never spend a key.
            e.setCancelled(true);
            return;
        }
        if (holder instanceof Holder) {
            e.setCancelled(true);
            if (!OracleModality.isSlimefunWorld(p.getWorld().getName())) {
                p.closeInventory();
                MessageUtils.send(p, OracleModality.BLOCKED_MESSAGE);
                return;
            }
            if (e.getRawSlot() < 0 || e.getRawSlot() >= 54) return;
            if (e.getRawSlot() == EXCHANGE_BUTTON_SLOT) {
                openExchange(p);
                return;
            }
            Relicary r = relicaryAt(e.getRawSlot());
            if (r == null) return;
            if (e.isRightClick()) {
                preview(p, r);
                return;
            }
            int count = e.isShiftClick() ? 10 : 1;
            int opened = 0;
            for (int x = 0; x < count; x++) {
                OracleRepository.Draw draw = service.open(p.getUniqueId(), r.id());
                if (draw == null) break;
                opened++;
                animate(p, r, draw, x * 8L);
            }
            if (opened == 0) MessageUtils.send(p, "<red>You do not have " + r.keyName() + ".</red>");
            else p.closeInventory();
            return;
        }
        if (holder instanceof ExchangeHolder) {
            e.setCancelled(true);
            if (!OracleModality.isSlimefunWorld(p.getWorld().getName())) {
                p.closeInventory();
                MessageUtils.send(p, OracleModality.BLOCKED_MESSAGE);
                return;
            }
            if (e.getRawSlot() < 0 || e.getRawSlot() >= 54) return;
            if (e.getRawSlot() == BACK_BUTTON_SLOT) {
                open(p);
                return;
            }
            OracleExchange ex = exchangeAt(e.getRawSlot());
            if (ex == null) return;
            if (service.exchange(p.getUniqueId(), ex.id())) {
                p.playSound(p.getLocation(), Sound.BLOCK_ANVIL_USE, 0.7f, 1.2f);
                MessageUtils.send(p, "<green>Canje exitoso: recibiste <yellow>" + ex.outputAmount() + "x " + ex.outputRelicary() + "<green>.</green>");
                openExchange(p);
            } else {
                p.playSound(p.getLocation(), Sound.ENTITY_VILLAGER_NO, 0.7f, 1.0f);
                MessageUtils.send(p, "<red>No tienes llaves suficientes para ese canje.</red>");
            }
        }
    }

    @EventHandler
    public void drag(InventoryDragEvent e) {
        InventoryHolder holder = e.getView().getTopInventory().getHolder();
        if (holder instanceof Holder || holder instanceof PreviewHolder || holder instanceof ExchangeHolder) {
            e.setCancelled(true);
        }
    }

    private Relicary relicaryAt(int s) {
        int i = 0;
        for (Relicary r : relicaries.all()) {
            if (i >= RELICARY_SLOTS.length) return null;
            if (RELICARY_SLOTS[i++] == s) return r;
        }
        return null;
    }

    private OracleExchange exchangeAt(int s) {
        int i = 0;
        for (OracleExchange ex : service.exchanges()) {
            if (i >= EXCHANGE_SLOTS.length) return null;
            if (EXCHANGE_SLOTS[i++] == s) return ex;
        }
        return null;
    }

    private void preview(Player p, Relicary r) {
        Inventory i = Bukkit.createInventory(new PreviewHolder(), 54, MessageUtils.parse("<gold>Prophecy: " + r.name()));
        int s = 0;
        for (OracleReward reward : r.rewards()) {
            if (s >= 54) break;
            i.setItem(s++, new ItemBuilder(reward.material())
                    .name("<gold>" + reward.name())
                    .lore("<gray>Rarity: <yellow>" + reward.rarity(), "<gray>Weight: " + reward.weight())
                    .build());
        }
        p.openInventory(i);
    }

    private void animate(Player p, Relicary r, OracleRepository.Draw d, long delay) {
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            if (!p.isOnline()) return;
            if (!OracleModality.isSlimefunWorld(p.getWorld().getName())) {
                MessageUtils.send(p, "<yellow>Saliste de una modalidad Slimefun; tu recompensa queda pendiente para <white>/oraculo reclamar</white>.");
                return;
            }
            p.playSound(p.getLocation(), Sound.ENTITY_LIGHTNING_BOLT_THUNDER, .45f, 1.4f);
            service.deliver(p, d.claimId());
            MessageUtils.send(p, "<gold>✦ <yellow>The Oracle grants you <white>" + d.reward().name() + " <gray>(" + d.reward().rarity() + ")");
            if (d.reward().isTopTier()) {
                Bukkit.broadcast(MessageUtils.parse("<light_purple>✦ [The Oracle] <gold>" + p.getName() + " received " + d.reward().name() + " ✦"));
            }
        }, 40L + delay);
    }

    private static final class Holder implements InventoryHolder {
        public Inventory getInventory() { return null; }
    }

    static final class PreviewHolder implements InventoryHolder {
        public Inventory getInventory() { return null; }
    }

    private static final class ExchangeHolder implements InventoryHolder {
        public Inventory getInventory() { return null; }
    }
}

package com.minecwork.villagerrefresh.listener;

import com.minecwork.villagerrefresh.VillagerRefreshPlugin;
import com.minecwork.villagerrefresh.villager.TradeRefresher;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.entity.Villager;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** 右键村民、以及加入服务器时解锁配方。 */
public final class RefresherListener implements Listener {

    private final VillagerRefreshPlugin plugin;
    private final Map<UUID, Long> lastUse = new HashMap<>();

    public RefresherListener(VillagerRefreshPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.NORMAL, ignoreCancelled = true)
    public void onInteractVillager(PlayerInteractEntityEvent event) {
        // 只处理主手，避免副手重复触发。
        if (event.getHand() != EquipmentSlot.HAND) {
            return;
        }
        if (!(event.getRightClicked() instanceof Villager)) {
            return;
        }

        Player player = event.getPlayer();
        ItemStack hand = player.getInventory().getItemInMainHand();
        if (!plugin.refresherItem().isRefresher(hand)) {
            return;
        }

        Villager villager = (Villager) event.getRightClicked();
        if (villager.isDead()) {
            return;
        }

        if (!player.hasPermission("villagerrefresh.use")) {
            plugin.message(player, "no-permission");
            event.setCancelled(true);
            return;
        }

        long cooldown = plugin.settings().cooldownMillis();
        long now = System.currentTimeMillis();
        Long last = lastUse.get(player.getUniqueId());
        if (cooldown > 0 && last != null && now - last < cooldown) {
            plugin.message(player, "cooldown");
            return;
        }

        TradeRefresher.Result result = TradeRefresher.refresh(villager);
        switch (result) {
            case SUCCESS:
                lastUse.put(player.getUniqueId(), now);
                plugin.playRefreshEffects(villager);
                plugin.message(player, "refreshed");
                if (plugin.settings().consumeOnUse()) {
                    consumeOne(player, hand);
                }
                if (!plugin.settings().openTradeGui()) {
                    event.setCancelled(true);
                }
                break;
            case ALREADY_TRADED:
                plugin.message(player, "already-traded");
                break;
            case NO_PROFESSION:
                plugin.message(player, "no-profession");
                break;
            case TRADING:
                plugin.message(player, "trading");
                break;
            case NO_TRADES:
                plugin.message(player, "no-trades");
                break;
            default:
                break;
        }
    }

    /** 新玩家进服时把配方加进配方书，方便直接查到合成方式。 */
    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        if (!plugin.settings().recipeEnabled() || !plugin.refresherRecipe().isRegistered()) {
            return;
        }
        NamespacedKey key = plugin.refresherRecipe().key();
        Player player = event.getPlayer();
        if (!player.hasDiscoveredRecipe(key)) {
            player.discoverRecipe(key);
        }
    }

    private void consumeOne(Player player, ItemStack hand) {
        int amount = hand.getAmount();
        if (amount <= 1) {
            player.getInventory().setItemInMainHand(new ItemStack(Material.AIR));
        } else {
            hand.setAmount(amount - 1);
            player.getInventory().setItemInMainHand(hand);
        }
    }
}

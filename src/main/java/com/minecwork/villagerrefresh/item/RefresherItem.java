package com.minecwork.villagerrefresh.item;

import com.minecwork.villagerrefresh.VillagerRefreshPlugin;
import com.minecwork.villagerrefresh.config.Settings;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

/** 村民刷新器物品的创建与识别。 */
public final class RefresherItem {

    private final VillagerRefreshPlugin plugin;
    private final NamespacedKey itemKey;

    public RefresherItem(VillagerRefreshPlugin plugin) {
        this.plugin = plugin;
        this.itemKey = new NamespacedKey(plugin, "villager_refresher");
    }

    /** 创建一颗村民刷新器。 */
    public ItemStack create() {
        Settings settings = plugin.settings();
        ItemStack stack = new ItemStack(Material.STICK);
        ItemMeta meta = stack.getItemMeta();
        if (meta == null) {
            return stack;
        }

        meta.setDisplayName(settings.itemName());
        meta.setLore(settings.itemLore());
        meta.addItemFlags(ItemFlag.HIDE_ENCHANTS, ItemFlag.HIDE_ATTRIBUTES);

        if (settings.glow()) {
            try {
                meta.addEnchant(Enchantment.LUCK, 1, true);
            } catch (RuntimeException ignored) {
                // 某些服务端版本可能移除了 LUCK，忽略即可。
            }
        }
        if (settings.customModelData() > 0) {
            meta.setCustomModelData(settings.customModelData());
        }
        meta.getPersistentDataContainer().set(itemKey, PersistentDataType.BYTE, (byte) 1);

        stack.setItemMeta(meta);
        return stack;
    }

    /** 判断物品是否为村民刷新器（按 PDC 判断，改名后依然有效）。 */
    public boolean isRefresher(ItemStack stack) {
        if (stack == null || stack.getType() != Material.STICK || !stack.hasItemMeta()) {
            return false;
        }
        ItemMeta meta = stack.getItemMeta();
        return meta != null && meta.getPersistentDataContainer().has(itemKey, PersistentDataType.BYTE);
    }

    public NamespacedKey key() {
        return itemKey;
    }
}

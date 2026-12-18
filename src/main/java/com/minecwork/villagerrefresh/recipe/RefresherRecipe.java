package com.minecwork.villagerrefresh.recipe;

import com.minecwork.villagerrefresh.VillagerRefreshPlugin;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.RecipeChoice;
import org.bukkit.inventory.ShapedRecipe;

import java.util.List;

/**
 * 村民刷新器的合成配方：
 * <pre>
 *   P P P
 *   P S P     P = 任意职业方块，S = 木棍
 *   P P P
 * </pre>
 * 八格外圈全部填职业方块即可，允许重复、允许任意组合。
 */
public final class RefresherRecipe {

    /** 1.20.1 中所有村民职业方块。 */
    public static final List<Material> PROFESSION_BLOCKS = List.of(
            Material.BLAST_FURNACE,   // 盔甲匠
            Material.SMOKER,          // 屠夫
            Material.CARTOGRAPHY_TABLE, // 制图师
            Material.BREWING_STAND,   // 牧师
            Material.COMPOSTER,       // 农民
            Material.BARREL,          // 渔夫
            Material.FLETCHING_TABLE, // 制箭师
            Material.CAULDRON,        // 皮匠
            Material.LECTERN,         // 图书管理员
            Material.STONECUTTER,     // 石匠
            Material.LOOM,            // 牧羊人
            Material.SMITHING_TABLE,  // 工具匠
            Material.GRINDSTONE       // 武器匠
    );

    private final VillagerRefreshPlugin plugin;
    private final NamespacedKey key;
    private ShapedRecipe recipe;

    public RefresherRecipe(VillagerRefreshPlugin plugin) {
        this.plugin = plugin;
        this.key = new NamespacedKey(plugin, "villager_refresher_recipe");
    }

    /** 注册（或重新注册）合成配方。 */
    public void register() {
        unregister();
        if (!plugin.settings().recipeEnabled()) {
            return;
        }

        ItemStack result = plugin.refresherItem().create();
        result.setAmount(plugin.settings().recipeResultAmount());

        ShapedRecipe shaped = new ShapedRecipe(key, result);
        shaped.shape("PPP", "PSP", "PPP");
        shaped.setIngredient('P', new RecipeChoice.MaterialChoice(
                PROFESSION_BLOCKS.toArray(new Material[0])));
        shaped.setIngredient('S', new RecipeChoice.MaterialChoice(Material.STICK));
        shaped.setGroup("villager_refresh");

        Bukkit.addRecipe(shaped);
        this.recipe = shaped;
    }

    /** 注销合成配方。 */
    public void unregister() {
        if (Bukkit.getRecipe(key) != null) {
            Bukkit.removeRecipe(key);
        }
        this.recipe = null;
    }

    public boolean isRegistered() {
        return recipe != null;
    }

    public NamespacedKey key() {
        return key;
    }
}

package com.minecwork.villagerrefresh.config;

import com.minecwork.villagerrefresh.VillagerRefreshPlugin;
import com.minecwork.villagerrefresh.util.Text;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.configuration.file.FileConfiguration;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** config.yml 的读取与缓存。 */
public final class Settings {

    private final VillagerRefreshPlugin plugin;

    private String itemName;
    private List<String> itemLore;
    private boolean glow;
    private int customModelData;
    private boolean consumeOnUse;

    private boolean recipeEnabled;
    private int recipeResultAmount;

    private boolean effectsEnabled;
    private Sound sound;
    private Particle particle;

    private int cooldownTicks;
    private boolean openTradeGui;

    private final Map<String, String> messages = new HashMap<>();
    private String prefix;

    public Settings(VillagerRefreshPlugin plugin) {
        this.plugin = plugin;
        load();
    }

    public void load() {
        plugin.reloadConfig();
        FileConfiguration config = plugin.getConfig();

        this.itemName = color(config.getString("item.name", "&6村民刷新器"));
        this.itemLore = Text.color(config.getStringList("item.lore"));
        if (this.itemLore.isEmpty()) {
            this.itemLore = Text.color(defaultLore());
        }
        this.glow = config.getBoolean("item.glow", true);
        this.customModelData = config.getInt("item.custom-model-data", 0);
        this.consumeOnUse = config.getBoolean("item.consume-on-use", false);

        this.recipeEnabled = config.getBoolean("recipe.enabled", true);
        this.recipeResultAmount = Math.max(1, config.getInt("recipe.result-amount", 1));

        this.effectsEnabled = config.getBoolean("effects.enabled", true);
        this.sound = parseSound(config.getString("effects.sound", "BLOCK_ENCHANTMENT_TABLE_USE"));
        this.particle = parseParticle(config.getString("effects.particle", "VILLAGER_HAPPY"));

        this.cooldownTicks = Math.max(0, config.getInt("cooldown-ticks", 0));
        this.openTradeGui = config.getBoolean("open-trade-gui", true);

        this.prefix = color(config.getString("messages.prefix", "&8[&6村民刷新器&8] "));
        this.messages.clear();
        if (config.isConfigurationSection("messages")) {
            for (String key : config.getConfigurationSection("messages").getKeys(false)) {
                if ("prefix".equalsIgnoreCase(key)) {
                    continue;
                }
                messages.put(key.toLowerCase(Locale.ROOT), color(config.getString("messages." + key, "")));
            }
        }
    }

    private Sound parseSound(String name) {
        if (name == null || name.isBlank()) {
            return null;
        }
        try {
            return Sound.valueOf(name.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException ex) {
            plugin.getLogger().warning("config.yml 中的音效 \"" + name + "\" 无效，已禁用音效。");
            return null;
        }
    }

    private Particle parseParticle(String name) {
        if (name == null || name.isBlank()) {
            return null;
        }
        try {
            return Particle.valueOf(name.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException ex) {
            plugin.getLogger().warning("config.yml 中的粒子 \"" + name + "\" 无效，已禁用粒子。");
            return null;
        }
    }

    private static List<String> defaultLore() {
        List<String> lore = new ArrayList<>();
        lore.add("&7右键一个&f有职业且未交易过&7的村民");
        lore.add("&7即可刷新他的交易");
        lore.add("&8(等同于拆掉并重放他的职业方块)");
        return lore;
    }

    private static String color(String text) {
        return text == null ? "" : Text.color(text);
    }

    /** 返回最终消息（含前缀与颜色），未知 key 返回空串。 */
    public String message(String key) {
        String body = messages.get(key.toLowerCase(Locale.ROOT));
        if (body == null) {
            return "";
        }
        return prefix + body;
    }

    public String itemName() {
        return itemName;
    }

    public List<String> itemLore() {
        return itemLore;
    }

    public boolean glow() {
        return glow;
    }

    public int customModelData() {
        return customModelData;
    }

    public boolean consumeOnUse() {
        return consumeOnUse;
    }

    public boolean recipeEnabled() {
        return recipeEnabled;
    }

    public int recipeResultAmount() {
        return recipeResultAmount;
    }

    public boolean effectsEnabled() {
        return effectsEnabled;
    }

    public Sound sound() {
        return sound;
    }

    public Particle particle() {
        return particle;
    }

    public int cooldownTicks() {
        return cooldownTicks;
    }

    public long cooldownMillis() {
        return cooldownTicks * 50L;
    }

    public boolean openTradeGui() {
        return openTradeGui;
    }
}

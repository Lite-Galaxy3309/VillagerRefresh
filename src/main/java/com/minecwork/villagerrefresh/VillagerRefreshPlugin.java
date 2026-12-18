package com.minecwork.villagerrefresh;

import com.minecwork.villagerrefresh.command.RefresherCommand;
import com.minecwork.villagerrefresh.config.Settings;
import com.minecwork.villagerrefresh.item.RefresherItem;
import com.minecwork.villagerrefresh.listener.RefresherListener;
import com.minecwork.villagerrefresh.recipe.RefresherRecipe;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.command.PluginCommand;
import org.bukkit.entity.Player;
import org.bukkit.entity.Villager;
import org.bukkit.plugin.java.JavaPlugin;

/**
 * 村民刷新器 / Villager Refresh.
 *
 * <p>在 Paper 1.20.1 上添加一个可合成的物品：中间一根木棍、周围 8 个职业方块。
 * 手持该物品右键"有职业但从未交易过"的村民，即可重新生成该村民的交易，
 * 效果等同于挖掉并重新放置他的职业方块。</p>
 */
public final class VillagerRefreshPlugin extends JavaPlugin {

    private Settings settings;
    private RefresherItem refresherItem;
    private RefresherRecipe refresherRecipe;

    @Override
    public void onEnable() {
        saveDefaultConfig();

        this.settings = new Settings(this);
        this.refresherItem = new RefresherItem(this);
        this.refresherRecipe = new RefresherRecipe(this);
        this.refresherRecipe.register();

        getServer().getPluginManager().registerEvents(new RefresherListener(this), this);

        PluginCommand command = getCommand("villagerrefresh");
        if (command != null) {
            RefresherCommand executor = new RefresherCommand(this);
            command.setExecutor(executor);
            command.setTabCompleter(executor);
        }

        getLogger().info("VillagerRefresh 已启用 (Paper 1.20.1)。");
    }

    @Override
    public void onDisable() {
        if (refresherRecipe != null) {
            refresherRecipe.unregister();
        }
        getLogger().info("VillagerRefresh 已关闭。");
    }

    /** 重载 config.yml，并重新注册合成配方。 */
    public void reloadEverything() {
        settings.load();
        refresherRecipe.register();
    }

    /** 刷新成功后的音效与粒子。 */
    public void playRefreshEffects(Villager villager) {
        if (!settings.effectsEnabled()) {
            return;
        }
        World world = villager.getWorld();
        Sound sound = settings.sound();
        if (sound != null) {
            world.playSound(villager.getLocation(), sound, 1.0f, 1.2f);
        }
        Particle particle = settings.particle();
        if (particle != null) {
            world.spawnParticle(particle, villager.getLocation().add(0.0, 1.1, 0.0),
                    14, 0.4, 0.5, 0.4, 0.01);
        }
    }

    /** 给玩家发送一条可配置的消息。 */
    public void message(Player player, String key) {
        String message = settings.message(key);
        if (message != null && !message.isEmpty()) {
            player.sendMessage(message);
        }
    }

    /** 给命令发送者发送一条可配置的消息。 */
    public void message(org.bukkit.command.CommandSender sender, String key) {
        String message = settings.message(key);
        if (message != null && !message.isEmpty()) {
            sender.sendMessage(message);
        }
    }

    public Settings settings() {
        return settings;
    }

    public RefresherItem refresherItem() {
        return refresherItem;
    }

    public RefresherRecipe refresherRecipe() {
        return refresherRecipe;
    }
}

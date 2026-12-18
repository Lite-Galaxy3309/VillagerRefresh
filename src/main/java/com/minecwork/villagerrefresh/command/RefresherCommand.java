package com.minecwork.villagerrefresh.command;

import com.minecwork.villagerrefresh.VillagerRefreshPlugin;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** /villagerrefresh give|reload */
public final class RefresherCommand implements CommandExecutor, TabCompleter {

    private static final List<String> SUBCOMMANDS = List.of("give", "reload");

    private final VillagerRefreshPlugin plugin;

    public RefresherCommand(VillagerRefreshPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) {
            sendHelp(sender, label);
            return true;
        }

        switch (args[0].toLowerCase(Locale.ROOT)) {
            case "give":
                return give(sender, args);
            case "reload":
                return reload(sender);
            default:
                sendHelp(sender, label);
                return true;
        }
    }

    private boolean give(CommandSender sender, String[] args) {
        if (!sender.hasPermission("villagerrefresh.command.give")) {
            plugin.message(sender, "no-command-permission");
            return true;
        }

        Player target;
        if (args.length >= 2) {
            target = Bukkit.getPlayerExact(args[1]);
            if (target == null) {
                plugin.message(sender, "player-not-found");
                return true;
            }
        } else if (sender instanceof Player) {
            target = (Player) sender;
        } else {
            plugin.message(sender, "player-only");
            return true;
        }

        int amount = 1;
        if (args.length >= 3) {
            try {
                amount = Integer.parseInt(args[2]);
            } catch (NumberFormatException ignored) {
                amount = 1;
            }
        }
        amount = Math.max(1, Math.min(64, amount));

        ItemStack item = plugin.refresherItem().create();
        item.setAmount(amount);
        target.getInventory().addItem(item).values()
                .forEach(leftover -> target.getWorld().dropItemNaturally(target.getLocation(), leftover));

        if (!target.equals(sender)) {
            plugin.message(target, "received");
        }
        sender.sendMessage(plugin.settings().message("given")
                .replace("%player%", target.getName())
                .replace("%amount%", String.valueOf(amount)));
        return true;
    }

    private boolean reload(CommandSender sender) {
        if (!sender.hasPermission("villagerrefresh.command.reload")) {
            plugin.message(sender, "no-command-permission");
            return true;
        }
        plugin.reloadEverything();
        plugin.message(sender, "reloaded");
        return true;
    }

    private void sendHelp(CommandSender sender, String label) {
        sender.sendMessage(plugin.settings().message("help-header"));
        sender.sendMessage(plugin.settings().message("help-give").replace("%label%", label));
        sender.sendMessage(plugin.settings().message("help-reload").replace("%label%", label));
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        List<String> result = new ArrayList<>();
        if (args.length == 1) {
            for (String sub : SUBCOMMANDS) {
                if (sub.startsWith(args[0].toLowerCase(Locale.ROOT))) {
                    result.add(sub);
                }
            }
            return result;
        }
        if (args.length == 2 && "give".equalsIgnoreCase(args[0])
                && sender.hasPermission("villagerrefresh.command.give")) {
            for (Player player : Bukkit.getOnlinePlayers()) {
                if (player.getName().toLowerCase(Locale.ROOT).startsWith(args[1].toLowerCase(Locale.ROOT))) {
                    result.add(player.getName());
                }
            }
            return result;
        }
        if (args.length == 3 && "give".equalsIgnoreCase(args[0])) {
            result.add("1");
            result.add("8");
            result.add("16");
        }
        return result;
    }
}

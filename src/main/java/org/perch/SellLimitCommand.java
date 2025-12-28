package org.perch;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.time.Duration;
import java.time.ZoneId;
import java.time.ZonedDateTime;

public class SellLimitCommand implements CommandExecutor {

    private static final ZoneId RESET_ZONE = ZoneId.of("UTC");
    private static final int RESET_HOUR = 0;
    private static final int RESET_MINUTE = 0;

    private final PerchShopLimits plugin;

    public SellLimitCommand(PerchShopLimits plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        SellLimitListener listener = plugin.getSellLimitListener();

        String resetsInline = ChatColor.DARK_GRAY + " (resets in " +
                ChatColor.GRAY + formatDurationShort(timeUntilNextUtcReset()) + ChatColor.DARK_GRAY + ")";

        if (args.length == 0) {
            // /limit (self)
            if (!(sender instanceof Player)) {
                sender.sendMessage(ChatColor.RED + "Only players can use this command without arguments.");
                return true;
            }
            Player player = (Player) sender;
            double sold = listener.getSoldAmount(player.getUniqueId());
            double limit = listener.getDailyLimit();

            player.sendMessage(
                    ChatColor.GRAY + "You have earned $" + ChatColor.WHITE + String.format("%.2f", sold) +
                            ChatColor.GRAY + " using /shop today. Your daily limit is $" + ChatColor.WHITE +
                            String.format("%.2f", limit) + ChatColor.GRAY + "." + resetsInline
            );
            return true;
        } else {
            // /limit <player>
            if (!sender.hasPermission("perchshoplimits.check.others")) {
                sender.sendMessage(ChatColor.RED + "You do not have permission to check others' limits.");
                return true;
            }
            Player target = Bukkit.getPlayer(args[0]);
            if (target == null) {
                sender.sendMessage(ChatColor.RED + "Player not found or not online.");
                return true;
            }
            double sold = listener.getSoldAmount(target.getUniqueId());
            double limit = listener.getDailyLimit();

            sender.sendMessage(
                    ChatColor.GREEN + target.getName() + ChatColor.GRAY + " has earned $" + ChatColor.WHITE +
                            String.format("%.2f", sold) + ChatColor.GRAY + " today. Their daily limit is $" +
                            ChatColor.WHITE + String.format("%.2f", limit) + ChatColor.GRAY + "." + resetsInline
            );
            return true;
        }
    }

    /** Time until next reset at 00:00 UTC. */
    private Duration timeUntilNextUtcReset() {
        ZonedDateTime now = ZonedDateTime.now(RESET_ZONE).withSecond(0).withNano(0);
        ZonedDateTime next = now.withHour(RESET_HOUR).withMinute(RESET_MINUTE);
        if (!now.isBefore(next)) next = next.plusDays(1);
        return Duration.between(now, next);
    }

    private String formatDurationShort(Duration d) {
        long seconds = d.getSeconds();
        long h = seconds / 3600;
        long m = (seconds % 3600) / 60;
        long s = seconds % 60;

        if (h > 0) return h + "h " + m + "m " + s + "s";
        if (m > 0) return m + "m " + s + "s";
        return s + "s";
    }
}

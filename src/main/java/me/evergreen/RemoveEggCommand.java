package me.evergreen;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.World;
import org.bukkit.boss.DragonBattle;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;

public class RemoveEggCommand implements CommandExecutor {

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {

        World world = Bukkit.getWorld("ResourceEnd");

        if (world == null) {
            Bukkit.getConsoleSender().sendMessage(ChatColor.RED + "[EvergreenEventUtilities] Error: Could not find a world named 'ResourceEnd'. Is it loaded?");
            return true;
        }

        DragonBattle battle = world.getEnderDragonBattle();

        if (battle != null) {
            battle.setPreviouslyKilled(true);

            Bukkit.getConsoleSender().sendMessage(ChatColor.GREEN + "[EvergreenEventUtilities] Success! The Resource End dragon is now set to 'previously killed'. No egg or massive XP will drop.");
        } else {
            Bukkit.getConsoleSender().sendMessage(ChatColor.YELLOW + "[EvergreenEventUtilities] Warning: No Dragon Battle data found in the ResourceEnd world right now. (Has the portal generated yet?)");
        }

        return true;
    }
}
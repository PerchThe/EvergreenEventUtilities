package me.evergreen.listeners;

import me.evergreen.EventUtilities;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.EnderDragon;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;

import java.util.HashMap;

public class DragonKillListener implements Listener {

    private final NamespacedKey hasKilledKey;

    public DragonKillListener(EventUtilities plugin) {
        this.hasKilledKey = new NamespacedKey(plugin, "has_killed_dragon");
    }

    @EventHandler
    public void onDragonKill(EntityDeathEvent event) {
        if (!(event.getEntity() instanceof EnderDragon)) return;

        Player killer = event.getEntity().getKiller();
        if (killer == null) return;

        if (killer.hasPermission("altaccount")) {
            return;
        }

        PersistentDataContainer pdc = killer.getPersistentDataContainer();

        if (pdc.has(hasKilledKey, PersistentDataType.BYTE)) {
            return;
        }

        pdc.set(hasKilledKey, PersistentDataType.BYTE, (byte) 1);

        ItemStack egg = new ItemStack(Material.DRAGON_EGG);
        HashMap<Integer, ItemStack> leftover = killer.getInventory().addItem(egg);

        if (!leftover.isEmpty()) {
            killer.getWorld().dropItemNaturally(killer.getLocation(), egg);
        }

        killer.sendMessage("§8» §fYou landed the final blow! You gained a §5Dragon Egg.");
    }
}
package dev.adenvt.sharediscount;

import org.bukkit.Location;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Villager;
import org.bukkit.entity.ZombieVillager;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityTransformEvent;
import org.bukkit.event.player.PlayerInteractAtEntityEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.plugin.Plugin;

public final class CureDiscountListener implements Listener {

    private final Plugin plugin;

    public CureDiscountListener(Plugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler(ignoreCancelled = true)
    public void onInteract(PlayerInteractEntityEvent event) {
        handleInteract(event);
    }

    @EventHandler(ignoreCancelled = true)
    public void onInteractAt(PlayerInteractAtEntityEvent event) {
        handleInteract(event);
    }

    private void handleInteract(PlayerInteractEntityEvent event) {
        if (event.getRightClicked() instanceof Villager villager) {
            VillagerDiscounts.shareWith(villager, event.getPlayer().getUniqueId());
        }
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.MONITOR)
    public void onEntityTransform(EntityTransformEvent event) {
        if (event.getTransformReason() != EntityTransformEvent.TransformReason.CURED) {
            return;
        }
        if (!(event.getEntity() instanceof ZombieVillager zombieVillager)) {
            return;
        }

        OfflinePlayer curer = zombieVillager.getConversionPlayer();
        String curerName;
        if (curer == null) {
            curerName = "unknown";
        } else if (curer.getName() != null) {
            curerName = curer.getName();
        } else {
            curerName = curer.getUniqueId().toString();
        }

        Location location = zombieVillager.getLocation();
        plugin.getLogger().info("Villager cured by " + curerName + " at "
                + zombieVillager.getWorld().getName() + " "
                + location.getBlockX() + " " + location.getBlockY() + " " + location.getBlockZ()
                + "; cure discount will be shared with all players.");
    }
}

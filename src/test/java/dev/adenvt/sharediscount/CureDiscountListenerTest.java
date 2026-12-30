package dev.adenvt.sharediscount;

import com.destroystokyo.paper.entity.villager.Reputation;
import com.destroystokyo.paper.entity.villager.ReputationType;
import org.bukkit.Location;
import org.bukkit.OfflinePlayer;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.entity.Villager;
import org.bukkit.entity.ZombieVillager;
import org.bukkit.event.entity.EntityTransformEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.plugin.Plugin;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.logging.Handler;
import java.util.logging.Level;
import java.util.logging.LogRecord;
import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class CureDiscountListenerTest {

    @Test
    void sharesDiscountWhenPlayerInteractsWithVillager() {
        UUID curer = UUID.randomUUID();
        UUID trader = UUID.randomUUID();
        Villager villager = mock(Villager.class);
        PlayerInteractEntityEvent event = mock(PlayerInteractEntityEvent.class);
        Player player = mock(Player.class);
        when(event.getRightClicked()).thenReturn(villager);
        when(event.getPlayer()).thenReturn(player);
        when(player.getUniqueId()).thenReturn(trader);

        Reputation curerReputation = new Reputation();
        curerReputation.setReputation(ReputationType.MAJOR_POSITIVE, 20);
        when(villager.getReputations()).thenReturn(Map.of(curer, curerReputation));
        when(villager.getReputation(trader)).thenReturn(new Reputation());

        new CureDiscountListener(mock(Plugin.class)).onInteract(event);

        ArgumentCaptor<Reputation> captor = ArgumentCaptor.forClass(Reputation.class);
        verify(villager).setReputation(eq(trader), captor.capture());
        assertEquals(20, captor.getValue().getReputation(ReputationType.MAJOR_POSITIVE));
    }

    @Test
    void logsCureToServerConsole() {
        List<LogRecord> records = new ArrayList<>();
        Logger logger = Logger.getLogger("ShareDiscountTest");
        logger.setUseParentHandlers(false);
        logger.addHandler(new Handler() {
            @Override
            public void publish(LogRecord record) {
                records.add(record);
            }

            @Override
            public void flush() {
            }

            @Override
            public void close() {
            }
        });

        Plugin plugin = mock(Plugin.class);
        when(plugin.getLogger()).thenReturn(logger);

        ZombieVillager zombie = mock(ZombieVillager.class);
        OfflinePlayer curer = mock(OfflinePlayer.class);
        World world = mock(World.class);
        Location location = mock(Location.class);
        when(location.getBlockX()).thenReturn(10);
        when(location.getBlockY()).thenReturn(64);
        when(location.getBlockZ()).thenReturn(-20);
        when(curer.getName()).thenReturn("Alex");
        when(zombie.getConversionPlayer()).thenReturn(curer);
        when(zombie.getLocation()).thenReturn(location);
        when(zombie.getWorld()).thenReturn(world);
        when(world.getName()).thenReturn("world");

        EntityTransformEvent event = mock(EntityTransformEvent.class);
        when(event.getTransformReason()).thenReturn(EntityTransformEvent.TransformReason.CURED);
        when(event.getEntity()).thenReturn(zombie);

        new CureDiscountListener(plugin).onEntityTransform(event);

        assertEquals(1, records.size());
        LogRecord record = records.getFirst();
        assertEquals(Level.INFO, record.getLevel());
        assertEquals(
                "Villager cured by Alex at world 10 64 -20; cure discount will be shared with all players.",
                record.getMessage());
    }
}

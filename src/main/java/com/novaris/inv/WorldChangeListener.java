package com.novaris.inv;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerChangedWorldEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

public class WorldChangeListener implements Listener {

    private final NovarisInv plugin;
    private final InventoryManager manager;

    public WorldChangeListener(NovarisInv plugin, InventoryManager manager) {
        this.plugin = plugin;
        this.manager = manager;
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onWorldChange(PlayerChangedWorldEvent event) {
        Player player = event.getPlayer();
        String eskiGrup = manager.getGroupForWorld(event.getFrom().getName());
        String yeniGrup = manager.getGroupForWorld(player.getWorld().getName());

        if (eskiGrup.equalsIgnoreCase(yeniGrup)) {
            return;
        }

        manager.savePlayerGroup(player, eskiGrup);
        Bukkit.getScheduler().runTask(plugin, () -> {
            if (player.isOnline()) {
                manager.loadPlayerGroup(player, yeniGrup);
            }
        });
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        String grup = manager.getGroupForWorld(player.getWorld().getName());
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            if (player.isOnline()) {
                manager.loadPlayerGroup(player, grup);
            }
        }, 5L);
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();
        String grup = manager.getGroupForWorld(player.getWorld().getName());
        manager.savePlayerGroup(player, grup);
    }
}

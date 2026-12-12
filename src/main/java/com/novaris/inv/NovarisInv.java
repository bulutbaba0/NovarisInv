package com.novaris.inv;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

public class NovarisInv extends JavaPlugin {

    private InventoryManager inventoryManager;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        this.inventoryManager = new InventoryManager(this);
        this.inventoryManager.loadData();

        getServer().getPluginManager().registerEvents(new WorldChangeListener(this, inventoryManager), this);

        long dakika = getConfig().getLong("ayarlar.otomatik-kayit-dakika", 5L);
        if (dakika > 0L) {
            long ticks = dakika * 60L * 20L;
            Bukkit.getScheduler().runTaskTimerAsynchronously(this, () -> inventoryManager.saveData(), ticks, ticks);
        }

        getLogger().info("NovarisInv aktif edildi!");
    }

    @Override
    public void onDisable() {
        if (inventoryManager != null) {
            for (Player player : Bukkit.getOnlinePlayers()) {
                String grup = inventoryManager.getGroupForWorld(player.getWorld().getName());
                inventoryManager.savePlayerGroup(player, grup);
            }
            inventoryManager.saveData();
        }
        getLogger().info("NovarisInv kapatildi ve tum envanterler kaydedildi.");
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!command.getName().equalsIgnoreCase("novarisinv")) {
            return false;
        }

        String prefix = renk(getConfig().getString("mesajlar.prefix", "&6&lNOVARIS &8» &7"));
        if (!sender.hasPermission("novaris.inv.admin")) {
            sender.sendMessage(prefix + renk(getConfig().getString("mesajlar.yetki-yok", "&cYetkiniz yok.")));
            return true;
        }

        for (Player player : Bukkit.getOnlinePlayers()) {
            String grup = inventoryManager.getGroupForWorld(player.getWorld().getName());
            inventoryManager.savePlayerGroup(player, grup);
        }
        reloadConfig();
        inventoryManager.loadGroups();
        inventoryManager.saveData();

        sender.sendMessage(prefix + renk(getConfig().getString("mesajlar.yenilendi", "&aYenilendi!")));
        return true;
    }

    public String renk(String metin) {
        return ChatColor.translateAlternateColorCodes('&', metin == null ? "" : metin);
    }

    public InventoryManager getInventoryManager() {
        return inventoryManager;
    }
}

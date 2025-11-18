package de.eisboot.iceboat.gui;

import de.eisboot.iceboat.Eisboot;
import de.eisboot.iceboat.model.Track;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.List;

/**
 * GUI für Renn-Einladungen.
 * Zeigt Optionen zum Beitreten, Später oder Blockieren.
 */
public class InviteGUI implements Listener {
    
    private final Eisboot plugin;
    private final Player player;
    private final Track track;
    private final Inventory inventory;
    
    public InviteGUI(Eisboot plugin, Player player, Track track) {
        this.plugin = plugin;
        this.player = player;
        this.track = track;
        
        // Erstelle Inventar
        String title = plugin.getConfigLoader().getMessage("gui-invite-title");
        this.inventory = Bukkit.createInventory(null, 27, Component.text(title));
        
        setupItems();
        
        // Registriere Listener
        plugin.getServer().getPluginManager().registerEvents(this, plugin);
    }
    
    /**
     * Richtet die Items im Inventar ein.
     */
    private void setupItems() {
        // Beitreten (Grüner Schleimball)
        ItemStack joinItem = new ItemStack(Material.SLIME_BALL);
        ItemMeta joinMeta = joinItem.getItemMeta();
        joinMeta.displayName(Component.text(plugin.getConfigLoader().getMessage("gui-join-name")));
        
        List<Component> joinLore = new ArrayList<>();
        for (String line : plugin.getConfigLoader().getConfig().getStringList("messages.gui-join-lore")) {
            joinLore.add(Component.text(line.replace("{track}", track.getName())
                .replace("&", "§")));
        }
        joinMeta.lore(joinLore);
        joinItem.setItemMeta(joinMeta);
        
        // Später (Gelber Farbstoff)
        ItemStack laterItem = new ItemStack(Material.YELLOW_DYE);
        ItemMeta laterMeta = laterItem.getItemMeta();
        laterMeta.displayName(Component.text(plugin.getConfigLoader().getMessage("gui-later-name")));
        
        List<Component> laterLore = new ArrayList<>();
        for (String line : plugin.getConfigLoader().getConfig().getStringList("messages.gui-later-lore")) {
            laterLore.add(Component.text(line.replace("&", "§")));
        }
        laterMeta.lore(laterLore);
        laterItem.setItemMeta(laterMeta);
        
        // Nicht mehr anzeigen (Barriere)
        ItemStack neverItem = new ItemStack(Material.BARRIER);
        ItemMeta neverMeta = neverItem.getItemMeta();
        neverMeta.displayName(Component.text(plugin.getConfigLoader().getMessage("gui-never-name")));
        
        List<Component> neverLore = new ArrayList<>();
        for (String line : plugin.getConfigLoader().getConfig().getStringList("messages.gui-never-lore")) {
            neverLore.add(Component.text(line.replace("&", "§")));
        }
        neverMeta.lore(neverLore);
        neverItem.setItemMeta(neverMeta);
        
        // Setze Items
        inventory.setItem(11, joinItem);
        inventory.setItem(13, laterItem);
        inventory.setItem(15, neverItem);
        
        // Fülle mit Glasscheiben
        ItemStack glass = new ItemStack(Material.GRAY_STAINED_GLASS_PANE);
        ItemMeta glassMeta = glass.getItemMeta();
        glassMeta.displayName(Component.text(" "));
        glass.setItemMeta(glassMeta);
        
        for (int i = 0; i < 27; i++) {
            if (inventory.getItem(i) == null) {
                inventory.setItem(i, glass);
            }
        }
    }
    
    /**
     * Öffnet das GUI für den Spieler.
     */
    public void open() {
        player.openInventory(inventory);
    }
    
    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (!event.getInventory().equals(inventory)) return;
        if (!(event.getWhoClicked() instanceof Player)) return;
        
        event.setCancelled(true);
        
        Player clicker = (Player) event.getWhoClicked();
        if (!clicker.equals(player)) return;
        
        ItemStack clicked = event.getCurrentItem();
        if (clicked == null || clicked.getType() == Material.AIR) return;
        
        // Schließe GUI
        clicker.closeInventory();
        
        // Verarbeite Klick
        switch (clicked.getType()) {
            case SLIME_BALL:
                // Beitreten
                handleJoin();
                break;
                
            case YELLOW_DYE:
                // Später
                handleLater();
                break;
                
            case BARRIER:
                // Nicht mehr anzeigen
                handleNever();
                break;
        }
        
        // Deregistriere Listener
        HandlerList.unregisterAll(this);
    }
    
    /**
     * Verarbeitet Beitreten.
     */
    private void handleJoin() {
        player.performCommand("race join " + track.getName());
    }
    
    /**
     * Verarbeitet Später.
     */
    private void handleLater() {
        // Setze Cooldown zurück
        plugin.getInviteManager().resetCooldown(player.getUniqueId());
        player.sendMessage(plugin.getConfigLoader().getMessage("prefix") + 
            "§7Du wirst später erneut eingeladen.");
    }
    
    /**
     * Verarbeitet Nicht mehr anzeigen.
     */
    private void handleNever() {
        plugin.getInviteManager().blockInvites(player.getUniqueId());
        player.sendMessage(plugin.getConfigLoader().getMessage("prefix") + 
            "§7Einladungen für diese Session blockiert.");
    }
}

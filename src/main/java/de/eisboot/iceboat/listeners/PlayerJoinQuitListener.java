package de.eisboot.iceboat.listeners;

import de.eisboot.iceboat.Eisboot;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

/**
 * Listener für Spieler-Join und Quit Events.
 * Bereinigt Daten und entfernt Spieler aus Rennen.
 */
public class PlayerJoinQuitListener implements Listener {
    
    private final Eisboot plugin;
    
    public PlayerJoinQuitListener(Eisboot plugin) {
        this.plugin = plugin;
    }
    
    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        
        // Entsperre Einladungen
        plugin.getInviteManager().unblockInvites(player.getUniqueId());
    }
    
    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();
        
        // Entferne aus Rennen
        if (plugin.getRaceManager().isInRace(player)) {
            plugin.getRaceManager().leaveRace(player);
        }
        
        // Bereinige Manager-Daten
        plugin.getInviteManager().cleanup(player.getUniqueId());
        plugin.getGhostManager().cleanup(player.getUniqueId());
    }
}

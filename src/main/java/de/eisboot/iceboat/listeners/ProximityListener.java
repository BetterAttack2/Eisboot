package de.eisboot.iceboat.listeners;

import de.eisboot.iceboat.Eisboot;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerMoveEvent;

/**
 * Listener für Spieler-Bewegungen.
 * Prüft Nähe zu Strecken und sendet Einladungen.
 */
public class ProximityListener implements Listener {
    
    private final Eisboot plugin;
    private int tickCounter = 0;
    
    public ProximityListener(Eisboot plugin) {
        this.plugin = plugin;
    }
    
    @EventHandler
    public void onPlayerMove(PlayerMoveEvent event) {
        // Optimierung: Prüfe nur alle 20 Ticks (1 Sekunde)
        tickCounter++;
        if (tickCounter % 20 != 0) return;
        
        Player player = event.getPlayer();
        
        // Prüfe Nähe zu Strecken
        plugin.getInviteManager().checkProximity(player);
    }
}

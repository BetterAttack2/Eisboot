package de.eisboot.iceboat.tasks;

import de.eisboot.iceboat.Eisboot;
import de.eisboot.iceboat.model.RaceState;
import de.eisboot.iceboat.util.MathUtil;
import de.eisboot.iceboat.util.TimeFormatter;
import net.kyori.adventure.text.Component;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.List;
import java.util.UUID;

/**
 * Task für das Live-Overlay (ActionBar).
 * Zeigt Platz, Runde, Zeit und Abstand zum Nächsten.
 */
public class OverlayTask extends BukkitRunnable {
    
    private final Eisboot plugin;
    
    public OverlayTask(Eisboot plugin) {
        this.plugin = plugin;
    }
    
    @Override
    public void run() {
        if (!plugin.getConfigLoader().isOverlayEnabled()) return;
        
        for (RaceState race : plugin.getRaceManager().getAllRaces()) {
            if (race.getStatus() != RaceState.RaceStatus.RUNNING) continue;
            
            updateOverlay(race);
        }
    }
    
    /**
     * Aktualisiert das Overlay für alle Spieler in einem Rennen.
     */
    private void updateOverlay(RaceState race) {
        List<RaceState.PlayerRaceData> sortedPlayers = race.getSortedPlayers();
        
        for (int i = 0; i < sortedPlayers.size(); i++) {
            RaceState.PlayerRaceData playerData = sortedPlayers.get(i);
            Player player = plugin.getServer().getPlayer(playerData.getPlayerId());
            
            if (player == null || !player.isOnline()) continue;
            if (playerData.isFinished()) continue;
            
            int position = i + 1;
            int lap = playerData.getCurrentLap();
            int maxLaps = race.getTrack().getTotalLaps();
            long time = playerData.getCurrentTime();
            
            // Berechne Abstand zum Nächsten
            String distance = calculateDistance(sortedPlayers, i, player);
            
            // Formatiere Overlay
            String overlay = plugin.getConfigLoader().getOverlayFormat()
                .replace("{position}", String.valueOf(position))
                .replace("{lap}", String.valueOf(lap))
                .replace("{maxLaps}", String.valueOf(maxLaps))
                .replace("{time}", TimeFormatter.formatCompact(time))
                .replace("{distance}", distance);
            
            // Sende ActionBar
            player.sendActionBar(Component.text(overlay));
        }
    }
    
    /**
     * Berechnet den Abstand zum nächsten Spieler.
     */
    private String calculateDistance(List<RaceState.PlayerRaceData> sortedPlayers, 
                                     int currentIndex, Player player) {
        if (currentIndex == 0) {
            return "---"; // Führender hat keinen Abstand
        }
        
        RaceState.PlayerRaceData playerAhead = sortedPlayers.get(currentIndex - 1);
        Player aheadPlayer = plugin.getServer().getPlayer(playerAhead.getPlayerId());
        
        if (aheadPlayer == null || !aheadPlayer.isOnline()) {
            return "---";
        }
        
        // Berechne 2D-Distanz
        double dist = MathUtil.distance2D(player.getLocation(), aheadPlayer.getLocation());
        
        return String.format("%.1f", dist);
    }
}

package de.eisboot.iceboat.tasks;

import de.eisboot.iceboat.Eisboot;
import de.eisboot.iceboat.model.GhostData;
import de.eisboot.iceboat.model.RaceState;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.UUID;

/**
 * Task für die Wiedergabe von Ghost-Racern.
 * Zeigt Ghost-Bewegungen als Partikel an.
 */
public class GhostPlaybackTask extends BukkitRunnable {
    
    private final Eisboot plugin;
    
    public GhostPlaybackTask(Eisboot plugin) {
        this.plugin = plugin;
    }
    
    @Override
    public void run() {
        if (!plugin.getConfigLoader().isGhostEnabled()) return;
        
        for (RaceState race : plugin.getRaceManager().getAllRaces()) {
            if (race.getStatus() != RaceState.RaceStatus.RUNNING) continue;
            
            playbackGhosts(race);
        }
    }
    
    /**
     * Spielt Ghosts für alle Spieler in einem Rennen ab.
     */
    private void playbackGhosts(RaceState race) {
        for (UUID playerId : race.getAllPlayerData().keySet()) {
            Player player = plugin.getServer().getPlayer(playerId);
            if (player == null || !player.isOnline()) continue;
            
            // Prüfe ob Ghost aktiv
            if (!plugin.getGhostManager().hasActiveGhost(playerId)) continue;
            
            String trackName = plugin.getGhostManager().getActiveGhostTrack(playerId);
            if (trackName == null) continue;
            
            // Hole besten Ghost
            GhostData ghost = plugin.getGhostManager().getBestGhost(trackName);
            if (ghost == null) continue;
            
            // Berechne aktuelle Zeit im Rennen
            RaceState.PlayerRaceData playerData = race.getPlayerData(playerId);
            if (playerData == null || playerData.isFinished()) continue;
            
            long currentTime = playerData.getCurrentTime();
            
            // Hole Ghost-Position für diese Zeit
            Location ghostLocation = ghost.getLocationAt(currentTime);
            if (ghostLocation == null) continue;
            
            // Zeige Ghost als Partikel
            displayGhost(player, ghostLocation);
        }
    }
    
    /**
     * Zeigt einen Ghost als Partikel an.
     */
    private void displayGhost(Player player, Location location) {
        // Prüfe Partikel-Interval
        if (player.getTicksLived() % plugin.getConfigLoader().getGhostParticleInterval() != 0) {
            return;
        }
        
        // Spawne Partikel
        player.spawnParticle(
            Particle.SNOWFLAKE,
            location,
            3,
            0.2, 0.5, 0.2,
            0.01
        );
        
        // Optional: Zusätzliche visuelle Effekte
        player.spawnParticle(
            Particle.END_ROD,
            location.clone().add(0, 0.5, 0),
            1,
            0, 0, 0,
            0
        );
    }
}

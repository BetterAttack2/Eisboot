package de.eisboot.iceboat.listeners;

import de.eisboot.iceboat.Eisboot;
import de.eisboot.iceboat.model.Checkpoint;
import de.eisboot.iceboat.model.RaceState;
import de.eisboot.iceboat.model.Track;
import de.eisboot.iceboat.util.TimeFormatter;
import net.kyori.adventure.text.Component;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.entity.Boat;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.vehicle.VehicleMoveEvent;

import java.util.List;

/**
 * Listener für Checkpoint-Erkennung.
 * Prüft, ob Spieler Checkpoints passieren und verarbeitet Rundenlogik.
 */
public class CheckpointListener implements Listener {
    
    private final Eisboot plugin;
    
    public CheckpointListener(Eisboot plugin) {
        this.plugin = plugin;
    }
    
    @EventHandler
    public void onVehicleMove(VehicleMoveEvent event) {
        if (!(event.getVehicle() instanceof Boat)) return;
        if (event.getVehicle().getPassengers().isEmpty()) return;
        if (!(event.getVehicle().getPassengers().get(0) instanceof Player)) return;
        
        Player player = (Player) event.getVehicle().getPassengers().get(0);
        RaceState race = plugin.getRaceManager().getRaceForPlayer(player);
        
        if (race == null) return;
        if (race.getStatus() != RaceState.RaceStatus.RUNNING) return;
        
        RaceState.PlayerRaceData playerData = race.getPlayerData(player.getUniqueId());
        if (playerData == null || playerData.isFinished()) return;
        
        Track track = race.getTrack();
        Location playerLoc = player.getLocation();
        
        // Prüfe alle Checkpoints
        for (Checkpoint checkpoint : track.getCheckpoints()) {
            if (!checkpoint.isInRange(playerLoc)) continue;
            
            int expectedCheckpoint = playerData.getLastCheckpoint() + 1;
            
            // Prüfe ob richtiger Checkpoint
            if (plugin.getConfigLoader().isCheckpointOrderRequired()) {
                if (checkpoint.getNumber() != expectedCheckpoint) {
                    // Falscher Checkpoint
                    if (checkpoint.getNumber() > expectedCheckpoint) {
                        player.sendMessage(plugin.getConfigLoader().getMessage(
                            "wrong-checkpoint", 
                            "number", String.valueOf(expectedCheckpoint)
                        ));
                    }
                    continue;
                }
            }
            
            // Checkpoint passiert
            playerData.passCheckpoint(checkpoint.getNumber());
            
            // Nachricht
            player.sendMessage(plugin.getConfigLoader().getMessage(
                "checkpoint-passed",
                "number", String.valueOf(checkpoint.getNumber())
            ));
            
            // Sound
            if (plugin.getConfigLoader().isSoundEnabled()) {
                player.playSound(playerLoc, Sound.BLOCK_NOTE_BLOCK_PLING, 1.0f, 1.5f);
            }
            
            // Partikel
            if (plugin.getConfigLoader().isCheckpointParticlesEnabled()) {
                player.spawnParticle(Particle.END_ROD, 
                    checkpoint.getLocation(), 20, 0.5, 1, 0.5, 0.1);
            }
            
            // Prüfe ob alle Checkpoints passiert
            if (checkpoint.getNumber() == track.getCheckpoints().size()) {
                handleLapComplete(player, race, playerData, track);
            }
            
            break;
        }
        
        // Prüfe Ziellinie
        if (track.getFinishLocation() != null) {
            double distance = playerLoc.distance(track.getFinishLocation());
            if (distance <= plugin.getConfigLoader().getCheckpointRadius()) {
                // Prüfe ob alle Checkpoints passiert wurden
                if (playerData.getLastCheckpoint() == track.getCheckpoints().size()) {
                    handleRaceFinish(player, race, playerData, track);
                }
            }
        }
    }
    
    /**
     * Verarbeitet den Abschluss einer Runde.
     */
    private void handleLapComplete(Player player, RaceState race, 
                                   RaceState.PlayerRaceData playerData, Track track) {
        playerData.completeLap();
        
        int currentLap = playerData.getCurrentLap();
        int maxLaps = track.getTotalLaps();
        
        // Nachricht
        player.sendMessage(plugin.getConfigLoader().getMessage(
            "lap-completed",
            "lap", String.valueOf(currentLap - 1),
            "maxLaps", String.valueOf(maxLaps)
        ));
        
        // Sound
        if (plugin.getConfigLoader().isSoundEnabled()) {
            player.playSound(player.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 1.0f, 1.0f);
        }
        
        // Zeige Rundenzeit
        List<Long> lapTimes = playerData.getLapTimes();
        if (!lapTimes.isEmpty()) {
            long lastLapTime = lapTimes.get(lapTimes.size() - 1);
            player.sendMessage(plugin.getConfigLoader().getMessage("prefix") + 
                "§eRundenzeit: §a" + TimeFormatter.format(lastLapTime));
        }
        
        // Prüfe ob letzte Runde
        if (currentLap > maxLaps) {
            handleRaceFinish(player, race, playerData, track);
        }
    }
    
    /**
     * Verarbeitet den Abschluss des Rennens für einen Spieler.
     */
    private void handleRaceFinish(Player player, RaceState race, 
                                  RaceState.PlayerRaceData playerData, Track track) {
        if (playerData.isFinished()) return;
        
        playerData.finish();
        long finalTime = playerData.getCurrentTime();
        
        // Position berechnen
        int position = race.getPlayerPosition(player.getUniqueId());
        
        // Nachricht
        player.sendMessage(plugin.getConfigLoader().getMessage(
            "race-finished",
            "time", TimeFormatter.format(finalTime)
        ));
        player.sendMessage(plugin.getConfigLoader().getMessage(
            "race-position",
            "position", String.valueOf(position)
        ));
        
        // Sound
        if (plugin.getConfigLoader().isSoundEnabled()) {
            player.playSound(player.getLocation(), Sound.UI_TOAST_CHALLENGE_COMPLETE, 1.0f, 1.0f);
        }
        
        // Leaderboard aktualisieren
        plugin.getLeaderboardManager().addTime(
            track.getName(), 
            player.getName(), 
            player.getUniqueId(), 
            finalTime
        );
        
        // Prüfe auf Rekord
        if (plugin.getLeaderboardManager().isNewRecord(track.getName(), finalTime)) {
            player.sendMessage(plugin.getConfigLoader().getMessage(
                "leaderboard-new-record",
                "time", TimeFormatter.format(finalTime)
            ));
            
            // Broadcast
            String recordMessage = plugin.getConfigLoader().getMessage("prefix") +
                "§6§l" + player.getName() + " §6hat einen neuen Rekord auf §e" + 
                track.getName() + " §6aufgestellt! §e" + TimeFormatter.format(finalTime);
            plugin.getServer().broadcast(Component.text(recordMessage));
        }
        
        // Ghost aufnehmen stoppen
        if (plugin.getGhostManager().isRecording(player.getUniqueId())) {
            plugin.getGhostManager().stopRecording(player.getUniqueId(), finalTime);
        }
        
        // Entferne Spieler nach kurzer Verzögerung
        plugin.getServer().getScheduler().runTaskLater(plugin, () -> {
            plugin.getRaceManager().leaveRace(player);
        }, 100L);
    }
}

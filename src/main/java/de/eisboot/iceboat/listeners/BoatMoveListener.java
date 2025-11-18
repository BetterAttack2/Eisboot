package de.eisboot.iceboat.listeners;

import de.eisboot.iceboat.Eisboot;
import de.eisboot.iceboat.model.RaceState;
import de.eisboot.iceboat.util.MathUtil;
import org.bukkit.entity.Boat;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.vehicle.VehicleMoveEvent;
import org.bukkit.util.Vector;

/**
 * Listener für Boot-Bewegungen.
 * Verwaltet dynamische Geschwindigkeit, Drafting und Ghost-Aufnahme.
 */
public class BoatMoveListener implements Listener {
    
    private final Eisboot plugin;
    
    public BoatMoveListener(Eisboot plugin) {
        this.plugin = plugin;
    }
    
    @EventHandler
    public void onBoatMove(VehicleMoveEvent event) {
        if (!(event.getVehicle() instanceof Boat)) return;
        if (event.getVehicle().getPassengers().isEmpty()) return;
        if (!(event.getVehicle().getPassengers().get(0) instanceof Player)) return;
        
        Boat boat = (Boat) event.getVehicle();
        Player player = (Player) boat.getPassengers().get(0);
        
        RaceState race = plugin.getRaceManager().getRaceForPlayer(player);
        if (race == null) return;
        if (race.getStatus() != RaceState.RaceStatus.RUNNING) return;
        
        RaceState.PlayerRaceData playerData = race.getPlayerData(player.getUniqueId());
        if (playerData == null || playerData.isFinished()) return;
        
        // Prüfe Drafting
        plugin.getDraftingManager().checkDrafting(player, race);
        
        // Wende Geschwindigkeitsmodifikationen an
        applySpeedModifications(boat, playerData);
        
        // Ghost-Aufnahme
        if (plugin.getGhostManager().isRecording(player.getUniqueId())) {
            long timestamp = System.currentTimeMillis() - playerData.getCurrentTime();
            plugin.getGhostManager().recordFrame(
                player.getUniqueId(), 
                boat.getLocation(), 
                timestamp
            );
        }
    }
    
    /**
     * Wendet Geschwindigkeitsmodifikationen auf das Boot an.
     */
    private void applySpeedModifications(Boat boat, RaceState.PlayerRaceData playerData) {
        Vector velocity = boat.getVelocity();
        double currentSpeed = MathUtil.getSpeed(velocity);
        
        double speedMultiplier = 1.0;
        
        // Drafting-Boost
        if (playerData.isDrafting() || playerData.getBoostTicksRemaining() > 0) {
            speedMultiplier *= plugin.getDraftingManager().getDraftingBoost(playerData);
        }
        
        // Boost-Pad Boost
        if (playerData.getBoostTicksRemaining() > 0) {
            speedMultiplier *= plugin.getConfigLoader().getBoostStrength();
        }
        
        // Begrenze Geschwindigkeit
        double maxSpeed = plugin.getConfigLoader().getMaxSpeed();
        double minSpeed = plugin.getConfigLoader().getMinSpeed();
        
        double targetSpeed = MathUtil.clamp(currentSpeed * speedMultiplier, minSpeed, maxSpeed);
        
        // Wende neue Geschwindigkeit an
        if (currentSpeed > 0) {
            Vector newVelocity = velocity.normalize().multiply(targetSpeed);
            newVelocity.setY(velocity.getY()); // Behalte Y-Komponente
            boat.setVelocity(newVelocity);
        }
    }
}

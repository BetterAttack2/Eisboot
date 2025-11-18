package de.eisboot.iceboat.listeners;

import de.eisboot.iceboat.Eisboot;
import de.eisboot.iceboat.model.RaceState;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.block.Block;
import org.bukkit.entity.Boat;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.vehicle.VehicleMoveEvent;

import java.util.Arrays;
import java.util.List;

/**
 * Listener für Boost-Pads.
 * Erkennt wenn ein Boot über ein Boost-Pad fährt und gibt Geschwindigkeitsboost.
 */
public class BoostPadListener implements Listener {
    
    private final Eisboot plugin;
    private final List<Material> boostBlocks;
    
    public BoostPadListener(Eisboot plugin) {
        this.plugin = plugin;
        
        // Lade Boost-Blöcke aus Config
        this.boostBlocks = Arrays.asList(
            Material.PACKED_ICE,
            Material.BLUE_ICE
        );
    }
    
    @EventHandler
    public void onBoatMove(VehicleMoveEvent event) {
        if (!plugin.getConfigLoader().isBoostEnabled()) return;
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
        
        // Prüfe Block unter dem Boot
        Block blockBelow = boat.getLocation().subtract(0, 1, 0).getBlock();
        
        if (boostBlocks.contains(blockBelow.getType())) {
            // Prüfe ob Boost bereits aktiv
            if (playerData.getBoostTicksRemaining() > 0) return;
            
            // Aktiviere Boost
            int boostDuration = plugin.getConfigLoader().getBoostDuration();
            playerData.setBoostTicksRemaining(boostDuration);
            
            // Sound
            if (plugin.getConfigLoader().isSoundEnabled()) {
                player.playSound(boat.getLocation(), Sound.ENTITY_ENDER_DRAGON_FLAP, 1.0f, 1.5f);
            }
            
            // Partikel
            if (plugin.getConfigLoader().isBoostParticleEnabled()) {
                player.spawnParticle(Particle.CLOUD, 
                    boat.getLocation(), 20, 0.5, 0.2, 0.5, 0.1);
            }
            
            // Nachricht
            player.sendActionBar("§b§l⚡ BOOST! ⚡");
        }
    }
}

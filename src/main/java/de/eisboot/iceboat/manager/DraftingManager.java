package de.eisboot.iceboat.manager;

import de.eisboot.iceboat.Eisboot;
import de.eisboot.iceboat.model.RaceState;
import de.eisboot.iceboat.util.MathUtil;
import org.bukkit.Location;
import org.bukkit.entity.Boat;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;

import java.util.List;

/**
 * Verwaltet das Drafting/Windschatten-System.
 * Erkennt, wenn ein Spieler hinter einem anderen fährt und gibt Boost.
 */
public class DraftingManager {
    
    private final Eisboot plugin;
    
    public DraftingManager(Eisboot plugin) {
        this.plugin = plugin;
    }
    
    /**
     * Prüft und aktualisiert Drafting für einen Spieler.
     *
     * @param player Spieler
     * @param race Aktuelles Rennen
     */
    public void checkDrafting(Player player, RaceState race) {
        if (!plugin.getConfigLoader().isDraftingEnabled()) return;
        if (!(player.getVehicle() instanceof Boat)) return;
        
        Boat playerBoat = (Boat) player.getVehicle();
        Location playerLoc = playerBoat.getLocation();
        
        RaceState.PlayerRaceData playerData = race.getPlayerData(player.getUniqueId());
        if (playerData == null) return;
        
        boolean isDrafting = false;
        
        // Suche nach anderen Booten in der Nähe
        double detectionDistance = plugin.getConfigLoader().getDraftingDistance();
        double detectionAngle = plugin.getConfigLoader().getDraftingAngle();
        
        List<Entity> nearbyEntities = playerBoat.getNearbyEntities(detectionDistance, 5, detectionDistance);
        
        for (Entity entity : nearbyEntities) {
            if (!(entity instanceof Boat)) continue;
            
            Boat otherBoat = (Boat) entity;
            if (otherBoat.getPassengers().isEmpty()) continue;
            if (!(otherBoat.getPassengers().get(0) instanceof Player)) continue;
            
            Player otherPlayer = (Player) otherBoat.getPassengers().get(0);
            if (otherPlayer.equals(player)) continue;
            
            // Prüfe ob anderer Spieler im gleichen Rennen ist
            if (!race.getAllPlayerData().containsKey(otherPlayer.getUniqueId())) continue;
            
            // Prüfe ob der andere Spieler vor diesem Spieler ist
            Location otherLoc = otherBoat.getLocation();
            
            if (MathUtil.isBehind(otherLoc, playerLoc, detectionAngle)) {
                isDrafting = true;
                break;
            }
        }
        
        // Aktualisiere Drafting-Status
        if (isDrafting && !playerData.isDrafting()) {
            playerData.setDrafting(true);
            playerData.setBoostTicksRemaining(plugin.getConfigLoader().getDraftingDuration());
        } else if (!isDrafting) {
            playerData.setDrafting(false);
        }
        
        // Reduziere Boost-Ticks
        if (playerData.getBoostTicksRemaining() > 0) {
            playerData.setBoostTicksRemaining(playerData.getBoostTicksRemaining() - 1);
        }
    }
    
    /**
     * Berechnet den Drafting-Boost-Multiplikator für einen Spieler.
     *
     * @param playerData Spielerdaten
     * @return Boost-Multiplikator (1.0 = kein Boost)
     */
    public double getDraftingBoost(RaceState.PlayerRaceData playerData) {
        if (!plugin.getConfigLoader().isDraftingEnabled()) return 1.0;
        if (playerData.getBoostTicksRemaining() <= 0) return 1.0;
        
        return 1.0 + plugin.getConfigLoader().getDraftingBoost();
    }
}

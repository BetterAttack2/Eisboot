package de.eisboot.iceboat.manager;

import de.eisboot.iceboat.Eisboot;
import de.eisboot.iceboat.model.RaceState;
import de.eisboot.iceboat.model.Track;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.*;

/**
 * Verwaltet alle aktiven Rennen und deren Status.
 * Koordiniert Start, Ende und Spieler-Zuordnung.
 */
public class RaceManager {
    
    private final Eisboot plugin;
    private final Map<String, RaceState> activeRaces;
    private final Map<UUID, String> playerToRace;
    
    public RaceManager(Eisboot plugin) {
        this.plugin = plugin;
        this.activeRaces = new HashMap<>();
        this.playerToRace = new HashMap<>();
    }
    
    /**
     * Erstellt ein neues Rennen für eine Strecke.
     *
     * @param track Strecke
     * @return RaceState oder null bei Fehler
     */
    public RaceState createRace(Track track) {
        if (activeRaces.containsKey(track.getName())) {
            return null; // Rennen existiert bereits
        }
        
        RaceState race = new RaceState(track);
        activeRaces.put(track.getName(), race);
        
        return race;
    }
    
    /**
     * Fügt einen Spieler zu einem Rennen hinzu.
     *
     * @param player Spieler
     * @param trackName Streckenname
     * @return true bei Erfolg
     */
    public boolean joinRace(Player player, String trackName) {
        // Prüfe ob Spieler bereits in einem Rennen ist
        if (isInRace(player)) {
            return false;
        }
        
        // Hole oder erstelle Rennen
        RaceState race = activeRaces.get(trackName);
        if (race == null) {
            Track track = plugin.getTrackManager().getTrack(trackName);
            if (track == null || !track.isComplete()) {
                return false;
            }
            race = createRace(track);
        }
        
        // Prüfe ob Rennen bereits läuft
        if (race.getStatus() == RaceState.RaceStatus.RUNNING) {
            return false;
        }
        
        // Prüfe Spieleranzahl
        if (race.getPlayerCount() >= plugin.getConfigLoader().getMaxPlayers()) {
            return false;
        }
        
        // Füge Spieler hinzu
        race.addPlayer(player);
        playerToRace.put(player.getUniqueId(), trackName);
        
        // Teleportiere zum Start
        if (race.getTrack().getStartLocation() != null) {
            player.teleport(race.getTrack().getStartLocation());
        }
        
        return true;
    }
    
    /**
     * Entfernt einen Spieler aus seinem aktuellen Rennen.
     *
     * @param player Spieler
     * @return true bei Erfolg
     */
    public boolean leaveRace(Player player) {
        String trackName = playerToRace.remove(player.getUniqueId());
        if (trackName == null) {
            return false;
        }
        
        RaceState race = activeRaces.get(trackName);
        if (race != null) {
            race.removePlayer(player.getUniqueId());
            
            // Entferne Rennen wenn leer
            if (race.getPlayerCount() == 0) {
                activeRaces.remove(trackName);
            }
        }
        
        return true;
    }
    
    /**
     * Startet ein Rennen mit Countdown.
     *
     * @param trackName Streckenname
     * @return true bei Erfolg
     */
    public boolean startRace(String trackName) {
        RaceState race = activeRaces.get(trackName);
        if (race == null) {
            return false;
        }
        
        // Prüfe Mindestanzahl Spieler
        if (race.getPlayerCount() < plugin.getConfigLoader().getMinPlayers()) {
            return false;
        }
        
        // Prüfe Status
        if (race.getStatus() != RaceState.RaceStatus.WAITING) {
            return false;
        }
        
        // Starte Countdown
        race.setStatus(RaceState.RaceStatus.COUNTDOWN);
        startCountdown(race);
        
        return true;
    }
    
    /**
     * Startet den Countdown für ein Rennen.
     *
     * @param race RaceState
     */
    private void startCountdown(RaceState race) {
        int countdownSeconds = plugin.getConfigLoader().getCountdownSeconds();
        race.setCountdownSeconds(countdownSeconds);
        
        new BukkitRunnable() {
            int remaining = countdownSeconds;
            
            @Override
            public void run() {
                if (race.getStatus() != RaceState.RaceStatus.COUNTDOWN) {
                    cancel();
                    return;
                }
                
                if (remaining > 0) {
                    // Sende Countdown-Nachricht
                    String message = plugin.getConfigLoader()
                        .getMessage("countdown", "seconds", String.valueOf(remaining));
                    
                    for (UUID playerId : race.getAllPlayerData().keySet()) {
                        Player player = plugin.getServer().getPlayer(playerId);
                        if (player != null) {
                            player.showTitle(net.kyori.adventure.title.Title.title(
                                net.kyori.adventure.text.Component.text(message),
                                net.kyori.adventure.text.Component.empty(),
                                net.kyori.adventure.title.Title.Times.times(
                                    java.time.Duration.ZERO,
                                    java.time.Duration.ofSeconds(1),
                                    java.time.Duration.ofMillis(500)
                                )
                            ));
                            
                            if (plugin.getConfigLoader().isSoundEnabled()) {
                                player.playSound(player.getLocation(), 
                                    org.bukkit.Sound.BLOCK_NOTE_BLOCK_HAT, 1.0f, 1.0f);
                            }
                        }
                    }
                    
                    remaining--;
                } else {
                    // Starte Rennen
                    race.startRace();
                    
                    String goMessage = plugin.getConfigLoader().getMessage("countdown-go");
                    
                    for (UUID playerId : race.getAllPlayerData().keySet()) {
                        Player player = plugin.getServer().getPlayer(playerId);
                        if (player != null) {
                            player.showTitle(net.kyori.adventure.title.Title.title(
                                net.kyori.adventure.text.Component.text(goMessage),
                                net.kyori.adventure.text.Component.empty(),
                                net.kyori.adventure.title.Title.Times.times(
                                    java.time.Duration.ZERO,
                                    java.time.Duration.ofSeconds(1),
                                    java.time.Duration.ofMillis(500)
                                )
                            ));
                            player.sendMessage(plugin.getConfigLoader().getMessage("race-started"));
                            
                            if (plugin.getConfigLoader().isSoundEnabled()) {
                                player.playSound(player.getLocation(), 
                                    org.bukkit.Sound.ENTITY_FIREWORK_ROCKET_LAUNCH, 1.0f, 1.0f);
                            }
                        }
                    }
                    
                    cancel();
                }
            }
        }.runTaskTimer(plugin, 0L, 20L);
    }
    
    /**
     * Beendet ein Rennen.
     *
     * @param trackName Streckenname
     */
    public void finishRace(String trackName) {
        RaceState race = activeRaces.get(trackName);
        if (race == null) return;
        
        race.finishRace();
        
        // Entferne alle Spieler
        for (UUID playerId : new ArrayList<>(race.getAllPlayerData().keySet())) {
            playerToRace.remove(playerId);
        }
        
        // Entferne Rennen nach kurzer Verzögerung
        new BukkitRunnable() {
            @Override
            public void run() {
                activeRaces.remove(trackName);
            }
        }.runTaskLater(plugin, 100L); // 5 Sekunden
    }
    
    /**
     * Prüft, ob ein Spieler in einem Rennen ist.
     *
     * @param player Spieler
     * @return true wenn in Rennen
     */
    public boolean isInRace(Player player) {
        return playerToRace.containsKey(player.getUniqueId());
    }
    
    /**
     * Gibt das Rennen eines Spielers zurück.
     *
     * @param player Spieler
     * @return RaceState oder null
     */
    public RaceState getRaceForPlayer(Player player) {
        String trackName = playerToRace.get(player.getUniqueId());
        if (trackName == null) return null;
        
        return activeRaces.get(trackName);
    }
    
    /**
     * Gibt ein Rennen nach Streckenname zurück.
     *
     * @param trackName Streckenname
     * @return RaceState oder null
     */
    public RaceState getRace(String trackName) {
        return activeRaces.get(trackName);
    }
    
    /**
     * Gibt alle aktiven Rennen zurück.
     *
     * @return Collection mit RaceStates
     */
    public Collection<RaceState> getAllRaces() {
        return new ArrayList<>(activeRaces.values());
    }
    
    /**
     * Gibt die Anzahl aktiver Rennen zurück.
     *
     * @return Anzahl
     */
    public int getActiveRaceCount() {
        return activeRaces.size();
    }
    
    /**
     * Beendet alle Rennen (für Plugin-Shutdown).
     */
    public void shutdown() {
        for (String trackName : new ArrayList<>(activeRaces.keySet())) {
            finishRace(trackName);
        }
        activeRaces.clear();
        playerToRace.clear();
    }
}

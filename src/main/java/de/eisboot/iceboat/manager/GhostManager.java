package de.eisboot.iceboat.manager;

import de.eisboot.iceboat.Eisboot;
import de.eisboot.iceboat.model.GhostData;
import de.eisboot.iceboat.util.YamlUtil;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;

import java.io.File;
import java.util.*;

/**
 * Verwaltet Ghost-Racer Aufnahmen und Wiedergaben.
 */
public class GhostManager {
    
    private final Eisboot plugin;
    private final File ghostsDirectory;
    private final Map<String, List<GhostData>> ghosts;
    private final Map<UUID, GhostData> recordingGhosts;
    private final Map<UUID, String> activeGhosts;
    
    public GhostManager(Eisboot plugin) {
        this.plugin = plugin;
        this.ghosts = new HashMap<>();
        this.recordingGhosts = new HashMap<>();
        this.activeGhosts = new HashMap<>();
        this.ghostsDirectory = new File(plugin.getDataFolder(), "ghosts");
        
        if (!ghostsDirectory.exists()) {
            ghostsDirectory.mkdirs();
        }
        
        loadAllGhosts();
    }
    
    /**
     * Lädt alle Ghost-Daten.
     */
    private void loadAllGhosts() {
        File[] files = ghostsDirectory.listFiles((dir, name) -> name.endsWith(".yml"));
        if (files == null) return;
        
        for (File file : files) {
            try {
                String trackName = file.getName().replace(".yml", "");
                FileConfiguration config = YamlUtil.loadOrCreate(file);
                
                List<GhostData> trackGhosts = new ArrayList<>();
                
                for (String key : config.getKeys(false)) {
                    GhostData ghost = (GhostData) config.get(key);
                    if (ghost != null) {
                        trackGhosts.add(ghost);
                    }
                }
                
                // Sortiere nach Zeit
                trackGhosts.sort(Comparator.comparingLong(GhostData::getRecordTime));
                
                ghosts.put(trackName.toLowerCase(), trackGhosts);
                
            } catch (Exception e) {
                plugin.getLogger().warning("Fehler beim Laden von Ghost: " + e.getMessage());
            }
        }
    }
    
    /**
     * Speichert Ghost-Daten für eine Strecke.
     *
     * @param trackName Streckenname
     */
    private void saveGhosts(String trackName) {
        List<GhostData> trackGhosts = ghosts.get(trackName.toLowerCase());
        if (trackGhosts == null || trackGhosts.isEmpty()) return;
        
        File file = new File(ghostsDirectory, trackName + ".yml");
        FileConfiguration config = YamlUtil.loadOrCreate(file);
        
        // Lösche alte Daten
        for (String key : config.getKeys(false)) {
            config.set(key, null);
        }
        
        // Speichere Ghosts (limitiert auf Max)
        int maxGhosts = plugin.getConfigLoader().getMaxGhostsPerTrack();
        int count = Math.min(trackGhosts.size(), maxGhosts);
        
        for (int i = 0; i < count; i++) {
            config.set("ghost-" + (i + 1), trackGhosts.get(i));
        }
        
        YamlUtil.save(config, file);
    }
    
    /**
     * Startet die Aufnahme eines Ghosts.
     *
     * @param player Spieler
     * @param trackName Streckenname
     */
    public void startRecording(Player player, String trackName) {
        if (!plugin.getConfigLoader().isGhostEnabled()) return;
        
        GhostData ghost = new GhostData(
            player.getName(),
            player.getUniqueId(),
            trackName,
            System.currentTimeMillis()
        );
        
        recordingGhosts.put(player.getUniqueId(), ghost);
    }
    
    /**
     * Stoppt die Aufnahme und speichert den Ghost.
     *
     * @param playerId Spieler-UUID
     * @param finalTime Endzeit
     */
    public void stopRecording(UUID playerId, long finalTime) {
        GhostData ghost = recordingGhosts.remove(playerId);
        if (ghost == null) return;
        
        String trackName = ghost.getTrackName();
        
        // Füge Ghost zur Liste hinzu
        List<GhostData> trackGhosts = ghosts.computeIfAbsent(
            trackName.toLowerCase(), k -> new ArrayList<>()
        );
        
        trackGhosts.add(ghost);
        
        // Sortiere nach Zeit
        trackGhosts.sort(Comparator.comparingLong(GhostData::getRecordTime));
        
        // Begrenze auf Max
        int maxGhosts = plugin.getConfigLoader().getMaxGhostsPerTrack();
        if (trackGhosts.size() > maxGhosts) {
            trackGhosts.subList(maxGhosts, trackGhosts.size()).clear();
        }
        
        // Speichere
        saveGhosts(trackName);
    }
    
    /**
     * Fügt einen Frame zur aktuellen Aufnahme hinzu.
     *
     * @param playerId Spieler-UUID
     * @param location Position
     * @param timestamp Zeitstempel
     */
    public void recordFrame(UUID playerId, org.bukkit.Location location, long timestamp) {
        GhostData ghost = recordingGhosts.get(playerId);
        if (ghost != null) {
            ghost.addFrame(location, timestamp);
        }
    }
    
    /**
     * Prüft, ob ein Spieler gerade aufnimmt.
     *
     * @param playerId Spieler-UUID
     * @return true wenn aufnimmt
     */
    public boolean isRecording(UUID playerId) {
        return recordingGhosts.containsKey(playerId);
    }
    
    /**
     * Aktiviert einen Ghost für einen Spieler.
     *
     * @param playerId Spieler-UUID
     * @param trackName Streckenname
     * @return true bei Erfolg
     */
    public boolean enableGhost(UUID playerId, String trackName) {
        List<GhostData> trackGhosts = ghosts.get(trackName.toLowerCase());
        if (trackGhosts == null || trackGhosts.isEmpty()) {
            return false;
        }
        
        activeGhosts.put(playerId, trackName);
        return true;
    }
    
    /**
     * Deaktiviert den Ghost für einen Spieler.
     *
     * @param playerId Spieler-UUID
     */
    public void disableGhost(UUID playerId) {
        activeGhosts.remove(playerId);
    }
    
    /**
     * Gibt den besten Ghost für eine Strecke zurück.
     *
     * @param trackName Streckenname
     * @return GhostData oder null
     */
    public GhostData getBestGhost(String trackName) {
        List<GhostData> trackGhosts = ghosts.get(trackName.toLowerCase());
        if (trackGhosts == null || trackGhosts.isEmpty()) {
            return null;
        }
        
        return trackGhosts.get(0);
    }
    
    /**
     * Gibt alle Ghosts für eine Strecke zurück.
     *
     * @param trackName Streckenname
     * @return Liste mit GhostData
     */
    public List<GhostData> getGhosts(String trackName) {
        return new ArrayList<>(ghosts.getOrDefault(trackName.toLowerCase(), new ArrayList<>()));
    }
    
    /**
     * Prüft, ob ein Ghost für einen Spieler aktiv ist.
     *
     * @param playerId Spieler-UUID
     * @return true wenn aktiv
     */
    public boolean hasActiveGhost(UUID playerId) {
        return activeGhosts.containsKey(playerId);
    }
    
    /**
     * Gibt den aktiven Ghost-Track für einen Spieler zurück.
     *
     * @param playerId Spieler-UUID
     * @return Trackname oder null
     */
    public String getActiveGhostTrack(UUID playerId) {
        return activeGhosts.get(playerId);
    }
    
    /**
     * Bereinigt Daten beim Logout.
     *
     * @param playerId Spieler-UUID
     */
    public void cleanup(UUID playerId) {
        recordingGhosts.remove(playerId);
        activeGhosts.remove(playerId);
    }
}

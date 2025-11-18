package de.eisboot.iceboat.manager;

import de.eisboot.iceboat.Eisboot;
import de.eisboot.iceboat.util.TimeFormatter;
import de.eisboot.iceboat.util.YamlUtil;
import org.bukkit.configuration.file.FileConfiguration;

import java.io.File;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Verwaltet Leaderboards für alle Strecken.
 * Speichert und lädt Bestzeiten.
 */
public class LeaderboardManager {
    
    private final Eisboot plugin;
    private final File leaderboardsDirectory;
    private final Map<String, List<LeaderboardEntry>> leaderboards;
    
    public LeaderboardManager(Eisboot plugin) {
        this.plugin = plugin;
        this.leaderboards = new HashMap<>();
        this.leaderboardsDirectory = new File(plugin.getDataFolder(), "leaderboards");
        
        if (!leaderboardsDirectory.exists()) {
            leaderboardsDirectory.mkdirs();
        }
        
        loadAllLeaderboards();
    }
    
    /**
     * Lädt alle Leaderboards.
     */
    private void loadAllLeaderboards() {
        File[] files = leaderboardsDirectory.listFiles((dir, name) -> name.endsWith(".yml"));
        if (files == null) return;
        
        for (File file : files) {
            String trackName = file.getName().replace(".yml", "");
            loadLeaderboard(trackName);
        }
    }
    
    /**
     * Lädt ein Leaderboard für eine Strecke.
     *
     * @param trackName Streckenname
     */
    private void loadLeaderboard(String trackName) {
        File file = new File(leaderboardsDirectory, trackName + ".yml");
        if (!file.exists()) return;
        
        FileConfiguration config = YamlUtil.loadOrCreate(file);
        List<LeaderboardEntry> entries = new ArrayList<>();
        
        for (String key : config.getKeys(false)) {
            try {
                String playerName = config.getString(key + ".player");
                UUID playerId = UUID.fromString(config.getString(key + ".uuid"));
                long time = config.getLong(key + ".time");
                long timestamp = config.getLong(key + ".timestamp");
                
                entries.add(new LeaderboardEntry(playerName, playerId, time, timestamp));
            } catch (Exception e) {
                plugin.getLogger().warning("Fehler beim Laden von Leaderboard-Eintrag: " + e.getMessage());
            }
        }
        
        // Sortiere nach Zeit
        entries.sort(Comparator.comparingLong(LeaderboardEntry::getTime));
        leaderboards.put(trackName.toLowerCase(), entries);
    }
    
    /**
     * Speichert ein Leaderboard.
     *
     * @param trackName Streckenname
     */
    private void saveLeaderboard(String trackName) {
        List<LeaderboardEntry> entries = leaderboards.get(trackName.toLowerCase());
        if (entries == null) return;
        
        File file = new File(leaderboardsDirectory, trackName + ".yml");
        FileConfiguration config = YamlUtil.loadOrCreate(file);
        
        // Lösche alte Einträge
        for (String key : config.getKeys(false)) {
            config.set(key, null);
        }
        
        // Speichere neue Einträge
        for (int i = 0; i < entries.size(); i++) {
            LeaderboardEntry entry = entries.get(i);
            String key = String.valueOf(i + 1);
            
            config.set(key + ".player", entry.getPlayerName());
            config.set(key + ".uuid", entry.getPlayerId().toString());
            config.set(key + ".time", entry.getTime());
            config.set(key + ".timestamp", entry.getTimestamp());
        }
        
        YamlUtil.save(config, file);
    }
    
    /**
     * Fügt eine Zeit zum Leaderboard hinzu.
     *
     * @param trackName Streckenname
     * @param playerName Spielername
     * @param playerId Spieler-UUID
     * @param time Zeit in Millisekunden
     * @return Platzierung (1 = Rekord) oder -1 wenn nicht in Top X
     */
    public int addTime(String trackName, String playerName, UUID playerId, long time) {
        List<LeaderboardEntry> entries = leaderboards.computeIfAbsent(
            trackName.toLowerCase(), k -> new ArrayList<>()
        );
        
        LeaderboardEntry newEntry = new LeaderboardEntry(playerName, playerId, time, System.currentTimeMillis());
        
        // Entferne alte Einträge des Spielers
        entries.removeIf(e -> e.getPlayerId().equals(playerId));
        
        // Füge neuen Eintrag hinzu
        entries.add(newEntry);
        
        // Sortiere nach Zeit
        entries.sort(Comparator.comparingLong(LeaderboardEntry::getTime));
        
        // Begrenze auf Max-Einträge
        int maxEntries = plugin.getConfigLoader().getMaxLeaderboardEntries();
        if (entries.size() > maxEntries) {
            entries.subList(maxEntries, entries.size()).clear();
        }
        
        // Finde Platzierung
        int rank = entries.indexOf(newEntry) + 1;
        
        // Speichere
        saveLeaderboard(trackName);
        
        return rank > 0 ? rank : -1;
    }
    
    /**
     * Gibt das Leaderboard für eine Strecke zurück.
     *
     * @param trackName Streckenname
     * @return Liste mit Einträgen
     */
    public List<LeaderboardEntry> getLeaderboard(String trackName) {
        return new ArrayList<>(leaderboards.getOrDefault(trackName.toLowerCase(), new ArrayList<>()));
    }
    
    /**
     * Gibt die beste Zeit für eine Strecke zurück.
     *
     * @param trackName Streckenname
     * @return Beste Zeit oder -1
     */
    public long getBestTime(String trackName) {
        List<LeaderboardEntry> entries = leaderboards.get(trackName.toLowerCase());
        if (entries == null || entries.isEmpty()) return -1;
        
        return entries.get(0).getTime();
    }
    
    /**
     * Gibt die beste Zeit eines Spielers für eine Strecke zurück.
     *
     * @param trackName Streckenname
     * @param playerId Spieler-UUID
     * @return Beste Zeit oder -1
     */
    public long getPlayerBestTime(String trackName, UUID playerId) {
        List<LeaderboardEntry> entries = leaderboards.get(trackName.toLowerCase());
        if (entries == null) return -1;
        
        return entries.stream()
            .filter(e -> e.getPlayerId().equals(playerId))
            .mapToLong(LeaderboardEntry::getTime)
            .min()
            .orElse(-1);
    }
    
    /**
     * Prüft, ob eine Zeit ein neuer Rekord ist.
     *
     * @param trackName Streckenname
     * @param time Zeit
     * @return true wenn Rekord
     */
    public boolean isNewRecord(String trackName, long time) {
        long bestTime = getBestTime(trackName);
        return bestTime == -1 || time < bestTime;
    }
    
    /**
     * Innere Klasse für Leaderboard-Einträge.
     */
    public static class LeaderboardEntry {
        private final String playerName;
        private final UUID playerId;
        private final long time;
        private final long timestamp;
        
        public LeaderboardEntry(String playerName, UUID playerId, long time, long timestamp) {
            this.playerName = playerName;
            this.playerId = playerId;
            this.time = time;
            this.timestamp = timestamp;
        }
        
        public String getPlayerName() {
            return playerName;
        }
        
        public UUID getPlayerId() {
            return playerId;
        }
        
        public long getTime() {
            return time;
        }
        
        public long getTimestamp() {
            return timestamp;
        }
        
        public String getFormattedTime() {
            return TimeFormatter.format(time);
        }
    }
}

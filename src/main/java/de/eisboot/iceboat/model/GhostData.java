package de.eisboot.iceboat.model;

import org.bukkit.Location;
import org.bukkit.configuration.serialization.ConfigurationSerializable;

import java.util.*;

/**
 * Speichert die Bewegungsdaten eines Ghost-Racers.
 * Wird verwendet, um die beste Runde eines Spielers aufzuzeichnen und abzuspielen.
 */
public class GhostData implements ConfigurationSerializable {
    
    private final String playerName;
    private final UUID playerId;
    private final String trackName;
    private final long recordTime;
    private final List<GhostFrame> frames;
    
    /**
     * Erstellt neue Ghost-Daten.
     *
     * @param playerName Name des Spielers
     * @param playerId UUID des Spielers
     * @param trackName Name der Strecke
     * @param recordTime Aufnahmezeit (Millisekunden)
     */
    public GhostData(String playerName, UUID playerId, String trackName, long recordTime) {
        this.playerName = playerName;
        this.playerId = playerId;
        this.trackName = trackName;
        this.recordTime = recordTime;
        this.frames = new ArrayList<>();
    }
    
    /**
     * Fügt einen Frame zur Aufnahme hinzu.
     *
     * @param location Position des Boots
     * @param timestamp Zeitstempel relativ zum Start
     */
    public void addFrame(Location location, long timestamp) {
        frames.add(new GhostFrame(location, timestamp));
    }
    
    /**
     * Gibt den Frame für einen bestimmten Zeitstempel zurück.
     * Interpoliert zwischen Frames wenn nötig.
     *
     * @param timestamp Zeitstempel
     * @return Location des Ghosts zu diesem Zeitpunkt
     */
    public Location getLocationAt(long timestamp) {
        if (frames.isEmpty()) return null;
        
        // Finde die beiden nächsten Frames
        GhostFrame before = null;
        GhostFrame after = null;
        
        for (int i = 0; i < frames.size(); i++) {
            GhostFrame frame = frames.get(i);
            
            if (frame.timestamp <= timestamp) {
                before = frame;
            }
            
            if (frame.timestamp >= timestamp) {
                after = frame;
                break;
            }
        }
        
        // Wenn nur ein Frame gefunden wurde
        if (before == null) return after != null ? after.location.clone() : null;
        if (after == null) return before.location.clone();
        if (before == after) return before.location.clone();
        
        // Interpoliere zwischen den beiden Frames
        double progress = (double) (timestamp - before.timestamp) / 
                         (after.timestamp - before.timestamp);
        
        return interpolate(before.location, after.location, progress);
    }
    
    /**
     * Interpoliert zwischen zwei Positionen.
     *
     * @param from Start-Position
     * @param to Ziel-Position
     * @param progress Fortschritt (0.0 - 1.0)
     * @return Interpolierte Position
     */
    private Location interpolate(Location from, Location to, double progress) {
        double x = from.getX() + (to.getX() - from.getX()) * progress;
        double y = from.getY() + (to.getY() - from.getY()) * progress;
        double z = from.getZ() + (to.getZ() - from.getZ()) * progress;
        
        float yaw = (float) (from.getYaw() + (to.getYaw() - from.getYaw()) * progress);
        float pitch = (float) (from.getPitch() + (to.getPitch() - from.getPitch()) * progress);
        
        return new Location(from.getWorld(), x, y, z, yaw, pitch);
    }
    
    /**
     * Gibt die Gesamtdauer der Aufnahme zurück.
     *
     * @return Dauer in Millisekunden
     */
    public long getDuration() {
        if (frames.isEmpty()) return 0;
        return frames.get(frames.size() - 1).timestamp;
    }
    
    // Getter
    public String getPlayerName() {
        return playerName;
    }
    
    public UUID getPlayerId() {
        return playerId;
    }
    
    public String getTrackName() {
        return trackName;
    }
    
    public long getRecordTime() {
        return recordTime;
    }
    
    public List<GhostFrame> getFrames() {
        return new ArrayList<>(frames);
    }
    
    public int getFrameCount() {
        return frames.size();
    }
    
    // ConfigurationSerializable Implementation
    @Override
    public Map<String, Object> serialize() {
        Map<String, Object> map = new HashMap<>();
        map.put("playerName", playerName);
        map.put("playerId", playerId.toString());
        map.put("trackName", trackName);
        map.put("recordTime", recordTime);
        
        List<Map<String, Object>> serializedFrames = new ArrayList<>();
        for (GhostFrame frame : frames) {
            serializedFrames.add(frame.serialize());
        }
        map.put("frames", serializedFrames);
        
        return map;
    }
    
    /**
     * Deserialisiert Ghost-Daten aus einer Map.
     *
     * @param map Serialisierte Daten
     * @return GhostData-Instanz
     */
    @SuppressWarnings("unchecked")
    public static GhostData deserialize(Map<String, Object> map) {
        String playerName = (String) map.get("playerName");
        UUID playerId = UUID.fromString((String) map.get("playerId"));
        String trackName = (String) map.get("trackName");
        long recordTime = ((Number) map.get("recordTime")).longValue();
        
        GhostData ghostData = new GhostData(playerName, playerId, trackName, recordTime);
        
        List<Map<String, Object>> serializedFrames = 
            (List<Map<String, Object>>) map.get("frames");
        
        if (serializedFrames != null) {
            for (Map<String, Object> frameMap : serializedFrames) {
                GhostFrame frame = GhostFrame.deserialize(frameMap);
                ghostData.frames.add(frame);
            }
        }
        
        return ghostData;
    }
    
    /**
     * Innere Klasse für einzelne Ghost-Frames.
     */
    public static class GhostFrame implements ConfigurationSerializable {
        private final Location location;
        private final long timestamp;
        
        public GhostFrame(Location location, long timestamp) {
            this.location = location.clone();
            this.timestamp = timestamp;
        }
        
        public Location getLocation() {
            return location.clone();
        }
        
        public long getTimestamp() {
            return timestamp;
        }
        
        @Override
        public Map<String, Object> serialize() {
            Map<String, Object> map = new HashMap<>();
            map.put("location", location);
            map.put("timestamp", timestamp);
            return map;
        }
        
        public static GhostFrame deserialize(Map<String, Object> map) {
            Location location = (Location) map.get("location");
            long timestamp = ((Number) map.get("timestamp")).longValue();
            return new GhostFrame(location, timestamp);
        }
    }
}

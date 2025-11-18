package de.eisboot.iceboat.model;

import org.bukkit.Location;
import org.bukkit.configuration.serialization.ConfigurationSerializable;

import java.util.*;

/**
 * Repräsentiert eine komplette Rennstrecke mit allen Checkpoints,
 * Start- und Zielpositionen sowie Metadaten.
 */
public class Track implements ConfigurationSerializable {
    
    private final String name;
    private Location startLocation;
    private Location finishLocation;
    private final List<Checkpoint> checkpoints;
    private int totalLaps;
    private String creator;
    private long createdTime;
    private boolean enabled;
    private String surfaceMode; // normal, slippery, sticky
    
    /**
     * Erstellt eine neue Rennstrecke.
     *
     * @param name Name der Strecke
     * @param creator Ersteller der Strecke
     */
    public Track(String name, String creator) {
        this.name = name;
        this.creator = creator;
        this.checkpoints = new ArrayList<>();
        this.totalLaps = 3;
        this.createdTime = System.currentTimeMillis();
        this.enabled = true;
        this.surfaceMode = "normal";
    }
    
    /**
     * Fügt einen Checkpoint zur Strecke hinzu.
     *
     * @param checkpoint Hinzuzufügender Checkpoint
     */
    public void addCheckpoint(Checkpoint checkpoint) {
        checkpoints.add(checkpoint);
        // Sortiere Checkpoints nach Nummer
        checkpoints.sort(Comparator.comparingInt(Checkpoint::getNumber));
    }
    
    /**
     * Entfernt einen Checkpoint von der Strecke.
     *
     * @param number Nummer des zu entfernenden Checkpoints
     * @return true wenn erfolgreich entfernt
     */
    public boolean removeCheckpoint(int number) {
        return checkpoints.removeIf(cp -> cp.getNumber() == number);
    }
    
    /**
     * Gibt den Checkpoint mit der angegebenen Nummer zurück.
     *
     * @param number Checkpoint-Nummer
     * @return Checkpoint oder null
     */
    public Checkpoint getCheckpoint(int number) {
        return checkpoints.stream()
                .filter(cp -> cp.getNumber() == number)
                .findFirst()
                .orElse(null);
    }
    
    /**
     * Prüft, ob die Strecke vollständig konfiguriert ist.
     *
     * @return true wenn Start, Ziel und mindestens 1 Checkpoint vorhanden
     */
    public boolean isComplete() {
        return startLocation != null && 
               finishLocation != null && 
               !checkpoints.isEmpty();
    }
    
    /**
     * Berechnet die ungefähre Länge der Strecke.
     *
     * @return Streckenlänge in Blöcken
     */
    public double calculateTrackLength() {
        if (!isComplete()) return 0.0;
        
        double length = 0.0;
        Location prev = startLocation;
        
        for (Checkpoint cp : checkpoints) {
            length += prev.distance(cp.getLocation());
            prev = cp.getLocation();
        }
        
        length += prev.distance(finishLocation);
        return length;
    }
    
    // Getter und Setter
    public String getName() {
        return name;
    }
    
    public Location getStartLocation() {
        return startLocation != null ? startLocation.clone() : null;
    }
    
    public void setStartLocation(Location startLocation) {
        this.startLocation = startLocation;
    }
    
    public Location getFinishLocation() {
        return finishLocation != null ? finishLocation.clone() : null;
    }
    
    public void setFinishLocation(Location finishLocation) {
        this.finishLocation = finishLocation;
    }
    
    public List<Checkpoint> getCheckpoints() {
        return new ArrayList<>(checkpoints);
    }
    
    public int getTotalLaps() {
        return totalLaps;
    }
    
    public void setTotalLaps(int totalLaps) {
        this.totalLaps = totalLaps;
    }
    
    public String getCreator() {
        return creator;
    }
    
    public long getCreatedTime() {
        return createdTime;
    }
    
    public boolean isEnabled() {
        return enabled;
    }
    
    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }
    
    public String getSurfaceMode() {
        return surfaceMode;
    }
    
    public void setSurfaceMode(String surfaceMode) {
        this.surfaceMode = surfaceMode;
    }
    
    // ConfigurationSerializable Implementation
    @Override
    public Map<String, Object> serialize() {
        Map<String, Object> map = new HashMap<>();
        map.put("name", name);
        map.put("startLocation", startLocation);
        map.put("finishLocation", finishLocation);
        map.put("checkpoints", checkpoints);
        map.put("totalLaps", totalLaps);
        map.put("creator", creator);
        map.put("createdTime", createdTime);
        map.put("enabled", enabled);
        map.put("surfaceMode", surfaceMode);
        return map;
    }
    
    /**
     * Deserialisiert eine Strecke aus einer Map.
     *
     * @param map Serialisierte Daten
     * @return Track-Instanz
     */
    @SuppressWarnings("unchecked")
    public static Track deserialize(Map<String, Object> map) {
        String name = (String) map.get("name");
        String creator = (String) map.get("creator");
        
        Track track = new Track(name, creator);
        track.startLocation = (Location) map.get("startLocation");
        track.finishLocation = (Location) map.get("finishLocation");
        track.totalLaps = (int) map.get("totalLaps");
        track.createdTime = (long) map.get("createdTime");
        track.enabled = (boolean) map.get("enabled");
        track.surfaceMode = (String) map.get("surfaceMode");
        
        List<Checkpoint> checkpoints = (List<Checkpoint>) map.get("checkpoints");
        if (checkpoints != null) {
            track.checkpoints.addAll(checkpoints);
        }
        
        return track;
    }
}

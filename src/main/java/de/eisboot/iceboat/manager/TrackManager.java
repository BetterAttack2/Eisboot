package de.eisboot.iceboat.manager;

import de.eisboot.iceboat.Eisboot;
import de.eisboot.iceboat.model.Checkpoint;
import de.eisboot.iceboat.model.Track;
import de.eisboot.iceboat.util.YamlUtil;
import org.bukkit.configuration.file.FileConfiguration;

import java.io.File;
import java.util.*;

/**
 * Verwaltet alle Rennstrecken.
 * Lädt, speichert und verwaltet Track-Daten.
 */
public class TrackManager {
    
    private final Eisboot plugin;
    private final Map<String, Track> tracks;
    private final File tracksDirectory;
    
    public TrackManager(Eisboot plugin) {
        this.plugin = plugin;
        this.tracks = new HashMap<>();
        this.tracksDirectory = new File(plugin.getDataFolder(), "tracks");
        
        // Erstelle Verzeichnis wenn nicht vorhanden
        if (!tracksDirectory.exists()) {
            tracksDirectory.mkdirs();
        }
        
        loadAllTracks();
    }
    
    /**
     * Lädt alle Strecken aus dem tracks-Verzeichnis.
     */
    public void loadAllTracks() {
        tracks.clear();
        
        File[] files = tracksDirectory.listFiles((dir, name) -> name.endsWith(".yml"));
        if (files == null) return;
        
        for (File file : files) {
            try {
                FileConfiguration config = YamlUtil.loadOrCreate(file);
                Track track = (Track) config.get("track");
                
                if (track != null) {
                    tracks.put(track.getName().toLowerCase(), track);
                    plugin.getLogger().info("Strecke geladen: " + track.getName());
                }
            } catch (Exception e) {
                plugin.getLogger().warning("Fehler beim Laden von " + file.getName() + ": " + e.getMessage());
            }
        }
        
        plugin.getLogger().info(tracks.size() + " Strecke(n) geladen.");
    }
    
    /**
     * Speichert eine Strecke in eine Datei.
     *
     * @param track Zu speichernde Strecke
     * @return true bei Erfolg
     */
    public boolean saveTrack(Track track) {
        try {
            File file = new File(tracksDirectory, track.getName() + ".yml");
            FileConfiguration config = YamlUtil.loadOrCreate(file);
            
            config.set("track", track);
            
            return YamlUtil.save(config, file);
        } catch (Exception e) {
            plugin.getLogger().severe("Fehler beim Speichern von " + track.getName() + ": " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Speichert alle Strecken.
     */
    public void saveAllTracks() {
        for (Track track : tracks.values()) {
            saveTrack(track);
        }
    }
    
    /**
     * Erstellt eine neue Strecke.
     *
     * @param name Name der Strecke
     * @param creator Ersteller
     * @return Erstellte Strecke oder null bei Fehler
     */
    public Track createTrack(String name, String creator) {
        if (trackExists(name)) {
            return null;
        }
        
        Track track = new Track(name, creator);
        tracks.put(name.toLowerCase(), track);
        saveTrack(track);
        
        return track;
    }
    
    /**
     * Löscht eine Strecke.
     *
     * @param name Name der Strecke
     * @return true bei Erfolg
     */
    public boolean deleteTrack(String name) {
        Track track = getTrack(name);
        if (track == null) return false;
        
        tracks.remove(name.toLowerCase());
        return YamlUtil.delete(tracksDirectory, name + ".yml");
    }
    
    /**
     * Gibt eine Strecke zurück.
     *
     * @param name Name der Strecke
     * @return Track oder null
     */
    public Track getTrack(String name) {
        return tracks.get(name.toLowerCase());
    }
    
    /**
     * Prüft, ob eine Strecke existiert.
     *
     * @param name Name der Strecke
     * @return true wenn existiert
     */
    public boolean trackExists(String name) {
        return tracks.containsKey(name.toLowerCase());
    }
    
    /**
     * Gibt alle Streckennamen zurück.
     *
     * @return Set mit Streckennamen
     */
    public Set<String> getTrackNames() {
        return new HashSet<>(tracks.keySet());
    }
    
    /**
     * Gibt alle Strecken zurück.
     *
     * @return Collection mit allen Tracks
     */
    public Collection<Track> getAllTracks() {
        return new ArrayList<>(tracks.values());
    }
    
    /**
     * Gibt die Anzahl der Strecken zurück.
     *
     * @return Anzahl
     */
    public int getTrackCount() {
        return tracks.size();
    }
    
    /**
     * Findet die nächstgelegene Strecke zu einer Position.
     *
     * @param location Position
     * @param maxDistance Maximale Distanz
     * @return Track oder null
     */
    public Track getNearestTrack(org.bukkit.Location location, double maxDistance) {
        Track nearest = null;
        double minDistance = maxDistance;
        
        for (Track track : tracks.values()) {
            if (!track.isEnabled() || track.getStartLocation() == null) continue;
            
            double distance = track.getStartLocation().distance(location);
            if (distance < minDistance) {
                minDistance = distance;
                nearest = track;
            }
        }
        
        return nearest;
    }
}

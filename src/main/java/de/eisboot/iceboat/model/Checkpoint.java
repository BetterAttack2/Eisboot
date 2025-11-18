package de.eisboot.iceboat.model;

import org.bukkit.Location;
import org.bukkit.configuration.serialization.ConfigurationSerializable;

import java.util.HashMap;
import java.util.Map;

/**
 * Repräsentiert einen Checkpoint auf einer Rennstrecke.
 * Checkpoints müssen in der richtigen Reihenfolge passiert werden.
 */
public class Checkpoint implements ConfigurationSerializable {
    
    private final int number;
    private final Location location;
    private final double radius;
    private final boolean isFinishLine;
    
    /**
     * Erstellt einen neuen Checkpoint.
     *
     * @param number Checkpoint-Nummer (Reihenfolge)
     * @param location Position des Checkpoints
     * @param radius Erkennungsradius
     * @param isFinishLine Ob dies die Ziellinie ist
     */
    public Checkpoint(int number, Location location, double radius, boolean isFinishLine) {
        this.number = number;
        this.location = location;
        this.radius = radius;
        this.isFinishLine = isFinishLine;
    }
    
    /**
     * Prüft, ob eine Position innerhalb des Checkpoint-Radius liegt.
     *
     * @param loc Zu prüfende Position
     * @return true wenn innerhalb des Radius
     */
    public boolean isInRange(Location loc) {
        if (!loc.getWorld().equals(location.getWorld())) {
            return false;
        }
        return loc.distance(location) <= radius;
    }
    
    // Getter
    public int getNumber() {
        return number;
    }
    
    public Location getLocation() {
        return location.clone();
    }
    
    public double getRadius() {
        return radius;
    }
    
    public boolean isFinishLine() {
        return isFinishLine;
    }
    
    // ConfigurationSerializable Implementation
    @Override
    public Map<String, Object> serialize() {
        Map<String, Object> map = new HashMap<>();
        map.put("number", number);
        map.put("location", location);
        map.put("radius", radius);
        map.put("isFinishLine", isFinishLine);
        return map;
    }
    
    /**
     * Deserialisiert einen Checkpoint aus einer Map.
     *
     * @param map Serialisierte Daten
     * @return Checkpoint-Instanz
     */
    public static Checkpoint deserialize(Map<String, Object> map) {
        int number = (int) map.get("number");
        Location location = (Location) map.get("location");
        double radius = (double) map.get("radius");
        boolean isFinishLine = (boolean) map.get("isFinishLine");
        
        return new Checkpoint(number, location, radius, isFinishLine);
    }
}

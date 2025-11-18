package de.eisboot.iceboat.util;

import org.bukkit.Location;
import org.bukkit.util.Vector;

/**
 * Utility-Klasse für mathematische Berechnungen.
 */
public class MathUtil {
    
    /**
     * Berechnet den Winkel zwischen zwei Vektoren in Grad.
     *
     * @param v1 Erster Vektor
     * @param v2 Zweiter Vektor
     * @return Winkel in Grad (0-180)
     */
    public static double angleBetween(Vector v1, Vector v2) {
        double dot = v1.dot(v2);
        double mag1 = v1.length();
        double mag2 = v2.length();
        
        if (mag1 == 0 || mag2 == 0) return 0;
        
        double cos = dot / (mag1 * mag2);
        cos = Math.max(-1.0, Math.min(1.0, cos)); // Clamp
        
        return Math.toDegrees(Math.acos(cos));
    }
    
    /**
     * Prüft, ob Location B hinter Location A liegt (basierend auf Blickrichtung).
     *
     * @param a Vordere Position
     * @param b Hintere Position
     * @param maxAngle Maximaler Winkel für "hinter"
     * @return true wenn B hinter A liegt
     */
    public static boolean isBehind(Location a, Location b, double maxAngle) {
        Vector directionA = a.getDirection();
        Vector toB = b.toVector().subtract(a.toVector()).normalize();
        
        double angle = angleBetween(directionA, toB);
        
        // Wenn der Winkel > 90°, dann ist B hinter A
        return angle > (180 - maxAngle);
    }
    
    /**
     * Berechnet die 2D-Distanz (ohne Y-Achse).
     *
     * @param loc1 Erste Position
     * @param loc2 Zweite Position
     * @return 2D-Distanz
     */
    public static double distance2D(Location loc1, Location loc2) {
        double dx = loc1.getX() - loc2.getX();
        double dz = loc1.getZ() - loc2.getZ();
        return Math.sqrt(dx * dx + dz * dz);
    }
    
    /**
     * Interpoliert linear zwischen zwei Werten.
     *
     * @param start Startwert
     * @param end Endwert
     * @param progress Fortschritt (0.0 - 1.0)
     * @return Interpolierter Wert
     */
    public static double lerp(double start, double end, double progress) {
        return start + (end - start) * progress;
    }
    
    /**
     * Begrenzt einen Wert zwischen Min und Max.
     *
     * @param value Wert
     * @param min Minimum
     * @param max Maximum
     * @return Begrenzter Wert
     */
    public static double clamp(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }
    
    /**
     * Berechnet die Geschwindigkeit aus einem Velocity-Vektor.
     *
     * @param velocity Velocity-Vektor
     * @return Geschwindigkeit (Magnitude)
     */
    public static double getSpeed(Vector velocity) {
        return Math.sqrt(
            velocity.getX() * velocity.getX() + 
            velocity.getZ() * velocity.getZ()
        );
    }
    
    /**
     * Normalisiert einen Winkel auf 0-360 Grad.
     *
     * @param angle Winkel
     * @return Normalisierter Winkel
     */
    public static float normalizeAngle(float angle) {
        angle = angle % 360;
        if (angle < 0) {
            angle += 360;
        }
        return angle;
    }
}

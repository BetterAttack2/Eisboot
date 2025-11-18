package de.eisboot.iceboat.util;

/**
 * Utility-Klasse für die Formatierung von Zeitangaben.
 */
public class TimeFormatter {
    
    /**
     * Formatiert Millisekunden in ein lesbares Format (MM:SS.mmm).
     *
     * @param milliseconds Zeit in Millisekunden
     * @return Formatierte Zeit-String
     */
    public static String format(long milliseconds) {
        long totalSeconds = milliseconds / 1000;
        long minutes = totalSeconds / 60;
        long seconds = totalSeconds % 60;
        long millis = milliseconds % 1000;
        
        return String.format("%02d:%02d.%03d", minutes, seconds, millis);
    }
    
    /**
     * Formatiert Millisekunden in ein kompaktes Format (MM:SS).
     *
     * @param milliseconds Zeit in Millisekunden
     * @return Formatierte Zeit-String
     */
    public static String formatCompact(long milliseconds) {
        long totalSeconds = milliseconds / 1000;
        long minutes = totalSeconds / 60;
        long seconds = totalSeconds % 60;
        
        return String.format("%02d:%02d", minutes, seconds);
    }
    
    /**
     * Formatiert Millisekunden in ein sehr kompaktes Format (SS.m).
     *
     * @param milliseconds Zeit in Millisekunden
     * @return Formatierte Zeit-String
     */
    public static String formatShort(long milliseconds) {
        long totalSeconds = milliseconds / 1000;
        long millis = (milliseconds % 1000) / 100;
        
        return String.format("%d.%ds", totalSeconds, millis);
    }
    
    /**
     * Parst einen Zeit-String zurück in Millisekunden.
     *
     * @param timeString Zeit-String im Format MM:SS.mmm
     * @return Zeit in Millisekunden
     */
    public static long parse(String timeString) {
        try {
            String[] parts = timeString.split(":");
            long minutes = Long.parseLong(parts[0]);
            
            String[] secondsParts = parts[1].split("\\.");
            long seconds = Long.parseLong(secondsParts[0]);
            long millis = Long.parseLong(secondsParts[1]);
            
            return (minutes * 60 * 1000) + (seconds * 1000) + millis;
        } catch (Exception e) {
            return 0;
        }
    }
}

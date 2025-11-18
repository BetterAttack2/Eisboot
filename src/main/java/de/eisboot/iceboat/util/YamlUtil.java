package de.eisboot.iceboat.util;

import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;

/**
 * Utility-Klasse für YAML-Datei-Operationen.
 */
public class YamlUtil {
    
    /**
     * Lädt eine YAML-Datei. Erstellt sie, wenn sie nicht existiert.
     *
     * @param file Datei-Objekt
     * @return FileConfiguration
     */
    public static FileConfiguration loadOrCreate(File file) {
        if (!file.exists()) {
            try {
                file.getParentFile().mkdirs();
                file.createNewFile();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        return YamlConfiguration.loadConfiguration(file);
    }
    
    /**
     * Speichert eine FileConfiguration in eine Datei.
     *
     * @param config Configuration
     * @param file Ziel-Datei
     * @return true bei Erfolg
     */
    public static boolean save(FileConfiguration config, File file) {
        try {
            config.save(file);
            return true;
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * Lädt eine YAML-Datei aus einem Verzeichnis.
     *
     * @param directory Verzeichnis
     * @param filename Dateiname
     * @return FileConfiguration
     */
    public static FileConfiguration load(File directory, String filename) {
        File file = new File(directory, filename);
        return loadOrCreate(file);
    }
    
    /**
     * Prüft, ob eine Datei existiert.
     *
     * @param directory Verzeichnis
     * @param filename Dateiname
     * @return true wenn existiert
     */
    public static boolean exists(File directory, String filename) {
        File file = new File(directory, filename);
        return file.exists();
    }
    
    /**
     * Löscht eine YAML-Datei.
     *
     * @param directory Verzeichnis
     * @param filename Dateiname
     * @return true bei Erfolg
     */
    public static boolean delete(File directory, String filename) {
        File file = new File(directory, filename);
        return file.exists() && file.delete();
    }
}

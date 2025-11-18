package de.eisboot.iceboat.config;

import de.eisboot.iceboat.Eisboot;
import org.bukkit.configuration.file.FileConfiguration;

/**
 * Verwaltet das Laden und den Zugriff auf die Plugin-Konfiguration.
 */
public class ConfigLoader {
    
    private final Eisboot plugin;
    private FileConfiguration config;
    
    public ConfigLoader(Eisboot plugin) {
        this.plugin = plugin;
        loadConfig();
    }
    
    /**
     * Lädt die Konfiguration vom Plugin.
     */
    public void loadConfig() {
        plugin.saveDefaultConfig();
        plugin.reloadConfig();
        this.config = plugin.getConfig();
    }
    
    /**
     * Speichert die Konfiguration.
     */
    public void saveConfig() {
        plugin.saveConfig();
    }
    
    /**
     * Gibt die FileConfiguration zurück.
     *
     * @return FileConfiguration
     */
    public FileConfiguration getConfig() {
        return config;
    }
    
    // ========================================================
    // GETTER-METHODEN FÜR KONFIGURATIONSWERTE
    // ========================================================
    
    // Plugin
    public boolean isDebugEnabled() {
        return config.getBoolean("plugin.debug", false);
    }
    
    public int getAutoSaveInterval() {
        return config.getInt("plugin.auto-save-interval", 300);
    }
    
    // Boot
    public double getBaseSpeed() {
        return config.getDouble("boat.base-speed", 1.0);
    }
    
    public double getMaxSpeed() {
        return config.getDouble("boat.max-speed", 2.5);
    }
    
    public double getMinSpeed() {
        return config.getDouble("boat.min-speed", 0.3);
    }
    
    public double getAcceleration() {
        return config.getDouble("boat.acceleration", 0.05);
    }
    
    public double getDeceleration() {
        return config.getDouble("boat.deceleration", 0.03);
    }
    
    public boolean isDynamicConditionsEnabled() {
        return config.getBoolean("boat.dynamic-conditions.enabled", true);
    }
    
    // Drafting
    public boolean isDraftingEnabled() {
        return config.getBoolean("drafting.enabled", true);
    }
    
    public double getDraftingDistance() {
        return config.getDouble("drafting.detection-distance", 5.0);
    }
    
    public double getDraftingAngle() {
        return config.getDouble("drafting.detection-angle", 45.0);
    }
    
    public double getDraftingBoost() {
        return config.getDouble("drafting.speed-boost", 0.15);
    }
    
    public int getDraftingDuration() {
        return config.getInt("drafting.duration-ticks", 20);
    }
    
    // Boost
    public boolean isBoostEnabled() {
        return config.getBoolean("boost.enabled", true);
    }
    
    public double getBoostStrength() {
        return config.getDouble("boost.strength", 1.5);
    }
    
    public int getBoostDuration() {
        return config.getInt("boost.duration-ticks", 40);
    }
    
    public boolean isBoostParticleEnabled() {
        return config.getBoolean("boost.particle-effect", true);
    }
    
    // Start
    public int getCountdownSeconds() {
        return config.getInt("start.countdown-seconds", 5);
    }
    
    public int getMinPlayers() {
        return config.getInt("start.min-players", 1);
    }
    
    public int getMaxPlayers() {
        return config.getInt("start.max-players", 16);
    }
    
    public int getWarmupTime() {
        return config.getInt("start.warmup-time", 10);
    }
    
    // Collision
    public boolean isBoatCollisionEnabled() {
        return config.getBoolean("collision.boat-collision", false);
    }
    
    public boolean isPlayerPushEnabled() {
        return config.getBoolean("collision.player-push", false);
    }
    
    // Leaderboard
    public boolean isLeaderboardEnabled() {
        return config.getBoolean("leaderboard.enabled", true);
    }
    
    public int getMaxLeaderboardEntries() {
        return config.getInt("leaderboard.max-entries", 10);
    }
    
    public boolean isSaveGhostsEnabled() {
        return config.getBoolean("leaderboard.save-ghosts", true);
    }
    
    // Ghost
    public boolean isGhostEnabled() {
        return config.getBoolean("ghost.enabled", true);
    }
    
    public boolean isRecordBestLap() {
        return config.getBoolean("ghost.record-best-lap", true);
    }
    
    public boolean isShowGhostByDefault() {
        return config.getBoolean("ghost.show-by-default", false);
    }
    
    public int getGhostParticleInterval() {
        return config.getInt("ghost.particle-interval", 5);
    }
    
    public int getMaxGhostsPerTrack() {
        return config.getInt("ghost.max-ghosts-per-track", 3);
    }
    
    // Overlay
    public boolean isOverlayEnabled() {
        return config.getBoolean("overlay.enabled", true);
    }
    
    public int getOverlayUpdateInterval() {
        return config.getInt("overlay.update-interval", 10);
    }
    
    public String getOverlayFormat() {
        return colorize(config.getString("overlay.format", 
            "&6Platz {position} &8| &eRunde {lap}/{maxLaps} &8| &b{time} &8| &7Abstand: {distance}m"));
    }
    
    // Sound
    public boolean isSoundEnabled() {
        return config.getBoolean("sound.enabled", true);
    }
    
    // Invite
    public boolean isInviteEnabled() {
        return config.getBoolean("invite.enabled", true);
    }
    
    public int getInviteRadius() {
        return config.getInt("invite.radius", 30);
    }
    
    public boolean isInviteGuiEnabled() {
        return config.getBoolean("invite.gui-enabled", true);
    }
    
    public boolean isInviteChatEnabled() {
        return config.getBoolean("invite.chat-enabled", true);
    }
    
    public boolean isInviteTitleEnabled() {
        return config.getBoolean("invite.title-enabled", true);
    }
    
    public boolean isInviteParticlesEnabled() {
        return config.getBoolean("invite.particles-enabled", true);
    }
    
    public int getInviteCooldown() {
        return config.getInt("invite.cooldown-seconds", 30);
    }
    
    // Checkpoints
    public double getCheckpointRadius() {
        return config.getDouble("checkpoints.detection-radius", 3.0);
    }
    
    public boolean isCheckpointOrderRequired() {
        return config.getBoolean("checkpoints.require-order", true);
    }
    
    public boolean isCheckpointParticlesEnabled() {
        return config.getBoolean("checkpoints.show-particles", true);
    }
    
    // Messages
    public String getMessage(String key) {
        String message = config.getString("messages." + key, "");
        return colorize(message);
    }
    
    public String getMessage(String key, String... replacements) {
        String message = getMessage(key);
        
        // Ersetze Platzhalter
        for (int i = 0; i < replacements.length; i += 2) {
            if (i + 1 < replacements.length) {
                message = message.replace("{" + replacements[i] + "}", replacements[i + 1]);
            }
        }
        
        // Ersetze Prefix
        String prefix = config.getString("messages.prefix", "&8[&bEisboot&8] &7");
        message = message.replace("{prefix}", colorize(prefix));
        
        return message;
    }
    
    /**
     * Konvertiert Farbcodes in formatierte Strings.
     *
     * @param text Text mit Farbcodes
     * @return Farbiger Text
     */
    private String colorize(String text) {
        // Konvertiere & zu § für Minecraft-Farbcodes
        return text.replace('&', '§');
    }
}

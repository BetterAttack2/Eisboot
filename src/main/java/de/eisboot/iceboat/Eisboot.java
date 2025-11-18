package de.eisboot.iceboat;

import de.eisboot.iceboat.commands.RaceCommand;
import de.eisboot.iceboat.commands.RaceTabCompleter;
import de.eisboot.iceboat.config.ConfigLoader;
import de.eisboot.iceboat.listeners.*;
import de.eisboot.iceboat.manager.*;
import de.eisboot.iceboat.model.Checkpoint;
import de.eisboot.iceboat.model.GhostData;
import de.eisboot.iceboat.model.Track;
import de.eisboot.iceboat.tasks.GhostPlaybackTask;
import de.eisboot.iceboat.tasks.OverlayTask;
import org.bukkit.configuration.serialization.ConfigurationSerialization;
import org.bukkit.plugin.PluginManager;
import org.bukkit.plugin.java.JavaPlugin;

/**
 * Hauptklasse des Eisboot IceBoat Racing Plugins.
 * 
 * @author CottiCore
 * @version 1.0.0
 */
public class Eisboot extends JavaPlugin {
    
    // Manager
    private ConfigLoader configLoader;
    private TrackManager trackManager;
    private RaceManager raceManager;
    private LeaderboardManager leaderboardManager;
    private DraftingManager draftingManager;
    private InviteManager inviteManager;
    private GhostManager ghostManager;
    
    // Tasks
    private OverlayTask overlayTask;
    private GhostPlaybackTask ghostPlaybackTask;
    
    @Override
    public void onEnable() {
        getLogger().info("========================================");
        getLogger().info("  Eisboot - IceBoat Racing Plugin");
        getLogger().info("  Version: " + getPluginMeta().getVersion());
        getLogger().info("  Author: CottiCore");
        getLogger().info("========================================");
        
        // Registriere ConfigurationSerializable Klassen
        registerSerializables();
        
        // Initialisiere Konfiguration
        configLoader = new ConfigLoader(this);
        getLogger().info("✓ Konfiguration geladen");
        
        // Initialisiere Manager
        initializeManagers();
        getLogger().info("✓ Manager initialisiert");
        
        // Registriere Commands
        registerCommands();
        getLogger().info("✓ Commands registriert");
        
        // Registriere Listeners
        registerListeners();
        getLogger().info("✓ Listeners registriert");
        
        // Starte Tasks
        startTasks();
        getLogger().info("✓ Tasks gestartet");
        
        getLogger().info("========================================");
        getLogger().info("  Plugin erfolgreich aktiviert!");
        getLogger().info("  " + trackManager.getTrackCount() + " Strecke(n) geladen");
        getLogger().info("========================================");
    }
    
    @Override
    public void onDisable() {
        getLogger().info("Deaktiviere Eisboot Plugin...");
        
        // Stoppe alle Rennen
        if (raceManager != null) {
            raceManager.shutdown();
        }
        
        // Speichere alle Strecken
        if (trackManager != null) {
            trackManager.saveAllTracks();
        }
        
        // Stoppe Tasks
        if (overlayTask != null) {
            overlayTask.cancel();
        }
        if (ghostPlaybackTask != null) {
            ghostPlaybackTask.cancel();
        }
        
        getLogger().info("Plugin deaktiviert. Auf Wiedersehen!");
    }
    
    /**
     * Registriert alle ConfigurationSerializable Klassen.
     */
    private void registerSerializables() {
        ConfigurationSerialization.registerClass(Track.class);
        ConfigurationSerialization.registerClass(Checkpoint.class);
        ConfigurationSerialization.registerClass(GhostData.class);
        ConfigurationSerialization.registerClass(GhostData.GhostFrame.class);
    }
    
    /**
     * Initialisiert alle Manager.
     */
    private void initializeManagers() {
        trackManager = new TrackManager(this);
        raceManager = new RaceManager(this);
        leaderboardManager = new LeaderboardManager(this);
        draftingManager = new DraftingManager(this);
        inviteManager = new InviteManager(this);
        ghostManager = new GhostManager(this);
    }
    
    /**
     * Registriert alle Commands.
     */
    private void registerCommands() {
        RaceCommand raceCommand = new RaceCommand(this);
        RaceTabCompleter tabCompleter = new RaceTabCompleter(this);
        
        getCommand("race").setExecutor(raceCommand);
        getCommand("race").setTabCompleter(tabCompleter);
    }
    
    /**
     * Registriert alle Event-Listeners.
     */
    private void registerListeners() {
        PluginManager pm = getServer().getPluginManager();
        
        pm.registerEvents(new BoatMoveListener(this), this);
        pm.registerEvents(new CheckpointListener(this), this);
        pm.registerEvents(new PlayerJoinQuitListener(this), this);
        pm.registerEvents(new ProximityListener(this), this);
        pm.registerEvents(new BoostPadListener(this), this);
    }
    
    /**
     * Startet alle wiederkehrenden Tasks.
     */
    private void startTasks() {
        // Overlay Task (ActionBar Updates)
        int overlayInterval = configLoader.getOverlayUpdateInterval();
        overlayTask = new OverlayTask(this);
        overlayTask.runTaskTimer(this, 0L, overlayInterval);
        
        // Ghost Playback Task
        ghostPlaybackTask = new GhostPlaybackTask(this);
        ghostPlaybackTask.runTaskTimer(this, 0L, 1L);
    }
    
    // ========================================
    // GETTER FÜR MANAGER
    // ========================================
    
    public ConfigLoader getConfigLoader() {
        return configLoader;
    }
    
    public TrackManager getTrackManager() {
        return trackManager;
    }
    
    public RaceManager getRaceManager() {
        return raceManager;
    }
    
    public LeaderboardManager getLeaderboardManager() {
        return leaderboardManager;
    }
    
    public DraftingManager getDraftingManager() {
        return draftingManager;
    }
    
    public InviteManager getInviteManager() {
        return inviteManager;
    }
    
    public GhostManager getGhostManager() {
        return ghostManager;
    }
}

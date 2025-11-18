package de.eisboot.iceboat.manager;

import de.eisboot.iceboat.Eisboot;
import de.eisboot.iceboat.gui.InviteGUI;
import de.eisboot.iceboat.model.Track;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Verwaltet das automatische Einladungssystem beim Nähern an Strecken.
 */
public class InviteManager {
    
    private final Eisboot plugin;
    private final Map<UUID, Long> lastInviteTime;
    private final Map<UUID, Boolean> inviteBlocked;
    
    public InviteManager(Eisboot plugin) {
        this.plugin = plugin;
        this.lastInviteTime = new HashMap<>();
        this.inviteBlocked = new HashMap<>();
    }
    
    /**
     * Prüft, ob ein Spieler eine Einladung erhalten soll.
     *
     * @param player Spieler
     */
    public void checkProximity(Player player) {
        if (!plugin.getConfigLoader().isInviteEnabled()) return;
        if (player.hasPermission("eisboot.invite.bypass")) return;
        if (inviteBlocked.getOrDefault(player.getUniqueId(), false)) return;
        if (plugin.getRaceManager().isInRace(player)) return;
        
        // Prüfe Cooldown
        long lastInvite = lastInviteTime.getOrDefault(player.getUniqueId(), 0L);
        long cooldown = plugin.getConfigLoader().getInviteCooldown() * 1000L;
        
        if (System.currentTimeMillis() - lastInvite < cooldown) {
            return;
        }
        
        // Finde nächste Strecke
        Location playerLoc = player.getLocation();
        int radius = plugin.getConfigLoader().getInviteRadius();
        
        Track nearestTrack = plugin.getTrackManager().getNearestTrack(playerLoc, radius);
        
        if (nearestTrack != null) {
            sendInvite(player, nearestTrack);
            lastInviteTime.put(player.getUniqueId(), System.currentTimeMillis());
        }
    }
    
    /**
     * Sendet eine Einladung an einen Spieler.
     *
     * @param player Spieler
     * @param track Strecke
     */
    private void sendInvite(Player player, Track track) {
        // Chat-Einladung mit Klick-Button
        if (plugin.getConfigLoader().isInviteChatEnabled()) {
            String chatMessage = plugin.getConfigLoader()
                .getMessage("invite-chat", "track", track.getName());
            
            Component clickableMessage = Component.text(chatMessage)
                .clickEvent(ClickEvent.runCommand("/race join " + track.getName()))
                .color(NamedTextColor.GREEN);
            
            player.sendMessage(clickableMessage);
        }
        
        // Title/Subtitle
        if (plugin.getConfigLoader().isInviteTitleEnabled()) {
            String title = plugin.getConfigLoader().getMessage("invite-title");
            String subtitle = plugin.getConfigLoader()
                .getMessage("invite-subtitle", "track", track.getName());
            
            player.showTitle(net.kyori.adventure.title.Title.title(
                Component.text(title),
                Component.text(subtitle),
                net.kyori.adventure.title.Title.Times.times(
                    java.time.Duration.ofMillis(500),
                    java.time.Duration.ofMillis(2000),
                    java.time.Duration.ofMillis(500)
                )
            ));
        }
        
        // ActionBar
        String actionBar = plugin.getConfigLoader().getMessage("invite-actionbar");
        player.sendActionBar(Component.text(actionBar));
        
        // GUI öffnen
        if (plugin.getConfigLoader().isInviteGuiEnabled()) {
            new InviteGUI(plugin, player, track).open();
        }
        
        // Partikel-Effekt
        if (plugin.getConfigLoader().isInviteParticlesEnabled()) {
            Location loc = player.getLocation();
            int particleCount = plugin.getConfigLoader().getConfig().getInt("invite.particle-count", 10);
            player.spawnParticle(Particle.SNOWFLAKE, 
                loc.add(0, 2, 0), 
                particleCount,
                0.5, 0.5, 0.5, 0.01);
        }
    }
    
    /**
     * Blockiert Einladungen für einen Spieler.
     *
     * @param playerId Spieler-UUID
     */
    public void blockInvites(UUID playerId) {
        inviteBlocked.put(playerId, true);
    }
    
    /**
     * Entsperrt Einladungen für einen Spieler.
     *
     * @param playerId Spieler-UUID
     */
    public void unblockInvites(UUID playerId) {
        inviteBlocked.remove(playerId);
    }
    
    /**
     * Setzt den Cooldown für einen Spieler zurück.
     *
     * @param playerId Spieler-UUID
     */
    public void resetCooldown(UUID playerId) {
        lastInviteTime.remove(playerId);
    }
    
    /**
     * Bereinigt Daten beim Logout.
     *
     * @param playerId Spieler-UUID
     */
    public void cleanup(UUID playerId) {
        lastInviteTime.remove(playerId);
        inviteBlocked.remove(playerId);
    }
}

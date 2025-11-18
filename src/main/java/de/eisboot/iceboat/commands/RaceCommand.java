package de.eisboot.iceboat.commands;

import de.eisboot.iceboat.Eisboot;
import de.eisboot.iceboat.manager.LeaderboardManager;
import de.eisboot.iceboat.model.Track;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.List;

/**
 * Hauptbefehl für das IceBoat Racing System.
 * Verarbeitet alle /race Subcommands.
 */
public class RaceCommand implements CommandExecutor {
    
    private final Eisboot plugin;
    
    public RaceCommand(Eisboot plugin) {
        this.plugin = plugin;
    }
    
    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) {
            sendHelp(sender);
            return true;
        }
        
        String subCommand = args[0].toLowerCase();
        
        switch (subCommand) {
            case "create":
                return handleCreate(sender, args);
            case "editor":
                return handleEditor(sender, args);
            case "join":
                return handleJoin(sender, args);
            case "leave":
                return handleLeave(sender, args);
            case "start":
                return handleStart(sender, args);
            case "leaderboard":
            case "lb":
                return handleLeaderboard(sender, args);
            case "ghost":
                return handleGhost(sender, args);
            case "spectate":
                return handleSpectate(sender, args);
            case "save":
                return handleSave(sender, args);
            case "help":
                sendHelp(sender);
                return true;
            default:
                sender.sendMessage(plugin.getConfigLoader().getMessage("unknown-command"));
                return true;
        }
    }
    
    /**
     * /race create <name>
     */
    private boolean handleCreate(CommandSender sender, String[] args) {
        if (!sender.hasPermission("eisboot.create")) {
            sender.sendMessage(plugin.getConfigLoader().getMessage("no-permission"));
            return true;
        }
        
        if (!(sender instanceof Player)) {
            sender.sendMessage(plugin.getConfigLoader().getMessage("player-only"));
            return true;
        }
        
        if (args.length < 2) {
            sender.sendMessage(plugin.getConfigLoader().getMessage("prefix") + "§cNutze: /race create <name>");
            return true;
        }
        
        String trackName = args[1];
        Player player = (Player) sender;
        
        if (plugin.getTrackManager().trackExists(trackName)) {
            sender.sendMessage(plugin.getConfigLoader().getMessage("track-already-exists", "track", trackName));
            return true;
        }
        
        Track track = plugin.getTrackManager().createTrack(trackName, player.getName());
        if (track != null) {
            sender.sendMessage(plugin.getConfigLoader().getMessage("track-created", "track", trackName));
        }
        
        return true;
    }
    
    /**
     * /race editor <name>
     */
    private boolean handleEditor(CommandSender sender, String[] args) {
        if (!sender.hasPermission("eisboot.editor")) {
            sender.sendMessage(plugin.getConfigLoader().getMessage("no-permission"));
            return true;
        }
        
        if (!(sender instanceof Player)) {
            sender.sendMessage(plugin.getConfigLoader().getMessage("player-only"));
            return true;
        }
        
        if (args.length < 2) {
            sender.sendMessage(plugin.getConfigLoader().getMessage("prefix") + "§cNutze: /race editor <name>");
            return true;
        }
        
        String trackName = args[1];
        Track track = plugin.getTrackManager().getTrack(trackName);
        
        if (track == null) {
            sender.sendMessage(plugin.getConfigLoader().getMessage("track-not-found", "track", trackName));
            return true;
        }
        
        sender.sendMessage(plugin.getConfigLoader().getMessage("editor-enabled", "track", trackName));
        sender.sendMessage(plugin.getConfigLoader().getMessage("prefix") + "§7Editor-Funktionen:");
        sender.sendMessage("§8- §eRechtsklick §7mit Stock: Checkpoint hinzufügen");
        sender.sendMessage("§8- §eLinksklick §7mit Stock: Startlinie setzen");
        sender.sendMessage("§8- §eShift+Rechtsklick §7mit Stock: Ziellinie setzen");
        
        return true;
    }
    
    /**
     * /race join <name>
     */
    private boolean handleJoin(CommandSender sender, String[] args) {
        if (!sender.hasPermission("eisboot.join")) {
            sender.sendMessage(plugin.getConfigLoader().getMessage("no-permission"));
            return true;
        }
        
        if (!(sender instanceof Player)) {
            sender.sendMessage(plugin.getConfigLoader().getMessage("player-only"));
            return true;
        }
        
        if (args.length < 2) {
            sender.sendMessage(plugin.getConfigLoader().getMessage("prefix") + "§cNutze: /race join <name>");
            return true;
        }
        
        Player player = (Player) sender;
        String trackName = args[1];
        
        if (plugin.getRaceManager().isInRace(player)) {
            sender.sendMessage(plugin.getConfigLoader().getMessage("already-in-race"));
            return true;
        }
        
        Track track = plugin.getTrackManager().getTrack(trackName);
        if (track == null) {
            sender.sendMessage(plugin.getConfigLoader().getMessage("track-not-found", "track", trackName));
            return true;
        }
        
        if (!track.isComplete()) {
            sender.sendMessage(plugin.getConfigLoader().getMessage("prefix") + "§cDiese Strecke ist noch nicht vollständig!");
            return true;
        }
        
        boolean success = plugin.getRaceManager().joinRace(player, trackName);
        if (success) {
            sender.sendMessage(plugin.getConfigLoader().getMessage("race-joined", "track", trackName));
        } else {
            sender.sendMessage(plugin.getConfigLoader().getMessage("prefix") + "§cFehler beim Beitreten!");
        }
        
        return true;
    }
    
    /**
     * /race leave
     */
    private boolean handleLeave(CommandSender sender, String[] args) {
        if (!sender.hasPermission("eisboot.leave")) {
            sender.sendMessage(plugin.getConfigLoader().getMessage("no-permission"));
            return true;
        }
        
        if (!(sender instanceof Player)) {
            sender.sendMessage(plugin.getConfigLoader().getMessage("player-only"));
            return true;
        }
        
        Player player = (Player) sender;
        
        if (!plugin.getRaceManager().isInRace(player)) {
            sender.sendMessage(plugin.getConfigLoader().getMessage("not-in-race"));
            return true;
        }
        
        boolean success = plugin.getRaceManager().leaveRace(player);
        if (success) {
            sender.sendMessage(plugin.getConfigLoader().getMessage("race-left"));
        }
        
        return true;
    }
    
    /**
     * /race start <name>
     */
    private boolean handleStart(CommandSender sender, String[] args) {
        if (!sender.hasPermission("eisboot.start")) {
            sender.sendMessage(plugin.getConfigLoader().getMessage("no-permission"));
            return true;
        }
        
        if (args.length < 2) {
            sender.sendMessage(plugin.getConfigLoader().getMessage("prefix") + "§cNutze: /race start <name>");
            return true;
        }
        
        String trackName = args[1];
        
        boolean success = plugin.getRaceManager().startRace(trackName);
        if (success) {
            sender.sendMessage(plugin.getConfigLoader().getMessage("prefix") + "§aRennen gestartet!");
        } else {
            sender.sendMessage(plugin.getConfigLoader().getMessage("prefix") + "§cFehler beim Starten!");
        }
        
        return true;
    }
    
    /**
     * /race leaderboard <name>
     */
    private boolean handleLeaderboard(CommandSender sender, String[] args) {
        if (!sender.hasPermission("eisboot.leaderboard")) {
            sender.sendMessage(plugin.getConfigLoader().getMessage("no-permission"));
            return true;
        }
        
        if (args.length < 2) {
            sender.sendMessage(plugin.getConfigLoader().getMessage("prefix") + "§cNutze: /race leaderboard <name>");
            return true;
        }
        
        String trackName = args[1];
        Track track = plugin.getTrackManager().getTrack(trackName);
        
        if (track == null) {
            sender.sendMessage(plugin.getConfigLoader().getMessage("track-not-found", "track", trackName));
            return true;
        }
        
        List<LeaderboardManager.LeaderboardEntry> entries = 
            plugin.getLeaderboardManager().getLeaderboard(trackName);
        
        if (entries.isEmpty()) {
            sender.sendMessage(plugin.getConfigLoader().getMessage("leaderboard-empty"));
            return true;
        }
        
        sender.sendMessage(plugin.getConfigLoader().getMessage("leaderboard-header", "track", trackName));
        
        for (int i = 0; i < entries.size(); i++) {
            LeaderboardManager.LeaderboardEntry entry = entries.get(i);
            String message = plugin.getConfigLoader().getMessage("leaderboard-entry",
                "rank", String.valueOf(i + 1),
                "player", entry.getPlayerName(),
                "time", entry.getFormattedTime());
            sender.sendMessage(message);
        }
        
        return true;
    }
    
    /**
     * /race ghost <name>
     */
    private boolean handleGhost(CommandSender sender, String[] args) {
        if (!sender.hasPermission("eisboot.ghost")) {
            sender.sendMessage(plugin.getConfigLoader().getMessage("no-permission"));
            return true;
        }
        
        if (!(sender instanceof Player)) {
            sender.sendMessage(plugin.getConfigLoader().getMessage("player-only"));
            return true;
        }
        
        if (args.length < 2) {
            sender.sendMessage(plugin.getConfigLoader().getMessage("prefix") + "§cNutze: /race ghost <name>");
            return true;
        }
        
        Player player = (Player) sender;
        String trackName = args[1];
        
        if (plugin.getGhostManager().hasActiveGhost(player.getUniqueId())) {
            plugin.getGhostManager().disableGhost(player.getUniqueId());
            sender.sendMessage(plugin.getConfigLoader().getMessage("ghost-disabled"));
        } else {
            boolean success = plugin.getGhostManager().enableGhost(player.getUniqueId(), trackName);
            if (success) {
                sender.sendMessage(plugin.getConfigLoader().getMessage("ghost-enabled", "track", trackName));
            } else {
                sender.sendMessage(plugin.getConfigLoader().getMessage("ghost-not-available"));
            }
        }
        
        return true;
    }
    
    /**
     * /race spectate <player>
     */
    private boolean handleSpectate(CommandSender sender, String[] args) {
        if (!sender.hasPermission("eisboot.spectate")) {
            sender.sendMessage(plugin.getConfigLoader().getMessage("no-permission"));
            return true;
        }
        
        if (!(sender instanceof Player)) {
            sender.sendMessage(plugin.getConfigLoader().getMessage("player-only"));
            return true;
        }
        
        if (args.length < 2) {
            sender.sendMessage(plugin.getConfigLoader().getMessage("prefix") + "§cNutze: /race spectate <player>");
            return true;
        }
        
        Player player = (Player) sender;
        Player target = plugin.getServer().getPlayer(args[1]);
        
        if (target == null) {
            sender.sendMessage(plugin.getConfigLoader().getMessage("prefix") + "§cSpieler nicht gefunden!");
            return true;
        }
        
        if (!plugin.getRaceManager().isInRace(target)) {
            sender.sendMessage(plugin.getConfigLoader().getMessage("prefix") + "§cDieser Spieler ist in keinem Rennen!");
            return true;
        }
        
        player.teleport(target);
        sender.sendMessage(plugin.getConfigLoader().getMessage("prefix") + "§aDu beobachtest jetzt §e" + target.getName());
        
        return true;
    }
    
    /**
     * /race save
     */
    private boolean handleSave(CommandSender sender, String[] args) {
        if (!sender.hasPermission("eisboot.save")) {
            sender.sendMessage(plugin.getConfigLoader().getMessage("no-permission"));
            return true;
        }
        
        plugin.getTrackManager().saveAllTracks();
        sender.sendMessage(plugin.getConfigLoader().getMessage("prefix") + "§aAlle Strecken gespeichert!");
        
        return true;
    }
    
    /**
     * Sendet die Hilfe-Nachricht.
     */
    private void sendHelp(CommandSender sender) {
        sender.sendMessage("§8§m          §r §b§lEisboot Racing §8§m          ");
        sender.sendMessage("§e/race create <name> §8- §7Erstelle eine Strecke");
        sender.sendMessage("§e/race editor <name> §8- §7Bearbeite eine Strecke");
        sender.sendMessage("§e/race join <name> §8- §7Tritt einem Rennen bei");
        sender.sendMessage("§e/race leave §8- §7Verlasse das Rennen");
        sender.sendMessage("§e/race start <name> §8- §7Starte ein Rennen");
        sender.sendMessage("§e/race leaderboard <name> §8- §7Zeige Bestzeiten");
        sender.sendMessage("§e/race ghost <name> §8- §7Toggle Ghost-Racer");
        sender.sendMessage("§e/race spectate <player> §8- §7Beobachte einen Spieler");
        sender.sendMessage("§e/race save §8- §7Speichere alle Strecken");
        sender.sendMessage("§8§m                                    ");
    }
}

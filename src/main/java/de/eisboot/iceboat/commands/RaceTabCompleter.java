package de.eisboot.iceboat.commands;

import de.eisboot.iceboat.Eisboot;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Tab-Completer für den /race Command.
 * Bietet dynamische Auto-Vervollständigung für alle Subcommands und Argumente.
 */
public class RaceTabCompleter implements TabCompleter {
    
    private final Eisboot plugin;
    private final List<String> subCommands = Arrays.asList(
        "create", "editor", "join", "leave", "start", 
        "leaderboard", "ghost", "spectate", "save", "help"
    );
    
    public RaceTabCompleter(Eisboot plugin) {
        this.plugin = plugin;
    }
    
    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        List<String> completions = new ArrayList<>();
        
        // Erstes Argument: Subcommands
        if (args.length == 1) {
            return filterMatches(args[0], subCommands);
        }
        
        // Zweites Argument: Abhängig vom Subcommand
        if (args.length == 2) {
            String subCommand = args[0].toLowerCase();
            
            switch (subCommand) {
                case "join":
                case "start":
                case "editor":
                case "leaderboard":
                case "lb":
                case "ghost":
                    // Zeige alle verfügbaren Streckennamen
                    return filterMatches(args[1], new ArrayList<>(plugin.getTrackManager().getTrackNames()));
                
                case "spectate":
                    // Zeige alle Online-Spieler
                    return filterMatches(args[1], 
                        plugin.getServer().getOnlinePlayers().stream()
                            .map(Player::getName)
                            .collect(Collectors.toList())
                    );
                
                default:
                    return completions;
            }
        }
        
        return completions;
    }
    
    /**
     * Filtert eine Liste basierend auf dem eingegebenen Text.
     *
     * @param input Eingegebener Text
     * @param options Verfügbare Optionen
     * @return Gefilterte Liste
     */
    private List<String> filterMatches(String input, List<String> options) {
        String lowerInput = input.toLowerCase();
        return options.stream()
            .filter(option -> option.toLowerCase().startsWith(lowerInput))
            .sorted()
            .collect(Collectors.toList());
    }
}

package de.eisboot.iceboat.model;

import org.bukkit.entity.Player;

import java.util.*;

/**
 * Verwaltet den aktuellen Status eines laufenden Rennens.
 * Speichert Spielerdaten, Zeiten, Positionen und Fortschritt.
 */
public class RaceState {
    
    private final Track track;
    private final Map<UUID, PlayerRaceData> playerData;
    private RaceStatus status;
    private long startTime;
    private int countdownSeconds;
    
    /**
     * Erstellt einen neuen Rennstatus.
     *
     * @param track Die Rennstrecke
     */
    public RaceState(Track track) {
        this.track = track;
        this.playerData = new HashMap<>();
        this.status = RaceStatus.WAITING;
        this.countdownSeconds = 0;
    }
    
    /**
     * Fügt einen Spieler zum Rennen hinzu.
     *
     * @param player Hinzuzufügender Spieler
     */
    public void addPlayer(Player player) {
        playerData.put(player.getUniqueId(), new PlayerRaceData(player.getUniqueId()));
    }
    
    /**
     * Entfernt einen Spieler aus dem Rennen.
     *
     * @param playerId UUID des Spielers
     */
    public void removePlayer(UUID playerId) {
        playerData.remove(playerId);
    }
    
    /**
     * Startet das Rennen.
     */
    public void startRace() {
        this.status = RaceStatus.RUNNING;
        this.startTime = System.currentTimeMillis();
        
        // Initialisiere alle Spielerdaten
        for (PlayerRaceData data : playerData.values()) {
            data.startTime = startTime;
        }
    }
    
    /**
     * Beendet das Rennen.
     */
    public void finishRace() {
        this.status = RaceStatus.FINISHED;
    }
    
    /**
     * Gibt die Spielerdaten für einen Spieler zurück.
     *
     * @param playerId UUID des Spielers
     * @return PlayerRaceData oder null
     */
    public PlayerRaceData getPlayerData(UUID playerId) {
        return playerData.get(playerId);
    }
    
    /**
     * Berechnet die aktuelle Position eines Spielers.
     *
     * @param playerId UUID des Spielers
     * @return Position (1 = Erster)
     */
    public int getPlayerPosition(UUID playerId) {
        PlayerRaceData targetData = playerData.get(playerId);
        if (targetData == null) return -1;
        
        int position = 1;
        for (PlayerRaceData data : playerData.values()) {
            if (data.playerId.equals(playerId)) continue;
            
            // Vergleiche Runden
            if (data.currentLap > targetData.currentLap) {
                position++;
            } else if (data.currentLap == targetData.currentLap) {
                // Gleiche Runde: Vergleiche Checkpoints
                if (data.lastCheckpoint > targetData.lastCheckpoint) {
                    position++;
                }
            }
        }
        
        return position;
    }
    
    /**
     * Gibt eine sortierte Liste aller Spieler nach Position zurück.
     *
     * @return Sortierte Liste von PlayerRaceData
     */
    public List<PlayerRaceData> getSortedPlayers() {
        List<PlayerRaceData> sorted = new ArrayList<>(playerData.values());
        sorted.sort((a, b) -> {
            // Sortiere nach Runden (absteigend)
            if (a.currentLap != b.currentLap) {
                return Integer.compare(b.currentLap, a.currentLap);
            }
            // Dann nach Checkpoints (absteigend)
            if (a.lastCheckpoint != b.lastCheckpoint) {
                return Integer.compare(b.lastCheckpoint, a.lastCheckpoint);
            }
            // Dann nach Zeit (aufsteigend)
            return Long.compare(a.getCurrentTime(), b.getCurrentTime());
        });
        return sorted;
    }
    
    // Getter
    public Track getTrack() {
        return track;
    }
    
    public Map<UUID, PlayerRaceData> getAllPlayerData() {
        return new HashMap<>(playerData);
    }
    
    public RaceStatus getStatus() {
        return status;
    }
    
    public void setStatus(RaceStatus status) {
        this.status = status;
    }
    
    public long getStartTime() {
        return startTime;
    }
    
    public int getCountdownSeconds() {
        return countdownSeconds;
    }
    
    public void setCountdownSeconds(int countdownSeconds) {
        this.countdownSeconds = countdownSeconds;
    }
    
    public int getPlayerCount() {
        return playerData.size();
    }
    
    /**
     * Enum für den Rennstatus.
     */
    public enum RaceStatus {
        WAITING,      // Warten auf Spieler
        COUNTDOWN,    // Countdown läuft
        RUNNING,      // Rennen läuft
        FINISHED      // Rennen beendet
    }
    
    /**
     * Innere Klasse für Spieler-spezifische Renndaten.
     */
    public static class PlayerRaceData {
        private final UUID playerId;
        private int currentLap;
        private int lastCheckpoint;
        private long startTime;
        private long finishTime;
        private long bestLapTime;
        private final List<Long> lapTimes;
        private boolean finished;
        private boolean isDrafting;
        private int boostTicksRemaining;
        
        public PlayerRaceData(UUID playerId) {
            this.playerId = playerId;
            this.currentLap = 1;
            this.lastCheckpoint = 0;
            this.lapTimes = new ArrayList<>();
            this.finished = false;
            this.isDrafting = false;
            this.boostTicksRemaining = 0;
        }
        
        /**
         * Markiert einen Checkpoint als passiert.
         *
         * @param checkpointNumber Nummer des Checkpoints
         */
        public void passCheckpoint(int checkpointNumber) {
            this.lastCheckpoint = checkpointNumber;
        }
        
        /**
         * Erhöht die Rundenzahl und speichert die Rundenzeit.
         */
        public void completeLap() {
            long lapTime = System.currentTimeMillis() - startTime;
            lapTimes.add(lapTime);
            
            if (bestLapTime == 0 || lapTime < bestLapTime) {
                bestLapTime = lapTime;
            }
            
            currentLap++;
            lastCheckpoint = 0;
        }
        
        /**
         * Markiert das Rennen als beendet für diesen Spieler.
         */
        public void finish() {
            this.finished = true;
            this.finishTime = System.currentTimeMillis();
        }
        
        /**
         * Gibt die aktuelle Rennzeit zurück.
         *
         * @return Zeit in Millisekunden
         */
        public long getCurrentTime() {
            if (finished) {
                return finishTime - startTime;
            }
            return System.currentTimeMillis() - startTime;
        }
        
        // Getter und Setter
        public UUID getPlayerId() {
            return playerId;
        }
        
        public int getCurrentLap() {
            return currentLap;
        }
        
        public void setCurrentLap(int currentLap) {
            this.currentLap = currentLap;
        }
        
        public int getLastCheckpoint() {
            return lastCheckpoint;
        }
        
        public long getBestLapTime() {
            return bestLapTime;
        }
        
        public List<Long> getLapTimes() {
            return new ArrayList<>(lapTimes);
        }
        
        public boolean isFinished() {
            return finished;
        }
        
        public boolean isDrafting() {
            return isDrafting;
        }
        
        public void setDrafting(boolean drafting) {
            isDrafting = drafting;
        }
        
        public int getBoostTicksRemaining() {
            return boostTicksRemaining;
        }
        
        public void setBoostTicksRemaining(int boostTicksRemaining) {
            this.boostTicksRemaining = boostTicksRemaining;
        }
    }
}

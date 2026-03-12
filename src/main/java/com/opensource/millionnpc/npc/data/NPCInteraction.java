package com.opensource.millionnpc.npc.data;

import org.bukkit.Bukkit;
import org.bukkit.Sound;
import org.bukkit.entity.Player;

public class NPCInteraction {
    
    public enum InteractionType {
        COMMAND,
        CONSOLE_COMMAND,
        MESSAGE,
        SOUND,
        TITLE,
        ACTIONBAR,
        SERVER_SWITCH
    }
    
    private final InteractionType type;
    private final String value;
    
    public NPCInteraction(InteractionType type, String value) {
        this.type = type;
        this.value = value;
    }
    
    public InteractionType getType() {
        return type;
    }
    
    public String getValue() {
        return value;
    }
    
    public void execute(Player player) {
        try {
            String parsed = value.replace("%player%", player.getName())
                                 .replace("%uuid%", player.getUniqueId().toString())
                                 .replace("&", "§");
            
            switch (type) {
                case COMMAND:
                    player.performCommand(parsed);
                    break;
                case CONSOLE_COMMAND:
                    Bukkit.getScheduler().runTask(Bukkit.getPluginManager().getPlugin("MillionNPC"), () -> {
                        try {
                            Bukkit.dispatchCommand(Bukkit.getConsoleSender(), parsed);
                        } catch(Exception e) {
                            player.sendMessage("§cFailed to execute command: " + e.getMessage());
                        }
                    });
                    break;
                case MESSAGE:
                    player.sendMessage(parsed);
                    break;
                case SOUND:
                    try {
                        String[] parts = parsed.split(" ");
                        Sound sound = Sound.valueOf(parts[0].toUpperCase().replace(" ", "_"));
                        float volume = parts.length > 1 ? Float.parseFloat(parts[1]) : 1.0f;
                        float pitch = parts.length > 2 ? Float.parseFloat(parts[2]) : 1.0f;
                        
                        if(volume < 0 || volume > 10) volume = 1.0f;
                        if(pitch < 0 || pitch > 2) pitch = 1.0f;
                        
                        player.playSound(player.getLocation(), sound, volume, pitch);
                    } catch (Exception e) {
                        player.sendMessage("§cInvalid sound: " + parsed);
                    }
                    break;
                case TITLE:
                    try {
                        String[] titleParts = parsed.split("\\|");
                        String title = titleParts.length > 0 ? titleParts[0].trim() : "";
                        String subtitle = titleParts.length > 1 ? titleParts[1].trim() : "";
                        int fadeIn = titleParts.length > 2 ? Integer.parseInt(titleParts[2].trim()) : 10;
                        int stay = titleParts.length > 3 ? Integer.parseInt(titleParts[3].trim()) : 70;
                        int fadeOut = titleParts.length > 4 ? Integer.parseInt(titleParts[4].trim()) : 20;
                        
                        if(fadeIn < 0) fadeIn = 10;
                        if(stay < 0) stay = 70;
                        if(fadeOut < 0) fadeOut = 20;
                        
                        player.sendTitle(title, subtitle, fadeIn, stay, fadeOut);
                    } catch(NumberFormatException e) {
                        player.sendMessage("§cInvalid title timing values");
                    }
                    break;
                case ACTIONBAR:
                    player.sendActionBar(parsed);
                    break;
                case SERVER_SWITCH:
                    player.sendMessage("§cServer switching requires proxy setup");
                    break;
            }
        } catch(Exception e) {
            player.sendMessage("§cError executing interaction: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    @Override
    public String toString() {
        return type.name() + ": " + value;
    }
}

package com.opensource.millionnpc.listeners;

import com.opensource.millionnpc.MillionNPC;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;

public class ChatListener implements Listener {
    
    private MillionNPC plugin;
    
    public ChatListener(MillionNPC plugin) {
        this.plugin = plugin;
    }
    
    @EventHandler(priority = EventPriority.LOWEST)
    public void onChat(AsyncPlayerChatEvent e) {
        Player player = e.getPlayer();
        
        if(plugin.getChatInputManager().isWaitingForInput(player)) {
            e.setCancelled(true);
            String message = e.getMessage();
            plugin.getChatInputManager().handleInput(player, message);
        }
    }
}

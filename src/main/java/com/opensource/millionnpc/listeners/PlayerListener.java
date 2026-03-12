package com.opensource.millionnpc.listeners;

import com.opensource.millionnpc.MillionNPC;
import com.opensource.millionnpc.gui.NPCEditorGUI;
import com.opensource.millionnpc.npc.NPC;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;

public class PlayerListener implements Listener {
    
    private final MillionNPC plugin;
    
    public PlayerListener(MillionNPC plugin) {
        this.plugin = plugin;
    }
    
    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        for (NPC npc : plugin.getNPCManager().getAllNPCs()) {
            if (npc.getLocation().getWorld() != null && 
                npc.getLocation().getWorld().equals(player.getWorld())) {
                plugin.getNPCManager().spawnNPC(npc, player);
            }
        }
    }
    
    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        for (NPC npc : plugin.getNPCManager().getAllNPCs()) {
            npc.removeViewer(event.getPlayer());
        }
    }
    
    @EventHandler
    public void onPlayerMove(PlayerMoveEvent event) {
        if (event.getFrom().getBlockX() == event.getTo().getBlockX() &&
            event.getFrom().getBlockY() == event.getTo().getBlockY() &&
            event.getFrom().getBlockZ() == event.getTo().getBlockZ()) return;
        
        Player player = event.getPlayer();
        int viewDistance = plugin.getConfig().getInt("settings.view-distance", 64);
        
        for (NPC npc : plugin.getNPCManager().getAllNPCs()) {
            if (npc.getLocation().getWorld() == null || 
                !npc.getLocation().getWorld().equals(player.getWorld())) continue;
            
            double distance = npc.getLocation().distance(player.getLocation());
            
            if (distance <= viewDistance && !npc.isViewing(player)) {
                plugin.getNPCManager().spawnNPC(npc, player);
            } else if (distance > viewDistance && npc.isViewing(player)) {
                plugin.getNPCManager().despawnNPC(npc, player);
            }
        }
    }
    
    @EventHandler
    public void onPlayerInteractEntity(PlayerInteractEntityEvent event) {
        Player player = event.getPlayer();
        Entity entity = event.getRightClicked();
        
        if(entity.hasMetadata("MillionNPC")) {
            String npcId = entity.getMetadata("MillionNPC").get(0).asString();
            NPC npc = plugin.getNPCManager().getNPC(npcId);
            
            if(npc != null) {
                event.setCancelled(true);
                plugin.getNPCManager().handleNPCClick(player, npc);
            }
        }
    }
}

package com.opensource.millionnpc.managers;

import com.opensource.millionnpc.MillionNPC;
import com.opensource.millionnpc.npc.NPC;
import com.opensource.millionnpc.npc.data.NPCData;
import com.opensource.millionnpc.npc.data.NPCInteraction;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.io.File;
import java.io.IOException;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class NPCManager {
    
    private final MillionNPC plugin;
    private final Map<String, NPC> npcs;
    private final Map<UUID, Long> clickCooldowns;
    private File npcsFile;
    
    public NPCManager(MillionNPC plugin) {
        this.plugin = plugin;
        this.npcs = new ConcurrentHashMap<>();
        this.clickCooldowns = new ConcurrentHashMap<>();
        this.npcsFile = new File(plugin.getDataFolder(), "npcs.yml");
    }
    
    public NPC createNPC(String id, String name, EntityType type, Location location) {
        if (npcs.containsKey(id)) return null;
        
        NPC npc = new NPC(id, new NPCData(name, type, location));
        npcs.put(id, npc);
        
        for (Player player : Bukkit.getOnlinePlayers()) {
            if (player.getWorld().equals(location.getWorld())) spawnNPC(npc, player);
        }
        return npc;
    }
    
    public boolean removeNPC(String id) {
        NPC npc = npcs.remove(id);
        if (npc != null) {
            for (UUID viewerId : new HashSet<>(npc.getViewers())) {
                Player viewer = Bukkit.getPlayer(viewerId);
                if (viewer != null) {
                    despawnNPC(npc, viewer);
                }
            }
            return true;
        }
        return false;
    }
    
    public NPC getNPC(String id) {
        return npcs.get(id);
    }
    
    public Collection<NPC> getAllNPCs() {
        return npcs.values();
    }
    
    public int getNextId() {
        int maxId = 0;
        for (String id : npcs.keySet()) {
            try {
                int numId = Integer.parseInt(id);
                if (numId > maxId) maxId = numId;
            } catch (NumberFormatException ignored) {}
        }
        return maxId + 1;
    }
    
    public NPC cloneNPC(NPC original, String newId, Location location) {
        if (npcs.containsKey(newId)) return null;
        
        NPCData clonedData = new NPCData(original.getName(), original.getType(), location.clone());
        clonedData.setSkin(original.getSkin());
        clonedData.setSkinTexture(original.getData().getSkinTexture());
        clonedData.setSkinSignature(original.getData().getSkinSignature());
        clonedData.setGlowing(original.isGlowing());
        clonedData.setShowName(original.getData().isShowName());
        clonedData.setInvulnerable(original.getData().isInvulnerable());
        clonedData.setHasGravity(original.getData().hasGravity());
        clonedData.setHelmet(original.getHelmet() != null ? original.getHelmet().clone() : null);
        clonedData.setChestplate(original.getChestplate() != null ? original.getChestplate().clone() : null);
        clonedData.setLeggings(original.getLeggings() != null ? original.getLeggings().clone() : null);
        clonedData.setBoots(original.getBoots() != null ? original.getBoots().clone() : null);
        clonedData.setMainHand(original.getMainHand() != null ? original.getMainHand().clone() : null);
        clonedData.setOffHand(original.getOffHand() != null ? original.getOffHand().clone() : null);
        clonedData.setCooldown(original.getCooldown());
        clonedData.setHologramLines(new ArrayList<>(original.getHologramLines()));
        
        for (NPCInteraction interaction : original.getInteractions()) {
            clonedData.getInteractions().add(new NPCInteraction(interaction.getType(), interaction.getValue()));
        }
        
        NPC clone = new NPC(newId, clonedData);
        npcs.put(newId, clone);
        
        for (Player player : Bukkit.getOnlinePlayers()) {
            if (player.getWorld().equals(location.getWorld())) spawnNPC(clone, player);
        }
        
        return clone;
    }
    
    public void spawnNPC(NPC npc, Player player) {
        if (npc.isViewing(player)) return;
        
        Location loc = npc.getLocation();
        if (loc.getWorld() == null || !loc.getWorld().equals(player.getWorld())) return;
        
        if (loc.distance(player.getLocation()) <= plugin.getConfig().getInt("settings.view-distance", 64)) {
            if(npc.getEntityInstance() == null) {
                com.opensource.millionnpc.npc.NPCSpawner.spawn(npc, plugin);
            }
            npc.addViewer(player);
        }
    }
    
    public void despawnNPC(NPC npc, Player player) {
        if (npc.isViewing(player)) {
            npc.removeViewer(player);
        }
        
        if(npc.getViewers().isEmpty() && npc.getEntityInstance() != null) {
            com.opensource.millionnpc.npc.NPCSpawner.despawn(npc);
        }
    }
    
    public void updateNPC(NPC npc) {
        com.opensource.millionnpc.npc.NPCSpawner.despawn(npc);
        
        Set<UUID> viewers = new HashSet<>(npc.getViewers());
        npc.getViewers().clear();
        
        for (UUID viewerId : viewers) {
            Player viewer = Bukkit.getPlayer(viewerId);
            if (viewer != null && viewer.isOnline()) {
                spawnNPC(npc, viewer);
            }
        }
    }
    
    public void handleNPCClick(Player player, NPC npc) {
        long now = System.currentTimeMillis();
        UUID uuid = player.getUniqueId();
        
        if (clickCooldowns.containsKey(uuid) && 
            now - clickCooldowns.get(uuid) < plugin.getConfig().getLong("interactions.click-cooldown", 500)) {
            return;
        }
        
        clickCooldowns.put(uuid, now);
        npc.handleInteraction(player);
    }
    
    public void removeAllNPCs() {
        for (NPC npc : new ArrayList<>(npcs.values())) {
            removeNPC(npc.getId());
        }
    }
    
    public void loadNPCs() {
        if (!npcsFile.exists()) return;
        
        FileConfiguration config = YamlConfiguration.loadConfiguration(npcsFile);
        ConfigurationSection npcsSection = config.getConfigurationSection("npcs");
        if (npcsSection == null) return;
        
        for (String id : npcsSection.getKeys(false)) {
            try {
                ConfigurationSection sec = npcsSection.getConfigurationSection(id);
                if (sec == null) continue;
                
                Location loc = (Location) sec.get("location");
                if (loc == null || loc.getWorld() == null) {
                    plugin.getLogger().warning("Skipping NPC " + id + ": invalid location");
                    continue;
                }
                
                EntityType entityType;
                try {
                    entityType = EntityType.valueOf(sec.getString("type", "VILLAGER"));
                } catch(IllegalArgumentException e) {
                    plugin.getLogger().warning("Invalid entity type for NPC " + id + ", using VILLAGER");
                    entityType = EntityType.VILLAGER;
                }
                
                NPC npc = createNPC(id, sec.getString("name", "NPC"), entityType, loc);
                if (npc == null) continue;
                
                if (sec.contains("skin")) npc.setSkin(sec.getString("skin"));
                if (sec.contains("skinTexture")) npc.getData().setSkinTexture(sec.getString("skinTexture"));
                if (sec.contains("skinSignature")) npc.getData().setSkinSignature(sec.getString("skinSignature"));
                
                npc.setGlowing(sec.getBoolean("glowing", false));
                npc.getData().setShowName(sec.getBoolean("showName", true));
                npc.getData().setInvulnerable(sec.getBoolean("invulnerable", true));
                npc.getData().setHasGravity(sec.getBoolean("hasGravity", true));
                
                if (sec.contains("equipment.helmet")) npc.setHelmet((ItemStack) sec.get("equipment.helmet"));
                if (sec.contains("equipment.chestplate")) npc.setChestplate((ItemStack) sec.get("equipment.chestplate"));
                if (sec.contains("equipment.leggings")) npc.setLeggings((ItemStack) sec.get("equipment.leggings"));
                if (sec.contains("equipment.boots")) npc.setBoots((ItemStack) sec.get("equipment.boots"));
                if (sec.contains("equipment.mainhand")) npc.setMainHand((ItemStack) sec.get("equipment.mainhand"));
                if (sec.contains("equipment.offhand")) npc.setOffHand((ItemStack) sec.get("equipment.offhand"));
                
                if (sec.contains("cooldown")) npc.setCooldown(sec.getInt("cooldown"));
                if (sec.contains("hologram")) npc.setHologramLines(sec.getStringList("hologram"));
                
                if (sec.contains("interactions")) {
                    for (String interaction : sec.getStringList("interactions")) {
                        String[] parts = interaction.split(":", 2);
                        if (parts.length == 2) {
                            try {
                                npc.addInteraction(new NPCInteraction(
                                    NPCInteraction.InteractionType.valueOf(parts[0]), parts[1]));
                            } catch(IllegalArgumentException e) {
                                plugin.getLogger().warning("Invalid interaction type in NPC " + id + ": " + parts[0]);
                            }
                        }
                    }
                }
            } catch (Exception e) {
                plugin.getLogger().warning("Failed to load NPC: " + id);
                e.printStackTrace();
            }
        }
    }
    
    public void saveNPCs() {
        try {
            File backupFile = new File(plugin.getDataFolder(), "npcs.yml.backup");
            if(npcsFile.exists()) {
                java.nio.file.Files.copy(npcsFile.toPath(), backupFile.toPath(), 
                    java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            }
        } catch(Exception e) {
            plugin.getLogger().warning("Failed to create backup: " + e.getMessage());
        }
        
        FileConfiguration config = new YamlConfiguration();
        
        for (Map.Entry<String, NPC> entry : npcs.entrySet()) {
            String path = "npcs." + entry.getKey();
            NPC npc = entry.getValue();
            
            config.set(path + ".name", npc.getName());
            config.set(path + ".type", npc.getType().name());
            config.set(path + ".location", npc.getLocation());
            config.set(path + ".glowing", npc.isGlowing());
            config.set(path + ".showName", npc.getData().isShowName());
            config.set(path + ".invulnerable", npc.getData().isInvulnerable());
            config.set(path + ".hasGravity", npc.getData().hasGravity());
            
            if (npc.getSkin() != null) config.set(path + ".skin", npc.getSkin());
            if (npc.getData().getSkinTexture() != null) config.set(path + ".skinTexture", npc.getData().getSkinTexture());
            if (npc.getData().getSkinSignature() != null) config.set(path + ".skinSignature", npc.getData().getSkinSignature());
            
            if (npc.getHelmet() != null) config.set(path + ".equipment.helmet", npc.getHelmet());
            if (npc.getChestplate() != null) config.set(path + ".equipment.chestplate", npc.getChestplate());
            if (npc.getLeggings() != null) config.set(path + ".equipment.leggings", npc.getLeggings());
            if (npc.getBoots() != null) config.set(path + ".equipment.boots", npc.getBoots());
            if (npc.getMainHand() != null) config.set(path + ".equipment.mainhand", npc.getMainHand());
            if (npc.getOffHand() != null) config.set(path + ".equipment.offhand", npc.getOffHand());
            
            if (npc.getCooldown() > 0) config.set(path + ".cooldown", npc.getCooldown());
            if (!npc.getHologramLines().isEmpty()) config.set(path + ".hologram", npc.getHologramLines());
            
            List<String> interactions = new ArrayList<>();
            for (NPCInteraction i : npc.getInteractions()) {
                interactions.add(i.getType().name() + ":" + i.getValue());
            }
            if (!interactions.isEmpty()) config.set(path + ".interactions", interactions);
        }
        
        try {
            config.save(npcsFile);
        } catch (IOException e) {
            plugin.getLogger().severe("Failed to save NPCs!");
            e.printStackTrace();
        }
    }
}

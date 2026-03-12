package com.opensource.millionnpc.npc;

import com.opensource.millionnpc.npc.data.NPCData;
import com.opensource.millionnpc.npc.data.NPCInteraction;
import org.bukkit.Location;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.*;

public class NPC {
    
    private final String id;
    private final UUID uuid;
    private NPCData data;
    private final Set<UUID> viewers;
    private Object entityInstance;
    private final Map<UUID, Long> playerCooldowns;
    private final List<Object> hologramEntities;
    
    public NPC(String id, NPCData data) {
        this.id = id;
        this.uuid = UUID.randomUUID();
        this.data = data;
        this.viewers = new HashSet<>();
        this.playerCooldowns = new HashMap<>();
        this.hologramEntities = new ArrayList<>();
    }
    
    public String getId() { return id; }
    public UUID getUUID() { return uuid; }
    public NPCData getData() { return data; }
    public void setData(NPCData data) { this.data = data; }
    public Location getLocation() { return data.getLocation(); }
    public void setLocation(Location location) { data.setLocation(location); }
    public String getName() { return data.getName(); }
    public void setName(String name) { data.setName(name); }
    public EntityType getType() { return data.getType(); }
    public void setType(EntityType type) { data.setType(type); }
    public String getSkin() { return data.getSkin(); }
    public void setSkin(String skin) { data.setSkin(skin); }
    public boolean isGlowing() { return data.isGlowing(); }
    public void setGlowing(boolean glowing) { data.setGlowing(glowing); }
    public ItemStack getHelmet() { return data.getHelmet(); }
    public void setHelmet(ItemStack helmet) { data.setHelmet(helmet); }
    public ItemStack getChestplate() { return data.getChestplate(); }
    public void setChestplate(ItemStack chestplate) { data.setChestplate(chestplate); }
    public ItemStack getLeggings() { return data.getLeggings(); }
    public void setLeggings(ItemStack leggings) { data.setLeggings(leggings); }
    public ItemStack getBoots() { return data.getBoots(); }
    public void setBoots(ItemStack boots) { data.setBoots(boots); }
    public ItemStack getMainHand() { return data.getMainHand(); }
    public void setMainHand(ItemStack mainHand) { data.setMainHand(mainHand); }
    public ItemStack getOffHand() { return data.getOffHand(); }
    public void setOffHand(ItemStack offHand) { data.setOffHand(offHand); }
    public List<NPCInteraction> getInteractions() { return data.getInteractions(); }
    public Set<UUID> getViewers() { return viewers; }
    public Object getEntityInstance() { return entityInstance; }
    public void setEntityInstance(Object entityInstance) { this.entityInstance = entityInstance; }
    public int getCooldown() { return data.getCooldown(); }
    public void setCooldown(int cooldown) { data.setCooldown(cooldown); }
    public List<String> getHologramLines() { return data.getHologramLines(); }
    public void setHologramLines(List<String> lines) { data.setHologramLines(lines); }
    public List<Object> getHologramEntities() { return hologramEntities; }
    
    public void addInteraction(NPCInteraction interaction) {
        data.getInteractions().add(interaction);
    }
    
    public void removeInteraction(int index) {
        if (index >= 0 && index < data.getInteractions().size()) data.getInteractions().remove(index);
    }
    
    public void addViewer(Player player) {
        viewers.add(player.getUniqueId());
    }
    
    public void removeViewer(Player player) {
        viewers.remove(player.getUniqueId());
    }
    
    public boolean isViewing(Player player) {
        return viewers.contains(player.getUniqueId());
    }
    
    public void handleInteraction(Player player) {
        if (data.getCooldown() > 0) {
            long now = System.currentTimeMillis();
            UUID playerId = player.getUniqueId();
            
            if (playerCooldowns.containsKey(playerId)) {
                long lastClick = playerCooldowns.get(playerId);
                long remaining = (data.getCooldown() * 1000L) - (now - lastClick);
                
                if (remaining > 0) {
                    player.sendMessage("§cPlease wait " + (remaining / 1000) + " seconds");
                    return;
                }
            }
            
            playerCooldowns.put(playerId, now);
        }
        
        for (NPCInteraction interaction : data.getInteractions()) {
            interaction.execute(player);
        }
    }
}

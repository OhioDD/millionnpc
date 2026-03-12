package com.opensource.millionnpc.npc.data;

import org.bukkit.Location;
import org.bukkit.entity.EntityType;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;

public class NPCData {
    
    private String name;
    private EntityType type;
    private Location location;
    private String skin;
    private String skinTexture;
    private String skinSignature;
    private boolean glowing;
    private String glowColor;
    private boolean showName;
    private ItemStack helmet;
    private ItemStack chestplate;
    private ItemStack leggings;
    private ItemStack boots;
    private ItemStack mainHand;
    private ItemStack offHand;
    private List<NPCInteraction> interactions;
    private String pose;
    private boolean invulnerable;
    private boolean hasAI;
    private boolean hasGravity;
    private int cooldown;
    private List<String> hologramLines;
    
    public NPCData(String name, EntityType type, Location location) {
        this.name = name;
        this.type = type;
        this.location = location;
        this.glowing = false;
        this.glowColor = "WHITE";
        this.showName = true;
        this.interactions = new ArrayList<>();
        this.pose = "STANDING";
        this.invulnerable = true;
        this.hasAI = false;
        this.hasGravity = true;
        this.cooldown = 0;
        this.hologramLines = new ArrayList<>();
    }
    
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public EntityType getType() { return type; }
    public void setType(EntityType type) { this.type = type; }
    public Location getLocation() { return location; }
    public void setLocation(Location location) { this.location = location; }
    public String getSkin() { return skin; }
    public void setSkin(String skin) { this.skin = skin; }
    public String getSkinTexture() { return skinTexture; }
    public void setSkinTexture(String skinTexture) { this.skinTexture = skinTexture; }
    public String getSkinSignature() { return skinSignature; }
    public void setSkinSignature(String skinSignature) { this.skinSignature = skinSignature; }
    public boolean isGlowing() { return glowing; }
    public void setGlowing(boolean glowing) { this.glowing = glowing; }
    public String getGlowColor() { return glowColor; }
    public void setGlowColor(String glowColor) { this.glowColor = glowColor; }
    public boolean isShowName() { return showName; }
    public void setShowName(boolean showName) { this.showName = showName; }
    public ItemStack getHelmet() { return helmet; }
    public void setHelmet(ItemStack helmet) { this.helmet = helmet; }
    public ItemStack getChestplate() { return chestplate; }
    public void setChestplate(ItemStack chestplate) { this.chestplate = chestplate; }
    public ItemStack getLeggings() { return leggings; }
    public void setLeggings(ItemStack leggings) { this.leggings = leggings; }
    public ItemStack getBoots() { return boots; }
    public void setBoots(ItemStack boots) { this.boots = boots; }
    public ItemStack getMainHand() { return mainHand; }
    public void setMainHand(ItemStack mainHand) { this.mainHand = mainHand; }
    public ItemStack getOffHand() { return offHand; }
    public void setOffHand(ItemStack offHand) { this.offHand = offHand; }
    public List<NPCInteraction> getInteractions() { return interactions; }
    public void setInteractions(List<NPCInteraction> interactions) { this.interactions = interactions; }
    public String getPose() { return pose; }
    public void setPose(String pose) { this.pose = pose; }
    public boolean isInvulnerable() { return invulnerable; }
    public void setInvulnerable(boolean invulnerable) { this.invulnerable = invulnerable; }
    public boolean hasAI() { return hasAI; }
    public void setHasAI(boolean hasAI) { this.hasAI = hasAI; }
    public boolean hasGravity() { return hasGravity; }
    public void setHasGravity(boolean hasGravity) { this.hasGravity = hasGravity; }
    public int getCooldown() { return cooldown; }
    public void setCooldown(int cooldown) { this.cooldown = cooldown; }
    public List<String> getHologramLines() { return hologramLines; }
    public void setHologramLines(List<String> hologramLines) { this.hologramLines = hologramLines; }
}

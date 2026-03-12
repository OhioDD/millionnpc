package com.opensource.millionnpc.npc;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.*;
import org.bukkit.inventory.EntityEquipment;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.SkullMeta;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.profile.PlayerProfile;
import org.bukkit.profile.PlayerTextures;

import java.net.MalformedURLException;
import java.net.URL;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class NPCSpawner {
    
    private static final String STEVE_TEXTURE_URL = "https://textures.minecraft.net/texture/84cee44e98d947672125f50f826e72a5591b93f8e851e9897c37b4a5ee8ab562";
    private static final Pattern URL_PATTERN = Pattern.compile("\"url\"\\s*:\\s*\"([^\"]+)\"");
    
    public static void spawn(NPC npc, org.bukkit.plugin.Plugin plugin) {
        Location loc = npc.getLocation();
        if(loc == null || loc.getWorld() == null) {
            plugin.getLogger().warning("Cannot spawn NPC " + npc.getId() + ": location or world is null");
            return;
        }
        
        despawn(npc);
        
        try {
            if(npc.getType() == EntityType.ARMOR_STAND) {
                spawnArmorStand(npc, plugin, loc);
            } else {
                spawnEntity(npc, plugin, loc);
            }
            
            if(!npc.getHologramLines().isEmpty()) {
                spawnHologram(npc, plugin);
            }
        } catch(Exception e) {
            plugin.getLogger().severe("Failed to spawn NPC " + npc.getId() + ": " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    private static void spawnArmorStand(NPC npc, org.bukkit.plugin.Plugin plugin, Location loc) {
        ArmorStand stand = (ArmorStand) loc.getWorld().spawnEntity(loc, EntityType.ARMOR_STAND);
        stand.setCustomName(npc.getName().replace("&", "§"));
        stand.setCustomNameVisible(npc.getData().isShowName());
        stand.setGravity(npc.getData().hasGravity());
        stand.setInvulnerable(npc.getData().isInvulnerable());
        stand.setVisible(true);
        stand.setBasePlate(false);
        stand.setArms(true);
        stand.setCollidable(false);
        
        if(npc.isGlowing()) {
            stand.setGlowing(true);
        }
        
        EntityEquipment eq = stand.getEquipment();
        if(eq != null) {
            if(npc.getHelmet() != null) {
                eq.setHelmet(npc.getHelmet());
            } else {
                ItemStack head = new ItemStack(Material.PLAYER_HEAD);
                SkullMeta skullMeta = (SkullMeta) head.getItemMeta();
                
                if(skullMeta != null) {
                    if(npc.getData().getSkinTexture() != null && !npc.getData().getSkinTexture().isEmpty()) {
                        try {
                            applySkinToSkull(skullMeta, npc.getData().getSkinTexture(), plugin);
                        } catch(Exception e) {
                            plugin.getLogger().warning("Failed to apply custom skin for NPC " + npc.getId() + ", using Steve skin");
                            setSteveSkin(skullMeta);
                        }
                    } else {
                        setSteveSkin(skullMeta);
                    }
                    head.setItemMeta(skullMeta);
                }
                
                eq.setHelmet(head);
            }
            
            if(npc.getChestplate() != null) {
                eq.setChestplate(npc.getChestplate());
            } else {
                eq.setChestplate(new ItemStack(Material.LEATHER_CHESTPLATE));
            }
            
            if(npc.getLeggings() != null) {
                eq.setLeggings(npc.getLeggings());
            } else {
                eq.setLeggings(new ItemStack(Material.LEATHER_LEGGINGS));
            }
            
            if(npc.getBoots() != null) {
                eq.setBoots(npc.getBoots());
            } else {
                eq.setBoots(new ItemStack(Material.LEATHER_BOOTS));
            }
            
            if(npc.getMainHand() != null) eq.setItemInMainHand(npc.getMainHand());
            if(npc.getOffHand() != null) eq.setItemInOffHand(npc.getOffHand());
        }
        
        stand.setMetadata("MillionNPC", new FixedMetadataValue(plugin, npc.getId()));
        npc.setEntityInstance(stand);
    }
    
    private static void applySkinToSkull(SkullMeta skullMeta, String textureValue, org.bukkit.plugin.Plugin plugin) throws Exception {
        PlayerProfile profile = Bukkit.createPlayerProfile(UUID.randomUUID(), "NPC");
        PlayerTextures textures = profile.getTextures();
        
        String decoded = new String(java.util.Base64.getDecoder().decode(textureValue));
        
        Matcher matcher = URL_PATTERN.matcher(decoded);
        if(!matcher.find()) {
            throw new Exception("Could not find URL in texture data");
        }
        
        String urlStr = matcher.group(1);
        if(urlStr == null || urlStr.isEmpty()) {
            throw new Exception("Texture URL is empty");
        }
        
        textures.setSkin(new URL(urlStr));
        profile.setTextures(textures);
        skullMeta.setOwnerProfile(profile);
    }
    
    private static void spawnEntity(NPC npc, org.bukkit.plugin.Plugin plugin, Location loc) {
        LivingEntity entity = (LivingEntity) loc.getWorld().spawnEntity(loc, npc.getType());
        entity.setCustomName(npc.getName().replace("&", "§"));
        entity.setCustomNameVisible(npc.getData().isShowName());
        entity.setGravity(npc.getData().hasGravity());
        entity.setInvulnerable(npc.getData().isInvulnerable());
        entity.setAI(false);
        entity.setSilent(true);
        
        if(npc.isGlowing()) {
            entity.setGlowing(true);
        }
        
        EntityEquipment eq = entity.getEquipment();
        if(eq != null) {
            if(npc.getHelmet() != null) eq.setHelmet(npc.getHelmet());
            if(npc.getChestplate() != null) eq.setChestplate(npc.getChestplate());
            if(npc.getLeggings() != null) eq.setLeggings(npc.getLeggings());
            if(npc.getBoots() != null) eq.setBoots(npc.getBoots());
            if(npc.getMainHand() != null) eq.setItemInMainHand(npc.getMainHand());
            if(npc.getOffHand() != null) eq.setItemInOffHand(npc.getOffHand());
        }
        
        entity.setMetadata("MillionNPC", new FixedMetadataValue(plugin, npc.getId()));
        npc.setEntityInstance(entity);
    }
    
    private static void setSteveSkin(SkullMeta skullMeta) {
        try {
            PlayerProfile profile = Bukkit.createPlayerProfile(UUID.randomUUID(), "Steve");
            PlayerTextures textures = profile.getTextures();
            textures.setSkin(new URL(STEVE_TEXTURE_URL));
            profile.setTextures(textures);
            skullMeta.setOwnerProfile(profile);
        } catch(MalformedURLException e) {
            e.printStackTrace();
        }
    }
    
    public static void despawn(NPC npc) {
        if(npc.getEntityInstance() != null && npc.getEntityInstance() instanceof Entity) {
            ((Entity) npc.getEntityInstance()).remove();
            npc.setEntityInstance(null);
        }
        
        despawnHologram(npc);
    }
    
    public static void spawnHologram(NPC npc, org.bukkit.plugin.Plugin plugin) {
        despawnHologram(npc);
        
        if(npc.getHologramLines().isEmpty()) {
            return;
        }
        
        Location loc = npc.getLocation();
        if(loc == null || loc.getWorld() == null) {
            plugin.getLogger().warning("Cannot spawn hologram for NPC " + npc.getId() + ": location or world is null");
            return;
        }
        
        try {
            Location holoLoc = loc.clone().add(0, 2.3, 0);
            
            for(int i = 0; i < npc.getHologramLines().size(); i++) {
                String line = npc.getHologramLines().get(i);
                Location lineLoc = holoLoc.clone().subtract(0, i * 0.25, 0);
                
                ArmorStand stand = (ArmorStand) lineLoc.getWorld().spawnEntity(lineLoc, EntityType.ARMOR_STAND);
                stand.setVisible(false);
                stand.setGravity(false);
                stand.setCustomName(line.replace("&", "§"));
                stand.setCustomNameVisible(true);
                stand.setMarker(true);
                stand.setInvulnerable(true);
                stand.setCollidable(false);
                stand.setMetadata("MillionNPC_Hologram", new FixedMetadataValue(plugin, npc.getId()));
                
                npc.getHologramEntities().add(stand);
            }
        } catch(Exception e) {
            plugin.getLogger().severe("Failed to spawn hologram for NPC " + npc.getId() + ": " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    public static void despawnHologram(NPC npc) {
        for(Object obj : npc.getHologramEntities()) {
            if(obj instanceof Entity) {
                try {
                    ((Entity) obj).remove();
                } catch(Exception e) {
                    // Entity might already be removed
                }
            }
        }
        npc.getHologramEntities().clear();
    }
}


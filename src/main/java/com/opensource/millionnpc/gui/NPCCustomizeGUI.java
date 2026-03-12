package com.opensource.millionnpc.gui;

import com.opensource.millionnpc.MillionNPC;
import com.opensource.millionnpc.npc.NPC;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.List;

public class NPCCustomizeGUI {
    
    private MillionNPC plugin;
    private NPC npc;
    private Player player;
    
    public NPCCustomizeGUI(MillionNPC plugin, NPC npc, Player player) {
        this.plugin = plugin;
        this.npc = npc;
        this.player = player;
    }
    
    public void open() {
        Inventory inv = Bukkit.createInventory(null, 54, ChatColor.DARK_GRAY + "Customize: " + npc.getName());
        
        ItemStack skin = new ItemStack(Material.PLAYER_HEAD);
        ItemMeta skinMeta = skin.getItemMeta();
        skinMeta.setDisplayName(ChatColor.AQUA + "Change Skin");
        List<String> skinLore = new ArrayList<>();
        skinLore.add(ChatColor.GRAY + "Set skin from username");
        if(npc.getSkin() != null) {
            skinLore.add(ChatColor.GRAY + "Current: " + ChatColor.WHITE + npc.getSkin());
        }
        skinLore.add("");
        skinLore.add(ChatColor.GREEN + "Click to change");
        skinMeta.setLore(skinLore);
        skin.setItemMeta(skinMeta);
        
        ItemStack typeLabel = new ItemStack(Material.NAME_TAG);
        ItemMeta typeMeta = typeLabel.getItemMeta();
        typeMeta.setDisplayName(ChatColor.YELLOW + "Entity Type");
        List<String> typeLore = new ArrayList<>();
        typeLore.add(ChatColor.GRAY + "Current: " + ChatColor.WHITE + npc.getType().name());
        typeLore.add("");
        typeLore.add(ChatColor.GRAY + "Select type below:");
        typeMeta.setLore(typeLore);
        typeLabel.setItemMeta(typeMeta);
        
        ItemStack villager = new ItemStack(Material.EMERALD);
        ItemMeta villMeta = villager.getItemMeta();
        villMeta.setDisplayName(ChatColor.GREEN + "Villager");
        List<String> villLore = new ArrayList<>();
        villLore.add(ChatColor.GRAY + "Human-like NPC (default)");
        if(npc.getType() == EntityType.VILLAGER) {
            villLore.add(ChatColor.GREEN + "✓ Currently selected");
        }
        villMeta.setLore(villLore);
        villager.setItemMeta(villMeta);
        
        ItemStack zombie = new ItemStack(Material.ZOMBIE_HEAD);
        ItemMeta zombieMeta = zombie.getItemMeta();
        zombieMeta.setDisplayName(ChatColor.GREEN + "Zombie");
        List<String> zombieLore = new ArrayList<>();
        zombieLore.add(ChatColor.GRAY + "Zombie entity");
        if(npc.getType() == EntityType.ZOMBIE) {
            zombieLore.add(ChatColor.GREEN + "✓ Currently selected");
        }
        zombieMeta.setLore(zombieLore);
        zombie.setItemMeta(zombieMeta);
        
        ItemStack skeleton = new ItemStack(Material.SKELETON_SKULL);
        ItemMeta skelMeta = skeleton.getItemMeta();
        skelMeta.setDisplayName(ChatColor.WHITE + "Skeleton");
        List<String> skelLore = new ArrayList<>();
        skelLore.add(ChatColor.GRAY + "Skeleton entity");
        if(npc.getType() == EntityType.SKELETON) {
            skelLore.add(ChatColor.GREEN + "✓ Currently selected");
        }
        skelMeta.setLore(skelLore);
        skeleton.setItemMeta(skelMeta);
        
        ItemStack piglin = new ItemStack(Material.GOLD_INGOT);
        ItemMeta pigMeta = piglin.getItemMeta();
        pigMeta.setDisplayName(ChatColor.GOLD + "Piglin");
        List<String> pigLore = new ArrayList<>();
        pigLore.add(ChatColor.GRAY + "Piglin entity");
        if(npc.getType() == EntityType.PIGLIN) {
            pigLore.add(ChatColor.GREEN + "✓ Currently selected");
        }
        pigMeta.setLore(pigLore);
        piglin.setItemMeta(pigMeta);
        
        ItemStack pillager = new ItemStack(Material.CROSSBOW);
        ItemMeta pillMeta = pillager.getItemMeta();
        pillMeta.setDisplayName(ChatColor.DARK_GRAY + "Pillager");
        List<String> pillLore = new ArrayList<>();
        pillLore.add(ChatColor.GRAY + "Pillager entity");
        if(npc.getType() == EntityType.PILLAGER) {
            pillLore.add(ChatColor.GREEN + "✓ Currently selected");
        }
        pillMeta.setLore(pillLore);
        pillager.setItemMeta(pillMeta);
        
        ItemStack witch = new ItemStack(Material.POTION);
        ItemMeta witchMeta = witch.getItemMeta();
        witchMeta.setDisplayName(ChatColor.DARK_PURPLE + "Witch");
        List<String> witchLore = new ArrayList<>();
        witchLore.add(ChatColor.GRAY + "Witch entity");
        if(npc.getType() == EntityType.WITCH) {
            witchLore.add(ChatColor.GREEN + "✓ Currently selected");
        }
        witchMeta.setLore(witchLore);
        witch.setItemMeta(witchMeta);
        
        ItemStack enderman = new ItemStack(Material.ENDER_PEARL);
        ItemMeta enderMeta = enderman.getItemMeta();
        enderMeta.setDisplayName(ChatColor.DARK_PURPLE + "Enderman");
        List<String> enderLore = new ArrayList<>();
        enderLore.add(ChatColor.GRAY + "Enderman entity");
        if(npc.getType() == EntityType.ENDERMAN) {
            enderLore.add(ChatColor.GREEN + "✓ Currently selected");
        }
        enderMeta.setLore(enderLore);
        enderman.setItemMeta(enderMeta);
        
        ItemStack creeper = new ItemStack(Material.CREEPER_HEAD);
        ItemMeta creeperMeta = creeper.getItemMeta();
        creeperMeta.setDisplayName(ChatColor.GREEN + "Creeper");
        List<String> creeperLore = new ArrayList<>();
        creeperLore.add(ChatColor.GRAY + "Creeper entity");
        if(npc.getType() == EntityType.CREEPER) {
            creeperLore.add(ChatColor.GREEN + "✓ Currently selected");
        }
        creeperMeta.setLore(creeperLore);
        creeper.setItemMeta(creeperMeta);
        
        ItemStack ironGolem = new ItemStack(Material.IRON_BLOCK);
        ItemMeta golemMeta = ironGolem.getItemMeta();
        golemMeta.setDisplayName(ChatColor.GRAY + "Iron Golem");
        List<String> golemLore = new ArrayList<>();
        golemLore.add(ChatColor.GRAY + "Iron Golem entity");
        if(npc.getType() == EntityType.IRON_GOLEM) {
            golemLore.add(ChatColor.GREEN + "✓ Currently selected");
        }
        golemMeta.setLore(golemLore);
        ironGolem.setItemMeta(golemMeta);
        
        ItemStack armorStand = new ItemStack(Material.ARMOR_STAND);
        ItemMeta asMeta = armorStand.getItemMeta();
        asMeta.setDisplayName(ChatColor.WHITE + "Armor Stand");
        List<String> asLore = new ArrayList<>();
        asLore.add(ChatColor.GRAY + "Armor stand (legacy)");
        if(npc.getType() == EntityType.ARMOR_STAND) {
            asLore.add(ChatColor.GREEN + "✓ Currently selected");
        }
        asMeta.setLore(asLore);
        armorStand.setItemMeta(asMeta);
        
        ItemStack equip = new ItemStack(Material.DIAMOND_CHESTPLATE);
        ItemMeta equipMeta = equip.getItemMeta();
        equipMeta.setDisplayName(ChatColor.LIGHT_PURPLE + "Equipment");
        List<String> equipLore = new ArrayList<>();
        equipLore.add(ChatColor.GRAY + "Manage armor & items");
        equipLore.add("");
        equipLore.add(ChatColor.GREEN + "Click to open");
        equipMeta.setLore(equipLore);
        equip.setItemMeta(equipMeta);
        
        ItemStack back = new ItemStack(Material.ARROW);
        ItemMeta backMeta = back.getItemMeta();
        backMeta.setDisplayName(ChatColor.GRAY + "Back");
        back.setItemMeta(backMeta);
        
        inv.setItem(4, skin);
        inv.setItem(13, typeLabel);
        inv.setItem(19, villager);
        inv.setItem(20, zombie);
        inv.setItem(21, skeleton);
        inv.setItem(22, piglin);
        inv.setItem(23, pillager);
        inv.setItem(24, witch);
        inv.setItem(25, enderman);
        inv.setItem(28, creeper);
        inv.setItem(29, ironGolem);
        inv.setItem(30, armorStand);
        inv.setItem(40, equip);
        inv.setItem(49, back);
        
        ItemStack glass = new ItemStack(Material.GRAY_STAINED_GLASS_PANE);
        ItemMeta glassMeta = glass.getItemMeta();
        glassMeta.setDisplayName(" ");
        glass.setItemMeta(glassMeta);
        
        for(int i = 0; i < 54; i++) {
            if(inv.getItem(i) == null) {
                inv.setItem(i, glass);
            }
        }
        
        player.openInventory(inv);
    }
}

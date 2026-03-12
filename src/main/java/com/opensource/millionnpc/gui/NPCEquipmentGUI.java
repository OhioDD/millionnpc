package com.opensource.millionnpc.gui;

import com.opensource.millionnpc.MillionNPC;
import com.opensource.millionnpc.npc.NPC;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.List;

public class NPCEquipmentGUI {
    
    private MillionNPC plugin;
    private NPC npc;
    private Player player;
    
    public NPCEquipmentGUI(MillionNPC plugin, NPC npc, Player player) {
        this.plugin = plugin;
        this.npc = npc;
        this.player = player;
    }
    
    public void open() {
        Inventory inv = Bukkit.createInventory(null, 45, ChatColor.DARK_GRAY + "Equipment: " + npc.getName());
        
        ItemStack helmet = new ItemStack(Material.DIAMOND_HELMET);
        ItemMeta helmetMeta = helmet.getItemMeta();
        helmetMeta.setDisplayName(ChatColor.AQUA + "Helmet");
        List<String> helmetLore = new ArrayList<>();
        helmetLore.add(ChatColor.GRAY + "Hold item and click");
        if(npc.getHelmet() != null) {
            helmetLore.add(ChatColor.GRAY + "Current: " + ChatColor.WHITE + npc.getHelmet().getType().name());
        }
        helmetLore.add("");
        helmetLore.add(ChatColor.GREEN + "Left-click: Set");
        helmetLore.add(ChatColor.RED + "Right-click: Remove");
        helmetMeta.setLore(helmetLore);
        helmet.setItemMeta(helmetMeta);
        
        ItemStack chest = new ItemStack(Material.DIAMOND_CHESTPLATE);
        ItemMeta chestMeta = chest.getItemMeta();
        chestMeta.setDisplayName(ChatColor.AQUA + "Chestplate");
        List<String> chestLore = new ArrayList<>();
        chestLore.add(ChatColor.GRAY + "Hold item and click");
        if(npc.getChestplate() != null) {
            chestLore.add(ChatColor.GRAY + "Current: " + ChatColor.WHITE + npc.getChestplate().getType().name());
        }
        chestLore.add("");
        chestLore.add(ChatColor.GREEN + "Left-click: Set");
        chestLore.add(ChatColor.RED + "Right-click: Remove");
        chestMeta.setLore(chestLore);
        chest.setItemMeta(chestMeta);
        
        ItemStack legs = new ItemStack(Material.DIAMOND_LEGGINGS);
        ItemMeta legsMeta = legs.getItemMeta();
        legsMeta.setDisplayName(ChatColor.AQUA + "Leggings");
        List<String> legsLore = new ArrayList<>();
        legsLore.add(ChatColor.GRAY + "Hold item and click");
        if(npc.getLeggings() != null) {
            legsLore.add(ChatColor.GRAY + "Current: " + ChatColor.WHITE + npc.getLeggings().getType().name());
        }
        legsLore.add("");
        legsLore.add(ChatColor.GREEN + "Left-click: Set");
        legsLore.add(ChatColor.RED + "Right-click: Remove");
        legsMeta.setLore(legsLore);
        legs.setItemMeta(legsMeta);
        
        ItemStack boots = new ItemStack(Material.DIAMOND_BOOTS);
        ItemMeta bootsMeta = boots.getItemMeta();
        bootsMeta.setDisplayName(ChatColor.AQUA + "Boots");
        List<String> bootsLore = new ArrayList<>();
        bootsLore.add(ChatColor.GRAY + "Hold item and click");
        if(npc.getBoots() != null) {
            bootsLore.add(ChatColor.GRAY + "Current: " + ChatColor.WHITE + npc.getBoots().getType().name());
        }
        bootsLore.add("");
        bootsLore.add(ChatColor.GREEN + "Left-click: Set");
        bootsLore.add(ChatColor.RED + "Right-click: Remove");
        bootsMeta.setLore(bootsLore);
        boots.setItemMeta(bootsMeta);
        
        ItemStack mainHand = new ItemStack(Material.DIAMOND_SWORD);
        ItemMeta mainMeta = mainHand.getItemMeta();
        mainMeta.setDisplayName(ChatColor.YELLOW + "Main Hand");
        List<String> mainLore = new ArrayList<>();
        mainLore.add(ChatColor.GRAY + "Hold item and click");
        if(npc.getMainHand() != null) {
            mainLore.add(ChatColor.GRAY + "Current: " + ChatColor.WHITE + npc.getMainHand().getType().name());
        }
        mainLore.add("");
        mainLore.add(ChatColor.GREEN + "Left-click: Set");
        mainLore.add(ChatColor.RED + "Right-click: Remove");
        mainMeta.setLore(mainLore);
        mainHand.setItemMeta(mainMeta);
        
        ItemStack offHand = new ItemStack(Material.SHIELD);
        ItemMeta offMeta = offHand.getItemMeta();
        offMeta.setDisplayName(ChatColor.YELLOW + "Off Hand");
        List<String> offLore = new ArrayList<>();
        offLore.add(ChatColor.GRAY + "Hold item and click");
        if(npc.getOffHand() != null) {
            offLore.add(ChatColor.GRAY + "Current: " + ChatColor.WHITE + npc.getOffHand().getType().name());
        }
        offLore.add("");
        offLore.add(ChatColor.GREEN + "Left-click: Set");
        offLore.add(ChatColor.RED + "Right-click: Remove");
        offMeta.setLore(offLore);
        offHand.setItemMeta(offMeta);
        
        ItemStack back = new ItemStack(Material.ARROW);
        ItemMeta backMeta = back.getItemMeta();
        backMeta.setDisplayName(ChatColor.GRAY + "Back");
        back.setItemMeta(backMeta);
        
        inv.setItem(10, helmet);
        inv.setItem(19, chest);
        inv.setItem(28, legs);
        inv.setItem(37, boots);
        inv.setItem(14, mainHand);
        inv.setItem(23, offHand);
        inv.setItem(40, back);
        
        ItemStack glass = new ItemStack(Material.GRAY_STAINED_GLASS_PANE);
        ItemMeta glassMeta = glass.getItemMeta();
        glassMeta.setDisplayName(" ");
        glass.setItemMeta(glassMeta);
        
        for(int i = 0; i < 45; i++) {
            if(inv.getItem(i) == null) {
                inv.setItem(i, glass);
            }
        }
        
        player.openInventory(inv);
    }
}

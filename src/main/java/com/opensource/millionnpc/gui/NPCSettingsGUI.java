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

public class NPCSettingsGUI {
    
    private MillionNPC plugin;
    private NPC npc;
    private Player player;
    
    public NPCSettingsGUI(MillionNPC plugin, NPC npc, Player player) {
        this.plugin = plugin;
        this.npc = npc;
        this.player = player;
    }
    
    public void open() {
        Inventory inv = Bukkit.createInventory(null, 45, ChatColor.DARK_GRAY + "Settings: " + npc.getName());
        
        ItemStack glow = new ItemStack(npc.isGlowing() ? Material.GLOWSTONE : Material.GLOWSTONE_DUST);
        ItemMeta glowMeta = glow.getItemMeta();
        glowMeta.setDisplayName(ChatColor.YELLOW + "Glowing Effect");
        List<String> glowLore = new ArrayList<>();
        glowLore.add(ChatColor.GRAY + "Status: " + (npc.isGlowing() ? ChatColor.GREEN + "ON" : ChatColor.RED + "OFF"));
        glowLore.add("");
        glowLore.add(ChatColor.GREEN + "Click to toggle");
        glowMeta.setLore(glowLore);
        glow.setItemMeta(glowMeta);
        
        ItemStack showName = new ItemStack(npc.getData().isShowName() ? Material.NAME_TAG : Material.PAPER);
        ItemMeta nameMeta = showName.getItemMeta();
        nameMeta.setDisplayName(ChatColor.WHITE + "Show Name");
        List<String> nameLore = new ArrayList<>();
        nameLore.add(ChatColor.GRAY + "Status: " + (npc.getData().isShowName() ? ChatColor.GREEN + "ON" : ChatColor.RED + "OFF"));
        nameLore.add("");
        nameLore.add(ChatColor.GREEN + "Click to toggle");
        nameMeta.setLore(nameLore);
        showName.setItemMeta(nameMeta);
        
        ItemStack immortal = new ItemStack(npc.getData().isInvulnerable() ? Material.TOTEM_OF_UNDYING : Material.SKELETON_SKULL);
        ItemMeta immortalMeta = immortal.getItemMeta();
        immortalMeta.setDisplayName(ChatColor.GOLD + "Immortal");
        List<String> immortalLore = new ArrayList<>();
        immortalLore.add(ChatColor.GRAY + "NPC cannot be killed");
        immortalLore.add(ChatColor.GRAY + "Status: " + (npc.getData().isInvulnerable() ? ChatColor.GREEN + "ON" : ChatColor.RED + "OFF"));
        immortalLore.add("");
        immortalLore.add(ChatColor.GREEN + "Click to toggle");
        immortalMeta.setLore(immortalLore);
        immortal.setItemMeta(immortalMeta);
        
        ItemStack cooldown = new ItemStack(Material.CLOCK);
        ItemMeta cdMeta = cooldown.getItemMeta();
        cdMeta.setDisplayName(ChatColor.AQUA + "Click Cooldown");
        List<String> cdLore = new ArrayList<>();
        cdLore.add(ChatColor.GRAY + "Current: " + ChatColor.WHITE + npc.getCooldown() + " seconds");
        cdLore.add("");
        cdLore.add(ChatColor.GREEN + "Click to change");
        cdMeta.setLore(cdLore);
        cooldown.setItemMeta(cdMeta);
        
        ItemStack gravity = new ItemStack(npc.getData().hasGravity() ? Material.ANVIL : Material.FEATHER);
        ItemMeta gravMeta = gravity.getItemMeta();
        gravMeta.setDisplayName(ChatColor.GRAY + "Gravity");
        List<String> gravLore = new ArrayList<>();
        gravLore.add(ChatColor.GRAY + "Status: " + (npc.getData().hasGravity() ? ChatColor.GREEN + "ON" : ChatColor.RED + "OFF"));
        gravLore.add("");
        gravLore.add(ChatColor.GREEN + "Click to toggle");
        gravMeta.setLore(gravLore);
        gravity.setItemMeta(gravMeta);
        
        ItemStack back = new ItemStack(Material.ARROW);
        ItemMeta backMeta = back.getItemMeta();
        backMeta.setDisplayName(ChatColor.GRAY + "Back");
        back.setItemMeta(backMeta);
        
        inv.setItem(11, glow);
        inv.setItem(13, showName);
        inv.setItem(15, immortal);
        inv.setItem(20, cooldown);
        inv.setItem(24, gravity);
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

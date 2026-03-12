package com.opensource.millionnpc;

import com.opensource.millionnpc.commands.NPCCommand;
import com.opensource.millionnpc.listeners.ChatListener;
import com.opensource.millionnpc.listeners.PlayerListener;
import com.opensource.millionnpc.managers.ChatInputManager;
import com.opensource.millionnpc.managers.NPCManager;
import com.opensource.millionnpc.managers.SkinManager;
import org.bukkit.plugin.java.JavaPlugin;

public class MillionNPC extends JavaPlugin {
    
    private static MillionNPC instance;
    private NPCManager npcManager;
    private SkinManager skinManager;
    private ChatInputManager chatInputManager;
    
    @Override
    public void onEnable() {
        instance = this;
        saveDefaultConfig();
        
        this.skinManager = new SkinManager(this);
        this.npcManager = new NPCManager(this);
        this.chatInputManager = new ChatInputManager(this);
        
        getCommand("npc").setExecutor(new NPCCommand(this));
        
        getServer().getPluginManager().registerEvents(new PlayerListener(this), this);
        getServer().getPluginManager().registerEvents(new com.opensource.millionnpc.listeners.GUIListener(this), this);
        getServer().getPluginManager().registerEvents(new ChatListener(this), this);
        getServer().getPluginManager().registerEvents(chatInputManager, this);
        
        npcManager.loadNPCs();
        
        getLogger().info("MillionNPC enabled! Use /npc to get started");
    }
    
    @Override
    public void onDisable() {
        if (npcManager != null) {
            npcManager.saveNPCs();
            npcManager.removeAllNPCs();
        }
    }
    
    public static MillionNPC getInstance() {
        return instance;
    }
    
    public NPCManager getNPCManager() {
        return npcManager;
    }
    
    public SkinManager getSkinManager() {
        return skinManager;
    }
    
    public ChatInputManager getChatInputManager() {
        return chatInputManager;
    }
}

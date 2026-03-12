package com.opensource.millionnpc.managers;

import com.opensource.millionnpc.MillionNPC;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonArray;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

public class SkinManager {
    
    private final MillionNPC plugin;
    private final Map<String, SkinData> skinCache;
    private final Map<String, Long> rateLimitMap;
    private static final long RATE_LIMIT_MS = 1000;
    
    public SkinManager(MillionNPC plugin) {
        this.plugin = plugin;
        this.skinCache = new HashMap<>();
        this.rateLimitMap = new HashMap<>();
    }
    
    public CompletableFuture<SkinData> getSkin(String username) {
        if(username == null || username.trim().isEmpty()) {
            return CompletableFuture.completedFuture(null);
        }
        
        String key = username.trim().toLowerCase();
        
        if (skinCache.containsKey(key)) {
            return CompletableFuture.completedFuture(skinCache.get(key));
        }
        
        long now = System.currentTimeMillis();
        if(rateLimitMap.containsKey(key)) {
            long lastRequest = rateLimitMap.get(key);
            if(now - lastRequest < RATE_LIMIT_MS) {
                plugin.getLogger().warning("Rate limited skin request for: " + username);
                return CompletableFuture.completedFuture(null);
            }
        }
        rateLimitMap.put(key, now);
        
        return CompletableFuture.supplyAsync(() -> {
            try {
                String uuid = getUUIDFromUsername(username.trim());
                if(uuid == null) {
                    plugin.getLogger().warning("Could not find UUID for: " + username);
                    return null;
                }
                
                SkinData skinData = getSkinFromUUID(uuid);
                if(skinData != null) {
                    skinCache.put(key, skinData);
                    plugin.getLogger().info("Successfully fetched skin for: " + username);
                }
                return skinData;
            } catch (Exception e) {
                plugin.getLogger().warning("Failed to fetch skin for " + username + ": " + e.getMessage());
                e.printStackTrace();
                return null;
            }
        }).orTimeout(10, TimeUnit.SECONDS).exceptionally(ex -> {
            plugin.getLogger().warning("Skin fetch timeout for: " + username);
            return null;
        });
    }
    
    private String getUUIDFromUsername(String username) throws Exception {
        HttpURLConnection conn = null;
        BufferedReader reader = null;
        
        try {
            String apiUrl = "https://api.mojang.com/users/profiles/minecraft/" + username;
            conn = (HttpURLConnection) new URL(apiUrl).openConnection();
            conn.setRequestMethod("GET");
            conn.setConnectTimeout(5000);
            conn.setReadTimeout(5000);
            conn.setRequestProperty("User-Agent", "MillionNPC/1.0");
            
            int responseCode = conn.getResponseCode();
            if(responseCode != 200) {
                plugin.getLogger().warning("UUID fetch failed with code " + responseCode + " for: " + username);
                return null;
            }
            
            reader = new BufferedReader(new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8));
            StringBuilder response = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                response.append(line);
            }
            
            String jsonStr = response.toString();
            if(jsonStr.isEmpty()) {
                plugin.getLogger().warning("Empty response from UUID API for: " + username);
                return null;
            }
            
            JsonObject json = JsonParser.parseString(jsonStr).getAsJsonObject();
            if(!json.has("id")) {
                plugin.getLogger().warning("No ID in UUID response for: " + username);
                return null;
            }
            
            return json.get("id").getAsString();
        } finally {
            if(reader != null) {
                try { reader.close(); } catch(Exception ignored) {}
            }
            if(conn != null) {
                conn.disconnect();
            }
        }
    }
    
    private SkinData getSkinFromUUID(String uuid) throws Exception {
        HttpURLConnection conn = null;
        BufferedReader reader = null;
        
        try {
            String profileUrl = "https://sessionserver.mojang.com/session/minecraft/profile/" + uuid + "?unsigned=false";
            conn = (HttpURLConnection) new URL(profileUrl).openConnection();
            conn.setRequestMethod("GET");
            conn.setConnectTimeout(5000);
            conn.setReadTimeout(5000);
            conn.setRequestProperty("User-Agent", "MillionNPC/1.0");
            
            int responseCode = conn.getResponseCode();
            if(responseCode != 200) {
                plugin.getLogger().warning("Skin fetch failed with code " + responseCode + " for UUID: " + uuid);
                return null;
            }
            
            reader = new BufferedReader(new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8));
            StringBuilder response = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                response.append(line);
            }
            
            String jsonStr = response.toString();
            if(jsonStr.isEmpty()) {
                plugin.getLogger().warning("Empty response from skin API for UUID: " + uuid);
                return null;
            }
            
            JsonObject json = JsonParser.parseString(jsonStr).getAsJsonObject();
            JsonArray properties = json.getAsJsonArray("properties");
            
            if(properties == null || properties.size() == 0) {
                plugin.getLogger().warning("No properties in skin response for UUID: " + uuid);
                return null;
            }
            
            JsonObject textureProperty = properties.get(0).getAsJsonObject();
            if(!textureProperty.has("value")) {
                plugin.getLogger().warning("No value in texture property for UUID: " + uuid);
                return null;
            }
            
            String value = textureProperty.get("value").getAsString();
            String signature = textureProperty.has("signature") ? textureProperty.get("signature").getAsString() : "";
            
            return new SkinData(value, signature);
        } finally {
            if(reader != null) {
                try { reader.close(); } catch(Exception ignored) {}
            }
            if(conn != null) {
                conn.disconnect();
            }
        }
    }
    
    public void clearCache() {
        skinCache.clear();
        rateLimitMap.clear();
    }
    
    public static class SkinData {
        private final String value;
        private final String signature;
        
        public SkinData(String value, String signature) {
            this.value = value;
            this.signature = signature;
        }
        
        public String getValue() {
            return value;
        }
        
        public String getSignature() {
            return signature;
        }
    }
}

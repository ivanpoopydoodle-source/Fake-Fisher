package com.example.discordbot;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.io.FileReader;
import java.io.FileWriter;
import java.lang.reflect.Type;
import java.util.HashMap;
import java.util.Map;

public class ClaimStorage {
    private static final String FILE_PATH = "daily_claims.json";

    private Map<String, Long> lastClaimMap; // userId -> lastClaimTime (epoch millis)

    private Gson gson = new Gson();

    public ClaimStorage() {
        load();
    }

    private void load() {
        try (FileReader reader = new FileReader(FILE_PATH)) {
            Type type = new TypeToken<HashMap<String, Long>>(){}.getType();
            lastClaimMap = gson.fromJson(reader, type);
            if (lastClaimMap == null) lastClaimMap = new HashMap<>();
        } catch (Exception e) {
            lastClaimMap = new HashMap<>(); // file not found or error  start fresh
        }
    }

    public void save() {
        try (FileWriter writer = new FileWriter(FILE_PATH)) {
            gson.toJson(lastClaimMap, writer);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public Long getLastClaim(String userId) {
        return lastClaimMap.get(userId);
    }

    public void setLastClaim(String userId, long timestamp) {
        lastClaimMap.put(userId, timestamp);
        save();
    }
}

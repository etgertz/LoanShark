package com.example.loanshark;

public enum Crop {
    KWIKKELP(5, 1, "kwik_kelp_stage_"),
    FIRECORAL(20, 3, "fire_coral_stage_"),
    PEARL(50, 6, "pearl_stage_");

    int cost;
    int growthTime;
    String assetPrefix;

    Crop(int cost, int growthTime, String assetPrefix){
        this.cost = cost;
        this.growthTime = growthTime;
        this.assetPrefix = assetPrefix;
    }
}
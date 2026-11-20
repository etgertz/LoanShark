package com.example.loanshark;
/*
    Enum: Crop

    Description:
    Defines the available crop types and their associated properties

    Values:
    KWIKKELP, FIRECORAL, PEARL

    Properties:
    - cost: Cost to plant crop
    - growthTime: Number of days after planted until harvestable
    - assetPrefix: Prefix used to determine correct sprite for crop

    Used By:
    GardenPlot, GameState, GardenFragment
 */
public enum Crop{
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
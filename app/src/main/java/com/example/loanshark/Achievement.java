package com.example.loanshark;

/*
    Class: SoundManager

    Description:
    Manages loading and playing of all game sounds

    Responsibilities:
    - Load sound effects
    - Play sound effects

    Called by:
    - All game fragment classes
    - MainActivity
 */
public enum Achievement {
    CLOSE_CALL("Close_call", "close_call_", "Survive the encounter with the loan shark with 30 sand dollars or less to your name."),
    CLUTCHING_PEARLS("Clutching_pearls", "clutching_pearls_", "Plant, harvest and sell 2 pearls in a single 15 day run."),
    HOLDING_OUT("Holding_out", "holding_out_", "Fill all 10 inventory slots with produce."),
    PADDED_POCKETS("Padded_pockets","padded_pockets_", "End day 15 with over 675 sand dollars in your wallet."),
    SPEEDRUNNER("Speedrunner", "speedrunner_", "Complete all 15 days, and survive the encounter with the loan shark in under 3 minutes.");

    String title;
    String description;
    String assetPrefix;

    Achievement(String title, String assetPrefix, String description){
        this.title = title;
        this.assetPrefix = assetPrefix;
        this.description = description;
    }
}

package com.example.loanshark;

/*
    Enum: Achievement

    Description:
    Defines the available achievement types and their associated properties

    Values:
    CLOSE_CALL, CLUTCHING_PEARLS, HOLDING_OUT, PADDED_POCKETS, SPEEDRUNNER

    Properties:
    - title: Title of Achievement
    - description: Description of how achievement is earned
    - assetPrefix: Prefix used to determine correct sprite for achievement based on status

    Used By:
    GameState, ConfrontationFragment, MarketFragment, AchievementManager, AchievementFragment
 */
public enum Achievement {
    CLOSE_CALL("Close Call", "close_call_", "Survive the encounter with the loan shark with 30 sand dollars or less to your name."),
    CLUTCHING_PEARLS("Clutching Pearls", "clutching_pearls_", "Plant, harvest and sell 2 pearls in a single 15 day run."),
    HOLDING_OUT("Holding Out", "holding_out_", "Fill all 10 inventory slots with produce."),
    PADDED_POCKETS("Padded Pockets","padded_pockets_", "End day 15 with over 675 sand dollars in your wallet."),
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

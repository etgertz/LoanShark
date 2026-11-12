package com.example.loanshark;

import android.content.Context;
import android.content.SharedPreferences;

/*
    Class: AchievementManager

    Description:
    Manages loading and saving of all achievements

    Responsibilities:
    - Load achievements status
    - Save achievements status

    Called by:
    - GameState
    - MarketFragment
 */
public class AchievementManager {
    private SharedPreferences sharedPreferences;

    /*
        Constructor. Initializes the class sharedPreferences variable
        Input: context: Android Context (MainActivity)
        Output: Initialized AchievementManager Object
        Called by: GameState constructor
        Calls: MainActivity.getSharedPreferences()
     */
    public AchievementManager(Context context) {
        sharedPreferences = context.getSharedPreferences("Achievements", Context.MODE_PRIVATE);

    }

    /*
        Stores a boolean value under the string associated with the Achievement name indicating completion status
        Input:
        - type: Achievement enum representing the assignment
        - complete: completion status of achievement to save
        Output: none
        Called by:
            MarketFragment.onClick(), GameState.getInventorySpace(), GameState.sellPearls(),
            GameState.checkPaddedPockets(), GameState.stopTimer(),
        Calls:
            SharedPreferences.edit(), SharedPreferences.Editor.puBoolean(), SharedPreferences.Editor.apply()
    */
    public void saveAchievement(Achievement type, boolean complete){
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putBoolean(type.name(), complete);
        editor.apply();
    }

    /*
        Returns the boolean values stored under the string associate with the achievement name
        Input:
        - type: Achievement enum representing the achievement to get status of
        Output: boolean value stored, or false if no value has been stored yet
        Called by: AchievementFragment.onViewCreated()
        Calls: SharedPreferences.getBoolean()
     */
    public boolean getAchievementStatus(Achievement type){
        return sharedPreferences.getBoolean(type.name(), false);
    }
}

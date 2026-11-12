package com.example.loanshark;

import android.content.Context;
import android.content.SharedPreferences;
import java.util.Arrays;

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
public class GameState{
    AchievementManager am;
    private SharedPreferences sharedPreferences;
    private final int STARTING_MONEY=715;

    private int wallet;
    private int[] inventory;
    private int inventorySize;
    private GardenPlot plots[];
    private int quota;
    private int day;
    private boolean won;
    private boolean plantingTurn;
    private long startTime;
    private long gameDuration;
    private int pearlsSold;

    /*
        Constructor.
        Input:
        Output:
        Called by:
        Calls:
     */
    public GameState(Context context){
        inventorySize = 10;

        sharedPreferences = context.getSharedPreferences("Highscore", Context.MODE_PRIVATE);
        am = new AchievementManager(context);
        plots = new GardenPlot[7];

        //instantiate everything else
        reset();
    }

    /*
        Returns
        Input:
        Output:
        Called by:
        Calls:
     */
    public int getInventorySpace(){
        int count=0;
        for (int i : inventory) {
            count += i;
        }

        //calculate remaining space
        count = inventorySize - count;

        //track achievement if necessary
        if(count==0){
            am.saveAchievement(Achievement.HOLDING_OUT, true);
        }

        return count;
    }

    /*
        Returns the maximum inventory capacity.
        Input: None
        Output: Maximum inventory size (int)
        Called by: [calling methods]
        Calls: None
     */
    public int getInventorySize(){
        return inventorySize;
    }

    /*
        Returns
        Input:
        Output:
        Called by:
        Calls:
     */
    public void walletAdd(int amount){
        wallet += amount;
    }

    /*
        Returns
        Input:
        Output:
        Called by:
        Calls:
     */
    public void walletSubtract(int amount){
        wallet -= amount;
    }

    /*
        Returns
        Input:
        Output:
        Called by:
        Calls:
     */
    public int getWallet(){
        return wallet;
    }

    /*
        Returns
        Input:
        Output:
        Called by:
        Calls:
     */
    //only takes in itemNum since harvest is one at a time
    public void inventoryAdd(int itemNum){
        //increase count by 1
        inventory[itemNum] += 1;
    }

    /*
        Returns
        Input:
        Output:
        Called by:
        Calls:
     */
    //player can sell multiple at a time
    public void inventorySubtract(int itemNum, int amount){
        inventory[itemNum] -= amount;
        if(itemNum == 2){
            pearlsSold+=amount;
            if(pearlsSold>=2){
                am.saveAchievement(Achievement.CLUTCHING_PEARLS, true);
            }
        }
    }

    /*
        Returns
        Input:
        Output:
        Called by:
        Calls:
     */
    public int getInventoryAmount(int id){
        return inventory[id];
    }

    /*
        Returns
        Input:
        Output:
        Called by:
        Calls:
     */
    public GardenPlot[] getPlots(){
        return plots;
    }

    /*
        Returns
        Input:
        Output:
        Called by:
        Calls:
     */
    public void setPlots(GardenPlot[] plots){
        this.plots = plots;
    }

    /*
        Returns
        Input:
        Output:
        Called by:
        Calls:
     */
    public AchievementManager getAchievementManager(){
        return am;
    }

    /*
        Returns
        Input:
        Output:
        Called by:
        Calls:
     */
    public int getDay(){
        return day;
    }

    /*
        Returns
        Input:
        Output:
        Called by:
        Calls:
     */
    public void checkPaddedPockets(){
        if(wallet>=675){
            am.saveAchievement(Achievement.PADDED_POCKETS, true);
        }
    }

    /*
        Returns
        Input:
        Output:
        Called by:
        Calls:
     */
    public void nextDay(){
        day++;
        for(GardenPlot plot: plots){
            if(!plot.isEmpty()){
                plot.grow();
            }
        }
    }

    /*
        Returns
        Input:
        Output:
        Called by:
        Calls:
     */
    public int getQuota(){
        return quota;
    }

    /*
        Returns
        Input:
        Output:
        Called by:
        Calls:
    */
    public void setQuota(int quota){
        this.quota = quota;
    }

    /*
        Returns
        Input:
        Output:
        Called by:
        Calls:
     */
    public boolean hasWon(){
        return won;
    }

    /*
        Returns
        Input:
        Output:
        Called by:
        Calls:
     */
    public void playerWon(){
        won = true;
    }

    /*
        Returns
        Input:
        Output:
        Called by:
        Calls:
     */
    public boolean isPlantingTurn(){
        return plantingTurn;
    }

    /*
        Returns
        Input:
        Output:
        Called by:
        Calls:
     */
    public void setPlantingTurn(boolean val){
        plantingTurn = val;
    }

    /*
        Returns
        Input:
        Output:
        Called by:
        Calls:
     */
    public void reset(){
        //starting money
        wallet = STARTING_MONEY;
        inventory = new int[3];
        won = false;
        day=14;
        quota = 450;
        plantingTurn = true;
        pearlsSold=0;

        //game timer for achievement
        startTime = 0;
        gameDuration = 0;


        //initialize all crops in inventory to 0
        Arrays.fill(inventory, 0);

        //initialize all garden plots
        plots[0] = new GardenPlot(Crop.KWIKKELP);
        plots[1] = new GardenPlot(Crop.KWIKKELP);
        plots[2] = new GardenPlot(Crop.KWIKKELP);
        plots[3] = new GardenPlot(Crop.KWIKKELP);
        plots[4] = new GardenPlot(Crop.FIRECORAL);
        plots[5] = new GardenPlot(Crop.FIRECORAL);
        plots[6] = new GardenPlot(Crop.PEARL);

        //may be in wrong place
        startTimer();
    }

    /*
        Returns
        Input:
        Output:
        Called by:
        Calls:
     */
    public int getHighscore(){
            return sharedPreferences.getInt("score", 0);
    }

    /*
        Returns
        Input:
        Output:
        Called by:
        Calls:
     */
    public void setHighscore(int score){
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putInt("score", score);
        editor.apply();
    }

    /*
        Returns
        Input:
        Output:
        Called by:
        Calls:
     */
    public void startTimer(){
        startTime = System.currentTimeMillis();
    }

    /*
        Returns
        Input:
        Output:
        Called by:
        Calls:
     */
    public void pauseTimer(){
        gameDuration += System.currentTimeMillis() - startTime;
        startTime = System.currentTimeMillis();
    }

    /*
        Returns
        Input:
        Output:
        Called by:
        Calls:
     */
    public void stopTimer(){
        gameDuration += System.currentTimeMillis() - startTime;
        if(gameDuration <= 180000 && won){
            am.saveAchievement(Achievement.SPEEDRUNNER, true);
        }
        startTime = 0;
        gameDuration = 0;
    }
}

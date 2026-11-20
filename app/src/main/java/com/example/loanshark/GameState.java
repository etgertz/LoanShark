package com.example.loanshark;

import android.content.Context;
import android.content.SharedPreferences;
import java.util.Arrays;

/*
    Class: GameState

    Description:
    Manages all main game state information

    Responsibilities:
    - Provide getters and setters for game state information
    - Store highscores
    - Initialize and reset game data per playthrough
    - Perform checks for appropriate achievement completions

    Called by:
    - All game fragment classes
    - MainActivity
 */
public class GameState{
    AchievementManager am;
    private SharedPreferences sharedPreferences;
    private final int STARTING_MONEY=15;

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
        Constructor. Initializes class variables including achievement manager and sharedPreferences
        Input: context: Android Context (MainActivity)
        Output: Initialized GameState object
        Called by: MainActivity.onCreate()
        Calls: Context.getSharedPreferences(), reset()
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
        Returns count of remaining inventory slots, and tracks completing of padded pockets achievement
        Input: None
        Output: (int) number of empty inventory slots
        Called by: GardenFragment.update(), GardenFragment.onPlotClicked
        Calls: AchievementManager.saveAchievement()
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
        Adds amount passed to the wallet value
        Input: amount: value to be added to wallet
        Output: None
        Called by: MarketFragment.sell()
        Calls: None
     */
    public void walletAdd(int amount){
        wallet += amount;
    }

    /*
        Subtracts amount passed from the wallet value
        Input:amount: value to be added to wallet
        Output: None
        Called by: MarketFragment.onClick(), GardenFragment.onPlotClicked(), ConfrontationFragment.run()
        Calls: None
     */
    public void walletSubtract(int amount){
        wallet -= amount;
    }

    /*
        Returns wallet value
        Input: None
        Output: wallet value
        Called by:
            MarketFragment.onViewCreated(), GardenFragment.update(), GameOverFragment.win(), ConfrontationFragment.onTouch(), MarketFragment.onClick()
            GardenFragment.onPlotClicked(), ConfrontationFragment.draw(), ConfrontationFragment.run()
        Calls: None
     */
    public int getWallet(){
        return wallet;
    }

    /*
        Adds 1 item to inventory array based on item number passed
        Input: itemNum: index in array corresponding to item type
        Output: None
        Called by: GardenFragment.onPlotClicked()
        Calls: None
     */
    //only takes in itemNum since harvest is one at a time
    public void inventoryAdd(int itemNum){
        //increase count by 1
        inventory[itemNum] += 1;
    }

    /*
        Subtracts given amount of item from inventory array based on item number passed. Also tracks clutching pearls achievement
        Input:
            itemNum - index in array corresponding to item type
            amount - number of that item to be removed from inventory
        Output: None
        Called by: MarketFragment.sell()
        Calls: AchievementManager.saveAchievement()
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
        Returns amount of specified item currently in player inventory
        Input: itemNum: index in array corresponding to item type
        Output: number of items in inventory corresponding to the itemNum passed
        Called by: MarketFragment.incrementSaleOfItem(), MarketFragment.update(),
        Calls: None
     */
    public int getInventoryAmount(int itemNum){
        return inventory[itemNum];
    }

    /*
        Returns reference to this class' array of GardenPlot objects
        Input: None
        Output: Array of GardenPlot items held by this class
        Called by: GardenFragment.onViewCreated()
        Calls: None
     */
    public GardenPlot[] getPlots(){
        return plots;
    }

    /*
        Updates plots array to reference of GardenPlot objects passed
        Input: plots: array of GardenPlots
        Output: None
        Called by: GardenFragment.onDestroyView()
        Calls: None
     */
    public void setPlots(GardenPlot[] plots){
        this.plots = plots;
    }

    /*
        Returns reference to this class' AchievementManager object
        Input: None
        Output: AchievementManager object held by this class
        Called by: AchievementFragment.onViewCreated()
        Calls: None
     */
    public AchievementManager getAchievementManager(){
        return am;
    }

    /*
        Returns current day
        Input: None
        Output: (int) current day
        Called by: MarketFragment.onViewCreated(), GardenFragment.onViewCreated(), MarketFragment.onClick(), GardenFragment.onClick()
        Calls: None
     */
    public int getDay(){
        return day;
    }

    /*
        Check if conditions for padded pockets achievement have been met
        Input: None
        Output: None
        Called by: MarketFragment.onClick()
        Calls: AchievementManager.saveAchievement()
     */
    public void checkPaddedPockets(){
        if(wallet>=675){
            am.saveAchievement(Achievement.PADDED_POCKETS, true);
        }
    }

    /*
        Increments day counter and grows all plots with crops
        Input: None
        Output: None
        Called by: GardenFragment.onClick()
        Calls: GardenPlot.isEmpty(), GardenPlot.grow()
     */
    public void nextDay(){
        day++;
        for(GardenPlot plot: plots){
            if(!plot.isEmpty()){
                //automatically handles prevention of further growth to harvestable crops
                plot.grow();
            }
        }
    }

    /*
        Returns current quota value
        Input: None
        Output: (int) quota value
        Called by:
            GardenFragment.onViewCreated(), MarketFragment.onViewCreated(), ConfrontationFragment.draw(),
            MarketFragment.onClick(), ConfrontationFragment.run()
        Calls: None
     */
    public int getQuota(){
        return quota;
    }

    /*
        Sets quota value to value passed
        Input: quota - new quota value
        Output: None
        Called by: None
        Calls: None
    */
    public void setQuota(int quota){
        this.quota = quota;
    }

    /*
        Returns boolean indicating whether the player has won
        Input: None
        Output: (boolean) whether player has won
        Called by: GameOverFragment.onViewCreated()
        Calls: None
     */
    public boolean hasWon(){
        return won;
    }

    /*
        Sets won boolean value to true
        Input: None
        Output: None
        Called by: ConfrontationFragment.run(), MarketFragment.onClick()
        Calls: None
     */
    public void playerWon(){
        won = true;
    }

    /*
        Returns boolean value indicating whether it is currently the planting turn
        Input: None
        Output: (boolean) whether it is the planting turn
        Called by: GardenFragment.onViewCreated(), GardenFragment.update(), GardenFragment.onClick(), GardenFragment.onPlotClicked()
        Calls: None
     */
    public boolean isPlantingTurn(){
        return plantingTurn;
    }

    /*
        Updates plantingTurn variable to value passed
        Input: val - boolean indicating whether it is the planting turn
        Output: None
        Called by: GardenFragment.onClick()
        Calls: None
     */
    public void setPlantingTurn(boolean val){
        plantingTurn = val;
    }

    /*
        Resets all class variables related to non-persistent game data back to start of game values
        Input: None
        Output: None
        Called by: GameOverFragment.onClick(), GameState constructor
        Calls: Arrays.fill(), startTimer()
     */
    public void reset(){
        //starting money
        wallet = STARTING_MONEY;
        inventory = new int[3];
        won = false;
        day=1;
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

        startTimer();
    }

    /*
        Returns current high score stored
        Input: None
        Output: (int) highest score achieved that has been stored
        Called by: GameOverFragment.lose(), GameOverFragment.win()
        Calls: SharedPreferences.getInt()
     */
    public int getHighscore(){
            return sharedPreferences.getInt("score", 0);
    }

    /*
        Stores passed score as the current highscore
        Input: score - value of highscore to be stored
        Output: None
        Called by: GameOverFragment.win()
        Calls: SharedPreferences.edit(), SharedPreferences.Editor.putInt(), SharedPreferences.Editor.apply()
     */
    public void setHighscore(int score){
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putInt("score", score);
        editor.apply();
    }

    /*
        Sets the timer startTime to current system time
        Input: None
        Output: None
        Called by: TitleFragment.onClick(), MainActivity.onResume(), reset()
        Calls: System.currentTimeMillis()
     */
    public void startTimer(){
        startTime = System.currentTimeMillis();
    }

    /*
        Adds time elapsed since timer start to current gameplay duration
        Input: None
        Output: None
        Called by: MainActivity.onPause()
        Calls: System.currentTimeMillis()
     */
    public void pauseTimer(){
        gameDuration += System.currentTimeMillis() - startTime;
    }

    /*
        Add time elapsed since timer start to current gameplay duration and checks for completion of speedrunner achievement
        Input: none
        Output: None
        Called by: MarketFragment.onClick(), ConfrontationFragment.run()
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

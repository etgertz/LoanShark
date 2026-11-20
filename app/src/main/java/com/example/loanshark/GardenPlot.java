package com.example.loanshark;

/*
    Class: GardenPlot

    Description:
    Handles all plot related information including crop type and growth stage

    Responsibilities:
    - Crop planting
    - Crop growing
    - Crop Harvesting

    Called by:
    - GardenActivity
 */
public class GardenPlot {
    private int stage;
    private Crop cropType;
    private boolean isEmpty;

    /*
        Returns
        Input:
        Output:
        Called by:
        Calls:
     */
    public GardenPlot(Crop type){
        cropType = type;
        stage = -1;
        isEmpty = true;
    }

    /*
        Returns
        Input:
        Output:
        Called by:
        Calls:
     */
    //crop ripe if fully grown
    public boolean isRipe(){
        return stage == cropType.growthTime;
    }

    /*
        Returns
        Input:
        Output:
        Called by:
        Calls:
     */
    //indicates in plot is able to be planted
    public boolean isEmpty(){
        return isEmpty;
    }

    /*
        Returns
        Input:
        Output:
        Called by:
        Calls:
     */
    //used to invoke the planting of the plots crop type
    public void plant(){
        //can only plant if no plant currently exists here
        if(isEmpty){
            //seed stage
            stage=0;
            isEmpty = false;
        }
    }

    /*
        Advances plant by 1 growth stage
        Input: None
        Output: None
        Called by: GameState.nextDay()
        Calls: None
    */
    public void grow(){
        //only grow if not full-grown
        if(stage!=cropType.growthTime) {
            stage++;
        }
    }

    /*
        Resets to empty plot on harvest
        Input: None
        Output: None
        Called by: GardenFragment.onPlotClicked()
        Calls: None
     */
    public void harvest(){
        stage = -1;
        isEmpty = true;
    }

    /*
        Sets type of crop grown in plot
        Input: type - type of crop to be grown
        Output: None
        Called by: None
        Calls: None
     */
    public void setCropType(Crop type){
        cropType = type;
    }

    /*
        Returns current crop type plot can grow
        Input: None
        Output: cropType - enum of type Crop currently growable in plot
        Called by: GardenFragment.onViewCreated(), GardenFragment.onPlotClicked(),
        Calls:
     */
    public Crop getCropType(){
        return cropType;
    }

    /*
        Returns string representing name of sprite to be displayed based on crop type and growth stage
        Input: None
        Output: String - name of sprite image
        Called by: GardenFragment.update()
        Calls: None
     */
    public String getAssetImage() {
        if(cropType == Crop.PEARL){
            if(stage==-1){
                return "pearl_stage_0";
            }else if(stage<6){
                return "pearl_stage_1";
            }else{
                return "pearl_stage_2";
            }
        }else if(stage == -1){
            return "blank_tile";
        }else{
            return cropType.assetPrefix + stage;
        }
    }

}

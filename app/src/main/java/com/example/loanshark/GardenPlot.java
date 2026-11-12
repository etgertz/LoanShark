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


    public GardenPlot(Crop type){
        cropType = type;
        stage = -1;
        isEmpty = true;
    }

    //crop ripe if fully grown
    public boolean isRipe(){
        return stage == cropType.growthTime;
    }

    //indicates in plot is able to be planted
    public boolean isEmpty(){
        return isEmpty;
    }

    //used to invoke the planting of the plots crop type
    public void plant(){
        //can only plant if no plant currently exists here
        if(isEmpty){
            //seed stage
            stage=0;
            isEmpty = false;
        }
    }

    //advances plants by 1 growth stage
    public void grow(){
        if(stage!=cropType.growthTime) {
            stage++;
            //change sprite to current growth stage
        }
    }

    //used to reset to empty plot on harvest
    public void harvest(){
        stage = -1;
        isEmpty = true;
    }

    public void setCropType(Crop type){
        cropType = type;
    }

    public Crop getCropType(){
        return cropType;
    }

    //returns name of current spritesheet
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

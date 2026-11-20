package com.example.loanshark;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import java.util.ArrayList;

/*
    Class: GardenFragment

    Description:
    Manages the Garden scene, including displaying the plots/crops, and
    handling user interactions for both harvesting and planting scenes

    Expected Inputs:
    - GameState data
    - User interactions with the fragment

    Expected Outputs:
    - Confrontation scene display

    Responsibilities:
    - Display garden scene (harvesting and planting)
    - Handle button presses
    - Play sound effects
    - Call day end mathods
    - Switch between harvesting and planting scenes

    Called by:
    - MainActivity / FragmentManager
 */
public class GardenFragment extends Fragment implements View.OnClickListener{
    MainActivity host;
    GameState state;
    GardenPlot plots[];
    SoundManager sm;
    int[] cellIDs;
    ArrayList<Button> plotButtons;
    ArrayList<TextView> plotTexts;

    /*
        Constructor. Initializes the fragment and associates it with the fragment_garden XML layout resource
        Input: None
        Output: Initialized GardenFragment
        Called by: MainActivity.getScene(), Android FragmentManager
        Calls: Fragment constructor (super)
     */
    public GardenFragment() {
        super(R.layout.fragment_garden);
    }

    /*
        Initializes class variables, connects button listeners and updates display information based on if it is planting turn. Also plays day 1 transition overlay.
        Input:
        - view: Root view of the fragment's XML layout.
        - savedInstanceState: Previously saved fragment state, if available.
        Output: None (Displays garden fragment)
        Called by: Android Fragment Lifecycle
        Calls:
            Fragment.onViewCreated(), MainActivity.getGameState(), GameState.getPlots(), MainActivity.getSoundManager(), GameState.isPlantingTurn(),
            GameState.getDay(), MainActivity.fadeOut(), GardenPlot.getCropType(), update()
    */
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        host = (MainActivity) requireActivity();
        state = host.getGameState();
        plots = state.getPlots();
        sm = host.getSoundManager();
        cellIDs = new int[]{R.id.cell1, R.id.cell2, R.id.cell3, R.id.cell4, R.id.cell5, R.id.cell6, R.id.cell7};
        plotButtons = new ArrayList<>();
        plotTexts = new ArrayList<>();

        if(state.isPlantingTurn() && state.getDay()==1){
            host.fadeOut("Day "+state.getDay(), 800, 800);
        }

        //set button listeners
        view.findViewById(R.id.continueButton).setOnClickListener(this);

        for(int i=0; i<cellIDs.length; i++){
            //to allow setting onPlotClicked()
            final int index = i;

            View cell = view.findViewById(cellIDs[i]);

            //add cells button to plotButtons
            plotButtons.add(cell.findViewById(R.id.cell_button));
            plotButtons.get(i).setOnClickListener(v-> onPlotClicked(index));

            //add cells TextView to plotTexts
            plotTexts.add(cell.findViewById(R.id.cell_text));

            //set plot information text
            int growthTime = plots[i].getCropType().growthTime;
            if(growthTime>1){
                plotTexts.get(i).setText("Cost: "+plots[i].getCropType().cost+"\nGrowth: "+growthTime+" days");
            }else{
                plotTexts.get(i).setText("Cost: "+plots[i].getCropType().cost+"\nGrowth: "+growthTime+" day");
            }
        }

        //set day label
        ((TextView) view.findViewById(R.id.day)).setText("Days left: "+(15-state.getDay()));
        //set quota label
        ((TextView) view.findViewById(R.id.quota)).setText("Quota: "+state.getQuota());

        update(view);
    }

    /*
        Updates UI elements, plot button and information visibility, and plot sprites
        Input: view: fragment's XML layout
        Output: None (Updates UI)
        Called by: onResume(), onPlotClicked(), onViewCreated(),
        Calls:
            GameState.getWallet(), GameState.isPlantingTurn(), GardenPlot.isEmpty(), GardenPlot.isRipe(),
            GameState.getInventorySize(), GameState.getInventorySpace()
     */
    private void update(View view){
        //update wallet value in corner
        ((TextView) view.findViewById(R.id.wallet)).setText(""+state.getWallet());

        if(state.isPlantingTurn()){
            for(int i=0; i<plots.length; i++){
                if(plots[i].isEmpty()){
                    //allow player to plant
                    plotButtons.get(i).setVisibility(View.VISIBLE);
                    plotTexts.get(i).setVisibility(View.VISIBLE);
                    plotButtons.get(i).setText("Plant");
                }else{
                    plotButtons.get(i).setVisibility(View.INVISIBLE);
                    plotTexts.get(i).setVisibility(View.INVISIBLE);
                }
            }

        }else{
            for(int i=0; i<plots.length; i++){
                plotTexts.get(i).setVisibility(View.INVISIBLE);
                 if(plots[i].isRipe()){
                    //allow player to harvest
                    plotButtons.get(i).setVisibility(View.VISIBLE);
                    plotButtons.get(i).setText("Harvest");
                }else{
                    plotButtons.get(i).setVisibility(View.INVISIBLE);
                }
            }
        }

        //update inventory tracker
        ((TextView) view.findViewById(R.id.inventory)).setText((state.getInventorySize()-state.getInventorySpace())+"/"+state.getInventorySize());

        for(int i=0; i<cellIDs.length; i++){
            int resID = getResources().getIdentifier(plots[i].getAssetImage(), "drawable", requireContext().getPackageName());
            ((ImageView)view.findViewById(cellIDs[i]).findViewById(R.id.cell_plant_image)).setImageResource(resID);
        }

    }

    /*
        Resumes thread if Activity is resumed
        Input: None
        Output: None
        Called by: Android Activity lifecycle
        Calls: super.onResume(), update()
     */
    @Override
    public void onResume(){
        super.onResume();
        update(getView());
    }

    /*
        Handles button presses and routes to proper handling methods. Updates plantingTurn value and updates to next day if necessary
        Input: View associated with button clicked
        Output: None (Plays confirmation sound effect and changes scene)
        Called by: Android View.OnClickListener
        Calls:
            MainActivity.isTransitioning(), SoundManager.playSound(), GameState.isPlantingTurn(), GameState.setPlantingTurn(),
            GameState.nextDay(), MainActivity.setScene()
     */
    @Override
    public void onClick(View v) {
        int id = v.getId();

        if(host.isTransitioning()){return;}

        if(id==R.id.continueButton){
            //end of a day
            if(state.isPlantingTurn()){
                sm.playSound("confirm");
                state.setPlantingTurn(false);
                //Wrap up all day activities (increment day counter, grow plants etc.)
                state.nextDay();
                host.transition("Day "+(state.getDay()-1), "Day "+state.getDay(), 500, 400, Scene.GARDEN);
            }else{//market turn next
                sm.playSound("money");
                state.setPlantingTurn(true);
                host.setScene(Scene.MARKET);
            }
        }
    }

    /*
        Handles plot button presses and routes to proper handling methods. Updates wallet and inventory values as needed
        Input: View associated with button clicked
        Output: None (Plays confirmation sound effect and changes scene)
        Called by: Android View.OnClickListener
        Calls:
            GameState.isPlantingTurn(), GardenPlot.getCropType(), GameState.getWallet(), SoundManager.playSound(),
            GameState.walletSubtract(), GardenPlot.plant(), GameState.getInventorySpace(), GardenPlot.harvest(),
            GameState.inventoryAdd(), update()
     */
    public void onPlotClicked(int plot){
        if(state.isPlantingTurn()){//planting crop
            int cost = plots[plot].getCropType().cost;
            //have enough to buy
            if(state.getWallet()>=cost) {
                if(plots[plot].getCropType() == Crop.PEARL){
                    sm.playSound("plant_pearl");
                }else {
                    sm.playSound("plant");
                }
                state.walletSubtract(cost);
                plots[plot].plant();

            }else{
                sm.playSound("error");
            }
        }else{//harvesting crop
            if(state.getInventorySpace()!=0){
                plots[plot].harvest();

                if(plots[plot].getCropType() == Crop.KWIKKELP){
                    sm.playSound("pick");
                    state.inventoryAdd(0);
                }else if(plots[plot].getCropType() == Crop.FIRECORAL){
                    sm.playSound("pick");
                    state.inventoryAdd(1);
                }else{
                    sm.playSound("pick_pearl");
                    state.inventoryAdd(2);
                }
            }else{
                sm.playSound("error");
            }
        }
        update(getView());
    }

    /*
        Saves garden plots to game state when fragment is destroyed
        Input: None
        Output: None
        Called by: Android Activity lifecycle
        Calls: GameState.setPlots(), super.onDestroyView()
     */
    @Override
    public void onDestroyView(){
        state.setPlots(plots);
        super.onDestroyView();
    }
}
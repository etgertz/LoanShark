package com.example.loanshark;

import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import java.util.Random;

/*
    Class: MarketFragment

    Description:
    Manages the Market scene, including displaying...

    Expected Inputs:
    - GameState data
    - User interactions with the fragment

    Expected Outputs:
    - Market scene display

    Responsibilities:
    - Load sound effects
    - Play sound effects

    Called by:
    - MainActivity / FragmentManager
 */
public class MarketFragment extends Fragment  implements View.OnClickListener{
    MainActivity host;
    GameState state;
    SoundManager sm;
    int prices[] = new int[3];
    int selling[] = new int[3];

    /*
        Constructor. Initializes the fragment and associates it with the fragment_market XML layout resource
        Input: None
        Output: Initialized MarketFragment
        Called by: MainActivity.getScene(), Android FragmentManager
        Calls: Fragment constructor (super)
     */
    public MarketFragment() {
        super(R.layout.fragment_market);
    }

    /*
        Initializes class variables, generates market prices, connects button listeners and updates display information
        Input:
        - view: Root view of the fragment's XML layout.
        - savedInstanceState: Previously saved fragment state, if available.
        Output: Displays market fragment
        Called by: Android Fragment Lifecycle
        Calls: Fragment.onViewCreated(), MainActivity.getGameState(), MainActivity.getSoundManager(), Random.nextInt(), update()
     */
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        host = (MainActivity) requireActivity();
        state = host.getGameState();
        sm = host.getSoundManager();

        Random rand = new Random();

        //Kwik kelp price
        prices[0] = rand.nextInt(5)+8;
        //Fire coral price
        prices[1] = rand.nextInt(7)+52;
        //pearl price
        prices[2] = rand.nextInt(21)+160;

        //show prices above stall boxes
        ((TextView)view.findViewById(R.id.marketStall1).findViewById(R.id.itemValue)).setText("Sale Price: "+prices[0]);
        ((TextView)view.findViewById(R.id.marketStall2).findViewById(R.id.itemValue)).setText("Sale Price: "+prices[1]);
        ((TextView)view.findViewById(R.id.marketStall3).findViewById(R.id.itemValue)).setText("Sale Price: "+prices[2]);

        //set item images
        ((ImageView)view.findViewById(R.id.marketStall1).findViewById(R.id.cell_front_image)).setImageResource(R.drawable.kwik_kelp_item);
        ((ImageView)view.findViewById(R.id.inventorySlot1).findViewById(R.id.produce_image)).setImageResource(R.drawable.kwik_kelp_item);
        ((ImageView)view.findViewById(R.id.marketStall2).findViewById(R.id.cell_front_image)).setImageResource(R.drawable.fire_coral_item);
        ((ImageView)view.findViewById(R.id.inventorySlot2).findViewById(R.id.produce_image)).setImageResource(R.drawable.fire_coral_item);
        ((ImageView)view.findViewById(R.id.marketStall3).findViewById(R.id.cell_front_image)).setImageResource(R.drawable.pearl_item);
        ((ImageView)view.findViewById(R.id.inventorySlot3).findViewById(R.id.produce_image)).setImageResource(R.drawable.pearl_item);

        //set day label
        ((TextView) view.findViewById(R.id.day)).setText("Days left: "+(15-state.getDay()));
        //set quota label
        ((TextView) view.findViewById(R.id.quota)).setText("Quota: "+state.getQuota());
        //set wallet value in corner
        ((TextView) view.findViewById(R.id.wallet)).setText(""+state.getWallet());

        //connect buttons
        view.findViewById(R.id.sellButton).setOnClickListener(this);
        view.findViewById(R.id.marketStall1).findViewById(R.id.btnDecrement).setOnClickListener(v -> decrementSaleOfItem(0));
        view.findViewById(R.id.marketStall1).findViewById(R.id.btnIncrement).setOnClickListener(v -> incrementSaleOfItem(0));
        view.findViewById(R.id.marketStall2).findViewById(R.id.btnDecrement).setOnClickListener(v -> decrementSaleOfItem(1));
        view.findViewById(R.id.marketStall2).findViewById(R.id.btnIncrement).setOnClickListener(v -> incrementSaleOfItem(1));
        view.findViewById(R.id.marketStall3).findViewById(R.id.btnDecrement).setOnClickListener(v -> decrementSaleOfItem(2));
        view.findViewById(R.id.marketStall3).findViewById(R.id.btnIncrement).setOnClickListener(v -> incrementSaleOfItem(2));

        update();
    }

    /*
        Sells items from inventory specified for current prices
        Input: None
        Output: None
        Called by: onClick()
        Calls: GameState.inventorySubtract(), GameState.walletAdd()
     */
    public void sell(){
        int total=0;
        for(int i=0; i<selling.length; i++){
            total+=selling[i]*prices[i];
            state.inventorySubtract(i, selling[i]);
        }
        state.walletAdd(total);
    }

    /*
        Increases number of item being sold by 1 if additional items are in inventory and updates display
        Input: id - int representing item element number in array
        Output: None
        Called by: View.OnClickListener()
        Calls: SoundManager.playSound(), GameState.getInventoryAmount(), update()
     */
    public void incrementSaleOfItem(int id){
        sm.playSound("increase");
        //If player has more of item to sell
        if(state.getInventoryAmount(id)>selling[id]){
            selling[id]++;
        }
        update();
    }

    /*
        Decreases number of item being sold by 1 if 1 or more selling currently and updates display
        Input: id - int representing item element number in array
        Output: None
        Called by: View.OnClickListener()
        Calls: SoundManager.playSound(), update()
     */
    public void decrementSaleOfItem(int id){
        sm.playSound("decrease");

        if(selling[id]>0){
            selling[id]--;
        }
        update();
    }

    /*
        Handles button presses and routes to proper handling methods. Performs win condition checks at end of game and begins confrontation if necessary
        Input: View associated with button clicked
        Output: None (Plays confirmation sound effect and changes scene)
        Called by: Android View.OnClickListener
        Calls:
            SoundManager.playSound(), GameState.getDay(), GameState.checkPaddedPockets(), GameState.getWallet(), GameState.getQuota(),
            GameState.playerWon(), GameState.walletSubtract(), GameState.AchievementManager.saveAchievement(), MainActivity.setScene(),
            GameState.stopTimer()
     */
    @Override
    public void onClick(View v) {
        int id = v.getId();

        sm.playSound("money");

        if(id==R.id.sellButton){
            sell();
            if(state.getDay()==15){
                state.checkPaddedPockets();

                if(state.getWallet() > state.getQuota()+5) {
                    host.setScene(Scene.CONFRONTATION);
                }else if(state.getWallet() >= state.getQuota()){
                    state.playerWon();
                    state.walletSubtract(450);
                    state.am.saveAchievement(Achievement.CLOSE_CALL, true);
                    host.setScene(Scene.GAMEOVER);
                }else{
                    state.stopTimer();
                    host.setScene(Scene.GAMEOVER);
                }
            }else {
                host.setScene(Scene.GARDEN);
            }
        }
    }

    /*
        Updates the fragment display
        Input: None
        Output: None (updates display)
        Called by:
        Calls: onViewCreated(), incrementSaleOfItem(), decrementSaleOfItem()
     */
    public void update(){
        //update the numbers for players inventory and selling amounts
        ((TextView)getView().findViewById(R.id.inventorySlot1).findViewById(R.id.cell_text)).setText("x "+(state.getInventoryAmount(0)-selling[0]));
        ((TextView)getView().findViewById(R.id.inventorySlot2).findViewById(R.id.cell_text)).setText("x "+(state.getInventoryAmount(1)-selling[1]));
        ((TextView)getView().findViewById(R.id.inventorySlot3).findViewById(R.id.cell_text)).setText("x "+(state.getInventoryAmount(2)-selling[2]));

        ((TextView)getView().findViewById(R.id.marketStall1).findViewById(R.id.Amount)).setText(""+selling[0]);
        ((TextView)getView().findViewById(R.id.marketStall2).findViewById(R.id.Amount)).setText(""+selling[1]);
        ((TextView)getView().findViewById(R.id.marketStall3).findViewById(R.id.Amount)).setText(""+selling[2]);
    }
}
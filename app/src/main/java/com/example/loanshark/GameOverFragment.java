package com.example.loanshark;

import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

/*
    Class: GameOverFragment

    Description:
    Manages the Game Over scene, including displaying win/loss image and highscore, and handling user interactions.

    Expected Inputs:
    - GameState data
    - User interactions with the fragment

    Expected Outputs:
    - Game over scene display

    Responsibilities:
    - Display score information
    - Handle button presses
    - Play sound effects

    Called by:
    - MainActivity / FragmentManager
 */
public class GameOverFragment extends Fragment implements View.OnClickListener{
    MainActivity host;
    GameState state;
    SoundManager sm;

    /*
        Constructor. Initializes the fragment and associates it with the fragment_game_over XML layout resource
        Input: None
        Output: Initialized GameOverFragment
        Called by: MainActivity.getScene(), Android FragmentManager
        Calls: Fragment constructor (super)
     */
    public GameOverFragment() {
        super(R.layout.fragment_game_over);
    }

    /*
       Initializes class variables, connects button listeners and updates display information based on win state
       Input:
       - view: Root view of the fragment's XML layout.
       - savedInstanceState: Previously saved fragment state, if available.
       Output: None (Displays game over fragment)
       Called by: Android Fragment Lifecycle
       Calls:
       - Fragment.onViewCreated(), MainActivity.getGameState(), MainActivity.getSoundManager(), GameState.hasWon()
    */
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        host = (MainActivity) requireActivity();
        state = host.getGameState();
        sm = host.getSoundManager();

        //connect buttons
        view.findViewById(R.id.playAgainButton).setOnClickListener(this);
        view.findViewById(R.id.quitButton).setOnClickListener(this);

        if(state.hasWon() == true){
            win();
        }else{
            lose();
        }
    }

    /*
        Displays win screen, current game score and highscore, stores highscore if necessary, and plays win sound effect
        Input: None
        Output: None (Updates display)
        Called by: onViewCreated()
        Calls: SoundManager.playSound(), TextView.setText(), GameState.getWallet(), GameState.getHighscore(), GameState.setHighscore()
     */
    public void win(){
        sm.playSound("win");
        ((TextView)getView().findViewById(R.id.currentScore)).setText("Score: "+state.getWallet());
        if(state.getWallet()>state.getHighscore()){
            state.setHighscore(state.getWallet());
        }
        ((TextView)getView().findViewById(R.id.highscore)).setText("Highscore: "+state.getHighscore());
        //display winning image
        ((ImageView)getView().findViewById(R.id.background)).setImageResource(R.drawable.won);
    }

    /*
        Displays lose screen with highscore and plays lose sound effect
        Input: None
        Output: None (Updates display)
        Called by: onViewCreated()
        Calls: SoundManager.playSound(), TextView.setText(), GameState.getHighscore()
     */
    public void lose(){
        sm.playSound("lose");
        getView().findViewById(R.id.currentScore).setVisibility(View.INVISIBLE);
        ((TextView)getView().findViewById(R.id.highscore)).setText("Highscore: "+state.getHighscore());
        //display losing image
        ((ImageView)getView().findViewById(R.id.background)).setImageResource(R.drawable.lost);
    }

    /*
        Handles button presses and routes to proper handling methods
        Input: View associated with button clicked
        Output: None (Plays confirmation sound effect and changes scene)
        Called by: Android View.OnClickListener
        Calls: GameState.reset(), MainActivity.setScene()
     */
    //handle buttons
    @Override
    public void onClick(View v){
        int id = v.getId();

        sm.playSound("confirm");

        if(id==R.id.quitButton){
            //quit pressed
            state.reset();
            host.setScene(Scene.TITLE);
        }else if(id==R.id.playAgainButton){
            //play again pressed
            state.reset();
            host.setScene(Scene.GARDEN);
        }

    }
}

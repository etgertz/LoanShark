package com.example.loanshark;

import android.os.Bundle;
import android.view.View;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

/*
    Class: TitleFragment

    Description:
    Manages the Title scene, including displaying the title screen and handling user interactions

    Expected Inputs:
    - User interactions with the fragment

    Expected Outputs:
    - Title scene display

    Responsibilities:
    - Display title scene
    - Handle button presses
    - Play sound effects

    Called by:
    - MainActivity / FragmentManager
 */
public class TitleFragment extends Fragment implements View.OnClickListener{
    MainActivity host;
    GameState state;
    SoundManager sm;

    /*
        Constructor. Initializes the fragment and associates it with the fragment_title XML layout resource
        Input: None
        Output: Initialized TitleFragment
        Called by: MainActivity.getScene(), Android FragmentManager
        Calls: Fragment constructor (super)
     */
    public TitleFragment() {
        super(R.layout.fragment_title);
    }

    /*
        Initializes class variables, connects button listeners and updates display information
        Input:
        - view: Root view of the fragment's XML layout.
        - savedInstanceState: Previously saved fragment state, if available.
        Output: None (Displays title fragment)
        Called by: Android Fragment Lifecycle
        Calls: Fragment.onViewCreated(), MainActivity.getGameState, MainActivity.getSoundManager()
     */
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        host = (MainActivity) requireActivity();
        state = host.getGameState();
        sm = host.getSoundManager();

        view.findViewById(R.id.achievementsButton).setOnClickListener(this);
        view.findViewById(R.id.instructionButton).setOnClickListener(this);
        view.findViewById(R.id.playButton).setOnClickListener(this);
        view.findViewById(R.id.quitButton).setOnClickListener(this);
    }

    /*
        Handles button clicks within the Title fragment
        Input: View associated with button clicked
        Output: None (Plays confirmation sound effect and changes scene)
        Called by: Android View.OnClickListener
        Calls: SoundManager.playSound(), MainActivity.setScene(), GameState.startTimer(), MainActivity.quit()
     */
    @Override
    public void onClick(View v){
        int id = v.getId();

        sm.playSound("confirm");

        if(id==R.id.achievementsButton){
            host.setScene(Scene.ACHIEVEMENTS);
        }else if(id==R.id.instructionButton){
            host.setScene(Scene.INSTRUCTIONS);
        }else if(id==R.id.playButton){
            state.startTimer();
            host.setScene(Scene.GARDEN);
        }else if(id==R.id.quitButton){
            host.quit();
        }
    }
}

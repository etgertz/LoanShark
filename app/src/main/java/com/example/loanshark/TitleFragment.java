package com.example.loanshark;

import android.os.Bundle;
import android.view.View;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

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
        Returns
        Input:
        Output:
        Called by:
        Calls:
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
        Returns
        Input:
        Output:
        Called by:
        Calls:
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
            host.setScene(Scene.GARDEN);
        }else if(id==R.id.quitButton){
            host.quit();
        }
    }
}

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
public class InstructionFragment extends Fragment  implements View.OnClickListener{
    MainActivity host;
    SoundManager sm;

    /*
        Constructor. Initializes the fragment and associates it with the fragment_instructions XML layout resource
        Input: None
        Output: Initialized InstructionFragment
        Called by: MainActivity.getScene(), Android FragmentManager
        Calls: Fragment constructor (super)
     */
    public InstructionFragment() {
        super(R.layout.fragment_instructions);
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
        sm = host.getSoundManager();

        //connect buttons
        view.findViewById(R.id.backButton).setOnClickListener(this);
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

        if(id==R.id.backButton){
            host.setScene(Scene.TITLE);
        }
    }
}

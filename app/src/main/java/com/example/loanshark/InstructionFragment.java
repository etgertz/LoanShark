package com.example.loanshark;

import android.os.Bundle;
import android.view.View;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

/*
    Class: InstructionFragment

    Description:
    Manages the Instruction scene, including displaying the instructions and handling button input

    Expected Inputs:
    - User interactions with the fragment

    Expected Outputs:
    - Instruction scene display

    Responsibilities:
    - Display instructions scene
    - Handle button presses
    - Play sound effects

    Called by:
    - MainActivity / FragmentManager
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
        Initializes class variables, connects button listener and updates display information
        Input:
        - view: Root view of the fragment's XML layout.
        - savedInstanceState: Previously saved fragment state, if available.
        Output: None (Displays instruction fragment)
        Called by: Android Fragment Lifecycle
        Calls: Fragment.onViewCreated(), MainActivity.getSoundManager()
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
        Handles back button press and sets scene back to title
        Input: View associated with button clicked
        Output: None (Plays confirmation sound effect and changes scene)
        Called by: Android View.OnClickListener
        Calls: SoundManager.playSound(), MainActivity.setScene()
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

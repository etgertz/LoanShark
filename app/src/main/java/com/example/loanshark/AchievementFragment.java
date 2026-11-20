package com.example.loanshark;

import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import java.util.ArrayList;

/*
    Class: AchievementFragment

    Description:
    Manages the Achievements scene, including displaying achievement information and handling user interactions.

    Expected Inputs:
    - GameState and AchievementManager data.
    - User interactions with the fragment

    Expected Outputs:
    - Achievement scene display

    Responsibilities:
    - Display Achievement information
    - Handle button presses
    - Play sound effects

    Called by:
    - MainActivity / FragmentManager
 */
public class AchievementFragment extends Fragment implements View.OnClickListener{
    MainActivity host;
    GameState state;
    AchievementManager am;
    SoundManager sm;
    ArrayList<ImageView> achImages;

    /*
        Constructor. Initializes the fragment and associates it with the fragment_achievements XML layout resource
        Input: None
        Output: Initialized AchievementFragment
        Called by: MainActivity.getScene(), Android FragmentManager
        Calls: Fragment constructor (super)
     */
    public AchievementFragment() {
        super(R.layout.fragment_achievements);
    }

    /*
        Initializes class variables, connects button listeners and updates display information
        Input:
        - view: Root view of the fragment's XML layout.
        - savedInstanceState: Previously saved fragment state, if available.
        Output: None (Displays achievement fragment)
        Called by: Android Fragment Lifecycle
        Calls:
            Fragment.onViewCreated(), MainActivity.getGameState(), GameState.getAchievementManager(),
            MainActivity.getSoundManager(), AchievementManager.getAchievementStatus(), Achievement.values()
     */
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        host = (MainActivity) requireActivity();
        state = host.getGameState();
        am = state.getAchievementManager();
        sm = host.getSoundManager();
        achImages = new ArrayList<>();

        int[] achIDs = {R.id.achievement1, R.id.achievement2, R.id.achievement3, R.id.achievement4, R.id.achievement5};

        //set information for each achievement to be displayed
        for (Achievement achievement : Achievement.values()) {
            int i = achievement.ordinal();
            ((TextView)view.findViewById(achIDs[i]).findViewById(R.id.achievement_title)).setText(achievement.title);
            ((TextView)view.findViewById(achIDs[i]).findViewById(R.id.achievement_description)).setText(achievement.description);


            String name = achievement.assetPrefix;
            if(am.getAchievementStatus(achievement)){
                name = name+"complete";
            }else{
                name = name+"incomplete";
            }

            int resID = getResources().getIdentifier(name, "drawable", requireContext().getPackageName());
            ((ImageView)view.findViewById(achIDs[i]).findViewById(R.id.achievement_icon)).setImageResource(resID);
        }

        //connect button
        view.findViewById(R.id.backButton).setOnClickListener(this);
    }

    /*
        Handles button clicks within the Achievements fragment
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

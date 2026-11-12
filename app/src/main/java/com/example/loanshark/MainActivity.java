package com.example.loanshark;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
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
public class MainActivity extends AppCompatActivity{
    GameState state;
    SoundManager sm;
    private View overlay;
    private TextView overlayText;
    private boolean transitioning = false;

    /*
        Returns
        Input:
        Output:
        Called by:
        Calls:
     */
    @Override
    protected void onCreate(Bundle savedInstanceState){
        super.onCreate(savedInstanceState);

        setContentView(R.layout.game_container);

        state = new GameState(getApplicationContext());
        sm = new SoundManager();
        sm.loadSound(this);

        overlay = findViewById(R.id.transitionOverlay);
        overlayText = findViewById(R.id.transitionText);

        if (savedInstanceState == null) {
            setScene(Scene.TITLE);
        }
    }

    /*
        Returns
        Input:
        Output:
        Called by:
        Calls:
     */
    @Override
    public void onResume(){
        super.onResume();
        state.startTimer();
    }

    /*
        Returns
        Input:
        Output:
        Called by:
        Calls:
     */
    @Override
    public void onPause(){
        super.onPause();
        state.pauseTimer();
    }

    /*
        Returns
        Input:
        Output:
        Called by:
        Calls:
     */
     //takes in enum value representing scene fragment to be displayed
    public void setScene(Scene s){
        getSupportFragmentManager().beginTransaction().replace(R.id.fragment_container, getScene(s)).commit();
    }

    /*
        Returns
        Input:
        Output:
        Called by:
        Calls:
     */
    private Fragment getScene(Scene s){
        Fragment f;
        switch (s){
            case INSTRUCTIONS:
                f = new InstructionFragment();//set Fragment to Instructions screen
                break;
            case TITLE:
                f = new TitleFragment();//set Fragment to Achievements screen
                break;
            case GARDEN:
                f = new GardenFragment();//set Fragment to Garden screen
                break;
            case MARKET:
                f = new MarketFragment();//set Fragment to Market screen
                break;
            case CONFRONTATION:
                f = new ConfrontationFragment();//set Fragment to Confrontation screen
                break;
            case ACHIEVEMENTS:
                f = new AchievementFragment();
                break;
            case GAMEOVER:
                f = new GameOverFragment();
                break;
            default:
                f = new TitleFragment();//Set Fragment to Title screen
        }
        return f;
    }

    /*
        Returns
        Input:
        Output:
        Called by:
        Calls:
     */
    public GameState getGameState(){
        return state;
    }

    /*
        Returns
        Input:
        Output:
        Called by:
        Calls:
     */
    public void quit(){
        //close app and remove from recently running
        finishAndRemoveTask();
    }

    /*
        Returns
        Input:
        Output:
        Called by:
        Calls:
     */
    public SoundManager getSoundManager(){return sm;}

    /*
        Returns
        Input:
        Output:
        Called by:
        Calls:
     */
    public boolean isTransitioning(){
        return transitioning;
    };

    /*
        Returns
        Input:
        Output:
        Called by:
        Calls:
     */
    public void transition(String message1, String message2, long fadeMs, long holdMs, Scene nextScene) {
        if (transitioning) return;
        transitioning = true;

        overlayText.setText(message1);
        overlay.animate().cancel();
        overlay.setAlpha(0f);
        overlay.setVisibility(View.VISIBLE);

        overlay.animate().alpha(1f).setStartDelay(0).setDuration(fadeMs).withEndAction(() -> {
            overlay.postDelayed(()->{
                transitioning = false;
                setScene(nextScene);
                fadeOut(message2, fadeMs, holdMs);
            }, holdMs);
        }).start();
    }

    /*
        Returns
        Input:
        Output:
        Called by:
        Calls:
     */
    public void fadeOut(String message, long fadeMs, long delayMs) {
        if (transitioning) return;
        transitioning = true;

        overlayText.setText(message);
        overlay.animate().cancel();
        overlay.setAlpha(1f);
        overlay.setVisibility(View.VISIBLE);

        overlay.animate().alpha(0f).setStartDelay(delayMs).setDuration(fadeMs).withEndAction(() -> {
            overlay.setVisibility(View.GONE);
            transitioning = false;
        }).start();
    }
}
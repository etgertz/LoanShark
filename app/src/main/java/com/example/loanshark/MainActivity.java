package com.example.loanshark;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

/*
    Class: MainActivty

    Description:
    Manages the main AppCompatActivity and switches between fragments. ALso handles scene transitions

    Responsibilities:
    - Load fragments
    - Play transitions
    - Provide GameState and SoundManager objects to calling classes

    Called by:
    - All game fragment classes
 */
public class MainActivity extends AppCompatActivity{
    GameState state;
    SoundManager sm;
    private View overlay;
    private TextView overlayText;
    private boolean transitioning = false;

    /*
        Initializes class variables and sets scene to Title if no fragment currently active
        Input: savedInstanceState - Previously saved fragment state, if available.
        Output: None
        Called by: Android Lifecycle
        Calls: AppCompatActivity.onCreate(), setScene()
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
        Resumes thread if Activity is resumed
        Input: None
        Output: None
        Called by: Android Activity lifecycle
        Calls: super.onResume(), GameState.startTimer()
     */
    @Override
    public void onResume(){
        super.onResume();
        state.startTimer();
    }

    /*
        Pauses thread if Activity is paused
        Input: None
        Output: None
        Called by: Android Activity lifecycle
        Calls: super.onPause(), GameState.pauseTimer()
     */
    @Override
    public void onPause(){
        super.onPause();
        state.pauseTimer();
    }

    /*
        Changes out fragment for fragment represented by scene specified
        Input: s - Scene enum representing fragment to be displayed
        Output: None
        Called by:
        Calls:
            GameOverFragment.onClick(), AchievementFragment.onClick(), InstructionFragment.onClick(), MarketFragment.onClick(),
            TitleFragment.onClick(), ConfrontationFragment.run(), onCreate(), transition(), GardenFragment.onClick()
     */
    public void setScene(Scene s){
        getSupportFragmentManager().beginTransaction().replace(R.id.fragment_container, getScene(s)).commit();
    }

    /*
        Returns appropriate scene fragment based on Scene enum passed
        Input: s - scene enum representing fragment type
        Output: Fragment of scene type specified
        Called by: setScene()
        Calls: Fragment constructors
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
        Returns the GameState object
        Input: None
        Output: the GameState object
        Called by:
            TitleFragment.onViewCreated(), AchievementFragment.onViewCreated(), GameOverFragment.onViewCreated(), MarketFragment.onViewCreated(),
            ConfrontationFragment.onViewCreated(), GardenFragment.onViewCreated()
        Calls: None
     */
    public GameState getGameState(){
        return state;
    }

    /*
        Closes app and removes it from recently running
        Input: None
        Output: None
        Called by: TitleFragment.onClick()
        Calls: finishAndRemoveTask()
     */
    public void quit(){
        finishAndRemoveTask();
    }

    /*
        Returns the sound manager object
        Input: None
        Output: SoundManager object
        Called by:
            TitleFragment.onViewCreated(), AchievementFragment.onViewCreated(), GameOverFragment.onViewCreated(), MarketFragment.onViewCreated(),
            ConfrontationFragment.onViewCreated(), GardenFragment.onViewCreated(), InstructionFragment.onViewCreated()
        Calls: none
     */
    public SoundManager getSoundManager(){return sm;}

    /*
        Returns boolean indicating whether transition animation is actively occurring
        Input: None
        Output: (boolean) whether transition animation is occurring
        Called by: GardenFragment.onClick()
        Calls: None
     */
    public boolean isTransitioning(){
        return transitioning;
    };

    /*
        Plays transition animation displaying string(s) passed
        Input:
            - message1: string to be displayed on fade in part of animation
            - message2: string to be displayed on fade out part of animation
            - fadeMs: duration in ms to play the fade animations
            - holdMs: duration in ms to display *both* of the messages on solid background
            - nextScene: scene to change to halfway through animation
        Output: None (plays animation)
        Called by: GardenFragment.onClick()
        Calls:
            TextView.setText(), View.animate().cancel(), View.setAlpha(), View.setVisibility(),
            View.animate().alpha().setStartDelay().setDuration().withEndAction().start(),
            View.postDelayed(), setScene(), fadeOut()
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
        Plays animation from full opacity to transparent of message on black background
        Input:
            - message: string to be displayed on animation
            - fadeMs: duration in ms to play the fade animation
            - delayMs: duration in ms to display the message on solid background before fade
        Output: None (plays animation)
        Called by: transition(), GardenFragment().onViewCreated()
        Calls:
            TextView.setText(), View.animate().cancel(), View.setAlpha(), View.setVisibility(),
            View.animate().alpha().setStartDelay().setDuration().withEndAction().start(),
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
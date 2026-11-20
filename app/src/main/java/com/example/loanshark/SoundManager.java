package com.example.loanshark;

import android.content.Context;
import android.content.res.AssetFileDescriptor;
import android.content.res.AssetManager;
import android.media.AudioAttributes;
import android.media.SoundPool;
import android.util.Log;
import java.io.IOException;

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
public class SoundManager {
    private SoundPool soundPool;
    int pick = -1;
    int pick_pearl = -1;
    int plant = -1;
    int plant_pearl = -1;
    int confirm = -1;
    int money = -1;
    int tap = -1;
    int error = -1;
    int win = -1;
    int lose = -1;
    int message = -1;
    int increase = -1;
    int decrease = -1;

    /*
        Constructor. Initializes the AudioAttributes and SoundPool objects
        Input: None
        Output: Initialized SoundManager object
        Called by: MainActivity.onCreate()
        Calls:
            AudioAttributes.Builder().setUsage().setContentType().build(),
            SoundPool.Builder().setMaxStreams().setAudioAttributes().build()
     */
    public SoundManager(){

        // Configure how the audio behaves on modern devices
        AudioAttributes audioAttributes = new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_GAME).setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build();

         // Build the modern SoundPool object
        soundPool = new SoundPool.Builder().setMaxStreams(10).setAudioAttributes(audioAttributes).build();
    }


    /*
        Loads all sounds effects from the Assets folder
        Input: context: Android Context (MainActivity)
        Output: None
        Called by: MainActivity.onCreate()
        Calls: Context.getAssets(), AssetManager.openFd(), SoundPool.load()
     */
    public void loadSound(Context context){
        try{
            //Create objects of the 2 required classes
            AssetManager assetManager = context.getAssets();
            AssetFileDescriptor descriptor;

            //Create our fx
            descriptor = assetManager.openFd("Pluck.wav");
            pick = soundPool.load(descriptor, 0);

            descriptor = assetManager.openFd("Pearl.wav");
            pick_pearl = soundPool.load(descriptor, 0);

            descriptor = assetManager.openFd("Planting.wav");
            plant = soundPool.load(descriptor, 0);

            descriptor = assetManager.openFd("clam_close.wav");
            plant_pearl = soundPool.load(descriptor, 0);

            descriptor = assetManager.openFd("Confirm1.wav");
            confirm = soundPool.load(descriptor, 0);

            descriptor = assetManager.openFd("increase2.wav");
            money = soundPool.load(descriptor, 0);

            descriptor = assetManager.openFd("ButtonSound1.wav");
            tap = soundPool.load(descriptor, 0);

            descriptor = assetManager.openFd("Denied.wav");
            error = soundPool.load(descriptor, 0);

            descriptor = assetManager.openFd("win.wav");
            win = soundPool.load(descriptor, 0);

            descriptor = assetManager.openFd("lose.wav");
            lose = soundPool.load(descriptor, 0);

            descriptor = assetManager.openFd("Message1.wav");
            message = soundPool.load(descriptor, 0);

            descriptor = assetManager.openFd("higher.wav");
            increase = soundPool.load(descriptor, 0);

            descriptor = assetManager.openFd("lower.wav");
            decrease = soundPool.load(descriptor, 0);

        }catch(IOException e){
            //Print an error message to the console
            Log.e("error", "failed to load sound files");
        }
    }

    /*
        Plays sound effect based on inputted string
        Input: sound - string referencing sound effect to be played
        Output: None (sound effect plays)
        Called by:
            InstructionFragment.onClick(), GardenFragment.onPlotClicked(), ConfrontationFragment.onTouch(), MarketFragment.incrementSaleOfItem(),
            MarketFragment.decrementSaleOfItem(), GardenFragment.onClick(), MarketFragment.onClick(), TitleFragment.onClick(), GameOverFragment.win(),
            GameOverFragment.onClick(), GameOverFragment.lose(), AchievementFragment.onClick(), ConfrontationFragment.onClick(),
        Calls: SoundPool.play()
     */
    public void playSound(String sound){
        switch(sound){
            case "pick":
                soundPool.play(pick, .4f, .4f, 0, 0, 1);
                break;
            case "pick_pearl":
                soundPool.play(pick_pearl, 1.5f, 1.5f, 0, 0, 1);
                break;
            case "plant":
                soundPool.play(plant, 1f, 1f, 0, 0, 1);
                break;
            case "plant_pearl":
                soundPool.play(plant_pearl, 1f, 1f, 0, 0, 1);
                break;
            case "confirm":
                soundPool.play(confirm, .4f, .4f, 0, 0, 1.5f);
                break;
            case "money":
                soundPool.play(money, 1f, 1f, 0, 0, 1);
                break;
            case "tap":
                soundPool.play(tap, .6f, .6f, 0, 0, 1);
                break;
            case "error":
                soundPool.play(error, 1f, 1f, 0, 0, 1);
                break;
            case "win":
                soundPool.play(win, 1f, 1f, 0, 0, 1);
                break;
            case "lose":
                soundPool.play(lose, 2f, 2f, 0, 0, 1);
                break;
            case "message":
                soundPool.play(message, 1f, 1f, 0, 0, 1);
                break;
            case "increase":
                soundPool.play(increase, 1f, 1f, 0, 0, 1);
                break;
            case "decrease":
                soundPool.play(decrease, 1f, 1f, 0, 0, 1);
                break;
        }
    }
}


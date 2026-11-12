package com.example.loanshark;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Point;
import android.graphics.Rect;
import android.os.Bundle;
import android.view.Display;
import android.view.MotionEvent;
import android.view.SurfaceHolder;
import android.view.SurfaceView;
import android.view.View;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

/*
    Class: ConfrontationFragment

    Description:
    Manages the Confrontation scene, including displaying the minigame, minigame instrucitions and handling user interactions.

    Expected Inputs:
    - GameState data.
    - User interactions with the fragment.

    Expected Outputs:
    - Confrontation scene display

    Responsibilities:
    - Display confrontation minigame
    - Handle button and screen presses
    - Play sound effects

    Called by:
    - MainActivity
    - FragmentManager
 */
public class ConfrontationFragment extends Fragment implements View.OnTouchListener, View.OnClickListener, Runnable{
    final float TIMER_DURATION = 10f;
    //per tap
    final float INCREASE_RATE = 10;
    //per second
    final float DECREASE_RATE = 75f;

    MainActivity host;
    GameState state;
    Thread gameThread = null;
    Context context;
    SoundManager sm;

    boolean fingerDown;
    volatile boolean playing;
    boolean instructionsActive;

    float struggleBarValue;
    float timeLeft;
    int taps;
    long frameStart;
    float frameLength;

    //For drawing
    private Paint paint;
    private Canvas canvas;
    private SurfaceHolder ourHolder;

    //Bitmaps
    Bitmap background;
    Bitmap clock;
    Bitmap steve;
    Bitmap loanShark;
    Bitmap foreground;
    Rect timerBarBG, timerBar, struggleBarBg, struggleBar, quotaBar;


    /*
        Constructor. Initializes the fragment and associates it with the fragment_confrontation_surfaceview XML layout resource
        Input: None
        Output: Initialized ConfrontationFragment
        Called by: MainActivity.getScene(), Android FragmentManager
        Calls: Fragment constructor (super)
     */
    public ConfrontationFragment() {
        super(R.layout.fragment_confrontation_surfaceview);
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

        host.fadeOut("The Loan Shark Approaches", 800, 800);

        fingerDown = false;
        struggleBarValue = 0;
        playing = false;
        instructionsActive = true;
        taps = 0;
        //ten second timer
        timeLeft = TIMER_DURATION;
        //used in struggle bar drain rate
        frameLength = 0;

        context = host;

        Display display = host.getWindowManager().getDefaultDisplay();
        //Load the resolution into a Point object
        Point size = new Point();
        display.getSize(size);

        background = BitmapFactory.decodeResource(context.getResources(), R.drawable.background);
        clock = BitmapFactory.decodeResource(context.getResources(), R.drawable.clock);
        steve = BitmapFactory.decodeResource(context.getResources(), R.drawable.steve);
        loanShark = BitmapFactory.decodeResource(context.getResources(), R.drawable.loan_shark);
        foreground = BitmapFactory.decodeResource(context.getResources(), R.drawable.background_rock);

        view.findViewById(R.id.closeButton).setOnClickListener(this);

        SurfaceView surfaceView = view.findViewById(R.id.surfaceView);
        ourHolder = surfaceView.getHolder();
        paint = new Paint();
        surfaceView.setOnTouchListener(this);

        //set initial dimensions of each bar
        timerBarBG = new Rect();

        draw();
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

        sm.playSound("message");

        if(id==R.id.closeButton){
            requireView().findViewById(R.id.instructions).setVisibility(View.GONE);
            v.setVisibility(View.GONE);
            instructionsActive = false;
            //start of first frame
            frameStart = System.currentTimeMillis();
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
    public boolean onTouch(View v, MotionEvent motionEvent) {
        if(!instructionsActive) {

            switch (motionEvent.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    sm.playSound("tap");
                    // Finger touched down
                    if (!fingerDown) {
                        taps++;
                        struggleBarValue += INCREASE_RATE;
                        if(struggleBarValue > state.getWallet()){
                            struggleBarValue = state.getWallet();
                        }
                    }
                    fingerDown = true;
                    break;

                case MotionEvent.ACTION_UP:
                    // Finger lifted up
                    fingerDown = false;
                    break;
            }
        }
        return true;
    }

    /*
        Returns 
        Input: 
        Output: 
        Called by: 
        Calls: 
     */
    public void update(){
        //pull struggleBar down
        struggleBarValue-=DECREASE_RATE*frameLength;
        if(struggleBarValue<0){
            struggleBarValue=0;
        }
    }

    /*
        Returns 
        Input: 
        Output: 
        Called by: 
        Calls: 
     */
    public void draw(){
        if(ourHolder.getSurface().isValid()){
            canvas = ourHolder.lockCanvas();

            //draw bg
            Rect bitmapRect = new Rect(0, 0, canvas.getWidth(), canvas.getHeight());
            canvas.drawBitmap(background, null, bitmapRect, paint);

            //draw characters
            //256x110 Steve
            bitmapRect = new Rect(12*canvas.getWidth()/100,canvas.getHeight()/2-55,12*canvas.getWidth()/100+256,canvas.getHeight()/2+55);
            canvas.drawBitmap(steve, null, bitmapRect, paint);
            //810x340 Loan Shark
            bitmapRect = new Rect(3*canvas.getWidth()/10+(int)(.07f*canvas.getWidth()*timeLeft), canvas.getHeight()/2-340, 3*canvas.getWidth()/10+1500+(int)(.07f* canvas.getWidth()*timeLeft), canvas.getHeight()/2+340);
            canvas.drawBitmap(loanShark, null, bitmapRect, paint);

            //draw rock in foreground
            bitmapRect = new Rect(0, 0, canvas.getWidth(), canvas.getHeight());
            canvas.drawBitmap(foreground, null, bitmapRect, paint);

            //draw timer bar
            //draw clock beside
            int centerX = (int)(.15f*canvas.getWidth()-.04f*canvas.getHeight());
            int centerY = (int)(.07f*canvas.getHeight());
            int size = (int)(.03f*canvas.getHeight());
            bitmapRect = new Rect(centerX-size, centerY-size, centerX+size, centerY+size);
            canvas.drawBitmap(clock, null, bitmapRect, paint);
            //draw background
            paint.setColor(Color.argb(255,167,167,167));
            canvas.drawRect(.15f*canvas.getWidth(), .04f*canvas.getHeight(), .96f*canvas.getWidth(), .1f*canvas.getHeight(), paint);
            //draw bar itself
            paint.setColor(Color.argb(255, 248,60,47));
            canvas.drawRect(.16f*canvas.getWidth(), .05f*canvas.getHeight(), timeLeft/TIMER_DURATION*.79f*canvas.getWidth()+.16f*canvas.getWidth(), .09f*canvas.getHeight(), paint);

            //draw struggle bar
            //struggle bar background
            paint.setColor(Color.argb(255,167,167,167));
            canvas.drawRect(.04f*canvas.getWidth(),.04f*canvas.getHeight(), .10f*canvas.getWidth(), .9f*canvas.getHeight(), paint);
            //struggle bar itself
            paint.setColor(Color.argb(180,0,255,144));
            canvas.drawRect(.05f*canvas.getWidth(), .89f*canvas.getHeight()-struggleBarValue/state.getWallet()*.84f*canvas.getHeight(), .09f*canvas.getWidth(), .89f*canvas.getHeight(), paint);
            //threshhold
            paint.setColor(Color.argb(255, 248,60,47));
            canvas.drawRect(.04f*canvas.getWidth(), .89f*canvas.getHeight()-(float)state.getQuota()/state.getWallet()*.84f*canvas.getHeight(), .1f*canvas.getWidth(), .9f*canvas.getHeight()-(float)state.getQuota()/state.getWallet()*.84f*canvas.getHeight(), paint);

            ourHolder.unlockCanvasAndPost(canvas);
        }
    }

    /*
        Returns 
        Input: 
        Output: 
        Called by: 
        Calls: 
     */
    private void control(){
        //lock framerate at ~60fps
        try{
            gameThread.sleep(17);
            //possibly swap with delta time
            if(!instructionsActive) {
                frameLength = (float)(System.currentTimeMillis()-frameStart)/1000;
                timeLeft -= frameLength;
                frameStart = System.currentTimeMillis();
            }
        } catch(InterruptedException e){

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
    public void run(){
        while(playing){
            update();
            draw();
            if(timeLeft <= 0){
                //player won
                if(struggleBarValue > state.getQuota()){
                    //prevent calling update(), draw(), or control() accidentally
                    playing = false;
                    //update final total
                    state.walletSubtract((int)struggleBarValue);
                    if(state.getWallet()<=30){
                        state.am.saveAchievement(Achievement.CLOSE_CALL, true);
                    }
                    //update 'won' state
                    state.playerWon();
                    state.stopTimer();
                }
                host.setScene(Scene.GAMEOVER);
            }
            control();
        }
    }

    /*
        Cleans up the thread if the game is interrupted or the player quite
        Input:
        Output:
        Called by:
        Calls:
     */
    public void pause(){
        playing = false;
        try{
            gameThread.join();
        } catch (InterruptedException e){

        }
    }

    /*
        Returns 
        Input: 
        Output: 
        Called by: 
        Calls: 
     */
    public void resume(){
        playing = true;
        gameThread = new Thread(this);
        gameThread.start();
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
        resume();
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
        pause();
    }
}
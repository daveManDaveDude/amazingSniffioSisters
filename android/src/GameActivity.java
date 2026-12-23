package uk.co.davemandave.sniffiosisters.tv;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.AssetFileDescriptor;
import android.graphics.*;
import android.media.AudioAttributes;
import android.media.AudioManager;
import android.media.MediaPlayer;
import android.media.SoundPool;
import android.os.Bundle;
import android.util.Log;
import android.view.*;
import java.io.IOException;
import java.io.InputStream;
import uk.co.davemandave.controls.Gamepad;

public final class GameActivity extends Activity implements Gamepad.Listener {
    private Screen screen;
    private Gamepad gamepad;
    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        setVolumeControlStream(AudioManager.STREAM_MUSIC);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        screen=new Screen(this);
        gamepad=new Gamepad(this,this);
        setContentView(screen);
        screen.requestFocus();
    }

    @Override protected void onResume() {
        super.onResume();
        gamepad.start();
        screen.running=true;
        screen.before=0;
        screen.invalidate();
    }
    @Override protected void onPause() {
        gamepad.stop();
        screen.pause();
        screen.running=false;
        super.onPause();
    }
    @Override public void onWindowFocusChanged(boolean focus) {
        super.onWindowFocusChanged(focus);
        if(screen==null) return;
        if(focus){
            getWindow().getInsetsController().hide(WindowInsets.Type.systemBars());
            screen.before=0;
            screen.invalidate();
        }else {gamepad.reset();screen.pause();}
    }
    @Override protected void onDestroy() {
        screen.releaseResources();
        super.onDestroy();
    }
    @SuppressWarnings("deprecation") // Android TV 12 dispatches legacy Back.
    @Override public void onBackPressed() { screen.down(5);screen.up(5); }
    @Override public void padChanged(int before,int now) {
        screen.clearTaps();
        screen.game.padInput(before,now);
        screen.invalidate();
    }
    @Override public void padLost() {
        screen.game.padLost();
        screen.invalidate();
    }
    @Override public boolean dispatchGenericMotionEvent(MotionEvent event) {
        return gamepad.motion(event) || super.dispatchGenericMotionEvent(event);
    }
    @Override public boolean dispatchKeyEvent(KeyEvent event) {
        if(gamepad.key(event)) return true;
        int key;
        switch(event.getKeyCode()){
            case KeyEvent.KEYCODE_A:
            case KeyEvent.KEYCODE_DPAD_LEFT: key=0;break;
            case KeyEvent.KEYCODE_D:
            case KeyEvent.KEYCODE_DPAD_RIGHT: key=1;break;
            case KeyEvent.KEYCODE_DPAD_UP: key=2;break;
            case KeyEvent.KEYCODE_DPAD_DOWN: key=3;break;
            case KeyEvent.KEYCODE_SPACE:
            case KeyEvent.KEYCODE_DPAD_CENTER:
            case KeyEvent.KEYCODE_ENTER:
            case KeyEvent.KEYCODE_NUMPAD_ENTER:
            case KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE: key=4;break;
            case KeyEvent.KEYCODE_P: key=10;break;
            case KeyEvent.KEYCODE_BACK:
            case KeyEvent.KEYCODE_ESCAPE: key=5;break;
            case KeyEvent.KEYCODE_X: key=6;break;
            case KeyEvent.KEYCODE_G:
            case KeyEvent.KEYCODE_PROG_BLUE: key=7;break;
            case KeyEvent.KEYCODE_M:
            case KeyEvent.KEYCODE_PROG_YELLOW: key=8;break;
            default: return super.dispatchKeyEvent(event);
        }
        if(event.getAction()==KeyEvent.ACTION_DOWN && event.getRepeatCount()==0) screen.down(key);
        if(event.getAction()==KeyEvent.ACTION_UP) screen.up(key);
        return true;
    }
    private final class Screen extends View implements Port {
        final SharedPreferences prefs;
        final Bitmap[][] banks=new Bitmap[2][12];
        final Typeface[] fonts=new Typeface[2];
        final SoundPool pool;
        final AudioAttributes audio=new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_GAME)
            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC).build();
        final int[] fx=new int[13];
        final Rect src=new Rect();
        final RectF dst=new RectF();
        final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);
        final Paint brush=new Paint();
        final Game game;
        int bank, loaded, track=-1;
        boolean running,prepared;
        MediaPlayer music;
        long before;
        double accumulator;
        Canvas canvas;
        final boolean[] tap=new boolean[4];
        final boolean[] releaseTap=new boolean[4];
        Screen(Context context) {
            super(context);
            setFocusable(true);
            prefs=getSharedPreferences("sisters-v1",MODE_PRIVATE);
            paint.setTextAlign(Paint.Align.CENTER);
            fonts[0]=Typeface.createFromAsset(getAssets(),"LilitaOne.ttf");
            fonts[1]=Typeface.createFromAsset(getAssets(),"Jersey10.ttf");
            pool=new SoundPool.Builder().setMaxStreams(10).setAudioAttributes(audio).build();
            pool.setOnLoadCompleteListener((p,s,result)->{
                if(result!=0) Log.e("Sisters","Decoding sound "+s+" failed");
                else if(++loaded==fx.length) Log.i("Sisters","13 effects ready");
            });
            try {
                for(int i=0;i<fx.length;i++){
                    try(AssetFileDescriptor fd=getAssets().openFd("fx"+i+".wav")){
                        fx[i]=pool.load(fd,1);
                    }
                }
                for(int i=0;i<=10;i++){
                    String part=i==0?"title":i==9?"ground":i==10?"sprites":"sky"+(i-1);
                    banks[0][i]=decode(part+".webp");
                    banks[1][i]=decode("r"+part+".png");
                }
                banks[0][11]=banks[1][11]=decode("ui.png");
            }catch(IOException ex){throw new IllegalStateException(ex);}
            game=new Game(this,true);
        }
        Bitmap decode(String name) throws IOException {
            try(InputStream input=getAssets().open(name)){
                Bitmap b=BitmapFactory.decodeStream(input);
                if(b==null) throw new IOException("Missing bitmap "+name);
                return b;
            }
        }
        public int get(int i) { return prefs.getInt("k"+i,0); }
        public void put(int i,int v) { prefs.edit().putInt("k"+i,v).apply(); }
        public void style(boolean retro) {
            bank=retro?1:0;
            brush.setFilterBitmap(!retro);
            paint.setTypeface(fonts[bank]);
        }
        public void sound(int id) { float v=id==2?.45f:.63f;pool.play(fx[id],v,v,1,0,1); }
        public void music(int i) {
            if(i<0){
                if(prepared && music!=null) music.pause();
                if(!prepared) closeTrack();
                return;
            }
            if(track==i && prepared){music.start();return;}
            closeTrack();
            try(AssetFileDescriptor fd=getAssets().openFd("music"+i+".wav")){
                track=i;
                music=new MediaPlayer();
                music.setAudioAttributes(audio);
                music.setDataSource(fd.getFileDescriptor(),fd.getStartOffset(),fd.getLength());
                music.setLooping(true);
                music.setVolume(.38f,.38f);
                music.setOnPreparedListener(player->{
                    if(player!=music) return;
                    prepared=true;
                    if(running && game.mode==game.PLAY && game.soundOn) player.start();
                    Log.i("Sisters","Music ready "+track);
                });
                music.setOnErrorListener((player,what,extra)->{
                    Log.e("Sisters","Music error "+what+" "+extra);
                    if(player==music) closeTrack();
                    return true;
                });
                music.prepareAsync();
            }catch(IOException|IllegalStateException ex){Log.e("Sisters","Music",ex);closeTrack();}
        }
        void closeTrack() {
            if(music!=null){music.release();music=null;}
            track=-1;
            prepared=false;
        }
        void releaseResources() { closeTrack(); pool.release(); }
        public void fullscreen() {}
        public void leave() { finish(); }
        public void box(double x,double y,double w,double h,double r,int color) {
            paint.setColor(color);
            dst.set((float)x,(float)y,(float)(x+w),(float)(y+h));
            canvas.drawRoundRect(dst,(float)r,(float)r,paint);
        }
        public void line(double x1,double y1,double x2,double y2,int color) {
            paint.setColor(color);
            paint.setStrokeCap(Paint.Cap.ROUND);
            paint.setStrokeWidth(5);
            canvas.drawLine((float)x1,(float)y1,(float)x2,(float)y2,paint);
        }
        public void text(String text,double x,double y,double size,int color,double width){
            paint.setTextSize((float)size);
            paint.setColor(color);
            paint.setTextScaleX(1);
            float measured=paint.measureText(text);
            if(measured>width) paint.setTextScaleX((float)width/measured);
            canvas.drawText(text,(float)x,(float)(y+size*(bank==1?.268:.324)),paint);
        }
        public void image(int id,double u,double v,double sw,double sh,double x,double y,double w,double h,boolean flip,double alpha) {
            Bitmap img=banks[bank][id];
            int iw=img.getWidth(),ih=img.getHeight();
            int left=(int)Math.round(iw*u),top=(int)Math.round(ih*v);
            src.set(left,top,Math.max(left+1,(int)Math.round(iw*(u+sw))),Math.max(top+1,(int)Math.round(ih*(v+sh))));
            dst.set((float)x,(float)y,(float)(x+w),(float)(y+h));
            brush.setAlpha((int)Math.round(alpha*255));
            if(flip){canvas.save();canvas.scale(-1,1,dst.centerX(),dst.centerY());}
            canvas.drawBitmap(img,src,dst,brush);
            if(flip) canvas.restore();
        }
        void down(int key){
            game.touchMode(false);
            game.press(key);
            if(key<4){tap[key]=true;releaseTap[key]=false;}
            invalidate();
        }
        void up(int key){
            if(game.pad) return;
            if(key<4 && tap[key]) releaseTap[key]=true;
            else game.release(key);
        }
        void clearTaps() {
            for(int i=0;i<4;i++){tap[i]=false;releaseTap[i]=false;}
        }
        void pause() {
            game.blur();
            clearTaps();
            pool.autoPause();
            before=0;
        }
        @Override protected void onDraw(Canvas c) {
            if(!running) return;
            long now=System.nanoTime();
            if(before!=0) accumulator+=Math.min(.1,(now-before)*1e-9);
            before=now;
            while(accumulator>=1.0/60){
                game.tick();
                for(int i=0;i<4;i++){
                    tap[i]=false;
                    if(releaseTap[i]){game.release(i);releaseTap[i]=false;}
                }
                accumulator-=1.0/60;
            }
            canvas=c;
            c.save();
            float zoom=Math.min(getWidth()/1280f,getHeight()/720f);
            c.translate((getWidth()-1280*zoom)*.5f,(getHeight()-720*zoom)*.5f);
            c.scale(zoom,zoom);
            c.clipRect(0,0,1280,720);
            game.draw();
            c.restore();
            canvas=null;
            if(game.mode==game.PLAY||game.mode==game.CLEAR) postInvalidateOnAnimation();
            else if(game.mode==game.HOME && bank==0) postInvalidateDelayed(40);
        }
    }
}

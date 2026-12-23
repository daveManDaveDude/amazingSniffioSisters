package uk.co.davemandave.sniffiosisters.tv;

import java.io.*;
import uk.co.davemandave.controls.PadState;

// Re-run browser input traces against javac's actual simulation, including all 8 bosses.
public final class Replay implements Port {
    final int[] save=new int[210];
    public int get(int k){return save[k];}
    public void put(int k,int value){save[k]=value;}
    public void sound(int i){}
    public void music(int i){}
    public void leave(){}
    public void fullscreen(){}
    public void style(boolean b){}
    public void image(int id,double u,double v,double w,double h,double x,double y,double size,double height,boolean f,double alpha){
        if(u<0||u+w>1.00001||v<0||v+h>1.00001||size<=0||height<=0||!Double.isFinite(x+y)) throw new AssertionError("Sprite bounds");
    }
    public void box(double x,double y,double w,double h,double r,int c){}
    public void line(double x1,double y1,double x2,double y2,int c){}
    public void text(String label,double x,double y,double size,int c,double max){}
    String run(String line){
        String[] input=line.split(" ");
        int level=Integer.parseInt(input[0]);
        save[0]=level;
        save[1]=level;
        save[4]=Integer.parseInt(input[1]);
        boolean controller=input[2].equals("2");
        Game g=new Game(this,!input[2].equals("0"));
        PadState pad=new PadState();
        g.draw();
        if(controller) {g.padInput(0,PadState.CROSS);g.padInput(PadState.CROSS,0);}
        else {g.press(4);g.release(4);}
        int prev=1;
        StringBuilder out=new StringBuilder();
        for(int i=0;i<input[3].length();i++){
            int mask=input[3].charAt(i)-'0';
            int a=mask&3,b=prev&3;
            if(controller){
                int before=pad.value();
                pad.motion(a-1,.76f,0,0,0,0,0,0);
                pad.button(PadState.CROSS,(mask&4)!=0);
                if(before!=pad.value()) g.padInput(before,pad.value());
            }else if(a!=b){
                if(b!=1) g.release(b==2?1:0);
                if(a!=1) g.press(a==2?1:0);
            }
            if(!controller && (mask&4)!=(prev&4)){
                if((mask&4)!=0)g.press(4);
                else g.release(4);
            }
            prev=mask;
            g.tick();
            if(i%47==0){
                g.draw();
                out.append(Math.round(g.x*100)).append(',').append(Math.round(g.y*100)).append(',').append(g.hp).append(',').append(g.coins).append(',').append(g.bones).append(',').append(g.checkpoint).append(',').append(g.bossHP).append(' ');
            }
        }
        g.draw();
        if(g.mode!=g.CLEAR||g.bones!=7||save[0]!=level+1||save[10+level]!=7||save[90+level]!=0)throw new AssertionError("Stage "+level);
        return out.toString().trim();
    }
    public static void main(String[] args)throws Exception{
        // A pad can report the same physical press on both input channels.
        PadState pad=new PadState();
        pad.button(PadState.RIGHT,true);
        pad.motion(.6f,.2f,0,0,1,0,0,.6f);
        pad.button(PadState.RIGHT,false);
        if(pad.value()!=(PadState.RIGHT|PadState.RIGHT<<4|PadState.R2)) throw new AssertionError("hat");
        pad.motion(.4f,0,0,0,0,0,0,.4f);
        if(pad.value()!=(PadState.RIGHT<<4|PadState.R2)) throw new AssertionError("hysteresis");
        pad.motion(.2f,0,.8f,0,0,0,0,.2f);
        if(pad.value()!=PadState.RIGHT<<8) throw new AssertionError("right stick");
        pad.clear();
        if(pad.value()!=0) throw new AssertionError("stuck input");
        BufferedReader reader=new BufferedReader(new InputStreamReader(System.in));
        String line;
        while((line=reader.readLine())!=null)System.out.println(new Replay().run(line));
    }
}

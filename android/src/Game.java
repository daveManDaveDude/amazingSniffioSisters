package uk.co.davemandave.sniffiosisters.tv;

/** Fixed 60 Hz simulation. Coordinates use feet for the player and top edges for ledges.
 *  Keep the shared section in the portable subset handled by tools/browser.mjs. */
final class Game {
    final Port io;
    final boolean tv;
    Game(Port platform, boolean television) {
        io=platform;
        tv=television;
        init();
    }

    // BEGIN SHARED
    static final class E {
        double x, y, w, h, vx, vy, start, base, t, phase;
        int kind, n;
        boolean gone;
    }

    int HOME=0, PLAY=1, PAUSE=2, MAP=3, HELP=4, CLEAR=5, CHECK=6;
    int LEFT=0, RIGHT=1, UP=2, DOWN=3, OK=4, BACK=5, SWAP=6, STYLE=7, AUDIO=8, FULL=9;
    int COIN=16, BONE=17, HEART=18, SHIELD=19, CRATE=20, BELL=21, GATE=22, SPRING=23;
    int PUFF=24, CRAB=25, BEE=26, DROP=27, KING=28, FIRE=29, THORNS=30, FLOWER=31;
    int FLOOR=0, LEDGE=1, LIFT=2, FERRY=3, FADE=4, BELT=5;
    String[] worlds = {"Breezy Bluffs","Coral Coast","Fernwood","Amber Canyon","Frostfall","Glowstone","Clockwork Sky","Ember Keep"};
    String[] rulers = {"Bramble","Captain Claw","Queen Buzz","Rollo","Frostfang","Geode","Tick Tock","Emberwing"};
    String[] names = {
        "First Flight","Daisy Steps","Updraft Alley","King of the Hill",
        "Shell Shore","Tidal Hop","Lighthouse Leap","The Pirate King",
        "Root Run","Canopy Climb","Honeycomb Hollow","Thorn Crown",
        "Dune Dash","Crumble Crossing","Mirage Mile","Sundown Showdown",
        "Snowdrift","Frozen Falls","Slippery Summit","King on Ice",
        "Echo Steps","Amethyst Abyss","Crystal Lift","The Hollow Throne",
        "Skyway","Gearshift","Airship Alley","King of the Clouds",
        "Cinder Pass","Magma March","Inferno Ascent","The Last Crown"
    };
    // Each symbol is an authored encounter. Bars are safe checkpoint terraces.
    // The three @ symbols are different elevated treasure routes in every stage.
    String[] routes = {
        "ac@|gpd@|seh@|agp", "dp@g|eh@c|dpg@|sega", "sg@e|chp@|uj@d|shug", "eg@p|hsc@|up@g|K",
        "pr@c|jgp@|er@d|phrg", "jh@d|plr@|js@g|hdrl", "sr@u|ld@j|rp@l|jguh", "rp@g|jlu@|r@he|K",
        "be@j|dlr@|cg@b|esju", "du@p|uhu@|bs@l|dhjb", "bp@b|uhj@|lr@b|ubsp", "br@h|lbu@|uj@b|K",
        "rt@b|hpj@|ul@t|bejr", "ft@d|lfb@|tf@r|ghfu", "jrf@|btu@|sj@f|tlfb", "fh@u|rbt@|lu@f|K",
        "dg@r|ebh@|sj@u|rfjp", "slf@|jhu@|pl@r|lsbj", "bf@j|uft@|jl@b|rhfu", "lt@u|bfj@|sj@p|K",
        "ubt@|fuj@|hs@b|tjlr", "lft@|ub@f|rjl@|fhtu", "sus@|ujlb@|fl@u|dbuf", "buf@|jt@l|ufs@|K",
        "lv@h|jsb@|lt@v|fulj", "vft@|blv@|uv@j|svbt", "bhv@|sluj@|vb@f|uvlj", "vbt@|lj@f|huv@|K",
        "tq@r|fuq@|bj@t|qslv", "qbf@|tv@q|lqjs@|fqbv", "lvq@|ufqj@|vt@b|sqfu", "bqfv@|jtlq@|fuq@v|K"
    };
    int mode=0, focus=1, level=0, world=0, page=0, hero=0, unlocked=0, last=0;
    int hp=3, checkpoint=0, coins=0, bones=0, savedCoins=0, savedBones=0;
    int[] best=new int[32];
    int[] records=new int[32];
    int[] stops=new int[32];
    boolean retro=false, soundOn=true, touch=false, shield=false, grounded=true, faceLeft=false;
    boolean pad=false, disconnected=false;
    int padLights=0;
    String padResult="";
    boolean[] held=new boolean[10];
    double x=0,y=0,vx=0,vy=0,cam=0,goal=0,distance=0,arena=0,walk=0;
    int time=0,clock=0,death=0,coyote=0,buffer=0,inv=0,stun=0,ride=-1,land=0;
    int bossHP=0, bossMax=0, bossTimer=0, toastTime=0, intro=0, startHold=0;
    int recentDir=0, glide=0, grace=0;
    String toast="";
    E[] blocks=new E[160];
    E[] items=new E[400];
    E[] sparks=new E[100];
    E[] buttons=new E[32];
    double[] bells=new double[4];
    int num=0, count=0, nb=0, cursor=0, treasure=0;
    double ground=574;
    int floor(double n) { return (int)Math.floor(n); }
    double clamp(double n, double lo, double hi) { return Math.max(lo,Math.min(n,hi)); }
    int bounded(int n, int high) { return Math.max(0,Math.min(high,n)); }
    int bits(int n) { return (n&1)+((n>>1)&1)+((n>>2)&1); }
    String number(int n) { return Integer.toString(1+floor(n/4.0))+"-"+(1+n%4); }
    int total() {
        int sum=0;
        for(int i=0;i<32;i++) sum+=bits(best[i]);
        return sum;
    }
    void init() {
        for(int i=0;i<blocks.length;i++) blocks[i]=new E();
        for(int i=0;i<items.length;i++) items[i]=new E();
        for(int i=0;i<sparks.length;i++) sparks[i]=new E();
        for(int i=0;i<buttons.length;i++) buttons[i]=new E();
        unlocked=bounded(io.get(0),32);
        last=bounded(io.get(1),Math.min(31,unlocked));
        retro=io.get(2)==1;
        soundOn=io.get(3)!=1;
        hero=bounded(io.get(4),1);
        for(int i=0;i<32;i++){
            best[i]=bounded(io.get(10+i),7);
            records[i]=bounded(io.get(50+i),999);
            stops[i]=bounded(io.get(90+i),3);
        }
        level=last;
        io.style(retro);
    }
    void effect(int id) {
        if(soundOn) io.sound(id);
    }
    void song() {
        io.music(soundOn && mode==PLAY ? world : -1);
    }
    void message(String msg) {
        toast=msg;
        toastTime=96;
    }
    E block(int kind, double bx, double by, double w) {
        E b=blocks[num++];
        b.kind=kind;
        b.start=bx;
        b.x=bx;
        b.base=by;
        b.y=by;
        b.w=w;
        b.phase=bx*0.012;
        b.n=0;
        b.gone=false;
        b.t=0;
        return b;
    }
    E item(int kind, double ix, double iy) {
        E e=items[count++];
        e.kind=kind;
        e.x=ix;
        e.y=iy;
        e.start=ix;
        e.base=iy;
        e.vx=0;
        e.vy=0;
        e.n=0;
        e.w=0;
        e.t=0;
        e.phase=ix*0.011;
        e.gone=false;
        return e;
    }
    void path(double bx,double by,int n,double step,double height) {
        for(int i=0;i<n;i++) item(COIN,bx+i*step,by-height*Math.sin(Math.PI*i/(n-1.0)));
    }
    void patrol(int kind,double ix,double iy,double range) {
        E e=item(kind,ix,iy);
        e.w=range;
    }
    void piece(int c,double p) {
        double g=ground;
        int mob=world==1?CRAB:world==4||world==5?DROP:PUFF;
        double w=630;
        if(c=='g' || c=='j' || c=='h'){
            double gap=(c=='g'?108:c=='j'?158:135)+world*4;
            block(FLOOR,p,g,200);
            path(p+155,g-68,6,(gap+95)/5,98);
            if(c=='h'){
                block(FLOOR,p+200+gap,g-52,204);
                path(p+390+gap,g-125,5,53,72);
                block(FLOOR,p+404+2*gap,g,218);
                w=622+2*gap;
            }else{
                block(FLOOR,p+200+gap,g,302);
                w=502+gap;
            }
        }else if(c=='l'||c=='f'||c=='u'){
            block(FLOOR,p,g,160);
            if(c=='l'){
                block(FERRY,p+324,g-40,182);
                block(FLOOR,p+681,g,204);
                path(p+200,g-135,8,62,48);
                w=885;
            }else{
                int kind=c=='u'?LIFT:FADE;
                for(int i=0;i<3;i++){
                    // The last landing is deeper to catch Nell at full stride downhill.
                    double start=p+285+i*270+(i==2?44:0);
                    block(kind,start,g-55-(i%2)*57,i==2?225:171);
                    path(start+(i==2?60:39),g-124-(i%2)*57,3,43,18);
                }
                block(FLOOR,p+1210,g,265);
                w=1475;
            }
        }else if(c=='K'){
            w=1380;
            block(FLOOR,p,g,w);
            arena=p+70;
            bossMax=3+floor(world/3.0);
            bossHP=bossMax;
            E k=item(KING,p+862,g);
            k.vx=-2.65-world*0.2;
            k.t=118;
            if(world>=1) block(LEDGE,p+312,g-142,158);
            if(world>=3) block(LEDGE,p+900,g-142,158);
        }else{
            if(c=='@') w=830;
            if(c=='s') w=820;
            if(c=='d') w=820;
            if(c=='v') w=780;
            block(c=='v'?BELT:FLOOR,p,g,w);
            if(c=='a'){
                path(p+110,g-60,6,62,53);
                item(FLOWER,p+544,g);
            }else if(c=='c'){
                item(CRATE,p+157,g-144).n=SHIELD;
                path(p+355,g-77,4,50,60);
                patrol(mob,p+430,g,111);
            }else if(c=='p'||c=='r'||c=='e'){
                patrol(c=='r'?CRAB:c=='e'?DROP:mob,p+285,g,142);
                path(p+150,g-95,6,58,67);
                if(c=='p') item(CRATE,p+522,g-142).n=HEART;
            }else if(c=='@'){
                int variant=(treasure+world+level%4)%3;
                double high=variant==1?228:variant==2?191:213;
                block(variant==1 && world>=3?FADE:LEDGE,p+93,g-103,232);
                block(LEDGE,p+363,g-high,250);
                item(BONE,p+490,g-high-64).n=1<<treasure++;
                path(p+142,g-163,3,57,25);
                if(variant==2) {
                    block(LEDGE,p+654,g-104,143);
                    item(CRATE,p+207,g-243).n=HEART;
                }
                path(p+622,g-183,4,47,-36);
                if(level>0) patrol(mob,p+470,g,123);
            }else if(c=='s'){
                item(SPRING,p+172,g);
                path(p+220,g-202,5,48,111);
                block(LEDGE,p+349,g-247,217);
                item(SHIELD,p+458,g-310);
                path(p+583,g-206,4,46,-57);
            }else if(c=='d'){
                for(int i=0;i<3;i++){
                    double high=i==1?193:102;
                    block(LEDGE,p+114+i*220,g-high,151);
                    path(p+135+i*220,g-high-52,3,52,19);
                }
                patrol(mob,p+390,g,90);
            }else if(c=='b'){
                patrol(BEE,p+288,g-95,124);
                path(p+178,g-46,5,60,0);
                item(CRATE,p+523,g-149).n=HEART;
            }else if(c=='t'||c=='q'||c=='v'){
                item(c=='q'?FIRE:THORNS,p+210,g);
                path(p+112,g-98,5,49,77);
                if(c=='v') patrol(PUFF,p+544,g,83);
                else if(c=='q') item(FIRE,p+472,g);
                else item(THORNS,p+480,g);
                path(p+385,g-99,5,46,65);
            }
        }
        distance+=w;
    }
    void layout() {
        num=0;
        count=0;
        treasure=0;
        bossHP=0;
        bossMax=0;
        bossTimer=0;
        arena=0;
        block(FLOOR,0,ground,225);
        item(FLOWER,45,ground);
        bells[0]=125;
        distance=225;
        String route=routes[level];
        int section=0;
        for(int i=0;i<route.length();i++){
            int c=route.charAt(i);
            if(c=='|'){
                block(FLOOR,distance,ground,402);
                bells[++section]=distance+195;
                item(BELL,distance+195,ground).n=section;
                item(FLOWER,distance+114,ground);
                distance+=402;
            }else piece(c,distance);
        }
        block(FLOOR,distance,ground,618);
        goal=distance+285;
        item(GATE,goal,ground);
        item(FLOWER,goal+148,ground);
        distance+=618;
    }
    void clearInput() {
        for(int i=0;i<held.length;i++) held[i]=false;
        glide=0;
        grace=0;
        buffer=0;
        recentDir=0;
    }
    void respawn() {
        layout();
        for(int i=0;i<count;i++){
            E e=items[i];
            if(e.kind==BONE) e.gone=(savedBones&e.n)!=0;
            if(e.x<bells[checkpoint] && (e.kind==COIN||e.kind==CRATE||e.kind==SHIELD)) e.gone=true;
        }
        for(int i=0;i<sparks.length;i++) sparks[i].t=0;
        x=bells[checkpoint];
        y=ground;
        cam=Math.max(0,x-354);
        vx=0;
        vy=0;
        walk=0;
        faceLeft=false;
        hp=3;
        shield=false;
        ride=-1;
        death=0;
        inv=checkpoint>0?85:0;
        grounded=true;
        stun=0;
        buffer=0;
        coyote=6;
        glide=0;
        bones=savedBones;
        coins=savedCoins;
        toastTime=0;
        startHold=0;
    }
    void begin(int stage,boolean restart) {
        level=stage;
        world=floor(stage/4.0);
        last=stage;
        io.put(1,last);
        if(restart){stops[stage]=0;io.put(90+stage,0);}
        checkpoint=stops[stage];
        savedBones=checkpoint>0?bounded(io.get(130+stage),7):0;
        savedCoins=checkpoint>0?bounded(io.get(170+stage),999):0;
        time=0;
        intro=136;
        clearInput();
        respawn();
        mode=PLAY;
        focus=0;
        effect(0);
        song();
    }
    void clearStage() {
        mode=CLEAR;
        focus=1;
        clearInput();
        best[level]|=bones;
        records[level]=Math.max(coins,records[level]);
        stops[level]=0;
        unlocked=Math.max(unlocked,level+1);
        last=Math.min(level+1,31);
        io.put(0,unlocked);
        io.put(1,last);
        io.put(10+level,best[level]);
        io.put(50+level,records[level]);
        io.put(90+level,0);
        song();
        effect(10);
        burst(x,y-64,42,2);
    }

    void burst(double bx,double by,int amount,int type) {
        for(int i=0;i<amount;i++){
            E a=sparks[cursor++%sparks.length];
            double angle=cursor*2.3999;
            double speed=1.8+(cursor%9)*0.49;
            a.x=bx;
            a.y=by;
            a.vx=speed*Math.cos(angle);
            a.vy=speed*Math.sin(angle)-(type==2?6:1.8);
            a.t=type==2?78:22+cursor%13;
            a.kind=type;
        }
    }
    void hurt(boolean pit) {
        if(death>0||(!pit && inv>0)) return;
        if(!pit && shield){
            shield=false;
            burst(x,y-40,13,3);
            inv=85;
            effect(7);
            return;
        }
        hp=pit?0:hp-1;
        effect(7);
        if(hp<=0){
            death=46;
            vy=-8.5;
            toastTime=0;
        }else{
            inv=100;
            stun=12;
            glide=0;
            vx=faceLeft?3.5:-3.5;
            vy=-6.7;
            grounded=false;
            ride=-1;
        }
    }
    void platforms() {
        for(int i=0;i<num;i++){
            E b=blocks[i];
            if(b.kind==FLOOR||b.kind==LEDGE||b.gone) continue;
            double ox=b.x, oy=b.y;
            if(b.kind==LIFT) b.y=b.base+Math.sin(b.phase+time*0.031)*38;
            if(b.kind==FERRY) b.x=b.start+Math.sin(b.phase+time*0.026)*78;
            if(b.kind==FADE && b.t>0){
                b.t++;
                if(b.t>55) b.y+=Math.min(13,(b.t-55)*0.7);
                if(b.t>198){ b.t=0;b.y=b.base; }
            }
            if(i==ride && grounded){
                x+=b.x-ox;
                y+=b.y-oy;
                if(b.kind==BELT) x-=1.27;
            }
        }
    }
    void movement() {
        platforms();
        boolean assisted=tv&&!pad;
        int dir=(held[RIGHT]?1:0)-(held[LEFT]?1:0);
        if(grace>0) grace--;
        if(dir!=0){recentDir=dir;grace=15;glide=assisted&&!grounded?dir:0;}
        if(assisted && dir==0 && glide!=0) dir=glide;
        if(grounded) coyote=6;
        else if(coyote>0) coyote--;
        if(buffer>0 && coyote>0 && stun==0){
            coyote=0;
            buffer=0;
            vy=hero==0?-14.75:-13.92;
            grounded=false;
            ride=-1;
            if(assisted && dir==0 && grace>0){dir=recentDir;glide=dir;}
            if(assisted && dir!=0) glide=dir;
            burst(x,y-7,5,1);
            effect(1);
        }
        if(buffer>0) buffer--;
        double cap=hero==0?5.85:6.54;
        boolean ice=world==4 && grounded;
        double accel=grounded?(ice?0.48:0.95):0.58;
        double friction=grounded?(ice?0.22:0.96):0.29;
        if(stun==0){
            if(dir!=0){
                faceLeft=dir<0;
                vx=clamp(vx+dir*accel,-cap,cap);
            }else if(Math.abs(vx)<=friction) vx=0;
            else vx+=vx<0?friction:-friction;
        }
        if(!assisted && vy< -6.3 && !held[OK] && !held[UP] && startHold==0) vy*=0.76;
        if(startHold>0) startHold--;
        double lo=bossTimer>0&&bossHP>0?arena+5:26;
        double hi=bossHP>0?arena+1060:distance-22;
        x=clamp(x+vx,lo,hi);
        double oldY=y;
        vy=Math.min(16,vy+0.58);
        y+=vy;
        boolean was=grounded;
        grounded=false;
        ride=-1;
        if(vy>=0){
            for(int i=0;i<num;i++){
                E b=blocks[i];
                if(b.gone||x+18<=b.x||x-18>=b.x+b.w||oldY>b.y+4.2||y<b.y||b.y>710) continue;
                y=b.y;
                vy=0;
                grounded=true;
                ride=i;
                if(b.kind==FADE && b.t==0) b.t=1;
            }
        }
        if(grounded){
            if(!was){
                glide=0;
                land=6;
                if(y-oldY>5) burst(x,y-4,5,1);
            }
            walk+=Math.abs(vx);
            if(Math.abs(vx)>4 && time%6==0) burst(x+(faceLeft?19:-19),y-6,1,1);
        }
        if(y>775) hurt(true);
    }
    void hitCrate(E e) {
        if(e.gone||Math.abs(x-e.x)>44) return;
        if(vy<0 && y-62<=e.y+28 && y-vy-62>=e.y+24){
            e.gone=true;
            vy=2;
            burst(e.x,e.y,16,0);
            if(e.n==SHIELD) shield=true;
            else hp=Math.min(3,hp+1);
            message(e.n==SHIELD?"Shield up!":"Heart treat!");
            effect(6);
        }else if(vy>=0 && y>=e.y-26 && y-vy<=e.y-22){
            y=e.y-26;
            vy=0;
            grounded=true;
            ride=-1;
            glide=0;
        }
    }
    void boss(E k) {
        if(x<arena && bossTimer==0) return;
        if(bossTimer==0){
            message(rulers[world]+"  •  Jump on the crown!");
            effect(12);
        }
        bossTimer++;
        if(k.n>0) k.n--;
        k.t--;
        if(k.t<=0 && k.y>=ground){
            double speed=3.0+world*0.26;
            k.vy=-7.4-world*0.48;
            k.t=144-world*7;
            // Each crown has its own rhythm. A crouch always precedes the charge.
            if(world==1){k.vy=-4.8;speed=5.2;}
            if(world==2){k.vy=-8;speed=3.8;}
            if(world==3){k.vy=-3;speed=6.2;k.t=101;}
            if(world==4){k.vy=-11.5;speed=3.1;k.t=120;}
            if(world==5){k.vy=-9.8;speed=2.9;k.t=86;}
            if(world==6){speed=bossHP%2==0?6.8:3.1;k.t=89;}
            if(world==7){k.vy=bossHP%2==0?-6.6:-10;speed=5.2;}
            k.vx=(x>k.x?1:-1)*speed;
            effect(4);
        }
        if(k.t>24 || k.y<ground) k.x+=k.vx;
        if(k.x<=arena+88 || k.x>=arena+1000) k.vx=k.x<=arena+88?Math.abs(k.vx):-Math.abs(k.vx);
        k.vy+=world==2?0.31:world==7?0.38:0.49;
        k.y+=k.vy;
        if(k.y>ground){
            if(k.vy>4) burst(k.x,ground,9,1);
            k.y=ground;
            k.vy=0;
        }
    }
    void enemy(E e) {
        int k=e.kind;
        boolean king=k==KING;
        if(king) boss(e);
        else{
            double t=time*(k==CRAB?0.038:0.022+world*0.00075)+e.phase;
            e.x=e.start+Math.sin(t)*e.w;
            if(k==BEE) e.y=e.base+42*Math.sin(t*1.68);
            if(k==DROP) e.y=e.base-Math.abs(Math.sin(t*1.85))*81;
            if(k==FIRE) e.y=e.base-Math.max(0,Math.sin(t*1.8))*108;
        }
        double top=e.y-(king?100:k==THORNS?32:k==BEE?48:47);
        if(Math.abs(x-e.x)>(king?65:39)||y<top||y-56>e.y||e.n>0) return;
        if(k!=FIRE && k!=THORNS && vy>0 && y-vy<=top+17){
            if(king){
                bossHP--;
                e.n=46;
                e.vx=e.x>x?3.8:-3.8;
                if(bossHP==0){
                    e.gone=true;
                    message("Crown cleared!");
                    burst(e.x,e.y-75,32,2);
                    effect(10);
                }
            }else e.gone=true;
            coins+=king?5:1;
            burst(e.x,e.y-32,13,0);
            vy=king?-13.7:-10.2;
            startHold=king?22:10;
            grounded=false;
            glide=0;
            effect(4);
        }else hurt(false);
    }
    void interact() {
        for(int i=0;i<count;i++){
            E e=items[i];
            if(e.gone || Math.abs(e.start-x)>1400) continue;
            int k=e.kind;
            double dx=Math.abs(x-e.x);
            if(k==BELL && e.n>checkpoint && x>=e.x){
                checkpoint=e.n;
                stops[level]=checkpoint;
                savedBones=bones;
                savedCoins=coins;
                hp=3;
                io.put(130+level,bones);
                io.put(170+level,coins);
                io.put(90+level,checkpoint);
                effect(5);
                burst(e.x,ground-85,24,2);
                message("Checkpoint "+checkpoint+" / 3");
            }else if(k==GATE && x>=goal-24 && bossHP==0){
                clearStage();
                return;
            }else if(k==CRATE) hitCrate(e);
            else if(k==SPRING && dx<41 && vy>=0 && y>=e.y-26 && y<=e.y+10){
                vy=-20.4;
                grounded=false;
                startHold=31;
                e.t=14;
                effect(8);
                burst(x,y,12,3);
                if(tv&&!pad) glide=held[LEFT]?-1:held[RIGHT]?1:recentDir;
            }else if(k<=SHIELD && dx<39 && Math.abs(e.y-y+33)<53){
                e.gone=true;
                burst(e.x,e.y,8,0);
                if(k==COIN){coins++;effect(2);}
                else if(k==BONE){bones|=e.n;effect(3);message("Golden bone  "+bits(bones)+" / 3");}
                else if(k==SHIELD){shield=true;effect(6);message("Shield up!");}
                else hp=Math.min(3,hp+1);
            }else if(k>=PUFF && k<=THORNS) enemy(e);
            if(k==SPRING && e.t>0) e.t--;
        }
    }
    void tick() {
        clock++;
        if(mode==PAUSE||mode==HELP||mode==HOME||mode==MAP||mode==CHECK) return;
        for(int i=0;i<sparks.length;i++){
            E e=sparks[i];
            if(e.t<=0) continue;
            e.x+=e.vx;
            e.y+=e.vy;
            e.vy+=0.24;
            e.t--;
        }
        if(mode==CLEAR) return;
        time++;
        if(intro>0) intro--;
        if(toastTime>0) toastTime--;
        if(inv>0) inv--;
        if(stun>0) stun--;
        if(land>0) land--;
        if(death>0){
            vy+=0.63;
            y+=vy;
            death--;
            if(death==0){respawn();message(checkpoint>0?"Back at bell "+checkpoint:"Try again!");}
            return;
        }
        movement();
        if(death==0) interact();
        double target=bossTimer>0&&bossHP>0?arena-96:x-367;
        if(x-cam<308||x-cam>389||bossTimer>0) cam+=(target-cam)*0.105;
        cam=clamp(cam,0,distance-1280);
    }

    void touchMode(boolean active) {
        if(pad) clearInput();
        pad=false;
        disconnected=false;
        padLights=0;
        touch=active;
    }
    // Standard face buttons are bits 0..3. Only the D-pad can also jump or
    // swap in a run. A diagonal left stick should always be safe for running.
    int padDirections(int mask,boolean run) {
        int dirs=mask&61440;
        if(dirs==0) dirs=(mask>>4)&(run?49152:61440);
        if(!run && (dirs&12288)!=0) dirs=dirs&12288;
        return dirs;
    }
    int padKeys(int mask,boolean run) {
        int d=padDirections(mask,run);
        return ((d>>14)&3)|((d>>10)&12)|((mask&15)<<4)|((mask&512)<<1);
    }
    void padInput(int before,int now) {
        if(!pad && (now&~before)==0) return;
        if(!pad) clearInput();
        pad=true;
        touch=false;
        disconnected=false;
        if(mode==CHECK){
            padLights=(now&527)|padDirections(now,false);
            int fresh=padLights&~before;
            if((fresh&2)!=0){closeCheck();return;}
            if((fresh&1)!=0) padResult="Cross / A    •    Jump and select";
            else if((fresh&4)!=0) padResult="Square / X    •    Switch sisters";
            else if((fresh&8)!=0) padResult="Triangle / Y    •    Change graphics";
            else if((fresh&512)!=0) padResult="Options / Start    •    Pause and resume";
            else if((now&61440)!=0) padResult="D-pad    •    Run and navigate";
            else if((now&983040)!=0) padResult="Left stick    •    Run and navigate";
            return;
        }
        int prior=padKeys(before,mode==PLAY);
        int next=padKeys(now,mode==PLAY);
        int fresh=next&~prior;
        for(int i=0;i<8;i++) if(((prior&~next)&(1<<i))!=0) release(i);
        // A menu transition consumes the entire press, even with a chord.
        if((fresh&1024)!=0){press(10);return;}
        if((fresh&32)!=0){press(BACK);return;}
        if(mode!=PLAY && (fresh&16)!=0){press(OK);return;}
        for(int i=0;i<8;i++) if((fresh&(1<<i))!=0) press(i);
    }
    void padLost() {
        if(!pad) return;
        pad=false;
        disconnected=true;
        padResult="";
        blur();
    }
    void blur() {
        clearInput();
        padLights=0;
        if(mode==PLAY){ mode=PAUSE;focus=1;song(); }
    }
    void style(boolean value) {
        retro=value;
        io.style(retro);
        io.put(2,retro?1:0);
        effect(11);
    }
    void audio() {
        soundOn=!soundOn;
        io.put(3,soundOn?0:1);
        song();
        effect(11);
    }
    void swap() {
        hero=1-hero;
        io.put(4,hero);
        burst(x,y-39,16,3);
        message(hero==0?"Pippa  •  High jump":"Nell  •  Fast run");
        effect(9);
    }
    void home() {
        clearInput();
        mode=HOME;
        focus=1;
        song();
    }
    void selectMap() {
        mode=MAP;
        page=floor(last/4.0);
        focus=10+last%4;
        song();
    }
    void resume() {
        mode=PLAY;
        focus=0;
        clearInput();
        song();
    }
    void action(int id) {
        if(id==31||id==32){style(id==32);return;}
        if(id==33){audio();return;}
        if(id==34){io.fullscreen();return;}
        if(id==35){blur();return;}
        if(id==36){swap();return;}
        if(id==37){style(!retro);return;}
        if(id==38){home();return;}
        if(id==39){selectMap();return;}
        if(mode==HOME){
            if(id==1) begin(last,false);
            if(id==2) selectMap();
            if(id==3){mode=HELP;focus=1;}
        }else if(mode==HELP){
            if(id==2){mode=CHECK;focus=1;padResult="";padLights=0;}
            else home();
        }else if(mode==CHECK){
            closeCheck();
        }else if(mode==MAP){
            if(id>=10 && id<14 && page*4+id-10<=unlocked) begin(page*4+id-10,false);
            if(id>=15 && id<=22){page=id-15;focus=15+page;effect(11);}
        }else if(mode==PAUSE){
            if(id==1) resume();
            if(id==2){swap();resume();}
            if(id==3) begin(level,true);
            if(id==4) home();
        }else if(mode==CLEAR){
            if(id==1 && level<31) begin(level+1,false);
            else if(id==1) selectMap();
            else if(id==2) begin(level,true);
            else if(id==3) home();
        }
    }
    int findButton(double mx,double my) {
        for(int i=nb-1;i>=0;i--){
            E b=buttons[i];
            if(mx>=b.x && mx<=b.x+b.w && my>=b.y && my<=b.y+b.h) return b.kind;
        }
        return 0;
    }
    int hover(double mx,double my) {
        int id=findButton(mx,my);
        if(id>0 && mode!=PLAY) focus=id;
        return id;
    }
    int click(double mx,double my) {
        int id=findButton(mx,my);
        if(id>=40){
            press(id-40);
            return id-40;
        }
        if(id>0) action(id);
        return -1;
    }
    void navigate(int key) {
        if((mode==HOME||mode==PAUSE) && key==UP && focus==1){focus=31;effect(11);return;}
        if((mode==HOME||mode==PAUSE) && focus>=31 && focus<=34 && key==DOWN){focus=1;effect(11);return;}
        int here=-1;
        for(int i=0;i<nb;i++) if(buttons[i].kind==focus) here=i;
        if(here<0){focus=1;return;}
        E a=buttons[here];
        double min=100000;
        int next=focus;
        for(int i=0;i<nb;i++){
            E b=buttons[i];
            double dx=b.x+b.w*0.5-a.x-a.w*0.5;
            double dy=b.y+b.h*0.5-a.y-a.h*0.5;
            double forward=key==LEFT?-dx:key==RIGHT?dx:key==UP?-dy:dy;
            double side=Math.abs(key<2?dy:dx);
            if(forward<8 || (side>forward*1.6 && side>160)) continue;
            double cost=forward+side*2.4;
            if(cost<min){min=cost;next=b.kind;}
        }
        if(next!=focus) effect(11);
        focus=next;
    }
    void press(int key) {
        if(mode==CHECK){
            if(key==OK || key==BACK) closeCheck();
            return;
        }
        if(key==10){
            if(mode==PLAY) blur();
            else if(mode==PAUSE) resume();
            return;
        }
        if(key==STYLE){style(!retro);return;}
        if(key==AUDIO){audio();return;}
        if(key==FULL){io.fullscreen();return;}
        if(key==BACK){
            if(mode==PLAY) blur();
            else if(mode==HOME) io.leave();
            else home();
            return;
        }
        if(mode!=PLAY){
            if(key==OK) action(focus);
            else if(key>=0 && key<=DOWN) navigate(key);
            return;
        }
        held[key]=true;
        if(key==OK || key==UP) buffer=9;
        if(key==DOWN || key==SWAP) swap();
        if(key==LEFT||key==RIGHT){
            glide=0;
            recentDir=key==LEFT?-1:1;
            grace=15;
        }
    }
    void release(int key) {
        if(key>=0 && key<held.length) held[key]=false;
    }
    int white=0xffffffff, gold=0xffffd343, ink=0xff1a1649, dark=0xff100f36;
    int pink=0xffef2160, aqua=0xff00aebb, muted=0xffbacaff, soft=0xff47488d;
    void box(double left,double top,double w,double h,double radius,int color) {
        io.box(left,top,w,h,retro?0:radius,color);
    }
    void txt(String text,double cx,double cy,double size,int color,double width) {
        io.text(text,cx,cy,retro?size*1.22:size,color,width);
    }
    void art(int id,double left,double top,double w,double h) {
        io.image(id,0,0,1,1,left,top,w,h,false,1);
    }
    void sprite(int id,double cx,double cy,double w,double h,boolean flip,double alpha) {
        io.image(10,(id%8)/8.0,floor(id/8.0)/5.0,0.125,0.2,cx-w/2,cy-h/2,w,h,flip,alpha);
    }
    void stamp(int id,double cx,double cy,double size) {
        sprite(id,cx,cy,size,size,false,1);
    }
    void icon(int id,double cx,double cy,double size) {
        io.image(11,(id%8)/8.0,floor(id/8.0)/3.0,0.125,1.0/3,cx-size*0.5,cy-size*0.5,size,size,false,1);
    }
    void hit(int id,double bx,double by,double width,double height) {
        E b=buttons[nb++];
        b.kind=id;
        b.x=bx;
        b.y=by;
        b.w=width;
        b.h=height;
    }
    void rim(int id,double bx,double by,double w,double h,double r) {
        if(focus==id){
            box(bx-6,by-6,w+12,h+15,r+6,0xff652f32);
            box(bx-5,by-6,w+10,h+13,r+5,gold);
        }
    }
    void button(int id,double cx,double cy,double w,double h,String label,int glyph,boolean primary) {
        double bx=cx-w*0.5, by=cy-h*0.5, r=h*0.5;
        hit(id,bx,by,w,h);
        box(bx-3,by+4,w+6,h+6,r+4,0x68120f4b);
        rim(id,bx,by,w,h,r);
        box(bx,by,w,h+3,r,white);
        box(bx+3,by+3,w-6,h-3,r-3,primary?0xff9e104c:0xff12134d);
        box(bx+3,by+3,w-6,h-9,r-3,primary?pink:0xff34317c);
        if(!retro) box(bx+14,by+5,w-28,h*0.32,r-4,primary?0x32ffffff:0x17b3cbff);
        double s=primary?h*0.56:h*0.5;
        if(glyph>=0) icon(glyph,bx+h*0.64,cy-1,s);
        double tx=cx+(glyph<0?0:h*0.24);
        double fs=primary?h*0.53:h*0.425;
        if(label.length()>10) fs=Math.min(fs,h*0.415);
        txt(label,tx,cy+1,fs,primary?0xffa81050:dark,w-(glyph<0?25:h*1.45));
        txt(label,tx,cy-2,fs,white,w-(glyph<0?25:h*1.45));
    }
    void circle(int id,double cx,double cy,int glyph) {
        hit(id,cx-26,cy-26,52,52);
        rim(id,cx-24,cy-24,48,48,24);
        box(cx-25,cy-23,50,51,25,0x64231462);
        box(cx-25,cy-25,50,50,25,white);
        box(cx-23,cy-23,46,46,23,0xff272459);
        icon(glyph,cx,cy,26);
    }
    void settings() {
        double start=tv?958:898;
        double sy=tv?64:49;
        box(start-2,sy-25,216,52,26,0x6120164e);
        box(start-2,sy-25,216,50,25,white);
        box(start,sy-23,212,46,23,ink);
        for(int i=0;i<2;i++){
            double mx=start+4+102*i;
            hit(31+i,mx,sy-22,102,44);
            if(focus==31+i) box(mx-2,sy-22,106,44,22,gold);
            boolean active=retro==(i==1);
            box(mx,sy-20,102,40,20,active?0xff00a4b7:ink);
            txt(i==0?"Modern":"Retro",mx+51,sy,23,white,94);
        }
        circle(33,start+255,sy,soundOn?3:4);
        if(!tv) circle(34,start+319,sy,5);
    }
    void title() {
        art(0,0,0,1280,720);
        if(!retro){
            for(int i=0;i<6;i++){
                double sz=9+Math.max(0,Math.sin(clock*0.052+i*1.23))*24;
                icon(15,i==0?65:i==1?556:i==2?760:i==3?1135:i==4?1101:1220,i==0?167:i==1?284:i==2?71:i==3?136:i==4?240:215,sz);
            }
        }
        boolean again=unlocked>0||stops[last]>0;
        button(1,311,485,349,83,again?"Continue  "+number(last):"PLAY",0,true);
        button(2,193,588,216,63,"Stages",1,false);
        button(3,433,588,232,63,"How to play",2,false);
        settings();
    }

    void veil() {
        box(0,0,1280,720,0,0x99131943);
    }
    void card(double bx,double by,double w,double h) {
        box(bx-4,by+4,w+8,h+8,36,0x84100f36);
        box(bx,by,w,h,33,white);
        box(bx+4,by+4,w-8,h-8,30,ink);
        box(bx+11,by+11,w-22,h-22,24,0xff25225b);
    }
    void stageMenu() {
        art(page+1,0,0,1280,720);
        veil();
        card(102,54,1076,612);
        circle(38,164,114,10);
        txt("Stage select",640,108,52,white,640);
        stamp(BONE,993,114,40);
        txt(total()+" / 96",1071,114,31,gold,105);
        for(int i=0;i<8;i++){
            double bx=151+123*i;
            hit(15+i,bx,168,115,97);
            rim(15+i,bx,168,115,97,15);
            box(bx,168,115,97,15,page==i?white:soft);
            box(bx+3,171,109,91,12,page==i?pink:ink);
            art(1+i,bx+5,174,105,54);
            txt("World "+(i+1),bx+57,244,23,white,106);
        }
        txt(worlds[page],640,322,49,white,926);
        for(int i=0;i<4;i++){
            int j=page*4+i;
            double cx=266+249*i;
            boolean open=j<=unlocked;
            hit(10+i,cx-110,375,220,211);
            rim(10+i,cx-110,375,220,211,23);
            box(cx-110,375,220,211,23,open?white:soft);
            box(cx-107,378,214,205,20,open?0xff464596:ink);
            txt(number(j),cx,415,48,open?gold:muted,120);
            if(j<unlocked) icon(12,cx+74,413,33);
            txt(names[j],cx,462,26,white,203);
            if(open){
                for(int m=0;m<3;m++) sprite(BONE,cx-50+m*50,511,41,41,false,(best[j]&(1<<m))==0?0.22:1);
                if(stops[j]>0){
                    stamp(BELL,cx-60,554,31);
                    txt("Bell "+stops[j]+" / 3",cx+18,554,22,white,124);
                }else if(j<unlocked){
                    stamp(COIN,cx-57,554,28);
                    txt("Best "+records[j],cx+14,554,23,white,111);
                }else txt("Play",cx,552,25,white,170);
            }else icon(11,cx,524,42);
        }
        txt(unlocked==32?"All eight worlds cleared!":"Next stage unlocks when you reach the portal.",640,623,24,muted,943);
    }
    void help() {
        art(1,0,0,1280,720);
        veil();
        card(135,41,1010,634);
        txt("How to play",640,98,52,white,650);
        stamp(4,262,208,116);
        stamp(10,738,208,116);
        txt("Pippa",411,188,42,0xffff76a7,222);
        txt("Higher jumps",411,231,27,white,236);
        txt("Nell",898,188,42,0xff3ef4e2,238);
        txt("Faster running",898,231,27,white,251);
        box(197,288,886,2,0,soft);
        txt(pad?"Left stick or D-pad to run    •    Cross / A to jump    •    Square / X to switch":tv?"Left / Right to run     •     OK or Up to jump     •     Down to switch":touch?"Hold a direction to run. Tap the up arrow to jump or the pup to switch.":"Arrows or A / D to run     •     Space to jump     •     X to switch",640,327,28,gold,918);
        txt(tv&&!pad?"Tap OK just after a direction to carry your run through a jump.":"Hold jump to leap higher. Bounce on enemies and hit crates from below.",640,371,26,white,919);
        stamp(BELL,239,427,50);
        txt("Each bell saves your progress and refills your hearts.",647,427,27,white,752);
        stamp(BONE,239,482,50);
        txt("Find three bones, dodge spikes and reach the portal.",647,482,27,white,752);
        txt(pad?"Options pauses    •    Triangle changes graphics    •    Circle goes back":tv?"Back pauses. Choose graphics and sound from the pause menu.":touch?"Use pause to change graphics or sound.":"P pauses    •    G graphics    •    M sound    •    F full screen",640,539,25,muted,870);
        button(1,489,607,224,60,"Got it",12,true);
        button(2,786,607,312,60,"Controller check",-1,false);
    }
    void closeCheck() {
        mode=HELP;
        focus=2;
        padLights=0;
        padResult="";
    }
    void padKey(int bit,double cx,double cy,int colour) {
        boolean lit=(padLights&bit)!=0;
        int c=lit?ink:colour;
        double r=bit>512?13:33;
        box(cx-33,cy-30,66,66,r,dark);
        box(cx-33,cy-33,66,66,r,lit?white:soft);
        box(cx-30,cy-30,60,60,r,lit?gold:ink);
        if(bit==1){
            io.line(cx-12,cy-12,cx+12,cy+12,c);
            io.line(cx-12,cy+12,cx+12,cy-12,c);
        }else if(bit==2||bit==4){
            io.box(cx-16,cy-16,32,32,bit==2?16:3,c);
            io.box(cx-11,cy-11,22,22,bit==2?11:0,lit?gold:ink);
        }else if(bit==8){
            io.line(cx,cy-16,cx-16,cy+12,c);
            io.line(cx-16,cy+12,cx+16,cy+12,c);
            io.line(cx+16,cy+12,cx,cy-16,c);
        }else{
            int dx=bit==16384?-1:bit==32768?1:0;
            int dy=bit==4096?-1:bit==8192?1:0;
            for(int i=-1;i<=1;i+=2) io.line(cx+dx*8,cy+dy*8,cx-dx*5+dy*i*13,cy-dy*5+dx*i*13,c);
        }
    }
    void controllerCheck() {
        art(1,0,0,1280,720);
        veil();
        card(135,41,1010,634);
        txt("Controller check",640,103,52,white,722);
        txt("Move the left stick or press a button to see what it does.",640,158,27,muted,904);
        txt("Run and navigate",376,214,25,white,343);
        padKey(4096,376,273,white);
        padKey(16384,301,348,white);
        padKey(32768,451,348,white);
        padKey(8192,376,423,white);
        txt("D-pad or left stick",376,483,23,muted,301);
        boolean lit=(padLights&512)!=0;
        box(562,321,156,54,27,lit?gold:soft);
        txt("Options",640,348,25,lit?ink:white,135);
        txt("Pause",640,404,24,muted,172);
        padKey(8,910,273,0xff61f9bb);
        padKey(4,835,348,0xffff9cdf);
        padKey(2,985,348,0xffff837e);
        padKey(1,910,423,0xff72cfff);
        txt("Graphics",910,214,25,white,221);
        txt("Switch",835,405,22,white,88);
        txt("Back",985,405,22,white,80);
        txt("Jump",910,483,25,white,174);
        box(197,507,886,2,0,soft);
        txt(disconnected?"Controller disconnected. Reconnect and press a button.":padResult.length()>0?padResult:"Test safely here. Your game and settings stay the same.",640,548,27,gold,915);
        button(1,640,611,350,58,"Circle or Back",10,true);
    }
    void pauseMenu() {
        veil();
        card(353,79,574,562);
        txt("Paused",640,148,56,white,460);
        txt(number(level)+"   "+names[level],640,202,29,gold,476);
        button(1,640,277,362,65,"Resume",0,true);
        button(2,640,363,362,60,hero==0?"Switch to Nell":"Switch to Pippa",7,false);
        button(3,640,445,362,60,"Restart stage",13,false);
        button(4,640,527,362,60,"Main menu",10,false);
        txt(disconnected?"Controller disconnected":"Checkpoint  "+checkpoint+" / 3",640,595,25,disconnected?gold:muted,378);
        settings();
    }
    void finish() {
        veil();
        card(272,63,736,594);
        txt(level==31?"Adventure complete!":level%4==3?"World clear!":"Stage clear!",640,137,63,gold,670);
        txt(level==31?"All eight crowns are yours!":number(level)+"    "+names[level],640,202,33,white,604);
        for(int i=0;i<3;i++){
            sprite(BONE,520+120*i,297+5*Math.sin(clock*0.07+i*2),96,96,false,(bones&(1<<i))!=0?1:0.22);
        }
        stamp(COIN,519,389,45);
        txt(Integer.toString(coins),576,389,36,white,77);
        stamp(BONE,675,389,53);
        txt(total()+" / 96",764,389,32,white,131);
        button(1,640,479,426,71,level==31?"All stages":"Next  "+number(level+1),0,true);
        button(2,510,580,224,59,"Replay",13,false);
        button(3,768,580,224,59,"Menu",10,false);
    }
    void scene() {
        double offset=cam*0.12;
        int segment=floor(offset/1392);
        double pos=-offset+segment*1392;
        for(int i=0;i<2;i++){
            io.image(world+1,0,0,1,1,pos+1392*i,-28,1393,780,(segment+i)%2==1,1);
        }
        if(world<5) box(0,0,1280,720,0,0x22ecfbff);
        for(int j=0;j<33;j++){
            double px=(j*629+3000-cam*0.18+time*0.32)%1460-65;
            double py=(j*103+time*(world==4?1.4:0.29))%730;
            double r=1.3+j%3;
            box(px,py,2*r,2*r,r,world==7?0x99ffbe53:0x8affffff);
        }
    }
    void terrain(E b) {
        double left=Math.floor(b.x-cam);
        double top=Math.floor(b.y);
        if(left>1280||left+b.w<0||top>720) return;
        boolean full=b.kind==FLOOR||b.kind==BELT;
        double h=full?Math.max(142,722-top):49;
        if(!full){
            if(b.kind==FADE && b.t>0) left+=Math.sin(b.t*1.4)*3;
            box(left-4,top-3,b.w+8,h+9,9,0xff37214d);
        }
        double scale=full?1040:562;
        // Only the destination moves. A tile's texture starts at its original
        // world coordinate, even when the camera and platform both move.
        double drawn=0;
        while(drawn<b.w){
            double u=(b.start+drawn)%scale;
            double span=Math.min(b.w-drawn,scale-u);
            io.image(9,u/scale,world/8.0,span/scale,0.125,left+drawn,top,span+0.6,h,false,1);
            drawn+=span;
        }
        if(b.kind==LIFT||b.kind==FERRY||b.kind==BELT){
            box(left+3,top+15,b.w-6,29,6,0xff234270);
            for(int i=0;i<floor(b.w/51);i++){
                icon(b.kind==LIFT?16:b.kind==BELT?8:7,left+29+i*51,top+29,22);
            }
        }
        if(b.kind==FADE){
            box(left,top,b.w,9,2,0xffff7f4d);
            for(int i=0;i<3;i++) box(left+38+i*43,top,6,49,0,0xff4b2538);
        }
    }

    void drawItem(E e) {
        if(e.gone || e.x<cam-140 || e.x>cam+1420) return;
        int k=e.kind;
        double cx=e.x-cam,cy=e.y;
        double phase=time*0.072+e.phase;
        if(k==FLOWER){
            sprite(k,cx,cy-23,85,64,false,1);
        }else if(k==BELL){
            boolean rung=checkpoint>=e.n;
            box(cx-8,cy-118,16,122,6,ink);
            box(cx-5,cy-116,10,113,3,rung?0xff15efc5:0xffcc7937);
            box(cx-25,cy-65,50,27,9,rung?0xff007666:ink);
            if(rung) icon(12,cx,cy-52,23);
            else txt(Integer.toString(e.n),cx,cy-52,23,white,42);
            stamp(BELL,cx+Math.sin(phase)*3,cy-113,80);
            if(!rung) icon(15,cx+39,cy-131,20+Math.sin(phase)*9);
        }else if(k==GATE){
            stamp(k,cx,cy-90,202);
            if(bossHP>0) circleLock(cx,cy-83);
            else icon(15,cx+Math.sin(phase)*23,cy-89+Math.cos(phase)*14,38);
        }else if(k==CRATE) stamp(k,cx,cy,65);
        else if(k==SPRING){
            double h=e.t>0?30:51;
            sprite(k,cx,cy-h/2,75,h,false,1);
        }else if(k<=SHIELD){
            double w=k==COIN?42:63;
            double bob=Math.sin(phase)*4;
            double spin=k==COIN?0.43+0.57*Math.abs(Math.cos(phase*0.62)):1;
            sprite(k,cx,cy+bob,w*spin,w,false,1);
            if(k!=COIN||Math.sin(phase)>0.79) icon(15,cx+w*0.33,cy-w*0.28,13+Math.sin(phase)*6);
        }else{
            double w=k==KING?132:k==THORNS?78:k==FIRE?54:k==BEE?77:68;
            double h=k==THORNS?55:w+Math.sin(phase*2.6)*2.6;
            if(k==KING && e.t<24 && cy>=ground) h-=23;
            if(k!=BEE) box(cx-w*0.44,e.base-5,w*0.88,11,6,0x4f281141);
            sprite(k==KING?32+world:k,cx,cy-h*0.46,w,h,cx<x-cam,e.n>0 && e.n%8<4?0.42:1);
            if(k==KING && e.t<24 && cy>=ground) txt("!",cx,cy-h-22,51,gold,60);
        }
    }
    void circleLock(double cx,double cy) {
        box(cx-29,cy-29,58,58,29,ink);
        icon(11,cx,cy,39);
    }
    void pup() {
        double cx=x-cam;
        double h=hero==0?92:87;
        double sy=grounded?1+Math.sin(time*0.084)*0.014:1;
        int frame=!grounded?vy<0?2:3:Math.abs(vx)>0.3?4+floor(walk/23)%4:time%243>198?1:0;
        if(land>0 && grounded) sy-=land*0.019;
        if(death>0) frame=3;
        if(grounded) box(cx-32,y-7,64,14,7,0x71352329);
        if(shield){
            box(cx-58,y-101,116,116,58,0x5512fffe);
            stamp(SHIELD,cx+34,y-85,42);
        }
        sprite(hero*8+frame,cx+(faceLeft?5:-5),y-h*sy*0.5+2,h/sy,h*sy,faceLeft,inv>0 && inv%10<4?0.54:1);
    }
    void particles() {
        for(int j=0;j<sparks.length;j++){
            E e=sparks[j];
            if(e.t<=0) continue;
            double cx=e.x-cam;
            double r=Math.min(6,e.t*0.38);
            if(e.kind==0||e.kind==3) icon(15,cx,e.y,r*2.8);
            else if(e.kind==2) box(cx,e.y,7,12,1,j%3==0?gold:j%3==1?pink:aqua);
            else box(cx-r,e.y-r,2*r,2*r,r,0x9ffffbee);
        }
    }
    void hud() {
        double top=tv?64:49;
        double lx=tv?75:46;
        box(lx-15,top-26,240,53,26,0xe91b174b);
        hit(36,lx-16,top-27,77,59);
        stamp(hero*8,lx+13,top-4,67);
        icon(7,lx+55,top,24);
        for(int i=0;i<3;i++) sprite(HEART,lx+99+i*47,top,40,40,false,i<hp?1:0.23);
        box(lx+239,top-26,110,53,26,0xe91b174b);
        stamp(COIN,lx+267,top,39);
        txt(Integer.toString(coins),lx+314,top,29,white,52);
        box(lx+364,top-26,151,53,26,0xe91b174b);
        for(int i=0;i<3;i++) sprite(BONE,lx+394+45*i,top,37,37,false,(bones&(1<<i))!=0?1:0.28);
        double rx=tv?860:822;
        box(rx,top-26,184,53,26,0xe91b174b);
        txt(number(level),rx+42,top,30,white,67);
        for(int i=1;i<=3;i++) sprite(BELL,rx+64+i*31,top,29,29,false,checkpoint>=i?1:0.38);
        if(!tv){
            circle(33,1045,top,soundOn?3:4);
            circle(37,1105,top,20);
            circle(34,1165,top,5);
        }
        circle(35,tv?1188:1225,top,6);
        if(bossTimer>0 && bossHP>0){
            box(460,99,360,50,23,ink);
            stamp(32+world,485,120,63);
            txt(rulers[world],581,124,24,white,125);
            for(int i=0;i<bossMax;i++) sprite(HEART,728+(i-(bossMax-1)*0.5)*30,123,25,25,false,i<bossHP?1:0.28);
        }
        if(intro>0 && toastTime<=0){
            box(388,119,504,82,24,0xe91b174b);
            txt("WORLD "+(world+1)+"   /   "+worlds[world],640,142,22,gold,455);
            txt(number(level)+"   "+names[level],640,175,35,white,469);
        }
        if(toastTime>0){
            double sy=bossTimer>0?179:130;
            box(438,sy-25,404,52,23,ink);
            txt(toast,640,sy,29,white,392);
        }
        if(death>0){
            box(472,301,336,74,27,ink);
            txt("Oops!",640,337,46,white,295);
        }
        if(touch){
            touchButton(LEFT,86,8);
            touchButton(RIGHT,214,9);
            touchButton(OK,1187,16);
        }
    }
    void touchButton(int key,double cx,int glyph) {
        hit(40+key,cx-61,584,122,123);
        box(cx-51,594,102,102,51,0xecffffff);
        box(cx-47,598,94,94,47,held[key]?aqua:key==OK?pink:0xe7252057);
        icon(glyph,cx,645,56);
    }
    void draw() {
        nb=0;
        if(mode==HOME){title();return;}
        if(mode==MAP){stageMenu();return;}
        if(mode==HELP){help();return;}
        if(mode==CHECK){controllerCheck();return;}
        scene();
        for(int i=0;i<num;i++) terrain(blocks[i]);
        for(int i=0;i<count;i++) drawItem(items[i]);
        particles();
        pup();
        if(mode==PLAY) hud();
        if(mode==PAUSE) pauseMenu();
        if(mode==CLEAR) finish();
    }
    // END SHARED
}

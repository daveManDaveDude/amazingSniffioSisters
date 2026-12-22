// Input-only playthroughs. Tests use the same buttons and fixed step as the game.
// The runner reads level geometry, never modifies positions or calls internal game logic.
import {createGame} from '../site/dist/game.mjs'
export function fixture(level=0,hero=0,tv=false,save={0:level,1:level,4:hero}){
  const events=[]
  const game=createGame({
    get:k=>save[k]||0,put:(k,v)=>{save[k]=v},sound:n=>events.push(n),
    music(){},style(){},fullscreen(){},leave(){},image(){},text(){},box(){}
  },tv)
  game.draw()
  game.press(4)
  game.release(4)
  return {game,save,events}
}
export function run(level,hero=0,tv=false,seed=0,debug=false,trace=false){
  const {game,save}=fixture(level,hero,tv)
  const {blocks,num,items,count}=game.state()
  const ground=blocks.slice(0,num)
  const objects=items.slice(0,count)
  const bones=objects.filter(e=>e.kind===17)
  const edges=ground.filter(b=>b.kind!==1&&!ground.some(g=>g!==b&&g.kind!==1&&g.x===b.x+b.w))
  const hazards=objects.filter(e=>[24,25,26,27,29,30].includes(e.kind))
  const king=objects.find(e=>e.kind===28)
  let jump=false,dir=0,deaths=0,last=0,miss=0
  let history=[],replay=[], samples=[]
  function log(event){
    const s=game.state()
    if(debug)console.log(s.time,event,Math.round(s.x),Math.round(s.y),'hp',s.hp,'bones',s.bones,'boss',s.bossHP,king?Math.round(king.x):'')
  }
  for(let frame=0;frame<8500;frame++){
    const s=game.state()
    if(s.mode===5)return {complete:true,bones:s.bones,deaths,frame,save,replay,history,samples,game}
    if(s.death===46){deaths++;log('died');if(deaths>3)break}
    if(s.checkpoint!==last){log('bell');last=s.checkpoint}
    const x=s.x, y=s.y
    let right=1,leap=false
    if(s.grounded && s.death===0){
      const step=edges.find(e=>Math.abs(e.y-y)<0.01&&x>=e.x-18&&x<=e.x+e.w+18)
      if(step){
        let d=step.x+step.w-x
        const margin=step.kind===2||step.kind===4?(hero?74:55):step.kind===3?18:hero?55:32
        if(d<margin+(seed%5)*5)leap=true
      }
      for(const b of bones){
        if(b.gone||b.x<x)continue
        const offset=b.x-x
        if((y>551 && offset<515+hero*19 && offset>319)||(y===471 && offset<262+hero*14 && offset>75))leap=true
      }
      for(const e of hazards){
        if(e.gone||e.x<x-24||e.x-x>127+(seed%4)*11 || Math.abs(e.base-y)>120)continue
        if(e.kind!==26||e.y>460) leap=true
      }
    }
    if(king&&s.bossHP && x>king.start-765){
      const d=king.x-x
      right=Math.abs(d)<17?0:d>0?1:-1
      if(Math.abs(d)<279 && s.grounded)leap=true
      if(!s.grounded && Math.abs(d)<Math.abs(s.vx)*4) right=s.vx>0?-1:1
    }
    if(s.death)right=0
    if(dir!==right){
      if(dir)game.release(dir>0?1:0)
      if(right)game.press(right>0?1:0)
      dir=right
    }
    if(leap && !jump){
      game.press(4);jump=true;log('jump')
    }else if(jump&&!leap&&s.vy>=0){game.release(4);jump=false}
    if(trace)replay.push((dir+1)+(jump?4:0))
    game.tick()
    if(trace && frame%47===0){
      const a=game.state()
      samples.push([Math.round(a.x*100),Math.round(a.y*100),a.hp,a.coins,a.bones,a.checkpoint,a.bossHP].join(','))
    }
    if(s.grounded!==game.state().grounded && game.state().grounded)log('land')
    if(s.bones!==game.state().bones)log('treasure')
    if(s.hp>game.state().hp)log('hit')
    if(s.bossHP>game.state().bossHP)log('stomp')
    if(frame%300===0)history.push(Math.floor(x))
    miss=s.bones
  }
  return {complete:false,bones:miss,deaths,history,x:Math.floor(game.state().x),boss:game.state().bossHP}
}
if(process.argv[1]?.endsWith('runner.mjs')){
  const n=Number(process.argv[2]||-1),h=Number(process.argv[3]||0),tv=process.argv[4]==='tv'
  for(let i=0;i<32;i++){
    if(n>=0&&i!==n)continue
    let r
    for(let seed=0;seed<(n<0?12:1);seed++){
      r=run(i,h,tv,seed,n>=0)
      if(r.complete&&r.bones===7)break
    }
    console.log(i,r.complete?'pass':'FAIL',r.bones,r.deaths,r.frame||r.x,r.boss||'')
  }
}

import {createGame} from './game.mjs'
const canvas=document.querySelector('canvas')
const ctx=canvas.getContext('2d',{alpha:false})
const status=document.querySelector('#status'),live=document.querySelector('#assist span')
const banks=[[],[]],names=['title',...Array.from({length:8},(_,i)=>'sky'+i),'ground','sprites']
let retro=false, game, lastMode=-1, audioContext, musicIndex=-1, currentSong, lastDraw=0
const files=new Map()
const sounds=[]
const root='amazing-sniffio-sisters.v1.'
const at=(f,i)=>Math.round(f*i)
const io={
  get(i){try{return Number(localStorage.getItem(root+i))|0}catch{return 0}},
  put(i,v){try{localStorage.setItem(root+i,String(v))}catch{}},
  leave(){},
  fullscreen(){
    if(document.fullscreenElement)document.exitFullscreen().catch(()=>{})
    else if(document.documentElement.requestFullscreen)document.documentElement.requestFullscreen().catch(()=>{})
    else if(document.documentElement.webkitRequestFullscreen)document.documentElement.webkitRequestFullscreen()
    else canvas.focus()
  },
  style(on){retro=on;ctx.imageSmoothingEnabled=!on},
  image(id,sx,sy,sw,sh,x,y,w,h,flip,alpha){
    const img=banks[+retro][id]
    const width=img.naturalWidth,height=img.naturalHeight
    const u=at(sx,width),v=at(sy,height)
    const dw=Math.max(1,at(sx+sw,width)-u),dh=Math.max(1,at(sy+sh,height)-v)
    if(flip){ctx.save();ctx.translate(x+w,0);ctx.scale(-1,1);x=0}
    ctx.globalAlpha=alpha
    ctx.drawImage(img,u,v,dw,dh,x,y,w,h)
    ctx.globalAlpha=1
    if(flip) ctx.restore()
  },
  box(x,y,w,h,r,color){
    ctx.fillStyle=rgba(color)
    if(!r){ctx.fillRect(x,y,w,h);return}
    ctx.beginPath()
    if(ctx.roundRect)ctx.roundRect(x,y,w,h,r)
    else{
      r=Math.min(r,w/2,h/2)
      ctx.moveTo(x+r,y)
      ctx.arcTo(x+w,y,x+w,y+h,r);ctx.arcTo(x+w,y+h,x,y+h,r)
      ctx.arcTo(x,y+h,x,y,r);ctx.arcTo(x,y,x+w,y,r)
    }
    ctx.fill()
  },
  text(label,x,y,size,color,max){
    ctx.fillStyle=rgba(color)
    ctx.font=size+'px '+(retro?'Jersey':'Lilita')+', sans-serif'
    ctx.fillText(label,x,y+size*(retro?.268:.324),max)
  },
  sound(i){
    if(!audioContext||!sounds[i])return
    let source=audioContext.createBufferSource(),gain=audioContext.createGain()
    gain.gain.value=i===2?.45:.63
    source.buffer=sounds[i];source.connect(gain).connect(audioContext.destination);source.start()
  },
  music(i){
    if(musicIndex===i)return
    musicIndex=i
    currentSong?.pause()
    if(i<0)return
    if(!currentSong||!currentSong.src.endsWith('/music'+i+'.wav'))currentSong=new Audio('assets/music'+i+'.wav')
    currentSong.loop=true
    currentSong.volume=.38
    currentSong.play().catch(()=>{})
  }
}
function rgba(c){
  if(!files.has(c))files.set(c,'rgba('+[(c>>16)&255,(c>>8)&255,c&255,(c>>>24)/255]+')')
  return files.get(c)
}
function soundInit(){
  if(!window.AudioContext)return
  if(!audioContext){
    audioContext=new AudioContext()
    for(let i=0;i<=12;i++)fetch('assets/fx'+i+'.wav').then(r=>r.arrayBuffer()).then(b=>audioContext.decodeAudioData(b)).then(d=>sounds[i]=d).catch(()=>{})
  }
  if(audioContext.state==='suspended')audioContext.resume().catch(()=>{})
}
function fit(){
  const factor=Math.min(2,devicePixelRatio||1)
  const width=Math.min(2560,Math.max(640,Math.round(canvas.clientWidth*factor)))
  canvas.width=width;canvas.height=Math.round(width*9/16)
  ctx.scale(canvas.width/1280,canvas.height/720)
  ctx.textAlign='center'
  ctx.textBaseline='alphabetic'
  ctx.imageSmoothingEnabled=!retro
}
const keys={ArrowLeft:0,KeyA:0,ArrowRight:1,KeyD:1,ArrowUp:2,KeyW:2,ArrowDown:3,KeyS:3,Enter:4,Space:4,KeyZ:4,Escape:5,KeyP:5,KeyX:6,KeyG:7,KeyM:8,KeyF:9}
const pointers=new Map(), active=new Map()
function input(id,key,on){
  if(on){
    if(active.has(id))return
    if(![...active.values()].includes(key))game.press(key)
    active.set(id,key)
  }else if(active.has(id)){
    active.delete(id)
    if(![...active.values()].includes(key))game.release(key)
  }
}
function coords(e){
  const rect=canvas.getBoundingClientRect()
  return [(e.clientX-rect.left)/rect.width*1280,(e.clientY-rect.top)/rect.height*720]
}
function reset(){
  active.clear();pointers.clear();game.blur()
}
function controls(){
  window.addEventListener('keydown',e=>{
    const key=keys[e.code]
    if(key===undefined||e.ctrlKey||e.altKey||e.metaKey)return
    e.preventDefault()
    if(!e.repeat){
      soundInit();game.touchMode(false)
      input(e.code,e.code==='KeyP'?10:key,true)
      game.draw()
    }
  })
  window.addEventListener('keyup',e=>input(e.code,keys[e.code],false))
  canvas.addEventListener('pointermove',e=>{
    if(e.pointerType!=='mouse')return
    canvas.style.cursor=game.hover(...coords(e))?'pointer':'default'
  })
  canvas.addEventListener('pointerdown',e=>{
    e.preventDefault()
    soundInit()
    canvas.focus({preventScroll:true})
    game.touchMode(e.pointerType!=='mouse')
    canvas.setPointerCapture(e.pointerId)
    const key=game.click(...coords(e))
    if(key>=0)pointers.set(e.pointerId,key)
    game.draw()
  })
  function up(e){
    const key=pointers.get(e.pointerId)
    pointers.delete(e.pointerId)
    if(key!==undefined&&![...pointers.values()].includes(key))game.release(key)
  }
  for(let name of ['pointerup','pointercancel','lostpointercapture'])canvas.addEventListener(name,up)
  canvas.addEventListener('contextmenu',e=>e.preventDefault())
  window.addEventListener('blur',reset)
  window.addEventListener('gamepaddisconnected',reset)
  document.addEventListener('visibilitychange',()=>{if(document.hidden)reset()})
}
let padsAllowed=true
function pads(){
  if(!padsAllowed)return
  let p
  try{p=navigator.getGamepads?.()?.[0]}catch{padsAllowed=false;return}
  if(!p||p.mapping!=='standard')return
  const down=i=>p.buttons[i]?.pressed
  const buttons=[down(14)||p.axes[0]<-.47,down(15)||p.axes[0]>.47,down(12),down(13),down(0),down(9)||down(1),down(2),down(3)]
  for(let i=0;i<buttons.length;i++){
    if(buttons[i]&&!active.has('pad'+i)){game.touchMode(false);soundInit()}
    input('pad'+i,i,buttons[i])
  }
}
let previous=0,acc=0
function frame(now){
  const passed=now-previous
  previous=now
  acc+=Math.min(100,passed)
  pads()
  while(acc>=1000/60){game.tick();acc-=1000/60}
  const s=game.state()
  if(lastMode!==s.mode){
    lastMode=s.mode
    live.textContent=['Main menu','Playing stage '+(1+s.level),'Paused','Stage select','How to play','Stage clear'][s.mode]
  }
  if(s.mode===1||now-lastDraw>30){game.draw();lastDraw=now}
  requestAnimationFrame(frame)
}
async function load(){
  const tasks=[document.fonts.load('25px Lilita'),document.fonts.load('25px Jersey')]
  function fetchImage(src){
    const img=new Image()
    img.src='assets/'+src
    tasks.push(img.decode())
    return img
  }
  for(let i=0;i<names.length;i++){
    banks[0][i]=fetchImage(names[i]+'.webp')
    banks[1][i]=fetchImage('r'+names[i]+'.png')
  }
  banks[0][11]=banks[1][11]=fetchImage('ui.png')
  await Promise.all(tasks)
  fit()
  game=createGame(io)
  game.touchMode(matchMedia('(pointer:coarse)').matches)
  controls()
  new ResizeObserver(fit).observe(canvas)
  status.hidden=true
  requestAnimationFrame(frame)
}
load().catch(error=>{status.textContent='Unable to load the game. Refresh to retry.';console.error(error)})

import {test} from 'node:test'
import assert from 'node:assert/strict'
import {readFileSync} from 'node:fs'
import {runInNewContext} from 'node:vm'
import {createGame} from '../site/dist/game.mjs'

function controller(){
  const events=[]
  const window=new EventTarget(),document=new EventTarget()
  let focused=true
  document.hasFocus=()=>focused
  const pads=[]
  const navigator={getGamepads:()=>pads}
  const P=runInNewContext(readFileSync('site/dist/gamepad.js','utf8')+'\nGamepadInput',{window,document,navigator})
  const game=createGame(new Proxy({get:()=>0},{get:(io,k)=>io[k]||(()=>{})}),true)
  game.draw()
  const input=new P((last,now,pad)=>{
    events.push([last,now,pad.index])
    game.padInput(last,now)
    game.draw()
  },()=>{events.push('lost');game.padLost()})
  const connect=(index=2)=>{
    const pad={index,connected:true,mapping:'standard',axes:[0,0,0,0],buttons:Array.from({length:17},()=>({pressed:false}))}
    pads[index]=pad
    return pad
  }
  const pad=connect()
  const poll=()=>input.poll()
  const button=(n,pressed,which=pad)=>{which.buttons[n].pressed=pressed;poll()}
  const tap=n=>{button(n,true);button(n,false)}
  return {P,input,pads,game,events,pad,poll,tap,button,connect,window,document,navigator,
    focus:on=>{focused=on;window.dispatchEvent(new Event(on?'focus':'blur'))}}
}

test('a sparse list, idle first pad and non-standard device cannot hide the active pad',()=>{
  const {pad,button,game,connect,events,poll,pads,window}=controller()
  const other=connect(0)
  const unknown=connect(1)
  unknown.mapping='';button(0,true,unknown)
  assert.deepEqual(events,[])
  button(0,true);button(0,false)
  assert.equal(game.state().mode,1)
  pad.axes[0]=.72;poll()
  button(1,true,other)
  window.dispatchEvent(Object.assign(new Event('gamepaddisconnected'),{gamepad:other}))
  pads[0]=null;poll()
  assert.equal(game.state().mode,1)
  game.tick();assert.ok(game.state().vx>0)
  pads[2]=null;poll()
  assert.equal(game.state().mode,2)
  assert.equal(game.state().disconnected,true)
  assert.equal(events.filter(e=>e==='lost').length,1)
  const newPad=connect(3)
  button(9,true,newPad)
  assert.equal(game.state().mode,1)
  assert.equal(game.state().disconnected,false)
  game.tick();assert.equal(game.state().vx,0)
})

test('losing focus, browser permission or visibility releases held inputs and disarms chords',()=>{
  const {input,pad,events,document,button,poll,focus,navigator}=controller()
  button(0,true)
  focus(false)
  button(9,true)
  assert.equal(events.length,1)
  focus(true);poll()
  assert.equal(events.length,1)
  button(9,false);button(0,false)
  button(9,true)
  assert.deepEqual(events.at(-1),[0,512,2])
  document.hidden=true;document.dispatchEvent(new Event('visibilitychange'))
  button(0,true)
  assert.equal(events.length,2)
  document.hidden=false
  button(0,false);button(9,false)
  pad.axes[0]=1;poll()
  navigator.getGamepads=()=>{throw Error('Denied by host')}
  poll();poll()
  assert.equal(events.at(-1),'lost')
  assert.equal(events.filter(e=>e==='lost').length,1)
  input.destroy()
})

test('stick and trigger hysteresis, hat priority and one-shot face buttons',()=>{
  const {pad,game,events,poll,button,tap,P}=controller()
  tap(0)
  pad.axes[0]=.45;poll()
  assert.equal(events.length,2)
  pad.axes[0]=.6;pad.axes[1]=.8;poll()
  for(let i=0;i<16;i++)game.tick()
  assert.equal(game.state().hero,0)
  assert.ok(game.state().grounded&&game.state().vx>0)
  const count=events.length
  pad.axes[0]=.37;poll()
  assert.equal(events.length,count)
  button(14,true)
  assert.equal(P.directions(events.at(-1)[1],false),P.LEFT)
  pad.axes[0]=.18;button(14,false)
  assert.equal(P.directions(events.at(-1)[1],false),0)
  button(2,true);poll();poll()
  assert.equal(game.state().hero,1)
  button(2,false)
  pad.axes=[0,0,0,0]
  pad.buttons[7].value=.7;poll()
  pad.buttons[7].value=.4;poll()
  assert.equal(events.at(-1)[1],P.R2)
  pad.buttons[7].value=.15;poll()
  assert.equal(events.at(-1)[1],0)
  tap(3);assert.ok(game.state().retro)
  tap(9);assert.equal(game.state().mode,2)
  tap(9);assert.equal(game.state().mode,1)
  tap(1);tap(1);assert.equal(game.state().mode,0)
})

test('controller check previews buttons without starting or changing settings',()=>{
  const {game,tap,button,pad,poll,P}=controller()
  pad.axes[1]=1;poll();pad.axes[1]=0;poll()
  for(const n of [15,0,15,0])tap(n)
  assert.equal(game.state().mode,6)
  for(const [n,label] of [[2,'Square'],[0,'Cross'],[3,'Triangle'],[9,'Options']]){
    button(n,true)
    assert.equal(game.state().padLights,1<<n)
    button(n,false)
    assert.ok(game.state().padResult.startsWith(label))
    assert.equal(game.state().padLights,0)
    assert.equal(game.state().mode,6)
  }
  pad.axes[0]=-1;poll()
  assert.equal(game.state().padLights,P.LEFT)
  pad.axes[0]=0;poll()
  tap(1)
  assert.equal(game.state().mode,4)
  assert.equal(game.state().hero,0)
  assert.equal(game.state().retro,false)
})

test('TV gamepad gets short and long jumps, remote regains single-key assistance',()=>{
  function leap(hold){
    const {game,tap,button}=controller()
    tap(0);button(0,true)
    for(let i=0;i<25;i++){if(i===hold)button(0,false);game.tick()}
    return game.state().y
  }
  assert.ok(leap(2)-leap(22)>55)
  const {game,tap}=controller()
  tap(0)
  game.touchMode(false)
  game.press(1);game.tick();game.release(1)
  game.press(4);game.release(4)
  const from=game.state().x
  for(let i=0;i<40;i++)game.tick()
  assert.ok(game.state().x>from+190)
  game.padLost()
  assert.equal(game.state().mode,1)
})

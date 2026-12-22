import {test} from 'node:test'
import assert from 'node:assert/strict'
import {fixture,run} from './runner.mjs'
import {createGame} from '../site/dist/game.mjs'
import fs from 'node:fs'

function tap(g,k){g.press(k);g.release(k);g.draw()}
function ticks(g,n){for(let i=0;i<n;i++)g.tick()}
test('a fall and a cold launch restore the last bell, treasure and coins',()=>{
  for(const tv of [false,true]){
    const {game:g,save}=fixture(0,0,tv)
    const {replay}=run(0,0,tv,0,false,true)
    let prev=1
    for(const key of replay){
      if((key&3)!==(prev&3))g.press(1)
      if((key&4)!==(prev&4))key&4?g.press(4):g.release(4)
      g.tick();prev=key
      if(g.state().checkpoint===1)break
    }
    const bank=g.state()
    assert.equal(bank.bones,1);assert.equal(bank.checkpoint,1)
    assert.ok(bank.coins>0)
    g.release(4);g.press(1)
    for(let i=0;i<300&&g.state().death===0;i++)g.tick()
    assert.equal(g.state().death,46)
    g.release(1)
    ticks(g,46)
    const again=fixture(0,0,tv,{...save}).game
    for(const s of [g.state(),again.state()]){
      assert.equal(s.hp,3);assert.equal(s.checkpoint,1)
      assert.equal(s.coins,bank.coins);assert.equal(s.bones,bank.bones)
      assert.ok(Math.abs(s.x-bank.x)<7)
    }
    tap(g,5);tap(g,3);tap(g,3);tap(g,4)
    assert.equal(g.state().checkpoint,0)
    assert.equal(save[90],0)
  }
})
test('jump height is variable in the browser and a TV remote can jump without chording',()=>{
  const height=duration=>{
    const g=fixture().game
    g.press(4);ticks(g,duration);g.release(4);ticks(g,25-duration)
    return 574-g.state().y
  }
  assert.ok(height(22)>height(3)+55)
  const g=fixture(0,0,true).game
  g.press(1);ticks(g,6);g.release(1);ticks(g,9)
  const from=g.state().x
  tap(g,4);ticks(g,50)
  assert.ok(g.state().x>from+245)
})
test('touch controls, pause and style switching preserve the run',()=>{
  const {game:g,save}=fixture()
  g.touchMode(true);g.draw()
  assert.equal(g.click(214,640),1)
  ticks(g,44)
  assert.equal(g.click(1190,635),4)
  ticks(g,22)
  g.release(1);g.release(4)
  const s=g.state()
  assert.ok(s.y<445 && s.x>400)
  g.blur();ticks(g,500);tap(g,7);tap(g,8)
  assert.equal(g.state().x,s.x)
  assert.equal(g.state().y,s.y)
  assert.equal(g.state().mode,2)
  assert.ok(g.state().retro&&!g.state().soundOn)
  tap(g,10)
  assert.equal(g.state().mode,1)
  tap(g,6)
  const h=fixture(0,0,false,save).game.state()
  assert.ok(h.retro&&!h.soundOn&&h.hero===1)
})
test('D-pad navigation, locks and the final world use the correct indices',()=>{
  const g=createGame(new Proxy({get:()=>0},{get:(obj,k)=>obj[k]||(()=>{})}),true)
  g.draw()
  for(const key of [2,1,4,3])tap(g,key)
  assert.equal(g.state().focus,1);assert.ok(g.state().retro)
  tap(g,3);tap(g,4)
  assert.equal(g.state().mode,3)
  tap(g,1);tap(g,4)
  assert.equal(g.state().mode,3)
  tap(g,2)
  for(let i=0;i<8;i++)tap(g,1)
  assert.equal(g.state().focus,22)
  tap(g,4);tap(g,3);tap(g,4)
  assert.equal(g.state().mode,3)
  tap(g,5);tap(g,4)
  assert.equal(g.state().level,0);assert.equal(g.state().mode,1)
  const final=run(31)
  assert.ok(final.complete);assert.equal(final.save[0],32)
  tap(final.game,4);assert.equal(final.game.state().mode,3)
})
test('every sound is valid PCM and playback headroom is preserved',()=>{
  const clips=fs.readdirSync('site/dist/assets').filter(f=>f.endsWith('.wav'))
  assert.equal(clips.length,21)
  for(const file of clips){
    const blob=fs.readFileSync('site/dist/assets/'+file)
    assert.equal(blob.toString('ascii',0,4),'RIFF')
    assert.equal(blob.readUInt32LE(40),blob.length-44)
    assert.equal(blob.readUInt16LE(34),16)
    let peak=0
    for(let i=44;i<blob.length;i+=2)peak=Math.max(peak,Math.abs(blob.readInt16LE(i)))
    assert.ok(peak>2000 && peak<31000)
  }
})

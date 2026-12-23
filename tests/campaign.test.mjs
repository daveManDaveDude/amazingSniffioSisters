import {test} from 'node:test'
import assert from 'node:assert/strict'
import fs from 'node:fs'
import path from 'node:path'
import {spawnSync} from 'node:child_process'
import {run,fixture} from './runner.mjs'
function processOutput(cmd,args,input){
  const r=spawnSync(cmd,args,{encoding:'utf8',input,maxBuffer:8000000})
  if(r.error)throw r.error
  assert.equal(r.status,0,r.stderr)
  return r.stdout.trim()
}
function jdk(){
  if(process.env.JAVA_HOME)return path.join(process.env.JAVA_HOME,'bin')
  if(process.platform!=='win32')return ''
  const root=path.join(process.env.USERPROFILE,'AppData/Local/beSinffaJewled/toolchain')
  if(!fs.existsSync(root))return ''
  const found=fs.readdirSync(root).find(f=>f.startsWith('jdk-17'))
  return found?path.join(root,found,'bin'):''
}
export function solution(n,h,tv){
  for(let seed=0;seed<12;seed++){
    const r=run(n,h,tv,seed,false,true)
    if(r.complete&&r.bones===7)return r
  }
  throw Error('No full route for stage '+(n+1)+' with hero '+h+' TV '+tv)
}
test('32 distinct stages each have 3 bells, 3 treasures, an end gate and a boss every fourth stage',()=>{
  let hashes=new Set()
  for(let n=0;n<32;n++){
    const {game}=fixture(n)
    const s=game.state(),items=s.items.slice(0,s.count),blocks=s.blocks.slice(0,s.num)
    assert.deepEqual(items.filter(o=>o.kind===21).map(o=>o.n),[1,2,3])
    assert.deepEqual(items.filter(o=>o.kind===17).map(o=>o.n),[1,2,4])
    assert.equal(items.filter(o=>o.kind===22).length,1)
    assert.equal(!!s.bossHP,n%4===3)
    assert.ok(s.goal>11000)
    hashes.add(JSON.stringify([blocks,items]))
  }
  assert.equal(hashes.size,32)
})
test('192 keyboard, remote and gamepad runs collect all bones and match Java physics',()=>{
  const bin=jdk(),out='build/replay'
  fs.mkdirSync(out,{recursive:true})
  processOutput(path.join(bin,'javac'),['--release','8','-encoding','UTF-8','-d',out,'android/src/Port.java','android/src/Game.java','android/src/PadState.java','tests/Replay.java'])
  let inputs=[],expected=[]
  for(let n=0;n<32;n++)for(let hero of [0,1])for(let tv of [false,true]){
    const r=solution(n,hero,tv)
    assert.equal(r.save[0],n+1)
    assert.equal(r.save[90+n],0)
    assert.equal(r.save[10+n],7)
    assert.ok(r.save[50+n]>0)
    assert.equal(r.game.state().checkpoint,3)
    inputs.push([n,hero,+tv,r.replay.join('')].join(' '))
    expected.push(r.samples.join(' '))
    if(!tv){
      // Replay unassisted routes through both controller adapters, including
      // diagonal steering. The Y component must never change the sister.
      const {game}=fixture(n,hero,true)
      let prior=0
      const trace=[]
      for(let i=0;i<r.replay.length;i++){
        const input=r.replay[i], dir=input&3
        const bits=((dir===2?32768:dir===0?16384:0)|8192)<<4|(input&4?1:0)
        if(bits!==prior)game.padInput(prior,bits)
        prior=bits
        game.tick()
        if(i%47===0){
          const a=game.state()
          trace.push([Math.round(a.x*100),Math.round(a.y*100),a.hp,a.coins,a.bones,a.checkpoint,a.bossHP].join(','))
        }
      }
      assert.equal(game.state().mode,5)
      assert.equal(game.state().hero,hero)
      assert.deepEqual(trace,r.samples)
      inputs.push([n,hero,2,r.replay.join('')].join(' '))
      expected.push(trace.join(' '))
    }
  }
  const actual=processOutput(path.join(bin,'java'),['-cp',out,'uk.co.davemandave.sniffiosisters.tv.Replay'],inputs.join('\n')+'\n').split(/\r?\n/)
  for(let i=0;i<inputs.length;i++)assert.equal(actual[i],expected[i],'Input '+inputs[i].slice(0,6))
})

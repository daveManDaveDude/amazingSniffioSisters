// Track UVs used by the renderer rather than relying on visual inspection of a still.
import {test} from 'node:test'
import assert from 'node:assert/strict'
import {createGame} from '../site/dist/game.mjs'
for(const tv of [false,true])for(const retro of [false,true]){
  test((tv?'TV':'web')+(retro?' retro':' modern')+' keeps the same texels on the ground, ledges and ferries while the camera scrolls',()=>{
    let calls=[],seen=new Map(),kinds=new Set()
    // 1-1 has the raised bone route, 7-1 begins with a moving ferry.
    for(const level of [0,24]){
      const game=createGame({
        get:k=>[level,level,+retro][k]||0,put(){},sound(){},music(){},style(){},leave(){},fullscreen(){},box(){},text(){},
        image(id,u,v,sw,sh,x,y,w,h){if(id===9)calls.push({u,v,sw,sh,x,y,w,h})}
      },tv)
      game.press(4);game.release(4);game.press(1)
      for(let frame=0;frame<360;frame++){
        if(level===24&&frame===39)game.press(4)
        game.tick()
        const s=game.state()
        if(s.death)break
        if(!s.cam)continue
        calls=[]
        game.draw()
        for(let i=0;i<s.num;i++){
          const b=s.blocks[i]
          if(b.kind===4||b.x-s.cam<0||b.x-s.cam+b.w>1280)continue
          const key=level+'-'+i
          const texels=calls.filter(t=>t.y===Math.floor(b.y)&&t.x>=Math.floor(b.x-s.cam)&&t.x<Math.floor(b.x-s.cam)+b.w).map(({u,v,sw,sh,w,h})=>[u,v,sw,sh,w,h])
          assert.ok(texels.length)
          if(!seen.has(key))seen.set(key,{cam:s.cam,texels})
          const initial=seen.get(key)
          if(s.cam-initial.cam>70){
            assert.deepEqual(texels,initial.texels,'camera changed the texture on platform '+key)
            kinds.add(b.kind)
          }
        }
      }
    }
    assert.deepEqual([...kinds].sort(),[0,1,3])
  })
}

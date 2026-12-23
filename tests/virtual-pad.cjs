// Optional emulator-only integration test. See android/BUILD.md.
const {execFileSync,spawn}=require('node:child_process')
const {setTimeout:wait}=require('node:timers/promises')
const fs=require('node:fs'),assert=require('node:assert/strict'),path=require('node:path')
const serial='emulator-5588'
const sharp=require('sharp')
const pkg='uk.co.davemandave.sniffiosisters.tv'
const base=['-s',serial]
const adb=(...args)=>execFileSync('adb.exe',[...base,...args],{windowsHide:true,maxBuffer:20e6})
const shell=(...args)=>adb('shell',...args).toString().trim()
assert.equal(adb('emu','avd','name').toString().split(/\r?\n/)[0].trim(),'SniffioSistersTV12')
assert.equal(shell('getprop','ro.build.version.sdk'),'31')
assert.equal(shell('getprop','ro.kernel.qemu'),'1')
const shot=async name=>{
 await wait(350)
 const img=adb('exec-out','screencap','-p')
 assert.ok(img.length>10000)
 fs.writeFileSync(path.join(__dirname,'../build','tv-virtual-'+name+'.png'),img)
 return sharp(img).resize(1280,720).removeAlpha().raw().toBuffer()
}
let pad
function send(msg){if(pad.exitCode!==null)throw Error('Virtual pad closed');pad.stdin.write(JSON.stringify({id:1,...msg})+'\n')}
async function connect(){
 pad=spawn('adb.exe',[...base,'shell','uinput','-'],{windowsHide:true,stdio:['pipe','pipe','pipe']})
 pad.on('error',console.error)
 pad.stdout.on('data',d=>console.log(String(d).slice(-250)))
 pad.stderr.on('data',d=>console.log(String(d).slice(-250)))
 const axes=[0,1,2,3,4,5,16,17]
 send({command:'register',name:'Sisters Test Gamepad',vid:0x054c,pid:0x0ce6,bus:'bluetooth',configuration:[
   {type:100,data:[1,3]},
   {type:101,data:[304,305,307,308,310,311,312,313,314,315,316,317,318]},
   {type:103,data:axes}
 ],abs_info:axes.map(code=>({code,info:{value:0,minimum:code>=16?-1:code===2||code===5?0:-127,
   maximum:code>=16?1:code===2||code===5?255:127,flat:0,fuzz:0,resolution:1}}))})
 await wait(2100)
 console.log(shell('dumpsys input | grep -E "Sisters Test Gamepad|Vendor_054c_Product_0ce6" | head -n 5'))
 assert.ok(shell('dumpsys input | grep "Sisters Test Gamepad" || true').length>0,'Gamepad not attached')
}
const change=async (...events)=>{send({command:'inject',events:events.concat([0,0,0])});await wait(125)}
const key=async id=>{await change(1,id,1);await change(1,id,0)}
const axis=async (code,value)=>{await change(3,code,value)}
const step=async (code,value)=>{await axis(code,value);await axis(code,0)}
async function disconnect(){
 if(!pad)return
 pad.stdin.end()
 await wait(1150)
 if(pad.exitCode===null){pad.kill();await wait(400)}
 assert.equal(shell('dumpsys input | grep "Sisters Test Gamepad" || true'),'')
 pad=null
}
function pixel(image,x,y) {
 const offset=(y*1280+x)*3
 return image.subarray(offset,offset+3)
}
async function test(){
 shell('am','force-stop',pkg)
 shell('am','start','-W','-n',pkg+'/.GameActivity')
 await wait(2400)
 await connect()
 assert.ok(shell('dumpsys activity activities | grep mResumedActivity').includes(pkg))
 // Stick down, hat right, Cross, stick right, Cross opens Controller check.
 await step(1,110);await step(16,1);await key(304);await step(0,110);await key(304)
 await change(3,0,110,1,304,1)
 const cross=await shot('cross')
 for(const [x,y] of [[430,335],[926,414]]) {
   const [r,g,b]=pixel(cross,x,y)
   assert.ok(r>240 && g>180 && b<100,'Left stick and Cross must both light up')
 }
 await change(3,0,0,1,304,0)
 await key(305);await key(305);await key(304)
 await wait(1400)
 await change(3,0,110,3,1,110)
 await wait(220)
 await change(1,304,1)
 const jump=await shot('jump')
 await disconnect()
 const lost=await shot('lost')
 await connect()
 await key(315)
 const resumed=await shot('rejoined')
 const paused=img=>{
   const [r,g,b]=pixel(img,480,267)
   return r>210 && g<115 && b<175
 }
 assert.ok(!paused(jump) && paused(lost) && !paused(resumed),'Removal pauses until Options on the new device')
 await disconnect()
 console.log('DualSense layout, held directions, simultaneous Cross, removal and reconnection passed')
}
test().catch(e=>{console.error(e);process.exitCode=1}).finally(async()=>{if(pad)await disconnect();shell('am','force-stop',pkg)})

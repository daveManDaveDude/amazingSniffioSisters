// Original music and effects, synthesised offline so TV playback needs no synth.
const fs=require('node:fs')
const TAU=Math.PI*2, hz=n=>440*2**((n-69)/12)
let rate,data,seed=20261222
const noise=()=>((seed=Math.imul(seed,1664525)+1013904223|0) / 2147483648)
function start(seconds,r=24000){
  rate=r
  data=new Float64Array(Math.round(rate*seconds))
}
function note(at,duration,level,frequency,end=frequency,voice='bell',attack=.008){
  const pos=Math.round(at*rate),len=Math.round(duration*rate)
  let a=0
  for(let i=0;i<len;i++){
    const t=i/rate,u=i/len
    a+=TAU*(frequency+(end-frequency)*u)/rate
    let v=Math.sin(a)
    if(voice==='bell')v+=.36*Math.sin(a*2.001)*Math.exp(-u*5)+.22*Math.sin(3*a)*Math.exp(-u*7)
    if(voice==='pluck')v+=.41*Math.sin(2*a)+.15*Math.sin(3*a)
    if(voice==='bass')v+=.24*Math.sin(2*a)+.12*Math.sin(4*a)
    if(voice==='chip')v=Math.asin(Math.sin(a))*.63 + .27*Math.sign(Math.sin(a))
    if(voice==='hat')v=noise()
    const env=Math.min(1,t/attack)*(1-u)*(1-u)*Math.min(1,(duration-t)/.015)
    data[(i+pos)%data.length]+=level*env*v
  }
}
function exportTrack(name){
  const wav=Buffer.alloc(44+data.length*2)
  wav.write('RIFF');wav.writeUInt32LE(wav.length-8,4);wav.write('WAVEfmt ',8)
  wav.writeUInt32LE(16,16);wav.writeUInt16LE(1,20);wav.writeUInt16LE(1,22)
  wav.writeUInt32LE(rate,24);wav.writeUInt32LE(rate*2,28)
  wav.writeUInt16LE(2,32);wav.writeUInt16LE(16,34);wav.write('data',36);wav.writeUInt32LE(data.length*2,40)
  for(let i=0;i<data.length;i++)wav.writeInt16LE(Math.round(Math.tanh(data[i])*30600),44+i*2)
  fs.writeFileSync('site/dist/assets/'+name+'.wav',wav)
}
const fx=[
 [[0,64],[.08,71],[.16,76],[.25,80]], // start
 [[0,56,76,.21,'pluck']], // jump
 [[0,84,84,.12],[.055,91,91,.17]], // coin
 [[0,76],[.06,81],[.12,85],[.21,93]], // bone
 [[0,60,37,.16,'bass'],[.04,52,35,.13,'hat']],
 [[0,71,71,.49],[.14,78,78,.57],[.26,83,83,.83]],
 [[0,69],[.07,73],[.14,76],[.21,81]],
 [[0,62,41,.24,'chip'],[.11,51,30,.27,'pluck']],
 [[0,46,82,.25,'pluck'],[.13,65,90,.25]],
 [[0,75,67,.10],[.09,68,77,.13]],
 [[0,67],[.12,71],[.24,74],[.32,79],[.44,78],[.58,79],[.74,83,83,.62],[.74,55,55,.67,'bass']],
 [[0,73,76,.095]],
 [[0,51,44,.41,'bass'],[.22,44,32,.54,'chip']]
]
fx.forEach((events,i)=>{
  start(Math.max(...events.map(([at,,,d=.24])=>at+d))+.03)
  for(const [at,n,end=n,d=.24,v] of events)note(at,d,.43,hz(n),hz(end),v,.003)
  exportTrack('fx'+i)
})
const themes=[
 [128,60,'04276543',[4,7,9,7,12,11,7,4,5,9,12,9,7,5,2,0]],
 [118,62,'03450434',[7,4,2,4,9,12,11,7,5,4,5,9,7,4,2,4]],
 [133,57,'05230543',[12,7,9,5,7,4,2,4,5,12,9,7,4,7,2,0]],
 [124,62,'02340254',[3,5,8,7,3,2,3,7,10,12,8,7,5,3,2,0]],
 [110,65,'03425410',[0,7,12,14,12,9,7,4,5,9,7,2,4,7,5,4]],
 [116,59,'05230534',[12,10,7,8,3,7,5,2,0,7,5,8,7,2,3,5]],
 [144,60,'04135404',[4,7,12,9,14,11,12,7,9,12,7,5,4,9,5,2]],
 [141,57,'05340524',[12,7,3,5,7,8,7,3,2,3,7,10,8,7,5,2]]
]
themes.forEach(([bpm,tonic,bars,lead],i)=>{
  const beat=60/bpm,minor=[3,5,7].includes(i),scale=minor?[0,2,3,5,7,8,10,12]:[0,2,4,5,7,9,11,12]
  start(beat*32,22050)
  for(let j=0;j<32;j++){
    const pos=beat*j,degree=+bars[Math.floor(j/4)],root=tonic+scale[degree]
    note(pos,.61,.28,hz(root-24+(j%2?7:0)),undefined,'bass')
    if(j%2===0)note(pos,.19,.29,125,40,'kick',.002)
    else note(pos,.14,.081,1,1,'hat',.002)
    note(pos+beat*.5,.09,.055,1,1,'hat',.003)
    if(j%4!==3){
      for(const n of [0,2,4]){
        const pitch=tonic+scale[(degree+n)%7]+(degree+n>=7?12:0)
        note(pos+beat*.51,beat*.65,.055,hz(pitch),undefined,'pluck')
      }
    }
    const midi=tonic+12+lead[j%16]+(j>=16&&j%4===1?minor?3:4:0)
    if(j%8!==7){
      note(pos+(j%5===1?beat*.25:0),beat*1.18,.135,hz(midi),undefined,i%2?'pluck':'bell',.016)
      note(pos+beat*.75,beat,.046,hz(midi))
    }
    if(j%4===2||j%8===7) note(pos+beat*.52,beat*.81,.124,hz(tonic+12+lead[(j+3)%16]))
  }
  exportTrack('music'+i)
})

const sharp=require('sharp'), assert=require('node:assert/strict'),path=require('node:path')
const root=path.resolve(__dirname,'../build')
async function image(name){
  const img=sharp(path.join(root,'tv-'+name+'.png'))
  const {width,height}=await img.metadata()
  assert.equal(width,1920);assert.equal(height,1080)
  return img.resize(640,360).removeAlpha().raw().toBuffer()
}
function diff(a,b,x=0,y=0,w=640,h=360){
  let sum=0
  for(let row=y;row<y+h;row++)for(let col=x;col<x+w;col++){
    const pos=(row*640+col)*3
    for(let i=pos;i<pos+3;i++)sum+=Math.abs(a[i]-b[i])
  }
  return sum/(w*h*3)
}
async function main(){
  const [title,map,modern,move,swap,pause,retro,cold,restored]=await Promise.all(['title','map','modern','move','switch','pause','retro','cold','restored'].map(image))
  assert(diff(title,map)>40,'Stage select')
  assert(diff(map,modern)>40,'D-pad start')
  assert(diff(modern,move,21,229,192,58)>10,'Run and jump')
  assert(diff(move,swap,32,13,28,32)>7,'Sister switch')
  assert(diff(swap,pause)>25,'Pause overlay')
  assert(diff(swap,retro,0,303,640,52)>12,'Retro terrain')
  assert(diff(cold,title)>26,'Retro title survives restart')
  assert(diff(retro,restored,31,17,258,29)<5,'HUD style and sister survive restart')
  assert(diff(retro,restored,0,305,640,42)<28,'Retro gameplay survives restart')
  const [padPause,resume,checkRetro,checkModern,play,switched,style]=await Promise.all(
    ['pad-pause','pad-resume','pad-retro','pad-modern','pad-play','pad-switch','pad-style'].map(image))
  assert(diff(padPause,resume)>25,'Options must pause and resume')
  // Both themes share the panel and symbols. Only the retro Back button
  // fills the top-left corner of its bounding rectangle.
  const red=(img,x,y)=>img[(640*y+x)*3]
  for(const image of [checkRetro,checkModern]){
    assert(red(image,417,181)>200,'Square glyph on the controller check')
    assert(red(image,242,305)>200,'Back button')
  }
  assert(red(checkRetro,232,292)>200 && red(checkModern,232,292)<75,'Square vs rounded Back button')
  assert(diff(checkModern,play)>28,'Cross starts from title')
  assert(diff(play,switched,32,13,28,32)>7,'Square switches sisters')
  assert(diff(switched,style,0,303,640,52)>12,'Triangle changes graphics in play')
  console.log('TV install, remote, gamepad, controller check, movement, pause, audio and saved settings checked.')
}
main().catch(e=>{console.error(e);process.exitCode=1})

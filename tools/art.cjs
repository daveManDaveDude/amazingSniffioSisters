// Offline texture packer. All game sprites have a common 8-column atlas layout.
const sharp = require('sharp')
const dir = 'site/dist/assets/'
const input = name => sharp('art/'+name+'.png')
const web = (im,name,q=90) => im.webp({quality:q,effort:5}).toFile(dir+name+'.webp')
const pixel = (im,name,n=40) => im.png({palette:true,colours:n,dither:0}).toFile(dir+'r'+name+'.png')
const empty = {r:0,g:0,b:0,alpha:0}
async function main(){
  await web(input('title'),'title',94)
  await input('title').resize(320,180).png().toFile('android/banner.png')
  await input('title').extract({left:827,top:30,width:471,height:471}).resize(192,192).png().toFile(dir+'icon.png')
  await pixel(input('retrotitle').resize(640,360),'title',128)
  const ground = [], retro = [], sprites = [], retroSprites = []
  for(let i=0;i<8;i++){
    const sky=()=>input(i<4?'skies1':'skies2').extract({left:(i%2)*836+1,top:(i%4>1?471:0)+1,width:834,height:468})
    await web(sky(),'sky'+i,93)
    await pixel(sky().resize(320,180).modulate({saturation:1.22}),'sky'+i,28)
    const y=[9,166,320,478,636,792,951,1105][i]
    const band=await input('ground').extract({left:4,top:y,width:1246,height:147}).resize(1024,128,{fit:'fill'}).png().toBuffer()
    ground.push({input:band,top:i*128,left:0})
    retro.push({input:pixelLand(i),raw:{width:256,height:32,channels:4},top:i*32,left:0})
  }
  const sheet=(w,h,list)=>sharp({create:{width:w,height:h,channels:4,background:empty}}).composite(list)
  await web(sheet(1024,1024,ground),'ground',94)
  await sheet(256,256,retro).png().toFile(dir+'rground.png')
  // Cell boundaries of the source atlas. Fit the content to the same foot line.
  for(let i=0;i<40;i++){
    const pup=i<16, id=i%16, row=id>>2, col=id%4
    const edges=pup?[0,313,622,939,1254]:[0,309,626,922,1254]
    const xs=[0,312,626,940,1254]
    const boundaries=row?[0,442,880,1336,1774]:[0,426,882,1326,1774]
    const cut=i>=32?input('crowns').extract({left:boundaries[col],top:row?434:0,width:boundaries[col+1]-boundaries[col],height:row?453:434})
      :input(pup?'pups':'items').extract({left:xs[col],top:edges[row],width:xs[col+1]-xs[col],height:edges[row+1]-edges[row]})
    const cell=await cut.png().toBuffer()
    const {data,info}=await sharp(cell).trim({background:empty,threshold:58}).resize(154,154,{fit:'inside'}).png().toBuffer({resolveWithObject:true})
    sprites.push({input:data,left:i%8*160+Math.round((160-info.width)/2),top:Math.floor(i/8)*160+(pup?158-info.height:Math.round((160-info.height)/2))})
    let pixels
    if(pup) pixels=dog(i)
    else {
      pixels=await sharp(data).resize(22,22,{fit:'contain',background:empty}).extend({top:1,bottom:1,left:1,right:1,background:empty}).ensureAlpha().raw().toBuffer()
      for(let n=0;n<pixels.length;n+=4){
        if(pixels[n+3]<110){pixels.fill(0,n,n+4);continue}
        pixels[n+3]=255
        for(let c=0;c<3;c++) pixels[n+c]=Math.min(255,Math.round(pixels[n+c]/51)*51)
      }
      const prev=Buffer.from(pixels)
      for(let n=0;n<pixels.length;n+=4) if(!prev[n+3]&&[4,-4,96,-96].some(d=>prev[n+d+3]))pixels.set([35,15,56,255],n)
    }
    retroSprites.push({input:pixels,raw:{width:24,height:24,channels:4},left:i%8*24,top:Math.floor(i/8)*24})
  }
  await sheet(1280,800,sprites).webp({quality:95,alphaQuality:100}).toFile(dir+'sprites.webp')
  await sheet(192,120,retroSprites).png().toFile(dir+'rsprites.png')
  await icons()
}
function draw(buf,stride,x,y,c){
  if(x>=0&&x<stride&&y>=0&&y<buf.length/(4*stride))buf.writeUInt32BE(parseInt(c+'ff',16),4*(y*stride+x))
}
function pixelLand(i){
  const b=Buffer.alloc(256*32*4)
  const colors=[
    'caff49 79ce1c 358323 653044 a35436 c57446',
    'fff9ba ffce63 ff9f39 953637 cb5b30 e57b45',
    '91f74c 19b645 07854d 31203f 602d33 823c32',
    'ffdc75 ff9727 d85c1e 4f1a3c 902d29 b93d27',
    'ffffff bff8ff 56d8ff 282773 3858ad 3982d5',
    'ffcaff dc65ff 9839db 201848 39316a 48447e',
    'fff992 f8b423 c16122 231c49 3e3465 4b5084',
    'ffdc2e ff4628 9f1a29 1a1630 31243d 473041'
  ][i].split(' ')
  for(let y=0;y<32;y++) for(let x=0;x<256;x++){
    const j=(x+((y>>3)%2)*8)%16
    const lip=5+Math.round(Math.sin(x*Math.PI/8)*1.2)+((x%5==0)?1:0)
    let c=y<2?0:y<lip?1:y<lip+2?2:y===lip+2||!j||y%8===7?3:y%8===0||j===1?5:4
    draw(b,256,x,y,colors[c])
  }
  return b
}
function dog(index){
  const b=Buffer.alloc(24*24*4), f=index%8, dark=index>=8
  const color={k:'211333',w:'fffaed',o:'ffa329',b:dark?'29243c':'9c3e22',s:dark?'00d9da':'ff2464',d:dark?'0078b3':'b51150',m:dark?'484457':'ffaf4d',l:dark?'615064':'ba5025',p:'ff7794',g:'2d5584'}
  function stamp(x,y,rows){rows.forEach((r,j)=>[...r].forEach((c,i)=>{if(color[c])draw(b,24,x+i,y+j,color[c])}))}
  const bob=f===1?3:f===5||f===7?1:0
  const stride=f===2||f===4||f===6
  stamp(3,12,['kwk','kwwkk','klbbbk','.kkbbkk','..klbbk','...kkk'])
  stamp(8,10+bob,['.kkkkkk','kbbmmwmk','kblmwwwkk','kbblmwwwwk','kblmmwwkk','kllmmwwk','.klmmmkk','..kkkkk'])
  if(stride)stamp(6,16,['...kbbmmmk','..kmmkkmmmk','.kmmk..kmmmk','kkkk....kkkk'])
  stamp(stride?4:8,18,['..kllk','.ksssk','ksswwwk','ksdsssk','kwwwwwk','.kkkkk'])
  stamp(stride?14:11,f===2||f===3?16:18,['.kllk','kssskk','ksswwsk','kssddssk','kwwwwwwk','.kkkkkk'])
  stamp(2,10+bob,['..ksskkk','kksssssksksssskk','ksskkkdsssssssssk','kdkk..kkddddsssk','.......kkkkkkkk'])
  stamp(5,bob,['.....kkkkkkkk','...kkmoooogook','..klmokkogggok','.kbbbooggoookmk','kbbblmokoowmmmk','kblbbkmwmwmkkmk','kbllbkmwwwmkwkkk','kbbbkmwwwwmkkwkkkk','.kkkmwwwwwwwwwwkkk','....kmwwwwwwwwwkk','.....kmmwwkkkkwk','......kkkkkppkk','...........kk'])
  stamp(15,4+bob,['bkkb','wkwk','wkkk','wkkk','wwww'])
  if(f===1)stamp(16,8,['mmmk','kkkk','wwww'])
  if(stride)stamp(14,13,['.kkkk','kmwwwk','kmwwk','.kkk'])
  return b
}

async function icons(){
  const icons=[
    '<path d="M11 7 35 20 11 33Z" fill="white"/>',
    '<path d="M6 9 15 5 25 9 34 5V31L25 35 15 31 6 35ZM15 6v25M25 9v25"/>',
    '<circle cx="20" cy="20" r="16"/><path d="M14 14Q15 9 20 9C29 9 28 18 23 19Q20 20 20 23M20 29v.1"/>',
    '<path d="M4 15h6L19 7V33L10 25H4Z" fill="white"/><path d="M25 14q6 6 0 12M30 8q11 12 0 24"/>',
    '<path d="M4 15h6L19 7V33L10 25H4Z" fill="white"/><path d="m26 15 10 10m0-10L26 25"/>',
    '<path d="M6 15V6H15M25 6H34V15M34 25V34H25M15 34H6V25"/>',
    '<path d="M12 10V30M27 10V30" stroke-width="8"/>',
    '<path d="M6 26H31l-7 7M34 14H9l7-7"/>',
    '<path d="M25 9 13 20 25 31" stroke-width="6"/>',
    '<path d="M15 9 27 20 15 31" stroke-width="6"/>',
    '<path d="M6 20 20 7 34 20M10 17V33H30V17M18 33V24H22V33"/>',
    '<rect x="9" y="17" width="22" height="17" rx="4" fill="white"/><path d="M13 17V12a7 7 0 0 1 14 0v5"/>',
    '<path d="M6 20 16 30 34 10" stroke-width="6"/>',
    '<path d="M12 6V14H4M12 11a14 14 0 1 1-5 16"/>',
    '<path d="M9 25V11Q9 5 15 5T21 11V19L30 17Q35 17 35 23L30 34H15L4 24Q4 19 9 21Z"/>',
    '<path d="M20 3Q22 18 37 20Q22 22 20 37Q18 22 3 20Q18 18 20 3" fill="white" stroke-width="1"/>',
    '<path d="M6 18 20 5 34 18M20 5V34" stroke-width="6"/>',
    '<path d="M16 31V10L32 6V27M16 16L32 12"/><ellipse cx="11" cy="31" rx="5" ry="4" fill="white"/><ellipse cx="27" cy="27" rx="5" ry="4" fill="white"/>',
    '<path d="M5 24Q5 35 20 35Q35 35 35 24Q35 15 20 15T5 24" fill="white"/><circle cx="9" cy="10" r="3" fill="white"/><circle cx="20" cy="6" r="3" fill="white"/><circle cx="31" cy="10" r="3" fill="white"/>',
    '<path d="M9 9 31 31M31 9 9 31"/>',
    '<path d="M5 9V31H35V9Z M15 9L13 5M25 9L27 5M14 21H14.1M26 21H26.1M20 30V35"/>'
  ]
  const svg='<svg xmlns="http://www.w3.org/2000/svg" width="640" height="240" viewBox="0 0 320 120" fill="none" stroke="#fff" stroke-width="4" stroke-linecap="round" stroke-linejoin="round">'+icons.map((shape,i)=>'<g transform="translate('+i%8*40+' '+Math.floor(i/8)*40+')">'+shape+'</g>').join('')+'</svg>'
  await sharp(Buffer.from(svg)).png().toFile(dir+'ui.png')
}
main().catch(e=>{console.error(e);process.exitCode=1})

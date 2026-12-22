import {createServer} from 'node:http'
import {readFile} from 'node:fs/promises'
import {extname} from 'node:path'
const mime={'.html':'text/html; charset=utf-8','.js':'text/javascript','.mjs':'text/javascript','.png':'image/png','.webp':'image/webp','.ttf':'font/ttf','.wav':'audio/wav','.txt':'text/plain'}
createServer(async(req,res)=>{
  try{
    let path=new URL(req.url,'http://127.0.0.1').pathname
    if(path==='/')path='/index.html'
    if(!/^\/(assets\/)?[a-z\d.-]+$/i.test(path)||path.includes('..'))throw Error()
    const data=await readFile(new URL('../site/dist'+path,import.meta.url))
    res.writeHead(200,{'Content-Type':mime[extname(path)]||'application/octet-stream','Cache-Control':'no-store'})
    res.end(data)
  }catch{res.writeHead(404);res.end()}
}).listen(4764,'127.0.0.1',()=>console.log('http://127.0.0.1:4764/'))

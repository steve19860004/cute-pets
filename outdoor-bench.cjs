const {chromium}=require('playwright'),assert=require('assert')
;(async()=>{
const b=await chromium.launch({channel:'chrome',args:['--enable-unsafe-swiftshader']})
try{
 const p=await b.newPage({viewport:{width:390,height:780},deviceScaleFactor:2})
 const errs=[];p.on('pageerror',e=>errs.push(e.message));p.on('console',m=>{if(m.type()==='error')errs.push(m.text())})
 await p.goto(require('url').pathToFileURL(require('path').resolve('Forest.html')).href)
 await p.waitForFunction(()=>window.ready==='kitten')
 console.log(await p.evaluate(()=>{const gl=document.querySelector('canvas').getContext('webgl2'), ext=gl.getExtension('WEBGL_debug_renderer_info');return ext?gl.getParameter(ext.UNMASKED_RENDERER_WEBGL):'-'}))
 const sample=async()=>p.evaluate(async()=>{let a=[];const canvas=document.querySelector('canvas')
 let t=await new Promise(requestAnimationFrame),prev=t
 while(prev-t<2800){const x=await new Promise(requestAnimationFrame);a.push(x-prev);prev=x}
 a.sort((x,y)=>x-y);return [Math.round(a.length*1000/(prev-t)),Math.round(a[Math.floor(a.length*.95)]),canvas.width]})

 await p.waitForTimeout(2500)
 console.log('home',await sample())
 await p.locator('#journal').click()
 await p.getByText('戶外探索',{exact:false}).first().click()
 await p.locator('#book button').first().click()
 await p.waitForTimeout(2600)
 console.log('forest',await sample())
 await p.keyboard.down('d');console.log('walking',await sample());await p.keyboard.up('d')
 assert.deepEqual(errs,[])
}finally{await b.close()}
})()

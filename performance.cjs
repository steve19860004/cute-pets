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
 for(const [index,id] of ['kitten','rabbit','mouse','penguin'].entries()){
 if(index){
  await p.locator('footer button').first().click()
  await p.locator('#pets button').nth(index).click()
  await p.waitForFunction(pet=>window.ready===pet,id)
 }
 console.log(id)
 await p.waitForTimeout(1250)
 console.log('full',await sample())
 await p.locator('aside button').nth(4).click()
 console.log('run',await sample())
 await p.locator('aside button').nth(3).click()
 await p.locator('#lens').click();await p.waitForTimeout(800)
 console.log('zoom',await sample())
 await p.locator('footer button').nth(4).click()
 for(let j=0;j<4;j++)await p.locator('aside button').nth(j).click()
 await p.locator('#lens').click();await p.waitForTimeout(850)
 console.log('clothes',await sample())
 await p.screenshot({path:'../dressed-'+id+'.png'})
 }
 assert.deepEqual(errs,[])
}finally{await b.close()}
})()

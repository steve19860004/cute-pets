const {chromium}=require('playwright'),assert=require('node:assert/strict'),fs=require('fs')
const base='https://appassets.androidplatform.net/',assets='app/src/main/assets/studio/'
;(async()=>{
const browser=await chromium.launch({channel:'chrome',args:['--enable-unsafe-swiftshader']})
try{
 const p=await browser.newPage({viewport:{width:560,height:560}})
 const errors=[];p.on('console',m=>{if(m.type()==='error')console.log(m.text())})
 p.on('pageerror',e=>errors.push(e.message))
 p.setDefaultTimeout(5500)
 await p.route('**/*',route=>{
 let f=route.request().url().split(/[?#]/)[0].slice(base.length)
 if(!['game.js','index.html'].includes(f)&&!/^models\/[a-z]+\.glb$/.test(f))return route.abort()
 return route.fulfill({path:assets+f})
 })
 await p.addInitScript(()=>{window.events=[];window.Care={outfit:()=>localStorage.getItem('style')||'00000',signal:e=>{if(e.startsWith('style'))localStorage.setItem('style',e.slice(5));events.push(e)}}})
 async function enter(id,portrait=false){
 await p.goto('about:blank');await p.goto(base+'index.html'+(portrait?'?portrait':'')+'#'+id)
 await p.waitForFunction(id=>window.ready===id,id)
 await p.waitForTimeout(250)
 }

 await p.setViewportSize({width:390,height:704})
 const room=i=>p.locator('footer button').nth(i).click(),button=i=>p.locator('aside button').nth(i).click()
 const ids=['kitten','rabbit','mouse','penguin']
 for(const [i,id] of ids.entries()){
 await enter(id);await button(3)
 const rect=await p.locator('main').boundingBox()
 for(let y of [[1.56,.776,.19],[1.21,.65,.18],[.846,.562,.165],[2.12,.91,.19]][i]){
 const x=y<.32?159:195
 await p.mouse.click(x,rect.height/2+(1.33-y)*rect.width/3.62)
 }
 await room(4);await button(5)
 for(let k=0;k<5;k++)await button(k)
 assert.equal(await p.locator('aside .active').count(),4)
 await room(1);await button(i);await p.waitForTimeout(1030)
 const events=await p.evaluate(()=>events)
 console.log(id,events)
 for(let e of ['love','laugh','jump','favorite','wear'])assert(events.includes(e),id+' '+e)
 await enter(id);await room(4);assert.equal(await p.locator('aside .active').count(),4)
 await button(5)
 }
 assert.deepEqual(errors,[])
}finally{await browser.close()}
})()

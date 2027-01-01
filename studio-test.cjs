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
 for(let id of ['kitten','rabbit','mouse','penguin']){
 await enter(id,true)
 if(process.argv.includes('--portraits'))await p.screenshot({path:'../'+id+'.png',omitBackground:true})
 }
 await p.setViewportSize({width:360,height:575})
 const room=i=>p.locator('footer button').nth(i).click(),button=i=>p.locator('aside button').nth(i).click()
 await enter('kitten')
 for(let y of [180,294,350])await p.mouse.click(180,y)
 await button(0);await button(1);await button(2);await p.waitForTimeout(750)
 await room(1)
 let box=await p.locator('aside button').first().boundingBox()
 await p.mouse.move(box.x+15,box.y+15);await p.mouse.down();await p.mouse.move(180,180,{steps:6});await p.mouse.up()
 await p.waitForTimeout(1400)
 await button(1);await p.waitForTimeout(1100)
 await room(2);await p.mouse.move(175,177);await p.mouse.down();await p.mouse.move(175,285,{steps:5});await p.mouse.up();await button(1)
 await room(3);await button(0);await p.waitForTimeout(3500);await button(0)
 await room(4);for(let j=0;j<5;j++)await button(j)
 const events=await p.evaluate(()=>events)
 console.log(events,errors)
 await enter('kitten');await room(4);assert.equal(await p.locator('aside .active').count(),4)
 await button(5);assert.equal(await p.locator('aside .active').count(),0)
 for(let e of ['love','laugh','jump','wave','walk','favorite','fed','soap','rinse','sleep','rest','wake','wear'])assert(events.includes(e),e)
 assert.deepEqual(errors,[])
}finally{await browser.close()}
})()


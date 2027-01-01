const {chromium}=require('playwright')
;(async()=>{
const browser=await chromium.launch({channel:'chrome',args:['--enable-unsafe-swiftshader']})
try{
const p=await browser.newPage({viewport:{width:412,height:790},deviceScaleFactor:2})
p.on('pageerror',e=>console.log(e.message));p.on('console',e=>{if(e.type()==='error')console.log(e.text().slice(0,300))})
await p.addInitScript(()=>{window.requestAnimationFrame=cb=>window.paint=cb})
await p.goto(require('url').pathToFileURL(require('path').resolve('Forest.html')).href)
for(let k=0;k<4;k++){
 await p.locator('#pets button').nth(k).click()
 await p.waitForFunction(id=>window.ready===id,['kitten','rabbit','mouse','penguin'][k],{polling:50})
 await p.locator('#lens').click()
 await p.evaluate(()=>{for(let j=0;j<31;j++)paint(10000+j*35)})
 await p.screenshot({path:'../detail'+k+'.png'})
 console.log(k,await p.evaluate(()=>[document.querySelector('canvas').width,document.querySelector('#lens').innerText]))
}
}finally{await browser.close()}
})()

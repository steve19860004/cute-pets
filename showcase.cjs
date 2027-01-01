const {chromium}=require('playwright'),fs=require('fs'),path=require('path')
;(async()=>{
const b=await chromium.launch({channel:'chrome',args:['--enable-unsafe-swiftshader','--disable-background-timer-throttling']})
try{
fs.mkdirSync('../frames',{recursive:true})
const p=await b.newPage({viewport:{width:508,height:697}})
await p.addInitScript(()=>{window.requestAnimationFrame=cb=>window.draw=cb;Object.defineProperty(performance,'now',{value:()=>window.stamp||500})})
p.on('pageerror',e=>console.log(e.message))
await p.goto(require('url').pathToFileURL(path.resolve('Forest.html')).href)
for(let i=0;i<4;i++){
 await p.evaluate(i=>document.querySelectorAll('#pets button')[i].click(),i)
 await p.waitForFunction(id=>window.ready===id,['kitten','rabbit','mouse','penguin'][i],{polling:80,timeout:12000})
 await p.evaluate(i=>{document.querySelector('footer button').click();window.stamp=500+i*10000;draw(stamp);document.querySelector('#lens').click();for(let k=1;k<=16;k++)draw(stamp+k*40)},i)
 for(let j=0;j<192;j++){
 if(j===57){
 const r=await p.locator('main').boundingBox()
 await p.mouse.click(r.x+r.width*.472,r.y+r.height*.39)
 }
 if(j===101)await p.evaluate(()=>{document.querySelectorAll('footer button')[4].click()})
 if(j===114||j===128||j===142||j===156)await p.evaluate(k=>document.querySelectorAll('aside button')[k].click(),(j-114)/14)
 if(j===171)await p.evaluate(()=>document.querySelector('#lens').click())
 
 const pixels=await p.evaluate(t=>{window.stamp=t;draw(t);return document.querySelector('canvas').toDataURL('image/jpeg',.958).split(',')[1]},1140+i*10000+j*1000/24)
 fs.writeFileSync('../frames/'+i+'-'+String(j).padStart(3,'0')+'.jpg',Buffer.from(pixels,'base64'))
 }
 console.log(i)
}
}finally{await b.close()}
})()


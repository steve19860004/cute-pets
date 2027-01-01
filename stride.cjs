const {chromium}=require('playwright'),fs=require('fs'),path=require('path')
;(async()=>{
const b=await chromium.launch({channel:'chrome',args:['--enable-unsafe-swiftshader','--disable-background-timer-throttling']})
try{
fs.mkdirSync('../stride',{recursive:true})
const p=await b.newPage({viewport:{width:508,height:697}})
await p.addInitScript(()=>{window.requestAnimationFrame=cb=>window.draw=cb;Object.defineProperty(performance,'now',{value:()=>window.stamp||500})})
p.on('pageerror',e=>console.log(e.message))
await p.goto(require('url').pathToFileURL(path.resolve('Forest.html')).href)
for(let i=0;i<4;i++){
 await p.evaluate(i=>document.querySelectorAll('#pets button')[i].click(),i)
 await p.waitForFunction(id=>window.ready===id,['kitten','rabbit','mouse','penguin'][i],{polling:80,timeout:12000})
 await p.evaluate(i=>{document.querySelector('footer button').click();window.stamp=500+i*10000;draw(stamp);document.querySelectorAll('aside button')[2].click();for(let k=1;k<=16;k++)draw(stamp+k*40)},i)
 for(let j=0;j<192;j++){
 const pixels=await p.evaluate(t=>{window.stamp=t;draw(t);return document.querySelector('canvas').toDataURL('image/jpeg',.958).split(',')[1]},1140+i*10000+j*1000/24)
 fs.writeFileSync('../stride/'+i+'-'+String(j).padStart(3,'0')+'.jpg',Buffer.from(pixels,'base64'))
 }
 console.log(i)
}
}finally{await b.close()}
})()


const {chromium}=require('playwright'),fs=require('fs'),path=require('path')
;(async()=>{
const b=await chromium.launch({channel:'chrome',args:['--enable-unsafe-swiftshader','--disable-background-timer-throttling']})
try{
fs.mkdirSync('../sprint',{recursive:true})
const p=await b.newPage({viewport:{width:508,height:697}})
await p.addInitScript(()=>{window.requestAnimationFrame=cb=>window.draw=cb;Object.defineProperty(performance,'now',{value:()=>window.stamp||500})})
const errors=[]
p.on('pageerror',e=>errors.push(e.message))
p.on('console',e=>{if(e.type()==='error')errors.push(e.text())})
await p.goto(require('url').pathToFileURL(path.resolve('Forest.html')).href)
for(let i=0;i<4;i++){
 await p.evaluate(i=>document.querySelectorAll('#pets button')[i].click(),i)
 await p.waitForFunction(id=>window.ready===id,['kitten','rabbit','mouse','penguin'][i],{polling:80,timeout:12000})
 await p.evaluate(i=>{document.querySelector('footer button').click();window.stamp=500+i*10000;draw(stamp);document.querySelectorAll('aside button')[4].click();draw(stamp)},i)
 for(let j=0;j<192;j++){
 if(j===103)await p.evaluate(()=>document.querySelectorAll('aside button')[1].click())
 if(j===139)await p.evaluate(()=>document.querySelectorAll('aside button')[2].click())
 const pixels=await p.evaluate(t=>{window.stamp=t;draw(t);return document.querySelector('canvas').toDataURL('image/jpeg',.958).split(',')[1]},500+i*10000+j*1000/24)
 fs.writeFileSync('../sprint/'+i+'-'+String(j).padStart(3,'0')+'.jpg',Buffer.from(pixels,'base64'))
 }
 console.log(i)
}
if(errors.length)throw Error(errors.join(' ').slice(0,500))
}finally{await b.close()}
})()


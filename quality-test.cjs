const {chromium}=require('playwright'),assert=require('node:assert/strict')
;(async()=>{
const b=await chromium.launch({channel:'chrome',args:['--enable-unsafe-swiftshader']})
try{
 const p=await b.newPage({viewport:{width:390,height:780},deviceScaleFactor:2})
 const errors=[]
 p.on('pageerror',e=>errors.push(e.message));p.on('console',e=>{if(e.type()==='error')errors.push(e.text())})
 await p.addInitScript(()=>{window.requestAnimationFrame=f=>window.paint=f})
 await p.goto(require('url').pathToFileURL(require('path').resolve('Forest.html')).href)
 await p.waitForFunction(()=>window.ready==='kitten',null,{polling:80})
 const widths=await p.evaluate(()=>{
 let t=1000
 function batch(n,interval){
 for(let k=0;k<n;k++){t+=interval;paint(t)}
 return document.querySelector('canvas').width
 }
 return [batch(3,16),batch(47,50),batch(110,50),batch(350,16),batch(535,16)]
 })
 console.log(widths,errors);assert.equal(widths[0],780);assert.equal(widths[2],390);assert.equal(widths[4],780);assert.deepEqual(errors,[])
}finally{await b.close()}
})()

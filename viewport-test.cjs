const {chromium}=require('playwright'),assert=require('node:assert/strict')
;(async()=>{
 const b=await chromium.launch({channel:'chrome'})
 try {
  const p=await b.newPage({viewport:{width:480,height:776},deviceScaleFactor:1.5})
  const errors=[]
  p.on('pageerror',e=>errors.push(e.message))
  await p.goto(require('url').pathToFileURL(require('path').resolve('Forest.html')).href)
  await p.waitForFunction(()=>window.ready==='kitten')
  for(const [width,height] of [[480,776],[360,620],[720,390],[480,776]]){
   await p.setViewportSize({width,height})
   await p.evaluate(()=>{document.body.style.height='0px';document.documentElement.style.height='0px';window.dispatchEvent(new Event('pageshow'))})
   await p.waitForFunction(()=>document.querySelector('main').offsetHeight>100&&document.querySelector('canvas').height>100)
   const h=await p.evaluate(()=>[document.body.offsetHeight,document.querySelector('main').offsetHeight])
   console.log(width,height,h);assert.equal(h[0],height)
  }
  assert.deepEqual(errors,[])
 }finally{await b.close()}
})()

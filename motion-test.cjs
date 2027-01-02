const {chromium}=require('playwright'),assert=require('node:assert/strict'),fs=require('fs')
;(async()=>{
const browser=await chromium.launch({channel:'chrome'})
try {
 const page=await browser.newPage({viewport:{width:390,height:780}})
 const errors=[]
 page.on('pageerror',e=>{console.log(e.message);errors.push(e.message)})
 const source=fs.readFileSync('forest.js','utf8').replace("R.render(scene,zone>=0?chase:page==='play'?joy:cam);",`
 if(model){
  root.updateMatrixWorld(true)
  window.sample={root:root.position.toArray(),head:joints.Head.matrixWorld.elements.slice(),rib:joints.Chest.scale.x}
 }`)
 const js=require('esbuild').buildSync({stdin:{contents:source,resolveDir:process.cwd()},bundle:true,write:false}).outputFiles[0].text
 const base='app/src/main/assets/studio/'
 const models=Object.fromEntries(['kitten','rabbit','mouse','penguin'].map(id=>[id,fs.readFileSync(base+'models/'+id+'.glb').toString('base64')]))
 const html=fs.readFileSync(base+'index.html','utf8').replace('<script src="game.js">',()=>'<script>window.library='+JSON.stringify(models)+';'+js)
 const tmp=require('path').resolve('../motion-check.html')
 fs.writeFileSync(tmp,html)
 page.setDefaultTimeout(6500)
 await page.addInitScript(()=>{window.requestAnimationFrame=cb=>window.draw=cb;Object.defineProperty(performance,'now',{value:()=>window.clock||100})})
 await page.goto(require('url').pathToFileURL(tmp).href)
 for(const [i,id] of ['kitten','rabbit','mouse','penguin'].entries()){
  await page.waitForFunction(()=>window.ready,{polling:50})
  await page.evaluate(i=>document.querySelectorAll('#pets button')[i].click(),i)
  await page.waitForFunction(id=>window.ready===id,id,{polling:50})
  const measures=await page.evaluate(()=>{
   const sampleAction=(n,count)=>{
    const rows=[]
    document.querySelectorAll('aside button')[n].click()
    for(let k=0;k<count;k++){clock+=1000/60;draw(clock);rows.push(window.sample)}
    if(rows.some(r=>[...r.head,...r.root,r.rib].some(v=>!Number.isFinite(v))))throw Error('invalid transform')
    return rows
   }
   window.clock=500
   let idle=sampleAction(3,120),jump=sampleAction(1,91),run=sampleAction(4,270),walk=sampleAction(2,445)
   let bottom=idle[0].root[1]
   return {breath:Math.max(...idle.map(r=>r.rib))-Math.min(...idle.map(r=>r.rib)),height:Math.max(...jump.map(r=>r.root[1]))-bottom,drift:Math.max(...[jump,run,walk].map(rows=>Math.hypot(...rows.at(-1).root.map((x,j)=>x-idle[0].root[j])))),maxStep:Math.max(...run.slice(1).map((r,k)=>Math.hypot(...r.root.map((v,j)=>v-run[k].root[j]))))}
  })
  console.log(id,measures)
  assert(measures.height>.19&&measures.breath>.01&&measures.drift<.001&&measures.maxStep<.25)
 }
 assert.deepEqual(errors,[])
}finally{await browser.close()}
})()

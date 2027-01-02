const {chromium}=require('playwright'),assert=require('node:assert/strict'),fs=require('fs')
;(async()=>{
const b=await chromium.launch({channel:'chrome',args:['--enable-unsafe-swiftshader']})
try{
let p=await b.newPage({viewport:{width:390,height:720}}),errors=[]
p.setDefaultTimeout(6000)
p.on('console',m=>{if(m.type()==='error')errors.push(m.text())});p.on('pageerror',e=>{console.log(e.message);errors.push(e.message)})
await p.addInitScript(()=>{window.events=[];window.Care={collection:()=>'1'.repeat(24),signal:e=>events.push(e)}})
let url='https://local.test/'
const testCode=require('esbuild').buildSync({stdin:{contents:fs.readFileSync('forest.js','utf8').concat(`
window.walker=()=>player;
window.getRig=()=>({name:model.userData.rig,bones:Object.keys(restPose).length,finite:Object.keys(restPose).every(k=>joints[k].isBone&&joints[k].matrixWorld.elements.every(Number.isFinite))})
`),resolveDir:process.cwd()},bundle:true,write:false}).outputFiles[0].text
await p.route('**/*',r=>{
 const file=new URL(r.request().url()).pathname.slice(1)||'index.html'
 return file==='game.js'?r.fulfill({body:testCode,contentType:'application/javascript'}):r.fulfill({path:'app/src/main/assets/studio/'+file})
})
const go=async m=>{await p.goto('about:blank');await p.goto(url+'#kitten/'+m);await p.waitForFunction(()=>window.ready==='kitten')}
const button=(i,sel='aside')=>p.locator(sel+' button').nth(i).click()
const wait=n=>p.waitForTimeout(n),snap=i=>p.screenshot({path:'../game'+i+'.png'})
const tap=async(x,y,drag=false)=>{
 let r=await p.locator('main').boundingBox(),k=Math.min(r.height/5.5,r.width/4.02)
 if(!drag)return p.mouse.click(r.width/2+x*k,r.y+r.height/2-y*k)
 await p.mouse.move(r.width/2+x*k,r.y+r.height/2-y*k);await p.mouse.down();await p.mouse.move(r.width/2,r.y+r.height/2,{steps:4});await p.mouse.up()
}


await p.addInitScript(()=>{delete window.Care})
const read=()=>p.evaluate(()=>JSON.parse(localStorage.petLife1))
const click=async text=>p.locator('#book button').filter({hasText:text}).first().click()
const journal=()=>p.locator('#journal').click()

const open=async()=>{await journal();await click('戶外探索');await click('森林');await wait(250)}
const use=()=>button(2,'footer')
const move=async(x,z)=>{
 const r=await p.locator('#map').boundingBox()
 await p.mouse.click(r.x+(x+36)*r.width/72,r.y+(z+18)*r.height/36)
 await p.waitForFunction(([x,z])=>Math.hypot(window.walker().x-x,window.walker().z-z)<1.3,[x,z],{timeout:20000})
 await wait(180)
}
await go('home')
await open()
await p.locator('#boost').click()
await move(-19,6);await use()
await move(-30,9);await use()
assert.equal((await read()).rescue,1)
assert.equal((await read()).stars,3)
await move(-24,8);await move(-24,1)
await move(0,1);await move(24,1)
await p.waitForFunction(()=>document.querySelector('#hint').textContent.includes('海灘'))
await p.locator('#jump').click()
await button(0,'footer')
await p.evaluate(()=>{const l=JSON.parse(localStorage.petLife1);l.finds=7;l.pets[0].bond=23;localStorage.petLife1=JSON.stringify(l)})
await go('home')
await journal();await click('戶外探索');await click('公園')
await p.locator('#boost').click();await move(0,-12);await use();await use()
assert.equal((await read()).chest,true)
assert.equal((await read()).stars,8)
await button(0,'footer')
for(const id of ['kitten','rabbit','mouse','penguin']){
 for(const [age,xp] of [0,12,45].entries()){
  await p.evaluate(xp=>{localStorage.removeItem("forest"+["kitten","rabbit","mouse","penguin"].indexOf(location.hash.slice(1).split("/")[0]));const l=JSON.parse(localStorage.petLife1);l.pets.forEach(a=>a.xp=xp);localStorage.petLife1=JSON.stringify(l)},xp)
  await p.goto('about:blank');await p.goto(url+'#'+id+'/home')
  await p.waitForFunction(id=>window.ready===id,id)
  await wait(240)
  let state=await p.evaluate(()=>window.getRig())
  assert.equal(state.name,id+'-'+age)
  assert(state.bones>=13&&state.finite)
  await button(3)
  await wait(180)
  await p.screenshot({path:'../'+id+'Age'+age+'.png'})
  await button(4,'footer');await button(0);await button(3);await wait(90)
 }
}
assert.deepEqual(errors,[])
console.log('12 rigs, clothing, rescue, world crossings and chest passed')
}finally{await b.close()}
})()


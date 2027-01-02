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

await go('home')
await open()
await button(0,'footer')
await p.evaluate(()=>{const a=JSON.parse(localStorage.petLife1);a.pets[0].bond=23;localStorage.petLife1=JSON.stringify(a)})
await go('home');await open()
await p.locator('#boost').click()
for(const [i,name] of ['螢光森林','種一座花園','海龜回大海','螢光森林'].entries()){
 await button(1,'footer');await click(name)
 for(let k=0;k<3;k++){
  await p.waitForFunction(k=>document.querySelector('#hint').textContent.includes((k+1)+'/3'),k)
  await p.locator('#guide').click()
  await p.waitForFunction(()=>document.querySelector('footer button:last-child').classList.contains('active'),null,{timeout:16000})
  await wait(320)
  if(k===1)await snap('route'+i)
  await use()
 }
 assert.equal((await read()).stars,Math.min(9,(i+1)*3))
 console.log(name,'OK')
}
assert.equal((await read()).routes,7)
await button(0,'footer')
await go('home')
assert.equal((await read()).routes,7)
assert.deepEqual(errors,[])
}finally{await b.close()}
})()

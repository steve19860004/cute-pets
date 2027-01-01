const {chromium}=require('playwright'),assert=require('node:assert/strict'),fs=require('fs')
;(async()=>{
const b=await chromium.launch({channel:'chrome',args:['--enable-unsafe-swiftshader']})
try{
let p=await b.newPage({viewport:{width:390,height:720}}),errors=[]
p.setDefaultTimeout(6000)
p.on('pageerror',e=>{console.log(e.message);errors.push(e.message)})
await p.addInitScript(()=>{window.events=[];window.Care={collection:()=>'1'.repeat(24),signal:e=>events.push(e)}})
let url='https://local.test/'
const testCode=require('esbuild').buildSync({stdin:{contents:fs.readFileSync('forest.js','utf8').replace('const draw=Math.random.bind(Math)','const draw=()=>0'),resolveDir:process.cwd()},bundle:true,write:false}).outputFiles[0].text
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

await go('home')
await button(0,'footer')
await tap(0,.6)
await button(1,'footer')
await button(0)
await wait(1500)
await button(2,'footer')
await button(0);await button(1)
assert.match(await p.locator('#wish').textContent(),/3\/3/)
await go('home')
assert.match(await p.locator('#wish').textContent(),/3\/3/)
const ready=()=>p.waitForFunction(()=>document.querySelector('#hint').textContent.includes('換你點'),null,{timeout:20000})
await go('games')
await button(5)
await ready()
await tap(1.24,-.94)
assert.match(await p.locator('#hint').textContent(),/差一點/)
await button(0)
for(let n=2;n<=4;n++){
 await ready()
 for(let j=0;j<n;j++)await tap((j%3-1)*1.24,-.94)
}
await tap(0,-.94)
assert.equal(await p.evaluate(()=>events.filter(x=>x==='won').length),1)
await go('games')
assert.match(await p.locator('aside').textContent(),/✓ 記腳印/)
assert.deepEqual(errors,[])
}finally{await b.close()}
})()

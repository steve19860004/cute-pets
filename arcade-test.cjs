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
await go('games')
for(let i of [1,2,3,4,0]){
 await button(i);await wait(300);await snap(i)
 if(i===1)for(let j=0;j<8;j++)await tap((j%3-1)*1.14+(j>5?.57:0),1.56-Math.floor(j/3)*1.15)
 if(i===2)for(let j of [0,3,1,4,2,5]){await tap((j%2-.5)*1.53,1.54-Math.floor(j/2)*1.53);await wait(130)}
 if(i===3)for(let j=0;j<3;j++){await tap((j-1)*1.255,-.49);await wait(1500)}
 if(i===4)for(let j=0;j<4;j++){await tap((j-1.5)*.922,-1.53,true);if(j<3)await p.waitForFunction(id=>window.ready===id,['rabbit','mouse','penguin'][j],{timeout:6000})}
 if(i===0){await wait(2360);await tap(-1.5,-1.6);await p.waitForFunction(()=>document.querySelector('#hint').innerText.includes('完成'),null,{timeout:35000})}
 console.log(i,await p.locator('#hint').innerText())
 assert.match(await p.locator('#hint').innerText(),/完成/)
 await button(0,'footer')
}
assert.equal(await p.evaluate(()=>events.filter(e=>e==='won').length),5)
await go('album')
for(let j=0;j<4;j++){
 await button(j,'nav');await p.waitForFunction(id=>window.ready===id,['kitten','rabbit','mouse','penguin'][j])
 for(let k=0;k<6;k++){await button(k);await wait(65)}
 await snap('album'+j)
}
assert.deepEqual(errors,[])
}finally{await b.close()}
})()

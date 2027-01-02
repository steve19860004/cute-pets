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


await p.addInitScript(()=>{delete window.Care})
const read=()=>p.evaluate(()=>JSON.parse(localStorage.petLife1))
const click=async text=>p.locator('#book button').filter({hasText:text}).first().click()
const journal=()=>p.locator('#journal').click()
async function trip(n){
 await journal();await click('戶外探索');await click(['森林','公園','海灘'][n])
 const use=p.locator('footer button').last()
 await use.click()
 assert.match(await p.locator('#prize').textContent(),/靠近/)
 await p.locator('#boost').click()
 for(let j=0;j<3;j++){
  await p.locator('#guide').click()
  await p.waitForFunction(()=>document.querySelector('footer button:last-child').classList.contains('active'),null,{timeout:16000})
  await use.click()
 }
 await p.waitForFunction(()=>document.querySelector('#hint').textContent.includes('3/3'))
 await button(0,'footer')
}
await go('home')
await journal();await click('布置');await click('地毯')
assert.equal((await read()).owned,0)
await click('回生活');await click('回小屋')
await trip(0)
assert.equal((await read()).stars,4)
await journal();await click('布置');await click('地毯')
assert.equal((await read()).stars,2)
await go('home')
assert.equal((await read()).placed,1)
await journal();await click('布置');await click('收起')
assert.equal((await read()).placed,0);assert.equal((await read()).stars,2)
await trip(0);await trip(0)
assert.equal((await read()).pets[0].xp,15)
await trip(1)
assert.equal((await read()).finds,3)
for(let i=0;i<4;i++)await trip(1)
await trip(2)
assert.equal((await read()).pets[0].xp,45)
assert.equal((await read()).finds,7)
await journal()
for(let i=0;i<2;i++){
 const label=await p.locator('#book button').filter({hasText:'›'}).nth(i).textContent()
 await click(label.trim())
 if(label.includes('餵')){await button(0);await wait(1250)}
 else if(label.includes('泡泡')){await button(0);await button(1)}
 else if(label.includes('摸摸'))await tap(0,.6)
 else await button(label.includes('穿搭')?0:label.includes('跳')?1:2)
 await journal()
}
const balance=(await read()).stars
await click('領取 5')
assert.equal((await read()).stars,balance+5)
await go('home');await journal()
assert.equal(await p.locator('#book').getByText('領取 5',{exact:false}).count(),0)
await p.evaluate(()=>{let a=JSON.parse(localStorage.petLife1);a.day--;localStorage.petLife1=JSON.stringify(a)})
await go('home');await journal()
assert.equal((await read()).done,0)
assert.equal((await read()).paid,false)
assert.equal((await read()).pets[1].xp,0)
assert.deepEqual(errors,[])
console.log('Journal tests passed')
}finally{await b.close()}
})()

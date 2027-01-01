const fs=require('fs'),dir='app/src/main/assets/studio/'
require('esbuild').buildSync({entryPoints:['forest.js'],bundle:true,minify:true,outfile:dir+'game.js',target:'chrome89'})
let lib={}
for(let id of ['kitten','rabbit','mouse','penguin'])lib[id]=fs.readFileSync(dir+'models/'+id+'.glb').toString('base64')
fs.writeFileSync('Forest.html',fs.readFileSync(dir+'index.html','utf8').replace('<script src="game.js">',()=>'<script>window.library='+JSON.stringify(lib)+';'+fs.readFileSync(dir+'game.js','utf8'))+'<!--'+fs.readFileSync(dir+'THREE-LICENSE.txt','utf8')+'-->')

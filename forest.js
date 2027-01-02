import * as T from 'three'
import {GLTFLoader} from 'three/addons/loaders/GLTFLoader.js'
import {RoundedBoxGeometry} from 'three/addons/geometries/RoundedBoxGeometry.js'
const $=x=>document.getElementById(x),stage=$('stage'),hint=$('hint'),native=window.Care
const ids=['kitten','rabbit','mouse','penguin'],names=['小紫貓','粉紅兔','嚕嚕鼠','胖企鵝']
const scene=new T.Scene(),cam=new T.OrthographicCamera(-2,2,2,-2,.1,50)
let R
try{R=new T.WebGLRenderer({antialias:true,alpha:true,preserveDrawingBuffer:!!window.library})}
catch(e){hint.textContent='無法啟動 WebGL，請使用經典模式';throw e}
R.shadowMap.enabled=true;R.shadowMap.type=T.PCFSoftShadowMap
stage.prepend(R.domElement)
const portrait=location.search.includes('portrait'); if(portrait){document.body.style.background='transparent';stage.style.background='transparent';for(let e of ['pets','rooms','tools','hint'])$(e).style.display='none'}
// Some Android WebViews report a zero CSS viewport during Compose's initial measure.
function syncViewport(){
 const h=window.innerHeight || document.documentElement.clientHeight
 if(h>0 && document.body.style.height!==h+'px') document.body.style.height=h+'px'
}
window.addEventListener('resize',syncViewport)
window.visualViewport?.addEventListener('resize',syncViewport)
window.addEventListener('pageshow',syncViewport)
syncViewport()
function resize(){
 syncViewport()
 const w=Math.max(1,stage.clientWidth),h=Math.max(1,stage.clientHeight),y=Math.max(2.21,1.81*h/w)
 Object.assign(cam,{top:y,bottom:-y,left:-y*w/h,right:y*w/h});cam.updateProjectionMatrix()
 R.setPixelRatio(Math.min(devicePixelRatio,[1,1.45,2][quality]));R.setSize(w,h)
}
new ResizeObserver(resize).observe(stage)
cam.position.set(0,3.32,11);cam.lookAt(0,1.33,0)
const sky=new T.HemisphereLight(0xfffaff,0xffddbb,1.3),sun=new T.DirectionalLight(0xffedda,2.02),rim=new T.DirectionalLight(0xc2eaff,2.5)
sun.castShadow=true;sun.shadow.mapSize.set(1024,1024)
Object.assign(sun.shadow.camera,{left:-2.85,right:2.85,top:2.85,bottom:-2.85,near:.1,far:15})
sun.shadow.normalBias=.012;sun.shadow.bias=-.00032
sun.position.set(-3.52,5.43,4.64);rim.position.set(3,3,-4);scene.add(sky,sun,rim)
const home=new T.Group(),root=new T.Group();scene.add(home,root)
home.visible=!portrait
const white=0xfff3d6,oak=0xbb7751,leaf=0x438970,blue=0x5caeb2
function shape(c,x,y,z,w,h,d,r=0,p=home){
 const geo=r<0?new T.SphereGeometry(1,24,16):r?new RoundedBoxGeometry(w,h,d,2,r):new T.BoxGeometry(w,h,d)
 const m=new T.Mesh(geo,new T.MeshStandardMaterial({color:c}));m.position.set(x,y,z)
 if(r<0)m.scale.set(w,h,d);if(p===home)m.receiveShadow=true;p.add(m);return m
}
function dispose(p){
 p.traverse(m=>{m.geometry?.dispose();m.customDepthMaterial?.dispose();m.material?.userData?.bakedMap?.dispose();m.material?.dispose();m.material?.map?.dispose()});p.clear()
}
let hairs=[],shadow,doze=0,previous=0,room=0,idx,model,joints={},angle=0,action='',start=0,look=0,gaze=0,asleep=false,soap=0,gear=[],dye=0,food,token=0,drag
const colors=[0x218693,0xcc5c64,0x8969b1,0xf09926]
function build(){
 dispose(home)
 const wall=[0xa3bdaf,0xe3c399,0x8bcdd6,0xbfb1d7,0xd6b3a3][room]
 scene.background=portrait?null:new T.Color(wall)
 shape(wall,0,3,-3.55,32,12,.2)
 for(let j=-6;j<7;j++)shape(room===2?0xcdede6:j%2?0xe6b17f:0xefc392,j*.82,-.158,0,.816,.17,16,.018)
 shape(white,0,.14,-3.33,30,.39,.2,.04)
 for(let s of [-1,1]){
  let x=s*2.03
  shape(oak,x,2.97,-3.25,2.01,2.49,.17,.085)
  shape(0x93d6ef,x,2.97,-3.148,1.84,2.33,.08)
  for(let j=-1;j<=1;j++)shape(j?0x81b982:0x649e71,x+j*.5,2.11,-3.075,.421,.34+j*.1,.035,-1)
  shape(white,x,2.97,-3.014,.078,2.33,.07)
  shape(white,x,2.97,-3.014,1.84,.083,.07)
  shape(white,x,1.727,-3,2.195,.138,.48,.06)
 }
 shape(room===2?blue:0x39857e,0,-.059,0,2.32,.062,1.82,-1)
 shape(0xf4d8a4,0,-.042,0,2.16,.064,1.69,-1)
 shape(room===3?0xbf95bd:0x86aa99,0,-.023,0,2.035,.056,1.56,-1)
 const cv=document.createElement('canvas');cv.width=cv.height=128
 const ctx=cv.getContext('2d'),g=ctx.createRadialGradient(64,64,0,64,64,64);g.addColorStop(0,'#321810af');g.addColorStop(1,'#32181000');ctx.fillStyle=g;ctx.fillRect(0,0,128,128)
 shadow=new T.Mesh(new T.PlaneGeometry(3.25,2.32),new T.MeshBasicMaterial({map:new T.CanvasTexture(cv),transparent:true,depthWrite:false}))
 shadow.rotation.x=-Math.PI/2;shadow.position.y=.042;home.add(shadow)
 if(zone>=0)return outdoor()
 if(room===0){
  decorate()
  shape(life.placed&8?0x266d93:0xdd875f,-1.85,.697,-1.96,2.6,1.44,.55,.25)
  shape(life.placed&8?0x76c8dc:0xe6ae87,-1.85,.398,-1.51,2.6,.618,1.24,.22)
  shape(white,-1.61,1,-1.518,.736,.721,.31,.145).rotation.z=-.21
  shape(oak,1.64,.36,-1.85,.693,.774,.678,.14)
  for(let j=-2;j<=2;j++)shape(j%2?leaf:0x70af66,1.64+j*.176,1.016,-1.85,.163,.636,.134,-1).rotation.z=-j*.47
 }else if(room===1){
  for(let s of [-1,1]){
   shape(leaf,s*1.8,.654,-2,2.02,1.4,1,.09);shape(white,s*1.8,1.39,-2,2.18,.15,1.14,.06)
   for(let j of [-1,1])shape(gold(),s*1.8+j*.26,1.037,-1.46,.084,.084,.07,-1)
   shape(0xdd5b4e,s*1.57,1.649,-2,.195,.194,.19,-1)
  }
 }else if(room===2){
  shape(white,0,.548,-1.82,4.72,1.16,1.61,.39);shape(blue,0,1.1,-1.82,4.38,.141,1.19,-1)
  shape(gold(),1.49,1.271,-1.77,.329,.194,.235,-1);shape(gold(),1.32,1.512,-1.77,.192,.19,.18,-1)
  shape(0xe36324,1.14,1.482,-1.69,.12,.061,.106,-1)
 }else if(room===3){
  shape(oak,0,.56,-1.94,4.81,.86,1.93,.17);shape(0xd391ad,0,.976,-1.94,4.9,.467,1.94,.16)
  for(let s of [-1,1])shape(white,s*1.53,1.27,-2.02,1.28,.29,.773,.14)
 }else{
  for(let s of [-1,1]){
   shape(oak,s*2.09,1.573,-2.21,1.74,3.27,.77,.122)
   for(let j of [-1,1]){shape(white,s*2.09+j*.398,1.572,-1.798,.769,3,.098,.056);shape(gold(),s*2.09+j*.142,1.579,-1.719,.069,.069,.069,-1)}
  }
 }
}
function gold(){return 0xffb63a}
const daylight={value:1},expression={value:new T.Vector3()}
let quality=2,frameCount=0,period=0,cooldown=0,close=false,magnify=0
const detailRatio=[.17,.44,.86];resize()
function setQuality(level){
 quality=level;resize()
 for(const h of hairs){
   const count=h.geometry.getAttribute('position').count
   h.geometry.setDrawRange(0,Math.floor(count*.5*detailRatio[level])*2)
 }
 R.shadowMap.enabled=level!==0
}
function balance(seconds){
 if(portrait||document.hidden||seconds>.48||!model)return
 if(cooldown>0){cooldown-=seconds;return}
 period+=seconds;frameCount++
 if(period<2.2)return
 const rate=frameCount/period
 if(rate<29&&quality>0){setQuality(quality-1);cooldown=3}
 else if(rate>51&&quality<2){setQuality(quality+1);cooldown=6}
 period=frameCount=0
}
// Mobile draw buffers use the Blender guide roots, local normal and tangent, in random order for LOD.
async function loadBakedFur(gltf,bytes){
 const doc=gltf.parser.json,info=doc.bufferViews[doc.extras.furAtlas]
 if(!info)return null
 const offset=28+new DataView(bytes).getUint32(12,true)+info.byteOffset
 const uri=URL.createObjectURL(new Blob([new Uint8Array(bytes,offset,info.byteLength)],{type:'image/jpeg'}))
 try{
  const texture=await new T.TextureLoader().loadAsync(uri)
  texture.colorSpace=T.SRGBColorSpace
  return texture
 }finally{URL.revokeObjectURL(uri)}
}
function applyFurMap(m,atlas){
 const head=m.name==='FurFace'
 const mat=m.material=m.material.clone()
 mat.userData.bakedMap=atlas
 mat.customProgramCacheKey=()=>head?'faceAtlas4':'bodyAtlas4'
 mat.onBeforeCompile=shader=>{
  shader.uniforms.baked={value:atlas}
  const fields='varying vec3 coatPos; varying vec3 coatN;\n'
  shader.vertexShader=fields+shader.vertexShader.replace('#include <begin_vertex>',`
   #include <begin_vertex>
   coatPos=position;coatN=normal;
  `)
  shader.fragmentShader=fields+'uniform sampler2D baked;\n'+shader.fragmentShader.replace('#include <color_fragment>',`
   #include <color_fragment>
   vec3 n=normalize(coatN),p=coatPos;
   vec3 weights=abs(n);weights*=weights;weights*=weights;
   vec3 base=diffuseColor.rgb;
   ${head?`
   vec3 f=texture2D(baked,vec2(.25,.8125)+vec2(p.x*sign(n.z),p.y)*vec2(.5,.375)/2.64+step(n.z,0.)*vec2(.5,-.375)).rgb;
   vec3 r=texture2D(baked,vec2(.75,.8125)+vec2(-p.z,p.y)*vec2(.5,.375)/2.64).rgb;
   vec3 h=texture2D(baked,vec2(.25,.4375)+vec2(p.x,-p.z)*vec2(.5,.375)/2.64).rgb;
   if(n.y<0.)h=base;
   vec3 sampleCoat=(f*weights.z+r*weights.x+h*weights.y)/max(.001,dot(weights,vec3(1.)));
   `:`
   vec2 dx=vec2(.333333,.25)/3.45;
   vec3 r=texture2D(baked,vec2(.166667,.125)+vec2(-p.z,p.y)*dx).rgb;
   vec3 h=texture2D(baked,vec2(.5,.125)+vec2(p.x,-p.z)*dx).rgb;
   if(n.y<0.)h=base;
   vec3 sampleCoat=(base*weights.z+r*weights.x+h*weights.y)/max(.001,dot(weights,vec3(1.)));
   `}
   diffuseColor.rgb=mix(base,clamp(sampleCoat*1.086,base*.31,base*2.3+.057),.73);
  `)
 }
}

// Single torso, four upper limbs. Compute weights once in bind coordinates.
// Duplicate each guide root weight at its tip so hairs cannot stretch during a stride.
const limbShader=`
 attribute vec2 attachment;
 uniform mat4 limbMatrix[4];
 vec3 deform(vec3 v,float w){
  vec3 moved=(limbMatrix[int(attachment.x)]*vec4(v,w)).xyz;
  return mix(v,moved,attachment.y/255.);
 }
`
function jointCoat(body,base,geometry){
 if(body.name!=='FurBody'||idx===3)return base
 const bones=[joints.ArmL,joints.ArmR,joints.FootL,joints.FootR],chest=joints.Chest
 const origin=body.position.clone().add(chest.position)
 const bind=bones.map(b=>new T.Matrix4().makeTranslation(origin.x-b.position.x,origin.y-b.position.y,origin.z-b.position.z))
 const frames=bones.map(()=>new T.Matrix4()),inverse=new T.Matrix4()
 const uniform={value:frames}
 body.userData.skinPose=()=>{
  const chest=joints.Chest
  chest.updateMatrix();body.updateMatrix()
  inverse.multiplyMatrices(chest.matrix,body.matrix).invert()
  for(let i=0;i<4;i++){
   bones[i]=joints[bones[i].name]
   bones[i].updateMatrix()
   const pos=restPose[bones[i].name][1]
   bind[i].makeTranslation(body.position.x-pos[0],body.position.y+chest.position.y-pos[1],body.position.z-pos[2]).scale(body.scale)
   frames[i].multiplyMatrices(inverse,bones[i].matrix).multiply(bind[i])
  }
 }
 const smooth=v=>{v=Math.max(0,Math.min(1,v));return v*v*(3-2*v)}
 function weights(g,guide){
  const data=g.attributes.position.array,pack=new Uint8Array(data.length/3*2)
  const k=guide?1/8192:1
  for(let i=0,j=0;i<data.length;i+=guide?6:3){
   const x=data[i]*k,y=data[i+1]*k,z=data[i+2]*k+origin.z
   const front=z>-.25,slot=(front?0:2)+(x<0?0:1)
   const b=bones[slot].position,span=front?.316:idx===1?.525:.432
   const amount=smooth((Math.abs(x)-.041)/.168)*smooth((span-Math.abs(z-b.z))/.183)*smooth((.112-y)/(.112+.395*(b.y+.34-.133)))
   pack[j++]=slot;pack[j++]=Math.round(amount*255)
   if(guide){pack[j]=slot;pack[j+1]=pack[j-1];j+=2}
  }
  g.setAttribute('attachment',new T.BufferAttribute(pack,2))
 }
 weights(body.geometry,false);weights(geometry,true)
 const source=limbShader
 body.customDepthMaterial=new T.MeshDepthMaterial({depthPacking:T.RGBADepthPacking})
 for(const material of [body.material,body.customDepthMaterial]){
  const prev=material.onBeforeCompile
  material.onBeforeCompile=(shader,r)=>{
   prev.call(material,shader,r)
   shader.uniforms.limbMatrix=uniform
   shader.vertexShader=source+shader.vertexShader.replace('#include <begin_vertex>', '#include <begin_vertex>\n transformed=deform(position,1.);').replace('#include <beginnormal_vertex>','#include <beginnormal_vertex>\n objectNormal=normalize(deform(normal,0.));')
  }
  material.customProgramCacheKey=()=>material.isMeshDepthMaterial?'torsoDepth38':'torsoSkin38'
 }
 const hair=base.clone()
 hair.uniforms={...base.uniforms,limbMatrix:uniform}
 hair.vertexShader=source+base.vertexShader.replace('vec4(p,1.)','vec4(deform(p,1.),1.)').replace('normalMatrix*normal','normalMatrix*deform(normal,0.)').replace('normalMatrix*fiber','normalMatrix*deform(fiber,0.)')
 return hair
}
import growth from './art/growth.json'
// Each new armature takes ownership of the existing groom, clothes and face meshes.
let rigAge=-1,restPose
function fitAge(){
 const age=level()
 if(!model||rigAge===age)return
 const {rest,scales,cages,groom}=growth[ids[idx]][age]
 coatProfile.value.set(groom.length,groom.curl)
 const old={...joints},parent=old.Pelvis.parent
 const nodes={}
 for(const [name,[p,pos]] of Object.entries(rest)){
  const prev=old[name],bone=new T.Bone()
  bone.userData={...prev.userData};bone.name=name;bone.position.fromArray(pos)
  bone.userData.originalScale=prev.userData.originalScale||prev.scale.clone()
  bone.scale.copy(bone.userData.originalScale)
  if(scales[name])bone.scale.multiply(new T.Vector3(...scales[name]))
  if(name.startsWith('Eye'))bone.scale.multiplyScalar(groom.eye)
  nodes[name]=bone
 }
 for(const [name,[p]] of Object.entries(rest)){
  const bone=nodes[name]
  ;(nodes[p]||parent).add(bone)
  for(const obj of [...old[name].children]){
   if(rest[obj.name])continue
   if(cages[name]){
    const src=obj.userData.neutral ||= [obj.position.clone(),obj.scale.clone()]
    const cage=new T.Vector3(...cages[name])
    obj.position.copy(src[0]).multiply(cage)
    obj.scale.copy(src[1]).multiply(cage)
   }
   bone.add(obj)
  }
 }
 parent.remove(old.Pelvis)
 Object.assign(joints,nodes)
 rigAge=age;restPose=rest
 model.updateMatrixWorld(true)
 model.userData.rig=ids[idx]+'-'+age
}


const coatProfile={value:new T.Vector2(1,0)},air={value:0}
function bindCoat(gltf,data){
 const doc=gltf.parser.json,offset=28+new DataView(data).getUint32(12,true)
 const groups=doc.extras.groomV1
 const mat=new T.ShaderMaterial({
  uniforms:{daylight,expression,coatProfile,air},transparent:true,depthWrite:false,
  vertexShader:`
  attribute vec3 fiber;
  attribute vec3 shade;
  attribute float tip;
  attribute vec3 muscle;
  uniform vec3 expression; uniform vec2 coatProfile; uniform float air;
  varying vec4 v;
  uniform float daylight;
  void main(){
   vec3 n=normalize(normalMatrix*normal);
   vec3 lamp=normalize(vec3(-.55,.73,.48));
   float rim=pow(clamp(1.-abs(n.z),0.,1.),2.);
   vec3 strand=normalMatrix*fiber;
   strand*=inversesqrt(max(dot(strand,strand),.0000001));
   vec3 H=normalize(lamp+vec3(0.,0.,1.));
   float tilt=dot(strand,H);
   float wrap=max(0.,(dot(n,lamp)+.27)/1.27);
   float sheen=pow(max(0.,1.-tilt*tilt),9.)*wrap;
   float light=.32+.17*n.y+.81*wrap+.35*rim+.27*sheen;
   float guard=fract(dot(position,vec3(.027,.039,.111)));
   light*=.93+.14*guard;
   light+=.28*rim*max(0.,dot(n,vec3(.58,.63,-.48)));
   vec3 tint=mix(vec3(.85,.91,1.06),vec3(1.05,1.01,.934),clamp(light*.72,0.,1.));
   v=vec4(shade*shade*tint*light*mix(.52,1.42,tip)*daylight,(.176+.61*rim)*(1.-.35*tip));
   vec3 amount=muscle*expression;
   vec3 rootPoint=position/8192.;
   if(tip>.5){
    float flow=sin(21.*rootPoint.x+14.*rootPoint.y+4.*sin(-11.*rootPoint.z));
    float len=length(fiber)/1100.;
    rootPoint+=fiber/1100.*(coatProfile.x-1.+.15*(guard-.5)+step(.946,guard)*.21)
      +len*coatProfile.y*vec3(flow+air,-.66,.24*flow);
   }
   vec3 p=rootPoint+amount.x*vec3(rootPoint.x*.037,.054,.021)
       +amount.y*vec3(rootPoint.x*.092,.014,.024)+amount.z*vec3(0.,-.064,.011);
   gl_Position=projectionMatrix*modelViewMatrix*vec4(p,1.);
  }`,
  fragmentShader:`
  varying vec4 v;
  void main(){
   gl_FragColor=v;
   #include <tonemapping_fragment>
   #include <colorspace_fragment>
  }`
 })
 for(const [name,key] of Object.entries(groups)){
  const parent=joints[T.PropertyBinding.sanitizeNodeName(name)]
  if(!parent)throw Error('Missing groom surface '+name)
  const info=doc.bufferViews[key],n=info.byteLength/16
  const raw=new DataView(data,offset+info.byteOffset,info.byteLength)
  const pos=new Int16Array(n*6),normal=new Int8Array(n*6),fiber=new Int8Array(n*6),col=new Uint8Array(n*6),tip=new Uint8Array(n*2)
  for(let k=0;k<n;k++){
   let o=k*16
   for(let d=0;d<3;d++){
    const j=k*6+d
    pos[j]=raw.getInt16(o+d*2,true)
    pos[j+3]=pos[j]+Math.round(raw.getInt8(o+6+d)*(8192/1100))
    col[j+3]=col[j]=raw.getUint8(o+9+d)
    fiber[j+3]=fiber[j]=raw.getInt8(o+6+d)
    normal[j+3]=normal[j]=raw.getInt8(o+12+d)
   }
   tip[2*k+1]=1
  }
  const g=new T.BufferGeometry(),muscle=new Uint8Array(n*6)
  if(name==='FurFace'){
   for(let i=0;i<n*6;i+=6){
    const x=Math.abs(pos[i])/8192,y=pos[i+1]/8192,front=Math.min(1,Math.max(0,(pos[i+2]/8192-.32)*3.5))*255
    muscle[i]=muscle[i+3]=front*Math.max(0,1-((x-.404)/.352)**2-((y+.212)/.221)**2)**2
    muscle[i+1]=muscle[i+4]=front*Math.max(0,1-(x/.276)**2-((y+.178)/.209)**2)**2
    muscle[i+2]=muscle[i+5]=front*Math.max(0,1-(x/.33)**2-((y+.395)/.14)**2)**2
   }
  }
  g.setAttribute('muscle',new T.BufferAttribute(muscle,3,true))
  g.setAttribute('position',new T.BufferAttribute(pos,3))
  g.setAttribute('fiber',new T.BufferAttribute(fiber,3,true))
  g.setAttribute('normal',new T.BufferAttribute(normal,3,true))
  g.setAttribute('shade',new T.BufferAttribute(col,3,true))
  g.setAttribute('tip',new T.BufferAttribute(tip,1))
  const batch=new T.LineSegments(g,jointCoat(parent,mat,g))
  batch.frustumCulled=false;parent.add(batch);hairs.push(batch)
  g.setDrawRange(0,Math.floor(n*detailRatio[quality])*2)
 }
}
const sunlit={value:0},dilation={value:1},pupilFocus={value:new T.Vector2()}
function cornea(m){
 const size=[.744,.624,.55,.42][idx]
 const tint=new T.Color([0x9baf82,0x764221,0x482d1e,0x50493f][idx])
 const material=new T.ShaderMaterial({
 uniforms:{sunlit,daylight,dilation,pupilFocus,tint:{value:tint},size:{value:size},pupil:{value:[.492,.649,.708,.68][idx]}},
 vertexShader:`
 uniform float size;
 varying vec2 st;
 varying vec3 N;
 void main(){
   st=position.xy/(.174*size);
   N=normalMatrix*normal;
   gl_Position=projectionMatrix*modelViewMatrix*vec4(position,1.);
 }`,
 fragmentShader:`
 varying vec2 st;
 varying vec3 N;
 uniform vec3 tint;
 uniform vec2 pupilFocus;
 uniform float daylight,dilation,pupil,sunlit;
 void main(){
  vec3 normal=normalize(N);
  // Offset the iris beneath the moving corneal reflection.
  vec2 iris=st-pupilFocus-.039*normal.xy;
  iris*=1.+.062*dot(st,st);
  iris.y*=1.05;
  float r=length(iris),a=atan(iris.y,iris.x);
  float fibrils=.098*sin(67.*a+sin(29.*a)+r*9.)+.16*sin(107.*a+6.*r)+.113*cos(41.*a-4.*r);
  float rays=.86+fibrils+.21*sin(23.*a+sin(5.*a)+r*12.);
  float strand=(1.-smoothstep(.586,.955,r))*(.695-.53*st.y);
  rays*=.86+.15*smoothstep(.33,.51,r)+.081*sin(17.*a+31.*r);
  rays+=.096*exp(-abs(r-.55)*31.);
  vec3 radialTint=mix(tint*vec3(1.31,.846,.59),tint*vec3(.82,1.01,1.13),smoothstep(.42,.812,r));
  vec3 rgb=radialTint*(.037+strand*rays);
  rgb+=vec3(.086,.054,.028)*exp(-abs(r-.548-.02*sin(a*21.))*47.);
  iris.x*=1.+(1.-smoothstep(.43,.63,pupil))*iris.y*iris.y*.87;
  float opening=length(iris/vec2(pupil*dilation,.714));
  rgb*=.9+.12*sin(a*56.+r*3.8)+.08*sin(a*97.);
  rgb+=vec3(.063,.046,.028)*exp(-abs(opening-1.13)*9.);
  rgb*=1.-.41*smoothstep(.71,.924,r);
  rgb=mix(vec3(.0038,.0032,.003),rgb,smoothstep(.94,1.037,opening));
  vec3 reflected=reflect(vec3(0.,0.,-1.),normal);
  vec2 d=reflected.xy-vec2(-.32,.54)+pupilFocus*.17;
  float rect=(1.-smoothstep(.201,.271,abs(d.x)))*(1.-smoothstep(.18,.276,abs(d.y)));
  rect*=smoothstep(.003,.042,abs(d.x))*smoothstep(.005,.039,abs(d.y+.065));
  float horizon=smoothstep(.05,.912,reflected.y);
  float wet=exp(-pow(abs(st.y+.59-.24*st.x*st.x)*32.,2.))*exp(-abs(st.x+.24)*4.);
  rgb+=vec3(.091,.082,.062)*wet;
  float glimmer=pow(max(0.,dot(reflected,normalize(vec3(.64,.43,.66)))),114.);
  float fresnel=pow(1.-max(0.,normal.z),3.);
  vec2 softbox=st-vec2(-.25,.259)+.164*normal.xy;
  float catchlight=exp(-dot(softbox,softbox)*131.);
  vec3 skyGlow=mix(vec3(.035,.068,.036),vec3(.11,.166,.228),smoothstep(.11,.28,reflected.y));
  rgb+=skyGlow*sunlit*.58;
  rgb+=vec3(.849,.928,1.)*(.066*horizon+.245*rect*(1.-sunlit)+.41*glimmer+.057*fresnel+.32*catchlight);
  gl_FragColor=vec4(rgb*daylight*(1.-.67*smoothstep(.08,.73,st.y+.31*st.x*st.x)),1.);
  #include <tonemapping_fragment>
  #include <colorspace_fragment>
 }`
 })
 m.material=material
}

function eyeMaterial(m){
 if(m.name.startsWith('Iris'))cornea(m)
 if(m.name.startsWith('Pupil'))m.visible=false
 if(m.name.startsWith('Glint'))m.material.emissive.set(0x718292)
 if(m.name.startsWith('Nose')){
  m.material=m.material.clone()
  m.material.onBeforeCompile=shader=>{
   shader.fragmentShader=shader.fragmentShader.replace('#include <opaque_fragment>',`
    outgoingLight*=.916+.076*sin(vViewPosition.x*463.)*cos(vViewPosition.y*581.);
    #include <opaque_fragment>`)
  }
 }
}
function addLids(bone){
 const size=[.744,.624,.55,.42][idx],depth=0,slope=[.392,.906,.858,.352][idx]*(bone.name==='EyeR'?1:-1)
 const shade=[0x958676,0xac815d,0x795440,0xf2e6d9][idx]
 bone.userData.lids=[]
 const outer=bone.name==='EyeR'?1:-1
 const almond=idx===0?.43:.214
 for(const sign of [-1,1]){
 const geo=new T.BufferGeometry(),position=new T.BufferAttribute(new Float32Array(33*9*3),3),index=[]
 for(let a=0;a<32;a++)for(let b=0;b<8;b++){
 const n=a*9+b;index.push(n,n+1,n+9,n+1,n+10,n+9)
 }
 geo.setAttribute('position',position);geo.setIndex(index)
 // Keep the lid margin darker and break up the smooth surface along the fur.
 const fibers=new Float32Array(33*9*3)
 for(let a=0;a<=32;a++)for(let b=0;b<=8;b++){
  const v=(.89+.075*Math.sin(a*17.3+sign)+.047*Math.cos(a*3+b*.51))*(1-.61*(b/8)**4)
  fibers.set([v,v,v],(a*9+b)*3)
 }
 geo.setAttribute('color',new T.BufferAttribute(fibers,3))
 const uv=new Float32Array(33*9*2)
 for(let a=0;a<=32;a++)for(let b=0;b<=8;b++)uv.set([a/32,b/8],(a*9+b)*2)
 geo.setAttribute('uv',new T.BufferAttribute(uv,2))
 const lidMat=new T.MeshStandardMaterial({color:shade,vertexColors:true,side:T.DoubleSide,roughness:.93})
 lidMat.transparent=true
 lidMat.defines={USE_UV:''}
 lidMat.onBeforeCompile=shader=>{
  shader.fragmentShader=shader.fragmentShader.replace('#include <color_fragment>',`
  #include <color_fragment>
  float margin=min(1.,sin(vUv.x*3.14159)*3.8)*smoothstep(0.,.52,vUv.y);
  diffuseColor.a*=.13+.87*margin;
  float streak=vUv.x*496.+sin(8.*vUv.y+vUv.x*45.)*1.8+vUv.y*4.;
  diffuseColor.rgb*=1.+.112*sin(streak)+.078*cos(streak*1.76+vUv.y*13.);
  `)
 }
 const m=new T.Mesh(geo,lidMat)
 m.frustumCulled=false;bone.add(m)
 const seam=new T.Line(new T.BufferGeometry().setAttribute('position',new T.BufferAttribute(new Float32Array(99),3)),new T.LineBasicMaterial({color:0x483230}))
 seam.frustumCulled=false;bone.add(seam)
 bone.userData.lids.push(q=>{
 m.visible=seam.visible=q>.002
 if(m.visible&&m.userData.last===q)return
 m.userData.last=q
 if(!m.visible)return
 for(let a=0;a<=32;a++){
 const x=Math.cos(a*Math.PI/32),r=Math.sin(a*Math.PI/32)
 for(let b=0;b<=8;b++){
 const theta=b/8*q*(Math.PI/2+sign*.185+.009)
 const y=(sign*.16*r*(1-almond*x*x)*Math.cos(theta)+outer*.022*x)*size,z=depth+(.012+(.092-.052*Math.max(0,(q-.8)*5))*r*Math.sin(theta)-slope*x*.184)*size
 position.setXYZ(a*9+b,x*.184*size,y,z)
 if(b===8)seam.geometry.attributes.position.setXYZ(a,x*.184*size,y,z+.007)
 }
 }
 position.needsUpdate=true;seam.geometry.attributes.position.needsUpdate=true;geo.computeVertexNormals()
 })
 }
}
function blinkEye(bone,q){
 q=Math.min(1,q)
 bone.userData.lids.forEach(f=>f(q))
 for(const part of bone.children)if(/^(Glint|Spark|Iris|Waterline|Lid)/.test(part.name)){part.visible=q<(/^(Glint|Spark)/.test(part.name)?.32:part.name.startsWith('Waterline')?.091:.985);if(/^(Iris|Lid)/.test(part.name))part.scale.y=1-.84*Math.max(0,(q-.53)/.47)}
}

function dress(){
 model?.traverse(m=>{
 if(!m.isMesh)return
 let j=['Hat','Bow','Frame','Coat|Collar|Button'].findIndex(x=>new RegExp('^('+x+')').test(m.name))
 if(j>=0)m.visible=!!gear[j]&&(j!==0||!crowned())
 if(/^Fur(Body|Bib)/.test(m.name))m.visible=true
 if(/^Coat|^HatBeret/.test(m.name))m.material.color.set(colors[dye])
 })
 showCrown()
}
async function load(i){
 changeZoom(false);let key=++token;idx=i;window.ready='';angle=look=gaze=0;action='';asleep=false;soap=0;drag=null
 if(model){dispose(root);model=null}
 joints={};gear=[];dye=0;hairs=[]
 try{if(native?.outfit&&page==='home'){
 const code=native.outfit()
 gear=[0,1,2,3].map(k=>code[k]==='1');dye=Number(code[4])||0
 }else{let s=JSON.parse(localStorage.getItem('forest'+i));if(s){gear=s.gear;dye=s.dye}}}catch{}
 hint.textContent='正在準備小屋…'
 let id=ids[i],loader=new GLTFLoader()
 let data=window.library?decodeModel(window.library[id]):await (await fetch('models/'+id+'.glb')).arrayBuffer()
 let gltf=await loader.parseAsync(data,'')
 const atlas=await loadBakedFur(gltf,data)
 if(key!==token){atlas?.dispose();dispose(gltf.scene);return}
 model=gltf.scene;root.add(model);root.scale.setScalar(1);angle=portrait?-.36:page==='home'?-.48:0
 model.traverse(m=>{joints[m.name]=m;if(m.isMesh){eyeMaterial(m);m.castShadow=!/Whisker|Tuft|Glint|Pupil/.test(m.name);m.receiveShadow=!/Pupil|Iris|Lid|Glint/.test(m.name)}})
 if(atlas){applyFurMap(joints.FurFace,atlas);applyFurMap(joints.FurBody,atlas)}
 bindCoat(gltf,data);rigAge=-1;fitAge();addLids(joints.EyeL);addLids(joints.EyeR);dress();ui();window.ready=id
}
function event(name){
 if(zone<0)care(name)
 if(!native&&name==='won')commitLife(3)
 if(page==="home"&&!portrait)recordWish(name)
 native?.signal(name)
 if(!native&&page==='home'){
 const k=({laugh:1,wave:2,jump:3,sleep:4,love:5})[name]
 if(k&&!(k===3&&idx===2))obtain(idx,k)
 }
}
function play(name,symbol){
 if(name==='walk'||name==='run'||name==='jump')changeZoom(false);action=name;start=performance.now();event(name)
 if(symbol){let b=document.createElement('b');b.textContent=symbol;stage.append(b);setTimeout(()=>b.remove(),1120)}
}
function change(j){
 changeZoom(false)
 if(!model)return
 if(asleep)event('wake')
 asleep=false;room=j;soap=0;action='';angle=0;build();ui()
}
function buttons(el,labels,cb,active){
 $(el).replaceChildren(...labels.map((v,j)=>{let b=document.createElement('button');b.innerHTML=v;b.className=active(j)?'active':'';b.onclick=()=>cb(j);return b}))
}
const treats=['🐟','🥕','🧀','🧊']
const lens=document.createElement('button')
lens.id='lens';stage.append(lens)
function changeZoom(value){
 close=value;lens.textContent=close?'全身':'特寫';lens.setAttribute('aria-pressed',String(close))
}
changeZoom(false)
lens.onpointerdown=e=>e.stopPropagation()
lens.onpointerup=e=>e.stopPropagation()
lens.onclick=()=>{if(!asleep)action='';angle=close?-.34:-.23;changeZoom(!close)}
function ui(){
 lifeLabel()
 if(zone>=0){
  wish.hidden=lens.hidden=true
  $('pets').replaceChildren();$('tools').replaceChildren()
  setupTrail()
  return
 }
 updateWish()
 lens.hidden=portrait||page==='play'||(page==='home'&&![0,4].includes(room))
 if(page!=='home'){if(page==='play')report();else specialUI();return}
 if(!native)buttons('pets',names,j=>load(j).catch(fail),j=>idx===j)
 buttons('rooms',['🛋️','🍽️','🛁','🌙','👗'].map((x,i)=>'<span>'+x+'</span>'+['客廳','廚房','浴室','臥室','衣櫥'][i]),change,j=>room===j)
 hint.textContent=['摸摸頭和小腳 · 左右滑動轉身','點食物或拖到嘴邊 · 最愛 '+treats[idx],soap?'搓出泡泡，再用清水沖洗':'在身上搓一搓，幫我洗澡',asleep?'噓…正在睡覺':'關燈讓我休息一下','點選配件 · 轉身看看背面'][room]
 let labels=[['招手','跳跳','散步','正面',idx===3?'快走':'快跑'],treats,['🫧 抹泡泡','🚿 沖水'],[asleep?'☀️ 起床':'🌙 關燈'],['帽子','領結','眼鏡','上衣','🎨','卸下']][room]
 if(!native&&room===0)labels.push('圖鑑','遊戲')
 buttons('tools',labels,j=>{
 if(room===0&&j>=5)return switchTo(j===5?'album':'games')
 if(!model)return
 if(room===0){if(j===4){angle=0;play('run','')}else if(j===3){angle=0;action='';changeZoom(false)}else if(j===2){angle=0;play('walk','')}else play(j?'jump':'wave',j?'⭐':'💕')}
 if(room===1)eat(j)
 if(room===2){if(!j)wash();else if(soap){soap=0;play('rinse','✨');ui()}else hint.textContent='先搓點泡泡吧'}
 if(room===3){asleep=!asleep;play(asleep?'sleep':'wake',asleep?'💤':'🌞');ui()}
 if(room===4){
 if(j===0||j===5)setBit(idx*4+3,false)
 if(j<4)gear[j]=!gear[j];else if(j===4){dye=(dye+1)%4;gear[3]=true}else gear=[]
 if(native?.outfit)event('style'+[0,1,2,3].map(i=>gear[i]?1:0).join('')+dye);else try{localStorage.setItem('forest'+idx,JSON.stringify({gear,dye}))}catch{}
 dress();play('wear','✨');ui()
 }
 },j=>room===4&&!!gear[j]&&(j!==0||!crowned()))
 if(room===1)Array.from($('tools').children).forEach((b,j)=>{
 b.style.fontSize='26px';b.style.touchAction='none'
 let ghost
 b.onpointerdown=e=>{b.setPointerCapture(e.pointerId);ghost=document.createElement('div');ghost.textContent=treats[j];ghost.style.cssText='position:fixed;font-size:40px;pointer-events:none';document.body.append(ghost);b.onpointermove(e)}
 b.onpointermove=e=>{if(ghost){ghost.style.left=e.clientX-20+'px';ghost.style.top=e.clientY-20+'px'}}
 b.onpointercancel=()=>{ghost?.remove();ghost=null}
 b.onpointerup=e=>{b.onpointercancel();if(e.clientY<stage.getBoundingClientRect().bottom){b.onclick=null;if(hit(e))eat(j);setTimeout(()=>ui(),80)}}
 })
}
const snack=new T.Group();scene.add(snack)
function eat(j){
 if(action==='eat'&&performance.now()-start<1250)return
 dispose(snack)
 makeFood(j,snack)
 angle=0;play('eat','');food=j
}
function makeFood(j,parent){
 const piece=(c,x,y,z,a,b,d,r=-1)=>shape(c,x,y,z,a,b,d,r,parent)
 if(j===0){
 piece(0x5aaacf,0,0,0,.263,.131,.112)
 for(let s of [-1,1])piece(0x2785a1,-.264,s*.051,0,.094,.057,.071).rotation.z=-s*.52
 piece(0x182943,.145,.029,.09,.026,.026,.026)
 }else if(j===1){
 const carrot=new T.Mesh(new T.ConeGeometry(.139,.49,24),new T.MeshStandardMaterial({color:0xff8a19}))
 carrot.rotation.z=2.33;parent.add(carrot)
 for(let j=0;j<3;j++)piece(leaf,.227+j*.048,.305-j*.06,0,.047,.122,.045).rotation.z=-j*.6
 }else{
 piece(j===2?0xffbf20:0x8de3fa,0,0,0,.391,.318,.28,.049)
 if(j===2)for(let k of [-1,0,1])piece(0xda7917,k*.108,Math.abs(k)*.146-.07,.139,.04,.04,.011)
 }
}
function wash(){soap=Math.min(12,soap+3);play('soap','🫧');ui()}
const bubbles=Array.from({length:12},(_,i)=>{
 const m=shape(0xd2fbff,Math.sin(i*2.4)*.668,.58+i*.124,.86,.154,.154,.154,-1,scene)
 m.material.transparent=true;m.material.opacity=.71;m.visible=false;return m
})
const ray=new T.Raycaster()
function hit(e){
 let r=stage.getBoundingClientRect(),list=[]
 ray.setFromCamera({x:2*(e.clientX-r.left)/r.width-1,y:1-2*(e.clientY-r.top)/r.height},cam)
 root.traverseVisible(m=>{if(m.isMesh)list.push(m)})
 const exact=ray.intersectObjects(list,false)[0]
 if(exact)return exact
 // A fingertip can cover the gap between the toes or pass just above a moving paw.
 for(const part of list){
  if(!/^(FurPaw|Webbed|Toe)/.test(part.name))continue
  const pad=part.getWorldPosition(new T.Vector3())
  if(ray.ray.distanceToPoint(pad)<.265*root.scale.y)return {point:pad,object:part}
 }
 return null
}
stage.onpointerdown=e=>{if(zone>=0)return trailPointer(e,0);if(page==='play')return boardTouch(e,0);if(!model||asleep)return;stage.setPointerCapture(e.pointerId);drag={x:e.clientX,y:e.clientY,a:angle,d:0}}
stage.onpointermove=e=>{if(zone>=0)return trailPointer(e,1);if(page==='play')return boardTouch(e,1);
 if(asleep)return
 look=(e.clientX/stage.clientWidth-.5)*.56
 if(!drag)return
 let dx=e.clientX-drag.x,dy=e.clientY-drag.y
 if(room===2){if(Math.hypot(dx,dy)>23&&hit(e)){wash();drag.x=e.clientX;drag.y=e.clientY}return}
 if(page==='home'&&Math.abs(dy)>19&&Math.abs(dx)<31&&hit(e)){if(!drag.d)play('love','💗');else if(action==='love'&&performance.now()-start>690)start=performance.now()-510;drag.d=1}
 else if(!drag.d)angle=drag.a+dx*.014
}
stage.onpointercancel=()=>{dragView=null;held=false;if(selected){selected.position.set((targets.indexOf(selected)-1.5)*.922,-1.53,1.5);selected=null}drag=null;look=0}
stage.onpointerup=e=>{if(zone>=0)return trailPointer(e,2);if(page==='play')return boardTouch(e,2);
 if(page!=='home'){drag=null;look=0;return}
 if(!drag)return
 let d=drag;drag=null;look=0
 if(d.d||Math.hypot(e.clientX-d.x,e.clientY-d.y)>10)return
 let h=hit(e);if(!h)return
 if(room===2)return wash()
 // Project onto the pet centre plane so the tip of a muzzle cannot steal a belly tap.
 const local=h.point.clone().sub(root.position)
 const y=(local.y-local.z*1.99/11)/root.scale.y
 if(y>[1.077,.919,.742,1.64][idx])play('love','💗');else if(y<.397)play('jump','⭐');else play('laugh','💕')
}
const drops=Array.from({length:24},(_,i)=>{
 const d=shape(0x98ddff,0,0,0,.024,.079,.024,-1,scene)
 d.visible=false;return d
})
// The static room is drawn only once for a portrait. This keeps close-up blur off the full-resolution render path.
const defocus=new T.WebGLRenderTarget(48,64,{type:T.UnsignedByteType})
const softRoom=new T.Mesh(new T.PlaneGeometry(2,2),new T.ShaderMaterial({
 uniforms:{backgroundMap:{value:defocus.texture}},
 vertexShader:`varying vec2 tex; void main(){tex=uv;gl_Position=vec4(position.xy,.999,1.);}`,
 fragmentShader:`
 uniform sampler2D backgroundMap;
 varying vec2 tex;
 void main(){
   vec3 c=texture2D(backgroundMap,tex).rgb*2.;
   for(int i=0;i<8;i++){
    float a=float(i)*.785398;
    c+=texture2D(backgroundMap,tex+vec2(cos(a),sin(a))*.026).rgb;
   }
   c*=.1;
   float falloff=dot(tex-.5,tex-.5);
   c=mix(c,vec3(.406,.459,.393),.16)*(1.-.76*falloff);
   gl_FragColor=vec4(c,1.);
   #include <colorspace_fragment>
 }`,depthWrite:false
}))
softRoom.frustumCulled=false;softRoom.renderOrder=-10;softRoom.visible=false;scene.add(softRoom)
let blurSignature=''
function portraitBackground(){
 const on=close&&magnify>.72&&page!=='play'&&!portrait
 if(!on){
   if(softRoom.visible){softRoom.visible=false;home.visible=!portrait&&page!=='play'}
   blurSignature='';return
 }
 const key=[room,idx,stage.clientWidth,stage.clientHeight].join(':')
 if(key!==blurSignature){
  blurSignature=key
  const visible=root.visible
  root.visible=false;softRoom.visible=false;home.visible=true
  const grid=R.getRenderTarget()
  defocus.setSize(56,Math.min(148,Math.max(28,Math.round(56*stage.clientHeight/stage.clientWidth))))
  R.setRenderTarget(defocus);R.render(scene,cam);R.setRenderTarget(grid)
  root.visible=visible
 }
 home.visible=false;softRoom.visible=true
}

function frame(now){
 balance((now-previous)*.001);const dt=Math.max(0,Math.min(.06,(now-previous)*.001));previous=now
 doze+=((asleep?1:0)-doze)*(1-Math.exp(-5*dt))
 const t=now*.001,age=Math.max(0,now-start)*.001,q=Math.sin(Math.PI*Math.min(1,age/1.22)),s=Math.sin
 if(model){
 fitAge()
 sunlit.value=zone<0||mission?.i===0?0:1
 air.value=zone>=0?.74*s(t*1.77)+.24*s(4.1*t):.08*s(1.8*t)
 if(zone>=0)advanceWorld(dt,t)
 let j=joints,love=action==='love'?q:0,laugh=action==='laugh'?q:0,jump=0,chew=action==='eat'?q:0,shake=action==='rinse'?q:0
 snack.visible=action==='eat'&&age<.75
 if(snack.visible){
 const a=Math.min(1,age/.64)
 snack.position.set((1-a)*.28,(.38+([1.53,1.31,.98,1.99][idx]-.38)*a)*root.scale.y,[1.74,1.92,2,1.14][idx]+.33*(1-a));snack.scale.setScalar(Math.min(1,(.75-age)*5))
 }
 if(action==='eat'&&age>.58&&food!=null){event(food===idx?'favorite':'fed');hint.textContent=food===idx?'最喜歡了！ ⭐':'好好吃！';food=null}
 if(asleep&&age>3){event('rest');start=now}
 daylight.value=1-.81*doze
 sky.intensity=1.53-1.07*doze;sun.intensity=1.78-1.52*doze;rim.intensity=2.06-1.57*doze
 gaze+=(look-gaze)*(1-Math.exp(-dt*6)); 
 if(mission?.i===0){
  sky.intensity=.54;sun.intensity=.38;rim.intensity=1.12;daylight.value=.54
 }
 const bird=idx===3,rabbit=idx===1,mouse=idx===2
 const running=zone>=0?player.speed>4:action==='run'
 const duration=(running?[3.23,3.04,2.67,4.03]:[6.4,5.52,4.83,6.9])[idx]
 // Smooth acceleration and braking with a constant-speed middle section.
 const travel=running||action==='walk'?Math.min(1,age/duration):0
 const edge=.109
 const easeDistance=u=>u*(u/edge)**2*(1-.5*u/edge)
 const walk=(travel<edge?easeDistance(travel):travel>1-edge?1-edge-easeDistance(1-travel):travel-edge*.5)/(1-edge)
 const cycles=(running?[6,5,9,9]:[8,6,12,10])[idx]
 const hop=action==='jump'?Math.min(1,age/[.94,1.02,.715,.79][idx]):1
 const airborne=Math.max(0,Math.min(1,(hop-.20)/.46))
 jump=4*airborne*(1-airborne)
 const preload=s(Math.PI*Math.min(hop/.20,1))**2
 const settle=s(Math.PI*Math.max(0,(hop-.66)/.34))**2
 const compression=(preload+.61*settle)*[.124,.143,.074,.034][idx]
 const ramp=zone>=0?Math.min(1,player.speed/3):.5-.5*Math.cos(Math.PI*Math.min(1,travel*7,(1-travel)*7))
 const stepTime=zone>=0?player.steps:walk*cycles+.031*s(walk*12.56637),step=s(stepTime*Math.PI*2)*ramp
 const heading=2*Math.PI*walk, radius=running?.691:.606
 const scale=zone>=0?[.82,.91,1][rigAge]:(1-(bird?0:.135)*Math.abs(s(angle))**4)*(page==="home"&&!portrait&&!close?[.94,1,1.07][level()]:1)
 const near=close&&page!=='play'&&room!==1&&room!==2
 magnify+=((near?1:0)-magnify)*(1-Math.exp(-dt*7))
 const zoom=1-(rabbit?.21:idx===0?.115:.044)*s(Math.PI*hop)**2-(bird?.072:.215)*ramp+[1.061,.995,1.114,1.208][idx]*magnify
 const side=Math.sin(angle)*[.853,.941,1.046,.203][idx]*magnify*scale
 cam.position.x=side
 cam.position.y=3.32+magnify*([1.55,1.36,.953,2.12][idx]-1.33)
 cam.updateMatrixWorld()
 if(cam.zoom!==zoom){cam.zoom=zoom;cam.updateProjectionMatrix()}
 if(page!=='play')root.scale.setScalar(scale)
 root.position.x=-radius*Math.cos(heading)*ramp
 root.position.z=radius*s(heading)*ramp
 root.rotation.y=zone>=0?player.facing:angle+shake*.18*s(29*t)+heading
 shadow.position.set(root.position.x,.042,root.position.z-.135)
 shadow.rotation.z=root.rotation.y
 const spread=1+.23*jump
 shadow.scale.set(scale*(bird?.86:.66)*spread,scale*(bird?.76:1.44)*spread,1)
 shadow.material.opacity=1-.61*jump
 const stride=stepTime%1
 const rearPush=running?.385:.48
 const floatTime=Math.max(0,Math.min(1,(stride-rearPush)/(.68-rearPush)))
 const bound=rabbit?4*floatTime*(1-floatTime)*ramp:0
 const absorb=rabbit?ramp*Math.max(0,1-Math.abs(stride-.76)/.103)**2:0
 const sleep=doze,rest=page==='album'&&(pose===1||pose===4)?1:0
 const down=compression+.042*absorb+(sleep||rest)*(bird?.093:mouse?.138:.234)
 const pace=running?ramp:0
 const floatPhase=Math.max(0,((stride%.5)-.442)/.058)
 const flight=running&&!bird&&!rabbit?4*floatPhase*(1-floatPhase)*pace:0
 const bob=(bird?.043:mouse?.009:.019)*step*step+bound*(running?.19:.115)+.011*flight
 root.rotation.z=step*(bird?.131:mouse?.027:.024)
 root.position.y=(bird?-.012:-.046)+[.462,.529,.279,.202][idx]*jump+bob
 j.Pelvis.position.y=restPose.Pelvis[1][1]-down
 j.Pelvis.rotation.z=(bird?.017:.009)*s(t*1.74)
 const lung=t*[1.078,1,.929][rigAge]*(asleep?1.71:[3.29,4.44,5.65,2.77][idx])+.19*s(t*.98+idx)+.17*s(t*.347+idx*3)+(running?Math.min(age,duration)*Math.PI*2/duration:0)
 const breath=(.87*s(lung)+.13*s(2*lung-.61))*(1+.12*s(t*.743)+.26*pace-.55*jump)
 j.Chest.scale.set(1+.017*breath,1+.012*breath,1+.004*breath+.016*pace*step)
 const sniff=Math.pow(Math.max(0,s(t*[1.23,2.33,2.71,.83][idx]+.82*s(t*.79))),3)*(1-sleep)
 // Quick fixation, followed by a delayed, smaller head turn.
 const scan=u=>.72*Math.tanh(5.8*s(u*.721+.77*s(u*1.14)+idx))+.28*Math.tanh(8*s(u*1.69+idx))
 const listen=scan(t-.135)
 const glance=scan(t)-listen
 const attention=((.136*listen+.036*s(t*1.42+.42*s(t*.71)))*(1-.81*ramp)+.102*ramp+gaze)*(1-sleep)
 j.Chest.rotation.y=(bird?.052:mouse?.039:.029)*step
 j.Chest.rotation.x=(bird?.014:-.021)*breath+.034*sniff+.149*bound*(floatTime-.5)+.065*absorb+.079*(preload+settle)+.274*jump*(airborne-.5)+.032*pace*step+.028*flight
 j.Head.rotation.set(.013*s(t*2+.28*s(t*.89))+(rabbit?.055:mouse?.094:.032)*sniff+.045*laugh+.116*chew*s(18*t)+.34*sleep-.139*love+(bird?.011:.027)*step+.022*sniff*s(t*13)-.086*jump*(airborne-.5)-.038*bound,attention+.28*sleep,.019*s(t*1.7+idx)+love*.207+shake*.186*s(32*t)+laugh*.081*s(22*t)+sleep*.184)
 const curious=zone>=0&&leader?Math.max(0,1-distance(leader)/5):0
 const tilt=.075*Math.pow(Math.max(0,s(t*1.13+.54*idx)),5)*(1-ramp)*(1-sleep)
 j.Head.rotation.z+=tilt*(idx%2?1:-1)
 j.Head.rotation.x+=curious*.17
 j.Head.position.y=restPose.Head[1][1]+.008*breath-.11*chew-.103*sleep
 j.Jaw.rotation.x=.14*chew*s(28*t)
 j.Jaw.position.y=.39-.047*chew*(1+s(28*t))-.02*love-.04*laugh
 const twitch=sniff*(rabbit?.119:mouse?.087:.033)*s(t*(rabbit?19:mouse?27:14))
 const lift=Math.min(1,love*.99+laugh*(.722+.236*s(19*t)))
 const inhale=(.5+.5*s(t*(rabbit?19:mouse?27:14)))*sniff*(bird?.071:1)
 const jaw=.48*chew*(1+s(t*28))+.286*laugh+.152*love
 expression.value.set(lift,inhale,jaw)
 const face=j.FurFace
 if(face.morphTargetInfluences){
   face.morphTargetInfluences[0]=lift;face.morphTargetInfluences[1]=inhale;face.morphTargetInfluences[2]=jaw
 }
 j.Nose.scale.y=1+twitch
 j.Nose.scale.x=1-.37*twitch
 if(!bird){
   j.Nose.position.y=.531+.014*inhale
   j.Nose.position.z=[1.006,1.14,1.27][idx]+.024*inhale
   for(let o of [j.Nostril,j.Nostril001])if(o){
    o.position.y=.539+.014*inhale;o.position.z=[1.056,1.19,1.32][idx]+.024*inhale
   }
 }
 for(const o of j.Head.children){
  if(o.name.startsWith('Whisker'))o.rotation.x=.028*twitch+.009*chew*s(21*t)+.006*breath+.017*sniff*s(t*10+o.id*.46)-.026*pace
  if(o.name.startsWith('Smile'))o.rotation.x=.012*laugh+.019*chew*(1+s(t*21))
 }
 j.Tongue.visible=chew>.12 && !bird
 j.Tongue.position.z=(bird?.132:idx===2?.452:idx===1?.322:.188)+.074*(chew+love*.47)
 j.Tail.rotation.y=(.197*s(t*(idx===0?2.24:1.84))+.086*s(t*3.1)+.22*love)*(1-sleep)
 j.Tail.rotation.z=idx===0?.185*s(t*1.86)+.071*s(t*3.45)-.19*step:0
 dilation.value=1-sunlit.value*(idx===0?.21:.074)+.131*love+.047*sniff+.21*doze-.018*breath+.083*Math.abs(gaze)
 pupilFocus.value.set(gaze*.151+.044*glance-.023*listen+.044*Math.tanh(8*s(t*1.43+idx+.7*s(t*1.12))),.012*breath-.049*sniff)
 const beat=t+.13*s(.467*t+idx)+idx*.763+.107*s(.98*t)
 const pulse=x=>{
  const u=Math.max(0,Math.min(1,x<0?1+x*12.8:1-(x-.029)*6.8))
  return u*u*(3-2*u)
 }
 const blink=portrait?0:Math.max(.21*settle,.15*absorb,pulse(beat%5.21-2.15),pulse(beat%8.87-5.37),pulse(beat%8.87-5.71)*.71)
 const focus=.011*Math.tanh(6*s(t*.97+idx))+.012*Math.tanh(9*s(t*1.61))
 for(const eye of [j.EyeL,j.EyeR]){
  eye.rotation.y=gaze*.135+focus+.032*glance-.036*pace
  eye.rotation.x=-.027*sniff+.018*Math.tanh(7*s(t*1.15))
 }
 for(const k of ['L','R']){
 const sign=k==='L'?-1:1
 blinkEye(j['Eye'+k],Math.min(1,Math.max(.14*curious+.076*sniff,love*1.23,blink*(1+.035*sign),sleep*1.34,laugh*1.16,page==='album'&&pose===4?1:0)))
 const twitch=Math.max(0,s(t*1.71+sign*2))**12
 j['Ear'+k].rotation.x=(rabbit?.41:.153)*twitch-.164*sleep-.082*step-.068*pace+(rabbit?.296:.088)*jump-(rabbit?.146:.055)*settle+.074*absorb
 j['Ear'+k].rotation.z=sign*(.041*s(t*2.6+sign)+(rabbit?.065:.23)*love+(rabbit?-.083:.31)*jump+(rabbit?.084:.171)*twitch)
 j['Ear'+k].rotation.y=sign*(.139*twitch+.087*curious)-.32*attention+(rabbit?.205:.135)*Math.max(0,sign*listen)*sniff
 let wave=k==='R'&&action==='wave'?q:0
 if(bird){
 // Keep wing roots following the expanding chest and absorb weight on the planted foot.
 j['Arm'+k].position.x=restPose['Arm'+k][1][0]*j.Chest.scale.x
 j['Arm'+k].position.y=restPose['Arm'+k][1][1]+.76*(j.Chest.scale.y-1)
 j['Arm'+k].position.z=-sign*.541*j.Chest.rotation.y+.76*j.Chest.rotation.x
 j['Arm'+k].rotation.z=sign*(.15+.08*s(t*2.2)+.48*jump+.49*laugh+.278*step*step+wave*(1.72+.334*s(17*t)))
 j['Arm'+k].rotation.x=step*sign*.26
 j['Foot'+k].position.y=.075+down+.107*Math.max(0,step*sign)**2-bob-.366*sign*root.rotation.z
 j['Foot'+k].position.z=.076+.184*sign*ramp*Math.cos(2*Math.PI*stepTime)
 j['Foot'+k].rotation.x=jump*.475+.27*Math.max(0,step*sign)*Math.cos(2*Math.PI*stepTime)*sign
 }else{
 for(const prefix of ['Arm','Foot']){
 const front=prefix==='Arm',upper=j[prefix+k],lower=j[prefix+'B'+k],foot=j[prefix+'P'+k]
 const offset=rabbit?(front?.32:0):running?(k==='L'?0:.5)+(front?.5:0):(k==='L'?0:.5)+(front?(mouse?.5:.23):0)
 const phase=(stepTime+offset)%1,stance=running?(rabbit?.385:.442):rabbit?.48:.616
 const u=Math.max(0,(phase-stance)/(1-stance))
 const lift=Math.sin(Math.PI*u)**2*ramp*[1.083,1,.947][rigAge]
 // Counter-rotate a planted paw around the circle, then swing it to the next contact.
 const stridePhase=phase<stance?.5-phase/stance:-.5+u*u*(3-2*u)
 const turn=zone>=0?0:stridePhase*stance*2*Math.PI/cycles*ramp
 const reach=zone>=0?stridePhase*stance*[1.5,1.72,1.21,1.08][idx]*ramp:(radius-upper.position.x)*Math.sin(turn)+upper.position.z*(Math.cos(turn)-1)
 const lateral=(upper.position.x-radius)*(Math.cos(turn)-1)+upper.position.z*Math.sin(turn)
 const L=-lower.position.y
 const pawLift=front?(wave*.48+chew*.156+love*.073):0
 const z=reach+jump*(front?-.056+.281*airborne:-.177+.207*airborne)+(front?.054:-.036)+(front?wave*.31+chew*.17:0)+down*(front?1.14:.74)
 const dy=Math.max(.138,2*L-.048-down+bob-.025*flight-.131*bound-lift*(rabbit?.226:mouse?.088:.137)*(1+.25*pace)-pawLift-jump*2*L*(front?.316-.26*airborne:.137+.222*airborne))
 const vertical=Math.hypot(dy,lateral)
 const extension=Math.max(1,Math.hypot(z,vertical)/(2*L))
 upper.scale.setScalar(extension)
 const bend=(front?1:-1)*Math.acos(Math.min(1,Math.hypot(z,vertical)/(2*L)))
 upper.rotation.set(-Math.atan2(z,vertical)+bend,0,Math.atan2(lateral,dy)+sign*(front?wave*(.216+.16*s(t*17)):0),'ZXY')
 foot.rotation.z=-Math.atan2(lateral,dy)
 foot.rotation.y=turn
 lower.rotation.x=-2*bend

 foot.rotation.x=-upper.rotation.x-lower.rotation.x+jump*(front?.417-.591*airborne:.462-.228*airborne)+lift*(.103+.27*Math.cos(Math.PI*u))
 }
 }
 }
 drops.forEach((m,i)=>{
 m.visible=action==='rinse'&&age<1.08
 if(m.visible)m.position.set(Math.sin(i*2.38)*1.09,3.95-((age*5.6+i*.77)%3.89),1.89)
 })
 bubbles.forEach((m,i)=>{m.visible=i<soap;m.position.z=idx===3?.86:1.556;m.position.y=.58+i*.124+.052*s(t*3+i)})
 }
 elapsed+=dt
 if(model&&page==='album')albumTick()
 if(model)joints.FurBody.userData.skinPose?.()
 if(page==='play'&&model)tickBoard(dt)
 portraitBackground()
 R.render(scene,zone>=0?chase:page==='play'?joy:cam);requestAnimationFrame(frame)
}
function fail(e){console.error(e);hint.textContent='模型載入失敗，請切換經典模式'}
const draw=Math.random.bind(Math)
const modes=['接食物','戳泡泡','翻牌配對','躲貓貓','誰愛吃什麼','記腳印']
const poseNames=['站好好','坐坐','揮手','跳跳','睡覺','抱愛心']
const currentMode=location.hash.split('/')[1]||'home'
let page=currentMode,activity=-1,pose=0,elapsed=0,score=0,goal=0,lock=0,first=null,slot=0,basket,drop,selected=null,targets=[],rewarded=false,turn=0,held=false
const board=new T.Group()
scene.add(board)
const joy=new T.OrthographicCamera(-2,2,2.8,-2.8,.1,50)
joy.position.set(0,0,10)
const collectible=new T.Group()
scene.add(collectible)
function prop(kind){
 dispose(collectible)
 if(kind==='carrot')makeFood(1,collectible)
 if(kind==='heart'){
 const outline=new T.Shape()
 outline.moveTo(0,-.3);outline.bezierCurveTo(-.78,.22,-.16,.49,0,.19);outline.bezierCurveTo(.16,.49,.78,.22,0,-.3)
 const heart=new T.Mesh(new T.ExtrudeGeometry(outline,{depth:.09,bevelThickness:.034,bevelSize:.027,bevelSegments:3}),new T.MeshStandardMaterial({color:0xf63c66}))
 collectible.add(heart)
 }
 if(kind==='lantern'){
 shape(0xff7126,0,0,0,.291,.312,.22,-1,collectible)
 for(let k of [-1,1])shape(gold(),0,k*.285,0,.34,.086,.31,.03,collectible)
 shape(0xe43d25,0,-.426,0,.061,.154,.066,.02,collectible)
 }
}
function unlocked(i,k){
 if(native?.collection)return native.collection()[i*6+k]==='1'
 try{return !k||localStorage.getItem('wild'+i+k)==='1'}catch{return !k}
}
function obtain(i,k){
 if(!native)try{localStorage.setItem('wild'+i+k,'1')}catch{}
 else event('card'+i+k)
}
function albumPose(k){
 if(!unlocked(idx,k)){hint.textContent=['到首頁選牠一次','搔肚子或翻牌配對','在客廳揮手',idx===2?'完成餵食遊戲':'摸小腳或玩躲貓貓','去臥室關燈','玩戳泡泡或誰愛吃什麼'][k];return}
 pose=k;angle=0;elapsed=0
 prop(k===5?['heart','carrot','lantern','heart'][idx]:k===3&&idx===2?'carrot':'')
 albumButtons()
}
function albumButtons(){
 let labels=poseNames.slice()
 if(idx===2){labels[3]='啃蘿蔔';labels[5]='提燈籠'}
 if(idx===1)labels[5]='抱蘿蔔'
 const open=labels.map((_,j)=>unlocked(idx,j))
 buttons('tools',labels.map((n,j)=>(open[j]?'':'🔒')+n),albumPose,j=>j===pose&&open[j])
 hint.textContent=names[idx]+' · '+open.filter(Boolean).length+' / 6　滑動轉身'
}
function switchTo(next){
 changeZoom(false)
 page=next;activity=-1;pose=0;score=0;elapsed=0;held=false;drag=null;angle=0;action='';soap=0
 if(asleep)event('wake')
 asleep=false;doze=0
 dispose(board);dispose(collectible)
 root.visible=true;root.position.set(0,0,0);root.scale.setScalar(idx===1?.858:1)
 home.visible=!portrait;room=0;build();ui()
}
function specialUI(){
 if(page==='album'&&!unlocked(idx,pose))hint.textContent='選擇已解鎖的姿勢'
 buttons('pets',names,i=>{if(i===idx)return;pose=0;dispose(collectible);load(i).catch(fail)},j=>idx===j)
 buttons('rooms',native?['回到小屋']:['回小屋','圖鑑','遊戲'],j=>{if(native)event('return'+idx);else switchTo(['home','album','games'][j])},j=>!native&&page===['home','album','games'][j])
 if(page==='album')albumButtons()
 else{
 hint.textContent=names[idx]+' · 遊戲獎章 '+bits.slice(16).filter(Boolean).length+' / 6'
 buttons('tools',modes.map((m,i)=>bits[16+i]?'✓ '+m:m),startGame,()=>false)
 }
}
function unit(x,y,z=0){
 const o=new T.Group();o.position.set(x,y,z);board.add(o);return o
}
function startGame(i){
 journal.hidden=true
 lens.hidden=true;changeZoom(false)
 if(!model)return
 dispose(board);page='play';activity=i;elapsed=score=lock=turn=0;first=selected=null;rewarded=held=false;targets=[];angle=0;action='';drag=null
 updateWish();goal=[5,8,3,3,4,3][i]
 $('pets').replaceChildren()
 buttons('rooms',['‹ 選遊戲','重新玩'],j=>{if(model)j?startGame(i):switchTo('games')},()=>false)
 $('tools').replaceChildren()
 home.visible=false;scene.background=new T.Color([0xb0ddcf,0x92d6eb,0xfbd9ae,0xa9daca,0xffdeb8,0xbfcfea][i])
 root.visible=i!==2
 for(let q of [-1,1]){
   for(let j=-1;j<=1;j++)shape(0xfff9e9,q*1.78+j*.321,2.26-.098*Math.abs(j),-2.9,.45,.263-.06*Math.abs(j),.157,-1,board)
   for(let j=0;j<4;j++){
    const x=q*(.39+j*.533),y=-2.371+.17*Math.sin(j*3+q)
    for(let k=0;k<5;k++)shape(0xffecdb,x+.076*Math.cos(1.257*k),y+.076*Math.sin(1.257*k),-.89,.056,.059,.043,-1,board)
    shape(0xffaf36,x,y,-.81,.059,.057,.033,-1,board)
   }
 }
 for(let j=-4;j<=4;j++)shape(j%2?0x70b498:0x82bd88,j*.79,-3.24,-2,1.24,1.45+.25*Math.cos(j*2),.8,-1,board)
 if(i===0){
 basket=unit(0,-1.71,1)
 shape(0xc87b3d,0,0,0,1.19,.421,.55,.116,basket)
 shape(0xffc766,0,.189,0,1.31,.129,.627,.06,basket)
 for(let j=-2;j<=2;j++)shape(0xeab566,j*.202,0,.276,.063,.32,.02,.01,basket)
 drop=unit(0,2.12,1);makeFood(idx,drop);drop.scale.setScalar(1.37)
 }else if(i===1){
 for(let k=0;k<8;k++){
 let o=unit((k%3-1)*1.14+(k>5?.57:0),1.56-Math.floor(k/3)*1.15,2)
 let m=shape(0x72cfe7,0,0,0,.436,.436,.436,-1,o)
 Object.assign(m.material,{transparent:true,opacity:.66,roughness:.1})
 shape(0xffffff,-.133,.193,.351,.091,.065,.033,-1,o)
 shape(0xf1fcff,.13,.122,.392,.037,.035,.02,-1,o)
 targets.push(o)
 }
 }else if(i===2){
 const deck=[0,1,2,0,1,2]
 for(let k=5;k>0;k--){let r=Math.floor(draw()*(k+1));[deck[k],deck[r]]=[deck[r],deck[k]]}
 deck.forEach((v,k)=>{
 let o=unit((k%2-.5)*1.53,1.54-Math.floor(k/2)*1.53)
 shape(0xfff6e6,0,0,0,1.35,1.324,.163,.08,o)
 shape(0x277e78,0,0,.082,1.237,1.207,.096,.048,o)
 for(let s of [-1,0,1])shape(white,s*.227,.198-.06*Math.abs(s),.15,.097,.129,.043,-1,o)
 shape(white,0,-.096,.15,.252,.191,.052,-1,o)
 let token=new T.Group();o.add(token);token.rotation.y=Math.PI;token.position.z=-.332;token.scale.setScalar(1.29);makeFood(v,token)
 Object.assign(o.userData,{v,up:false,done:false});targets.push(o)
 })
 }else if(i===3){
 slot=Math.floor(draw()*3)
 for(let j=0;j<3;j++){
 const o=unit((j-1)*1.255,-.573,1)
 for(let q=-1;q<=1;q++)shape(q?0x39896a:0x5dad66,.29*q,.184-.174*Math.abs(q),0,.347,.513,.357,-1,o)
 for(let q of [-1,1])shape(0xffbd5b,q*.212,.149*q,.363,.075,.075,.043,-1,o)
 targets.push(o)
 }
 }else if(i===5){
 setupMemory()
 }else{
 for(let j=0;j<4;j++){
 let o=unit((j-1.5)*.922,-1.53,1.5)
 shape(white,0,0,-.25,.86,.88,.123,.06,o)
 makeFood(j,o);targets.push(o)
 }
 }
 report()
}
function report(msg){
 if(activity===5)return
 hint.textContent=(msg||['拖動籃子接住食物','點破所有泡泡','找出相同的食物','哪叢葉子在動？','把最愛的食物拖給'+names[idx]][activity])+'　'+score+' / '+goal
}
function point(){
 score++;event('pop')
 if(score<goal){report();return}
 setBit(16+activity,true);rewarded=true;hint.textContent='完成了！  ⭐ +3';event('won')
 obtain(idx,[2,5,1,3,5,2][activity])
 if(activity===4)for(let k=0;k<4;k++)obtain(k,5)
 if(activity===4)obtain(2,3)
 buttons('tools',['再玩一次','選遊戲'],j=>j?switchTo('games'):startGame(activity),()=>false)
}
function gameXY(e){
 let rect=stage.getBoundingClientRect()
 return [(2*(e.clientX-rect.left)/rect.width-1)*joy.right,(1-2*(e.clientY-rect.top)/rect.height)*joy.top]
}
function boardTouch(e,phase){
 if(rewarded||lock>0||!model)return
 const [x,y]=gameXY(e)
 if(phase===0){stage.setPointerCapture(e.pointerId);held=true}
 if(!held)return
 if(activity===0){basket.position.x=T.MathUtils.clamp(x,-joy.right+.515,joy.right-.515)}
 if(phase===2)held=false
 if(activity===4&&selected){
 if(phase===1){selected.position.set(x,y,2);return}
 if(phase===2){
 let k=targets.indexOf(selected),tap=y< -1.03&&Math.abs(x-(k-1.5)*.922)<.45
 selected.position.set((k-1.5)*.922,-1.53,1.5);selected=null
 if(!tap&&(y<-.76||y>2.23||Math.abs(x)>1.16))return
 if(k!==idx){report('再試試 '+treats[idx]);return}
 point()
 if(!rewarded){lock=.7;turn=(idx+1)%4}
 return
 }
 }
 if(phase!==0)return
 ray.setFromCamera({x:x/joy.right,y:y/joy.top},joy)
 const o=targets.find(g=>g.visible&&ray.intersectObject(g,true).length)
 if(!o)return
 if(activity===5)return tapMemory(targets.indexOf(o))
 if(activity===1){o.visible=false;point()}
 if(activity===2&&!o.userData.up){
 o.userData.up=true
 if(!first)first=o
 else if(first.userData.v===o.userData.v){first.userData.done=o.userData.done=true;first=null;point()}
 else{lock=.96;first=null}
 }
 if(activity===3){
 if(targets[slot]===o){point();if(!rewarded){lock=1.02;report('找到了！')}}
 else report('仔細看搖動的葉子')
 }
 if(activity===4)selected=o
}
function tickBoard(dt){
 joy.top=Math.max(2.75,2.01*stage.clientHeight/stage.clientWidth);joy.bottom=-joy.top
 joy.right=joy.top*stage.clientWidth/stage.clientHeight;joy.left=-joy.right;joy.updateProjectionMatrix()
 if(lock>0){
 lock-=dt
 if(lock<=0){
 if(activity===2)targets.forEach(g=>{if(!g.userData.done)g.userData.up=false})
 if(activity===3){slot=(slot+1+Math.floor(draw()*2))%3;report()}
 if(activity===4){load(turn).catch(fail);return}
 }
 }
 const t=elapsed
 if(activity===5)return tickMemory(dt)
 let scale=[.365,.34,0,.354,.832][activity]
 root.scale.setScalar(scale*(idx===1?.85:1))
 root.position.set(0,[-1.669,-2.14,0,-.92,-.799][activity],0)
 if(activity===0){
 root.position.x=basket.position.x
 if(!rewarded){
 drop.position.y-=dt*(1.477+score*.155);drop.rotation.z+=dt*1.53
 let caught=drop.position.y< -1.21&&drop.position.y> -1.78&&Math.abs(drop.position.x-basket.position.x)<.73
 if(caught||drop.position.y< -2.67){if(caught)point();drop.position.y=2.36;drop.position.x=draw()*3-1.5}
 }
 }
 if(activity===1)targets.forEach((g,k)=>{g.position.x=(k%3-1)*1.14+(k>5?.57:0)+.14*Math.sin(t*1.55+k);g.position.y=1.56-Math.floor(k/3)*1.15+.241*Math.cos(t+k)})
 if(activity===2)targets.forEach(g=>{g.rotation.y+=((g.userData.up?Math.PI:0)-g.rotation.y)*Math.min(1,dt*13);g.scale.setScalar(g.userData.done?.885:1)})
 if(activity===3){
 root.position.x=(slot-1)*1.255
 root.visible=rewarded||lock>0||t<1.13
 root.position.y= -.41+.45*Math.abs(Math.sin(t*4))
 targets.forEach((g,j)=>g.rotation.z=j===slot?.136*Math.sin(t*14):0)
 }
 if(activity===4)targets.forEach((g,j)=>g.rotation.y=.38*Math.sin(t*2+j))
}
function albumTick(){
 const j=joints,t=elapsed,s=Math.sin
 const sit=pose===1||pose===4
 j.Chest.scale.y*=sit?.962:1
 if(pose===0)j.Chest.scale.y*=1.061
 if(pose===2)j.ArmR.rotation.z=(idx===3?1.84:.81)+.22*s(11*t)
 if(pose===3&&idx!==2){root.position.y+=.69*Math.max(0,s(t*4))**2;j.ArmL.rotation.z=-.66;j.ArmR.rotation.z=.66}
 if(pose===4){j.Head.rotation.z=.245;j.Head.rotation.x=.219;j.Chest.rotation.x=.13}
 collectible.visible=pose===5||pose===3&&idx===2
 if(collectible.visible){
 const chew=pose===3?.29+.05*s(t*12):0
 if(idx===3)j.ArmL.rotation.x=j.ArmR.rotation.x=-.853-chew
 collectible.position.set(Math.sin(angle)*1.417,([.889,.68,.591,1.156][idx]+chew)*root.scale.y,Math.cos(angle)*1.417)
 collectible.rotation.y=angle
 }
}


// Four bits per pet (three wishes and crown), then six permanent arcade stamps.
let bits=Array(22).fill(false),prizeTimer
try{
 const stored=native?.trail?native.trail():localStorage.getItem('petTrail1')
 if(/^[01]{22}$/.test(stored))bits=stored.split('').map(x=>x==='1')
}catch{}
function setBit(i,on){
 if(bits[i]===on)return
 bits[i]=on
 const data=bits.map(Number).join('')
 try{if(native?.saveTrail)native.saveTrail(data);else localStorage.setItem('petTrail1',data)}catch{}
}
const wish=$('wish'),panel=$('wishes')
const countWishes=()=>bits.slice(idx*4,idx*4+3).filter(Boolean).length
const crowned=()=>bits[idx*4+3]&&countWishes()===3
function updateWish(){
 wish.hidden=portrait||page!=='home'
 wish.textContent=(countWishes()===3?'👑 ':'🐾 ')+'心願 '+countWishes()+'/3'
}
function tasks(){
 return [[['love','摸摸我的頭'],['jump','陪我跳跳'],['wave','跟我招手'],['run','陪我快走']][idx],['favorite','餵我吃最愛的 '+treats[idx]],['rinse','抹泡泡，再沖水']]
}
for(const e of ['pointerdown','pointerup','pointermove'])wish.addEventListener(e,x=>x.stopPropagation())
wish.onclick=()=>{
 if(!model)return
 panel.replaceChildren()
 const title=document.createElement('h3')
 title.textContent=names[idx]+'的小心願 · '+countWishes()+'/3'
 panel.append(title)
 function row(label,fn){
  const b=document.createElement('button');b.textContent=label
  b.onclick=()=>{panel.close();fn?.()};panel.append(b)
 }
 tasks().forEach(([key,label],i)=>row((bits[idx*4+i]?'✓  ':'○  ')+label+'  ›',()=>{change(i);hint.textContent=label}))
 if(countWishes()===3)row(crowned()?'👑 摘下皇冠':'👑 戴上皇冠',()=>{setBit(idx*4+3,!crowned());dress();ui()})
 else panel.append('完成三個心願，獲得專屬皇冠')
 row('回到小屋')
 panel.showModal()
}
function recordWish(name){
 const i=tasks().findIndex(([key])=>key===name)
 if(i<0||bits[idx*4+i])return
 setBit(idx*4+i,true)
 const won=countWishes()===3
 if(won){setBit(idx*4+3,true);dress()}
 updateWish()
 const toast=$('prize')
 toast.textContent=won?'👑 '+names[idx]+' 獲得專屬皇冠！':'心願達成！ '+countWishes()+' / 3'
 toast.hidden=false;clearTimeout(prizeTimer);prizeTimer=setTimeout(()=>toast.hidden=true,2400)
}
function showCrown(){
 const head=joints.Head
 if(!head)return
 let group=head.getObjectByName('WishCrown')
 if(group)group.visible=crowned()
 if(!crowned()||group)return
 group=new T.Group();group.name='WishCrown';head.add(group)
 group.position.set(0,1.54,idx===1?.43:.23)
 const gold=new T.MeshStandardMaterial({color:0xffbf39,metalness:.24,roughness:.32})
 group.add(new T.Mesh(new T.CylinderGeometry(.314,.277,.15,24),gold))
 for(let n=0;n<6;n++){
  const a=n*Math.PI/3,x=.263*Math.sin(a),z=.263*Math.cos(a)
  const spike=new T.Mesh(new T.ConeGeometry(.135,.24,5),gold)
  spike.position.set(x,.16,z);group.add(spike)
  shape(0xfff0a1,x,.28,z,.04,.04,.04,-1,group)
 }
 shape([0x9156e9,0xff527c,0x17c094,0x2384ef][idx],0,.036,.312,.084,.098,.052,-1,group)
}

let hopX=0,sequence,cursor,demoTime,flashIndex,flashTime
function setupMemory(){
 hopX=0
 for(let i=0;i<3;i++){
  const pad=unit((i-1)*1.24,-.94,1)
  shape([0xda5976,0x238d86,0x7460c6][i],0,0,0,.516,.516,.16,-1,pad)
  shape(0xfff7de,0,-.117,.155,.22,.16,.056,-1,pad)
  for(let j=-1;j<=1;j++)shape(0xfff7de,j*.187,.21-.073*Math.abs(j),.151,.072,.095,.05,-1,pad)
  targets.push(pad)
 }
 buttons('tools',['再看一次'],()=>demo(false),()=>false)
 demo(true)
}
function demo(fresh,wrong=false){
 if(fresh){
  sequence=[Math.floor(draw()*3)]
  while(sequence.length<score+2)sequence.push((sequence[sequence.length-1]+1+Math.floor(draw()*2))%3)
 }
 cursor=0;flashTime=0;demoTime=elapsed+.68
 hint.textContent=wrong?'差一點！再看一次':'第 '+(score+1)+' 關 · 先看腳印'
}
function tapMemory(i){
 if(demoTime!==null||rewarded)return
 if(sequence[cursor]!==i)return demo(false,true)
 flashIndex=i;flashTime=elapsed+.27
 if(++cursor===sequence.length){point();if(!rewarded)demo(true)}
 else hint.textContent='換你點 '+cursor+' / '+sequence.length
}
function tickMemory(dt){
 let lit=elapsed<flashTime?flashIndex:-1
 if(demoTime!==null){
  const t=(elapsed-demoTime)/.85
  if(t>=sequence.length){demoTime=null;hint.textContent='換你點 0 / '+sequence.length}
  else if(t>=0&&t%1<.73)lit=sequence[Math.floor(t)]
 }
 targets.forEach((o,i)=>{
  o.scale.setScalar(lit===i?1.17:1)
  o.children[0].material.emissive.setHex(lit===i?0xffab27:0)
 })
 root.scale.setScalar(.63)
 const dest=lit<0?0:(lit-1)*1.13
 hopX+=(dest-hopX)*(1-Math.exp(-13*dt))
 const lift=Math.min(1,Math.abs(dest-hopX))
 root.position.set(hopX,-.15+.26*Math.sin(Math.PI*lift)+(lit>=0?.08:0),0)
}
// Life journal. Four personal growth records, one household and one local calendar.
const dayKey=()=>{const d=new Date();return d.getFullYear()*10000+(d.getMonth()+1)*100+d.getDate()}
const freshLife=()=>({pets:ids.map(()=>({xp:0,bond:0})),owned:0,placed:0,finds:0,day:0,done:0,paid:false,stars:0})
let life=freshLife()
try{
 const old=JSON.parse(native?.journal?native.journal():localStorage.getItem('petLife1'))
 if(old?.pets?.length===4)life=old
}catch{}
const wallet=()=>native?.balance?native.balance():life.stars
function commitLife(delta=0){
 if(native?.writeJournal){
  if(native.writeJournal(JSON.stringify(life),delta))return true
  life=JSON.parse(native.journal()||'null')||freshLife()
  return false
 }
 life.stars+=delta
 try{localStorage.setItem('petLife1',JSON.stringify(life))}catch{}
 return true
}
const journal=$('journal'),book=$('book'),field=$('field')
let zone=-1,lastCare='',lastTime=-10000
const companion=()=>life.pets[idx]
const level=()=>companion().xp>=45?2:companion().xp>=12?1:0
const ages=['幼年','少年','長大了']
const places=['松果森林','晴空公園','貝殼海灘']

const jobs=[['favorite','餵一次最愛的食物',1],['rinse','抹泡泡再沖水',2],['love','摸摸頭',0],['wear','換一件穿搭',4],['jump','陪牠跳跳',0],['walk','一起散步',0]]
function today(){
 const key=dayKey()
 if(life.day<key){life.day=key;life.routes=0;life.done=0;life.paid=false;commitLife()}
 return [jobs[life.day%3],jobs[3+Math.floor(life.day/3)%3],['trip','完成一次戶外尋寶',-1]]
}
function lifeLabel(){
 journal.hidden=portrait||page!=='home'||zone>=0
 journal.textContent=(life.done===7&&!life.paid?'🎁 ':'📖 ')+'生活'
}
function notice(msg){
 const t=$('prize')
 t.textContent=msg;t.hidden=false;clearTimeout(prizeTimer)
 prizeTimer=setTimeout(()=>t.hidden=true,2300)
}
function care(name){
 if(portrait||page!=='home'||!model)return
 if(!['favorite','fed','rinse','love','laugh','jump','wave','walk','run','wear','trip','sleep'].includes(name))return
 const now=performance.now(),pet=companion(),before=level(),bond=pet.bond
 if(name!=='trip'&&lastCare===idx+name&&now-lastTime<2400)return
 lastCare=idx+name;lastTime=now
 const job=today().findIndex(j=>j[0]===name)
 const fresh=job>=0&&!(life.done&(1<<job))
 if(fresh)life.done|=1<<job
 pet.xp=Math.min(45,pet.xp+(name==='trip'?5:name==='favorite'||name==='rinse'?3:1))
 pet.bond=Math.min(30,pet.bond+(['love','favorite','trip'].includes(name)?2:1))
 commitLife(!native&&name==='favorite'?1:0);lifeLabel()
 if(level()>before)notice(names[idx]+' · '+ages[level()]+'！')
 else if(bond<5&&pet.bond>=5)notice('解鎖晴空公園與撒嬌！')
 else if(bond<15&&pet.bond>=15)notice('解鎖貝殼海灘！')
 else if(fresh)notice(life.done===7?'今日完成！點生活領星星':'今日任務完成一項 ✓')
}
function tab(title){
 book.replaceChildren()
 const h=document.createElement('h3');h.textContent=title;book.append(h)
 if(!book.open)book.showModal()
 book.scrollTop=0
}
function line(label,fn,style=''){
 const el=document.createElement(fn?'button':'div')
 el.textContent=label;el.className=style
 if(fn)el.onclick=()=>{if(el.isConnected&&book.open)fn()}
 book.append(el);return el
}
function bar(label,n,max){
 line(label+'　'+n+' / '+max)
 const p=document.createElement('progress');p.value=n;p.max=max;book.append(p)
}
function journalHome(){
 if(!model)return
 const list=today(),pet=companion()
 tab(names[idx]+' · '+ages[level()]+'　⭐ '+wallet())
 bar('🌱 成長',pet.xp,level()?45:12)
 bar('💕 親密度',pet.bond,30)
 if(pet.bond>=5)line('💕 撒嬌',()=>{book.close();change(0);play('love','💞');changeZoom(true)})
 else line('親密度 5 解鎖撒嬌和公園快旅','', 'note')
 line('🪑 布置客廳',shop,'pair')
 line('🧭 戶外探索',itinerary,'pair')
 line('今天一起做 · 每日午夜更新',null,'caption')
 list.forEach(([name,label,r],i)=>line((life.done&(1<<i)?'✓  ':'○  ')+label+'  ›',()=>{
  if(r<0)return itinerary()
  book.close();change(r);hint.textContent=label
 }))
 if(life.done===7&&!life.paid)line('🎁 領取 5 顆星',()=>{
  today()
  if(life.done===7&&!life.paid){life.paid=true;commitLife(5)}
  journalHome()
 },'primary')
 else line(life.paid?'✓ 今日獎勵已領取':'完成三項可領 ⭐ 5',null,'note')
 line('回小屋',()=>book.close(),'primary')
}
const furniture=[['🌸 花瓣地毯',2],['💡 蜂蜜立燈',3],['🪴 開花盆栽',4],['🛋️ 海洋沙發',5],['🕰️ 小熊掛鐘',6]]
function shop(){
 tab('布置客廳　⭐ '+wallet())
 line('買一次，四隻寵物共用。',null,'note')
 furniture.forEach(([name,cost],i)=>{
  const bit=1<<i,owned=life.owned&bit
  line(name+'　'+(owned?(life.placed&bit?'✓ 收起':'擺放'):'⭐ '+cost),()=>{
   if(!owned&&wallet()<cost){shop();line('再存 '+(cost-wallet())+' 顆星就能買了');return}
   life.owned|=bit;life.placed^=bit
   if(!commitLife(owned?0:-cost))return shop()
   book.close();change(0);notice(name+(life.placed&bit?' 已擺放':' 已收起'))
  })
 })
 line('回生活手帳',journalHome,'primary')
}
function decorate(){
 const bits=life.placed
 if(bits&1)for(let k=0;k<10;k++){
  const a=k*Math.PI/5
  shape(k%2?0xffc9af:0xf58f98,1.49*Math.cos(a),.022,1.16*Math.sin(a),.52,.018,.36,-1).rotation.y=-a
 }
 if(bits&2){
  shape(0x986035,-1.46,1.21,-2.55,.075,2.57,.075)
  shape(0xffbe46,-1.46,2.48,-2.55,.79,.58,.68,.12)
  shape(0xffeac4,-1.46,2.2,-2.55,.205,.18,.2,-1).material.emissive.setHex(0xf88b14)
 }
 if(bits&4)for(let j=-1;j<=1;j++){
  const x=1.52+j*.26,y=1.79-Math.abs(j)*.29
  shape(leaf,x,y-.39,-1.6,.035,.8,.035)
  for(let k=0;k<5;k++)shape(0xff728c,x+.14*Math.cos(k*1.257),y+.14*Math.sin(k*1.257),-1.57,.105,.11,.07,-1)
  shape(gold(),x,y,-1.5,.1,.1,.08,-1)
 }
 if(bits&16){
  for(const s of [-1,1])shape(oak,.32*s,3.88,-3.26,.19,.19,.09,-1)
  shape(oak,0,3.56,-3.27,.5,.5,.09,-1)
  shape(white,0,3.56,-3.18,.41,.41,.05,-1)
  shape(oak,0,3.68,-3.11,.04,.28,.03);shape(oak,.09,3.56,-3.11,.21,.04,.03)
 }
}
function itinerary(){
 tab('戶外探索 · 親密度 '+companion().bond)
 line('三地相連，徒步都可到達。親密度解鎖快速入口。',null,'note')
 places.forEach((place,i)=>{
  const need=[0,5,15][i],locked=companion().bond<need
  line((life.finds&(1<<i)?'🏅 ':'')+place+(locked?' 🔒 親密度 '+need:'  ›'),()=>{
   if(locked)return
   book.close();zone=i;change(0)
  }).disabled=locked
 })
 line('回生活手帳',journalHome,'primary')
}
// World-space X runs west to east. Move the landscape around the pet to keep its shadow map sharp.
const chase=new T.PerspectiveCamera(52,1,.1,100)
const walking=new Set()
let land,player,objects,solids,stick,dragView,radar,interact,sprint,goalMarker,compass,carried,leader,activeArea
const areas=['松果森林','晴空公園','貝殼海灘']
const areaAt=x=>x< -12?0:x<12?1:2
const center=i=>(i-1)*24
const clamp=T.MathUtils.clamp
// Shared tile, generated once. Two spatial scales break up repeats on long stretches.
let surfaceNoise
const trailClock={value:0}
function noiseMap(){
 if(surfaceNoise)return surfaceNoise
 let seed=23
 const size=128,bytes=new Uint8Array(size*size)
 for(let i=0;i<bytes.length;i++){seed=seed*16807%2147483647;bytes[i]=seed%256}
 const tex=new T.DataTexture(bytes,size,size,T.RedFormat)
 tex.wrapS=tex.wrapT=T.RepeatWrapping
 tex.minFilter=T.LinearMipmapLinearFilter;tex.magFilter=T.LinearFilter
 tex.generateMipmaps=true;tex.needsUpdate=true
 return surfaceNoise=tex
}
function biomeShader(shader){
 shader.uniforms.terrain={value:noiseMap()}
 shader.uniforms.trailTime=trailClock
 shader.vertexShader='varying vec3 localPos;\n'+shader.vertexShader.replace('#include <begin_vertex>',`
  #include <begin_vertex>
  localPos=(instanceMatrix*vec4(position,1.)).xyz;
 `)
 shader.fragmentShader='uniform sampler2D terrain; uniform float trailTime; varying vec3 localPos;\n'+shader.fragmentShader.replace('#include <color_fragment>',`
  #include <color_fragment>
  vec2 uv=localPos.xz+localPos.y*vec2(.35,.5);
  float coarse=texture2D(terrain,uv*.0036).r;
  float grain=texture2D(terrain,uv*.071).r;
  float fine=texture2D(terrain,uv*.36).r;
  vec3 patina=vec3(.99,.98,.94)+vec3(.31,.25,.17)*(coarse-.5)+.26*(grain-.5)+.21*(fine-.5);
  if(localPos.y<-.045){
   float ripple=sin(uv.y*4.+trailTime*1.5+sin(uv.x*1.72+trailTime)+2.*grain);
   diffuseColor.rgb=mix(vec3(.016,.32,.49),vec3(.06,.7,.66),smoothstep(-31.,-17.,uv.y));
   diffuseColor.rgb+=.24*smoothstep(.85,1.,ripple)*coarse;
  }else{
   diffuseColor.rgb*=patina;
   if(localPos.y<.05&&localPos.x<12.){
    float shade=smoothstep(.11,.53,coarse+.12*grain);
    diffuseColor.rgb*=mix(vec3(.65,.77,.82),vec3(1.04,1.02,1.),shade);
   }
  }
 `)
}
function addWildGrass(rnd){
 const geo=new T.PlaneGeometry(.09,.42,1,2)
 const mat=new T.MeshLambertMaterial({side:T.DoubleSide})
 mat.onBeforeCompile=shader=>{
  shader.uniforms.trailTime=trailClock
  shader.vertexShader='uniform float trailTime;\n'+shader.vertexShader.replace('#include <begin_vertex>',`
   #include <begin_vertex>
   transformed.x*=1.-.89*uv.y;
   transformed.x+=uv.y*uv.y*(.105+.066*sin(trailTime*1.77+instanceMatrix[3].x*2.+instanceMatrix[3].z));
  `)
 }
 const blades=new T.InstancedMesh(geo,mat,2400),tmp=new T.Object3D()
 let n=0
 for(let c=0;c<400;c++){
  const x=rnd()*47-35,z=rnd()*30-15
  if(Math.abs(z-1)<1.76)continue
  for(let j=0;j<6;j++){
   const k=.38+rnd()*.61
   tmp.position.set(x+.27*rnd(),k*.18,z+.26*rnd())
   tmp.scale.set(1,k,1);tmp.rotation.y=rnd()*6.28;tmp.updateMatrix()
   blades.setMatrixAt(n,tmp.matrix);blades.setColorAt(n++,new T.Color([0x749a42,0x619044,0xadc452,0x92ad4c][j%4]))
  }
 }
 blades.count=n;land.add(blades)
}


function outdoor(){
 home.children.forEach(c=>c.visible=c===shadow)
 scene.background=new T.Color(0x92d8f6)
 scene.fog=new T.Fog(0xc6e8ef,18,48)
 land=new T.Group();home.add(land)
 player={x:center(zone),z:7,yaw:0,facing:Math.PI,speed:0,steps:0,run:false,goal:null}
 activeArea=zone;solids=[];objects=[];carried=null;dragView=null;walking.clear()
 const groups=[[],[],[]]
 function block(type,c,x,y,z,w,h,d,a=0){
  const o=new T.Object3D()
  o.position.set(x,y,z);o.scale.set(w,h,d);o.rotation.y=a;o.updateMatrix()
  groups[type].push([o.matrix,c])
 }
 const ball=(...a)=>block(1,...a),box=(...a)=>block(0,...a)
 let seed=9241
 const rnd=()=>((seed=seed*16807%2147483647)/2147483647)
 function tree(x,z,kind,k){
  solids.push({x,z,r:.74})
  box(0x946044,x,k*1.4,z,.5*k,k*2.8,.53*k,.38)
  if(kind===0){
   for(let n=0;n<3;n++)block(2,[0x256951,0x39875c,0x67ab66][n],x,k*(2.3+n*1.18),z,k*(1.9-.32*n),k*2.85,k*(1.9-.32*n))
  }else if(kind===1){
   for(let n=-1;n<=1;n++)ball(n?0xee8e9b:0xffb5af,x+n*k,k*(n?3:3.9),z+n*.42,1.72*k,1.42*k,1.6*k)
  }else{
   for(let n=0;n<7;n++)ball(n%2?0x419559:0x67ac55,x+1.1*Math.cos(n),2.88*k,z+1.1*Math.sin(n),1.68,.34,.58,-n)
   for(let n=0;n<3;n++)ball(0x955738,x+.4*Math.cos(n*2),2.49*k,z+.4*Math.sin(n*2),.29,.33,.29)
  }
  ball(0x61815b,x,.008,z,1.4*k,.023,1.07*k)
  if(kind!==2)for(let j=0;j<8;j++){
   const a=j*2.4
   const size=k*(.65+.23*Math.sin(a))
   ball(kind?(j%2?0xffbdc1:0xf38d98):(j%2?0x497f48:0x357047),x+1.04*k*Math.sin(a),k*(2.44+.52*Math.sin(a*2)),z+1.04*k*Math.cos(a),size,size*.83,size)
  }
 }
 for(let i=0;i<3;i++){
  const x=center(i)
  box([0x83bb68,0xa5ce74,0xf2d698][i],x,-.25,0,24,.48,36)
  box(0xe8bf83,x,.001,1,24,.015,3.2)
  for(let j=0;j<5;j++){
   const dx=x-9+j*4.5
   if(i<2){
    ball(i?0x81ad72:0x488364,dx,1.2,-22,6,4+rnd()*4,6)
    tree(dx,-16,i,.8+rnd()*.63)
   }
   tree(dx,16,i,.79+rnd()*.42)
  }
  for(let side of [-1,1]){
   tree(x+9*side,8,i,.9);tree(x+side*9,-9,i,1.05)
   tree(x+side*3,12,i,.75)
  }
  for(let j=0;j<145;j++){
   const a=x+24*rnd()-12,z=34*rnd()-17
   if(Math.abs(z-1)<1.7)continue
   const size=.06+.13*rnd()
   ball(i===2?0xe1af79:j%3===0?0xffed9c:j%5===0?0xfffaf1:0x69a355,a,.038,z,size,size*.65,size)
  }
  for(let j=0;j<22;j++)ball(0xf5d39b,x+rnd()*24-12,.014,.14+1.9*rnd(),.22,.008,.16)
 }
 box(0x42bbc7,0,-.21,0,156,.26,145)
 for(let j=0;j<60;j++)ball(0xbaf4ea,12+40*rnd(),-.064,-18-rnd()*18,1.5,.04,.14)
 for(let k=0;k<18;k++)ball(0xfff9ed,36.06,.01,k*2-17,.31,.025,1.35)
 for(let k=-4;k<=4;k++){
  ball(0xf6fbff,k*9,6+rnd()*4,-26,4,.97,2)
  ball(0xf6fbff,k*9+1,7,-26,2,1.21,2)
 }
 for(const x of [-12,12]){
  for(const z of [-1,3]){
   box(oak,x,2,z,.34,4,.34);solids.push({x,z,r:.47})
   ball(gold(),x,4.28,z,.36,.4,.36)
  }
  box(0xd36143,x,3.98,1,.6,.36,5.5)
 }
 for(const x of [-27,-3,21]){
  box(0x995735,x,.3,5,3,.48,.45)
  for(let j=0;j<8;j++)box(j%2?0x874b29:0x965531,x,.3+.22*Math.cos(.785*j),5+.22*Math.sin(.785*j),3.04,.15,.15)
  for(const d of [-1,1]){
   ball(0xe5b77d,x+1.53*d,.3,5,.025,.252,.25)
   ball(0xbf8f56,x+1.56*d,.3,5,.02,.165,.16)
  }
  solids.push({x,z:5,r:.53,log:true})
 }
 // Park benches, flower beds, mushroom caps, beach parasols and striped picnic blankets.
 for(const x of [-8,8]){
  for(let j=0;j<3;j++)box(0xb9794b,x,.63,-12+j*.29,3,.13,.26)
  for(let j=0;j<2;j++)box(0xc88d5b,x,1+j*.35,-12,3,.27,.13)
  for(const d of [-1,1])box(0x324842,x+d,.5,-11.8,.18,1.3,.28)
  solids.push({x,z:-11.7,r:.66,log:true})
 }
 for(let i=0;i<38;i++){
  const x=rnd()*20-10,z=rnd()*-5-7
  box(0x297952,x,.26,z,.04,.55,.04)
  for(let j=0;j<4;j++)ball(i%2?0xff7c91:0xfff1da,x+.11*Math.cos(j*1.57),.55,z+.11*Math.sin(j*1.57),.115,.075,.115)
  ball(0xffb92a,x,.61,z,.09,.08,.09)
 }
 for(const x of [18,29]){
  box(oak,x,1.4,-12,.11,2.82,.11)
  for(let j=0;j<8;j++)ball(j%2?0xff7254:0xfff7dc,x+.89*Math.cos(j*.785),2.69,-12+.89*Math.sin(j*.785),1.04,.28,.58,-j*.785)
  for(let k=0;k<8;k++)box(k%2?0xf6ffff:0x49acc6,x,.04,-11+k*.28,2.4,.04,.28)
 }
 for(let k=0;k<16;k++){
  const x=rnd()*14-31,z=rnd()*-3-11
  ball(k%2?0x7c9583:0x9eaa97,x,.07,z,.38+rnd()*.6,.15+rnd()*.64,.58)
 }
 const geo=[new T.BoxGeometry(),new T.SphereGeometry(1,9,6),new T.ConeGeometry(1,1,9)]
 groups.forEach((list,i)=>{
  const m=new T.InstancedMesh(geo[i],new T.MeshStandardMaterial({roughness:.94}),list.length)
  list.forEach(([matrix,c],k)=>{m.setMatrixAt(k,matrix);m.setColorAt(k,new T.Color(c))})
  // Dither away intervening foliage when the chase camera passes behind a tree.
  m.material.onBeforeCompile=shader=>{
   biomeShader(shader)
   shader.fragmentShader=shader.fragmentShader.replace('#include <clipping_planes_fragment>',`
    #include <clipping_planes_fragment>
    if(vViewPosition.z<5.4 && vViewPosition.y<1.9 && fract(dot(floor(gl_FragCoord.xy),vec2(.25,.5)))<.74)discard;
   `)
  }
  m.receiveShadow=true;land.add(m)
 })
 addWildGrass(rnd)
 function prop(type,i,x,z,label){
  const g=new T.Group();land.add(g);g.position.set(x,0,z)
  if(type==='chest'&&life.chest||type==='bird'&&((life.rescue||0)&1<<i))g.visible=false
  const orb=(color,a,b,c,w,h,d)=>shape(color,a,b,c,w,h,d,-1,g)
  const plank=(color,a,b,c,w,h,d)=>shape(color,a,b,c,w,h,d,.06,g)
  if(type==='fruit'){
   if(!i){
    orb(0xffedc6,0,.38,0,.28,.46,.28);orb(0xd7442a,0,.81,0,.72,.42,.72)
    for(let k=0;k<5;k++)orb(white,.48*Math.cos(1.257*k),1.08,.48*Math.sin(1.257*k),.095,.07,.095)
   }else if(i===1){
    orb(0x429956,0,.55,0,.07,.59,.07)
    for(let k=0;k<8;k++)orb(0xffbc17,.43*Math.cos(.785*k),1.22+.43*Math.sin(.785*k),0,.22,.22,.12)
    orb(0x753b20,0,1.22,.055,.35,.35,.14)
   }else{
    for(let n=-2;n<=2;n++)orb(n%2?0xff8b7c:0xffc69b,n*.227,.47,0,.19,.58,.32).rotation.z=-n*.27
    orb(white,0,.25,.24,.23,.23,.23)
   }
  }else if(type==='bird'){
   orb(0xffbb36,0,.67,0,.5,.5,.46)
   for(const side of [-1,1]){
    orb(0x322420,.185*side,.78,.418,.064,.088,.05)
    orb(0xff9425,.49*side,.61,0,.18,.26,.27)
   }
   orb(0xf36b25,0,.61,.49,.16,.076,.145)
  }else if(type==='nest'){
   orb(oak,0,.22,0,1,.34,.98)
   for(let n=0;n<8;n++)orb(0xc98d4b,.76*Math.cos(n*.785),.46,.76*Math.sin(n*.785),.31,.24,.31)
   for(let s of [-1,1])orb(white,s*.22,.59,0,.21,.29,.2)
  }else{
   plank(0x9d512e,0,.56,0,1.52,1.1,1)
   for(let s of [-1,1])plank(gold(),s*.54,.58,0,.16,1.18,1.08)
   plank(gold(),0,.72,.53,.36,.36,.1)
  }
  objects.push({type,i,x,z,label,g,done:false})
 }
 for(let i=0;i<3;i++){
  const x=center(i)
  for(let [dx,z] of [[0,2],[-5,-3],[5,-7]])prop('fruit',i,x+dx,z,['採蘑菇','摘向日葵','撿貝殼'][i])
  prop('bird',i,x+5,6,'救小鳥')
  prop('nest',i,x-6,9,'送回鳥巢')
 }
 prop('chest',1,0,-12,'開寶箱')
 goalMarker=new T.Mesh(new T.ConeGeometry(.26,.48,6),new T.MeshBasicMaterial({color:0xffe340}))
 goalMarker.rotation.z=Math.PI;land.add(goalMarker)
}
function leaveField(){
 if(mission)trailMode(false)
 mission=null;celebration=null
 land.traverse(o=>{if(o.isInstancedMesh)o.dispose()})
 zone=-1;field.replaceChildren();field.className='';scene.fog=null
 walking.clear();player=null;dragView=null;objects=[];land=null;carried=null
 change(0)
}
function setupTrail(){
 field.className='exploring'
 field.innerHTML='<canvas id="map" width="216" height="108"></canvas><button id="guide"></button><div id="pad"><span></span></div><button id="jump">跳躍</button><button id="boost">快跑</button>'
 radar=$('map').getContext('2d');compass=$('guide');sprint=$('boost')
 const pad=$('pad'),thumb=pad.firstChild
 stick={x:0,z:0}
 function move(e){
  const r=pad.getBoundingClientRect(),x=e.clientX-r.left-r.width/2,z=e.clientY-r.top-r.height/2
  const l=Math.max(32,Math.hypot(x,z))
  stick.x=x/l;stick.z=z/l;player.goal=null
  thumb.style.transform='translate('+stick.x*32+'px,'+stick.z*32+'px)'
 }
 pad.onpointerdown=e=>{pad.setPointerCapture(e.pointerId);move(e)}
 pad.onpointermove=e=>{if(pad.hasPointerCapture(e.pointerId))move(e)}
 pad.onlostpointercapture=()=>{stick.x=stick.z=0;thumb.style.transform=''}
 $('jump').onclick=leap
 sprint.onclick=()=>{player.run=!player.run;sprint.textContent=player.run?'慢走':'快跑';sprint.classList.toggle('active',player.run)}
 compass.onclick=()=>{if(leader)player.goal={x:leader.x,z:leader.z,stop:1.85}}
 $('map').onclick=e=>{
  const r=e.target.getBoundingClientRect()
  player.goal={x:(e.clientX-r.left)/r.width*72-36,z:(e.clientY-r.top)/r.height*36-18}
 }
 buttons('rooms',['回小屋','冒險簿','互動'],k=>k===0?leaveField():k===1?adventure():collect(),()=>false)
 interact=$('rooms').lastChild
}
function leap(){
 if(player&&(action!=='jump'||performance.now()-start>760)){action='jump';start=performance.now()}
}
const routeNames=['螢光森林','種一座花園','海龜回大海']
const trails=[
 [[-24,2,'找螢火蟲'],[-19,-3,'追光點'],[-26,-7,'放飛']],
 [[0,2,'播種'],[5,-1,'取水'],[0,2,'澆水']],
 [[24,2,'救海龜'],[29,-3,'清除漁網'],[33,-7,'放生']]
]
let mission=null,celebration=null
function trailMode(on){
 for(const o of objects){
  if(on){o.wasVisible=o.g.visible;o.g.visible=false}
  else o.g.visible=o.wasVisible
 }
 const dusk=on&&mission.i===0
 scene.background.setHex(dusk?0x344668:0x92d8f6)
 scene.fog.color.setHex(dusk?0x485079:0xc6e8ef)
 sky.color.setHex(dusk?0x8eaff9:0xfffaff)
 sun.color.setHex(dusk?0xffc473:0xffedda)
}

function stopMission(){
 if(!mission)return
 trailMode(false);land.remove(mission.group);dispose(mission.group);mission=null;player.goal=null
}
function missionMenu(){
 today()
 line('每日探險 · 每條路線首次 ⭐ 3',null,'caption')
 if(mission)line('結束這趟任務',()=>{stopMission();book.close()})
 else if(carried)line('先送小鳥回家，再接任務。',null,'note')
 else routeNames.forEach((name,i)=>line(((life.routes||0)&1<<i?'✓ ':'')+areas[i]+' · '+name,()=>{
  book.close();launch(i)
 }))
}
function launch(i){
 if(celebration){land.remove(celebration);dispose(celebration);celebration=null}
 // Fast travel only to unlocked areas. Other routes remain reachable on foot.
 if(companion().bond>=[0,5,15][i]){
  player.x=center(i);player.z=7;player.yaw=0;player.facing=Math.PI
 }
 player.goal=null
 const group=new T.Group(),pet=new T.Group(),site=new T.Group()
 group.add(pet,site);land.add(group)
 mission={i,k:0,group,pet,site,x:0,z:0}
 trailMode(true)
 const orb=(p,c,x,y,z,w,h,d)=>shape(c,x,y,z,w,h,d,-1,p)
 if(i===0){
  for(let n=0;n<7;n++){
   const fire=orb(pet,0xffed55,0,0,0,.105,.12,.105)
   fire.material.emissive.setHex(0xffd531)
   const halo=orb(fire,0xffe643,0,0,0,2.45,2.45,2.45);halo.material.emissive.setHex(0xffd550)
   halo.material.transparent=true;halo.material.opacity=.18;halo.material.depthWrite=false
  }
 }else if(i===1){
  site.position.set(0,0,2);orb(site,0x865639,0,.065,0,.9,.14,.71)
  for(let j=-1;j<=1;j++){
   const bloom=new T.Group();site.add(bloom);bloom.position.set(j*.46,.13,Math.abs(j)*.24)
   orb(bloom,0x377d46,0,.42,0,.046,.58,.046)
   for(let n=0;n<6;n++)orb(bloom,j===0?0xfe928b:0xffdc66,.22*Math.cos(n*1.047),1+.22*Math.sin(n*1.047),0,.145,.137,.123)
   orb(bloom,0x99561d,0,1,.077,.155,.155,.11)
   bloom.scale.setScalar(.18)
  }
  pet.position.set(5,0,-1)
  orb(pet,0x68add5,0,.11,0,1.28,.17,.96)
  for(let n=0;n<8;n++)orb(pet,0xb6ab91,1.24*Math.cos(n*.785),.16,.87*Math.sin(n*.785),.27,.21,.28)
 }else{
  orb(pet,0x337c59,0,.37,0,.57,.33,.7)
  orb(pet,0x8daa52,0,.48,0,.43,.265,.53)
  orb(pet,0x9db953,0,.37,.71,.26,.25,.29)
  for(const side of [-1,1]){
   orb(pet,0x18261b,.173*side,.43,.885,.048,.06,.05)
   for(const f of [-1,1])orb(pet,0x719944,side*.5,.19,f*.36,.31,.105,.17)
  }
  site.position.set(29,0,-3)
  for(let n=-3;n<=3;n++)for(let k=0;k<2;k++)shape(0x486a78,k?0:n*.23,.08+k*.03,k?n*.23:0,k?1.58:.042,.04,k?.042:1.58,0,site)
 }
 setWaypoint()
 notice(routeNames[i]+' · 點右上角帶路')
}
function setWaypoint(){
 const m=mission
 ;[m.x,m.z,m.label]=trails[m.i][m.k]
 if(m.k===0)m.pet.position.set(m.i===1?5:m.x,0,m.i===1?-1:m.z)
}
function finishStep(){
 const m=mission
 if(distance(m)>2.25)return notice('再靠近目標一點')
 player.goal=null;action='love';start=performance.now()
 if(++m.k<3){
  if(m.i===2&&m.k===2)m.site.visible=false
  if(m.i===1&&m.k===2)m.pet.visible=false
  setWaypoint();return notice('下一步 · '+m.label)
 }
 const flag=1<<m.i
 today()
 const bonus=!((life.routes||0)&flag)
 life.routes=(life.routes||0)|flag
 if(bonus){commitLife(3);care('trip')}
 if(m.i===1)m.site.children.slice(1).forEach((x,k)=>x.scale.setScalar(k===1?1.5:1))
 trailMode(false);celebration=m.group;celebration.userData={start:elapsed,i:m.i}
 mission=null
 notice(routeNames[m.i]+'完成！'+(bonus?' ⭐ +3':' 今日已領獎'))
}
function animateRoute(dt,t){
 const m=mission
 if(m?.i===0){
  m.pet.position.set(m.x,0,m.z)
  m.pet.children.forEach((o,n)=>o.position.set(1.27*Math.sin(t*.84+3*n),1.74+.56*Math.sin(t*1.61+n),.88*Math.cos(t+n)))
 }
 if(m?.i===2&&m.k>0){
  const pt=m.pet.position
  pt.x+=(player.x-1.54*Math.sin(player.facing)-pt.x)*Math.min(1,dt*4)
  pt.z+=(player.z-1.54*Math.cos(player.facing)-pt.z)*Math.min(1,dt*4)
  pt.y=.034*Math.sin(13*t);m.pet.rotation.y=player.facing
 }
 if(celebration){
  const {start,i}=celebration.userData,u=elapsed-start,pet=celebration.children[0]
  if(i===0)pet.position.y=u*1.6
  if(i===2){pet.rotation.y=Math.PI/2;pet.position.x+=dt*2;pet.position.y=.055*Math.sin(8*t)}
  if(i!==1&&u>6){land.remove(celebration);dispose(celebration);celebration=null}
 }
}


function adventure(){
 tab('冒險簿　⭐ '+wallet())
 missionMenu()
 areas.forEach((name,i)=>line(name+'　'+(life.finds&1<<i?'🏅':objects.filter(o=>o.i===i&&o.type==='fruit'&&o.done).length+'/3')+((life.rescue||0)&1<<i?'　🐥 ✓':'')))
 line('每區採集三件得 2 星，首次再加 2 星。救小鳥送回橘色鳥巢，每區首次得 3 星。三地集章後去公園北方開寶箱。',null,'note')
 line('左下搖桿移動，滑動轉向。點上方目標帶路，遇木頭可跳過。點寵物摸摸牠。',null,'note')
 line('面向北方',()=>{player.yaw=0;book.close()})
 line('繼續探索',()=>book.close(),'primary')
}
function available(o){
 if(o.done)return false
 if(o.type==='nest')return carried?.i===o.i
 if(o.type==='bird')return !carried&&!((life.rescue||0)&1<<o.i)
 if(o.type==='chest')return !life.chest&&life.finds===7
 return true
}
const distance=o=>Math.hypot(o.x-player.x,o.z-player.z)
function collect(){
 if(mission)return finishStep()
 const o=objects.filter(available).sort((a,b)=>distance(a)-distance(b))[0]
 if(!o||distance(o)>2.25){
  const chest=objects.find(x=>x.type==='chest')
  return notice(!life.chest&&distance(chest)<2.25?'集齊三地獎章再來開箱！':'再靠近一點！')
 }
 let delta=0,msg=''
 o.done=true
 if(o.type==='fruit'){
  o.g.visible=false
  const n=objects.filter(q=>q.type==='fruit'&&q.i===o.i&&q.done).length
  msg=o.label+' '+n+'/3'
  if(n===3){
   delta=life.finds&1<<o.i?2:4;life.finds|=1<<o.i
   msg=areas[o.i]+'完成';care('trip')
  }
 }else if(o.type==='bird'){
  carried=o;msg='小鳥跟上了！送牠回巢'
 }else if(o.type==='nest'){
  carried.g.position.set(o.x,.56,o.z);carried=null
  life.rescue=(life.rescue||0)|1<<o.i;delta=3;msg='小鳥回家了！'
 }else{
  life.chest=true;delta=5;msg='三地探險家！';o.g.visible=false
 }
 if(delta)commitLife(delta)
 action='wave';start=performance.now();player.goal=null
 notice(msg+(delta?' ⭐ +'+delta:''))
}
function trailPointer(e,phase){
 if(phase===0){stage.setPointerCapture(e.pointerId);dragView={x:e.clientX,y:e.clientY,a:player.yaw}}
 if(!dragView)return
 const dx=e.clientX-dragView.x
 if(phase===1)player.yaw=dragView.a-dx*.009
 if(phase===2){
  if(Math.hypot(dx,e.clientY-dragView.y)<10){
   const r=stage.getBoundingClientRect(),p=new T.Vector3()
   ray.setFromCamera({x:2*(e.clientX-r.left)/r.width-1,y:1-2*(e.clientY-r.top)/r.height},chase)
   const surfaces=[]
   root.traverseVisible(o=>{if(o.isMesh&&/^(FurFace|FurBody|FurPinna|Coat|FurPaw|FurTail)/.test(o.name))surfaces.push(o)})
   if(ray.intersectObjects(surfaces,false).length){
    player.goal=null;player.facing=player.yaw
    play('love','💕');care('love');notice(names[idx]+' 回頭蹭蹭你')
   }else if(ray.ray.intersectPlane(new T.Plane(new T.Vector3(0,1,0),0),p))player.goal={x:player.x+p.x,z:player.z+p.z}
  }
  dragView=null
 }
}
window.addEventListener('keydown',e=>{
 if(zone<0||book.open)return
 walking.add(e.code)
 if(!e.repeat&&e.code==='Space')leap()
 if(!e.repeat&&e.code==='KeyE')collect()
})
window.addEventListener('keyup',e=>walking.delete(e.code))
window.addEventListener('blur',()=>walking.clear())

function advanceWorld(dt,t){
 const p=player,a=p.yaw,c=Math.cos(a),s=Math.sin(a)
 if(book.open)return
 const key=(x,y)=>+(walking.has(x)||walking.has(y))
 let x=stick.x+key('KeyD','ArrowRight')-key('KeyA','ArrowLeft'),z=stick.z+key('KeyS','ArrowDown')-key('KeyW','ArrowUp')
 let dx=x*c+z*s,dz=z*c-x*s
 if(Math.hypot(x,z)>.05)p.goal=null
 if(p.goal){dx=p.goal.x-p.x;dz=p.goal.z-p.z;if(Math.hypot(dx,dz)<(p.goal.stop||.23)){p.goal=null;dx=dz=0}}
 const dist=Math.hypot(dx,dz),step=Math.min(dist,dt*(p.run||walking.has('ShiftLeft')?6.1:3.55))
 const over=action==='jump'&&t-start*.001<.75
 function clear(x,z){
  return solids.every(o=>o.log?over||Math.abs(x-o.x)>1.73||Math.abs(z-o.z)>.8:Math.hypot(x-o.x,z-o.z)>o.r)
 }
 let moved=0
 if(dist>.05&&step>0){
  const xx=clamp(p.x+step*dx/dist,-35,35),zz=clamp(p.z+step*dz/dist,-15,15)
  const ox=p.x,oz=p.z
  if(clear(xx,p.z))p.x=xx
  if(clear(p.x,zz))p.z=zz
  moved=Math.hypot(p.x-ox,p.z-oz)
  p.facing+=Math.atan2(Math.sin(Math.atan2(dx,dz)-p.facing),Math.cos(Math.atan2(dx,dz)-p.facing))*(1-Math.exp(-dt*14))
 }
 p.speed+=((dt?moved/dt:0)-p.speed)*(1-Math.exp(-dt*16))
 p.steps+=moved/[1.5,1.72,1.21,1.08][idx]
 land.position.set(-p.x,0,-p.z)
 const aspect=stage.clientWidth/stage.clientHeight
 chase.aspect=aspect;chase.fov=aspect>1.3?57:52;chase.updateProjectionMatrix()
 const far=aspect<.6?7.2:6.2
 chase.position.set(s*far,4.45,c*far);chase.lookAt(-s*1.4,1.02,-c*1.4)
 chase.updateMatrixWorld()
 trailClock.value=t;animateRoute(dt,t)
 const area=areaAt(p.x)
 if(area!==activeArea){activeArea=area;notice(areas[area])}
 if(carried){
  const b=carried.g.position
  b.x+=(p.x-1.15*Math.sin(p.facing)-b.x)*Math.min(1,dt*6)
  b.z+=(p.z-1.15*Math.cos(p.facing)-b.z)*Math.min(1,dt*6)
  b.y=.22+.19*Math.sin(8*t)
 }
 const list=mission?[mission]:objects.filter(available).sort((a,b)=>distance(a)-distance(b))
 const near=list[0]&&distance(list[0])<=2.25?list[0]:null
 leader=mission||(carried?list.find(o=>o.type==='nest'):list.find(o=>o.type==='fruit'&&o.i===area))||list.find(o=>o.i===area)||list[0]
 goalMarker.visible=!!leader&&mission?.i!==0
 if(leader)goalMarker.position.set(leader.x,2.4+.15*Math.sin(t*4),leader.z)
 for(const obj of objects){
  if(obj.type==='bird'&&obj!==carried&&!obj.done)obj.g.position.y=.085+.08*Math.sin(t*3.6+obj.i)
  if(obj.type==='fruit'&&!obj.done)obj.g.rotation.y=p.yaw+.11*Math.sin(t*1.6+obj.x)
 }
 const update=(el,txt)=>{if(el.textContent!==txt)el.textContent=txt}
 update(compass,leader?'➤ '+leader.label+' · '+Math.ceil(distance(leader))+'m':'本趟探索完成')
 update(interact,near?near.label:'靠近互動');interact.classList.toggle('active',!!near)
 const count=objects.filter(o=>o.type==='fruit'&&o.i===area&&o.done).length
 if(mission)update(hint,routeNames[mission.i]+' · '+(mission.k+1)+'/3 '+mission.label)
 else update(hint,areas[area]+'  '+count+'/3 · '+(carried?'送小鳥回巢':p.goal&&p.speed<.4?'跳過障礙或繞路':'點地面走動'))
 const r=radar
 r.clearRect(0,0,216,108)
 ;['#397357','#7e9845','#dea760'].forEach((col,i)=>{r.fillStyle=col;r.fillRect(i*72,0,72,108)})
 r.fillStyle='#efd192';r.fillRect(0,54,216,7)
 for(let o of list){
  r.fillStyle=o===leader?'#ffed36':o.type==='fruit'?'#fff':'#ff8771'
  r.beginPath();r.arc(108+3*o.x,54+3*o.z,o===leader?6:4,0,7);r.fill()
 }
 r.save();r.translate(108+3*p.x,54+3*p.z);r.rotate(-p.facing)
 r.fillStyle='#142953';r.strokeStyle='white';r.lineWidth=2
 r.beginPath();r.moveTo(0,10);r.lineTo(-6,-6);r.lineTo(6,-6);r.closePath();r.fill();r.stroke();r.restore()
}

for(const el of [field,journal])for(const e of ['pointerdown','pointermove','pointerup'])el.addEventListener(e,x=>x.stopPropagation())
journal.onclick=journalHome
function refreshDay(){
 if(!portrait&&page==='home'&&model&&life.day<dayKey()){
  today();lifeLabel()
  if(book.open)journalHome()
 }
}
document.addEventListener('visibilitychange',()=>{if(!document.hidden)refreshDay()})
if(!portrait)setInterval(refreshDay,30000)


build();load(Math.max(0,ids.indexOf(location.hash.slice(1).split('/')[0]))).catch(fail);requestAnimationFrame(frame)


function decodeModel(encoded){
 const str=atob(encoded),bytes=new Uint8Array(str.length)
 for(let i=0;i<bytes.length;i++)bytes[i]=str.charCodeAt(i)
 return bytes.buffer
}

import bpy as b, math as m, os
import json, struct
def pack_coat(path,groups):
 # Keep the same root and tip positions as Blender. Extra data is optional for standard glTF readers.
 with open(path,'rb') as file:raw=file.read()
 n=struct.unpack_from('<I',raw,12)[0]
 doc=json.loads(raw[20:20+n]);data=bytearray(raw[n+28:])
 mapping={}
 for name,batch in groups.items():
  if not batch:continue
  mapping[name]=len(doc['bufferViews'])
  doc['bufferViews'].append({'buffer':0,'byteOffset':len(data),'byteLength':len(batch)})
  data.extend(batch)
 doc['buffers'][0]['byteLength']=len(data)
 doc.setdefault('extras',{})['groomV1']=mapping
 header=json.dumps(doc,separators=(',',':')).encode()
 header+=b' '*(-len(header)%4)
 with open(path,'wb') as file:
  file.write(struct.pack('<4sIII4s',b'glTF',2,28+len(header)+len(data),len(header),b'JSON'))
  file.write(header);file.write(struct.pack('<I4s',len(data),b'BIN\x00'));file.write(data)

from mathutils import Vector
from math import sin,cos,pi
base=os.path.dirname(os.path.realpath(__file__))
out=os.path.join(base,'../app/src/main/assets/studio/models')
def xyz(x,y,z): return (x,-z,y)
def rgb(c): return tuple((int(c[i:i+2],16)/255)**2.2 for i in (0,2,4))+(1,)
def material(c,rough=.65):
 key=c+str(rough)
 if key not in mats:
  a=b.data.materials.new(key);a.diffuse_color=rgb(c);a.use_nodes=True
  p=a.node_tree.nodes.get('Principled BSDF');p.inputs['Base Color'].default_value=rgb(c);p.inputs['Roughness'].default_value=rough
  mats[key]=a
 return mats[key]
def bind(o,bone,c,r=.65):
 o.data.materials.append(material(c,r))
 for f in o.data.polygons:f.use_smooth=True
 mat=o.matrix_basis.copy()
 o.parent=rig;o.parent_type='BONE';o.parent_bone=bone
 a=rig.data.bones[bone];tr=a.matrix_local.copy();tr.translation=a.tail_local
 o.matrix_basis=tr.inverted() @ mat
 return o
def part(n,bone,c,x,y,z,w,h,d,tilt=0,taper=0,r=.65,detail=24):
 b.ops.mesh.primitive_uv_sphere_add(segments=detail,ring_count=detail//2,location=xyz(x,y,z))
 o=b.context.object;o.name=n
 for v in o.data.vertices:
  k=1-taper*v.co.z
  v.co.x*=w*k;v.co.y*=d*k;v.co.z*=h
 o.rotation_euler[1]=-tilt
 return bind(o,bone,c,r)
def tube(n,bone,c,pts,radius):
 curve=b.data.curves.new(n,'CURVE');curve.dimensions='3D';curve.resolution_u=6;curve.bevel_depth=radius;curve.bevel_resolution=3;curve.use_fill_caps=True
 sp=curve.splines.new('BEZIER');sp.bezier_points.add(len(pts)-1)
 for a,(x,y,z,r) in zip(sp.bezier_points,pts):
  a.co=xyz(x,y,z);a.radius=r;a.handle_left_type=a.handle_right_type='AUTO'
 o=b.data.objects.new(n,curve);b.context.collection.objects.link(o)
 b.ops.object.select_all(action='DESELECT');o.select_set(True);b.context.view_layer.objects.active=o;b.ops.object.convert(target='MESH')
 return bind(o,bone,c)
cream='fff4dc';blush='ef9c93';ink='24192a';gold='f6ac3f';teal='1b8791'
for i,id in enumerate(['kitten','rabbit','mouse','penguin']):
 b.ops.wm.read_factory_settings(use_empty=True);mats={}
 cat,rab,mouse,bird=[i==k for k in range(4)]
 c=['8e8273','b48861','846047','969696'][i]; light=['d8c5a8','dfc6a7','b99b7a','c8c8c1'][i]
 hs=[.699,.706,.625,.624][i]
 ex=[.351,.554,.494,.433][i]
 ey=[2.203,2.247,2.236,2.242][i]
 ez=[.704,.556,.551,.714][i]
 slope=[.392,.906,.858,.352][i]
 size=[.744,.624,.55,.42][i]
 hy=[1.748,1.496,1.132,2.155][i]
 hz=[.853,.941,1.046,.203][i]
 hip=[1.101,.921,.672,.415][i]
 fore=[1.134,.982,.67,1.453][i]
 zf=[.436,.472,.48,.0][i]
 zr=[-.993,-.828,-.849,.076][i]
 widths=[.48,.55,.448,.665];w=widths[i]
 b.ops.object.armature_add(enter_editmode=True);rig=b.context.object;rig.name=id
 bones=rig.data.edit_bones;bones.remove(bones[0])
 def bone(n,x,y,z,parent=None):
  a=bones.new(n);a.head=xyz(x,y,z);a.tail=xyz(x,y+.12,z)
  if parent:a.parent=bones[parent]
 bone('Pelvis',0,.34,0);bone('Chest',0,.69,0,'Pelvis');bone('Head',0,1.46,0,'Chest');bone('Jaw',0,1.85,.73,'Head');bone('Tail',0,hip,zr-.266,'Pelvis')
 for s,k in [(-1,'L'),(1,'R')]:
  bone('Ear'+k,s*.52,2.66,0,'Head')
  bone('Arm'+k,s*(.541 if bird else .319),fore,zf,'Pelvis')
  bone('Foot'+k,s*.366,hip,zr,'Pelvis')
  for prefix,h,z,x in [('Arm',fore,zf,.319),('Foot',hip,zr,.366)]:
   if bird:continue
   mid=(h+.133)*.5
   bone(prefix+'B'+k,s*x,mid,z,prefix+k)
   bone(prefix+'P'+k,s*x,.133,z,prefix+'B'+k)
  bone('Eye'+k,s*ex,ey,ez,'Head')
 b.ops.object.mode_set(mode='OBJECT')
 if bird:
  part('FurBody','Chest',c,0,1.144,-.033,.708,1.002,.65,taper=.136,detail=48)
  part('FurBib','Chest',cream,0,1.09,.25,.614,.893,.492,taper=.115)
 else:
  part('FurBody','Chest',c,0,hip,-.31,w*.965,.421 if cat else .346 if mouse else .491,1.193 if cat else 1.091,detail=48)
  part('FurRump','Chest',c,0,hip,-.91,w*1.017,.668 if rab else .39 if mouse else .481,.639,detail=40)
  part('FurRuff','Chest',c,0,fore+.186,.415,w*.914,.435 if mouse else .581,.566,detail=40)
  part('FurBib','Chest',cream,0,fore+.139,.557,w*.763,.425 if mouse else .492,.386,detail=40)
 part('FurFace','Head',c,0,2.185,0,[.825,.746,.653,.772][i],[.718,.668,.581,.695][i],[.786,.817,.807,.779][i],taper=[-.021,.033,-.049,.043][i],detail=64)
 for s,k in [(-1,'L'),(1,'R')]:
  ear='Ear'+k;eye='Eye'+k;arm='Arm'+k;foot='Foot'+k
  if not bird:
   x,y,w,h,t,p=[(.548,2.766,.357,.523,.344,.71),(.353,3.18,.239,.917,.228,-.134),(.583,2.636,.346,.36,.481,.07)][i]
   part('FurPinna',ear,c,s*x,y,[-.176,-.196,-.26][i],w,h,[.185,.177,.137][i],-s*t,p,detail=72)
   shell=b.context.object
   shell.data.materials.clear()
   skin=material('ffffff',.783)
   shell.data.materials.append(skin)
   col=shell.data.color_attributes.new(name='PinnaTone',type='FLOAT_COLOR',domain='POINT')
   nt=skin.node_tree;vc=nt.nodes.new('ShaderNodeVertexColor');vc.layer_name='PinnaTone'
   nt.links.new(vc.outputs['Color'],nt.nodes.get('Principled BSDF').inputs['Base Color'])
   for pt in shell.data.vertices:
    a,d,g=pt.co;u=a/w/(1-p*g/h);v=g/h
    r=(u/.821)**2+(v/.86)**2
    inside=max(0,min(1,(1-r)*3.8)) if d<0 else 0
    pt.co.y+=(.122 if not mouse else .089)*max(0,1-r)**1.239 if d<0 else 0
    pt.co.y-=.106*u*s+.049*v*v
    fold=m.exp(-((u+s*.44+.18*v)/.143)**2-((v+.32)/.46)**2)
    if d<0:pt.co.y-=fold*(.036 if mouse else .071)
    if mouse:pt.co.z+=.047*u*s*v
    if cat:pt.co.x-=s*.074*max(0,v)**2
    if rab:pt.co.x+=s*.053*v*v
    tint=Vector(rgb(c)[:3]).lerp(Vector(rgb('d3877b' if not mouse else 'b57f72')[:3]),inside)
    tint*=1-inside*(.39*m.exp(-((u-.26*s)**2/.022+(v+.27)**2/.24))+.029*cos(31*u+4*sin(v*6)))
    vein=m.exp(-((u-.19*s-.048*sin(v*8)+.25*v)/.044)**2)
    tint*=1-.244*inside*vein-.199*fold+.063*sin(u*29+v*11)*inside
    col.data[pt.index].color=(*tint,1)
   shell.data.update()

   for l in range(16 if cat else 0):
    tube('Tuft',ear,cream,[(s*(x-w*.579+l*.012),y-h*(.37+.054*sin(l*17)),.009,.96),(s*(x-w*.39+l*.009),y-h*.24,.03,.52),(s*(x-w*.18+l*.008),y-h*(.08+.102*cos(l*13.71)),.029,.03)],.0019)
  if not bird:
   part('FurBridge','Head',c,s*.055,2.073,.671,.154,.242,.213,detail=40)
   part('FurJaw','Head',cream,s*.075,1.755,.723,.209 if cat else .161,.125,.19,detail=32)
   part('FurBrow','Head',c,s*ex*.86,ey+.165,.392,.207,.095,.096,s*.06,detail=32)
  if bird:
   part('FurMask','Head',cream,s*.294,2.128,.402,.487,.575,.348,-s*.11,detail=40)
  else:
   part('FurCheek','Head',light,s*(.361 if cat else .333),1.932,.382,.411 if rab else .348 if cat else .271,.319 if rab else .263,.338,s*.18,detail=40)
   part('FurMuzzle','Head',cream,s*(.149 if cat else .13 if rab else .095),1.917,.751,.215 if cat else .207 if rab else .149,.163,.254,s*.12,detail=40)
   if not bird:
    for j in range(9 if mouse else 7):
     tube('Whisker','Head','fff9ec',[(s*(.19+.042*sin(j*8.91)),1.976-j*.017,.936,.92),(s*(.602+.1*cos(j*7.33)),2.019-j*.054+.044*sin(j*14.9),.862+.021*cos(j*4),.55),(s*(1.063+.219*sin(j*2)),2.18-j*.092+.072*cos(j*3.48),.593+.089*cos(j),.045)],.00126 if mouse else .00169)
    for j in range(4):part('Freckle','Head','997272',s*(.182+.042*j),1.935-.034*(j%2),.977-j*.019,.006,.006,.005,detail=12)
  z=ez
  iris=['a4a579','795235','553929','555a60'][i]

  for n,col,dx,dy,dz,ew,eh,ed in [('Lid','37291f',0,.001,.005,.183,.151,.055),('Iris',iris,0,0,.019,.174,.142,.069),('Pupil','08080a',0,.001,.048,.083 if cat else .128,.127,.043),('Glint','f5f7ff',-.059,.069,.094,.009,.008,.003)]:
   obj=part(n,eye,col,s*ex+dx*size,ey+dy*size,z+(dz-s*dx*slope)*size,ew*size,eh*size,ed*size,r=.298 if n=='Lid' else .09,detail=112 if n=='Iris' else 36)
   for v in obj.data.vertices:
    if n=='Pupil' and cat:v.co.x*=1-.39*(v.co.z/(eh*size))**2
    v.co.y+=s*slope*v.co.x
    v.co.z*=1-(.43 if cat else .214)*(v.co.x/(ew*size))**2
    v.co.z+=s*.123*v.co.x
   if n=='Iris':
    a=obj.data.color_attributes.new(name='Iridescence',type='FLOAT_COLOR',domain='POINT')
    mat=material('ffffff',.146)
    obj.data.materials[0]=mat
    nt=mat.node_tree;vc=nt.nodes.new('ShaderNodeVertexColor');vc.layer_name='Iridescence'
    nt.links.new(vc.outputs['Color'],nt.nodes.get('Principled BSDF').inputs['Base Color'])
    for v in obj.data.vertices:
     px,_,py=v.co;r=m.hypot(px,py)/(.174*size);t=m.atan2(py,px)
     gain=(1.11-.69*sin(t)+.24*cos(t*41+r*4)+.17*sin(t*29-r*3)+.09*cos(79*t))*max(.068,min(1,(1-r)*8))
     gain*=.56+.44*min(1,abs(r-.56)*6)
     a.data[v.index].color=(*(val*gain for val in rgb(iris)[:3]),1)
  for side in [-1,1]:
   tube('Waterline',eye,'402726',[(s*(ex+.177*size*cos(t*pi/14)),ey+side*.135*size*sin(t*pi/14)*(1-(.43 if cat else .214)*cos(t*pi/14)**2)+.018*cos(t*pi/14),z+(.037-.177*slope*cos(t*pi/14))*size,.25+sin(t*pi/14)*.72) for t in range(15)],.0076 if side==1 else .004)
  if bird:
   part('Flipper',arm,'59636c',s*.695,1.06,-.02,.149,.611,.251,s*.249,-.337,detail=40)
   part('Webbed',foot,'433937',s*.36,.145,.231,.219,.119,.368,detail=32)
   for j in [-1,0,1]:part('Toe',foot,'393131',s*.36+j*.119,.128,.473-.051*abs(j),.083,.068,.18)
  else:
   for prefix,h,z,x in [('Arm',fore,zf,.319),('Foot',hip,zr,.366)]:
    front=prefix=='Arm';bone1=prefix+k;bone2=prefix+'B'+k;paw=prefix+'P'+k
    half=(h-.133)*.5
    radius=(.102 if mouse else .151) if front else (.316 if rab else .174 if mouse else .249)
    # Rounded muscle belly, narrow insertion and an offset wrist/hock.
    upper=part('FurShoulder',bone1,c,s*x,h-half*.434,z,radius,half*.927,radius*1.18,taper=-.27 if front else -.198,detail=40)
    for vertex in upper.data.vertices:
     u=vertex.co.z/half
     vertex.co.y+=(-.039 if front else -.061)*m.exp(-((u+.09)/.55)**2)
     vertex.co.x-=s*radius*.32*max(0,u)
     vertex.co.x*=1-.13*max(0,-u)**2
     vertex.co.y*=1-.107*max(0,-u)**2
    thickness=(.061 if front else .067) if mouse else (.094 if front else .108)
    knee=h-half
    hook=.028 if front else (-.043 if mouse else -.092)
    shin=tube('FurShin',bone2,c,[(s*x,knee+half*.31,z,1.08),(s*x,knee,z,1.23),(s*x,.133+.51*half,z+hook,.88),(s*x,.178,z-.015,.761),(s*x,.128,z+.022,.83)],thickness)
    hock=part('FurHock',bone2,c,s*x,.133+.55*half,z+hook,thickness*.935,half*.29,thickness*1.038,taper=-.136,detail=20)
    b.ops.object.select_all(action='DESELECT')
    shin.select_set(True);hock.select_set(True);b.context.view_layer.objects.active=shin
    b.ops.object.join()
    shin.data.remesh_voxel_size=.011 if mouse else .015
    b.ops.object.voxel_remesh()
    smoothing=shin.modifiers.new('Tendon transition','SMOOTH');smoothing.factor=.65;smoothing.iterations=4
    b.ops.object.modifier_apply(modifier=smoothing.name)
    for poly in shin.data.polygons:poly.use_smooth=True;poly.material_index=0
    fw=.123 if not mouse else .084
    part('FurPaw',paw,cream if not mouse else 'cc9687',s*x,.153,z+.068,fw,.100 if not mouse else .078,.201 if not rab or front else .304,detail=32)
    for j in [-1,0,1]:
     part('Toe',paw,cream if not mouse else 'd4a392',s*x+j*fw*.57,.113,z+(.194 if not rab or front else .294)-.025*abs(j),fw*.412,.066,.083,detail=16)
  if not bird:tube('Smile','Head','674239',[(0,1.968,.978,.73),(s*.014,1.91,.998,.68),(s*.067,1.879,.99,.96),(s*.169,1.857,.975,.14)],.0042)
  part('BowWing','Chest','962e42',s*.138,1.522 if bird else fore+.056,.814 if bird else 1.114,.161,.12,.062,s*.26,.18)
  tube('Frame','Head','68374a',[(s*ex+.263*cos(j*pi/8),ey+.263*sin(j*pi/8),.978,1) for j in range(17)],.026)
  tube('FrameArm','Head','68374a',[(s*(ex+.258),ey,.978,1),(s*.799,2.18,.414,1),(s*(.84 if rab or bird else .9),2.19,.013,1)],.023)
 if bird:
  bill=part('Nose','Head','2e2b29',0,2.039,.878,.151,.078,.391,taper=.19,r=.39,detail=56)
  for v in bill.data.vertices:
   x,d,y=v.co
   v.co.x*=.977+1.71*d
   v.co.z-=.031*max(0,-d/.298)**3
  for side in [-1,1]:part('Nostril','Head','100f0e',side*.065,2.085,.984,.019,.01,.021,detail=16)
  part('BeakTip','Jaw','57443b',0,1.981,.911,.121,.042,.319)
 else:
  nose=part('Nose','Head','a9655d' if cat else 'bd837a' if rab else 'c7867b',0,1.991,1.006,.093 if cat else .074 if rab else .061,.05 if not mouse else .043,.065,taper=-.424 if cat else -.215 if rab else -.041,r=.421,detail=48)
  for v in nose.data.vertices:
   x,d,h=v.co
   v.co.y+=.018*m.exp(-((abs(x)-.051)**2/.000168+(h-.007)**2/.00017))
   v.co.z-=(.009 if cat else .004)*m.exp(-x*x/.00034)
   v.co.y+=.0017*sin(287*x+3*sin(h*172))*cos(245*h)
   if mouse:v.co.z+=.009*(-d/.065)
   if rab:v.co.z+=.008*abs(x)/.074
  for side in [-1,1]:part('Nostril','Head','532b2e',side*(.041 if cat else .034 if rab else .027),1.999,1.056,.014 if not mouse else .009,.007,.007,side*(.43 if not rab else .69),detail=16)
 part('Tongue','Jaw','cc6e74',0,1.847,.727,.058,.041,.046)
 if cat:
  tube('FurTail','Tail',c,[(0,1.115,-1.297,1),(.081,1.583,-1.706,1.1),(.367,2.2,-1.705,1.06),(.585,2.553,-1.512,.913),(.731,2.449,-1.455,.616),(.759,2.417,-1.44,.058)],.126)
 elif mouse:
  tube('TailSkin','Tail','b58577',[(0,.679,-1.228,1),(.173,.208,-1.68,.853),(.748,.103,-1.575,.561),(1.181,.149,-.47,.317),(1.04,.142,-.207,.09)],.052)
 else:part('FurPuff','Tail',c if bird else cream,0,hip,-.652 if bird else -1.511,.211,.213,.238)
 part('BowKnot','Chest',gold,0,1.52 if bird else fore+.055,.881 if bird else 1.182,.079,.079,.061)
 part('FrameBridge','Head','68374a',0,ey+.021,.978,ex-.25,.022,.025)
 part('HatBrim','Head','1c6777',0,3.017,.165,.483,.066,.419,.1)
 part('HatBeret','Head',teal,-.049,3.107,.149,.536,.167,.454,.139)
 part('HatTop','Head',gold,-.066,3.265,.167,.073,.067,.07)
 if bird:
  part('Coat','Chest',teal,0,1.098,.02,.781,1.03,.81,taper=.151,detail=48)
  part('Collar','Chest','d5ae72',0,1.724,.079,.612,.084,.596)
 else:
  w=widths[i]
  part('Coat','Chest',teal,0,hip+.039,-.247,w+.099,.637,1.161,detail=48)
  part('CoatBib','Chest',teal,0,fore+.064,.523,w*.972,.621,.566,detail=40)
  part('Collar','Chest','d5ae72',0,fore+.223,.511,w+.071,.074,.508)
  for j in range(3):part('Button','Chest',gold,0,hip+.606-j*.041,.01-j*.218,.044,.041,.041)
 # Fuse overlapping volumes into contiguous skin. Paint in local anatomical coordinates.
 def fuse(names,base_name):
  b.ops.object.select_all(action='DESELECT')
  base_obj=b.data.objects[base_name]
  for obj in b.context.scene.objects:
   if obj.name.startswith(names):obj.select_set(True)
  b.context.view_layer.objects.active=base_obj;b.ops.object.join()
  o=base_obj
  o.data.remesh_voxel_size=.0195 if base_name=='FurFace' else .023
  b.ops.object.voxel_remesh()
  mod=o.modifiers.new('Soft transitions','SMOOTH');mod.factor=.76;mod.iterations=10
  b.ops.object.modifier_apply(modifier=mod.name)
  o.data.materials.clear()
  mat=material('ffffff',.863);o.data.materials.append(mat)
  for poly in o.data.polygons:poly.use_smooth=True;poly.material_index=0
  attr=o.data.color_attributes.new(name='CoatTone',type='FLOAT_COLOR',domain='POINT')
  tree=mat.node_tree;shader=tree.nodes.get('Principled BSDF')
  vcol=tree.nodes.new('ShaderNodeVertexColor');vcol.layer_name='CoatTone';tree.links.new(vcol.outputs['Color'],shader.inputs['Base Color'])
  exp=m.exp
  def smooth(v):return max(0,min(1,v))
  for v in o.data.vertices:
   x,z,y=v.co;x=abs(x);z=-z
   color=Vector(rgb(c)[:3]);ivory=Vector(rgb('fbf2df')[:3])
   if base_name=='FurFace':
    eye=exp(-((x-ex)**2/.041+(y+2.185-ey)**2/.046))*smooth(z*4)
    v.co.y+=.053*eye
    # Sculpt the orbit against the actual eye plane instead of protruding buttons.
    dist=m.hypot(x-ex,y+2.185-ey)
    if z>.263:
     orbit=ez-(x-ex)*slope-.012
     vignette=smooth((size*.242-dist)/.066)
     v.co.y=v.co.y*(1-vignette)-orbit*vignette
    r=m.hypot(x-ex,y+2.185-ey)
    v.co.y-=.031*exp(-((r-.194*size)/.042)**2)*smooth(z*5)
    # Orbital ridge, tear trough and a narrow furred upper crease.
    a=(x-ex)/(.18*size);d=(y+2.185-ey-.094*(x-ex))/(.15*size)
    arc=m.sqrt(max(.01,1-a*a))*(1-(.43 if cat else .214)*a*a)
    rimWeight=exp(-abs(a)**6)*smooth((z-.29)*5)
    v.co.y-=rimWeight*(.035*exp(-((d-arc-.13)/.23)**2)+.019*exp(-((d+arc+.06)/.22)**2))
    color*=1-rimWeight*(.31*exp(-((d-arc-.33)/.14)**2)+.16*exp(-((d+arc+.19)/.18)**2))
    if not bird:
     # Narrow the lower cheek and taper the crown away from the orbital margin.
     v.co.x*=1-(.098 if cat else .174)*smooth((-y-.049)*3.8)*smooth((x-.227)*3)
     v.co.x*=1-.062*smooth((y-.22)*3.6)
     v.co.y-=.04*exp(-((x-.23)**2/.04+(y-.211)**2/.03))*smooth(z*3.5)
     v.co.x*=1-.019*exp(-((y-.077)/.161)**2)
     v.co.y-=.026*exp(-((x-.201)**2/.015+(y+.207)**2/.011))*smooth(z*4)
    if cat:
     v.co.y-=.043*exp(-((x-.158)/.12)**2-((y+.253)/.107)**2)*smooth((z-.62)*4)
     v.co.y+=.021*exp(-((x-.286)/.135)**2-((y+.083)/.067)**2)*smooth(z*4)
     v.co.x*=1-.044*smooth((y-.215)*4)
    if mouse or rab:
     v.co.y-=(.251 if mouse else .128)*smooth((z-.58)*3)*exp(-(x*x/.085+(y+.221)**2/.056))
     v.co.x*=1-(.418 if mouse else .079)*smooth((z-.404)*2.91)*smooth((-y-.04)*6)
     v.co.y+=.033*smooth((x-.309)*8)*smooth((z-.41)*5)*(1-eye)
    if bird:
     v.co.y-=.082*exp(-x*x/.045)*exp(-(y+.264)**2/.144)*smooth(z*4)
    if bird:
     color=Vector(rgb('2a3039')[:3])
     w=smooth((1-((x-.314)/.457)**2-((y+.115)/.532)**2)*10)*smooth(z*4)
     w=max(w,smooth((-y-.065)*8)*smooth((.697-x)*7)*smooth(z*5))
    else:
     w=smooth((-.077-y-.295*x+.23*exp(-x*x/.015)) *5)*smooth((z-.16)*3)
     if mouse:
      w=w*.31+.46*smooth((-y-.228)*9)*smooth((x-.117)*5)
      color*=.87+.18*smooth((.421-y)*2)
     if rab:
      blaze=.067+.146*smooth((.095-y)*3.4)+.014*sin(y*18)
      w=max(w*.78,smooth((blaze-x+.026*sin(y*7))/.052)*smooth((.503-y)*6)*smooth((z-.262)*4))
      w=max(w,.88*smooth((-y-.142)*7)*smooth((z-.318)*4))

     if cat:w=max(w,.694*exp(-x*x/.012)*smooth((.164-y)*6)*smooth(z*4),.95*smooth((-y-.096)*7)*smooth((z-.538)*5))
     if cat:
      band=exp(-((x-.194-.153*y-.04*sin(12*y))**2)/.0024)+exp(-((x-.056-.044*sin(12*y))**2)/.0017)+.64*exp(-((x-.336-.175*y)**2)/.0029)
      color*=1-.669*band*smooth((y-.113)*3.66)*smooth(z*4)
      color*=1-.49*smooth((x-.551)*7)*max(0,cos(29*(y-.33*x)))**3*smooth(z*5)
    color=color.lerp(ivory,w)
    if not bird:
     eyeEdge=.174*size
     plane=smooth((z-.26)*5)
     color=color.lerp(ivory,(.36 if cat else .24)*exp(-((r-eyeEdge-.074)/.061)**2)*plane)
     if cat:color*=1-.52*exp(-((y-.014-.43*(x-ex))/.034)**2)*smooth((x-ex)*8)*plane
     color*=1-.305*exp(-((r-eyeEdge)/.027)**2)*plane
    color*=1-eye*.243
    if cat:
     color*=1-.68*exp(-((y+.137-.316*(x-.462))/.017)**2)*smooth((x-.449)*12)*smooth(z*4)
     color*=1-.67*exp(-((y+.228-.16*(x-.399))/.033)**2)*smooth((x-.386)*12)*smooth(z*4)
     color*=1-.62*exp(-((y+.025-.335*(x-.486))/.039)**2)*smooth((x-.457)*15)*smooth(z*5)
     color=color.lerp(ivory,.71*exp(-((y-.226-.057*sin(x*8))/.066)**2)*smooth((x-.24)*11)*smooth(z*4))
   else:
    if not bird:
     # Keep a narrow, rising flank and defined deltoid, with continuous skin at the hip.
     rootZ=z-.31
     shoulder=exp(-((rootZ-zf)/.225)**2)
     thigh=exp(-((rootZ-zr)/.307)**2)
     v.co.x*=1+.059*shoulder*exp(-((y+.11)/.27)**2)+.047*thigh*exp(-((y+.24)/.216)**2)
     v.co.z+=.046*exp(-((rootZ+.318)/.396)**2)*smooth(-y*4)
     waist=exp(-((z+.479)/.341)**2)
     v.co.x*=1-waist*(.112 if cat else .068)
     v.co.z+=waist*(.061 if cat else .022)*smooth(-y*3)
    if bird:color=color.lerp(ivory,smooth((z-.184-x*.385)*4.9))
    else:
     if cat:
      color*=1-.74*max(0,cos(18*z+4*y+1.42*sin(8*y)))**4*smooth((y+.41)*4)
      color*=1-.46*(shoulder+thigh)*smooth(-y*4)*max(0,cos(37*y+3*sin(z*8)+.11*sin(29*z)))**4
     color*=1-.19*exp(-((rootZ+.028)/.31)**2)*smooth(-y*4)

     color=color.lerp(ivory,max(smooth((-y-.111-x*.378)*4.2)*(1-.91*smooth((x-.118)*6)),smooth((z-.954-x*.328)*4.9)))
   color*=.963+.027*sin(x*179+z*133+y*161)+.021*sin(x*84+y*51)
   attr.data[v.index].color=(*color,1)
  o.data.update()
 fuse(('FurFace','FurMuzzle','FurMask','FurCheek','FurBridge','FurJaw','FurBrow'),'FurFace')
 fuse(('FurBody','FurBib','FurRuff','FurRump','FurShoulder'),'FurBody')
 if mouse or rab:
  for ob in b.context.scene.objects:
   if ob.name.startswith(('Nose','Nostril','Tongue','Smile','Freckle','Whisker')):
    ob.location.z+=.264 if mouse else .134
 # Muscle weights are shared by the game hair shader and Blender shape keys.
 face=b.data.objects['FurFace']
 face.shape_key_add(name='Basis')
 keys=[face.shape_key_add(name=label) for label in ['CheekLift','Sniff','LowerJaw']]
 for v in face.data.vertices:
  x,z,y=v.co;front=max(0,min(1,(-z-.32)*3.5))
  cheek=max(0,1-((abs(x)-.404)/.352)**2-((y+.212)/.221)**2)**2*front
  nose=max(0,1-(x/.276)**2-((y+.178)/.209)**2)**2*front
  chin=max(0,1-(x/.33)**2-((y+.395)/.14)**2)**2*front
  keys[0].data[v.index].co+=Vector((x*.037,-.021,.054))*cheek
  keys[1].data[v.index].co+=Vector((x*.092,-.024,.014))*nose
  keys[2].data[v.index].co+=Vector((0,-.011,-.064))*chin
 # Move the whole head rig while retaining local facial coordinates.
 b.ops.object.select_all(action='DESELECT');rig.select_set(True);b.context.view_layer.objects.active=rig
 b.ops.object.mode_set(mode='EDIT')
 offset=Vector(xyz(0,hy-.725*hs-1.46,hz))
 for bn in rig.data.edit_bones:
  if bn.name.startswith(('Head','Ear','Eye','Jaw')):
   bn.head+=offset;bn.tail+=offset
 b.ops.object.mode_set(mode='OBJECT')
 rig.pose.bones['Head'].scale=(hs,hs,hs)
 # Preview loop, with staggered ear flick, head turn, breathing and paw wave.
 scene=b.context.scene;scene.frame_start=1;scene.frame_end=121;scene.render.fps=30
 for frame in range(1,122,2):
  t=(frame-1)/120
  for name in ['Head','Chest','EarL','EarR','EyeL','EyeR','Tail','ArmR','ArmL']:
   pb=rig.pose.bones[name];pb.rotation_mode='XYZ'
   wave=sin(2*pi*t);sign=1 if name.endswith('R') else -1
   if name=='Chest':
    lung=sin(2*pi*t*[2,3,4,2][i]+.13*sin(2*pi*t))
    pb.scale=(1+.017*lung,1+.012*lung,1+.004*lung)
   if name=='Head':pb.rotation_euler=(.052*sin(4*pi*t),.105*wave+.052*sin(6*pi*t),.047*wave)
   if name.startswith('Ear'):pb.rotation_euler.z=sign*(.035*wave+.155*max(0,sin(4*pi*t+sign*.54))**18)
   if name.startswith('Eye'):pb.scale.y=1-.94*max(0,1-abs(t-.725)/.043)
   if name=='Tail':pb.rotation_euler.y=.273*sin(6*pi*t)
   if name=='ArmR':pb.rotation_euler.z=.06*wave
   if name=='ArmL':pb.rotation_euler.z=-.076*wave
   pb.keyframe_insert(data_path='rotation_euler',frame=frame)
   pb.keyframe_insert(data_path='scale',frame=frame)
  # Limb chains are solved in sagittal space. Stance and swing are separate phases.
  cycle=t*[5,4,7,5][i]
  gait=min(1,t*8,(1-t)*8)
  sway=sin(cycle*2*pi)*gait
  rise=.133*max(0,sway) if rab else (.043 if bird else .022)*sway*sway
  body=rig.pose.bones['Pelvis'];body.rotation_mode='XYZ'
  body.location.y=rise-(0 if bird else .049)
  body.rotation_euler.z=sway*(.13 if bird else .019)
  body.keyframe_insert(data_path='location',frame=frame);body.keyframe_insert(data_path='rotation_euler',frame=frame)
  for side,k in [(-1,'L'),(1,'R')]:
   if bird:
    pad=rig.pose.bones['Foot'+k];pad.location.y=.11*max(0,side*sway)-rise
    pad.location.z=.153*side*gait*cos(cycle*2*pi)
    pad.keyframe_insert(data_path='location',frame=frame)
    flap=rig.pose.bones['Arm'+k];flap.rotation_euler.x=.31*sway*side;flap.rotation_euler.z=side*(.16+.32*abs(sway));flap.keyframe_insert(data_path='rotation_euler',frame=frame)
    continue
   for prefix,h in [('Arm',fore),('Foot',hip)]:
    front=prefix=='Arm';length=h-.133
    shift=(.32 if front else 0) if rab else (.5 if k=='R' else 0)+((.5 if mouse else .226) if front else 0)
    phase=(cycle+shift)%1;stance=.48 if rab else .616
    u=max(0,(phase-stance)/(1-stance))
    reach=(.5-phase/stance if phase<stance else -.5+u*u*(3-2*u))*[.49,.685,.338][i]*gait
    z=reach+(.054 if front else -.036)
    y=max(.14,length-.048+rise-sin(pi*u)**2*gait*(.221 if rab else .089 if mouse else .138))
    bend=(1 if front else -1)*m.acos(min(1,m.hypot(z,y)/length))
    pitch=-m.atan2(z,y)
    for key,ang in [('',pitch+bend),('B',-2*bend),('P',bend-pitch+gait*sin(pi*u)**2*(.27*cos(pi*u)+.103))]:
     segment=rig.pose.bones[prefix+key+k];segment.rotation_mode='XYZ';segment.rotation_euler.x=ang
     segment.keyframe_insert(data_path='rotation_euler',frame=frame)
 rig.animation_data.action.name=['KittenWalk','BunnyHop','MouseTrot','ChickWaddle'][i]
 for channel,knots in zip(keys,[[(1,0),(38,0),(46,.59),(56,0),(117,0)],[(1,0),(62,0),(65,.83),(68,.1),(72,.72),(76,0),(121,0)],[(1,0),(43,0),(48,.47),(53,.04),(121,0)]]):
  for f,value in knots:
   channel.value=value;channel.keyframe_insert(data_path='value',frame=f)
 scene.frame_set(1)
 b.context.preferences.filepaths.save_version=0

 b.ops.export_scene.gltf(filepath=os.path.join(out,id+'.glb'),export_format='GLB',export_animations=True,export_morph_normal=False,export_yup=True,export_rest_position_armature=False)


 # Editable high-density guide curves kept in the authoring project only.
 import random
 rng=random.Random(863+i);batches={}
 for objname in [ob.name for ob in b.context.scene.objects if ob.name.startswith(('Fur','Flipper'))]:
  source=b.data.objects[objname];mesh=source.data;attr=mesh.color_attributes.get('CoatTone') or mesh.color_attributes.get('PinnaTone')
  strands=b.data.curves.new('Groom_'+objname,'CURVE');strands.dimensions='3D'
  strands.bevel_depth=.00102;strands.bevel_resolution=0;strands.resolution_u=1
  hair=b.data.objects.new(strands.name,strands);b.context.collection.objects.link(hair);hair.parent=source
  for v in ('282630',c,light,'fff6e3'):strands.materials.append(material(v,.88))
  palette=[Vector(rgb(h)[:3]) for h in ('282630',c,light,'fff6e3')]
  for f in [0.39,.65,.82,1.18]:
   toneColor=''.join('%02x'%min(255,int(255*(v*f)**(1/2.2))) for v in palette[1])
   strands.materials.append(material(toneColor,.842))
   palette.append(Vector(rgb(toneColor)[:3]))
  packed=batches[objname]=bytearray()
  mesh.calc_loop_triangles()
  import bisect,itertools
  areas=list(itertools.accumulate(f.area for f in mesh.loop_triangles))
  for sample in range(int(areas[-1]*(19800 if objname=='FurFace' else 11200 if attr else 6730))):
   f=mesh.loop_triangles[bisect.bisect(areas,rng.random()*areas[-1])]
   if f.material_index!=0:continue
   vertices=[mesh.vertices[k] for k in f.vertices]
   u=rng.random();v=rng.random()
   if u+v>1:u,v=1-u,1-v
   start=vertices[0].co*(1-u-v)+vertices[1].co*u+vertices[2].co*v
   x,z,y=start
   face=objname=='FurFace'
   r=m.hypot(abs(x)-ex,y+2.185-ey)
   if face and z<-.31 and (r<[.139,.118,.105,.078][i] or (abs(x)<.10 and -.231<y<-.11)):continue
   n=(vertices[0].normal*(1-u-v)+vertices[1].normal*u+vertices[2].normal*v).normalized()
   tuft=.08*sin(73*x+12*z+3*sin(y*22))+sin(34*x+6*sin(12*y)+18*z)*.083+.067*cos(41*y-7*z)+rng.uniform(-.136,.136)
   earSkin=objname.startswith('FurPinna') and z<0 and attr.data[f.vertices[0]].color[0]>attr.data[f.vertices[0]].color[1]*1.79
   if earSkin and rng.random()<.73:continue
   if face:
    eyeFlow=m.exp(-((r-.21*size)/.158)**2)*min(1,max(0,-z*3))
    flow=Vector((x*1.61+tuft,.39,m.tanh((y+.117)*6)))
    if abs(x)<.241 and z<-.633:flow.z+=.741
    flow.x+=.126*cos(y*41+4*sin(x*32))
    flow.z+=.116*sin(21*x+y*16)
    flow.z+=eyeFlow*(.94 if y+2.185>ey else -.76)
    flow.x+=eyeFlow*.38*sin(y*17+z*7)
    flow.x+=.28*eyeFlow*(1 if x>0 else -1)
   elif objname.startswith('FurPinna'):flow=Vector((tuft,.02,1))
   elif attr:
    limb=0 if bird else min(1,max(0,(-y+.029)*3.3))*min(1,max(0,(abs(x)-.063)*6))
    flow=Vector((x*.332+tuft,.39 if bird else .947-.75*limb,-1 if bird else -.397+tuft-.84*limb))

   else:flow=Vector((x*.046+tuft,.128,1 if objname.startswith(('FurPinna','FurTail')) else -1))
   flow-=n*flow.dot(n)
   flow.normalize()
   length=(.018+rng.random()**2.3*.073)*(.89+.16*sin(x*57+sin(y*39)*2+z*13)+.09*cos(y*67+z*21))*(.68 if bird else 1)*(.69 if not attr else 1)
   # Fine undercoat interspersed with longer, darker guard hairs.
   guard=rng.random()<(.047 if bird else .096)
   length*=1.37 if guard else .928
   if objname.startswith(('FurShin','FurPaw')):length*=.74
   if objname=='FurBody' and not bird:length*=1-.46*limb
   if earSkin:length*=.28
   if face:
    if z<-.3 and not bird:
     length*=.72+.28*min(1,abs(x)*2)
    if bird:length*=.77
    length*=.47+.68*min(1,abs(x)*1.7)
    if z<-.52:length*=.27+.73*min(1,max(0,(r-.17*size)*8))
   strand=strands.splines.new('POLY');strand.points.add(2)
   if attr:
    color=sum((Vector(attr.data[k].color[:3])*q for k,q in zip(f.vertices,(1-u-v,u,v))),Vector((0,0,0)))
   else:color=Vector(source.data.materials[0].diffuse_color[:3])
   if cat and objname=='FurTail':color*=.67+.32*m.tanh(cos(y*24))
   color*=.67 if guard else 1.039
   color*=.93+.073*cos(x*36+z*28+2*sin(21*y))
   color*=.605+.614*rng.random()+.039*sin(x*41+y*34+z*76+3*cos(y*10))
   tone=sum(color)
   strand.material_index=min(range(len(palette)),key=lambda k:abs(sum(palette[k])-tone))
   end=length*(n*.39+flow)
   # 16 bytes per guide, local Blender XYZ to glTF Y up
   def axis(p):return (p.x,p.z,-p.y)
   packed.extend(struct.pack('<3h3b3B3bB',*[round(v*8192) for v in axis(start)],*[max(-127,min(127,round(v*1100))) for v in axis(end)],*[round(255*min(1,max(0,v))**.5) for v in color],*[round(v*127) for v in axis(n)],0))
   for point,q in zip(strand.points,[0,.46,1]):
    point.co=(*(start+length*(n*(.79*q-.4*q*q)+flow*q)),1);point.radius=(.78 if guard else 1.04)*(1-.957*q)
 # Separate editable Blender jump action with loading, flight and recovery.
 walk_action=rig.animation_data.action
 leap=b.data.actions.new(id.title()+'Jump');leap.use_fake_user=True
 rig.animation_data.action=leap
 for frame in range(1,32):
  t=(frame-1)/30
  u=max(0,min(1,(t-.2)/.46));flight=4*u*(1-u)
  load=sin(pi*min(t/.2,1))**2+.61*sin(pi*max(0,min(1,(t-.66)/.34)))**2
  pivot=rig.pose.bones['Pelvis']
  pivot.location.y=flight*[.462,.529,.279,.202][i]-load*[.124,.143,.074,.034][i]-(0 if bird else .049)
  pivot.keyframe_insert(data_path='location',frame=frame)
  for side,k in [(-1,'L'),(1,'R')]:
   if bird:
    wing=rig.pose.bones['Arm'+k];wing.rotation_euler.z=side*(.15+.62*flight)
    wing.keyframe_insert(data_path='rotation_euler',frame=frame)
    continue
   for prefix,h in [('Arm',fore),('Foot',hip)]:
    front=prefix=='Arm';length=h-.133
    reach=(.054 if front else -.036)+flight*(.097 if front else -.088)
    vertical=length-.048-load*[.124,.143,.074][i]-flight*length*(.19 if front else .263)
    bend=(1 if front else -1)*m.acos(min(1,m.hypot(reach,vertical)/length))
    pitch=-m.atan2(reach,vertical)
    for key,ang in [('',pitch+bend),('B',-2*bend),('P',bend-pitch+.24*flight)]:
     segment=rig.pose.bones[prefix+key+k];segment.rotation_euler.x=ang
     segment.keyframe_insert(data_path='rotation_euler',frame=frame)
 rig.animation_data.action=walk_action;scene.frame_set(1)
 # Bind smooth shoulder weights to the Blender mesh and its editable guide curves.
 if not bird:
  skin=b.data.objects['FurBody'];groom=b.data.objects['Groom_FurBody']
  def binding(p):
   x,y,z=p;longitudinal=-y-.31
   front=longitudinal>-.25
   along=abs(longitudinal-(zf if front else zr))
   span=.316 if front else (.525 if rab else .432)
   def smoothstep(a):
    a=max(0,min(1,a));return a*a*(3-2*a)
   amount=smoothstep((abs(x)-.041)/.168)*smoothstep((span-along)/.183)*smoothstep((.112-z)/(.112+.79*((fore if front else hip)-.133)*.5))
   return ('Arm' if front else 'Foot')+('L' if x<0 else 'R'),amount
  from collections import defaultdict
  groups=defaultdict(list);guids=defaultdict(list)
  for v in skin.data.vertices:
   name,wt=binding(v.co)
   if wt>.007:groups[name,round(wt*64)].append(v.index)
  for index,sp in enumerate(groom.data.splines):
   name,wt=binding(sp.points[0].co.xyz)
   if wt>.041:guids[name,round(wt*12)].extend([index*3,index*3+1,index*3+2])
  rig.data.pose_position='REST';b.context.view_layer.update()
  for name in ['ArmL','ArmR','FootL','FootR']:
   vg=skin.vertex_groups.new(name=name)
   for (key,wt),indices in groups.items():
    if key==name:vg.add(indices,wt/64,'REPLACE')
   for ob in [skin,groom]:
    for bucket in ([0] if ob==skin else range(1,13)):
     if ob==groom and not guids[name,bucket]:continue
     hook=ob.modifiers.new('Blend '+name,'HOOK');hook.object=rig;hook.subtarget=name
     if ob==skin:hook.vertex_group=name
     else:hook.vertex_indices_set(guids[name,bucket]);hook.strength=bucket/12
     hook.matrix_inverse=(rig.matrix_world@rig.data.bones[name].matrix_local).inverted()@ob.matrix_world
  rig.data.pose_position='POSE';b.context.view_layer.update()
 pack_coat(os.path.join(out,id+'.glb'),batches)
 for o in b.context.scene.objects:
  if o.name.startswith(('Hat','Frame','Bow','Coat','Button','Collar')):
   o.hide_set(True);o.hide_render=True
 rig.show_in_front=False;rig.hide_set(True)
 for area in b.context.screen.areas:
  if area.type=='VIEW_3D':
   sp=area.spaces.active;sp.overlay.show_overlays=False
   sp.region_3d.view_location=(0,0,1.82);sp.region_3d.view_distance=5.6
   sp.region_3d.view_rotation=(.7071,.7071,0,0);sp.region_3d.view_perspective='ORTHO'
   sp.shading.type='MATERIAL'
 b.ops.wm.save_as_mainfile(filepath=os.path.join(base,id+'.blend'),compress=True)

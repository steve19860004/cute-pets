"""Run with Blender -b -P art/growth.py. Exports the twelve editable rigs and mobile bind data."""
from pathlib import Path
import bpy as b,json
from mathutils import Vector
here=Path(__file__).resolve().parent
out=here/'stages'
out.mkdir(exist_ok=True)
# Torso length, shoulder width, growth of long bones, head size, pinna/wing length, tail length
profiles={
 'kitten':[(.94,.99,-.046,1.035,.96,.91),(1,1,0,1,1,1),(1.14,1.075,.126,.94,1.05,1.18)],
 'rabbit':[(.94,.98,-.039,1.025,.88,.94),(1,1,0,1,1,1),(1.09,1.095,.073,.95,1.105,1.03)],
 'mouse':[(.93,.98,-.021,1.035,.97,.89),(1,1,0,1,1,1),(1.16,1.06,.039,.955,1.04,1.17)],
 'penguin':[(.94,1.03,0,1.04,.91,.95),(1,1,0,1,1,1),(1.07,.98,0,.932,1.14,1.1)]
}
from math import sin,cos,atan2
b.context.preferences.filepaths.save_version=0
def groom_stage(rig,species,age):
 # Short down below longer guard hairs. Keep the roots and existing skin binding.
 coat={'kitten':1.12,'rabbit':1.18,'mouse':1.035,'penguin':.96}[species]*[1.06,1,.95][age]
 curl={'kitten':.108,'rabbit':.138,'mouse':.061,'penguin':.073}[species]
 eye=[1.018,1,.985][age]
 for obj in b.data.objects:
  if obj.name.startswith('Groom_Fur'):
   face=obj.name.startswith('Groom_FurFace')
   if not face and obj.name!='Groom_FurBody':continue
   for n,spline in enumerate(obj.data.splines):
    r,m,t=spline.points
    base=r.co.xyz
    axis=t.co.xyz-base
    gain=(1+(coat-1)*(.55 if face else 1))*(1+.075*sin(n*17.73)+(.24 if n%17==0 else 0))
    flow=sin(21*base.x+14*base.z+4*sin(11*base.y))
    bend=Vector((flow,-.24*flow,-.66))*axis.length*curl
    t.co=(*(base+axis*gain+bend),1)
    m.co=(*(base+(m.co.xyz-base)*gain+bend*.19),1)
    r.radius*=.9;m.radius*=.79;t.radius*=.42
  if obj.name.startswith('Iris'):
   attr=obj.data.color_attributes.get('Iridescence')
   if attr:
    for v in obj.data.vertices:
     angle=atan2(v.co.z,v.co.x)
     color=attr.data[v.index].color
     f=.96+.126*sin(angle*56+v.co.length*41)+.084*sin(angle*97)
     color[:]=[color[0]*f*1.07,color[1]*f,color[2]*f*.93,1]
   for slot in obj.material_slots:
    if not slot.material:continue
    mat=slot.material.copy();slot.material=mat
    if mat.use_nodes:
     for node in mat.node_tree.nodes:
      if node.type=='BSDF_PRINCIPLED':
       node.inputs['Roughness'].default_value=.13
       node.inputs['Coat Weight'].default_value=.34
       node.inputs['Coat Roughness'].default_value=.075
 for side in ['L','R']:
  pb=rig.pose.bones['Eye'+side]
  pb.scale*=eye
  pb.rotation_mode='XYZ'
  for f,dy,dx in [(1,0,0),(11,0,0),(13,.075,-.024),(19,.068,-.016),(26,-.035,.025),(32,0,0)]:
   pb.rotation_euler=(dx,dy,0)
   pb.keyframe_insert(data_path='rotation_euler',frame=f)
 return dict(length=coat,curl=curl,eye=eye)

data={}
for species,stages in profiles.items():
 data[species]=[]
 for age,(depth,width,rise,hs,ear,tail) in enumerate(stages):
  b.ops.wm.open_mainfile(filepath=str(here/(species+'.blend')))
  rig=b.data.objects[species];bird=species=='penguin'
  height=[.94,1,1.095][age] if bird else [1,1,1.025][age]
  b.context.view_layer.objects.active=rig
  rig.select_set(True)
  b.ops.object.mode_set(mode='EDIT')
  bones=rig.data.edit_bones
  for bone in bones:
   name=bone.name
   pt=bone.head.copy()
   pt.z+=rise
   if name=='Tail' or name.startswith(('Arm','Foot')):
    pt.x*=width;pt.y*=depth
    if name.startswith(('ArmB','FootB')):pt.z-=rise/2
    if name.startswith(('ArmP','FootP')):pt.z-=rise
    if bird and name.startswith('Arm'):pt.z+=(pt.z-.69)*(height-1)
   elif name.startswith(('Head','Jaw','Eye','Ear')):
    pt.y+=bones['Head'].get('shiftY',0) if name!='Head' else pt.y*(depth-1)
    pt.z+=bones['Head'].get('shiftZ',0) if name!='Head' else (pt.z-.69-rise)*(height-1)
    if name=='Head':
     bone['shiftY']=pt.y-bone.head.y;bone['shiftZ']=pt.z-bone.head.z-rise
   delta=pt-bone.head;bone.tail+=delta;bone.head=pt
  b.ops.object.mode_set(mode='OBJECT')
  def game(v):return [round(x,6) for x in (v.x,v.z,-v.y)]
  rest={};scales={}
  for bone in rig.data.bones:
   name=bone.name
   rest[name]=[bone.parent.name if bone.parent else '',game(bone.head_local-(bone.parent.head_local if bone.parent else Vector()))]
   factor=[1.,1.,1.]
   if name=='Head':factor=[hs]*3
   if name.startswith('Ear'):factor=[1,ear,1]
   if name=='Tail':factor=[1,1,tail]
   if bird and name.startswith('Arm'):factor=[1,ear,1]
   if factor!=[1,1,1]:
    scales[name]=factor
    pb=rig.pose.bones[name];pb.scale=Vector(tuple(x*y for x,y in zip(pb.scale,factor)))
  # Reshape bone-local meshes and their child grooms. Do not stretch paw pads.
  cages={'Chest':[width,height,depth]}
  if not bird:
   for side in 'LR':
    for limb in ['Arm','Foot']:
     for part in ['','B']:
      key=limb+part+side
      length=-rest[limb+('P' if part else 'B')+side][1][1]
      cages[key]=[width,length/(length-rise/2),width]
  for obj in b.data.objects:
   if obj.parent==rig and obj.parent_type=='BONE' and obj.parent_bone in cages:
    scale=cages[obj.parent_bone]
    for i,k in enumerate(scale):
     offset=rig.data.bones[obj.parent_bone].length if i==1 else 0
     obj.location[i]=(obj.location[i]+offset)*k-offset
     obj.scale[i]*=k
  stage=['baby','young','adult'][age]
  rig.data.name=species+'_'+stage+'_skeleton'
  rig['stage']=stage
  data[species].append(dict(rest=rest,scales=scales,cages=cages,groom=groom_stage(rig,species,age)))
  b.ops.wm.save_as_mainfile(filepath=str(out/(species+'_'+stage+'.blend')),compress=True)
(here/'growth.json').write_text(json.dumps(data,separators=(',',':')))


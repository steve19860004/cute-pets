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
  data[species].append(dict(rest=rest,scales=scales,cages=cages))
  b.ops.wm.save_as_mainfile(filepath=str(out/(species+'_'+stage+'.blend')),compress=True)
(here/'growth.json').write_text(json.dumps(data,separators=(',',':')))


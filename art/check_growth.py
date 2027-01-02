import bpy as b,json
from pathlib import Path
here=Path(__file__).resolve().parent
data=json.loads((here/'growth.json').read_text())
for name,stages in data.items():
 for i,stage in enumerate(['baby','young','adult']):
  b.ops.wm.open_mainfile(filepath=str(here/'stages'/(name+'_'+stage+'.blend')))
  r=b.data.objects[name]
  assert r.type=='ARMATURE' and r['stage']==stage
  assert len(r.data.bones)==len(stages[i]['rest'])
  for key,(parent,pos) in stages[i]['rest'].items():
   bone=r.data.bones[key]
   pt=bone.head_local.copy()
   if bone.parent:pt-=bone.parent.head_local
   assert max(abs(x-y) for x,y in zip(pos,[pt.x,pt.z,-pt.y]))<.00001
  assert b.data.objects['FurBody'].parent==r
  assert b.data.objects['FurFace'].parent_bone=='Head'
  assert 'Groom_FurBody' in b.data.objects
  print('VERIFIED',r.data.name,len(r.data.bones))

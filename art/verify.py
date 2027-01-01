import bpy as b,os,json
for id in ['kitten','rabbit','mouse','penguin']:
 b.ops.wm.open_mainfile(filepath=os.path.abspath('art/'+id+'.blend'))
 rig=b.data.objects[id]; assert len(rig.data.bones)==(13 if id=='penguin' else 21)
 assert rig.animation_data.action
 leap=b.data.actions[id.title()+'Jump']
 assert leap.frame_range[1]>=31 and leap.use_fake_user
 if id!='penguin':
  body=b.data.objects['FurBody']
  assert not any(o.name.startswith('FurShoulder') for o in b.context.scene.objects)
  assert len(body.modifiers)==4
  mesh=body.data
  edges=[[] for v in mesh.vertices]
  for e in mesh.edges:
   x,y=e.vertices;edges[x].append(y);edges[y].append(x)
  seen={0};pending=[0]
  while pending:
   for v in edges[pending.pop()]:
    if v not in seen:pending.append(v);seen.add(v)
  print('SKIN',id,len(seen),len(mesh.vertices),len(b.data.objects['Groom_FurBody'].modifiers))
  assert len(seen)==len(mesh.vertices)
  assert all(any(g.group==group.index and g.weight>.8 for v in mesh.vertices for g in v.groups) for group in body.vertex_groups)
 guides={o.name[6:]:len(o.data.splines) for o in b.context.scene.objects if o.name.startswith('Groom_') and len(o.data.splines)}
 with open('app/src/main/assets/studio/models/'+id+'.glb','rb') as f:
  f.seek(12);n=int.from_bytes(f.read(4),'little');f.read(4);doc=json.loads(f.read(n))
  assert any(x.get('extras',{}).get('targetNames')==['CheekLift','Sniff','LowerJaw'] for x in doc['meshes'])
  assert guides=={name:doc['bufferViews'][key]['byteLength']//16 for name,key in doc['extras']['groomV1'].items()}
  v=doc['bufferViews'][doc['extras']['furAtlas']]
  f.seek(28+n+v['byteOffset'])
  atlas=f.read(v['byteLength'])
  assert atlas.startswith(bytes.fromhex('ffd8')) and atlas.endswith(bytes.fromhex('ffd9'))
 print('CHECK',id,sum(guides.values()),len(rig.data.bones),rig.animation_data.action.name)

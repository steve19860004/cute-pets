# Extract directional Cycles fur colour in object space; the eyes and accessories stay dynamic.
import bpy as b,sys,os
from mathutils import Vector,Matrix
base=os.path.dirname(os.path.realpath(__file__))
for id in sys.argv[sys.argv.index('--')+1:]:
 b.ops.wm.open_mainfile(filepath=os.path.join(base,id+'.blend'))
 sc=b.context.scene
 sc.render.engine='CYCLES';sc.cycles.samples=6;sc.cycles.max_bounces=2;sc.cycles.use_denoising=False
 prefs=b.context.preferences.addons['cycles'].preferences
 try:
  prefs.compute_device_type='OPTIX';prefs.get_devices()
  for d in prefs.devices:d.use=d.type=='OPTIX'
  if any(d.use for d in prefs.devices):sc.cycles.device='GPU'
 except:pass
 sc.world=b.data.worlds.new('Diffuse dome');sc.world.use_nodes=True
 bg=sc.world.node_tree.nodes.get('Background');bg.inputs[0].default_value=(1,1,1,1);bg.inputs[1].default_value=1.19
 sc.view_settings.view_transform='Standard';sc.render.film_transparent=True
 sc.render.image_settings.file_format='PNG';sc.render.image_settings.color_mode='RGBA'
 sc.render.resolution_x=sc.render.resolution_y=896;sc.render.resolution_percentage=100
 for ob in sc.objects:ob.hide_render=True
 b.ops.object.camera_add();cam=b.context.object;sc.camera=cam;cam.data.type='ORTHO'
 for region,scale in [('FurFace',2.64),('FurBody',3.45)]:
  mesh=b.data.objects[region];hair=b.data.objects['Groom_'+region]
  for ob in [mesh,hair]:
   for mod in ob.modifiers:mod.show_render=False;mod.show_viewport=False
  mesh.parent=None;mesh.matrix_world=Matrix.Identity(4);mesh.hide_render=hair.hide_render=False
  cam.data.ortho_scale=scale
  views=[('front',(0,-6,0),(0,0,1)),('side',(6,0,0),(0,0,1)),('top',(0,0,6),(0,1,0)),('back',(0,6,0),(0,0,1))]
  for title,pos,up in views:
   if region=='FurBody' and title not in ('side','top'):continue
   z=Vector(pos).normalized();x=Vector(up).cross(z)
   cam.matrix_world=Matrix.Translation(Vector(pos))@Matrix([x,Vector(up),z]).transposed().to_4x4()
   sc.render.filepath=os.path.join(base,'..','..','bakes',id+region+title+'.png')
   b.ops.render.render(write_still=True)
  mesh.hide_render=hair.hide_render=True

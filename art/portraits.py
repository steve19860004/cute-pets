import bpy as b,os,sys
from mathutils import Vector
for id in sys.argv[sys.argv.index('--')+1:]:
 b.ops.wm.open_mainfile(filepath=os.path.abspath('art/'+id+'.blend'))
 sc=b.context.scene
 sc.render.engine='CYCLES';sc.cycles.samples=24;sc.cycles.use_denoising=True;sc.cycles.max_bounces=4
 prefs=b.context.preferences.addons['cycles'].preferences
 prefs.compute_device_type='OPTIX';prefs.get_devices()
 for d in prefs.devices:d.use=d.type=='OPTIX'
 sc.cycles.device='GPU' if any(d.use for d in prefs.devices) else 'CPU'
 print('DEVICE',sc.cycles.device)
 sc.render.resolution_x=sc.render.resolution_y=900;sc.render.resolution_percentage=100
 sc.world=b.data.worlds.new('Daylight');sc.world.use_nodes=True
 sc.world.node_tree.nodes.get('Background').inputs[0].default_value=(.52,.617,.74,1)
 sc.world.node_tree.nodes.get('Background').inputs[1].default_value=.48
 sc.view_settings.view_transform='AgX';sc.view_settings.look='AgX - Medium High Contrast'
 def aim(o,t):o.rotation_euler=(Vector(t)-o.location).to_track_quat('-Z','Y').to_euler()
 target=(0,0,1.36 if id!='mouse' else .947)
 b.ops.object.camera_add(location=(5.32,-8.17,3.64))
 cam=b.context.object;sc.camera=cam;cam.data.clip_end=1500;cam.data.lens=93 if id=='mouse' else 81;aim(cam,target)
 b.ops.mesh.primitive_plane_add(size=1000,location=(0,0,.024))
 mat=b.data.materials.new('Stone');mat.diffuse_color=(.26,.331,.302,1);b.context.object.data.materials.append(mat)
 for pos,size,power,color in [((-3,-4,5),4.4,526,(1,.927,.826)),((1,3,4),3.2,771,(1,.883,.712)),((4,-3,2.52),3,150,(.83,.912,1))]:
  b.ops.object.light_add(type='AREA',location=pos);l=b.context.object;l.data.energy=power;l.data.shape='DISK';l.data.size=size;l.data.color=color;aim(l,target)
 sc.render.filepath=os.path.abspath('../render-'+id+'.png')
 b.ops.render.render(write_still=True)


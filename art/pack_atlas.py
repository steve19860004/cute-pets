from pathlib import Path
from PIL import Image
import io,struct,json
base=Path(__file__).resolve().parent
for pet in ['kitten','rabbit','mouse','penguin']:
 p=base.parent/'app/src/main/assets/studio/models'/(pet+'.glb')
 raw=p.read_bytes();n=int.from_bytes(raw[12:16],'little')
 doc=json.loads(raw[20:20+n]);buf=bytearray(raw[n+28:])
 if 'furAtlas' in doc['extras']:
  index=doc['extras'].pop('furAtlas');assert index==len(doc['bufferViews'])-1
  buf=buf[:doc['bufferViews'].pop()['byteOffset']]
 atlas=Image.new('RGB',(1536,2048),(128,119,107))
 for k,tag in enumerate(['Facefront','Faceside','Facetop','Faceback','Bodyside','Bodytop']):
  t=768 if k<4 else 512
  tile=Image.open(base.parent.parent/'bakes'/(pet+'Fur'+tag+'.png')).convert('RGBA').resize((t,t),Image.Resampling.LANCZOS)
  atlas.paste(tile,(k%2*t,768*(k//2)),tile)
 out=io.BytesIO();atlas.save(out,'JPEG',quality=94,subsampling=0)
 data=out.getvalue();doc['extras']['furAtlas']=len(doc['bufferViews'])
 doc['bufferViews'].append({'buffer':0,'byteOffset':len(buf),'byteLength':len(data)})
 buf.extend(data);buf.extend(b'\0'*(-len(buf)%4));doc['buffers'][0]['byteLength']=len(buf)
 h=json.dumps(doc,separators=(',',':')).encode();h+=b' '*(-len(h)%4)
 p.write_bytes(struct.pack('<4sIII4s',b'glTF',2,28+len(h)+len(buf),len(h),b'JSON')+h+struct.pack('<I4s',len(buf),b'BIN\0')+buf)
 print(pet,len(data))

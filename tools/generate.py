import json,pathlib
from xml.sax.saxutils import quoteattr
P=pathlib.Path
import os
os.chdir(P(__file__).resolve().parent)
root=P("../app/src/main")
m={l.split()[0]:l.split()[1:] for l in P('map.txt').read_text(encoding='utf-8').splitlines() if l.strip() and not l.startswith('#')} if P('map.txt').exists() else {}
f='<resources>\n';d='<resources>\n';names=[];cats=[];ids=[];seen={}
for j,g in enumerate(json.load(open('catalog.json'))):
 d+='<category title='+quoteattr(g['category'])+'/>\n'
 for n,t in g['apps']:
  a='ic_'+n.lower()
  assert (root/"res/drawable-nodpi"/(a+".png")).is_file(),a
  names.append(t);cats.append(str(j+1));ids.append('R.drawable.'+a)
  d+='<item drawable="'+a+'"/>\n'
  for pair in m.get(n,[]):
   p,c=pair.split('/')
   if c.startswith('.'):c=p+c
   key=p+'/'+c
   if key in seen:continue
   seen[key]=a
   f+='<item component="ComponentInfo{'+key+'}" drawable="'+a+'"/>\n'
for k,v in [('appfilter',f),('drawable',d)]:
 for path in ('res/xml/','assets/'):(root/(path+k+'.xml')).write_text(v+'</resources>', encoding='utf-8')
(root/'java/it/arcana/sakura/chibi/Data.java').write_text('package it.arcana.sakura.chibi; class Data {static final String[] names={'+','.join(map(json.dumps,names))+'};static final int[] cats={'+','.join(cats)+'}, ids={'+','.join(ids)+'};}')
print(len(seen),len(set(seen.values())),set(ids)-{'R.drawable.'+x for x in seen.values()})
import hashlib
rows=[]
for i,key in enumerate(ids):
 name=key.split('.')[-1]
 rows.append(dict(name=names[i],id=name,components=[k for k,v in seen.items() if v==name],sha=hashlib.sha256((root/'res/drawable-nodpi'/(name+'.png')).read_bytes()).hexdigest()))
(root/'assets/index.json').write_text(json.dumps(rows,ensure_ascii=False),encoding='utf-8')

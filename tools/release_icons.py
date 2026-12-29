"""Build the public catalog archive and Italian notes from the last icon tag."""
import subprocess as sp, hashlib, json, zipfile, re
from pathlib import Path
src=Path('app/src/main')
idx=src/'assets/index.json'
rows=json.loads(idx.read_text())
assert 0<len(rows)<=512
tags=sp.check_output(['git','tag','--list','icons-v*','--sort=-version:refname'],text=True).splitlines()
prev=next((x for x in tags if re.fullmatch(r'icons-v\d+\.\d+\.\d+',x)),None)
old=json.loads(sp.check_output(['git','show',f'{prev}:{idx}'])) if prev else []
def lookup(arr):return {x['id']:x for x in arr}
a,b=lookup(old),lookup(rows)
assert len(b)==len(rows)
if a==b:
 print('Nessuna variazione del catalogo')
 raise SystemExit
tag=prev.rsplit('.',1)[0]+'.'+str(int(prev.split('.')[-1])+1) if prev else 'icons-v1.0.0'
out=Path('build')
out.mkdir(exist_ok=True)
notes=[f'{len(rows)} icone · Linkswitch19','']
for label,values,keys in [('Aggiunte',b,b.keys()-a.keys()),('Modificate',b,{k for k in a.keys()&b.keys() if a[k]!=b[k]}),('Rimosse',a,a.keys()-b.keys())]:
 if keys:notes.extend([f'### {label} ({len(keys)})',', '.join(values[k]['name'] for k in sorted(keys)), ''])
with zipfile.ZipFile(out/f'{tag}.zip','w',zipfile.ZIP_DEFLATED) as z:
 z.write(idx,'index.json')
 for row in rows:
  assert re.fullmatch('ic_[a-z0-9_]{1,85}',row['id'])
  p=src/'res/drawable-nodpi'/(row['id']+'.png')
  assert not p.is_symlink() and hashlib.sha256(p.read_bytes()).hexdigest()==row['sha']
  z.write(p,'png/'+p.name)
(out/'notes.md').write_text('\n'.join(notes))
(out/'icons-tag').write_text(tag)
print(tag)

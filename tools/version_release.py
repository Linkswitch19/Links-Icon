"""Derive patch versions from published Git tags without writing back to main."""
from pathlib import Path
import re, subprocess, os
def git(*args):
 return subprocess.check_output(['git',*args],text=True).strip()
p=Path('app/build.gradle')
s=p.read_text()
base=re.search(r'versionName "([0-9]+\.[0-9]+)"',s)[1]
major,minor=map(int,base.split('.'))
tags=[t for t in git('tag','--list','v*').splitlines() if re.fullmatch(r'v\d+\.\d+(?:\.\d+)?',t)]
def parts(t):return tuple(map(int,(t[1:]+'.0').split('.')[:3]))
latest=max(tags,key=parts) if tags else None
patch=0
requested=os.getenv('REQUESTED_VERSION','').strip()
if requested:
 if not re.fullmatch(r'[1-9][0-9]{0,4}[.](?:0|[1-9][0-9]?)(?:[.](?:0|[1-9][0-9]{0,2}))?',requested):
  raise SystemExit('Versione non valida')
 major,minor,patch=parts('v'+requested)
 if (major,minor)<tuple(map(int,base.split('.'))) or (latest and (major,minor,patch)<=parts(latest)):
  raise SystemExit('Scegli una versione successiva a quella pubblicata e almeno pari alla base')
elif latest:
 m,n,z=parts(latest)
 if (major,minor)<=(m,n):
  major,minor=m,n
  if not git('diff','--name-only',latest,'HEAD','--','app/src/main/res/drawable-nodpi','tools/catalog.json','tools/map.txt','tools/generate.py','app/src/main/java','app/src/main/AndroidManifest.xml','app/build.gradle','app/src/main/assets/prompt.txt',':(exclude)**/Data.java'):
   print('Nessuna modifica da pubblicare')
   raise SystemExit
  patch=z+1
if patch>=1000 or minor>=100:raise SystemExit('Incrementare la versione principale')
version=requested or (f'{major}.{minor}'+('.'+str(patch) if patch else ''))
code=major*100000+minor*1000+patch-90000
if not 0<code<2100000000:raise SystemExit('versionCode fuori intervallo')
s=re.sub(r'versionCode \d+',f'versionCode {code}',s).replace(f'versionName "{base}"',f'versionName "{version}"')
p.write_text(s)
with open(os.environ['GITHUB_ENV'],'a') as f:print('VERSION='+version,file=f)
with open(os.environ['GITHUB_OUTPUT'],'a') as f:print('build=yes',file=f)

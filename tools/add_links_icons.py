"""Merge bundled artwork without replacing existing app mappings or user icons."""
import json
from pathlib import Path
root=Path(__file__).resolve().parent
catalog=root/'catalog.json'
mapping=root/'map.txt'
groups=json.loads(catalog.read_text())
names={a[0].lower() for g in groups for a in g['apps']}
for key,label in [('links_icon','Links Icon'),('cartella','Cartella'),('all_apps','Tutte le app')]:
    if key not in names:
        groups[0]['apps'].append([key,label])
        names.add(key)
if len(names)>512: raise SystemExit('Catalogo pieno')
lines=mapping.read_text().splitlines()
component='it.linkswitch19.linksicon/it.arcana.sakura.chibi.Gallery'
if not any(component in line.split()[1:] for line in lines):
    lines.append('links_icon '+component)
catalog.write_text(json.dumps(groups,indent=2,ensure_ascii=False)+'\n')
mapping.write_text('\n'.join(lines)+'\n')

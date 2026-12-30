import json
from pathlib import Path
root=Path(__file__).parent
catalog=root/'catalog.json'
mapping=root/'map.txt'
groups=json.loads(catalog.read_text())
lines=mapping.read_text().splitlines()
for name,category,pkg,classes in [
 ('Teams','Social','com.microsoft.teams',['com.microsoft.skype.teams.Launcher','com.microsoft.skype.teams.views.activities.MainActivity']),
 ('Twitch','Multimedia','tv.twitch.android.app',['tv.twitch.android.apps.TwitchActivity','tv.twitch.android.app.core.LandingActivity'])]:
    key=next((k for g in groups for k,n in g['apps'] if k.lower()==name.lower()),None)
    if not key:
        key=name.lower()
        next(g for g in groups if g['category'].startswith(category))['apps'].append([key,name])
    parts=[pkg+'/'+c for c in classes]
    existing={c for l in lines for c in l.split()[1:]}
    missing=[c for c in parts if c not in existing]
    if missing:
        row=next((i for i,l in enumerate(lines) if l.split()[:1]==[key]),None)
        if row is None: lines.append(' '.join([key]+missing))
        else: lines[row]+=' '+' '.join(missing)
catalog.write_text(json.dumps(groups,indent=2,ensure_ascii=False)+'\n')
mapping.write_text('\n'.join(lines)+'\n')

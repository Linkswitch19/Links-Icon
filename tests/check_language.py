from pathlib import Path
from xml.etree import ElementTree as ET
import re
main=Path('app/src/main')
def strings(folder):
    nodes=ET.parse(main/'res'/folder/'links.xml').getroot()
    entries={n.attrib['name']:n.text for n in nodes}
    assert len(entries)==len(nodes) and all(entries.values())
    return entries
it,en=strings('values'),strings('values-en')
assert it.keys()==en.keys()
src=main/'java/it/arcana/sakura/chibi'
for path in src.glob('*.java'):
    assert set(re.findall(r'R\.string\.(li_\w+)',path.read_text()))<=it.keys()
gallery=(src/'Gallery.java').read_text()
update=gallery.split('void updatePack(){')[1].split('protected void onResume')[0]
assert 'PackProgress.class' in update and 'Studio.class' not in update
assert 'PackProgress' in (main/'AndroidManifest.xml').read_text()
print('OK',len(it),'IT/EN resources and update destination')

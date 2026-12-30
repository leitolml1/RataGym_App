"""Package a compact Spanish subset of open-exercises-3d 1.2.0."""
from pathlib import Path
import os
import json
import shutil

root = Path(__file__).resolve().parents[1]
build = Path(os.environ.get('RATAGYM_BUILD',root / 'build'))
source = build / 'open-exercises-3d'
assets = build / 'assets'
assets.mkdir(parents=True, exist_ok=True)

def data(name):
    return json.loads((source / 'data' / name).read_text(encoding='utf8'))

vocab = data('vocabulary.json')
def labels(x, field):
    return ', '.join(vocab[field][k]['es'] for k in x)

catalog = []
for x in data('exercises.json')['exercises']:
    im = x.get('images') or {}
    row = dict(id=x['id'], name=x['name']['es'], alias=x['name']['en'],
               steps=x['steps'].get('es', []), hold=x.get('hold', False),
               region=labels(x['region'], 'region'),
               muscles=labels(x['muscles']['primary'], 'muscles'),
               secondary=labels(x['muscles']['secondary'], 'muscles'),
               equipment=labels(x['equipment'], 'equipment'),
               animation=bool(im.get('animation')),
               credits={k: x['provenance'].get(k, {}).get('es', {}) for k in ['name','steps']})
    for key, file in [('thumb', im.get('thumb')), ('preview', im.get('animation') or im.get('still') or im.get('card'))]:
        if file:
            target = assets / file
            target.parent.mkdir(exist_ok=True, parents=True)
            if not target.exists() or target.stat().st_size != (source/file).stat().st_size:
                shutil.copyfile(source / file, target)
            row[key] = file
    catalog.append(row)

for name in ['LICENSE','AUTHORS.md','SOURCES.md']:
    shutil.copyfile(source/name, assets/name)
shutil.copytree(source/'LICENSES', assets/'LICENSES', dirs_exist_ok=True)
for key in ['everkinetic-42','wger-91','everkinetic-485']:
    shutil.copyfile(source/'images'/key/'start.webp', assets/(key+'.webp'))
assert len(catalog) == 549 and sum(r['animation'] for r in catalog) == 514
(assets/'exercises.json').write_text(json.dumps(catalog,ensure_ascii=False,separators=(',',':')),encoding='utf8')
print(f'{len(catalog)} exercises, {sum(r["animation"] for r in catalog)} animations')

import json
import sys
from pathlib import Path
from zipfile import ZipFile, ZIP_DEFLATED, ZIP_STORED

build = Path(sys.argv[1])
assets = build / 'assets'
with ZipFile(build / 'unsigned.apk', 'a') as apk:
    for file in sorted(assets.rglob('*')):
        if file.is_file():
            apk.write(file, file.relative_to(build).as_posix(),
                      ZIP_STORED if file.suffix == '.webp' else ZIP_DEFLATED)
    for row in json.loads((assets / 'exercises.json').read_text(encoding='utf8')):
        for key in ('thumb', 'preview'):
            if key in row:
                assert apk.getinfo('assets/' + row[key]).file_size > 0

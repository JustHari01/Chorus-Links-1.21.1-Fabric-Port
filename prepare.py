import hashlib
import io
from pathlib import Path
import urllib.request
import zipfile

url = "https://cdn.modrinth.com/data/K01OU20C/versions/nLsCe2VD/cardinal-components-api-6.1.3.jar"
with urllib.request.urlopen(url, timeout=60) as response:
    content = response.read()
if hashlib.sha256(content).hexdigest() != "302a8a4bc2e34cbffaf61af75ab5de47c06bfa159436665870ae61092b0f69a2":
    raise ValueError("Unexpected Cardinal Components API digest")
libs = Path(__file__).parent / "libs"
libs.mkdir(exist_ok=True)
with zipfile.ZipFile(io.BytesIO(content)) as archive:
    for module in ["base", "world"]:
        name = f"cardinal-components-{module}-6.1.3.jar"
        entry, = [n for n in archive.namelist() if n.endswith("/" + name)]
        (libs / name).write_bytes(archive.read(entry))

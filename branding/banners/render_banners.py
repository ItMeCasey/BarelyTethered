import os
import subprocess
from PIL import Image

HERE = os.path.dirname(os.path.abspath(__file__))
HTML = os.path.join(HERE, "banners.html")
SHOT = os.path.join(HERE, "_full.png")

CHROME_PATHS = [
    r"C:\Program Files\Google\Chrome\Application\chrome.exe",
    r"C:\Program Files (x86)\Google\Chrome\Application\chrome.exe",
    r"C:\Program Files (x86)\Microsoft\Edge\Application\msedge.exe",
]
chrome = next((p for p in CHROME_PATHS if os.path.exists(p)), None)
if not chrome:
    raise RuntimeError("Chrome/Edge not found for banner rendering")

subprocess.run([
    chrome, "--headless=new", "--disable-gpu", "--hide-scrollbars",
    f"--screenshot={SHOT}", "--window-size=1280,1040", f"file:///{HTML.replace(os.sep, '/')}"
], check=True)

img = Image.open(SHOT)
img.crop((0, 0, 1200, 400)).save(os.path.join(HERE, "banner_curseforge.png"))
img.crop((0, 400, 1280, 1040)).save(os.path.join(HERE, "banner_github.png"))
os.remove(SHOT)
print("Rendered banner_curseforge.png and banner_github.png")

"""Reuse the dev.9 DEX fixture with the new filled-shape contract."""
from pathlib import Path
import subprocess
import sys
import tempfile

base = Path(__file__).resolve().parents[2] / 'v2.6.4-dev.9/controls/tests'
driver = (base / 'run.py').read_text()
cases = (base / 'Cases.java').read_text()
assert cases.count('dots==1') == 2
driver = driver.replace('void setStyle(Style x){}', 'Style mode;public void setStyle(Style x){mode=x;}')
driver = driver.replace('public float corner,', 'public boolean filled; public float corner,')
driver = driver.replace('corner=e;', 'filled=p.mode==Paint.Style.FILL;corner=e;')
cases = cases.replace('c.dots==1', 'c.dots==0&&c.filled')
cases = cases.replace('d.dots==1', 'd.dots==0&&d.filled&&d.corner>=3.9f&&d.corner<=13.61f')
cases = cases.replace('c.lines==3', 'c.lines==3&&!c.filled')
with tempfile.TemporaryDirectory() as temp:
    root = Path(temp)
    (root/'run.py').write_text(driver)
    (root/'Cases.java').write_text(cases)
    subprocess.run([sys.executable, '-B', root/'run.py', *sys.argv[1:]], check=True)

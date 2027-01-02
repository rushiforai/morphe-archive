"""Run the embedded document style on a local page in headless Chrome."""
from pathlib import Path
from tempfile import TemporaryDirectory
import shutil
import subprocess

source = Path("patches/src/main/kotlin/cv/nguoiquanli/nqlpatches/patches/botslab/WebStyle.kt")
style = source.read_text().split('"""')[1]
chrome = shutil.which("google-chrome") or shutil.which("chromium")
fixture = """
<!doctype html><meta charset="utf-8">
<body style="background:white;color:#333">
<header style="background:white">Guide</header>
<button style="background:#00cac4;color:white">Submit</button>
<img id="paper"><img id="photo"><video></video>
<script>
for (const img of document.images) {
    const canvas=document.createElement('canvas');
    canvas.width=500;
    canvas.height=250;
    const ctx=canvas.getContext('2d');
    ctx.fillStyle=img.id==='paper'?'white':'#acd';
    ctx.fillRect(0,0,500,250);
    ctx.fillStyle='#555';
    ctx.fillRect(0,80,380,10);
    img.src=canvas.toDataURL();
}
async function test() {
    function apply() { __SCRIPT__ }
    const field=document.createElement('input');
    field.type='password';
    document.body.append(field);
    apply();
    if (document.documentElement.hasAttribute('data-nql-dark')) throw Error('password field');
    field.remove();
    apply();
    apply();
    document.body.insertAdjacentHTML('beforeend','<div style="background:white;color:#333">More</div>');
    await Promise.resolve();
    const css=selector=>getComputedStyle(document.querySelector(selector));
    const checks=[
        document.querySelectorAll('style').length===1,
        css('body').backgroundColor==='__BASE__',
        css('header').backgroundColor==='__CARD__',
        css('div').backgroundColor==='__CARD__',
        css('div').color==='rgb(245, 245, 245)',
        css('#paper').filter.includes('invert'),
        css('#photo').filter==='none',
        css('video').filter==='none',
        css('button').backgroundColor==='rgb(0, 202, 196)'
    ];
    document.title=checks.every(Boolean)?'PASS':JSON.stringify(checks);
}
window.addEventListener('load', () => test().catch(e=>document.title=String(e)));
</script>
"""
with TemporaryDirectory() as tmp:
    page = Path(tmp)/"guide.html"
    for theme, base, card in [(1, 0, 22), (2, 22, 33)]:
        page.write_text(fixture.replace("__SCRIPT__", style.replace("__THEME__", str(theme)))
                        .replace("__BASE__", f"rgb({base}, {base}, {base})")
                        .replace("__CARD__", f"rgb({card}, {card}, {card})"))
        result = subprocess.run([chrome, "--headless", "--disable-gpu", "--disable-background-networking",
                                 "--user-data-dir="+tmp+"/profile"+str(theme),
                                 "--dump-dom", page.as_uri()], capture_output=True, timeout=45, text=True, check=True)
        assert "<title>PASS</title>" in result.stdout, result.stdout[:400]
        print("WebView theme", theme, "OK")

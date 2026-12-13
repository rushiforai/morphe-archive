import math, os, sys
out = sys.argv[1]
os.makedirs(out, exist_ok=True)

FONT = "'Google Sans Flex','Google Sans','Roboto Flex',Roboto,'Segoe UI',system-ui,-apple-system,sans-serif"
SCHEMES = {
  "light": dict(bg="#FEF7FF", surf="#F3EDF7", high="#ECE6F0", primary="#6750A4", onPrimary="#FFFFFF",
                pc="#EADDFF", onPc="#4F378B", sc="#E8DEF8", onSc="#4A4458", tc="#FFD8E4", onTc="#633B48",
                tertiary="#7D5260", burst="#CCC2DC", on="#1D1B20", onVar="#49454F", outline="#79747E"),
  "dark":  dict(bg="#141218", surf="#211F26", high="#2B2930", primary="#D0BCFF", onPrimary="#381E72",
                pc="#4F378B", onPc="#EADDFF", sc="#4A4458", onSc="#E8DEF8", tc="#633B48", onTc="#FFD8E4",
                tertiary="#EFB8C8", burst="#4A4458", on="#E6E0E9", onVar="#CAC4D0", outline="#938F99"),
}

def polar(cx, cy, R, amp, n, rot=0.0, steps=720):
    pts = []
    for i in range(steps):
        t = 2*math.pi*i/steps
        r = R + amp*math.cos(n*(t - rot))
        pts.append(f"{cx + r*math.cos(t):.2f},{cy + r*math.sin(t):.2f}")
    return "M" + " L".join(pts) + " Z"

def cookie(cx, cy, R, n=12, rot=0.0):   return polar(cx, cy, R, R*0.075, n, rot)
def clover(cx, cy, R, rot=0.0):          return polar(cx, cy, R*0.80, R*0.20, 4, rot)
def burst(cx, cy, R, rot=0.0):           return polar(cx, cy, R*0.90, R*0.10, 10, rot)
def sunny(cx, cy, R, rot=0.0):           return polar(cx, cy, R*0.92, R*0.08, 8, rot)
def flower(cx, cy, R, rot=0.0):          return polar(cx, cy, R*0.82, R*0.18, 6, rot)

def svg(w, h, body, title):
    return (f'<svg xmlns="http://www.w3.org/2000/svg" width="{w}" height="{h}" viewBox="0 0 {w} {h}" '
            f'role="img" aria-label="{title}"><title>{title}</title>{body}</svg>\n')

def write(name, data):
    with open(os.path.join(out, name), "w") as f: f.write(data)

for mode, c in SCHEMES.items():
    W, H = 1280, 400
    b = []
    b.append(f'<defs><clipPath id="card"><rect width="{W}" height="{H}" rx="56"/></clipPath></defs>')
    b.append(f'<g clip-path="url(#card)"><rect width="{W}" height="{H}" fill="{c["surf"]}"/>')
    # expressive shapes, right side
    b.append(f'<path d="{cookie(1095, 175, 205, 12)}" fill="{c["pc"]}"/>')
    b.append(f'<path d="{clover(905, 330, 118, math.radians(20))}" fill="{c["tc"]}"/>')
    b.append(f'<path d="{burst(1215, 370, 92, 0.2)}" fill="{c["burst"]}"/>')
    b.append(f'<rect x="1000" y="40" width="150" height="56" rx="28" fill="{c["primary"]}" transform="rotate(-18 1075 68)"/>')
    b.append(f'<circle cx="1095" cy="185" r="62" fill="{c["primary"]}"/>')
    # puzzle-ish plus in the middle of the cookie
    b.append(f'<path d="M1095 160 V210 M1070 185 H1120" stroke="{c["onPrimary"]}" stroke-width="12" stroke-linecap="round"/>')
    b.append('</g>')
    # text, left side
    b.append(f'<rect x="72" y="70" width="236" height="44" rx="22" fill="{c["sc"]}"/>')
    b.append(f'<text x="190" y="99" text-anchor="middle" font-family="{FONT}" font-size="18" font-weight="700" letter-spacing="2" fill="{c["onSc"]}">MORPHE PATCHES</text>')
    b.append(f'<text x="68" y="200" font-family="{FONT}" font-size="80" font-weight="800" letter-spacing="-1.5" fill="{c["on"]}">Crazy Erudite</text>')
    b.append(f'<text x="68" y="282" font-family="{FONT}" font-size="80" font-weight="800" letter-spacing="-1.5" fill="{c["primary"]}">Patches</text>')
    b.append(f'<text x="72" y="340" font-family="{FONT}" font-size="24" font-weight="500" fill="{c["onVar"]}">TikTok is bloated. Settings is full. Morphe is fuel.</text>')
    write(f"banner-{mode}.svg", svg(W, H, "".join(b), "Crazy Erudite Patches"))

    # compact banner for phones: taller card, shapes on top, bigger type
    W, H = 720, 520
    b = []
    b.append(f'<defs><clipPath id="card"><rect width="{W}" height="{H}" rx="48"/></clipPath></defs>')
    b.append(f'<g clip-path="url(#card)"><rect width="{W}" height="{H}" fill="{c["surf"]}"/>')
    b.append(f'<path d="{cookie(600, 92, 150, 12)}" fill="{c["pc"]}"/>')
    b.append(f'<path d="{clover(415, -8, 86, math.radians(20))}" fill="{c["tc"]}"/>')
    b.append(f'<path d="{burst(706, 262, 70, 0.2)}" fill="{c["burst"]}"/>')
    b.append(f'<rect x="512" y="10" width="112" height="42" rx="21" fill="{c["primary"]}" transform="rotate(-18 568 31)"/>')
    b.append(f'<circle cx="600" cy="110" r="48" fill="{c["primary"]}"/>')
    b.append(f'<path d="M600 90 V130 M580 110 H620" stroke="{c["onPrimary"]}" stroke-width="10" stroke-linecap="round"/>')
    b.append('</g>')
    b.append(f'<rect x="56" y="56" width="252" height="48" rx="24" fill="{c["sc"]}"/>')
    b.append(f'<text x="182" y="88" text-anchor="middle" font-family="{FONT}" font-size="20" font-weight="700" letter-spacing="2" fill="{c["onSc"]}">MORPHE PATCHES</text>')
    b.append(f'<text x="52" y="292" font-family="{FONT}" font-size="84" font-weight="800" letter-spacing="-1.5" fill="{c["on"]}">Crazy Erudite</text>')
    b.append(f'<text x="52" y="378" font-family="{FONT}" font-size="84" font-weight="800" letter-spacing="-1.5" fill="{c["primary"]}">Patches</text>')
    b.append(f'<text x="56" y="436" font-family="{FONT}" font-size="30" font-weight="500" fill="{c["onVar"]}">TikTok is bloated. Settings is full.</text>')
    b.append(f'<text x="56" y="474" font-family="{FONT}" font-size="30" font-weight="500" fill="{c["onVar"]}">Morphe is fuel.</text>')
    write(f"banner-compact-{mode}.svg", svg(W, H, "".join(b), "Crazy Erudite Patches"))

    # buttons
    def button(name, label, w, fill, fg, icon, outline=None):
        h = 64
        bb = [f'<rect x="1" y="1" width="{w-2}" height="{h-2}" rx="{(h-2)/2}" fill="{fill}"' +
              (f' stroke="{outline}" stroke-width="2"' if outline else '') + '/>']
        bb.append(icon(36, 32, fg))
        bb.append(f'<text x="62" y="41" font-family="{FONT}" font-size="22" font-weight="700" fill="{fg}">{label}</text>')
        write(f"{name}-{mode}.svg", svg(w, h, "".join(bb), label))
    plus = lambda x, y, col: f'<path d="M{x} {y-10} V{y+10} M{x-10} {y} H{x+10}" stroke="{col}" stroke-width="4" stroke-linecap="round"/>'
    down = lambda x, y, col: f'<path d="M{x} {y-11} V{y+6} M{x-8} {y-1} L{x} {y+7} L{x+8} {y-1} M{x-10} {y+12} H{x+10}" stroke="{col}" stroke-width="4" stroke-linecap="round" stroke-linejoin="round" fill="none"/>'
    bug = lambda x, y, col: f'<path d="{sunny(x, y, 11)}" fill="none" stroke="{col}" stroke-width="3.5"/>'
    button("btn-add", "Add to Morphe", 256, c["primary"], c["onPrimary"], plus)
    button("btn-releases", "Download .mpp", 262, c["sc"], c["onSc"], down)
    button("btn-issue", "Report a bug", 236, "none", c["primary"], bug, outline=c["outline"])

    # wavy divider with a stop dot (like the M3 Expressive wavy progress indicator)
    W2, H2 = 1280, 32
    amp, wl, y0, end = 6, 44, 16, 1240
    pts = [f"{x},{y0 + amp*math.sin(2*math.pi*x/wl):.2f}" for x in range(8, end+1, 2)]
    d = "M" + " L".join(pts)
    body = (f'<path d="{d}" fill="none" stroke="{c["primary"]}" stroke-width="6" stroke-linecap="round" stroke-linejoin="round"/>'
            f'<circle cx="1266" cy="{y0}" r="6" fill="{c["primary"]}"/>')
    write(f"divider-{mode}.svg", svg(W2, H2, body, ""))

# heading icons: mid tones that read on light and dark pages
ICONS = {
  "about":   (lambda: cookie(16, 16, 14, 9), "#8B6FE0"),
  "use":     (lambda: clover(16, 16, 15, math.radians(45)), "#D9638A"),
  "patches": (lambda: burst(16, 16, 15), "#2E9C8F"),
  "todo":    (lambda: sunny(16, 16, 15), "#D9902B"),
  "notes":   (lambda: flower(16, 16, 15), "#8B6FE0"),
  "build":   (lambda: cookie(16, 16, 14, 6), "#2E9C8F"),
  "license": (lambda: clover(16, 16, 15), "#D9638A"),
}
for k, (f, col) in ICONS.items():
    write(f"icon-{k}.svg", svg(32, 32, f'<path d="{f()}" fill="{col}"/>', ""))
print(sorted(os.listdir(out)))

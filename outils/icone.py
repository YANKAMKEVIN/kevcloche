#!/usr/bin/env python3
"""Icône, écran de démarrage et visuels de Ça cloche, dessinés en SVG puis rendus par Chromium.

    python3 outils/icone.py     # régénère les icônes Android et iOS (déterministe)

L'icône est la tête de Jaco, le perroquet gris moqueur (le même dessin que dans le jeu, voir
ui/components/Mascot.kt) : pas de texte, lisible à 48 px. `--saison` n'est pas une option : la
variante de fin d'année (bonnet rouge) est rendue à côté, dans vitrine/, prête à être échangée.
"""
import json
import pathlib
import subprocess
import tempfile

from PIL import Image

ROOT = pathlib.Path(__file__).resolve().parent.parent
RES = ROOT / "androidApp/src/main/res"
IOS = ROOT / "iosApp/iosApp/Assets.xcassets"
VITRINE = ROOT / "vitrine"

INK = "#3A2414"
GREY = "#9FA3A6"
GREY_DARK = "#73787C"
GREY_LIGHT = "#C4C7C9"
BELLY = "#B3B6B8"
MASK = "#F2F0EA"
IRIS = "#F3E9A8"
BEAK = "#3D3836"
BEAK_LIGHT = "#6A6360"
TONGUE = "#8A4D4A"
TAIL = "#D2322B"
GOLD = "#F2B33D"
GOLD_DEEP = "#B97A0E"
SANTA = "#C8202B"
ACTION = "#19692F"
ACTION_LIGHT = "#3FA35E"


def ovale(cx: float, cy: float, w: float, h: float, fill: str, extra: str = "") -> str:
    return f'<ellipse cx="{cx}" cy="{cy}" rx="{w / 2}" ry="{h / 2}" fill="{fill}"{extra}/>'


def poly(fill: str, *xy: float) -> str:
    pts = " ".join(f"{xy[i]},{xy[i + 1]}" for i in range(0, len(xy), 2))
    return f'<polygon points="{pts}" fill="{fill}"/>'


def jaco(saison: bool = False) -> str:
    """Jaco dans un repère de 100 x 100 (mêmes cotes que Mascot.kt, humeur contente, bec entrouvert)."""
    parts = [
        poly(INK, 40, 76, 60, 76, 58, 97, 42, 97),
        poly(TAIL, 42, 77, 58, 77, 56.4, 95.6, 43.6, 95.6),
        ovale(50, 62, 39, 44, INK),
        ovale(50, 62, 36, 41, GREY),
        ovale(50, 67, 22, 28, BELLY),
    ]
    for row in range(3):
        y = 58 + row * 7
        for k in (-1, 0, 1):
            x = 50 + k * 6 + (row % 2) * 3
            parts.append(f'<path d="M{x - 3} {y}Q{x} {y + 3} {x + 3} {y}" stroke="{GREY_DARK}" stroke-width=".9" fill="none"/>')
    for side in (-1, 1):
        x = 50 + side * 17
        parts += [ovale(x, 64, 13, 28, INK), ovale(x, 64, 10.6, 25.6, GREY_DARK)]
    parts += [
        ovale(50, 31, 36, 34, INK),
        ovale(50, 31, 33, 31, GREY),
        ovale(50, 24, 22, 11, GREY_LIGHT),
        ovale(54, 31, 17, 15, MASK),
        ovale(54, 30.5, 8.4, 8.4, INK),
        ovale(54, 30.5, 6.6, 6.6, IRIS),
        ovale(54, 30.5, 3.4, 3.4, INK),
        ovale(53.2, 29.3, 1.4, 1.4, "#fff"),
    ]
    x, o = 62, 1.2
    parts += [
        poly(INK, x - 2.2, 37, x + 6.4, 37.6 + o * 0.4, x + 3.6, 43.4 + o, x - 1.6, 42.4 + o),
        poly(BEAK, x - 1, 38, x + 5, 38.4 + o * 0.4, x + 3, 42.2 + o, x - 0.8, 41.4 + o),
        ovale(x + 1.6, 39 + o * 0.5, 3.6, 1.6 + o * 0.3, TONGUE),
        poly(INK, x - 3, 28, x + 5, 27.4, x + 10.4, 31, x + 11.4, 37.4, x + 9, 44, x + 7.2, 38.6, x + 3, 37.6, x - 2.6, 38.4),
        poly(BEAK, x - 1.6, 29.4, x + 4.8, 28.9, x + 9.2, 31.8, x + 10, 37.2, x + 9, 41.4, x + 6.6, 37.4, x + 2.6, 36.4, x - 1.4, 37),
        f'<path d="M{x + 1.4} 30.6L{x + 6.6} 31.2" stroke="{BEAK_LIGHT}" stroke-width="1" stroke-linecap="round"/>',
        ovale(x - 2.4, 31, 2.6, 2.2, GREY_LIGHT),
    ]
    if saison:
        # Bonnet rouge de fin d'année, pompon blanc qui retombe derrière la tête.
        parts += [
            '<path d="M34 22Q40 4 60 10Q50 12 44 20Z" fill="#7A1218"/>',
            f'<path d="M35 22Q41 6 58 11Q50 13 45 21Z" fill="{SANTA}"/>',
            ovale(59, 11, 6, 6, "#fff"),
            '<path d="M32 23Q44 15 58 15" stroke="#fff" stroke-width="5.5" fill="none" stroke-linecap="round"/>',
        ]
    else:
        # Une clochette d'or pendue au cou : l'objet du jeu.
        parts += [
            f'<path d="M45 46Q50 49 55 46" stroke="{GOLD_DEEP}" stroke-width="1.2" fill="none"/>',
            f'<path d="M46 55Q46 48 50 48Q54 48 54 55L55.5 57H44.5Z" fill="{GOLD}" stroke="{INK}" stroke-width="1"/>',
            ovale(50, 58, 2.4, 2.4, GOLD_DEEP),
        ]
    return "".join(parts)


def visage(saison: bool = False) -> str:
    """La tête et le haut du corps de Jaco, recadrés pour rester lisibles à 48 px."""
    return f'<g transform="translate(50 50) scale(1.45) translate(-53 -40)">{jaco(saison)}</g>'


def fond(shape: str) -> str:
    """Fond vert perroquet (la couleur d'action) en dégradé, avec un halo clair derrière Jaco."""
    return (
        '<defs><radialGradient id="g" cx="50%" cy="42%" r="70%">'
        f'<stop offset="0" stop-color="{ACTION_LIGHT}"/><stop offset="1" stop-color="{ACTION}"/></radialGradient></defs>'
        + shape
    )


def svg(inner: str) -> str:
    return f'<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 100 100">{inner}</svg>'


def pose(scale: float, saison: bool = False, dy: float = 0.0) -> str:
    """Jaco centré, à l'échelle [scale] du canevas."""
    off = 50 * (1 - scale)
    return f'<g transform="translate({off} {off + dy}) scale({scale})">{visage(saison)}</g>'


def icone(saison: bool = False) -> str:
    return svg(fond('<rect width="100" height="100" rx="22" fill="url(#g)"/>') + pose(0.86, saison, 1.5))


def premier_plan() -> str:
    """Icône adaptative : Jaco dans la zone sûre (66 % du canevas), fond fourni par le système."""
    return svg(pose(0.56, dy=0.8))


def arriere_plan() -> str:
    return svg(fond('<rect width="100" height="100" fill="url(#g)"/>'))


def demarrage() -> str:
    """Écran de démarrage du système : Jaco seul, dans le disque central du canevas."""
    return svg(pose(0.5, dy=0.8))


def plein(inner_scale: float = 0.78) -> str:
    """Icône iOS : carré plein (le système arrondit les coins)."""
    return svg(fond('<rect width="100" height="100" fill="url(#g)"/>') + pose(inner_scale, dy=1.5))


def rendre(jobs: list[tuple[str, int, pathlib.Path]]) -> None:
    with tempfile.TemporaryDirectory() as tmp:
        plan = []
        for i, (markup, size, out) in enumerate(jobs):
            plan.append({"svg": markup, "taille": size, "sortie": f"{tmp}/{i}.png"})
        spec = pathlib.Path(tmp) / "travaux.json"
        spec.write_text(json.dumps(plan))
        subprocess.run(["node", str(ROOT / "outils/rendre.js"), str(spec)], check=True)
        for i, (_, _, out) in enumerate(jobs):
            out.parent.mkdir(parents=True, exist_ok=True)
            image = Image.open(f"{tmp}/{i}.png").convert("RGBA")
            if out.suffix == ".webp":
                image.save(out, "WEBP", quality=92, method=6)
            elif out.name.startswith("AppIcon"):
                flat = Image.new("RGB", image.size, ACTION)
                flat.paste(image, mask=image.split()[3])
                flat.save(out, "PNG", optimize=True)
            else:
                image.save(out, "PNG", optimize=True)


DENSITIES = {"mdpi": 1, "hdpi": 1.5, "xhdpi": 2, "xxhdpi": 3, "xxxhdpi": 4}

if __name__ == "__main__":
    jobs = []
    for name, k in DENSITIES.items():
        jobs.append((premier_plan(), round(108 * k), RES / f"mipmap-{name}/ic_launcher_foreground.webp"))
        jobs.append((demarrage(), round(288 * k), RES / f"drawable-{name}/splash_icon.webp"))
    jobs.append((plein(), 1024, IOS / "AppIcon.appiconset/AppIcon-512@2x.png"))
    for i, size in enumerate((200, 400, 600), start=1):
        jobs.append((svg(pose(0.9)), size, IOS / f"Splash.imageset/splash-{i}x.png"))
    jobs.append((icone(), 512, VITRINE / "icone-512.png"))
    jobs.append((icone(), 48, VITRINE / "icone-48.png"))
    jobs.append((icone(saison=True), 512, VITRINE / "icone-saison-512.png"))
    jobs.append((icone(saison=True), 48, VITRINE / "icone-saison-48.png"))
    rendre(jobs)
    print(f"{len(jobs)} images écrites")

#!/usr/bin/env python3
"""Icône, écran de démarrage et visuels de Qui ment ?, dessinés en SVG puis rendus par Chromium.

    python3 outils/icone.py     # régénère les icônes Android et iOS (déterministe)

L'icône est le visage de Zaïna, l'inspectrice mangouste (le même dessin que dans le jeu, voir
ui/components/Mascot.kt) : pas de texte, lisible à 48 px. `--saison` ajoute la variante de fin d'année.
"""
import json
import pathlib
import subprocess
import sys
import tempfile

from PIL import Image

ROOT = pathlib.Path(__file__).resolve().parent.parent
RES = ROOT / "androidApp/src/main/res"
IOS = ROOT / "iosApp/iosApp/Assets.xcassets"
VITRINE = ROOT / "vitrine"

INK = "#3B2414"
FUR = "#B98F5F"
FUR_DARK = "#7D5A39"
MUZZLE = "#F0DDBC"
EAR = "#D9A08A"
COAT = "#D9B77A"
COAT_DARK = "#A9864B"
HAT = "#8C3B2E"
HAT_DARK = "#5E241B"
BAND = "#F2B33D"
GOLD_DEEP = "#C98712"
HOLLY_RED = "#D8262F"
ACTION = "#2D4FA3"
ACTION_LIGHT = "#5C7FD6"


def ovale(cx: float, cy: float, w: float, h: float, fill: str, extra: str = "") -> str:
    return f'<ellipse cx="{cx}" cy="{cy}" rx="{w / 2}" ry="{h / 2}" fill="{fill}"{extra}/>'


def zaina(saison: bool = False) -> str:
    """Zaïna dans un repère de 100 x 100 (mêmes cotes que Mascot.kt, humeur contente)."""
    parts = [
        f'<path d="M66 86Q92 82 88 52" stroke="{FUR}" stroke-width="9" fill="none" stroke-linecap="round"/>',
        ovale(88, 51, 9, 10, FUR_DARK),
        f'<rect x="26" y="60" width="48" height="33" rx="14" fill="{COAT_DARK}"/>',
        f'<rect x="28" y="62" width="44" height="29" rx="12" fill="{COAT}"/>',
        f'<path d="M50 63L42 78M50 63L58 78" stroke="{COAT_DARK}" stroke-width="2.2" stroke-linecap="round"/>',
        ovale(50, 63, 16, 7, "#AE1D24" if saison else MUZZLE),
        ovale(50, 82, 3.4, 3.4, "#6B4A2B"),
    ]
    for x in (27, 73):
        parts += [ovale(x, 35, 13, 11, FUR_DARK), ovale(x, 35.5, 6.5, 5.5, EAR)]
    parts += [
        ovale(50, 43, 48, 40, FUR_DARK),
        ovale(50, 43, 45, 37, FUR),
        ovale(50, 52, 26, 17, MUZZLE),
        ovale(39, 40, 15, 12, FUR_DARK),
        ovale(61, 40, 15, 12, FUR_DARK),
        ovale(50, 47.5, 8, 5.5, INK),
        ovale(48.6, 46.6, 2.4, 1.4, "#fff", ' opacity=".5"'),
    ]
    for x in (39, 61):
        parts += [ovale(x, 40, 10, 10, "#fff"), ovale(x, 40.5, 5.5, 5.5, INK), ovale(x - 1.2, 39, 1.6, 1.6, "#fff")]
    parts += [
        f'<path d="M45 53Q50 58 55 53" stroke="{INK}" stroke-width="1.8" fill="none" stroke-linecap="round"/>',
        ovale(50, 25, 50, 9, HAT_DARK),
        f'<rect x="35" y="9" width="30" height="17" rx="7" fill="{HAT}"/>',
        f'<rect x="35" y="19" width="30" height="4" fill="{"#AE1D24" if saison else BAND}"/>',
        ovale(50, 24, 46, 6, HAT),
    ]
    if saison:
        # Brin de houx piqué dans le ruban du chapeau.
        parts += [
            '<path d="M58 21q5-6 10-3q-4 1-3 5q-4-3-7-2z" fill="#1E7A45"/>',
            '<path d="M58 21q-1-7 4-9q-1 4 2 6q-4-1-6 3z" fill="#1E9450"/>',
            f'<circle cx="58" cy="21" r="1.8" fill="{HOLLY_RED}"/><circle cx="55.6" cy="22" r="1.6" fill="{HOLLY_RED}"/>',
        ]
    cx, cy, r = 78, 70, 7
    hx, hy = cx - r * 0.75, cy + r * 1.9
    parts += [
        f'<path d="M{cx - r * 0.6} {cy + r * 0.8}L{hx} {hy}" stroke="{HAT_DARK}" stroke-width="3.4" stroke-linecap="round"/>',
        ovale(hx, hy + 1, 7, 6, FUR),
        f'<circle cx="{cx}" cy="{cy}" r="{r}" fill="#fff" opacity=".45"/>',
        f'<circle cx="{cx}" cy="{cy}" r="{r}" fill="none" stroke="{GOLD_DEEP}" stroke-width="2.6"/>',
    ]
    return "".join(parts)


def visage(saison: bool = False) -> str:
    """Le visage de Zaïna (chapeau, oreilles, masque, loupe) recadré pour rester lisible à 48 px."""
    return f'<g transform="translate(50 50) scale(1.3) translate(-52 -50)">{zaina(saison)}</g>'


def fond(shape: str) -> str:
    """Fond bleu de l'action en dégradé, avec un halo clair derrière Zaïna."""
    return (
        '<defs><radialGradient id="g" cx="50%" cy="42%" r="70%">'
        f'<stop offset="0" stop-color="{ACTION_LIGHT}"/><stop offset="1" stop-color="{ACTION}"/></radialGradient></defs>'
        + shape
    )


def svg(inner: str) -> str:
    return f'<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 100 100">{inner}</svg>'


def pose(scale: float, saison: bool = False, dy: float = 0.0) -> str:
    """Zaïna centrée, à l'échelle [scale] du canevas."""
    off = 50 * (1 - scale)
    return f'<g transform="translate({off} {off + dy}) scale({scale})">{visage(saison)}</g>'


def icone(saison: bool = False) -> str:
    return svg(fond('<rect width="100" height="100" rx="22" fill="url(#g)"/>') + pose(0.86, saison, 1.5))


def premier_plan() -> str:
    """Icône adaptative : Zaïna dans la zone sûre (66 % du canevas), fond fourni par le système."""
    return svg(pose(0.56, dy=0.8))


def arriere_plan() -> str:
    return svg(fond('<rect width="100" height="100" fill="url(#g)"/>'))


def demarrage() -> str:
    """Écran de démarrage du système : Zaïna seule, dans le disque central du canevas."""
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

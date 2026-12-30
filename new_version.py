"""Ajoute une version de Minecraft (1.x) au projet Stonecutter.
Usage, à la racine du projet : python new_version.py 1.20.4
"""
import json
import re
import sys
import urllib.parse
import urllib.request
from pathlib import Path


def get(url):
    request = urllib.request.Request(url, headers={"User-Agent": "SimpleHealthBar-script"})
    with urllib.request.urlopen(request, timeout=30) as response:
        return json.load(response)


def fabric(mc):
    loader = next(v["version"] for v in get("https://meta.fabricmc.net/v2/versions/loader") if v["stable"])
    query = urllib.parse.urlencode({"game_versions": json.dumps([mc]), "loaders": '["fabric"]'})
    api = get(f"https://api.modrinth.com/v2/project/fabric-api/version?{query}")
    if not api:
        return None
    return {"fabric_loader_version": loader, "fabric_api_version": api[0]["version_number"]}


def forge(mc):
    promos = get("https://files.minecraftforge.net/net/minecraftforge/forge/promotions_slim.json")["promos"]
    build = promos.get(f"{mc}-recommended") or promos.get(f"{mc}-latest")
    if not build:
        return None
    major = build.split(".")[0]
    return {"forge_version": f"{mc}-{build}", "loader_range": f"[{major},)", "javafml_range": f"[{major},)"}


def neoforge(mc):
    parts = mc.split(".")
    patch = parts[2] if len(parts) > 2 else "0"
    # 1.21.1 -> 21.1.x, mais 26.1.2 -> 26.1.2.x
    base = f"{parts[1]}.{patch}" if parts[0] == "1" else f"{parts[0]}.{parts[1]}.{patch}"
    url = "https://maven.neoforged.net/api/maven/versions/releases/net/neoforged/neoforge"
    found = [v for v in get(url)["versions"] if v.startswith(base + ".")]
    if not found:
        return None
    stable = [v for v in found if "-" not in v]
    best = max(stable or found, key=lambda v: int(v[len(base) + 1:].split("-")[0]))
    return {"neoforge_version": best, "loader_range": f"[{base},)", "javafml_range": "[1,)"}


def main():
    if len(sys.argv) != 2 or not re.fullmatch(r"\d+\.\d+(\.\d+)?", sys.argv[1]):
        sys.exit(__doc__)
    mc = sys.argv[1]
    settings = Path("settings.gradle.kts")
    if not settings.exists():
        sys.exit("Lance le script à la racine du projet.")
    text = settings.read_text(encoding="utf-8")
    if f'mc("{mc}",' in text:
        sys.exit(f"{mc} est déjà déclarée.")

    loaders = []
    # for name, fetch in (("fabric", fabric), ("forge", forge), ("neoforge", neoforge)):
    for name, fetch in (("fabric", fabric), ("neoforge", neoforge)):
        values = fetch(mc)
        if values is None:
            print(f"{name} : aucune version trouvée pour {mc}, ignoré")
            continue
        folder = Path("versions") / f"{mc}-{name}"
        folder.mkdir(parents=True, exist_ok=True)
        lines = [f"loom.platform={name}"] + [f"{k}={v}" for k, v in values.items()]
        (folder / "gradle.properties").write_text("\n".join(lines) + "\n", encoding="utf-8")
        print(f"{name} : " + ", ".join(lines[1:]))
        loaders.append(f'"{name}"')

    if not loaders:
        sys.exit("Rien à ajouter.")
    line = f'mc("{mc}", {", ".join(loaders)})'
    text, count = re.subn(r"^([ \t]*)(vcsVersion\s*=)", rf"\1{line}\n\1\2", text, count=1, flags=re.M)
    if not count:
        sys.exit(f"Ajoute à la main dans settings.gradle.kts : {line}")
    settings.write_text(text, encoding="utf-8")
    print("settings.gradle.kts mis à jour.")


if __name__ == "__main__":
    main()

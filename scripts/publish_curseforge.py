"""Uploads every <Name>-<loader>-<mc>-<version>.jar in a folder to CurseForge, each tagged with its own versions.

Environment: CURSEFORGE_PROJECT, CF_TOKEN, RELEASE_TYPE (default release), CF_ENVIRONMENTS (default Client,Server).
"""
import glob
import json
import os
import re
import subprocess
import sys
import urllib.request

LOADERS = {"fabric": "Fabric", "neoforge": "NeoForge", "forge": "Forge"}


def changelog(version):
    try:
        text = open("CHANGELOG.md", encoding="utf-8-sig").read()
    except OSError:
        return "See the GitHub release."
    found = re.search(r"(?ms)^## [^\n]*%s\b[^\n]*\n(.*?)(?=^## |\Z)" % re.escape(version), text)
    return found.group(1).strip() if found else "See the GitHub release."


def java_for(mc):
    if mc.startswith(("1.19", "1.20")):
        return "Java 17"
    return "Java 21" if mc.startswith("1.") else "Java 25"


def main(folder):
    project = os.environ["CURSEFORGE_PROJECT"]
    token = os.environ.get("CF_TOKEN", "")
    if not token:
        print("CURSEFORGE_TOKEN not set; skipping CurseForge upload.")
        return
    request = urllib.request.Request("https://minecraft.curseforge.com/api/game/versions",
                                     headers={"X-Api-Token": token})
    versions = json.loads(urllib.request.urlopen(request).read().decode())

    def ids(type_id=None):
        other = (1, 2, 615, 68441, 75208)
        return {v["name"]: v["id"] for v in versions
                if (v.get("gameVersionTypeID") == type_id if type_id else v.get("gameVersionTypeID") not in other)}

    minecraft, java, loaders, environments = ids(), ids(2), ids(68441), ids(75208)
    jars = sorted(glob.glob(os.path.join(folder, "*.jar")))
    if not jars:
        sys.exit(f"No jars in {folder}")
    uploads = []
    # Resolve every jar first, so a version CurseForge does not know stops the run before anything is uploaded.
    for jar in jars:
        match = re.match(r"(.+)-(fabric|neoforge|forge)-([0-9.]+)-([0-9.]+)\.jar$", os.path.basename(jar))
        if not match:
            sys.exit(f"Unexpected jar name: {jar}")
        name, loader, mc, version = match.groups()
        if mc not in minecraft:
            sys.exit(f"CurseForge has no Minecraft version {mc}")
        game_versions = [minecraft[mc], loaders[LOADERS[loader]]]
        if java_for(mc) in java:
            game_versions.append(java[java_for(mc)])
        wanted = os.environ.get("CF_ENVIRONMENTS", "Client,Server").split(",")
        game_versions += [environments[e] for e in wanted if e in environments]
        uploads.append((jar, {
            "changelog": changelog(version),
            "changelogType": "markdown",
            "displayName": f"{name} {version} ({LOADERS[loader]} {mc})",
            "releaseType": os.environ.get("RELEASE_TYPE") or "release",
            "gameVersions": game_versions,
        }))
    for jar, metadata in uploads:
        subprocess.run(["curl", "-fsSL", "-X", "POST",
                        f"https://minecraft.curseforge.com/api/projects/{project}/upload-file",
                        "-H", f"X-Api-Token: {token}",
                        "--form-string", f"metadata={json.dumps(metadata)}",
                        "-F", f"file=@{jar}"], check=True)
        print("Uploaded", jar, flush=True)


if __name__ == "__main__":
    main(sys.argv[1])

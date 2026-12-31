import json, glob, urllib.request, urllib.parse, zipfile, os
files = []
for slug in ["fabric-api", "sodium"]:
    q = urllib.parse.urlencode({"game_versions": '["1.21.1"]', "loaders": '["fabric"]'})
    req = urllib.request.Request(f"https://api.modrinth.com/v2/project/{slug}/version?{q}",
                                 headers={"User-Agent": "sigma-client-build"})
    vs = json.load(urllib.request.urlopen(req))
    v = next((x for x in vs if x["version_type"] == "release"), vs[0])
    f = next((x for x in v["files"] if x["primary"]), v["files"][0])
    files.append({"path": "mods/" + f["filename"], "hashes": {k: f["hashes"][k] for k in ("sha1", "sha512")},
                  "downloads": [f["url"]], "fileSize": f["size"]})
index = {"formatVersion": 1, "game": "minecraft", "versionId": "1.0", "name": "Sigma Client",
         "files": files, "dependencies": {"minecraft": "1.21.1", "fabric-loader": "0.16.14"}}
with zipfile.ZipFile("SigmaClient.mrpack", "w") as z:
    z.writestr("modrinth.index.json", json.dumps(index))
    for jar in glob.glob("build/libs/*.jar"):
        if not jar.endswith("-sources.jar"):
            z.write(jar, "overrides/mods/" + os.path.basename(jar))

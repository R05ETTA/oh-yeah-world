"""Verify the public projects, links, viewer cache and optional RC2 parity."""
import argparse
import json
import re
from pathlib import Path
from prepare import ROOT, pack


def check_tree(file):
    source = file.read_text("utf-8")
    assert not re.search(r"(?:[A-Za-z]:[\\/]|file://|/Users/|/home/)", source), file
    doc = json.loads(source)
    assert not doc.get("reference_images"), file
    assert all(not t.get("path") and not t.get("relative_path") for t in doc["textures"])
    groups = {g["uuid"]: g for g in doc.get("groups", [])}
    elements = {c["uuid"]: c for c in doc["elements"]}
    assert len(groups) == len(doc.get("groups", [])) and len(elements) == len(doc["elements"])
    seen = set()

    def visit(node):
        key = node if isinstance(node, str) else node["uuid"]
        assert key not in seen
        seen.add(key)
        if isinstance(node, str):
            el = elements[key]
            for face in el["faces"].values():
                if face.get("texture") is not None:
                    assert 0 <= face["texture"] < len(doc["textures"])
        else:
            assert key in groups
            for child in node["children"]:
                visit(child)

    for node in doc["outliner"]:
        visit(node)
    assert seen == (groups.keys() | elements.keys()), file
    for clip in doc.get("animations", []):
        for key, track in clip["animators"].items():
            assert groups[key]["name"] == track["name"]
    print("OK", file.relative_to(ROOT))


def compare(kind, model):
    base = "adult" if kind in ("adult", "strong") else "baby"
    ref = ROOT / "runtime" / "rc2" / "tensora"
    data = json.loads((ref / (base + ".json")).read_text("utf-8"))
    children = {b["name"]: b for b in data["bones"]}
    if kind != "egg":
        assert len(children) == len(model["bones"])
        for name, parent, pivot, angles, boxes in model["bones"]:
            item = children[name]
            assert item["parent"] == ("root" if parent < 0 else model["bones"][parent][0])
            assert item["origin"] == pivot and item.get("rotation", [0, 0, 0]) == angles
            assert len(item["cubes"]) == len(boxes)
            for c, (lo, hi, origin, rotation, uv) in zip(item["cubes"], boxes):
                if kind == "strong":
                    c = c.get("strong", c)
                pad = c.get("inflate", 0)
                assert all(abs(x - pad - y) < 1e-6 for x, y in zip(c["from"], lo))
                assert all(abs(x + pad - y) < 1e-6 for x, y in zip(c["to"], hi))
                assert c.get("rotation", [0, 0, 0]) == rotation
                if any(rotation):
                    assert c["origin"] == origin
    clips = {c["name"]: c for c in data["clips"]}
    for name, (duration, loop, tracks) in model["clips"].items():
        c = clips[name]
        assert duration == c["duration"] and (loop == "loop") == c["loop"]
        channels = {(ch["bone"], "rotation" if ch["rotation"] else
                     "scale" if ch.get("scale") else "position"): ch["keys"] for ch in c["channels"]}
        for bone, track in tracks.items():
            for key, curve in track.items():
                original = channels.pop((bone, key))
                assert len(original) == len(curve)
                for k, (time, x, y, z, linear) in zip(original, curve):
                    assert k["time"] == time and k["linear"] == bool(linear)
                    assert max(abs(k[q] - v) for q, v in zip("xyz", (x, y, z))) < 1e-6
        if kind != "egg":
            assert not channels
    print("RC2", kind, len(model["clips"]), "clips verified")


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--rc2", action="store_true", help="Also compare against the original mod data")
    args = parser.parse_args()
    for file in ROOT.rglob("*.bbmodel"):
        check_tree(file)
    for file in ROOT.rglob("*.md"):
        for href in re.findall(r"\]\(([^)]+)\)", file.read_text("utf-8")):
            if "://" not in href:
                assert (file.parent / href.split("#")[0]).exists(), (file, href)
    cache = (ROOT / "viewer/data.js").read_text("utf-8").split("window.TENSORA=", 1)[1]
    catalogue = json.loads(cache.strip().rstrip(";"))
    for kind in ("adult", "strong", "baby", "egg"):
        current = pack(kind)
        assert current == catalogue[kind], "Refresh viewer/data.js with tools/prepare.py"
        if args.rc2:
            compare(kind, current)
    print("Project files, links and viewer data passed.")


if __name__ == "__main__":
    main()

#!/usr/bin/env python3
"""Zips every fixture pack folder here into <folder>.zip (pack.mcmeta at the zip root).

Reproducible: entries sorted, fixed timestamps, fixed permissions, so the same files give the same bytes.
Usage: python3 fixture-packs/build.py [output-folder]   (default: fixture-packs/ itself: the zips are committed)
       python3 fixture-packs/build.py --check          (fails when a committed zip differs from its folder)
Entries are stored, not compressed (PNGs are already compressed), so the bytes do not depend on the zlib version.
"""
import os
import sys
import zipfile

HERE = os.path.dirname(os.path.abspath(__file__))
STAMP = (2026, 1, 1, 0, 0, 0)


def build(folder, out_dir):
    files = []
    for root, _dirs, names in os.walk(folder):
        for n in names:
            full = os.path.join(root, n)
            files.append((os.path.relpath(full, folder).replace(os.sep, "/"), full))
    files.sort()
    if not any(rel == "pack.mcmeta" for rel, _ in files):
        sys.exit(f"{folder}: no pack.mcmeta at the top")
    out = os.path.join(out_dir, os.path.basename(folder) + ".zip")
    with zipfile.ZipFile(out, "w", zipfile.ZIP_STORED) as z:
        for rel, full in files:
            info = zipfile.ZipInfo(rel, STAMP)
            info.compress_type = zipfile.ZIP_STORED
            info.external_attr = 0o644 << 16
            with open(full, "rb") as f:
                z.writestr(info, f.read())
    return out


def main():
    packs = sorted(d for d in os.listdir(HERE) if os.path.isfile(os.path.join(HERE, d, "pack.mcmeta")))
    if not packs:
        sys.exit("no pack folders found")
    if sys.argv[1:] == ["--check"]:
        import tempfile
        bad = []
        with tempfile.TemporaryDirectory() as tmp:
            for d in packs:
                new = build(os.path.join(HERE, d), tmp)
                old = os.path.join(HERE, d + ".zip")
                if not os.path.isfile(old) or open(old, "rb").read() != open(new, "rb").read():
                    bad.append(d)
        if bad:
            sys.exit("fixture-packs/" + ", fixture-packs/".join(b + ".zip" for b in bad)
                     + " is missing or does not match its folder. Fix: run  python3 fixture-packs/build.py  and commit the zip(s).")
        print("fixture pack zips are up to date")
        return
    out_dir = sys.argv[1] if len(sys.argv) > 1 else HERE
    os.makedirs(out_dir, exist_ok=True)
    for d in packs:
        print(build(os.path.join(HERE, d), out_dir))


if __name__ == "__main__":
    main()

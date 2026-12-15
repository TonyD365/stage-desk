#!/usr/bin/env python3
"""Zips every fixture pack folder here into <folder>.zip (pack.mcmeta at the zip root).

Reproducible: entries sorted, fixed timestamps, fixed permissions, so the same files give the same bytes.
Usage: python3 fixture-packs/build.py [output-folder]   (default: fixture-packs/dist, which is not committed)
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
    with zipfile.ZipFile(out, "w", zipfile.ZIP_DEFLATED, compresslevel=9) as z:
        for rel, full in files:
            info = zipfile.ZipInfo(rel, STAMP)
            info.compress_type = zipfile.ZIP_DEFLATED
            info.external_attr = 0o644 << 16
            with open(full, "rb") as f:
                z.writestr(info, f.read())
    return out


def main():
    out_dir = sys.argv[1] if len(sys.argv) > 1 else os.path.join(HERE, "dist")
    os.makedirs(out_dir, exist_ok=True)
    packs = sorted(d for d in os.listdir(HERE) if os.path.isfile(os.path.join(HERE, d, "pack.mcmeta")))
    if not packs:
        sys.exit("no pack folders found")
    for d in packs:
        print(build(os.path.join(HERE, d), out_dir))


if __name__ == "__main__":
    main()

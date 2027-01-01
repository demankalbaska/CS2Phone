#!/usr/bin/env python3
"""Merge compiled classes.dex into an APK produced by aapt2 link.

Usage: merge_dex.py <base.apk> <dex_dir> <out.apk> [more_dex_files...]

Every entry from base.apk is copied as-is (aapt2 already compressed and aligned
resources the way Android expects), the dex files are added at the archive root,
and the result is written fresh so there is no duplicate-entry ambiguity.
"""
import os
import sys
import zipfile


def main(argv):
    if len(argv) < 4:
        print(__doc__, file=sys.stderr)
        return 2
    base_apk, dex_dir, out_apk = argv[1], argv[2], argv[3]
    extra = argv[4:]

    dex_files = []
    for name in sorted(os.listdir(dex_dir)):
        if name.endswith(".dex"):
            dex_files.append(os.path.join(dex_dir, name))
    dex_files.extend(extra)
    if not dex_files:
        print(f"no .dex files found in {dex_dir}", file=sys.stderr)
        return 1

    if os.path.abspath(out_apk) != os.path.abspath(base_apk) and os.path.exists(out_apk):
        os.remove(out_apk)

    tmp = out_apk + ".tmp"
    seen = set()
    with zipfile.ZipFile(base_apk, "r") as src, zipfile.ZipFile(tmp, "w") as dst:
        for info in src.infolist():
            if info.filename in ("classes.dex",) or info.filename.endswith(".dex"):
                continue
            data = src.read(info.filename)
            dst.writestr(info, data)
            seen.add(info.filename)
        for dex in dex_files:
            arcname = os.path.basename(dex)
            if arcname in seen:
                print(f"duplicate entry {arcname}", file=sys.stderr)
                return 1
            dst.write(dex, arcname, compress_type=zipfile.ZIP_DEFLATED)
            seen.add(arcname)
    os.replace(tmp, out_apk)
    print("merged:", ", ".join(os.path.basename(d) for d in dex_files), "->", out_apk)
    return 0


if __name__ == "__main__":
    sys.exit(main(sys.argv))

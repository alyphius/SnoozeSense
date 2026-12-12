"""Segment, split (by recording-source group, no leakage) and extract features.
Usage: python -m src.preprocessing.build_dataset [--aug 2]
Expected layout: dataset/raw/<class>/*.wav|flac|mp3|ogg"""
import argparse, re
from collections import defaultdict
import numpy as np, pandas as pd
from .. import config as C
from .features import load_audio, segment, log_mel, augment

EXT = {".wav", ".flac", ".mp3", ".ogg"}
ESC = re.compile(r"^\d+-(\d+)-[A-Z]-\d+$")   # ESC-50: fold-srcFile-take-target


def group_id(stem):
    m = ESC.match(stem)
    return f"esc{m.group(1)}" if m else stem   # same Freesound source -> same group


def assign_splits(files_by_class):
    rng = np.random.default_rng(C.SEED)
    split_of = {}
    for cls, files in files_by_class.items():
        groups = sorted({group_id(f.stem) for f in files})
        rng.shuffle(groups)
        n = len(groups)
        n_tr, n_va = int(n * C.SPLIT[0]), int(n * C.SPLIT[1])
        for i, g in enumerate(groups):
            split_of[(cls, g)] = "train" if i < n_tr else "val" if i < n_tr + n_va else "test"
    return split_of


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--aug", type=int, default=2, help="augmented copies per training segment")
    a = ap.parse_args()
    rng = np.random.default_rng(C.SEED)
    files_by_class = {c: sorted(p for p in (C.RAW_DIR / c).glob("*") if p.suffix.lower() in EXT) for c in C.CLASSES}
    for c, f in files_by_class.items():
        if not f:
            raise SystemExit(f"No audio found for class '{c}' in {C.RAW_DIR / c}")
    split_of = assign_splits(files_by_class)

    data = defaultdict(lambda: ([], []))
    manifest = []
    for ci, cls in enumerate(C.CLASSES):
        for f in files_by_class[cls]:
            g = group_id(f.stem)
            sp = split_of[(cls, g)]
            segs = segment(load_audio(f))
            manifest.append(dict(file=f.name, cls=cls, group=g, split=sp, segments=len(segs)))
            for s in segs:
                data[sp][0].append(log_mel(s)); data[sp][1].append(ci)
                if sp == "train":
                    for _ in range(a.aug):
                        data[sp][0].append(log_mel(augment(s, rng))); data[sp][1].append(ci)
    out = {}
    for sp in ("train", "val", "test"):
        X, y = data[sp]
        out[f"X_{sp}"], out[f"y_{sp}"] = np.stack(X), np.array(y, dtype=np.int64)
        print(sp, out[f"X_{sp}"].shape, np.bincount(out[f"y_{sp}"], minlength=len(C.CLASSES)))
    np.savez_compressed(C.FEATURE_FILE, **out)
    pd.DataFrame(manifest).to_csv(C.MANIFEST_FILE, index=False)
    print("saved", C.FEATURE_FILE)


if __name__ == "__main__":
    main()

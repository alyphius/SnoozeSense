"""Copy ESC-50 clips into dataset/raw/<class>/ (snoring, coughing, breathing, background).
Usage: python -m src.preprocessing.prepare_esc50 --esc50 path/to/ESC-50-master [--max-background 400]
ESC-50 has no speech class: add 'talking' clips yourself (see README)."""
import argparse, shutil
import pandas as pd
from .. import config as C

MAP = {"snoring": "snoring", "coughing": "coughing", "breathing": "breathing"}
# Classes excluded from 'background' because they overlap with target sounds.
EXCLUDE = {"laughing", "crying_baby", "sneezing"}


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--esc50", required=True)
    ap.add_argument("--max-background", type=int, default=400)
    a = ap.parse_args()
    meta = pd.read_csv(f"{a.esc50}/meta/esc50.csv")
    for cls in C.CLASSES:
        (C.RAW_DIR / cls).mkdir(parents=True, exist_ok=True)
    bg = meta[~meta.category.isin(list(MAP) + list(EXCLUDE))].sample(frac=1, random_state=C.SEED).head(a.max_background)
    rows = list(meta[meta.category.isin(MAP)].itertuples()) + list(bg.itertuples())
    for r in rows:
        label = MAP.get(r.category, "background")
        shutil.copy(f"{a.esc50}/audio/{r.filename}", C.RAW_DIR / label / r.filename)
    print("copied", len(rows), "files")


if __name__ == "__main__":
    main()

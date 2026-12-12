"""Single source of truth for audio/feature settings.
The Android feature extractor (Phase 7/8) MUST reproduce these exactly."""
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
RAW_DIR = ROOT / "dataset" / "raw"
FEATURE_FILE = ROOT / "dataset" / "features.npz"
MANIFEST_FILE = ROOT / "dataset" / "split_manifest.csv"
MODEL_DIR = ROOT / "models"

CLASSES = ["snoring", "coughing", "talking", "breathing", "background"]

SAMPLE_RATE = 16000
SEGMENT_SECONDS = 3.0
SEGMENT_SAMPLES = int(SAMPLE_RATE * SEGMENT_SECONDS)   # 48000
SEGMENT_HOP_SECONDS = 1.5

N_FFT = 1024
HOP_LENGTH = 512
N_MELS = 64
FMIN = 50.0
FMAX = 8000.0
DB_FLOOR = -80.0          # power dB clipped to [DB_FLOOR, 0], then mapped to [0, 1]
N_FRAMES = 1 + SEGMENT_SAMPLES // HOP_LENGTH           # 94 with center=True
INPUT_SHAPE = (N_FRAMES, N_MELS, 1)

SEED = 42
SPLIT = (0.70, 0.15, 0.15)  # train / val / test, assigned per recording-source group

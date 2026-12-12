import sys
from pathlib import Path
import numpy as np

sys.path.insert(0, str(Path.cwd() / "ml_pipeline"))

from src.preprocessing.features import log_mel

sample_rate = 16000
samples = np.arange(48000)

audio = (
    0.5 * np.sin(2.0 * np.pi * 440.0 * samples / sample_rate)
).astype(np.float32)

features = log_mel(audio)

output_dir = (
    Path("android/app/src/test/resources")
)
output_dir.mkdir(parents=True, exist_ok=True)

output_file = output_dir / "reference_features.bin"

features.astype(np.float32).tofile(output_file)

print("REFERENCE FEATURES CREATED")
print("Shape:", features.shape)
print("Values:", features.size)
print("Minimum:", float(features.min()))
print("Maximum:", float(features.max()))
print("File:", output_file.resolve())

import numpy as np
import librosa
from .. import config as C


def load_audio(path):
    """Load, resample to 16 kHz, convert to mono."""
    y, _ = librosa.load(str(path), sr=C.SAMPLE_RATE, mono=True)
    return y.astype(np.float32)


def pad_or_trim(y, n=C.SEGMENT_SAMPLES):
    if len(y) >= n:
        return y[:n]
    return np.pad(y, (0, n - len(y)))


def segment(y, hop_seconds=C.SEGMENT_HOP_SECONDS, min_fraction=0.5):
    """Split into 3 s windows. A trailing partial window is kept (zero-padded) if >= min_fraction full."""
    hop = int(hop_seconds * C.SAMPLE_RATE)
    segs, start = [], 0
    while start < len(y):
        chunk = y[start:start + C.SEGMENT_SAMPLES]
        if len(chunk) >= min_fraction * C.SEGMENT_SAMPLES or not segs:
            segs.append(pad_or_trim(chunk))
        if start + C.SEGMENT_SAMPLES >= len(y):
            break
        start += hop
    return segs


def log_mel(seg):
    """3 s waveform -> (94, 64, 1) float32 in [0, 1]."""
    S = librosa.feature.melspectrogram(
        y=seg, sr=C.SAMPLE_RATE, n_fft=C.N_FFT, hop_length=C.HOP_LENGTH, n_mels=C.N_MELS,
        fmin=C.FMIN, fmax=C.FMAX, power=2.0, center=True)
    db = librosa.power_to_db(S, ref=1.0, amin=1e-10, top_db=None)
    db = np.clip(db, C.DB_FLOOR, 0.0)
    norm = (db - C.DB_FLOOR) / (0.0 - C.DB_FLOOR)
    return norm.T[..., np.newaxis].astype(np.float32)


def augment(seg, rng):
    """Training-only waveform augmentation: gain, circular time shift, background noise."""
    out = seg * rng.uniform(0.5, 1.5)
    out = np.roll(out, rng.integers(-C.SAMPLE_RATE // 2, C.SAMPLE_RATE // 2))
    if rng.random() < 0.5:
        out = out + rng.normal(0, rng.uniform(0.001, 0.01), size=out.shape)
    return np.clip(out, -1.0, 1.0).astype(np.float32)

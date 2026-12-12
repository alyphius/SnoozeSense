# AI model documentation
Pipeline: 16 kHz mono -> 3 s windows (1.5 s hop) -> log-Mel (n_fft 1024, hop 512, 64 mels, 50-8000 Hz)
-> clip dB to [-80, 0] and scale to [0, 1] -> input tensor (1, 94, 64, 1).
CNN: 3 x (Conv3x3, BatchNorm, ReLU, MaxPool) -> GlobalAvgPool -> Dropout -> Dense 64 -> Softmax 5.
(The brief proposed two conv blocks; the filter tuple in `train.py` is configurable.)

## Results
**Not yet measured.** After running the pipeline, copy the numbers from `models/metrics.json` here. Do not report any value that was not produced by `evaluate.py`.

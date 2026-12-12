# SnoozeSense ML pipeline

Run from `ml_pipeline/` (locally or in Colab; see `notebooks/SnoozeSense_Training.ipynb`).

```
pip install -r requirements.txt
python -m src.preprocessing.prepare_esc50 --esc50 <ESC-50-master>   # snoring, coughing, breathing, background
# add speech clips to dataset/raw/talking/  (required, ESC-50 has none)
python -m src.preprocessing.build_dataset --aug 2
python -m src.training.train
python -m src.conversion.convert_tflite
python -m src.evaluation.evaluate
```

## Datasets (you must download these yourself; verify each license before use/publishing)
| Class | Suggested source | Notes |
|---|---|---|
| snoring, coughing, breathing, background | **ESC-50** (github.com/karolpiczak/ESC-50) | Clips are from Freesound; the dataset is CC BY-NC. Small (40 clips/class). |
| snoring (more data) | Public snoring datasets on Kaggle / Zenodo | Check licence and recording conditions individually. |
| talking | e.g. **LibriSpeech** (CC BY 4.0) or Mozilla **Common Voice** (CC0) | Use ~100+ clips; consider quiet/whispered speech. |

Limitations to state in the report: ESC-50 is small and not recorded in bedrooms; results on real overnight audio will be lower than test-set numbers. Collect your own consented bedroom recordings for a realistic evaluation.

Splitting is done per recording-source group (ESC-50 clips cut from the same Freesound file stay in the same split) to avoid leakage.

## Outputs (`models/`)
`snoozesense_model.keras`, `snoozesense_model.tflite`, `class_labels.json`, `model_metadata.json`, `metrics.json`, `confusion_matrix.png`, `training_curves.png`.
Copy the `.tflite` and the two `.json` files to `android/app/src/main/assets/` in Phase 8.

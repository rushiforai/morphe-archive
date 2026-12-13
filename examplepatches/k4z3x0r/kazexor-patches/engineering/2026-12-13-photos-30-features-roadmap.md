# Google Photos X0R — 30-Feature Evergreen Roadmap (Waves 1–5)

- **Target:** `com.google.android.apps.photos` (v8.3.0, v8.4.0, and future v8.x/v9.x updates)
- **Architecture:** 100% pure Android SDK (API 26+) self-contained engines inside `extensions/photos/src/main/java/app/zaxor/extension/photos/`, zero R8 bytecode coupling, zero root, zero invasive permissions.

## Wave 1 — Print, Social & Publishing (`PhotosPrintAndSocialEngine`)
1. ID Photo 3×4 / 4×6 / 2×2 Passport & 4R (10×15cm, 300 DPI) Print Sheet Maker
2. Social Blur-Fit & White Frame (1:1 / 4:5 / 9:16) + 3×3 / 3×1 Grid Splitter
3. Batch Corner Watermark / Brand Signature Studio
4. Batch Resize & WebP / JPEG Compression (1080p / 2K / Custom Max Edge)
5. Offline Slideshow / Time-Lapse MP4 Generator (`MediaCodec` + `MediaMuxer`)
6. Photo Album → Framed Printable PDF Book Exporter (`PdfDocument`)

## Wave 2 — Smart Library & Cleanup (`PhotosSmartLibraryEngine`)
7. App-Source Media Sweeper (Zalo, Messenger, Telegram, Shopee, Facebook, Screenshots)
8. Filename → EXIF Date-Drift Fixer (`IMG_YYYYMMDD_HHMMSS`, `Screenshot_...`, `PXL_...`, epoch)
9. Burst Best-Shot Sharpness Picker (Laplacian Variance Scorer)
10. Receipt / Transfer Slip / QR Image Classifier
11. Auto `YYYY/MM` Folder Organizer Planner
12. Storage Format Heatmap (RAW/DNG, 4K Video, HEIC, PNG, JPEG, Screenshots)

## Wave 3 — Lossless Video & Motion Photo (`PhotosLosslessVideoEngine`)
13. Lossless MP4 Trimmer (`MediaExtractor` + `MediaMuxer`, zero re-encode)
14. Lossless MP4 Rotation Flag Fixer (`setOrientationHint`)
15. Story/Status Auto-Splitter (30s / 60s lossless segments)
16. Lossless Multi-Clip MP4 Joiner
17. Batch Motion Photo → Embedded MP4 Extractor (`ftyp` offset parser)
18. Speed-Scaled Timestamp Remapper (0.5×–4×)

## Wave 4 — Forensic & Privacy (`PhotosForensicPrivacyEngine`)
19. C2PA / AI Provenance & GainMap Metadata Inspector
20. Lossless JPEG AI/EXIF/XMP/IPTC/C2PA Segment Stripper
21. Home-Zone GPS Geofence Scrubber (Haversine radius check)
22. Encrypted / Password-Protected Album Archive Exporter (AES-256-GCM + PBKDF2)
23. Quick Sensitive Strip / License Plate / Account Blur
24. EXIF Consistency & Date-Drift Auditor

## Wave 5 — Pro Photography & Utilities (`PhotosProPhotographyEngine`)
25. 3D `.cube` LUT Cinema Color Grading Engine (trilinear interpolation)
26. Pro RGB Histogram & Blown-Highlight / Crushed-Shadow Clipping Analyzer
27. Vertical Long-Screenshot / Strip Stitcher
28. Fine Horizon Straightener (`-15°..+15°`) with Inscribed Auto-Crop
29. Offline GPS City & Trip Timeline Bucketer (VN cities + coordinate grid)
30. Offline QR / Wi-Fi / EMVCo VietQR Payload Action Parser

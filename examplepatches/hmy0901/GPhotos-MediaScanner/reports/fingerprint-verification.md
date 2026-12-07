# Fingerprint Verification Report

## 1. Independent Media Scanner Fingerprints

All fingerprints in `patches/src/main/kotlin/app/morphe/patches/googlephotos/MediaScannerFingerprints.kt` use version-resilient structural and string-literal predicates and were verified against both Google Photos `v7.92.0.977185651` (`versionCode 52372370`) and `v7.96.0.996044120` (`versionCode 52514927`).

| Fingerprint | Predicate Summary | Match in `v7.92.0.977185651` | Match in `v7.96.0.996044120` | Uniqueness |
| :--- | :--- | :--- | :--- | :--- |
| `contentResolverWrapperInitFingerprint()` | `name == "<init>"`, `returnType == "V"`, `parameters == ["Landroid/content/Context;"]`, class references `"ContentResolverWrapper"` and `"cannot query without read permission: %s"` | `classes2.dex` -> `Lwba;-><init>(Landroid/content/Context;)V` | `classes.dex` -> `Lwtr;-><init>(Landroid/content/Context;)V` | Exact single match (1/1) |
| `contentResolverWrapperReadPermissionFingerprint()` | `accessFlags == [PRIVATE, FINAL]`, `returnType == "Z"`, `parameters == ["Landroid/net/Uri;"]`, class references `"ContentResolverWrapper"`, method does not reference `"android.permission.WRITE_EXTERNAL_STORAGE"` | `classes2.dex` -> `Lwba;->o(Landroid/net/Uri;)Z` | `classes.dex` -> `Lwtr;->o(Landroid/net/Uri;)Z` | Exact single match (1/1) |
| Permission helper resolved from `ContentResolverWrapper.o(Uri)Z` | First `MethodReference` called by `o(Uri)Z` with signature `(Landroid/content/Context;)Z` | `classes2.dex` -> `Lapzp;->a(Landroid/content/Context;)Z` | `classes2.dex` -> `Larek;->b(Landroid/content/Context;)Z` | Exact single match (1/1) |
| `googlePhotosHomeActivityOnStartFingerprint()` | `definingClass == "Lcom/google/android/apps/photos/home/HomeActivity;"`, `name == "onStart"`, `returnType == "V"`, `parameters == []` | `classes.dex` -> `Lcom/google/android/apps/photos/home/HomeActivity;->onStart()V` | `classes10.dex` -> `Lcom/google/android/apps/photos/home/HomeActivity;->onStart()V` | Exact single match (1/1) |

---

## 2. Upstream `rushiranpise/morphe-patches` Fingerprints (`PhotosFingerprints.kt` & `GmsCoreSupportPatch.kt`)

| Upstream Fingerprint | Upstream Patch | Match in `v7.92.0.977185651` | Match in `v7.96.0.996044120` | Overlap with Media Scanner |
| :--- | :--- | :--- | :--- | :--- |
| `IsDcimFolderBackupControlDisabledFingerprint` | `DcimBackupControlPatch` | `Lahpt;->d(Ljava/lang/String;Z)Z` | `Laisj;->c(Ljava/lang/String;Z)Z` | **None** (Disjoint class & method) |
| `LocalMediaInCameraFolderSetterFingerprint` | `DcimFolderClassificationPatch` | `Lxzi;->j(Z)V` | `Lysr;->j(Z)V` | **None** (Disjoint class & method) |
| `LegacyDcimCameraFolderFingerprint` | `DcimFolderClassificationPatch` | `Lahpt;->c(Ljava/lang/String;)Z` | `Laisj;->b(Ljava/lang/String;)Z` | **None** (Disjoint class & method) |
| `InitializeFeaturesEnumFingerprint` | `SpoofFeaturesPatch` | Feature enum `<clinit>` referencing `NEXUS_PRELOAD` | Feature enum `<clinit>` referencing `NEXUS_PRELOAD` | **None** (Disjoint class & method) |
| `GooglePhotosHomeActivityOnCreateFingerprint` | `GmsCoreSupportPatch` | `HomeActivity->onCreate(Landroid/os/Bundle;)V` | `HomeActivity->onCreate(Landroid/os/Bundle;)V` | **None** (Media Scanner hooks `onStart()V`, not `onCreate(Bundle)V`) |
| `ServiceCheckFingerprint` | `GmsCoreSupportPatch` | `Lbozy;->d(Landroid/content/Context;I)V` | `Lbqlf;->d(Landroid/content/Context;I)V` | **None** (Disjoint class & method) |
| `AccountValidityMonitorCheckFingerprint` | `GmsCoreSupportPatch` | `Lahxo;->d()V` | `Laizv;->d()V` | **None** (Disjoint class & method) |
| `FrictionlessEligibilityFingerprint` | `GmsCoreSupportPatch` | `Lahya;->f()Z` | `Lajai;->f()Z` | **None** (Disjoint class & method) |

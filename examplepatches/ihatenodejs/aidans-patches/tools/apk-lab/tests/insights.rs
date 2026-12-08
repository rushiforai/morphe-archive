//! Offline contracts for `apk-lab insights`.
//!
//! Every external tool is a fake executable and every artifact is synthetic;
//! tests never reach the network, a device, or the real Android SDK.

#![cfg(unix)]

use serde_json::{json, Value};
use sha2::{Digest, Sha256};
use std::fs;
use std::io::Write;
use std::os::unix::fs::PermissionsExt;
use std::path::{Path, PathBuf};
use std::process::{Command, Output};
use tempfile::TempDir;
use zip::write::SimpleFileOptions;
use zip::{CompressionMethod, ZipWriter};

const CERT: &str =
    "Signer #1 certificate SHA-256 digest: aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa\n";

const AAPT2_SCRIPT: &str = r#"#!/bin/sh
last=""
mode="badging"
for argument in "$@"; do
  last="$argument"
  if [ "$argument" = "xmltree" ]; then mode="xmltree"; fi
done
dir="$(dirname "$0")"
case "$mode:$last" in
  xmltree:*manifest-broken*) exit 1 ;;
  xmltree:*basev2*) exec cat "$dir/xmltree-base.txt" ;;
  xmltree:*base.apk*) exec cat "$dir/xmltree-base.txt" ;;
  xmltree:*appv2*) exec cat "$dir/xmltree-base.txt" ;;
  xmltree:*app.apk*) exec cat "$dir/xmltree-base.txt" ;;
  xmltree:*) exec cat "$dir/xmltree-split.txt" ;;
  badging:*manifest-broken*) exec cat "$dir/badging-base.txt" ;;
  badging:*basev2*) exec cat "$dir/badging-v2.txt" ;;
  badging:*base.apk*) exec cat "$dir/badging-base.txt" ;;
  badging:*appv2*) exec cat "$dir/badging-v2.txt" ;;
  badging:*app.apk*) exec cat "$dir/badging-base.txt" ;;
  *) exec cat "$dir/badging-split.txt" ;;
esac
"#;

const APKSIGNER_SCRIPT: &str = r#"#!/bin/sh
exec cat "$(dirname "$0")/certs.txt"
"#;

const BADGING_BASE: &str = "\
package: name='com.example.synthetic' versionCode='100' versionName='1.0' compileSdkVersion='34'
sdkVersion:'21'
targetSdkVersion:'34'
uses-permission: name='android.permission.CAMERA'
uses-permission: name='android.permission.INTERNET'
";

const BADGING_V2: &str = "\
package: name='com.example.synthetic' versionCode='200' versionName='2.0' compileSdkVersion='34'
sdkVersion:'21'
targetSdkVersion:'34'
";

const BADGING_SPLIT: &str = "\
package: name='com.example.synthetic' versionCode='100' versionName='1.0' split='config.arm64_v8a'
targetSdkVersion:'34'
";

const XMLTREE_BASE: &str = r#"N: android=http://schemas.android.com/apk/res/android (line=2)
  E: manifest (line=2)
    A: package="com.example.synthetic" (Raw: "com.example.synthetic")
    E: application (line=10)
      E: activity (line=12)
        A: http://schemas.android.com/apk/res/android:name(0x01010003)="com.example.ManifestActivity" (Raw: "com.example.ManifestActivity")
        A: http://schemas.android.com/apk/res/android:exported(0x01010010)=true
"#;

const XMLTREE_SPLIT: &str = r#"N: android=http://schemas.android.com/apk/res/android (line=2)
  E: manifest (line=2)
    A: package="com.example.synthetic" (Raw: "com.example.synthetic")
    E: application (line=10)
"#;

struct Fixture {
    _temp: TempDir,
    root: PathBuf,
    sdk: PathBuf,
    home: PathBuf,
    catalog: PathBuf,
    registry: PathBuf,
}

impl Fixture {
    fn new() -> Self {
        let temp = TempDir::new().expect("tempdir");
        let root = temp.path().to_path_buf();
        let home = root.join("home");
        fs::create_dir_all(&home).expect("home");
        let sdk = root.join("android sdk");
        let build_tools = sdk.join("build-tools").join("36.0.0");
        fs::create_dir_all(&build_tools).expect("build tools");
        write_script(&build_tools.join("aapt2"), AAPT2_SCRIPT);
        write_script(&build_tools.join("apksigner"), APKSIGNER_SCRIPT);
        fs::write(build_tools.join("certs.txt"), CERT).expect("certs");
        fs::write(build_tools.join("badging-base.txt"), BADGING_BASE).expect("base badging");
        fs::write(build_tools.join("badging-v2.txt"), BADGING_V2).expect("v2 badging");
        fs::write(build_tools.join("badging-split.txt"), BADGING_SPLIT).expect("split badging");
        fs::write(build_tools.join("xmltree-base.txt"), XMLTREE_BASE).expect("base xmltree");
        fs::write(build_tools.join("xmltree-split.txt"), XMLTREE_SPLIT).expect("split xmltree");

        let registry = root.join("insights/registry/implementations.json");
        let catalog = root.join("tools/apk-lab/insights/catalog-v1.json");
        fs::create_dir_all(registry.parent().unwrap()).expect("registry dir");
        fs::create_dir_all(catalog.parent().unwrap()).expect("catalog dir");
        write_json(&registry, &registry_document(&[]));
        write_json(&catalog, &catalog_document());

        Self {
            _temp: temp,
            root,
            sdk,
            home,
            catalog,
            registry,
        }
    }

    fn command(&self, args: &[&str]) -> Command {
        let mut command = Command::new(env!("CARGO_BIN_EXE_apk-lab"));
        command
            .args(args)
            .current_dir(&self.root)
            .env_clear()
            .env("HOME", &self.home)
            .env("ANDROID_HOME", &self.sdk)
            .env("APK_LAB_REPO_ROOT", &self.root)
            .env("PATH", "/usr/bin:/bin");
        command
    }

    fn run(&self, args: &[&str]) -> Output {
        self.command(args).output().expect("run apk-lab")
    }

    fn run_without_build_tools(&self, args: &[&str]) -> Output {
        let empty_path = self.home.join("no-tools");
        fs::create_dir_all(&empty_path).expect("empty PATH");
        let mut command = self.command(args);
        command
            .env_remove("ANDROID_HOME")
            .env_remove("ANDROID_SDK_ROOT")
            .env("PATH", &empty_path);
        command.output().expect("run apk-lab without build tools")
    }

    fn path(&self, name: &str) -> PathBuf {
        self.root.join(name)
    }

    fn write(&self, name: &str, bytes: &[u8]) -> PathBuf {
        let path = self.path(name);
        if let Some(parent) = path.parent() {
            fs::create_dir_all(parent).expect("parent");
        }
        fs::write(&path, bytes).expect("write artifact");
        path
    }

    fn artifacts(&self) -> PathBuf {
        self.root.join("artifacts")
    }

    fn prepare(&self) {
        fs::create_dir_all(self.artifacts()).expect("artifacts");
        self.write("artifacts/base.apk", &base_apk());
        self.write("artifacts/split.apk", &split_apk());
        self.write("artifacts/app.apk", &base_apk());
        self.write(
            "artifacts/app.apkm",
            &apkm(&base_apk(), &split_apk(), "base.apk"),
        );
        self.write("artifacts/appv2.apk", &v2_apk());
    }
}

fn write_script(path: &Path, contents: &str) {
    fs::write(path, contents).expect("write script");
    let mut permissions = fs::metadata(path).expect("metadata").permissions();
    permissions.set_mode(0o755);
    fs::set_permissions(path, permissions).expect("chmod");
}

fn write_json(path: &Path, value: &Value) {
    fs::write(path, serde_json::to_vec_pretty(value).expect("json")).expect("write json");
}

fn registry_document(extra: &[(&str, Option<&str>, &str)]) -> Value {
    let mut implementations = vec![
        json!({"id": "firebase-analytics", "providerId": "google", "category": "analytics", "ownership": "provider"}),
        json!({"id": "firebase-crashlytics", "providerId": "google", "category": "diagnostics", "ownership": "provider"}),
        json!({"id": "facebook-app-events", "providerId": "meta", "category": "analytics", "ownership": "provider"}),
        json!({"id": "mixed-signal", "providerId": "example", "category": "other", "ownership": "provider"}),
        json!({"id": "manifest-widgets", "providerId": "example", "category": "other", "ownership": "provider"}),
        json!({"id": "manifest-only", "providerId": "example", "category": "other", "ownership": "provider"}),
        json!({"id": "sidelineswap-analytics", "providerId": null, "category": "analytics", "ownership": "first-party"}),
    ];
    for (id, provider, category) in extra {
        implementations.push(json!({
            "id": id,
            "providerId": provider,
            "category": category,
            "ownership": if provider.is_some() { "provider" } else { "first-party" },
        }));
    }
    json!({ "implementations": implementations })
}

fn catalog_document() -> Value {
    json!({
        "schemaVersion": 1,
        "kind": "apk-lab-insights-catalog",
        "catalogId": "test-insights",
        "catalogVersion": "1",
        "implementations": [
            {
                "implementationId": "amplitude-analytics",
                "providerId": "amplitude",
                "category": "analytics",
                "selectors": [
                    {"surface": "dex-class", "selector": "Lcom/amplitude/api/AmplitudeClient;"}
                ]
            },
            {
                "implementationId": "example-analytics",
                "providerId": null,
                "category": "analytics",
                "selectors": [
                    {"surface": "dex-class", "selector": "Lcom/example/analytics/Tracker;"}
                ]
            },
            {
                "implementationId": "facebook-app-events",
                "providerId": "meta",
                "category": "analytics",
                "selectors": [
                    {"surface": "dex-class", "selector": "Lcom/facebook/appevents/AppEventsLogger;"}
                ]
            },
            {
                "implementationId": "firebase-analytics",
                "providerId": "google",
                "category": "analytics",
                "selectors": [
                    {"surface": "archive-path", "selector": "assets/firebase-analytics.properties"},
                    {"surface": "dex-class", "selector": "Lcom/google/firebase/analytics/FirebaseAnalytics;"},
                    {"surface": "dex-string", "selector": "firebase-analytics-marker"}
                ]
            },
            {
                "implementationId": "firebase-crashlytics",
                "providerId": "google",
                "category": "diagnostics",
                "selectors": [
                    {"surface": "dex-class", "selector": "Lcom/google/firebase/crashlytics/FirebaseCrashlytics;"}
                ]
            },
            {
                "implementationId": "mixed-signal",
                "providerId": "example",
                "category": "other",
                "selectors": [
                    {"surface": "archive-path", "selector": "assets/mixed-signal.bin"},
                    {"surface": "dex-class", "selector": "Lcom/example/MixedSignal;"}
                ]
            },
            {
                "implementationId": "manifest-widgets",
                "providerId": "example",
                "category": "other",
                "selectors": [
                    {"surface": "dex-class", "selector": "Lcom/example/ManifestWidgets;"}
                ],
                "permissions": [
                    "android.permission.CAMERA",
                    "android.permission.INTERNET",
                    "android.permission.RECORD_AUDIO"
                ],
                "components": [
                    "com.example.ManifestActivity",
                    "com.example.MissingActivity"
                ]
            },
            {
                "implementationId": "manifest-only",
                "providerId": "example",
                "category": "other",
                "permissions": [
                    "android.permission.RECORD_AUDIO"
                ],
                "components": [
                    "com.example.DeclaredNowhere"
                ]
            }
        ]
    })
}

fn zip_bytes(entries: &[(&str, &[u8])]) -> Vec<u8> {
    let mut writer = ZipWriter::new(std::io::Cursor::new(Vec::new()));
    let options = SimpleFileOptions::default().compression_method(CompressionMethod::Deflated);
    for (name, data) in entries {
        writer.start_file(*name, options).expect("start file");
        writer.write_all(data).expect("write member");
    }
    writer.finish().expect("finish zip").into_inner()
}

fn apkm(base: &[u8], split: &[u8], base_name: &str) -> Vec<u8> {
    zip_bytes(&[(base_name, base), ("split_config.arm64_v8a.apk", split)])
}

/// Minimal DEX with one string entry and class_def per value.
fn dex(strings: &[&str]) -> Vec<u8> {
    fn uleb128(mut value: u64) -> Vec<u8> {
        let mut out = Vec::new();
        loop {
            let byte = (value & 0x7F) as u8;
            value >>= 7;
            out.push(if value == 0 { byte } else { byte | 0x80 });
            if value == 0 {
                return out;
            }
        }
    }

    let header_size = 0x70_usize;
    let string_ids_off = header_size;
    let data_off = string_ids_off + strings.len() * 4;
    let mut string_data = Vec::new();
    let mut offsets = Vec::new();
    for value in strings {
        offsets.push(data_off + string_data.len());
        string_data.extend(uleb128(value.chars().count() as u64));
        string_data.extend_from_slice(value.as_bytes());
        string_data.push(0);
    }
    let type_ids_off = data_off + string_data.len();
    let class_defs_off = type_ids_off + strings.len() * 4;

    let mut dex = vec![0_u8; header_size];
    dex[0..4].copy_from_slice(b"dex\n");
    dex[4..8].copy_from_slice(b"035\x00");
    dex[0x38..0x3C].copy_from_slice(&(strings.len() as u32).to_le_bytes());
    dex[0x3C..0x40].copy_from_slice(&(string_ids_off as u32).to_le_bytes());
    dex[0x40..0x44].copy_from_slice(&(strings.len() as u32).to_le_bytes());
    dex[0x44..0x48].copy_from_slice(&(type_ids_off as u32).to_le_bytes());
    dex[0x60..0x64].copy_from_slice(&(strings.len() as u32).to_le_bytes());
    dex[0x64..0x68].copy_from_slice(&(class_defs_off as u32).to_le_bytes());
    for offset in offsets {
        dex.extend_from_slice(&(offset as u32).to_le_bytes());
    }
    dex.extend_from_slice(&string_data);
    for index in 0..strings.len() {
        dex.extend_from_slice(&(index as u32).to_le_bytes());
    }
    for index in 0..strings.len() {
        dex.extend_from_slice(&(index as u32).to_le_bytes());
        dex.extend_from_slice(&[0_u8; 28]);
    }
    dex
}

fn base_apk() -> Vec<u8> {
    let dex = dex(&[
        "Lcom/google/firebase/analytics/FirebaseAnalytics;",
        "Lcom/example/Tracker;",
        "analytics",
        "firebase-analytics-marker",
    ]);
    zip_bytes(&[
        ("AndroidManifest.xml", b"manifest"),
        ("classes.dex", &dex),
        ("assets/firebase-analytics.properties", b"marker"),
    ])
}

fn split_apk() -> Vec<u8> {
    let dex = dex(&[
        "Lcom/amplitude/api/AmplitudeClient;",
        "Lcom/example/Tracker;",
    ]);
    zip_bytes(&[
        ("AndroidManifest.xml", b"manifest-split"),
        ("classes.dex", &dex),
    ])
}

fn v2_apk() -> Vec<u8> {
    let dex = dex(&[
        "Lcom/amplitude/api/AmplitudeClient;",
        "Lcom/facebook/appevents/AppEventsLogger;",
    ]);
    zip_bytes(&[
        ("AndroidManifest.xml", b"manifest-v2"),
        ("classes.dex", &dex),
    ])
}

fn stdout(output: &Output) -> String {
    String::from_utf8_lossy(&output.stdout).into_owned()
}

fn stderr(output: &Output) -> String {
    String::from_utf8_lossy(&output.stderr).into_owned()
}

fn json_stdout(output: &Output) -> Value {
    serde_json::from_slice(&output.stdout).expect("stdout must be pure JSON")
}

fn finding<'a>(value: &'a Value, id: &str) -> Option<&'a Value> {
    value["findings"]
        .as_array()?
        .iter()
        .find(|finding| finding["implementationId"] == id)
}

fn absent<'a>(value: &'a Value, id: &str) -> Option<&'a Value> {
    value["notDetected"]
        .as_array()?
        .iter()
        .find(|entry| entry["implementationId"] == id)
}

fn reseal(mut value: Value) -> Value {
    value
        .as_object_mut()
        .expect("evidence object")
        .remove("evidenceDigest");
    let canonical = apk_lab::workspace::canonical_json(&value).expect("canonical json");
    let digest = format!("{:x}", Sha256::digest(canonical.as_bytes()));
    value
        .as_object_mut()
        .expect("evidence object")
        .insert("evidenceDigest".to_owned(), json!(digest));
    value
}

fn scan(fixture: &Fixture, artifact: &Path, extra: &[&str]) -> Output {
    let artifact = artifact.to_string_lossy().into_owned();
    let mut args = vec!["insights", "scan", artifact.as_str()];
    args.extend_from_slice(extra);
    fixture.run(&args)
}

fn evidence(
    fixture: &Fixture,
    artifact: &Path,
    target: &str,
    version: &str,
    variant: Option<&str>,
    json_path: Option<&Path>,
) -> Output {
    evidence_with_revision(fixture, artifact, target, version, variant, None, json_path)
}

#[allow(clippy::too_many_arguments)]
fn evidence_with_revision(
    fixture: &Fixture,
    artifact: &Path,
    target: &str,
    version: &str,
    variant: Option<&str>,
    candidate_revision: Option<&str>,
    json_path: Option<&Path>,
) -> Output {
    let artifact = artifact.to_string_lossy().into_owned();
    let mut args = vec![
        "insights",
        "evidence",
        artifact.as_str(),
        "--target",
        target,
        "--package",
        "com.example.synthetic",
        "--version",
        version,
    ];
    if let Some(variant) = variant {
        args.push("--variant");
        args.push(variant);
    }
    if let Some(revision) = candidate_revision {
        args.push("--candidate-revision");
        args.push(revision);
    }
    let json_path = json_path.map(|path| path.to_string_lossy().into_owned());
    if let Some(path) = json_path.as_deref() {
        args.push("--json");
        args.push(path);
    }
    fixture.run(&args)
}

#[test]
fn scan_is_deterministic_and_labels_reviewed_against_registry() {
    let fixture = Fixture::new();
    fixture.prepare();
    let artifact = fixture.path("artifacts/app.apkm");
    let first = fixture.path("scan-1.json");
    let second = fixture.path("scan-2.json");

    let output = scan(&fixture, &artifact, &["--json", first.to_str().unwrap()]);
    assert_eq!(output.status.code(), Some(0), "{}", stderr(&output));
    let output = scan(&fixture, &artifact, &["--json", second.to_str().unwrap()]);
    assert_eq!(output.status.code(), Some(0), "{}", stderr(&output));
    let first_bytes = fs::read(&first).expect("first scan");
    let second_bytes = fs::read(&second).expect("second scan");
    assert_eq!(
        first_bytes, second_bytes,
        "two scans must be byte-identical"
    );

    let value: Value = serde_json::from_slice(&first_bytes).expect("scan JSON");
    assert_eq!(value["kind"], "apk-lab-insights-scan");
    assert_eq!(value["artifact"]["format"], "APKM");
    assert_eq!(value["artifact"]["splits"].as_array().unwrap().len(), 2);

    let reviewed = finding(&value, "firebase-analytics").expect("firebase analytics finding");
    assert_eq!(reviewed["presence"], "reviewed-static-presence");
    assert_eq!(reviewed["party"], "third-party");
    assert_eq!(reviewed["providerId"], "google");
    let surfaces = reviewed["surfaces"].as_array().expect("surfaces");
    assert_eq!(surfaces.len(), 3);
    assert_eq!(surfaces[0]["surface"], "archive-path");
    assert_eq!(surfaces[1]["surface"], "dex-class");
    assert_eq!(surfaces[2]["surface"], "dex-string");
    assert_eq!(surfaces[2]["selector"], "firebase-analytics-marker");

    let candidate = finding(&value, "amplitude-analytics").expect("candidate finding");
    assert_eq!(candidate["presence"], "candidate");
    assert_eq!(candidate["party"], "unknown");
    assert_eq!(candidate["providerId"], "amplitude");

    assert!(
        finding(&value, "example-analytics").is_none(),
        "a generic string and a different class must not match the specific selector"
    );
    assert!(
        absent(&value, "firebase-crashlytics").is_some(),
        "a reviewed catalog implementation that is absent is notDetected"
    );
    assert!(
        absent(&value, "sidelineswap-analytics").is_none(),
        "registry entries without catalog signatures are not absence claims"
    );

    let text = String::from_utf8_lossy(&first_bytes).into_owned();
    assert!(!text.contains("filePath"));
    assert!(!text.contains(fixture.root.to_str().unwrap()));
}

#[test]
fn manifest_permissions_and_components_match_reviewed_implementations() {
    let fixture = Fixture::new();
    fixture.prepare();
    let artifact = fixture.path("artifacts/app.apkm");

    let output = scan(&fixture, &artifact, &["--json"]);
    assert_eq!(output.status.code(), Some(0), "{}", stderr(&output));
    let value = json_stdout(&output);
    assert_eq!(
        value["inspection"]["scope"],
        json!([
            "archive-path",
            "dex-class",
            "dex-string",
            "manifest-component",
            "manifest-permission"
        ])
    );

    let widgets = finding(&value, "manifest-widgets").expect("manifest-widgets finding");
    assert_eq!(widgets["presence"], "reviewed-static-presence");
    let surfaces: Vec<(&str, &str, u64)> = widgets["surfaces"]
        .as_array()
        .expect("surfaces")
        .iter()
        .map(|surface| {
            (
                surface["surface"].as_str().expect("surface"),
                surface["selector"].as_str().expect("selector"),
                surface["matchCount"].as_u64().expect("match count"),
            )
        })
        .collect();
    assert_eq!(
        surfaces,
        vec![
            ("manifest-component", "com.example.ManifestActivity", 1),
            ("manifest-permission", "android.permission.CAMERA", 1),
            ("manifest-permission", "android.permission.INTERNET", 1),
        ]
    );
}

#[test]
fn manifest_selectors_that_are_not_declared_are_not_false_positives() {
    let fixture = Fixture::new();
    fixture.prepare();
    let artifact = fixture.path("artifacts/app.apkm");

    let output = scan(&fixture, &artifact, &["--json"]);
    assert_eq!(output.status.code(), Some(0), "{}", stderr(&output));
    let value = json_stdout(&output);

    let widgets = finding(&value, "manifest-widgets").expect("manifest-widgets finding");
    let selectors: Vec<&str> = widgets["surfaces"]
        .as_array()
        .expect("surfaces")
        .iter()
        .map(|surface| surface["selector"].as_str().expect("selector"))
        .collect();
    assert!(!selectors.contains(&"android.permission.RECORD_AUDIO"));
    assert!(!selectors.contains(&"com.example.MissingActivity"));

    assert!(
        finding(&value, "manifest-only").is_none(),
        "an undeclared manifest signature must not become a finding"
    );
    let absent_widgets = absent(&value, "manifest-only").expect("manifest-only absence");
    assert_eq!(
        absent_widgets["scope"],
        json!(["manifest-component", "manifest-permission"])
    );

    // Evidence recorded from manifest-only absence must verify against both the
    // catalog and the artifact bytes.
    let evidence_file = fixture.path("manifest-only-evidence.json");
    let output = evidence(
        &fixture,
        &artifact,
        "manifest-only",
        "1.0",
        Some("config.arm64_v8a"),
        Some(&evidence_file),
    );
    assert_eq!(output.status.code(), Some(0), "{}", stderr(&output));
    let artifact_arg = artifact.to_string_lossy().into_owned();
    let output = fixture.run(&[
        "insights",
        "verify",
        evidence_file.to_str().unwrap(),
        "--artifact",
        artifact_arg.as_str(),
    ]);
    assert_eq!(output.status.code(), Some(0), "{}", stderr(&output));
}

#[test]
fn unparseable_manifest_suppresses_manifest_absence_claims() {
    let fixture = Fixture::new();
    fixture.prepare();
    let artifact = fixture.write("artifacts/manifest-broken.apk", &base_apk());

    let output = scan(&fixture, &artifact, &["--json"]);
    assert_eq!(output.status.code(), Some(0), "{}", stderr(&output));
    let value = json_stdout(&output);
    assert_eq!(
        value["inspection"]["scope"],
        json!(["archive-path", "dex-class", "dex-string"])
    );
    assert!(
        absent(&value, "manifest-only").is_none(),
        "manifest-only absence must be suppressed when the manifest is unreadable"
    );
    let limitations: Vec<&str> = value["inspection"]["limitations"]
        .as_array()
        .expect("limitations")
        .iter()
        .map(|limitation| limitation.as_str().expect("limitation"))
        .collect();
    assert!(limitations.iter().any(|limitation| {
        limitation.contains("AndroidManifest.xml")
            && limitation.contains("manifest-component and manifest-permission")
            && limitation.contains("suppressed")
    }));

    // Matches from the permission side are still reported; only absence claims
    // that would span the unreadable component side are suppressed.
    let widgets = finding(&value, "manifest-widgets").expect("permission matches remain");
    let surfaces: Vec<&str> = widgets["surfaces"]
        .as_array()
        .expect("surfaces")
        .iter()
        .map(|surface| surface["surface"].as_str().expect("surface"))
        .collect();
    assert!(surfaces.contains(&"manifest-permission"));
    assert!(!surfaces.contains(&"manifest-component"));
}

#[test]
fn scan_without_build_tools_reports_byte_surfaces_only() {
    let fixture = Fixture::new();
    fixture.prepare();
    let artifact = fixture.path("artifacts/app.apk");
    let artifact_arg = artifact.to_string_lossy().into_owned();

    let output =
        fixture.run_without_build_tools(&["insights", "scan", artifact_arg.as_str(), "--json"]);
    assert_eq!(output.status.code(), Some(0), "{}", stderr(&output));
    let value = json_stdout(&output);
    assert_eq!(
        value["inspection"]["scope"],
        json!(["archive-path", "dex-class", "dex-string"])
    );
    let limitations: Vec<&str> = value["inspection"]["limitations"]
        .as_array()
        .expect("limitations")
        .iter()
        .map(|limitation| limitation.as_str().expect("limitation"))
        .collect();
    assert!(limitations.iter().any(|limitation| {
        limitation.contains("Android Build Tools not found")
            && limitation.contains("manifest surfaces were not evaluated")
    }));

    let firebase = finding(&value, "firebase-analytics").expect("byte-surface finding");
    let surfaces: Vec<&str> = firebase["surfaces"]
        .as_array()
        .expect("surfaces")
        .iter()
        .map(|surface| surface["surface"].as_str().expect("surface"))
        .collect();
    assert_eq!(surfaces, vec!["archive-path", "dex-class", "dex-string"]);

    for finding in value["findings"].as_array().expect("findings") {
        for surface in finding["surfaces"].as_array().expect("surfaces") {
            assert!(
                !surface["surface"]
                    .as_str()
                    .expect("surface")
                    .starts_with("manifest-"),
                "manifest surfaces must not be evaluated without Build Tools"
            );
        }
    }
    assert!(absent(&value, "manifest-only").is_none());
    for entry in value["notDetected"].as_array().expect("notDetected") {
        for scope in entry["scope"].as_array().expect("scope") {
            assert!(
                !scope.as_str().expect("scope").starts_with("manifest-"),
                "manifest absence claims must be suppressed without Build Tools"
            );
        }
    }
}

#[test]
fn catalog_validation_rejects_invalid_manifest_selector_lists() {
    let fixture = Fixture::new();
    fixture.prepare();
    let artifact = fixture.path("artifacts/app.apk");

    let cases = [
        (
            "permissions",
            json!(["android.permission.INTERNET", "android.permission.CAMERA"]),
            "sorted",
        ),
        (
            "permissions",
            json!(["android.permission.CAMERA", "android.permission.CAMERA"]),
            "sorted",
        ),
        (
            "permissions",
            json!(["android.permission.CAMERA", ""]),
            "must not be empty",
        ),
        (
            "components",
            json!([
                "com.example.MissingActivity",
                "com.example.ManifestActivity"
            ]),
            "sorted",
        ),
        (
            "components",
            json!(["com.example.ManifestActivity", "  "]),
            "must not be empty",
        ),
    ];
    for (field, values, expected) in cases {
        let mut catalog = catalog_document();
        let entry = catalog["implementations"]
            .as_array_mut()
            .expect("implementations")
            .iter_mut()
            .find(|entry| entry["implementationId"] == "manifest-widgets")
            .expect("manifest-widgets catalog entry");
        entry[field] = values;
        write_json(&fixture.catalog, &catalog);

        let output = scan(&fixture, &artifact, &["--json"]);
        assert_eq!(
            output.status.code(),
            Some(3),
            "{field} case must fail closed: {}",
            stderr(&output)
        );
        assert!(stdout(&output).is_empty());
        assert!(
            stderr(&output).contains(expected),
            "{field} case must name the validation failure, got: {}",
            stderr(&output)
        );
    }
}

#[test]
fn evidence_is_deterministic_and_verifies_with_and_without_artifact() {
    let fixture = Fixture::new();
    fixture.prepare();
    let artifact = fixture.path("artifacts/app.apkm");
    let first = fixture.path("evidence-1.json");
    let second = fixture.path("evidence-2.json");

    for path in [&first, &second] {
        let output = evidence(
            &fixture,
            &artifact,
            "target-1",
            "1.0",
            Some("config.arm64_v8a"),
            Some(path),
        );
        assert_eq!(output.status.code(), Some(0), "{}", stderr(&output));
    }
    assert_eq!(
        fs::read(&first).expect("first evidence"),
        fs::read(&second).expect("second evidence")
    );
    let value: Value =
        serde_json::from_slice(&fs::read(&first).expect("first evidence")).expect("JSON");
    assert!(value["target"]["candidateRevision"].is_null());

    let evidence_arg = first.to_string_lossy().into_owned();
    let artifact_arg = artifact.to_string_lossy().into_owned();
    let output = fixture.run(&[
        "insights",
        "verify",
        evidence_arg.as_str(),
        "--artifact",
        artifact_arg.as_str(),
        "--json",
    ]);
    assert_eq!(output.status.code(), Some(0), "{}", stderr(&output));
    let value = json_stdout(&output);
    assert_eq!(value["valid"], true);
    assert_eq!(value["artifactVerified"], true);
    assert_eq!(value["kind"], "apk-lab-insights-verification");

    let output = fixture.run(&["insights", "verify", evidence_arg.as_str(), "--json"]);
    assert_eq!(output.status.code(), Some(0), "{}", stderr(&output));
    assert_eq!(json_stdout(&output)["artifactVerified"], false);
}

#[test]
fn candidate_revision_round_trips_is_digest_bound_and_rejects_invalid_values() {
    let fixture = Fixture::new();
    fixture.prepare();
    let artifact = fixture.path("artifacts/app.apk");
    let revision_a = "0123456789abcdef0123456789abcdef01234567";
    let revision_b = "89abcdef0123456789abcdef0123456789abcdef";
    let first = fixture.path("revision-a.json");
    let second = fixture.path("revision-b.json");
    let omitted = fixture.path("revision-null.json");

    for (revision, path) in [
        (Some(revision_a), first.as_path()),
        (Some(revision_b), second.as_path()),
        (None, omitted.as_path()),
    ] {
        let output = evidence_with_revision(
            &fixture,
            &artifact,
            "target-1",
            "1.0",
            None,
            revision,
            Some(path),
        );
        assert_eq!(output.status.code(), Some(0), "{}", stderr(&output));
    }

    let first_value: Value =
        serde_json::from_slice(&fs::read(&first).expect("first evidence")).expect("JSON");
    let second_value: Value =
        serde_json::from_slice(&fs::read(&second).expect("second evidence")).expect("JSON");
    let omitted_value: Value =
        serde_json::from_slice(&fs::read(&omitted).expect("omitted evidence")).expect("JSON");
    assert_eq!(first_value["target"]["candidateRevision"], revision_a);
    assert_eq!(second_value["target"]["candidateRevision"], revision_b);
    assert!(omitted_value["target"]["candidateRevision"].is_null());
    assert_ne!(
        first_value["evidenceDigest"], second_value["evidenceDigest"],
        "candidateRevision must participate in the evidence digest"
    );

    let artifact_arg = artifact.to_string_lossy().into_owned();
    for (path, with_artifact) in [
        (first.as_path(), false),
        (first.as_path(), true),
        (omitted.as_path(), true),
    ] {
        let mut args = vec!["insights", "verify", path.to_str().expect("path"), "--json"];
        if with_artifact {
            args.push("--artifact");
            args.push(artifact_arg.as_str());
        }
        let output = fixture.run(&args);
        assert_eq!(output.status.code(), Some(0), "{}", stderr(&output));
        assert_eq!(json_stdout(&output)["valid"], true);
    }

    for invalid in [
        "A".repeat(40),
        "a".repeat(39),
        "g".repeat(40),
        String::new(),
    ] {
        let output = evidence_with_revision(
            &fixture,
            &artifact,
            "target-1",
            "1.0",
            None,
            Some(invalid.as_str()),
            None,
        );
        assert_eq!(
            output.status.code(),
            Some(2),
            "invalid revision {invalid:?} must be a usage error: {}",
            stderr(&output)
        );
        assert!(stdout(&output).is_empty());
        assert!(stderr(&output).contains("candidate"));
    }

    let mut tampered = first_value;
    tampered["target"]["candidateRevision"] = json!("A".repeat(40));
    let tampered_path = fixture.path("revision-invalid.json");
    fs::write(
        &tampered_path,
        serde_json::to_vec(&reseal(tampered)).expect("serialize"),
    )
    .expect("write");
    let output = fixture.run(&["insights", "verify", tampered_path.to_str().unwrap()]);
    assert_eq!(output.status.code(), Some(3), "{}", stderr(&output));
    assert!(stderr(&output).contains("candidateRevision"));
}

#[test]
fn evidence_rejects_identity_and_variant_mismatch() {
    let fixture = Fixture::new();
    fixture.prepare();
    let artifact = fixture.path("artifacts/app.apkm");
    let artifact_arg = artifact.to_string_lossy().into_owned();

    let output = fixture.run(&[
        "insights",
        "evidence",
        artifact_arg.as_str(),
        "--target",
        "target-1",
        "--package",
        "com.other.app",
        "--version",
        "1.0",
    ]);
    assert_eq!(output.status.code(), Some(3), "{}", stderr(&output));
    assert!(stdout(&output).is_empty());
    assert!(stderr(&output).contains("Insights error"));

    let output = fixture.run(&[
        "insights",
        "evidence",
        artifact_arg.as_str(),
        "--target",
        "target-1",
        "--package",
        "com.example.synthetic",
        "--version",
        "9.9",
    ]);
    assert_eq!(output.status.code(), Some(3));

    let output = fixture.run(&[
        "insights",
        "evidence",
        artifact_arg.as_str(),
        "--target",
        "target-1",
        "--package",
        "com.example.synthetic",
        "--version",
        "1.0",
        "--variant",
        "config.x86_64",
    ]);
    assert_eq!(output.status.code(), Some(3));
    assert!(stderr(&output).contains("variant"));

    let mismatch = fixture.path("variant-mismatch.json");
    let output = evidence(
        &fixture,
        &artifact,
        "target-1",
        "1.0",
        Some("config.arm64_v8a"),
        Some(&mismatch),
    );
    assert_eq!(output.status.code(), Some(0));
    let plain = fixture.path("artifacts/app.apk");
    let output = fixture.run(&[
        "insights",
        "verify",
        mismatch.to_str().unwrap(),
        "--artifact",
        plain.to_str().unwrap(),
    ]);
    assert_eq!(output.status.code(), Some(3), "{}", stderr(&output));
}

#[test]
fn missing_artifact_exits_two_and_traversal_is_invalid_artifact() {
    let fixture = Fixture::new();
    fixture.prepare();

    let output = scan(&fixture, &fixture.path("artifacts/missing.apkm"), &[]);
    assert_eq!(output.status.code(), Some(2), "{}", stderr(&output));
    assert!(stdout(&output).is_empty());
    assert!(stderr(&output).contains("Insights error"));

    let traversal = fixture.write(
        "artifacts/traversal.apkm",
        &zip_bytes(&[("base.apk", &base_apk()), ("../escape.apk", &split_apk())]),
    );
    let output = scan(&fixture, &traversal, &[]);
    assert_eq!(output.status.code(), Some(3), "{}", stderr(&output));
    assert!(stdout(&output).is_empty());
    assert!(stderr(&output).contains("Insights error"));

    // The outer container is clean; the inner APK is not.
    let unsplit_inner = zip_bytes(&[
        ("AndroidManifest.xml", b"manifest"),
        ("classes.dex", &dex(&["Lcom/example/Tracker;"])),
        ("../escape.txt", b"escape"),
    ]);
    let inner = fixture.write(
        "artifacts/inner-traversal.apkm",
        &apkm(&unsplit_inner, &split_apk(), "base.apk"),
    );
    let output = scan(&fixture, &inner, &[]);
    assert_eq!(output.status.code(), Some(3), "{}", stderr(&output));
    assert!(stderr(&output).contains("archive validation"));
}

#[test]
fn verify_detects_tampered_evidence_and_catalog_digest_mismatch() {
    let fixture = Fixture::new();
    fixture.prepare();
    let artifact = fixture.path("artifacts/app.apkm");
    let evidence_file = fixture.path("evidence.json");
    let output = evidence(
        &fixture,
        &artifact,
        "target-1",
        "1.0",
        Some("config.arm64_v8a"),
        Some(&evidence_file),
    );
    assert_eq!(output.status.code(), Some(0), "{}", stderr(&output));

    let mut value: Value =
        serde_json::from_slice(&fs::read(&evidence_file).expect("evidence")).expect("JSON");
    let count = value["findings"][0]["surfaces"][0]["matchCount"]
        .as_u64()
        .expect("match count");
    value["findings"][0]["surfaces"][0]["matchCount"] = json!(count + 1);
    let tampered = fixture.path("tampered.json");
    fs::write(
        &tampered,
        serde_json::to_vec(&value).expect("serialize tampered"),
    )
    .expect("write tampered");

    let output = fixture.run(&["insights", "verify", tampered.to_str().unwrap()]);
    assert_eq!(output.status.code(), Some(3), "{}", stderr(&output));
    assert!(stderr(&output).contains("evidenceDigest"));

    // Changing catalog content changes its canonical digest.
    let mut catalog: Value = serde_json::from_slice(&fs::read(&fixture.catalog).expect("catalog"))
        .expect("catalog JSON");
    catalog["implementations"]
        .as_array_mut()
        .expect("implementations")
        .push(json!({
            "implementationId": "added-after-evidence",
            "providerId": "example",
            "category": "other",
            "selectors": [{"surface": "dex-string", "selector": "never-present"}]
        }));
    write_json(&fixture.catalog, &catalog);

    let output = fixture.run(&[
        "insights",
        "verify",
        evidence_file.to_str().unwrap(),
        "--artifact",
        artifact.to_str().unwrap(),
    ]);
    assert_eq!(output.status.code(), Some(3), "{}", stderr(&output));
    assert!(stderr(&output).contains("catalog"));
}

#[test]
fn verify_fails_closed_on_missing_split_and_missing_artifact() {
    let fixture = Fixture::new();
    fixture.prepare();
    let artifact = fixture.path("artifacts/app.apkm");
    let evidence_file = fixture.path("evidence.json");
    let output = evidence(
        &fixture,
        &artifact,
        "target-1",
        "1.0",
        Some("config.arm64_v8a"),
        Some(&evidence_file),
    );
    assert_eq!(output.status.code(), Some(0), "{}", stderr(&output));

    let mut value: Value =
        serde_json::from_slice(&fs::read(&evidence_file).expect("evidence")).expect("JSON");
    value["artifact"]["splits"]
        .as_array_mut()
        .expect("splits")
        .push(json!({
            "name": "config.zzz",
            "sha256": "b".repeat(64),
            "sizeBytes": 1
        }));
    let mutated = reseal(value);
    let mutated_path = fixture.path("missing-split.json");
    fs::write(
        &mutated_path,
        serde_json::to_vec(&mutated).expect("serialize"),
    )
    .expect("write");
    let output = fixture.run(&[
        "insights",
        "verify",
        mutated_path.to_str().unwrap(),
        "--artifact",
        artifact.to_str().unwrap(),
    ]);
    assert_eq!(output.status.code(), Some(3), "{}", stderr(&output));
    assert!(stderr(&output).contains("missing split 'config.zzz'"));

    let output = fixture.run(&[
        "insights",
        "verify",
        evidence_file.to_str().unwrap(),
        "--artifact",
        fixture.path("artifacts/missing.apk").to_str().unwrap(),
    ]);
    assert_eq!(output.status.code(), Some(3), "{}", stderr(&output));
    assert!(stderr(&output).contains("Insights error"));
}

#[test]
fn compare_reports_identity_changes_added_removed_and_label_transitions() {
    let fixture = Fixture::new();
    fixture.prepare();
    let older_artifact = fixture.path("artifacts/app.apkm");
    let older = fixture.path("older.json");
    let output = evidence(
        &fixture,
        &older_artifact,
        "target-1",
        "1.0",
        Some("config.arm64_v8a"),
        Some(&older),
    );
    assert_eq!(output.status.code(), Some(0), "{}", stderr(&output));

    // Review amplitude after the older evidence was recorded.
    write_json(
        &fixture.registry,
        &registry_document(&[("amplitude-analytics", Some("amplitude"), "analytics")]),
    );

    let newer_artifact = fixture.path("artifacts/appv2.apk");
    let newer = fixture.path("newer.json");
    let output = evidence(
        &fixture,
        &newer_artifact,
        "target-2",
        "2.0",
        None,
        Some(&newer),
    );
    assert_eq!(output.status.code(), Some(0), "{}", stderr(&output));

    let output = fixture.run(&[
        "insights",
        "compare",
        older.to_str().unwrap(),
        newer.to_str().unwrap(),
        "--json",
    ]);
    assert_eq!(output.status.code(), Some(0), "{}", stderr(&output));
    let value = json_stdout(&output);
    assert_eq!(value["kind"], "apk-lab-insights-comparison");
    assert_eq!(value["identityChanged"], true);
    let fields: Vec<&str> = value["identity"]
        .as_array()
        .expect("identity")
        .iter()
        .map(|change| change["field"].as_str().expect("field"))
        .collect();
    let mut sorted = fields.clone();
    sorted.sort_unstable();
    assert_eq!(fields, sorted);
    assert!(fields.contains(&"artifact.sha256"));
    assert!(fields.contains(&"target.versionCode"));

    let added: Vec<&str> = value["addedFindings"]
        .as_array()
        .expect("added")
        .iter()
        .map(|finding| finding["implementationId"].as_str().expect("id"))
        .collect();
    assert_eq!(added, vec!["facebook-app-events"]);
    let removed: Vec<&str> = value["removedFindings"]
        .as_array()
        .expect("removed")
        .iter()
        .map(|finding| finding["implementationId"].as_str().expect("id"))
        .collect();
    assert_eq!(removed, vec!["firebase-analytics"]);

    let transitions = value["transitions"].as_array().expect("transitions");
    assert_eq!(transitions.len(), 1);
    assert_eq!(transitions[0]["implementationId"], "amplitude-analytics");
    assert_eq!(transitions[0]["olderPresence"], "candidate");
    assert_eq!(transitions[0]["newerPresence"], "reviewed-static-presence");
}

#[test]
fn malformed_dex_suppresses_absence_claims_and_keeps_parseable_matches() {
    let fixture = Fixture::new();
    fixture.prepare();

    let mut broken_dex = dex(&[
        "Lcom/google/firebase/analytics/FirebaseAnalytics;",
        "Lcom/amplitude/api/AmplitudeClient;",
        "Lcom/example/MixedSignal;",
    ]);
    assert!(broken_dex.len() > 0x80);
    broken_dex.truncate(0x80);
    let broken_apk = zip_bytes(&[
        ("AndroidManifest.xml", b"manifest"),
        ("classes.dex", &broken_dex),
    ]);
    let parseable_dex = dex(&["Lcom/google/firebase/analytics/FirebaseAnalytics;"]);
    let parseable_split = zip_bytes(&[
        ("AndroidManifest.xml", b"manifest-split"),
        ("classes.dex", &parseable_dex),
    ]);

    let artifact = fixture.write(
        "artifacts/malformed-dex.apkm",
        &apkm(&broken_apk, &parseable_split, "base.apk"),
    );
    let output = scan(&fixture, &artifact, &["--json"]);
    assert_eq!(output.status.code(), Some(0), "{}", stderr(&output));
    let value = json_stdout(&output);

    let matched = finding(&value, "firebase-analytics").expect("match from parseable split");
    assert_eq!(matched["presence"], "reviewed-static-presence");
    assert_eq!(matched["surfaces"].as_array().unwrap().len(), 1);
    assert_eq!(matched["surfaces"][0]["surface"], "dex-class");
    assert_eq!(matched["surfaces"][0]["matchCount"], 1);

    assert!(
        absent(&value, "firebase-crashlytics").is_none(),
        "dex-only absence claims must be suppressed when a DEX is unreadable"
    );
    assert!(
        absent(&value, "facebook-app-events").is_none(),
        "dex-only absence claims must be suppressed when a DEX is unreadable"
    );
    let narrowed = absent(&value, "mixed-signal").expect("archive-path absence remains valid");
    assert_eq!(narrowed["scope"], json!(["archive-path"]));

    let limitations: Vec<&str> = value["inspection"]["limitations"]
        .as_array()
        .expect("limitations")
        .iter()
        .map(|limitation| limitation.as_str().expect("limitation"))
        .collect();
    assert!(limitations
        .iter()
        .any(|limitation| limitation.contains("split 'base'")
            && limitation.contains("classes.dex")
            && limitation.contains("suppressed")));

    // Evidence built from an incomplete evaluation must still verify; the
    // narrowed notDetected scope is a supported document shape.
    let evidence_file = fixture.path("malformed-evidence.json");
    let output = evidence(
        &fixture,
        &artifact,
        "bad-dex",
        "1.0",
        Some("config.arm64_v8a"),
        Some(&evidence_file),
    );
    assert_eq!(output.status.code(), Some(0), "{}", stderr(&output));
    let evidence_value: Value =
        serde_json::from_slice(&fs::read(&evidence_file).expect("evidence")).expect("JSON");
    assert_eq!(
        absent(&evidence_value, "mixed-signal").expect("narrowed absence")["scope"],
        json!(["archive-path"])
    );
    let output = fixture.run(&["insights", "verify", evidence_file.to_str().unwrap()]);
    assert_eq!(output.status.code(), Some(0), "{}", stderr(&output));

    // If no DEX anywhere parses, absence is not a claim we can make at all.
    let broken_split = zip_bytes(&[
        ("AndroidManifest.xml", b"manifest-split"),
        ("classes.dex", &broken_dex),
    ]);
    let all_broken = fixture.write(
        "artifacts/all-broken-dex.apkm",
        &apkm(&broken_apk, &broken_split, "base.apk"),
    );
    let output = scan(&fixture, &all_broken, &[]);
    assert_eq!(output.status.code(), Some(3), "{}", stderr(&output));
    assert!(stdout(&output).is_empty());
    assert!(stderr(&output).contains("No split DEX could be parsed"));
    assert!(stderr(&output).contains("split 'base'"));
}

#[test]
fn report_orders_targets_and_implementations_deterministically() {
    let fixture = Fixture::new();
    fixture.prepare();
    let v1 = fixture.path("v1.json");
    let v2 = fixture.path("v2.json");
    assert_eq!(
        evidence(
            &fixture,
            &fixture.path("artifacts/app.apkm"),
            "target-1",
            "1.0",
            Some("config.arm64_v8a"),
            Some(&v1)
        )
        .status
        .code(),
        Some(0)
    );
    assert_eq!(
        evidence(
            &fixture,
            &fixture.path("artifacts/appv2.apk"),
            "target-2",
            "2.0",
            None,
            Some(&v2)
        )
        .status
        .code(),
        Some(0)
    );

    // Deliberately pass the newer evidence first.
    let output = fixture.run(&[
        "insights",
        "report",
        v2.to_str().unwrap(),
        v1.to_str().unwrap(),
        "--app",
        "com.example.synthetic",
        "--json",
    ]);
    assert_eq!(output.status.code(), Some(0), "{}", stderr(&output));
    let value = json_stdout(&output);
    assert_eq!(value["kind"], "apk-lab-insights-report");
    assert_eq!(value["targetCount"], 2);
    let versions: Vec<&str> = value["targets"]
        .as_array()
        .expect("targets")
        .iter()
        .map(|target| target["target"]["version"].as_str().expect("version"))
        .collect();
    assert_eq!(versions, vec!["1.0", "2.0"]);

    let ids: Vec<&str> = value["implementations"]
        .as_array()
        .expect("implementations")
        .iter()
        .map(|implementation| {
            implementation["implementationId"]
                .as_str()
                .expect("implementation id")
        })
        .collect();
    let mut sorted = ids.clone();
    sorted.sort_unstable();
    assert_eq!(ids, sorted);
    assert!(ids.contains(&"firebase-analytics"));
    assert!(ids.contains(&"firebase-crashlytics"));

    let crashlytics = value["implementations"]
        .as_array()
        .expect("implementations")
        .iter()
        .find(|implementation| implementation["implementationId"] == "firebase-crashlytics")
        .expect("crashlytics row");
    let statuses: Vec<&str> = crashlytics["targets"]
        .as_array()
        .expect("statuses")
        .iter()
        .map(|status| status["status"].as_str().expect("status"))
        .collect();
    assert_eq!(statuses, vec!["not-detected", "not-detected"]);

    let output = fixture.run(&[
        "insights",
        "report",
        v1.to_str().unwrap(),
        "--app",
        "com.other.app",
    ]);
    assert_eq!(output.status.code(), Some(2), "{}", stderr(&output));
}

fn assert_safe_js_numbers(value: &Value) {
    const MAX_SAFE: u64 = (1_u64 << 53) - 1;
    match value {
        Value::Number(number) => {
            let magnitude = number
                .as_i64()
                .map(i64::unsigned_abs)
                .or_else(|| number.as_u64())
                .expect("canonical fixture numbers must be integers");
            assert!(
                magnitude <= MAX_SAFE,
                "canonical fixture number {number} exceeds the safe JS integer range"
            );
        }
        Value::Array(items) => items.iter().for_each(assert_safe_js_numbers),
        Value::Object(map) => map.values().for_each(assert_safe_js_numbers),
        _ => {}
    }
}

fn assert_canonical_fixture(name: &str, require_safe_numbers: bool) {
    let path = Path::new(env!("CARGO_MANIFEST_DIR"))
        .join("tests/fixtures/insights")
        .join(name);
    let fixture: Value =
        serde_json::from_slice(&fs::read(&path).expect("read canonical fixture")).expect("JSON");
    let mut keys: Vec<&str> = fixture
        .as_object()
        .expect("fixture object")
        .keys()
        .map(String::as_str)
        .collect();
    keys.sort_unstable();
    assert_eq!(keys, vec!["canonical", "digest", "document"]);
    let document = fixture.get("document").expect("document");
    if require_safe_numbers {
        assert_safe_js_numbers(document);
    }
    let canonical = apk_lab::workspace::canonical_json(document).expect("canonical json");
    let digest = format!("{:x}", Sha256::digest(canonical.as_bytes()));
    assert_eq!(
        canonical,
        fixture["canonical"].as_str().expect("canonical field")
    );
    assert_eq!(digest, fixture["digest"].as_str().expect("digest field"));
}

#[test]
fn canonical_encoding_fixture_matches_rust_encoder() {
    assert_canonical_fixture("canonical-sample.json", false);
}

#[test]
fn canonical_safe_encoding_fixture_matches_rust_encoder() {
    assert_canonical_fixture("canonical-sample-safe.json", true);
}

#[test]
fn insights_help_screens_exit_zero() {
    let fixture = Fixture::new();
    for args in [
        &["insights", "--help"][..],
        &["insights", "scan", "--help"][..],
        &["insights", "evidence", "--help"][..],
        &["insights", "verify", "--help"][..],
        &["insights", "compare", "--help"][..],
        &["insights", "report", "--help"][..],
    ] {
        let output = fixture.run(args);
        assert_eq!(output.status.code(), Some(0), "help failed for {args:?}");
        assert!(output.stderr.is_empty(), "help must be stdout-only");
        assert!(stdout(&output).contains("Usage:"));
    }
    let output = fixture.run(&["insights", "bogus"]);
    assert_eq!(output.status.code(), Some(2));
    assert!(stdout(&output).is_empty());
}

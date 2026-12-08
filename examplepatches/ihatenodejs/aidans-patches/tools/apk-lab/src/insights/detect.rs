//! Artifact scanning: one full inspection plus static selector evaluation.
//!
//! The archive layer validates the container and materializes each split once;
//! this module then reads each materialized APK's member names, DEX tables and
//! decoded manifest permissions/components. No command helper re-inspects the
//! artifact, and manifest decoding reuses the shared parsers in
//! [`crate::manifest`] and [`crate::inspection`].

use super::{
    container_type_label, inspection_summary, Catalog, CatalogRef, Finding, FindingSurface,
    InsightsPaths, InspectionSummary, NotDetected, Presence, SplitSummary, Surface, BYTE_SCOPE,
    SCAN_KIND, SCHEMA_VERSION,
};
use crate::archives::{self, MaterializedApk, MaterializedApks};
use crate::dex_strings;
use crate::error::Error;
use crate::inspection::{self, InspectionOptions};
use crate::manifest;
use crate::models::{ArtifactInspection, ContainerType, SplitInfo};
use crate::process::{self, ProcessSpec};
use crate::tools::{find_build_tools_bin, sha256_file, ToolError};
use serde::{Deserialize, Serialize};
use std::collections::BTreeMap;
use std::fs::{self, File};
use std::io::{self, Read};
use std::path::Path;
use std::time::Duration;
use zip::ZipArchive;

/// DEX header bytes needed to locate the tables this scanner reads.
const DEX_HEADER_BYTES: usize = 0x70;
const DEX_STRING_IDS_SIZE_OFFSET: usize = 0x38;
const DEX_STRING_IDS_OFFSET_OFFSET: usize = 0x3C;
const DEX_TYPE_IDS_SIZE_OFFSET: usize = 0x40;
const DEX_TYPE_IDS_OFFSET_OFFSET: usize = 0x44;
const DEX_CLASS_DEFS_SIZE_OFFSET: usize = 0x60;
const DEX_CLASS_DEFS_OFFSET_OFFSET: usize = 0x64;

/// Artifact metadata derived from the inspected bytes.
#[derive(Debug, Clone, PartialEq, Eq, Serialize, Deserialize)]
#[serde(rename_all = "camelCase", deny_unknown_fields)]
pub struct ArtifactIdentity {
    pub package_name: String,
    pub version: String,
    pub version_code: u64,
    pub min_sdk: Option<u32>,
    pub target_sdk: Option<u32>,
}

/// Result of a catalog scan.
#[derive(Debug, Clone, PartialEq, Eq)]
pub struct ScanOutcome {
    pub artifact: super::ArtifactSummary,
    pub identity: ArtifactIdentity,
    pub catalog: CatalogRef,
    pub inspection: InspectionSummary,
    pub findings: Vec<Finding>,
    pub not_detected: Vec<NotDetected>,
}

/// Serialized scan report (no target identity; see `insights evidence`).
#[derive(Debug, Clone, PartialEq, Eq, Serialize)]
#[serde(rename_all = "camelCase")]
pub struct ScanReport {
    pub schema_version: u32,
    pub kind: &'static str,
    pub artifact: super::ArtifactSummary,
    pub identity: ArtifactIdentity,
    pub catalog: CatalogRef,
    pub inspection: InspectionSummary,
    pub findings: Vec<Finding>,
    pub not_detected: Vec<NotDetected>,
}

impl ScanReport {
    /// Projects a scan outcome onto its wire document.
    #[must_use]
    pub fn from_outcome(outcome: &ScanOutcome) -> Self {
        Self {
            schema_version: SCHEMA_VERSION,
            kind: SCAN_KIND,
            artifact: outcome.artifact.clone(),
            identity: outcome.identity.clone(),
            catalog: outcome.catalog.clone(),
            inspection: outcome.inspection.clone(),
            findings: outcome.findings.clone(),
            not_detected: outcome.not_detected.clone(),
        }
    }
}

/// Scans an artifact against the catalog at `paths`.
///
/// Manifest surfaces need Android Build Tools. When `aapt2` is unavailable the
/// scan still succeeds with byte surfaces and records that manifest surfaces
/// were not evaluated; a genuinely invalid artifact still fails closed.
pub fn scan_artifact(
    artifact_path: impl AsRef<Path>,
    options: &InspectionOptions,
    paths: &InsightsPaths,
) -> Result<ScanOutcome, Error> {
    let path = artifact_path.as_ref();
    match inspection::inspect_artifact_with_materialization(path, options) {
        Ok((inspection, materialized)) => {
            let (artifact, identity) = summarize(&inspection)?;
            scan_inspected(
                artifact,
                identity,
                &materialized,
                options,
                paths,
                &inspection.warnings,
            )
        }
        Err(error) if is_missing_aapt2(&error) => {
            let (artifact, identity, materialized) = summarize_without_build_tools(path)?;
            scan_inspected(
                artifact,
                identity,
                &materialized,
                options,
                paths,
                &[MISSING_BUILD_TOOLS_LIMITATION.to_owned()],
            )
        }
        Err(error) => Err(error),
    }
}

const MISSING_BUILD_TOOLS_LIMITATION: &str =
    "Android Build Tools not found; manifest surfaces were not evaluated";

fn scan_inspected(
    artifact: super::ArtifactSummary,
    identity: ArtifactIdentity,
    materialized: &MaterializedApks,
    options: &InspectionOptions,
    paths: &InsightsPaths,
    inspection_warnings: &[String],
) -> Result<ScanOutcome, Error> {
    let catalog = Catalog::load(paths)?;
    let detection = detect(&catalog, materialized, options)?;
    let Detection {
        findings,
        not_detected,
        limitations,
        scope,
    } = detection;
    let summary = inspection_summary(inspection_warnings, &limitations, &scope);
    Ok(ScanOutcome {
        artifact,
        identity,
        catalog: catalog.reference().clone(),
        inspection: summary,
        findings,
        not_detected,
    })
}

fn is_missing_aapt2(error: &Error) -> bool {
    matches!(
        error,
        Error::Usage(message)
            if message.contains("Android build tool 'aapt2' not found")
    )
}

/// Builds the path-free summary and materialization without `aapt2`.
///
/// Identity fields that badging normally supplies stay empty; byte surfaces,
/// split digests and sizes still come from the validated archive layer.
fn summarize_without_build_tools(
    path: &Path,
) -> Result<(super::ArtifactSummary, ArtifactIdentity, MaterializedApks), Error> {
    if !path.is_file() {
        return Err(Error::usage(format!(
            "Artifact not found: {}",
            path.display()
        )));
    }
    let safe_report = archives::inspect_safe_zip_path(path)?;
    if safe_report.container_type == ContainerType::Unknown {
        return Err(Error::invalid_artifact(format!(
            "Unsupported or unrecognized Android container format: {}",
            path.display()
        )));
    }
    let size_bytes = fs::metadata(path)
        .map_err(|error| Error::io(format!("read artifact {}", path.display()), error))?
        .len();
    let sha256 = hash_artifact(path)?;
    let format = container_type_label(safe_report.container_type).to_owned();
    let identity = ArtifactIdentity {
        package_name: String::new(),
        version: String::new(),
        version_code: 0,
        min_sdk: None,
        target_sdk: None,
    };

    if safe_report.container_type == ContainerType::Apk {
        let materialized = archives::materialize_artifact_apks(path, &[], true)?;
        let artifact = super::ArtifactSummary {
            format,
            sha256: sha256.clone(),
            size_bytes,
            signer_sha256: None,
            splits: vec![SplitSummary {
                name: "base".to_owned(),
                sha256,
                size_bytes,
            }],
        };
        return Ok((artifact, identity, materialized));
    }

    let mut split_rows = Vec::with_capacity(safe_report.apk_members.len());
    for member in &safe_report.apk_members {
        let filename = member.rsplit('/').next().unwrap_or(member.as_str());
        let split_name = filename.strip_suffix(".apk").unwrap_or(filename).to_owned();
        split_rows.push(SplitInfo {
            filename: member.clone(),
            split_name,
            sha256: String::new(),
            size: 0,
            is_base: false,
        });
    }
    let Some(base) = split_rows.iter_mut().find(|split| {
        split.split_name == "base"
            || split.filename == "base.apk"
            || split.filename.ends_with("/base.apk")
    }) else {
        return Err(Error::invalid_artifact(format!(
            "No base APK found in split container {}",
            path.display()
        )));
    };
    base.is_base = true;

    let (materialized, hashes) =
        archives::materialize_artifact_apks_hashed(path, &split_rows, false)?;
    let mut splits = Vec::with_capacity(hashes.len());
    for (apk, hash) in materialized.as_slice().iter().zip(hashes) {
        let split_size = fs::metadata(&apk.path)
            .map_err(|error| Error::io(format!("read split {}", apk.path.display()), error))?
            .len();
        splits.push(SplitSummary {
            name: apk.split_name.clone(),
            sha256: hash,
            size_bytes: split_size,
        });
    }
    splits.sort_by(|left, right| {
        left.name
            .cmp(&right.name)
            .then_with(|| left.sha256.cmp(&right.sha256))
    });
    for pair in splits.windows(2) {
        if pair[0].name == pair[1].name {
            return Err(Error::invalid_artifact(format!(
                "artifact has duplicate split name '{}'",
                pair[0].name
            )));
        }
    }
    Ok((
        super::ArtifactSummary {
            format,
            sha256,
            size_bytes,
            signer_sha256: None,
            splits,
        },
        identity,
        materialized,
    ))
}

fn hash_artifact(path: &Path) -> Result<String, Error> {
    sha256_file(path).map_err(|error| match error {
        ToolError::Io { context, kind } => {
            Error::io(context, io::Error::new(kind, "hash artifact"))
        }
        other => Error::invalid_artifact(other.message()),
    })
}

/// Inspects an artifact without evaluating the catalog.
///
/// Used by `insights verify --artifact` to recompute artifact and split digests.
pub fn inspect_artifact_summary(
    artifact_path: impl AsRef<Path>,
    options: &InspectionOptions,
) -> Result<(super::ArtifactSummary, ArtifactIdentity), Error> {
    let (inspection, _materialized) =
        inspection::inspect_artifact_with_materialization(artifact_path.as_ref(), options)?;
    summarize(&inspection)
}

/// Derives the path-free artifact summary and identity from an inspection.
pub fn summarize(
    inspection: &ArtifactInspection,
) -> Result<(super::ArtifactSummary, ArtifactIdentity), Error> {
    let mut splits = if inspection.container_type == ContainerType::Apk {
        vec![SplitSummary {
            name: "base".to_owned(),
            sha256: inspection.sha256.clone(),
            size_bytes: inspection.file_size,
        }]
    } else {
        inspection
            .splits
            .iter()
            .map(|split| SplitSummary {
                name: split.split_name.clone(),
                sha256: split.sha256.clone(),
                size_bytes: split.size,
            })
            .collect()
    };
    if splits.is_empty() {
        return Err(Error::invalid_artifact(format!(
            "artifact {} has no splits to record",
            inspection.package_name
        )));
    }
    splits.sort_by(|left, right| {
        left.name
            .cmp(&right.name)
            .then_with(|| left.sha256.cmp(&right.sha256))
    });
    for pair in splits.windows(2) {
        if pair[0].name == pair[1].name {
            return Err(Error::invalid_artifact(format!(
                "artifact has duplicate split name '{}'",
                pair[0].name
            )));
        }
    }
    for split in &splits {
        if !super::is_sha256(&split.sha256) {
            return Err(Error::invalid_artifact(format!(
                "split '{}' has an invalid SHA-256 digest",
                split.name
            )));
        }
    }
    if !super::is_sha256(&inspection.sha256) {
        return Err(Error::invalid_artifact(
            "artifact has an invalid SHA-256 digest",
        ));
    }

    Ok((
        super::ArtifactSummary {
            format: container_type_label(inspection.container_type).to_owned(),
            sha256: inspection.sha256.clone(),
            size_bytes: inspection.file_size,
            signer_sha256: inspection.signing_certificate_sha256.clone(),
            splits,
        },
        ArtifactIdentity {
            package_name: inspection.package_name.clone(),
            version: inspection.version_name.clone(),
            version_code: inspection.version_code,
            min_sdk: inspection.min_sdk,
            target_sdk: inspection.target_sdk,
        },
    ))
}

struct Detection {
    findings: Vec<Finding>,
    not_detected: Vec<NotDetected>,
    limitations: Vec<String>,
    scope: Vec<&'static str>,
}

/// Parses enough of the DEX container to prove that every string, type and
/// class table entry this scanner reads is present and resolvable. The public
/// extractors are deliberately lossy; this guard distinguishes "nothing
/// matched" from "the surface could not be evaluated".
fn validate_dex_structure(bytes: &[u8]) -> Result<(), String> {
    if bytes.len() < 4 || !bytes.starts_with(b"dex\n") {
        return Err("missing dex\\n magic".to_owned());
    }
    if bytes.len() < DEX_HEADER_BYTES {
        return Err(format!(
            "truncated DEX header ({} of {DEX_HEADER_BYTES} bytes)",
            bytes.len()
        ));
    }

    let string_ids_size = read_u32(bytes, DEX_STRING_IDS_SIZE_OFFSET);
    let string_ids_start = ensure_table(
        bytes,
        read_u32(bytes, DEX_STRING_IDS_OFFSET_OFFSET),
        string_ids_size,
        4,
        "string_ids",
    )?;
    let type_ids_size = read_u32(bytes, DEX_TYPE_IDS_SIZE_OFFSET);
    let type_ids_start = ensure_table(
        bytes,
        read_u32(bytes, DEX_TYPE_IDS_OFFSET_OFFSET),
        type_ids_size,
        4,
        "type_ids",
    )?;
    let class_defs_size = read_u32(bytes, DEX_CLASS_DEFS_SIZE_OFFSET);
    let class_defs_start = ensure_table(
        bytes,
        read_u32(bytes, DEX_CLASS_DEFS_OFFSET_OFFSET),
        class_defs_size,
        32,
        "class_defs",
    )?;

    for index in 0..string_ids_size as usize {
        let data_offset = read_u32(bytes, string_ids_start + index * 4) as usize;
        if data_offset >= bytes.len() {
            return Err(format!(
                "string_ids[{index}] data offset {data_offset} is outside the DEX"
            ));
        }
        let (_, uleb_length) = dex_strings::read_uleb128(bytes, data_offset).map_err(|error| {
            format!("string_ids[{index}] has an invalid ULEB128 length: {error}")
        })?;
        let value_start = data_offset.checked_add(uleb_length).ok_or_else(|| {
            format!("string_ids[{index}] data offset {data_offset} overflows the DEX")
        })?;
        if value_start >= bytes.len() || !bytes[value_start..].contains(&0) {
            return Err(format!("string_ids[{index}] is not NUL-terminated"));
        }
    }

    for index in 0..type_ids_size as usize {
        let string_index = read_u32(bytes, type_ids_start + index * 4);
        if string_index >= string_ids_size {
            return Err(format!(
                "type_ids[{index}] string index {string_index} is outside string_ids"
            ));
        }
    }

    for index in 0..class_defs_size as usize {
        let type_index = read_u32(bytes, class_defs_start + index * 32);
        if type_index >= type_ids_size {
            return Err(format!(
                "class_defs[{index}] type index {type_index} is outside type_ids"
            ));
        }
    }

    Ok(())
}

fn ensure_table(
    bytes: &[u8],
    offset: u32,
    count: u32,
    item_size: u64,
    label: &str,
) -> Result<usize, String> {
    if count == 0 {
        return Ok(0);
    }
    let end = u64::from(offset) + u64::from(count) * item_size;
    if end > bytes.len() as u64 {
        return Err(format!(
            "{label} table (offset {offset}, {count} entries) extends past the {}-byte DEX",
            bytes.len()
        ));
    }
    usize::try_from(offset)
        .map_err(|_| format!("{label} table offset {offset} does not fit this host"))
}

fn read_u32(bytes: &[u8], offset: usize) -> u32 {
    u32::from_le_bytes([
        bytes[offset],
        bytes[offset + 1],
        bytes[offset + 2],
        bytes[offset + 3],
    ])
}

fn detect(
    catalog: &Catalog,
    materialized: &MaterializedApks,
    options: &InspectionOptions,
) -> Result<Detection, Error> {
    let mut dex_class: BTreeMap<String, u64> = BTreeMap::new();
    let mut dex_string: BTreeMap<String, u64> = BTreeMap::new();
    let mut archive_path: BTreeMap<String, u64> = BTreeMap::new();
    let mut manifest_component: BTreeMap<String, u64> = BTreeMap::new();
    let mut manifest_permission: BTreeMap<String, u64> = BTreeMap::new();
    for implementation in catalog.implementations() {
        for selector in &implementation.selectors {
            let map = match selector.surface {
                Surface::DexClass => &mut dex_class,
                Surface::DexString => &mut dex_string,
                Surface::ArchivePath => &mut archive_path,
                Surface::ManifestComponent => &mut manifest_component,
                Surface::ManifestPermission => &mut manifest_permission,
            };
            map.entry(selector.selector.clone()).or_insert(0);
        }
    }

    let mut dex_members = 0usize;
    let mut parsed_dex = 0usize;
    let mut unreadable = Vec::new();
    for apk in materialized.as_slice() {
        // The outer container was validated before materialization. Validate
        // each inner APK too before reading member names or DEX bytes.
        crate::archives::inspect_safe_zip_path(&apk.path).map_err(|error| {
            Error::invalid_artifact(format!(
                "split '{}' failed archive validation: {}",
                apk.split_name,
                error.message()
            ))
        })?;
        let file = File::open(&apk.path).map_err(|error| {
            Error::io(
                format!("open materialized split {}", apk.path.display()),
                error,
            )
        })?;
        let mut archive = ZipArchive::new(file).map_err(|error| {
            Error::invalid_artifact(format!("open split zip {}: {error}", apk.path.display()))
        })?;
        let split_label = split_label(apk);
        let mut names = Vec::with_capacity(archive.len());
        for index in 0..archive.len() {
            let entry = archive
                .by_index(index)
                .map_err(|error| Error::invalid_artifact(format!("read split member: {error}")))?;
            let name = entry
                .name()
                .map_err(|error| Error::invalid_artifact(format!("read member name: {error}")))?
                .into_owned();
            names.push(name);
        }
        names.sort();
        for name in names {
            if let Some(count) = archive_path.get_mut(&name) {
                *count = count.saturating_add(1);
            }
            if !name.ends_with(".dex") {
                continue;
            }
            dex_members += 1;
            let mut entry = match archive.by_name(&name) {
                Ok(entry) => entry,
                Err(error) => {
                    unreadable.push(format!(
                        "{split_label} DEX '{name}' could not be read: {error}"
                    ));
                    continue;
                }
            };
            let mut bytes = Vec::new();
            if let Err(error) = entry.read_to_end(&mut bytes) {
                unreadable.push(format!(
                    "{split_label} DEX '{name}' could not be read: {error}"
                ));
                continue;
            }
            if let Err(reason) = validate_dex_structure(&bytes) {
                unreadable.push(format!(
                    "{split_label} DEX '{name}' could not be fully parsed: {reason}"
                ));
                continue;
            }
            parsed_dex += 1;
            for value in dex_strings::extract_strings_from_dex_bytes(&bytes) {
                if let Some(count) = dex_string.get_mut(&value) {
                    *count = count.saturating_add(1);
                }
            }
            for value in dex_strings::extract_class_descriptors_from_dex_bytes(&bytes) {
                if let Some(count) = dex_class.get_mut(&value) {
                    *count = count.saturating_add(1);
                }
            }
        }
    }

    if dex_members > 0 && parsed_dex == 0 {
        return Err(Error::invalid_artifact(format!(
            "No split DEX could be parsed: {}",
            unreadable.join("; ")
        )));
    }

    let dex_surfaces_complete = unreadable.is_empty();
    let mut limitations = Vec::new();
    if !dex_surfaces_complete {
        for reason in &unreadable {
            limitations.push(format!(
                "{reason}; absence claims for dex-class and dex-string were suppressed"
            ));
        }
    }

    let manifests_requested = !manifest_component.is_empty() || !manifest_permission.is_empty();
    let manifest_surfaces_complete = read_manifest_surfaces(
        materialized,
        options,
        &mut manifest_component,
        &mut manifest_permission,
        &mut limitations,
    )?;
    let mut scope: Vec<&'static str> = BYTE_SCOPE.to_vec();
    if manifests_requested && manifest_surfaces_complete {
        if !manifest_component.is_empty() {
            scope.push(Surface::ManifestComponent.as_str());
        }
        if !manifest_permission.is_empty() {
            scope.push(Surface::ManifestPermission.as_str());
        }
    }
    scope.sort_unstable();

    let mut findings = Vec::new();
    let mut not_detected = Vec::new();
    for implementation in catalog.implementations() {
        let mut surfaces = Vec::new();
        for selector in &implementation.selectors {
            let count = match selector.surface {
                Surface::DexClass => dex_class.get(&selector.selector).copied().unwrap_or(0),
                Surface::DexString => dex_string.get(&selector.selector).copied().unwrap_or(0),
                Surface::ArchivePath => archive_path.get(&selector.selector).copied().unwrap_or(0),
                Surface::ManifestComponent => manifest_component
                    .get(&selector.selector)
                    .copied()
                    .unwrap_or(0),
                Surface::ManifestPermission => manifest_permission
                    .get(&selector.selector)
                    .copied()
                    .unwrap_or(0),
            };
            if count > 0 {
                surfaces.push(FindingSurface {
                    surface: selector.surface.as_str().to_owned(),
                    selector: selector.selector.clone(),
                    match_count: count,
                });
            }
        }
        surfaces.sort_by(|left, right| {
            left.surface
                .cmp(&right.surface)
                .then_with(|| left.selector.cmp(&right.selector))
        });
        if surfaces.is_empty() {
            if implementation.reviewed {
                let mut scope: Vec<String> = implementation
                    .selectors
                    .iter()
                    .filter(|selector| {
                        (dex_surfaces_complete
                            || !matches!(selector.surface, Surface::DexClass | Surface::DexString))
                            && (manifest_surfaces_complete
                                || !matches!(
                                    selector.surface,
                                    Surface::ManifestComponent | Surface::ManifestPermission
                                ))
                    })
                    .map(|selector| selector.surface.as_str().to_owned())
                    .collect();
                scope.sort();
                scope.dedup();
                if !scope.is_empty() {
                    not_detected.push(NotDetected {
                        implementation_id: implementation.implementation_id.clone(),
                        provider_id: implementation.provider_id.clone(),
                        scope,
                    });
                }
            }
            continue;
        }
        findings.push(Finding {
            implementation_id: implementation.implementation_id.clone(),
            provider_id: implementation.provider_id.clone(),
            category: implementation.category.clone(),
            party: implementation.party.clone(),
            presence: if implementation.reviewed {
                Presence::ReviewedStaticPresence
            } else {
                Presence::Candidate
            },
            surfaces,
        });
    }
    findings.sort_by(|left, right| left.implementation_id.cmp(&right.implementation_id));
    not_detected.sort_by(|left, right| left.implementation_id.cmp(&right.implementation_id));
    Ok(Detection {
        findings,
        not_detected,
        limitations,
        scope,
    })
}

/// Human-readable label for a materialized split, without the host path.
fn split_label(apk: &MaterializedApk) -> String {
    match &apk.container_member {
        Some(member) => format!("split '{}' (member '{member}')", apk.split_name),
        None => format!("split '{}'", apk.split_name),
    }
}

/// Reads permissions and components from every materialized split manifest.
///
/// Permissions come from the shared `aapt2 dump badging` parser and components
/// from the shared xmltree parser, so this module never grows a second manifest
/// parser. A failure on any split marks both manifest surfaces incomplete: no
/// absence claim may span a manifest that was not fully decoded.
fn read_manifest_surfaces(
    materialized: &MaterializedApks,
    options: &InspectionOptions,
    components: &mut BTreeMap<String, u64>,
    permissions: &mut BTreeMap<String, u64>,
    limitations: &mut Vec<String>,
) -> Result<bool, Error> {
    let needs_components = !components.is_empty();
    let needs_permissions = !permissions.is_empty();
    if !needs_components && !needs_permissions {
        return Ok(true);
    }
    let aapt2 = match find_build_tools_bin(&options.env, "aapt2") {
        Ok(aapt2) => aapt2,
        Err(_) => {
            limitations.push(MISSING_BUILD_TOOLS_LIMITATION.to_owned());
            return Ok(false);
        }
    };
    let absence_label = manifest_absence_label(needs_components, needs_permissions);
    let mut complete = true;
    for apk in materialized.as_slice() {
        let label = split_label(apk);
        if needs_components {
            match manifest::read_manifest_components_with_timeout(
                &apk.path,
                &aapt2,
                None,
                options.timeout,
            ) {
                Ok(found) => {
                    for component in found {
                        if let Some(count) = components.get_mut(&component.name) {
                            *count = count.saturating_add(1);
                        }
                    }
                }
                Err(error) => {
                    complete = false;
                    limitations.push(format!(
                        "{label} AndroidManifest.xml components could not be parsed: {}; absence claims for {absence_label} were suppressed",
                        error.message()
                    ));
                }
            }
        }
        if needs_permissions {
            match read_split_permissions(&apk.path, &aapt2, options.timeout) {
                Ok(found) => {
                    for permission in found {
                        if let Some(count) = permissions.get_mut(&permission) {
                            *count = count.saturating_add(1);
                        }
                    }
                }
                Err(error) => {
                    complete = false;
                    limitations.push(format!(
                        "{label} AndroidManifest.xml permissions could not be parsed: {}; absence claims for {absence_label} were suppressed",
                        error.message()
                    ));
                }
            }
        }
    }
    Ok(complete)
}

fn manifest_absence_label(components: bool, permissions: bool) -> &'static str {
    match (components, permissions) {
        (true, true) => "manifest-component and manifest-permission",
        (true, false) => "manifest-component",
        (false, true) => "manifest-permission",
        (false, false) => "",
    }
}

/// Reads declared `uses-permission` names through the shared badging parser.
fn read_split_permissions(
    apk_path: &Path,
    aapt2: &Path,
    timeout: Duration,
) -> Result<Vec<String>, Error> {
    let spec = ProcessSpec::new(aapt2)
        .args([
            "dump".to_string(),
            "badging".to_string(),
            apk_path.to_string_lossy().into_owned(),
        ])
        .timeout(timeout);
    let output = process::run(&spec)?;
    if output.timed_out {
        return Err(Error::infrastructure(format!(
            "aapt2 dump badging timed out for {}",
            apk_path.display()
        )));
    }
    if !output.success() {
        let stderr: String = output
            .stderr
            .text_lossy()
            .trim()
            .chars()
            .take(200)
            .collect();
        return Err(Error::invalid_artifact(format!(
            "aapt2 dump badging returned code {} for {}: {stderr}",
            output.exit_code().unwrap_or(-1),
            apk_path.display()
        )));
    }
    inspection::parse_badging_text(&output.stdout.text_lossy())
        .map(|info| info.permissions)
        .map_err(|message| {
            Error::invalid_artifact(format!(
                "cannot parse manifest permissions for {}: {message}",
                apk_path.display()
            ))
        })
}

#[cfg(test)]
mod tests {
    use super::*;
    use crate::models::SplitInfo;

    fn inspection(container: ContainerType, splits: Vec<SplitInfo>) -> ArtifactInspection {
        ArtifactInspection {
            file_path: "/absolute/secret/app.apk".to_owned(),
            container_type: container,
            file_size: 42,
            sha256: "a".repeat(64),
            package_name: "com.example".to_owned(),
            version_name: "1.0".to_owned(),
            version_code: 7,
            min_sdk: Some(21),
            target_sdk: Some(34),
            signing_certificate_sha256: Some("b".repeat(64)),
            splits,
            dex_classes_count: 1,
            dex_methods_count: 2,
            dex_files: vec!["classes.dex".to_owned()],
            native_libraries: Vec::new(),
            resources: Vec::new(),
            assets: Vec::new(),
            warnings: Vec::new(),
        }
    }

    #[test]
    fn plain_apk_is_recorded_as_one_base_split_without_paths() {
        let (artifact, identity) = summarize(&inspection(ContainerType::Apk, Vec::new())).unwrap();
        assert_eq!(artifact.format, "APK");
        assert_eq!(artifact.splits.len(), 1);
        assert_eq!(artifact.splits[0].name, "base");
        assert_eq!(identity.package_name, "com.example");
        let encoded = serde_json::to_string(&artifact).unwrap();
        assert!(!encoded.contains("/absolute/secret"));
    }

    #[test]
    fn container_splits_are_sorted_and_unique() {
        let split = |name: &str, sha: char| SplitInfo {
            filename: format!("{name}.apk"),
            split_name: name.to_owned(),
            sha256: sha.to_string().repeat(64),
            size: 1,
            is_base: name == "base",
        };
        let (artifact, _) = summarize(&inspection(
            ContainerType::Apkm,
            vec![split("zeta", 'c'), split("base", 'a')],
        ))
        .unwrap();
        let names: Vec<&str> = artifact
            .splits
            .iter()
            .map(|split| split.name.as_str())
            .collect();
        assert_eq!(names, vec!["base", "zeta"]);
    }

    #[test]
    fn duplicate_split_names_are_rejected() {
        let split = |sha: char| SplitInfo {
            filename: "base.apk".to_owned(),
            split_name: "base".to_owned(),
            sha256: sha.to_string().repeat(64),
            size: 1,
            is_base: true,
        };
        assert!(summarize(&inspection(
            ContainerType::Apkm,
            vec![split('a'), split('b')]
        ))
        .is_err());
    }

    #[test]
    fn dex_structure_validation_rejects_truncated_and_misranged_tables() {
        assert!(validate_dex_structure(b"dex\nshort").is_err());

        let mut empty = vec![0_u8; DEX_HEADER_BYTES];
        empty[..8].copy_from_slice(b"dex\n035\0");
        assert!(validate_dex_structure(&empty).is_ok());

        let mut misranged = empty;
        misranged[0x38..0x3C].copy_from_slice(&1_u32.to_le_bytes());
        misranged[0x3C..0x40].copy_from_slice(&0x1000_u32.to_le_bytes());
        let error = validate_dex_structure(&misranged).expect_err("string table is out of range");
        assert!(error.contains("string_ids"));
    }
}

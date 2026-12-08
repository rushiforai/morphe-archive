//! Evidence documents: construction, structural validation, verification and
//! evidence-to-evidence comparison.
//!
//! Evidence contains no filesystem paths, no artifact bytes and no timestamp by
//! default. The digest covers every other field under canonical JSON, so a
//! single edited value invalidates the document even when formatting is
//! preserved.

use super::{
    canonical_digest, is_candidate_revision, is_sha256, validate_candidate_revision,
    validate_variant, ArtifactSummary, Catalog, CatalogRef, Finding, FindingSurface, InsightsPaths,
    InspectionSummary, NotDetected, Presence, SplitSummary, COMPARISON_KIND, EVIDENCE_KIND,
    SCHEMA_VERSION,
};
use crate::error::Error;
use crate::inspection::InspectionOptions;
use serde::{Deserialize, Serialize};
use serde_json::{json, Map, Value};
use std::collections::BTreeMap;
use std::fs;
use std::path::Path;

/// Caller-asserted target identity for an evidence document.
#[derive(Debug, Clone, PartialEq, Eq)]
pub struct EvidenceTarget {
    pub target_id: String,
    pub package_name: String,
    pub version: String,
    pub variant: Option<String>,
    pub candidate_revision: Option<String>,
}

/// One recorded static-presence document.
#[derive(Debug, Clone, PartialEq, Eq, Serialize, Deserialize)]
#[serde(rename_all = "camelCase", deny_unknown_fields)]
pub struct EvidenceDocument {
    pub schema_version: u32,
    pub kind: String,
    pub target: TargetRecord,
    pub artifact: ArtifactSummary,
    pub catalog: CatalogRef,
    pub inspection: InspectionSummary,
    pub findings: Vec<Finding>,
    pub not_detected: Vec<NotDetected>,
    pub evidence_digest: String,
    pub generated_at_iso: Option<String>,
}

/// Target identity as persisted in evidence.
#[derive(Debug, Clone, PartialEq, Eq, Serialize, Deserialize)]
#[serde(rename_all = "camelCase", deny_unknown_fields)]
pub struct TargetRecord {
    pub target_id: String,
    pub package_name: String,
    pub version: String,
    pub version_code: u64,
    pub variant: Option<String>,
    pub candidate_revision: Option<String>,
}

/// Artifact/catalog summary used by comparison input rows.
#[derive(Debug, Clone, PartialEq, Eq, Serialize)]
#[serde(rename_all = "camelCase")]
pub struct EvidenceSummary {
    pub target: TargetRecord,
    pub artifact: ArtifactSummary,
    pub catalog: CatalogRef,
    pub evidence_digest: String,
}

/// Outcome of verifying one evidence document.
#[derive(Debug, Clone, PartialEq, Eq)]
pub struct VerifyOutcome {
    pub document: EvidenceDocument,
    pub artifact_verified: bool,
}

/// One changed identity field between two evidence documents.
#[derive(Debug, Clone, PartialEq, Eq, Serialize)]
pub struct IdentityChange {
    pub field: String,
    pub older: Value,
    pub newer: Value,
}

/// A presence-label change for an implementation present in both documents.
#[derive(Debug, Clone, PartialEq, Eq, Serialize)]
#[serde(rename_all = "camelCase")]
pub struct PresenceTransition {
    pub implementation_id: String,
    pub older_presence: Presence,
    pub newer_presence: Presence,
}

/// Matched-surface changes for an implementation present in both documents.
#[derive(Debug, Clone, PartialEq, Eq, Serialize)]
#[serde(rename_all = "camelCase")]
pub struct SurfaceChange {
    pub implementation_id: String,
    pub added: Vec<FindingSurface>,
    pub removed: Vec<FindingSurface>,
}

/// Deterministic comparison of two evidence documents.
#[derive(Debug, Clone, PartialEq, Eq, Serialize)]
#[serde(rename_all = "camelCase")]
pub struct ComparisonReport {
    pub schema_version: u32,
    pub kind: &'static str,
    pub identity_changed: bool,
    pub identity: Vec<IdentityChange>,
    pub older: EvidenceSummary,
    pub newer: EvidenceSummary,
    pub added_findings: Vec<Finding>,
    pub removed_findings: Vec<Finding>,
    pub transitions: Vec<PresenceTransition>,
    pub surface_changes: Vec<SurfaceChange>,
}

/// Builds a canonical evidence document from a scan plus asserted target.
pub fn build_evidence(
    outcome: &super::ScanOutcome,
    target: &EvidenceTarget,
) -> Result<EvidenceDocument, Error> {
    ensure_non_empty("targetId", &target.target_id)?;
    ensure_non_empty("package", &target.package_name)?;
    ensure_non_empty("version", &target.version)?;
    if target.package_name != outcome.identity.package_name {
        return Err(Error::invalid_artifact(format!(
            "target package '{}' does not match artifact package '{}'",
            target.package_name, outcome.identity.package_name
        )));
    }
    if target.version != outcome.identity.version {
        return Err(Error::invalid_artifact(format!(
            "target version '{}' does not match artifact version '{}'",
            target.version, outcome.identity.version
        )));
    }
    if let Some(revision) = &target.candidate_revision {
        validate_candidate_revision(revision)?;
    }
    validate_variant(target.variant.as_deref(), &outcome.artifact)?;

    let mut value = json!({
        "schemaVersion": SCHEMA_VERSION,
        "kind": EVIDENCE_KIND,
        "target": {
            "targetId": target.target_id,
            "packageName": target.package_name,
            "version": target.version,
            "versionCode": outcome.identity.version_code,
            "variant": target.variant,
            "candidateRevision": target.candidate_revision,
        },
        "artifact": outcome.artifact,
        "catalog": outcome.catalog,
        "inspection": outcome.inspection,
        "findings": outcome.findings,
        "notDetected": outcome.not_detected,
        "generatedAtIso": Value::Null,
    });
    let digest = canonical_digest(&value)?;
    value
        .as_object_mut()
        .expect("evidence document is an object")
        .insert("evidenceDigest".to_owned(), Value::String(digest));
    let document: EvidenceDocument = serde_json::from_value(value)
        .map_err(|error| Error::invalid_artifact(format!("invalid evidence document: {error}")))?;
    validate_evidence_document(&document)?;
    Ok(document)
}

/// Reads and structurally validates an evidence document.
///
/// This checks field names, types, ordering and the evidence digest. It does
/// not need the catalog or an artifact.
pub fn read_evidence_file(path: &Path) -> Result<EvidenceDocument, Error> {
    let value = read_value(path)?;
    validate_evidence_value(&value)?;
    let document: EvidenceDocument = serde_json::from_value(value).map_err(|error| {
        Error::invalid_artifact(format!(
            "invalid evidence document {}: {error}",
            path.display()
        ))
    })?;
    validate_evidence_document(&document)?;
    Ok(document)
}

fn read_value(path: &Path) -> Result<Value, Error> {
    if !path.is_file() {
        return Err(Error::usage(format!(
            "Evidence not found: {}",
            path.display()
        )));
    }
    let bytes = fs::read(path)
        .map_err(|error| Error::io(format!("read evidence {}", path.display()), error))?;
    serde_json::from_slice(&bytes).map_err(|error| {
        Error::invalid_artifact(format!("cannot parse evidence {}: {error}", path.display()))
    })
}

/// Verifies digests, catalog identity and (optionally) the artifact bytes.
pub fn verify_evidence(
    evidence_path: &Path,
    artifact: Option<&Path>,
    options: &InspectionOptions,
    paths: &InsightsPaths,
) -> Result<VerifyOutcome, Error> {
    let document = read_evidence_file(evidence_path)?;
    let catalog = Catalog::load(paths)?;
    if catalog.reference() != &document.catalog {
        return Err(Error::invalid_artifact(format!(
            "evidence catalog {} v{} ({}) does not match the available catalog {} v{} ({})",
            document.catalog.id,
            document.catalog.version,
            document.catalog.sha256,
            catalog.reference().id,
            catalog.reference().version,
            catalog.reference().sha256
        )));
    }
    validate_labels(&document, &catalog)?;

    let mut artifact_verified = false;
    if let Some(artifact_path) = artifact {
        if !artifact_path.is_file() {
            return Err(Error::invalid_artifact(format!(
                "Artifact not found: {}",
                artifact_path.display()
            )));
        }
        let (artifact, identity) = super::inspect_artifact_summary(artifact_path, options)?;
        if artifact != document.artifact {
            return Err(artifact_mismatch(&document.artifact, &artifact));
        }
        if identity.package_name != document.target.package_name {
            return Err(Error::invalid_artifact(format!(
                "evidence target package '{}' does not match artifact package '{}'",
                document.target.package_name, identity.package_name
            )));
        }
        if identity.version != document.target.version {
            return Err(Error::invalid_artifact(format!(
                "evidence target version '{}' does not match artifact version '{}'",
                document.target.version, identity.version
            )));
        }
        if identity.version_code != document.target.version_code {
            return Err(Error::invalid_artifact(format!(
                "evidence target versionCode {} does not match artifact versionCode {}",
                document.target.version_code, identity.version_code
            )));
        }
        validate_variant(document.target.variant.as_deref(), &document.artifact)?;
        artifact_verified = true;
    }
    Ok(VerifyOutcome {
        document,
        artifact_verified,
    })
}

fn ensure_non_empty(label: &str, value: &str) -> Result<(), Error> {
    if value.is_empty() {
        return Err(Error::usage(format!("{label} requires a non-empty value")));
    }
    Ok(())
}

fn artifact_mismatch(expected: &ArtifactSummary, actual: &ArtifactSummary) -> Error {
    if expected.sha256 != actual.sha256 {
        return Error::invalid_artifact(format!(
            "artifact SHA-256 mismatch: evidence {} but artifact {}",
            expected.sha256, actual.sha256
        ));
    }
    if expected.size_bytes != actual.size_bytes {
        return Error::invalid_artifact(format!(
            "artifact size mismatch: evidence {} bytes but artifact {} bytes",
            expected.size_bytes, actual.size_bytes
        ));
    }
    if expected.format != actual.format {
        return Error::invalid_artifact(format!(
            "artifact format mismatch: evidence {} but artifact {}",
            expected.format, actual.format
        ));
    }
    if expected.signer_sha256 != actual.signer_sha256 {
        return Error::invalid_artifact("artifact signer mismatch between evidence and artifact");
    }
    let expected_splits: BTreeMap<&str, &SplitSummary> = expected
        .splits
        .iter()
        .map(|split| (split.name.as_str(), split))
        .collect();
    let actual_splits: BTreeMap<&str, &SplitSummary> = actual
        .splits
        .iter()
        .map(|split| (split.name.as_str(), split))
        .collect();
    for name in expected_splits.keys() {
        if !actual_splits.contains_key(name) {
            return Error::invalid_artifact(format!("missing split '{name}' in artifact"));
        }
    }
    for name in actual_splits.keys() {
        if !expected_splits.contains_key(name) {
            return Error::invalid_artifact(format!("unexpected split '{name}' in artifact"));
        }
    }
    for (name, split) in expected_splits {
        let actual = actual_splits[name];
        if split.sha256 != actual.sha256 {
            return Error::invalid_artifact(format!(
                "split '{name}' SHA-256 mismatch: evidence {} but artifact {}",
                split.sha256, actual.sha256
            ));
        }
        if split.size_bytes != actual.size_bytes {
            return Error::invalid_artifact(format!(
                "split '{name}' size mismatch: evidence {} bytes but artifact {} bytes",
                split.size_bytes, actual.size_bytes
            ));
        }
    }
    Error::invalid_artifact("artifact identity mismatch")
}

fn validate_labels(document: &EvidenceDocument, catalog: &Catalog) -> Result<(), Error> {
    let mut implementations: BTreeMap<&str, &super::CatalogImplementation> = BTreeMap::new();
    for implementation in catalog.implementations() {
        implementations.insert(implementation.implementation_id.as_str(), implementation);
    }
    for finding in &document.findings {
        let Some(implementation) = implementations.get(finding.implementation_id.as_str()) else {
            return Err(Error::invalid_artifact(format!(
                "evidence finding '{}' is not present in the available catalog",
                finding.implementation_id
            )));
        };
        let expected = if implementation.reviewed {
            Presence::ReviewedStaticPresence
        } else {
            Presence::Candidate
        };
        if finding.presence != expected {
            return Err(Error::invalid_artifact(format!(
                "evidence presence for '{}' is '{}' but the reviewed registry requires '{}'",
                finding.implementation_id,
                finding.presence.as_str(),
                expected.as_str()
            )));
        }
        if finding.provider_id != implementation.provider_id
            || finding.category != implementation.category
            || finding.party != implementation.party
        {
            return Err(Error::invalid_artifact(format!(
                "evidence labels for '{}' disagree with the available catalog",
                finding.implementation_id
            )));
        }
        if finding.surfaces.is_empty() {
            return Err(Error::invalid_artifact(format!(
                "evidence finding '{}' has no matched surfaces",
                finding.implementation_id
            )));
        }
        for surface in &finding.surfaces {
            let selector = implementation.selectors.iter().find(|candidate| {
                candidate.surface.as_str() == surface.surface
                    && candidate.selector == surface.selector
            });
            if selector.is_none() {
                return Err(Error::invalid_artifact(format!(
                    "evidence surface '{}:{}' is not in the available catalog",
                    surface.surface, surface.selector
                )));
            }
        }
    }
    for absent in &document.not_detected {
        let Some(implementation) = implementations.get(absent.implementation_id.as_str()) else {
            return Err(Error::invalid_artifact(format!(
                "evidence notDetected '{}' is not present in the available catalog",
                absent.implementation_id
            )));
        };
        if !implementation.reviewed {
            return Err(Error::invalid_artifact(format!(
                "evidence notDetected '{}' is not a reviewed implementation",
                absent.implementation_id
            )));
        }
        if absent.provider_id != implementation.provider_id {
            return Err(Error::invalid_artifact(format!(
                "evidence notDetected provider for '{}' disagrees with the catalog",
                absent.implementation_id
            )));
        }
        let catalog_surfaces: Vec<&str> = implementation
            .selectors
            .iter()
            .map(|selector| selector.surface.as_str())
            .collect();
        if absent.scope.is_empty()
            || absent
                .scope
                .iter()
                .any(|surface| !catalog_surfaces.contains(&surface.as_str()))
        {
            return Err(Error::invalid_artifact(format!(
                "evidence notDetected scope for '{}' records a surface that is not in the catalog",
                absent.implementation_id
            )));
        }
    }
    Ok(())
}

/// Compares two evidence documents without requiring the catalog or artifact.
pub fn compare_evidence(older_path: &Path, newer_path: &Path) -> Result<ComparisonReport, Error> {
    let older = read_evidence_file(older_path)?;
    let newer = read_evidence_file(newer_path)?;

    let older_fields = identity_fields(&older)?;
    let newer_fields = identity_fields(&newer)?;
    let mut identity = Vec::with_capacity(older_fields.len());
    let mut identity_changed = false;
    for ((field, older_value), (newer_field, newer_value)) in
        older_fields.into_iter().zip(newer_fields)
    {
        debug_assert_eq!(field, newer_field);
        if older_value != newer_value {
            identity_changed = true;
        }
        identity.push(IdentityChange {
            field: field.to_owned(),
            older: older_value,
            newer: newer_value,
        });
    }

    let older_findings: BTreeMap<&str, &Finding> = older
        .findings
        .iter()
        .map(|finding| (finding.implementation_id.as_str(), finding))
        .collect();
    let newer_findings: BTreeMap<&str, &Finding> = newer
        .findings
        .iter()
        .map(|finding| (finding.implementation_id.as_str(), finding))
        .collect();

    let added_findings = newer_findings
        .iter()
        .filter(|(id, _)| !older_findings.contains_key(*id))
        .map(|(_, finding)| (*finding).clone())
        .collect();
    let removed_findings = older_findings
        .iter()
        .filter(|(id, _)| !newer_findings.contains_key(*id))
        .map(|(_, finding)| (*finding).clone())
        .collect();

    let mut transitions = Vec::new();
    let mut surface_changes = Vec::new();
    for (id, older_finding) in &older_findings {
        let Some(newer_finding) = newer_findings.get(id) else {
            continue;
        };
        if older_finding.presence != newer_finding.presence {
            transitions.push(PresenceTransition {
                implementation_id: (*id).to_owned(),
                older_presence: older_finding.presence,
                newer_presence: newer_finding.presence,
            });
        }
        let older_surfaces: BTreeMap<(&str, &str), &FindingSurface> = older_finding
            .surfaces
            .iter()
            .map(|surface| {
                (
                    (surface.surface.as_str(), surface.selector.as_str()),
                    surface,
                )
            })
            .collect();
        let newer_surfaces: BTreeMap<(&str, &str), &FindingSurface> = newer_finding
            .surfaces
            .iter()
            .map(|surface| {
                (
                    (surface.surface.as_str(), surface.selector.as_str()),
                    surface,
                )
            })
            .collect();
        let added: Vec<FindingSurface> = newer_surfaces
            .iter()
            .filter(|(key, _)| !older_surfaces.contains_key(*key))
            .map(|(_, surface)| (*surface).clone())
            .collect();
        let removed: Vec<FindingSurface> = older_surfaces
            .iter()
            .filter(|(key, _)| !newer_surfaces.contains_key(*key))
            .map(|(_, surface)| (*surface).clone())
            .collect();
        if !added.is_empty() || !removed.is_empty() {
            surface_changes.push(SurfaceChange {
                implementation_id: (*id).to_owned(),
                added,
                removed,
            });
        }
    }

    Ok(ComparisonReport {
        schema_version: SCHEMA_VERSION,
        kind: COMPARISON_KIND,
        identity_changed,
        identity,
        older: summary(&older),
        newer: summary(&newer),
        added_findings,
        removed_findings,
        transitions,
        surface_changes,
    })
}

fn summary(document: &EvidenceDocument) -> EvidenceSummary {
    EvidenceSummary {
        target: document.target.clone(),
        artifact: document.artifact.clone(),
        catalog: document.catalog.clone(),
        evidence_digest: document.evidence_digest.clone(),
    }
}

fn identity_fields(document: &EvidenceDocument) -> Result<Vec<(&'static str, Value)>, Error> {
    let splits = serde_json::to_value(&document.artifact.splits)
        .map_err(|error| Error::runtime(format!("cannot serialize splits: {error}")))?;
    Ok(vec![
        ("artifact.format", json!(document.artifact.format)),
        ("artifact.sha256", json!(document.artifact.sha256)),
        (
            "artifact.signerSha256",
            json!(document.artifact.signer_sha256),
        ),
        ("artifact.sizeBytes", json!(document.artifact.size_bytes)),
        ("artifact.splits", splits),
        (
            "target.candidateRevision",
            json!(document.target.candidate_revision),
        ),
        ("target.packageName", json!(document.target.package_name)),
        ("target.targetId", json!(document.target.target_id)),
        ("target.variant", json!(document.target.variant)),
        ("target.version", json!(document.target.version)),
        ("target.versionCode", json!(document.target.version_code)),
    ])
}

/// Validates key sets, ordering and value shapes before deserialization.
pub fn validate_evidence_value(value: &Value) -> Result<(), Error> {
    exact_keys(
        value,
        &[
            "schemaVersion",
            "kind",
            "target",
            "artifact",
            "catalog",
            "inspection",
            "findings",
            "notDetected",
            "evidenceDigest",
            "generatedAtIso",
        ],
        "evidence",
    )?;
    let object = value.as_object().expect("exact_keys ensures object");
    if object["schemaVersion"].as_u64() != Some(u64::from(SCHEMA_VERSION)) {
        return Err(Error::invalid_artifact(format!(
            "unsupported evidence schemaVersion {}",
            object["schemaVersion"]
        )));
    }
    if object["kind"].as_str() != Some(EVIDENCE_KIND) {
        return Err(Error::invalid_artifact(format!(
            "unexpected evidence kind {}",
            object["kind"]
        )));
    }
    let target = &object["target"];
    exact_keys(
        target,
        &[
            "targetId",
            "packageName",
            "version",
            "versionCode",
            "variant",
            "candidateRevision",
        ],
        "evidence target",
    )?;
    let artifact = &object["artifact"];
    exact_keys(
        artifact,
        &["format", "sha256", "sizeBytes", "signerSha256", "splits"],
        "evidence artifact",
    )?;
    require_non_empty_string(target, "targetId", "evidence target")?;
    require_non_empty_string(target, "packageName", "evidence target")?;
    require_non_empty_string(target, "version", "evidence target")?;
    if target["versionCode"].as_u64().is_none() {
        return Err(Error::invalid_artifact(
            "evidence target versionCode must be an unsigned integer",
        ));
    }
    for key in ["variant", "candidateRevision"] {
        if !target[key].is_null() && target[key].as_str().is_none() {
            return Err(Error::invalid_artifact(format!(
                "evidence target {key} must be a string or null"
            )));
        }
    }
    if target["candidateRevision"]
        .as_str()
        .is_some_and(|revision| !is_candidate_revision(revision))
    {
        return Err(Error::invalid_artifact(
            "evidence target candidateRevision must be exactly 40 lowercase hexadecimal characters",
        ));
    }
    require_non_empty_string(artifact, "format", "evidence artifact")?;
    require_sha256(artifact, "sha256", "evidence artifact")?;
    if artifact["sizeBytes"].as_u64().is_none() {
        return Err(Error::invalid_artifact(
            "evidence artifact sizeBytes must be an unsigned integer",
        ));
    }
    if !artifact["signerSha256"].is_null() {
        require_sha256(artifact, "signerSha256", "evidence artifact")?;
    }
    let splits = artifact["splits"]
        .as_array()
        .ok_or_else(|| Error::invalid_artifact("evidence artifact splits must be an array"))?;
    if splits.is_empty() {
        return Err(Error::invalid_artifact(
            "evidence artifact splits must not be empty",
        ));
    }
    let mut previous_name: Option<&str> = None;
    for split in splits {
        exact_keys(split, &["name", "sha256", "sizeBytes"], "evidence split")?;
        require_non_empty_string(split, "name", "evidence split")?;
        require_sha256(split, "sha256", "evidence split")?;
        if split["sizeBytes"].as_u64().is_none() {
            return Err(Error::invalid_artifact(
                "evidence split sizeBytes must be an unsigned integer",
            ));
        }
        let name = split["name"].as_str().expect("validated name");
        if let Some(previous) = previous_name {
            if previous >= name {
                return Err(Error::invalid_artifact(
                    "evidence artifact splits must be sorted by name",
                ));
            }
        }
        previous_name = Some(name);
    }
    let catalog = &object["catalog"];
    exact_keys(catalog, &["id", "version", "sha256"], "evidence catalog")?;
    require_non_empty_string(catalog, "id", "evidence catalog")?;
    require_non_empty_string(catalog, "version", "evidence catalog")?;
    require_sha256(catalog, "sha256", "evidence catalog")?;
    let inspection = &object["inspection"];
    exact_keys(
        inspection,
        &["toolVersion", "scope", "limitations"],
        "evidence inspection",
    )?;
    require_non_empty_string(inspection, "toolVersion", "evidence inspection")?;
    require_sorted_strings(inspection, "scope", "evidence inspection")?;
    require_sorted_strings(inspection, "limitations", "evidence inspection")?;

    let findings = object["findings"]
        .as_array()
        .ok_or_else(|| Error::invalid_artifact("evidence findings must be an array"))?;
    let mut previous_id: Option<&str> = None;
    for finding in findings {
        exact_keys(
            finding,
            &[
                "implementationId",
                "providerId",
                "category",
                "party",
                "presence",
                "surfaces",
            ],
            "evidence finding",
        )?;
        let id = require_non_empty_string(finding, "implementationId", "evidence finding")?;
        if let Some(previous) = previous_id {
            if previous >= id {
                return Err(Error::invalid_artifact(
                    "evidence findings must be sorted by implementationId",
                ));
            }
        }
        previous_id = Some(id);
        let provider = &finding["providerId"];
        if !provider.is_null() && provider.as_str().is_none_or(str::is_empty) {
            return Err(Error::invalid_artifact(
                "evidence finding providerId must be a non-empty string or null",
            ));
        }
        require_non_empty_string(finding, "category", "evidence finding")?;
        match finding["party"].as_str() {
            Some("first-party" | "third-party" | "unknown") => {}
            _ => {
                return Err(Error::invalid_artifact(
                    "evidence finding party must be first-party, third-party or unknown",
                ));
            }
        }
        match finding["presence"].as_str() {
            Some("candidate" | "reviewed-static-presence") => {}
            _ => {
                return Err(Error::invalid_artifact(
                    "evidence finding presence must be candidate or reviewed-static-presence",
                ));
            }
        }
        let surfaces = finding["surfaces"]
            .as_array()
            .ok_or_else(|| Error::invalid_artifact("evidence finding surfaces must be an array"))?;
        if surfaces.is_empty() {
            return Err(Error::invalid_artifact(
                "evidence finding surfaces must not be empty",
            ));
        }
        let mut previous_surface: Option<(&str, &str)> = None;
        for surface in surfaces {
            exact_keys(
                surface,
                &["surface", "selector", "matchCount"],
                "evidence surface",
            )?;
            require_non_empty_string(surface, "surface", "evidence surface")?;
            require_non_empty_string(surface, "selector", "evidence surface")?;
            if surface["matchCount"]
                .as_u64()
                .is_none_or(|count| count == 0)
            {
                return Err(Error::invalid_artifact(
                    "evidence surface matchCount must be a positive integer",
                ));
            }
            let key = (
                surface["surface"].as_str().expect("validated surface"),
                surface["selector"].as_str().expect("validated selector"),
            );
            if let Some(previous) = previous_surface {
                if previous >= key {
                    return Err(Error::invalid_artifact(
                        "evidence finding surfaces must be sorted by surface and selector",
                    ));
                }
            }
            previous_surface = Some(key);
        }
    }

    let absent = object["notDetected"]
        .as_array()
        .ok_or_else(|| Error::invalid_artifact("evidence notDetected must be an array"))?;
    let mut previous_absent: Option<&str> = None;
    for entry in absent {
        exact_keys(
            entry,
            &["implementationId", "providerId", "scope"],
            "evidence notDetected",
        )?;
        let id = require_non_empty_string(entry, "implementationId", "evidence notDetected")?;
        if let Some(previous) = previous_absent {
            if previous >= id {
                return Err(Error::invalid_artifact(
                    "evidence notDetected must be sorted by implementationId",
                ));
            }
        }
        previous_absent = Some(id);
        let provider = &entry["providerId"];
        if !provider.is_null() && provider.as_str().is_none_or(str::is_empty) {
            return Err(Error::invalid_artifact(
                "evidence notDetected providerId must be a non-empty string or null",
            ));
        }
        require_sorted_strings(entry, "scope", "evidence notDetected")?;
        if entry["scope"]
            .as_array()
            .is_some_and(|values| values.is_empty())
        {
            return Err(Error::invalid_artifact(
                "evidence notDetected scope must not be empty",
            ));
        }
    }

    require_sha256(value, "evidenceDigest", "evidence")?;
    if !object["generatedAtIso"].is_null() && object["generatedAtIso"].as_str().is_none() {
        return Err(Error::invalid_artifact(
            "evidence generatedAtIso must be a string or null",
        ));
    }

    let digest = recompute_digest(value)?;
    if digest != object["evidenceDigest"].as_str().unwrap_or_default() {
        return Err(Error::invalid_artifact(
            "evidenceDigest does not match the canonical document",
        ));
    }
    Ok(())
}

/// Recomputes the digest over every field except `evidenceDigest`.
pub fn recompute_digest(value: &Value) -> Result<String, Error> {
    let object = value
        .as_object()
        .ok_or_else(|| Error::invalid_artifact("evidence document must be an object"))?;
    let mut copy: Map<String, Value> = object.clone();
    copy.remove("evidenceDigest");
    canonical_digest(&Value::Object(copy))
}

fn validate_evidence_document(document: &EvidenceDocument) -> Result<(), Error> {
    if document.kind != EVIDENCE_KIND {
        return Err(Error::invalid_artifact("unexpected evidence kind"));
    }
    if document.schema_version != SCHEMA_VERSION {
        return Err(Error::invalid_artifact(
            "unsupported evidence schemaVersion",
        ));
    }
    if !is_sha256(&document.evidence_digest) {
        return Err(Error::invalid_artifact(
            "evidenceDigest must be a lowercase SHA-256",
        ));
    }
    if document
        .target
        .candidate_revision
        .as_deref()
        .is_some_and(|revision| !is_candidate_revision(revision))
    {
        return Err(Error::invalid_artifact(
            "evidence target candidateRevision must be exactly 40 lowercase hexadecimal characters",
        ));
    }
    for split in &document.artifact.splits {
        if !is_sha256(&split.sha256) {
            return Err(Error::invalid_artifact("evidence split SHA-256 is invalid"));
        }
    }
    validate_variant(document.target.variant.as_deref(), &document.artifact)?;
    Ok(())
}

fn exact_keys(value: &Value, expected: &[&str], context: &str) -> Result<(), Error> {
    let object = value
        .as_object()
        .ok_or_else(|| Error::invalid_artifact(format!("{context} must be an object")))?;
    let mut actual: Vec<&str> = object.keys().map(String::as_str).collect();
    actual.sort_unstable();
    let mut expected_sorted = expected.to_vec();
    expected_sorted.sort_unstable();
    if actual != expected_sorted {
        return Err(Error::invalid_artifact(format!(
            "{context} must contain exactly {expected_sorted:?}, found {actual:?}"
        )));
    }
    Ok(())
}

fn require_non_empty_string<'a>(
    value: &'a Value,
    key: &str,
    context: &str,
) -> Result<&'a str, Error> {
    match value[key].as_str() {
        Some(text) if !text.is_empty() => Ok(text),
        _ => Err(Error::invalid_artifact(format!(
            "{context} {key} must be a non-empty string"
        ))),
    }
}

fn require_sha256(value: &Value, key: &str, context: &str) -> Result<(), Error> {
    match value[key].as_str() {
        Some(text) if is_sha256(text) => Ok(()),
        _ => Err(Error::invalid_artifact(format!(
            "{context} {key} must be a lowercase 64-character SHA-256"
        ))),
    }
}

fn require_sorted_strings(value: &Value, key: &str, context: &str) -> Result<(), Error> {
    let array = value[key]
        .as_array()
        .ok_or_else(|| Error::invalid_artifact(format!("{context} {key} must be an array")))?;
    let mut previous: Option<&str> = None;
    for item in array {
        let Some(text) = item.as_str() else {
            return Err(Error::invalid_artifact(format!(
                "{context} {key} must contain only strings"
            )));
        };
        if text.is_empty() {
            return Err(Error::invalid_artifact(format!(
                "{context} {key} must not contain empty strings"
            )));
        }
        if let Some(previous) = previous {
            if previous >= text {
                return Err(Error::invalid_artifact(format!(
                    "{context} {key} must be sorted and unique"
                )));
            }
        }
        previous = Some(text);
    }
    Ok(())
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn exact_key_validation_rejects_extra_fields() {
        let value = json!({"a": 1, "b": 2});
        assert!(exact_keys(&value, &["a"], "test").is_err());
        assert!(exact_keys(&value, &["a", "b"], "test").is_ok());
    }

    #[test]
    fn digest_changes_when_a_value_changes() {
        let value = json!({"a": 1, "evidenceDigest": "x"});
        let first = recompute_digest(&value).unwrap();
        let mut changed = value.clone();
        changed["a"] = json!(2);
        assert_ne!(first, recompute_digest(&changed).unwrap());
    }
}

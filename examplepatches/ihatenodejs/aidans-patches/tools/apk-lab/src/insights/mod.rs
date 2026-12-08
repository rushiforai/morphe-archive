//! Static insights detection, evidence documents, verification and reporting.
//!
//! This module is deliberately self-contained: it reuses the archive layer and
//! the single full artifact inspection entry point, then reads DEX string and
//! class tables, APK member names, and decoded manifest permissions and
//! components. It never executes the target, observes traffic, or claims that a
//! patch works.
//!
//! Detected presence is labelled `reviewed-static-presence` only when the
//! implementation id exists in the repository's canonical reviewed registry
//! (`insights/registry/implementations.json`). Every other match stays a
//! `candidate`. Absence (`notDetected`) is scoped to catalog signatures that
//! were actually evaluated; it is never a global "not installed" claim.

mod catalog;
mod detect;
mod evidence;
mod report;

pub use catalog::{Catalog, CatalogImplementation, CatalogSelector, Surface};
pub use detect::{
    inspect_artifact_summary, scan_artifact, ArtifactIdentity, ScanOutcome, ScanReport,
};
pub use evidence::{
    build_evidence, compare_evidence, read_evidence_file, verify_evidence, ComparisonReport,
    EvidenceDocument, EvidenceSummary, EvidenceTarget, PresenceTransition, SurfaceChange,
    TargetRecord, VerifyOutcome,
};
pub use report::{build_report, InsightsReport, ReportImplementation, ReportStatus, ReportTarget};

use crate::error::Error;
use crate::models::ContainerType;
use crate::workspace::compute_digest;
use serde::{Deserialize, Serialize};
use std::path::{Path, PathBuf};

/// Evidence, scan, comparison and report payload schema version.
pub const SCHEMA_VERSION: u32 = 1;
/// Evidence document discriminator.
pub const EVIDENCE_KIND: &str = "apk-lab-insights-evidence";
/// Scan report discriminator.
pub const SCAN_KIND: &str = "apk-lab-insights-scan";
/// Comparison document discriminator.
pub const COMPARISON_KIND: &str = "apk-lab-insights-comparison";
/// Aggregate report discriminator.
pub const REPORT_KIND: &str = "apk-lab-insights-report";
/// Catalog file, relative to the repository root.
pub const CATALOG_RELATIVE_PATH: &str = "tools/apk-lab/insights/catalog-v1.json";
/// Canonical reviewed implementation registry, relative to the repository root.
pub const REGISTRY_RELATIVE_PATH: &str = "insights/registry/implementations.json";

/// Detection surfaces a fully evaluated scan can cover, in canonical order.
pub const SCOPE: [&str; 5] = [
    "archive-path",
    "dex-class",
    "dex-string",
    "manifest-component",
    "manifest-permission",
];

/// Detection surfaces that do not require decoding `AndroidManifest.xml`.
pub const BYTE_SCOPE: [&str; 3] = ["archive-path", "dex-class", "dex-string"];

/// Limitations recorded in every evidence document, in canonical order.
const LIMITATIONS: [&str; 3] = [
    "absence is limited to catalog signatures evaluated under static inspection",
    "no patch-effect evidence; inspected bytes are the unmodified artifact",
    "static artifact inspection only; no runtime, traffic, or device observation",
];

/// Files that define the detection vocabulary.
#[derive(Debug, Clone, PartialEq, Eq)]
pub struct InsightsPaths {
    pub catalog: PathBuf,
    pub registry: PathBuf,
}

impl InsightsPaths {
    /// Resolves the catalog and reviewed registry beneath a repository root.
    #[must_use]
    pub fn from_repo_root(root: impl AsRef<Path>) -> Self {
        let root = root.as_ref();
        Self {
            catalog: root.join(CATALOG_RELATIVE_PATH),
            registry: root.join(REGISTRY_RELATIVE_PATH),
        }
    }
}

/// Reference to the exact catalog used for a scan.
#[derive(Debug, Clone, PartialEq, Eq, Serialize, Deserialize)]
#[serde(deny_unknown_fields)]
pub struct CatalogRef {
    pub id: String,
    pub version: String,
    pub sha256: String,
}

/// Presence label for a detected implementation.
#[derive(Debug, Clone, Copy, PartialEq, Eq, PartialOrd, Ord, Serialize, Deserialize)]
pub enum Presence {
    #[serde(rename = "candidate")]
    Candidate,
    #[serde(rename = "reviewed-static-presence")]
    ReviewedStaticPresence,
}

impl Presence {
    /// Stable wire label.
    #[must_use]
    pub const fn as_str(self) -> &'static str {
        match self {
            Self::Candidate => "candidate",
            Self::ReviewedStaticPresence => "reviewed-static-presence",
        }
    }
}

/// One selector that matched, with the number of observations.
#[derive(Debug, Clone, PartialEq, Eq, Serialize, Deserialize)]
#[serde(rename_all = "camelCase", deny_unknown_fields)]
pub struct FindingSurface {
    pub surface: String,
    pub selector: String,
    pub match_count: u64,
}

/// One implementation detected in the artifact.
#[derive(Debug, Clone, PartialEq, Eq, Serialize, Deserialize)]
#[serde(rename_all = "camelCase", deny_unknown_fields)]
pub struct Finding {
    pub implementation_id: String,
    pub provider_id: Option<String>,
    pub category: String,
    pub party: String,
    pub presence: Presence,
    pub surfaces: Vec<FindingSurface>,
}

/// One catalog implementation whose signatures were evaluated but absent.
#[derive(Debug, Clone, PartialEq, Eq, Serialize, Deserialize)]
#[serde(rename_all = "camelCase", deny_unknown_fields)]
pub struct NotDetected {
    pub implementation_id: String,
    pub provider_id: Option<String>,
    pub scope: Vec<String>,
}

/// One split of an artifact, without filesystem paths.
#[derive(Debug, Clone, PartialEq, Eq, Serialize, Deserialize)]
#[serde(rename_all = "camelCase", deny_unknown_fields)]
pub struct SplitSummary {
    pub name: String,
    pub sha256: String,
    pub size_bytes: u64,
}

/// Artifact identity independent of the machine that inspected it.
#[derive(Debug, Clone, PartialEq, Eq, Serialize, Deserialize)]
#[serde(rename_all = "camelCase", deny_unknown_fields)]
pub struct ArtifactSummary {
    pub format: String,
    pub sha256: String,
    pub size_bytes: u64,
    pub signer_sha256: Option<String>,
    pub splits: Vec<SplitSummary>,
}

/// Summary of what the static inspection did and did not cover.
#[derive(Debug, Clone, PartialEq, Eq, Serialize, Deserialize)]
#[serde(rename_all = "camelCase", deny_unknown_fields)]
pub struct InspectionSummary {
    pub tool_version: String,
    pub scope: Vec<String>,
    pub limitations: Vec<String>,
}

/// Builds the inspection summary recorded in scan and evidence documents.
///
/// `scope` is the set of surfaces the run actually completed; callers narrow
/// it when a surface could not be fully evaluated. Existing inspection warnings
/// and detection-time limitations are carried through instead of being
/// discarded, so a document cannot claim more scope than the run completed.
#[must_use]
pub fn inspection_summary(
    inspection_warnings: &[String],
    detection_limitations: &[String],
    scope: &[&'static str],
) -> InspectionSummary {
    let mut limitations: Vec<String> = LIMITATIONS
        .iter()
        .map(|value| (*value).to_owned())
        .collect();
    limitations.extend(inspection_warnings.iter().cloned());
    limitations.extend(detection_limitations.iter().cloned());
    limitations.sort();
    limitations.dedup();
    InspectionSummary {
        tool_version: format!("apk-lab/{}", env!("CARGO_PKG_VERSION")),
        scope: scope.iter().map(|value| (*value).to_owned()).collect(),
        limitations,
    }
}

/// Stable label for a container type, matching its serialized form.
#[must_use]
pub fn container_type_label(container: ContainerType) -> &'static str {
    match container {
        ContainerType::Apk => "APK",
        ContainerType::Apkm => "APKM",
        ContainerType::Xapk => "XAPK",
        ContainerType::Apks => "APKS",
        ContainerType::Unknown => "UNKNOWN",
    }
}

/// Canonical SHA-256 over a JSON document (sorted keys, compact, ASCII).
pub fn canonical_digest(value: &serde_json::Value) -> Result<String, Error> {
    compute_digest(value).map_err(|error| {
        Error::invalid_artifact(format!("cannot canonicalize insights document: {error}"))
    })
}

/// True for exactly `length` lowercase hexadecimal characters.
fn is_lowercase_hex(value: &str, length: usize) -> bool {
    value.len() == length
        && value
            .bytes()
            .all(|byte| byte.is_ascii_digit() || (b'a'..=b'f').contains(&byte))
}

/// True for a lowercase 64-character hexadecimal SHA-256.
#[must_use]
pub fn is_sha256(value: &str) -> bool {
    is_lowercase_hex(value, 64)
}

/// True for a lowercase 40-character hexadecimal candidate revision.
#[must_use]
pub fn is_candidate_revision(value: &str) -> bool {
    is_lowercase_hex(value, 40)
}

/// Validates an optional candidate revision supplied by a caller.
pub fn validate_candidate_revision(value: &str) -> Result<(), Error> {
    if is_candidate_revision(value) {
        return Ok(());
    }
    Err(Error::usage(
        "candidateRevision must be exactly 40 lowercase hexadecimal characters",
    ))
}

/// Validates an optional variant against the artifact it claims to describe.
///
/// A variant must name the artifact's container format (for example `APKM`) or
/// one of its splits. This keeps evidence from being replayed against a
/// different distribution shape.
pub fn validate_variant(variant: Option<&str>, artifact: &ArtifactSummary) -> Result<(), Error> {
    let Some(variant) = variant else {
        return Ok(());
    };
    if variant.is_empty() {
        return Err(Error::invalid_artifact("variant must not be empty"));
    }
    if variant == artifact.format || artifact.splits.iter().any(|split| split.name == variant) {
        return Ok(());
    }
    Err(Error::invalid_artifact(format!(
        "variant '{variant}' does not match artifact format '{}' or any split name",
        artifact.format
    )))
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn inspection_summary_is_canonical_and_static_only() {
        let summary = inspection_summary(&[], &[], &SCOPE);
        assert_eq!(summary.scope, SCOPE);
        let mut sorted = summary.limitations.clone();
        sorted.sort();
        assert_eq!(summary.limitations, sorted);
        assert!(summary
            .limitations
            .iter()
            .any(|value| value.contains("static artifact inspection only")));
    }

    #[test]
    fn inspection_summary_carries_warnings_and_detection_limits() {
        let warnings = vec!["Failed to parse DEX header for classes2.dex: boom".to_owned()];
        let limitations = vec![
            "split 'base' DEX 'classes.dex' could not be fully parsed; absence claims for              dex-class and dex-string were suppressed"
                .to_owned(),
        ];
        let summary = inspection_summary(&warnings, &limitations, &BYTE_SCOPE);
        assert_eq!(summary.scope, BYTE_SCOPE);
        assert!(summary
            .limitations
            .iter()
            .any(|value| value.contains("classes2.dex")));
        assert!(summary
            .limitations
            .iter()
            .any(|value| value.contains("split 'base'")));
        let mut sorted = summary.limitations.clone();
        sorted.sort();
        assert_eq!(summary.limitations, sorted);
    }

    #[test]
    fn sha256_shape_is_enforced() {
        assert!(is_sha256(&"a".repeat(64)));
        assert!(!is_sha256(&"A".repeat(64)));
        assert!(!is_sha256("abc"));
    }

    #[test]
    fn candidate_revision_shape_is_enforced() {
        let valid = "0123456789abcdef".repeat(2) + "01234567";
        assert!(is_candidate_revision(&valid));
        assert!(!is_candidate_revision(&"A".repeat(40)));
        assert!(!is_candidate_revision(&"a".repeat(39)));
        assert!(!is_candidate_revision(&"g".repeat(40)));
        assert!(validate_candidate_revision(&"a".repeat(40)).is_ok());
        assert_eq!(
            validate_candidate_revision(&"a".repeat(39))
                .unwrap_err()
                .exit_code(),
            crate::models::ExitCode::UsageOrToolError
        );
    }
}

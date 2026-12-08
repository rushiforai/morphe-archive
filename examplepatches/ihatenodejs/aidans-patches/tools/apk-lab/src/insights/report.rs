//! Aggregate report over one or more evidence documents for a single app.

use super::{
    read_evidence_file, ArtifactSummary, CatalogRef, FindingSurface, TargetRecord, REPORT_KIND,
    SCHEMA_VERSION,
};
use crate::error::Error;
use serde::Serialize;
use std::collections::{BTreeMap, BTreeSet};
use std::path::PathBuf;

/// One target row in the aggregate report.
#[derive(Debug, Clone, PartialEq, Eq, Serialize)]
#[serde(rename_all = "camelCase")]
pub struct ReportTarget {
    pub target: TargetRecord,
    pub evidence_digest: String,
    pub artifact: ArtifactSummary,
    pub catalog: CatalogRef,
    pub finding_count: usize,
    pub not_detected_count: usize,
}

/// Status of one implementation on one target.
#[derive(Debug, Clone, PartialEq, Eq, Serialize)]
#[serde(rename_all = "camelCase")]
pub struct ReportStatus {
    pub target_id: String,
    pub status: String,
    pub surfaces: Vec<FindingSurface>,
}

/// One implementation across every target that evaluated it.
#[derive(Debug, Clone, PartialEq, Eq, Serialize)]
#[serde(rename_all = "camelCase")]
pub struct ReportImplementation {
    pub implementation_id: String,
    pub provider_id: Option<String>,
    pub category: Option<String>,
    pub targets: Vec<ReportStatus>,
}

/// Deterministic aggregate over evidence documents.
#[derive(Debug, Clone, PartialEq, Eq, Serialize)]
#[serde(rename_all = "camelCase")]
pub struct InsightsReport {
    pub schema_version: u32,
    pub kind: &'static str,
    pub package_name: String,
    pub target_count: usize,
    pub targets: Vec<ReportTarget>,
    pub implementations: Vec<ReportImplementation>,
}

#[derive(Default)]
struct ImplementationAggregate {
    provider_id: Option<String>,
    category: Option<String>,
    statuses: BTreeMap<usize, ReportStatus>,
}

/// Builds a report for `app` from evidence files.
pub fn build_report(paths: &[PathBuf], app: &str) -> Result<InsightsReport, Error> {
    if paths.is_empty() {
        return Err(Error::usage(
            "report requires at least one evidence document",
        ));
    }
    if app.is_empty() {
        return Err(Error::usage("--app requires a non-empty package name"));
    }

    let mut documents = Vec::with_capacity(paths.len());
    for path in paths {
        let document = read_evidence_file(path)?;
        if document.target.package_name != app {
            return Err(Error::usage(format!(
                "evidence target package '{}' does not match --app '{}'",
                document.target.package_name, app
            )));
        }
        documents.push(document);
    }
    documents.sort_by(|left, right| {
        left.target
            .version_code
            .cmp(&right.target.version_code)
            .then_with(|| left.target.version.cmp(&right.target.version))
            .then_with(|| {
                left.target
                    .variant
                    .as_deref()
                    .unwrap_or("")
                    .cmp(right.target.variant.as_deref().unwrap_or(""))
            })
            .then_with(|| left.target.target_id.cmp(&right.target.target_id))
            .then_with(|| left.evidence_digest.cmp(&right.evidence_digest))
    });

    let mut seen_digests = BTreeSet::new();
    for document in &documents {
        if !seen_digests.insert(document.evidence_digest.clone()) {
            return Err(Error::invalid_artifact(format!(
                "duplicate evidence document {}",
                document.evidence_digest
            )));
        }
    }

    let mut implementations: BTreeMap<String, ImplementationAggregate> = BTreeMap::new();
    let mut targets = Vec::with_capacity(documents.len());
    for (index, document) in documents.iter().enumerate() {
        targets.push(ReportTarget {
            target: document.target.clone(),
            evidence_digest: document.evidence_digest.clone(),
            artifact: document.artifact.clone(),
            catalog: document.catalog.clone(),
            finding_count: document.findings.len(),
            not_detected_count: document.not_detected.len(),
        });
        for finding in &document.findings {
            let aggregate = implementations
                .entry(finding.implementation_id.clone())
                .or_default();
            merge_labels(
                aggregate,
                finding.provider_id.as_deref(),
                Some(finding.category.as_str()),
            )?;
            aggregate.statuses.insert(
                index,
                ReportStatus {
                    target_id: document.target.target_id.clone(),
                    status: finding.presence.as_str().to_owned(),
                    surfaces: finding.surfaces.clone(),
                },
            );
        }
        for absent in &document.not_detected {
            let aggregate = implementations
                .entry(absent.implementation_id.clone())
                .or_default();
            merge_labels(aggregate, absent.provider_id.as_deref(), None)?;
            aggregate.statuses.entry(index).or_insert(ReportStatus {
                target_id: document.target.target_id.clone(),
                status: "not-detected".to_owned(),
                surfaces: Vec::new(),
            });
        }
    }

    let implementations = implementations
        .into_iter()
        .map(|(implementation_id, aggregate)| ReportImplementation {
            implementation_id,
            provider_id: aggregate.provider_id,
            category: aggregate.category,
            targets: aggregate.statuses.into_values().collect(),
        })
        .collect();

    Ok(InsightsReport {
        schema_version: SCHEMA_VERSION,
        kind: REPORT_KIND,
        package_name: app.to_owned(),
        target_count: documents.len(),
        targets,
        implementations,
    })
}

fn merge_labels(
    aggregate: &mut ImplementationAggregate,
    provider_id: Option<&str>,
    category: Option<&str>,
) -> Result<(), Error> {
    if let Some(provider_id) = provider_id {
        match &aggregate.provider_id {
            Some(existing) if existing != provider_id => {
                return Err(Error::invalid_artifact(format!(
                    "evidence documents disagree on providerId '{existing}' vs '{provider_id}'"
                )));
            }
            Some(_) => {}
            None => aggregate.provider_id = Some(provider_id.to_owned()),
        }
    }
    if let Some(category) = category {
        match &aggregate.category {
            Some(existing) if existing != category => {
                return Err(Error::invalid_artifact(format!(
                    "evidence documents disagree on category '{existing}' vs '{category}'"
                )));
            }
            Some(_) => {}
            None => aggregate.category = Some(category.to_owned()),
        }
    }
    Ok(())
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn merge_labels_rejects_disagreement() {
        let mut aggregate = ImplementationAggregate {
            provider_id: Some("google".to_owned()),
            category: Some("analytics".to_owned()),
            statuses: BTreeMap::new(),
        };
        assert!(merge_labels(&mut aggregate, Some("meta"), None).is_err());
        assert!(merge_labels(&mut aggregate, None, Some("diagnostics")).is_err());
        assert!(merge_labels(&mut aggregate, Some("google"), Some("analytics")).is_ok());
    }
}

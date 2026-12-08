//! Detection catalog and canonical reviewed-registry loading.
//!
//! The catalog is versioned tool data. Its digest is computed over canonical
//! JSON (sorted keys, compact separators), so formatting changes do not alter
//! the evidence reference while content changes do.

use super::{canonical_digest, CatalogRef};
use crate::error::Error;
use serde::{Deserialize, Serialize};
use std::collections::{BTreeMap, BTreeSet};
use std::fs;
use std::path::Path;

/// Detection surface a selector applies to.
#[derive(Debug, Clone, Copy, PartialEq, Eq, PartialOrd, Ord, Hash, Serialize, Deserialize)]
pub enum Surface {
    #[serde(rename = "archive-path")]
    ArchivePath,
    #[serde(rename = "dex-class")]
    DexClass,
    #[serde(rename = "dex-string")]
    DexString,
    #[serde(rename = "manifest-component")]
    ManifestComponent,
    #[serde(rename = "manifest-permission")]
    ManifestPermission,
}

impl Surface {
    /// Stable wire name.
    #[must_use]
    pub const fn as_str(self) -> &'static str {
        match self {
            Self::ArchivePath => "archive-path",
            Self::DexClass => "dex-class",
            Self::DexString => "dex-string",
            Self::ManifestComponent => "manifest-component",
            Self::ManifestPermission => "manifest-permission",
        }
    }

    fn parse(value: &str) -> Option<Self> {
        match value {
            "archive-path" => Some(Self::ArchivePath),
            "dex-class" => Some(Self::DexClass),
            "dex-string" => Some(Self::DexString),
            "manifest-component" => Some(Self::ManifestComponent),
            "manifest-permission" => Some(Self::ManifestPermission),
            _ => None,
        }
    }
}

/// One exact static selector.
#[derive(Debug, Clone, PartialEq, Eq)]
pub struct CatalogSelector {
    pub surface: Surface,
    pub selector: String,
}

/// One catalog implementation with resolved registry metadata.
#[derive(Debug, Clone, PartialEq, Eq)]
pub struct CatalogImplementation {
    pub implementation_id: String,
    pub provider_id: Option<String>,
    pub category: String,
    pub party: String,
    /// True when the id exists in the canonical reviewed registry.
    pub reviewed: bool,
    pub selectors: Vec<CatalogSelector>,
}

/// Loaded catalog plus its canonical digest.
#[derive(Debug, Clone, PartialEq, Eq)]
pub struct Catalog {
    reference: CatalogRef,
    implementations: Vec<CatalogImplementation>,
}

impl Catalog {
    /// Loads `paths.catalog` and joins it with `paths.registry`.
    pub fn load(paths: &super::InsightsPaths) -> Result<Self, Error> {
        let value = read_json(&paths.catalog, "catalog")?;
        let document: CatalogDocument = serde_json::from_value(value.clone()).map_err(|error| {
            Error::invalid_artifact(format!(
                "invalid insights catalog {}: {error}",
                paths.catalog.display()
            ))
        })?;
        if document.schema_version != super::SCHEMA_VERSION {
            return Err(Error::invalid_artifact(format!(
                "unsupported insights catalog schemaVersion {} in {}",
                document.schema_version,
                paths.catalog.display()
            )));
        }
        if document.kind != "apk-lab-insights-catalog" {
            return Err(Error::invalid_artifact(format!(
                "unexpected insights catalog kind '{}' in {}",
                document.kind,
                paths.catalog.display()
            )));
        }
        if document.catalog_id.trim().is_empty() || document.catalog_version.trim().is_empty() {
            return Err(Error::invalid_artifact(
                "insights catalog id and version must not be empty",
            ));
        }

        let registry = load_registry(&paths.registry)?;
        let mut seen_ids = BTreeSet::new();
        let mut implementations = Vec::with_capacity(document.implementations.len());
        for entry in document.implementations {
            if entry.implementation_id.trim().is_empty() {
                return Err(Error::invalid_artifact(
                    "insights catalog implementation id must not be empty",
                ));
            }
            if !seen_ids.insert(entry.implementation_id.clone()) {
                return Err(Error::invalid_artifact(format!(
                    "duplicate insights catalog implementation '{}'",
                    entry.implementation_id
                )));
            }
            if entry.category.trim().is_empty() {
                return Err(Error::invalid_artifact(format!(
                    "insights catalog implementation '{}' has an empty category",
                    entry.implementation_id
                )));
            }
            if entry.selectors.is_empty()
                && entry.permissions.is_empty()
                && entry.components.is_empty()
            {
                return Err(Error::invalid_artifact(format!(
                    "insights catalog implementation '{}' has no selectors",
                    entry.implementation_id
                )));
            }

            let mut selector_keys = BTreeSet::new();
            let mut selectors = Vec::with_capacity(entry.selectors.len());
            for selector in entry.selectors {
                let surface = Surface::parse(&selector.surface).ok_or_else(|| {
                    Error::invalid_artifact(format!(
                        "unsupported insights selector surface '{}' for '{}'",
                        selector.surface, entry.implementation_id
                    ))
                })?;
                if selector.selector.is_empty() {
                    return Err(Error::invalid_artifact(format!(
                        "insights selector for '{}' must not be empty",
                        entry.implementation_id
                    )));
                }
                if !selector_keys.insert((surface, selector.selector.clone())) {
                    return Err(Error::invalid_artifact(format!(
                        "duplicate insights selector '{}' for '{}'",
                        selector.selector, entry.implementation_id
                    )));
                }
                selectors.push(CatalogSelector {
                    surface,
                    selector: selector.selector,
                });
            }
            append_manifest_selectors(
                entry.permissions,
                Surface::ManifestPermission,
                "permissions",
                &entry.implementation_id,
                &mut selector_keys,
                &mut selectors,
            )?;
            append_manifest_selectors(
                entry.components,
                Surface::ManifestComponent,
                "components",
                &entry.implementation_id,
                &mut selector_keys,
                &mut selectors,
            )?;

            let (provider_id, category, party, reviewed) =
                match registry.get(entry.implementation_id.as_str()) {
                    Some(reviewed_entry) => {
                        if reviewed_entry.provider_id != entry.provider_id {
                            return Err(Error::invalid_artifact(format!(
                                "catalog providerId for '{}' disagrees with the reviewed registry",
                                entry.implementation_id
                            )));
                        }
                        if reviewed_entry.category != entry.category {
                            return Err(Error::invalid_artifact(format!(
                                "catalog category for '{}' disagrees with the reviewed registry",
                                entry.implementation_id
                            )));
                        }
                        let party = if reviewed_entry.first_party {
                            "first-party"
                        } else {
                            "third-party"
                        };
                        (entry.provider_id, entry.category, party.to_owned(), true)
                    }
                    None => (
                        entry.provider_id,
                        entry.category,
                        "unknown".to_owned(),
                        false,
                    ),
                };

            implementations.push(CatalogImplementation {
                implementation_id: entry.implementation_id,
                provider_id,
                category,
                party,
                reviewed,
                selectors,
            });
        }
        implementations.sort_by(|left, right| left.implementation_id.cmp(&right.implementation_id));

        Ok(Self {
            reference: CatalogRef {
                id: document.catalog_id,
                version: document.catalog_version,
                sha256: canonical_digest(&value)?,
            },
            implementations,
        })
    }

    /// The catalog identity recorded in evidence.
    #[must_use]
    pub fn reference(&self) -> &CatalogRef {
        &self.reference
    }

    /// Implementations in ascending id order.
    #[must_use]
    pub fn implementations(&self) -> &[CatalogImplementation] {
        &self.implementations
    }

    /// Catalog implementation ids, used for label consistency checks.
    #[must_use]
    pub fn reviewed_ids(&self) -> BTreeSet<&str> {
        self.implementations
            .iter()
            .filter(|implementation| implementation.reviewed)
            .map(|implementation| implementation.implementation_id.as_str())
            .collect()
    }
}

#[derive(Debug, Deserialize)]
#[serde(deny_unknown_fields)]
struct CatalogDocument {
    #[serde(rename = "schemaVersion")]
    schema_version: u32,
    kind: String,
    #[serde(rename = "catalogId")]
    catalog_id: String,
    #[serde(rename = "catalogVersion")]
    catalog_version: String,
    implementations: Vec<CatalogEntryDocument>,
}

#[derive(Debug, Deserialize)]
#[serde(deny_unknown_fields)]
struct CatalogEntryDocument {
    #[serde(rename = "implementationId")]
    implementation_id: String,
    #[serde(rename = "providerId")]
    provider_id: Option<String>,
    category: String,
    #[serde(default)]
    selectors: Vec<CatalogSelectorDocument>,
    #[serde(default)]
    permissions: Vec<String>,
    #[serde(default)]
    components: Vec<String>,
}

#[derive(Debug, Deserialize)]
#[serde(deny_unknown_fields)]
struct CatalogSelectorDocument {
    surface: String,
    selector: String,
}

#[derive(Debug)]
struct RegistryEntry {
    provider_id: Option<String>,
    category: String,
    first_party: bool,
}

/// Validates one optional manifest selector list and appends its entries.
///
/// List entries must be non-empty, strictly ascending (sorted and unique) so
/// catalog diffs and evidence records stay deterministic. Entries also join the
/// shared selector set, so the same selector cannot be declared twice through a
/// list and the generic `selectors` array.
fn append_manifest_selectors(
    values: Vec<String>,
    surface: Surface,
    list_name: &str,
    implementation_id: &str,
    selector_keys: &mut BTreeSet<(Surface, String)>,
    selectors: &mut Vec<CatalogSelector>,
) -> Result<(), Error> {
    let mut previous: Option<String> = None;
    for value in values {
        if value.trim().is_empty() {
            return Err(Error::invalid_artifact(format!(
                "insights {list_name} selector for '{implementation_id}' must not be empty"
            )));
        }
        if let Some(previous) = &previous {
            if previous.as_str() >= value.as_str() {
                return Err(Error::invalid_artifact(format!(
                    "insights {list_name} selectors for '{implementation_id}' must be sorted and unique"
                )));
            }
        }
        previous = Some(value.clone());
        if !selector_keys.insert((surface, value.clone())) {
            return Err(Error::invalid_artifact(format!(
                "duplicate insights selector '{value}' for '{implementation_id}'"
            )));
        }
        selectors.push(CatalogSelector {
            surface,
            selector: value,
        });
    }
    Ok(())
}

fn load_registry(path: &Path) -> Result<BTreeMap<String, RegistryEntry>, Error> {
    let value = read_json(path, "registry")?;
    let document: RegistryDocument = serde_json::from_value(value).map_err(|error| {
        Error::invalid_artifact(format!(
            "invalid insights registry {}: {error}",
            path.display()
        ))
    })?;
    let mut entries = BTreeMap::new();
    for entry in document.implementations {
        if entry.id.trim().is_empty() {
            return Err(Error::invalid_artifact(
                "insights registry implementation id must not be empty",
            ));
        }
        let first_party = match entry.ownership.as_str() {
            "first-party" => {
                if entry.provider_id.is_some() {
                    return Err(Error::invalid_artifact(format!(
                        "first-party registry implementation '{}' must not declare a providerId",
                        entry.id
                    )));
                }
                true
            }
            "provider" => {
                if entry.provider_id.is_none() {
                    return Err(Error::invalid_artifact(format!(
                        "provider-registry implementation '{}' must declare a providerId",
                        entry.id
                    )));
                }
                false
            }
            other => {
                return Err(Error::invalid_artifact(format!(
                    "unsupported registry ownership '{other}' for '{}'",
                    entry.id
                )));
            }
        };
        if entry.category.trim().is_empty() {
            return Err(Error::invalid_artifact(format!(
                "registry implementation '{}' has an empty category",
                entry.id
            )));
        }
        let previous = entries.insert(
            entry.id.clone(),
            RegistryEntry {
                provider_id: entry.provider_id,
                category: entry.category,
                first_party,
            },
        );
        if previous.is_some() {
            return Err(Error::invalid_artifact(format!(
                "duplicate registry implementation '{}'",
                entry.id
            )));
        }
    }
    Ok(entries)
}

fn read_json(path: &Path, label: &str) -> Result<serde_json::Value, Error> {
    let text = fs::read_to_string(path).map_err(|error| {
        Error::invalid_artifact(format!(
            "cannot read insights {label} {}: {error}",
            path.display()
        ))
    })?;
    serde_json::from_str(&text).map_err(|error| {
        Error::invalid_artifact(format!(
            "cannot parse insights {label} {}: {error}",
            path.display()
        ))
    })
}

#[derive(Debug, Deserialize)]
struct RegistryDocument {
    implementations: Vec<RegistryEntryDocument>,
}

#[derive(Debug, Deserialize)]
struct RegistryEntryDocument {
    id: String,
    #[serde(rename = "providerId")]
    provider_id: Option<String>,
    category: String,
    ownership: String,
}

//! Storage for the one paired phone (JSON file).

use std::fs;
use std::net::SocketAddr;
use std::path::{Path, PathBuf};

use serde::{Deserialize, Serialize};

use crate::identity::app_data_dir;
use crate::{Error, Result};

/// The paired phone.
#[derive(Debug, Clone, PartialEq, Eq, Serialize, Deserialize)]
pub struct PairedPhone {
    /// Phone device ID (26 characters).
    pub phone_id: String,
    /// Phone name (shown to the user only).
    pub phone_name: String,
    /// Pinned certificate fingerprint (64 lowercase hex characters).
    pub fingerprint: String,
    /// Last address that worked.
    pub last_addr: Option<SocketAddr>,
    /// Pairing time, Unix seconds.
    pub paired_at: u64,
}

/// A JSON file that holds the paired phone.
#[derive(Debug, Clone)]
pub struct Store {
    path: PathBuf,
}

impl Store {
    /// Use the file at `path`.
    pub fn new(path: impl Into<PathBuf>) -> Self {
        Self { path: path.into() }
    }

    /// The default file: `<app data>/ClipLink/paired-phone.json`.
    pub fn default_path() -> Result<PathBuf> {
        Ok(app_data_dir()?.join("paired-phone.json"))
    }

    /// Path of the file.
    pub fn path(&self) -> &Path {
        &self.path
    }

    /// Read the paired phone. Returns `None` if there is no file.
    pub fn load(&self) -> Result<Option<PairedPhone>> {
        match fs::read(&self.path) {
            Ok(bytes) => serde_json::from_slice(&bytes)
                .map(Some)
                .map_err(|e| Error::Store(format!("bad store file: {e}"))),
            Err(e) if e.kind() == std::io::ErrorKind::NotFound => Ok(None),
            Err(e) => Err(Error::Io(e)),
        }
    }

    /// Save the paired phone (atomic write).
    pub fn save(&self, phone: &PairedPhone) -> Result<()> {
        use std::io::Write;
        if let Some(parent) = self.path.parent() {
            fs::create_dir_all(parent)?;
        }
        let tmp = self.path.with_extension("tmp");
        let json = serde_json::to_vec_pretty(phone).map_err(|e| Error::Store(e.to_string()))?;
        let mut file = fs::OpenOptions::new()
            .write(true)
            .create(true)
            .truncate(true)
            .open(&tmp)?;
        file.write_all(&json)?;
        file.sync_all()?;
        fs::rename(&tmp, &self.path)?;
        Ok(())
    }

    /// Delete the pairing.
    pub fn clear(&self) -> Result<()> {
        match fs::remove_file(&self.path) {
            Ok(()) => Ok(()),
            Err(e) if e.kind() == std::io::ErrorKind::NotFound => Ok(()),
            Err(e) => Err(Error::Io(e)),
        }
    }

    /// Save a new last-known address.
    pub fn update_addr(&self, addr: SocketAddr) -> Result<()> {
        let mut phone = self.load()?.ok_or(Error::NotPaired)?;
        phone.last_addr = Some(addr);
        self.save(&phone)
    }
}

#[cfg(test)]
mod tests {
    use super::*;

    fn sample() -> PairedPhone {
        PairedPhone {
            phone_id: "a".repeat(26),
            phone_name: "Test phone".into(),
            fingerprint: "b".repeat(64),
            last_addr: Some("192.168.1.10:4000".parse().unwrap()),
            paired_at: 1_700_000_000,
        }
    }

    #[test]
    fn missing_file_is_none() {
        let dir = tempfile::tempdir().unwrap();
        let store = Store::new(dir.path().join("p.json"));
        assert_eq!(store.load().unwrap(), None);
    }

    #[test]
    fn save_load_clear() {
        let dir = tempfile::tempdir().unwrap();
        let store = Store::new(dir.path().join("sub").join("p.json"));
        store.save(&sample()).unwrap();
        assert_eq!(store.load().unwrap(), Some(sample()));
        store.clear().unwrap();
        assert_eq!(store.load().unwrap(), None);
        store.clear().unwrap();
    }

    #[test]
    fn update_addr_changes_only_the_address() {
        let dir = tempfile::tempdir().unwrap();
        let store = Store::new(dir.path().join("p.json"));
        store.save(&sample()).unwrap();
        let new_addr: SocketAddr = "192.168.1.99:5555".parse().unwrap();
        store.update_addr(new_addr).unwrap();
        let loaded = store.load().unwrap().unwrap();
        assert_eq!(loaded.last_addr, Some(new_addr));
        assert_eq!(loaded.fingerprint, sample().fingerprint);
    }

    #[test]
    fn update_addr_without_pairing_fails() {
        let dir = tempfile::tempdir().unwrap();
        let store = Store::new(dir.path().join("p.json"));
        assert!(matches!(
            store.update_addr("127.0.0.1:1".parse().unwrap()),
            Err(Error::NotPaired)
        ));
    }

    #[test]
    fn corrupt_file_is_an_error() {
        let dir = tempfile::tempdir().unwrap();
        let path = dir.path().join("p.json");
        fs::write(&path, b"{not json").unwrap();
        assert!(Store::new(path).load().is_err());
    }
}

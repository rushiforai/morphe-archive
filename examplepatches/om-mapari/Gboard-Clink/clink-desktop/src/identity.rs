//! The long-term identity of this device: a device ID and a self-signed
//! ECDSA P-256 certificate with its private key.
//!
//! The files live in the app data folder under `ClipLink`.
//! The private key never leaves this device.

use std::fmt;
use std::fs;
use std::io::Write;
use std::path::{Path, PathBuf};

use rcgen::{
    date_time_ymd, CertificateParams, DistinguishedName, DnType, ExtendedKeyUsagePurpose, KeyPair,
    KeyUsagePurpose,
};

use crate::util::{is_valid_device_id, new_device_id, sha256_hex};
use crate::{Error, Result};

const DEVICE_ID_FILE: &str = "device-id.txt";
const CERT_FILE: &str = "cert.der";
const KEY_FILE: &str = "key.der";

/// Folder for all app data: `<OS app data>/ClipLink/...`.
pub fn app_data_dir() -> Result<PathBuf> {
    // `CLINK_DATA_DIR` replaces the folder. It is for tests and portable use.
    if let Some(dir) = std::env::var_os("CLINK_DATA_DIR").filter(|v| !v.is_empty()) {
        return Ok(PathBuf::from(dir));
    }
    directories::ProjectDirs::from("", "", "ClipLink")
        .map(|dirs| dirs.data_dir().to_path_buf())
        .ok_or_else(|| Error::Identity("cannot find the app data folder".into()))
}

/// Default folder for the identity files.
pub fn default_identity_dir() -> Result<PathBuf> {
    Ok(app_data_dir()?.join("identity"))
}

/// Device ID, certificate, and private key of this device.
#[derive(Clone)]
pub struct Identity {
    device_id: String,
    cert_der: Vec<u8>,
    key_der: Vec<u8>,
}

impl fmt::Debug for Identity {
    // The key must never appear in logs.
    fn fmt(&self, f: &mut fmt::Formatter<'_>) -> fmt::Result {
        f.debug_struct("Identity")
            .field("device_id", &self.device_id)
            .field("fingerprint", &self.fingerprint())
            .finish_non_exhaustive()
    }
}

impl Identity {
    /// Make a new identity in memory. Nothing is saved.
    pub fn generate() -> Result<Self> {
        let key_pair = KeyPair::generate().map_err(|e| Error::Identity(e.to_string()))?;
        let mut params = CertificateParams::new(vec!["clink.local".to_string()])
            .map_err(|e| Error::Identity(e.to_string()))?;
        let mut name = DistinguishedName::new();
        name.push(DnType::CommonName, "Clipboard Link");
        params.distinguished_name = name;
        // Dates are not used for trust. The long period avoids clock problems.
        params.not_before = date_time_ymd(2000, 1, 1);
        params.not_after = date_time_ymd(2100, 1, 1);
        params.key_usages = vec![KeyUsagePurpose::DigitalSignature];
        params.extended_key_usages = vec![
            ExtendedKeyUsagePurpose::ServerAuth,
            ExtendedKeyUsagePurpose::ClientAuth,
        ];
        let cert = params
            .self_signed(&key_pair)
            .map_err(|e| Error::Identity(e.to_string()))?;
        Ok(Self {
            device_id: new_device_id(),
            cert_der: cert.der().to_vec(),
            key_der: key_pair.serialize_der(),
        })
    }

    /// Load the identity from `dir`, or make and save a new one.
    pub fn load_or_create(dir: &Path) -> Result<Self> {
        if let Some(existing) = Self::try_load(dir) {
            return Ok(existing);
        }
        let identity = Self::generate()?;
        identity.save(dir)?;
        Ok(identity)
    }

    fn try_load(dir: &Path) -> Option<Self> {
        let device_id = fs::read_to_string(dir.join(DEVICE_ID_FILE)).ok()?;
        let device_id = device_id.trim().to_string();
        let cert_der = fs::read(dir.join(CERT_FILE)).ok()?;
        let key_der = fs::read(dir.join(KEY_FILE)).ok()?;
        if !is_valid_device_id(&device_id) || cert_der.is_empty() || key_der.is_empty() {
            return None;
        }
        Some(Self {
            device_id,
            cert_der,
            key_der,
        })
    }

    /// Save the identity files in `dir`.
    pub fn save(&self, dir: &Path) -> Result<()> {
        fs::create_dir_all(dir)?;
        write_private(&dir.join(KEY_FILE), &self.key_der)?;
        write_private(&dir.join(CERT_FILE), &self.cert_der)?;
        write_private(&dir.join(DEVICE_ID_FILE), self.device_id.as_bytes())?;
        Ok(())
    }

    /// The device ID (26 lowercase base32 characters).
    pub fn device_id(&self) -> &str {
        &self.device_id
    }

    /// The certificate in DER form.
    pub fn cert_der(&self) -> &[u8] {
        &self.cert_der
    }

    /// The private key in PKCS#8 DER form.
    pub fn key_der(&self) -> &[u8] {
        &self.key_der
    }

    /// SHA-256 of the certificate DER as 64 lowercase hex characters.
    pub fn fingerprint(&self) -> String {
        sha256_hex(&self.cert_der)
    }
}

/// Write a file through a temporary file. On Unix the mode is 0600.
fn write_private(path: &Path, bytes: &[u8]) -> Result<()> {
    let tmp = path.with_extension("tmp");
    {
        let mut options = fs::OpenOptions::new();
        options.write(true).create(true).truncate(true);
        #[cfg(unix)]
        {
            use std::os::unix::fs::OpenOptionsExt;
            options.mode(0o600);
        }
        let mut file = options.open(&tmp)?;
        file.write_all(bytes)?;
        file.sync_all()?;
    }
    fs::rename(&tmp, path)?;
    Ok(())
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn generate_makes_valid_identity() {
        let id = Identity::generate().unwrap();
        assert!(is_valid_device_id(id.device_id()));
        assert_eq!(id.fingerprint().len(), 64);
        assert!(!id.cert_der().is_empty());
        assert!(!id.key_der().is_empty());
    }

    #[test]
    fn two_identities_differ() {
        let a = Identity::generate().unwrap();
        let b = Identity::generate().unwrap();
        assert_ne!(a.device_id(), b.device_id());
        assert_ne!(a.fingerprint(), b.fingerprint());
    }

    #[test]
    fn load_or_create_persists() {
        let dir = tempfile::tempdir().unwrap();
        let first = Identity::load_or_create(dir.path()).unwrap();
        let second = Identity::load_or_create(dir.path()).unwrap();
        assert_eq!(first.device_id(), second.device_id());
        assert_eq!(first.fingerprint(), second.fingerprint());
        assert_eq!(first.key_der(), second.key_der());
    }

    #[test]
    fn damaged_files_make_a_new_identity() {
        let dir = tempfile::tempdir().unwrap();
        let first = Identity::load_or_create(dir.path()).unwrap();
        fs::write(dir.path().join(KEY_FILE), b"").unwrap();
        let second = Identity::load_or_create(dir.path()).unwrap();
        assert_ne!(first.fingerprint(), second.fingerprint());
    }

    #[test]
    fn debug_output_hides_the_key() {
        let id = Identity::generate().unwrap();
        let text = format!("{id:?}");
        assert!(!text.contains("key_der"));
        assert!(text.contains("fingerprint"));
    }
}

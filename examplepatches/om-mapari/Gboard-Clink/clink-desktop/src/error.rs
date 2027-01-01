//! Error type for the whole crate.

/// Result type used in this crate.
pub type Result<T> = std::result::Result<T, Error>;

/// All errors that this crate can return.
#[derive(Debug, thiserror::Error)]
pub enum Error {
    /// A socket or file operation failed.
    #[error("i/o error: {0}")]
    Io(#[from] std::io::Error),
    /// TLS setup or handshake failed.
    #[error("TLS error: {0}")]
    Tls(String),
    /// The peer closed the connection.
    #[error("connection closed")]
    Closed,
    /// A frame is larger than the limit. The payload was not read.
    #[error("frame too large: {len} bytes (limit {max})")]
    FrameTooLarge {
        /// Length that the peer announced.
        len: usize,
        /// Limit that applies.
        max: usize,
    },
    /// A message is not valid JSON, has the wrong shape, or breaks a rule.
    #[error("malformed message: {0}")]
    Malformed(String),
    /// The phone answered with `PAIR_ERROR`.
    #[error("pairing rejected by phone: {0}")]
    PairingRejected(String),
    /// The proof from the phone is wrong.
    #[error("pairing proof from the phone is wrong")]
    ProofMismatch,
    /// The QR code is past its expiry time.
    #[error("the QR code is expired")]
    QrExpired,
    /// The QR link has a bad format.
    #[error("the QR link is invalid: {0}")]
    QrInvalid(String),
    /// No phone is paired.
    #[error("no phone is paired")]
    NotPaired,
    /// Another process is pairing a phone or syncing the clipboard.
    #[error("Clink is active in another window or console")]
    Busy,
    /// The certificate of the peer does not match the pinned fingerprint.
    #[error("the phone certificate does not match the pinned fingerprint")]
    FingerprintMismatch,
    /// The phone ID in the `HELLO` message is not the paired phone ID.
    #[error("the phone ID does not match the paired phone")]
    PhoneIdMismatch,
    /// An operation took too long.
    #[error("timed out: {0}")]
    Timeout(&'static str),
    /// The pairing store failed.
    #[error("storage error: {0}")]
    Store(String),
    /// Discovery failed.
    #[error("discovery error: {0}")]
    Discovery(String),
    /// The device identity failed.
    #[error("identity error: {0}")]
    Identity(String),
    /// The peer sent a message that is not allowed at this point.
    #[error("unexpected message: {0}")]
    Unexpected(String),
}

impl From<serde_json::Error> for Error {
    fn from(err: serde_json::Error) -> Self {
        Error::Malformed(err.to_string())
    }
}

//! Small command line tool for Clipboard Link.
//!
//! Commands:
//! - `qr [--name NAME]`: print a pairing QR code and its link.
//! - `pair [--name NAME]`: print a QR code, then look for phones and try to pair.
//! - `status`: print the stored pairing information.
//! - `sync [--name NAME]`: sync text and images in the foreground on Windows.
//!
//! The pairing link holds the one-time secret. Do not share it.

use std::process::ExitCode;

use clink_desktop::client;
use clink_desktop::discovery::MdnsDiscovery;
use clink_desktop::identity::{default_identity_dir, Identity};
use clink_desktop::pairing::{qr_text, QrPayload};
use clink_desktop::store::Store;
use clink_desktop::util::now_unix;

fn parse_name(args: &[String]) -> String {
    let mut iter = args.iter();
    while let Some(arg) = iter.next() {
        if arg == "--name" {
            if let Some(value) = iter.next() {
                return value.clone();
            }
        }
    }
    client::default_desktop_name()
}

fn print_qr(payload: &QrPayload) -> Result<(), clink_desktop::Error> {
    let link = payload.to_link();
    println!("{}", qr_text(&link)?);
    println!("Scan this code with the phone. It works for 120 seconds, one time.");
    println!("Link: {link}");
    Ok(())
}

async fn run(args: Vec<String>) -> Result<(), clink_desktop::Error> {
    let command = args.first().map(String::as_str).unwrap_or("");
    let rest = args.get(1..).unwrap_or(&[]);
    match command {
        "qr" => {
            #[cfg(any(windows, target_os = "macos"))]
            let _active = clink_desktop::sync::lock_operation()?;
            let identity = Identity::load_or_create(&default_identity_dir()?)?;
            let payload = QrPayload::new(identity.device_id(), &parse_name(rest), now_unix())?;
            print_qr(&payload)
        }
        "pair" => {
            #[cfg(any(windows, target_os = "macos"))]
            let _active = clink_desktop::sync::lock_operation()?;
            let name = parse_name(rest);
            let identity = Identity::load_or_create(&default_identity_dir()?)?;
            let store = Store::new(Store::default_path()?);
            let payload = QrPayload::new(identity.device_id(), &name, now_unix())?;
            print_qr(&payload)?;
            println!("Waiting for the phone ...");
            let phone = client::wait_for_pairing(&MdnsDiscovery, &identity, &payload, |addr, e| {
                eprintln!("Not paired with {addr}: {e}");
            })
            .await?;
            store.save(&phone)?;
            println!("Paired with \"{}\" ({}).", phone.phone_name, phone.phone_id);
            Ok(())
        }
        "status" => {
            let identity = Identity::load_or_create(&default_identity_dir()?)?;
            println!("Desktop ID:          {}", identity.device_id());
            println!("Desktop fingerprint: {}", identity.fingerprint());
            match Store::new(Store::default_path()?).load()? {
                Some(phone) => {
                    println!(
                        "Paired phone:        {} ({})",
                        phone.phone_name, phone.phone_id
                    );
                    println!("Phone fingerprint:   {}", phone.fingerprint);
                    match phone.last_addr {
                        Some(addr) => println!("Last address:        {addr}"),
                        None => println!("Last address:        unknown"),
                    }
                    println!("Paired at (Unix):    {}", phone.paired_at);
                }
                None => println!("Paired phone:        none"),
            }
            Ok(())
        }
        #[cfg(windows)]
        "sync" => clink_desktop::sync::run(&parse_name(rest)).await,
        _ => {
            let sync = if cfg!(windows) { "|sync" } else { "" };
            println!("Usage: clink-desktop <qr|pair|status{sync}> [--name NAME]");
            Ok(())
        }
    }
}

#[tokio::main]
async fn main() -> ExitCode {
    let args: Vec<String> = std::env::args().skip(1).collect();
    match run(args).await {
        Ok(()) => ExitCode::SUCCESS,
        Err(e) => {
            eprintln!("Error: {e}");
            ExitCode::FAILURE
        }
    }
}

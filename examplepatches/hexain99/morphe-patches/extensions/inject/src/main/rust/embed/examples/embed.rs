//! Prints the vectors of the texts on standard input, one JSON array a line, for checking a pack
//! against the model it was converted from: `cargo run --release --example embed -- <pack>`.

use palace_embed::Encoder;
use std::io::BufRead;

fn main() -> anyhow::Result<()> {
    let directory = std::env::args().nth(1).expect("the pack's directory");
    let started = std::time::Instant::now();
    let encoder = Encoder::load(directory.as_ref())?;
    eprintln!("loaded in {} ms", started.elapsed().as_millis());
    let mut spent = Vec::new();
    for line in std::io::stdin().lock().lines() {
        let started = std::time::Instant::now();
        let vector = encoder.embed(&line?)?;
        spent.push(started.elapsed().as_micros());
        println!("[{}]", vector.iter().map(|value| value.to_string()).collect::<Vec<_>>().join(","));
    }
    spent.sort();
    if !spent.is_empty() {
        eprintln!("median {} ms a text", spent[spent.len() / 2] as f64 / 1000.0);
        eprintln!("p95 {} ms a text", spent[(spent.len() - 1) * 95 / 100] as f64 / 1000.0);
    }
    if let Ok(status) = std::fs::read_to_string("/proc/self/status") {
        for line in status.lines().filter(|line| line.starts_with("VmRSS:") || line.starts_with("VmHWM:")) {
            eprintln!("{line}");
        }
    }
    Ok(())
}

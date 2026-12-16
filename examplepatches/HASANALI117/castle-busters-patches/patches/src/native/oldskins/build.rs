//! Writes the parts of the hooks that differ per game version, from src/il2cpp-<GAME_VERSION>.rs:
//! the table the patch reads and the end of each entry stub (hooks.s), and the linker script that
//! puts the hooks at their address and names the game's methods and functions (hooks.ld).

use std::fmt::Write;
use std::{env, fs, path::Path};

#[allow(dead_code)]
mod game {
    include!(concat!(
        env!("CARGO_MANIFEST_DIR"),
        "/src/il2cpp-",
        env!("GAME_VERSION", "set GAME_VERSION to the game version, such as 1.24.0"),
        ".rs"
    ));
}

fn main() {
    let version = env!("GAME_VERSION");
    let (mut table, mut stubs, mut symbols) = (String::new(), String::new(), String::new());
    for &(name, site, word) in game::HOOKS {
        writeln!(table, "    .quad {site:#x}\n    .word {word:#010x}\n    .word hook_{name} - blob_header").unwrap();
        writeln!(symbols, "site_{name} = {site:#x};").unwrap();
        writeln!(stubs, "    stub {name}").unwrap();
        // Then the game's method: its first instruction, moved here, and the rest of it.
        if word >> 26 == 0b000101 {
            // A branch, which does not come back: moved as a branch to the same place.
            let target = site.wrapping_add_signed(((word << 6) as i32 >> 4).into());
            writeln!(stubs, "    b moved_{name}").unwrap();
            writeln!(symbols, "moved_{name} = {target:#x};").unwrap();
        } else {
            assert!(!pc_relative(word), "{name}: its first instruction ({word:#010x}) only works where it is");
            writeln!(stubs, "    .word {word:#010x}\n    b site_{name} + 4").unwrap();
        }
    }
    for &(name, address) in game::FUNCTIONS {
        writeln!(symbols, "{name} = {address:#x};").unwrap();
    }

    let out = env::var("OUT_DIR").unwrap();
    let asm = format!(
        "// Castle Busters {version}, written by build.rs.

    // The patch reads this table: the segment's address and, per hook, where it goes,
    // the instruction it replaces and where its stub is.
    .pushsection .text.header, \"ax\"
    .global blob_header
blob_header:
    .ascii \"CBHK\"
    .word {count}
    .quad {base:#x}
{table}    .popsection

    .pushsection .text.hooks, \"ax\"
{stubs}    .popsection
",
        count = game::HOOKS.len(),
        base = game::BLOB_BASE,
    );
    // The game's addresses are symbols here rather than in the code: the assembler would make a
    // branch to an address it knows an offset in its own section, while the linker makes it
    // relative to where the branch is. Relative branches hold wherever the library is loaded.
    let script = format!(
        "/* Castle Busters {version}, written by build.rs. One segment at the hooks' address, table first. */
ENTRY(blob_header)
SECTIONS {{
    . = {base:#x};
    .text : {{
        KEEP(*(.text.header))
        *(.text .text.*)
        *(.rodata .rodata.*)
    }}
    /DISCARD/ : {{ *(.comment) *(.note*) *(.eh_frame*) }}
}}

{symbols}",
        base = game::BLOB_BASE,
    );
    fs::write(Path::new(&out).join("hooks.s"), asm).unwrap();
    fs::write(Path::new(&out).join("hooks.ld"), script).unwrap();
    println!("cargo::rustc-link-arg-bins=-T{out}/hooks.ld");
    println!("cargo::rerun-if-changed=build.rs");
}

/// Instructions that use their own address: adr(p), b(l), b.cond, cb(n)z, tb(n)z and ldr (literal).
fn pc_relative(word: u32) -> bool {
    word & 0x1F00_0000 == 0x1000_0000
        || word & 0x7C00_0000 == 0x1400_0000
        || word & 0xFF00_0010 == 0x5400_0000
        || word & 0x7E00_0000 == 0x3400_0000
        || word & 0x7E00_0000 == 0x3600_0000
        || word & 0x3B00_0000 == 0x1800_0000
}

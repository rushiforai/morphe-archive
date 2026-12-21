//! On-device media finalizer matching Mornye's `NativeFinalizerDecrypt` /
//! `NativeFinalizerContainer` contract without bundling FFmpeg.
//!
//! Handles:
//! - CENC (AES-128-CTR) fragmented MP4 (`moof`/`traf`/`trun`/`senc`) carrying
//!   `fLaC` (`dfLa`) -> decrypted, verified native `.flac` stream.
//! - Unencrypted fragmented or progressive MP4 carrying `fLaC` (`dfLa`) ->
//!   native `.flac` stream (so players expecting raw FLAC frames can decode it).
//! - CENC fragmented MP4 carrying `mp4a`, `alac`, `ec-3`, `ac-3`, or `Opus` ->
//!   decrypted `.m4a` with `enca` rewritten to the original codec fourcc and
//!   encryption metadata boxes (`sinf`, `pssh`, `senc`, `saiz`, `saio`) turned
//!   into `free` boxes so all offsets remain intact.
//!
//! Keys are supplied strictly by the caller from the provider extension's own
//! download response, wrapped in `Zeroizing`, and never logged or echoed.

use aes::Aes128;
use aes::cipher::{BlockCipherEncrypt, KeyInit};
use base64::Engine;
use base64::engine::general_purpose::{STANDARD as BASE64_STD, URL_SAFE_NO_PAD as BASE64_URL};
use std::fs::{self, File, OpenOptions};
use std::io::{BufReader, BufWriter, Read, Seek, SeekFrom, Write};
use std::path::{Path, PathBuf};
use zeroize::Zeroizing;

#[derive(Debug)]
pub struct FinalizeOutput {
    pub file_path: PathBuf,
    pub extension: String,
    pub action: &'static str,
    pub codec: String,
}

#[derive(Clone, Debug)]
struct AudioTrackInfo {
    track_id: u32,
    sample_entry_pos: u64,
    sample_entry_type: [u8; 4],
    original_codec: [u8; 4],
    dfla_blocks: Option<Vec<u8>>,
    sinf_pos: Option<u64>,
    encrypted: bool,
    scheme: [u8; 4],
    default_is_protected: bool,
    default_iv_size: u8,
    default_constant_iv: Vec<u8>,
    default_sample_size: u32,
    stsz_sizes: Vec<u32>,
    stsc_entries: Vec<(u32, u32)>,
    chunk_offsets: Vec<u64>,
}

impl Default for AudioTrackInfo {
    fn default() -> Self {
        Self {
            track_id: 0,
            sample_entry_pos: 0,
            sample_entry_type: [0; 4],
            original_codec: [0; 4],
            dfla_blocks: None,
            sinf_pos: None,
            encrypted: false,
            scheme: [0; 4],
            default_is_protected: false,
            default_iv_size: 8,
            default_constant_iv: Vec::new(),
            default_sample_size: 0,
            stsz_sizes: Vec::new(),
            stsc_entries: Vec::new(),
            chunk_offsets: Vec::new(),
        }
    }
}

#[derive(Debug)]
struct SampleRun {
    offset: u64,
    size: u32,
    iv: Vec<u8>,
    subsamples: Vec<(u16, u32)>,
}

#[derive(Debug)]
struct BoxHeader {
    start: u64,
    header_size: u64,
    size: u64,
    kind: [u8; 4],
}

impl BoxHeader {
    fn payload_start(&self) -> u64 {
        self.start + self.header_size
    }

    fn end(&self) -> u64 {
        self.start + self.size
    }

    fn payload_size(&self) -> u64 {
        self.size.saturating_sub(self.header_size)
    }
}

fn read_box_header<R: Read + Seek>(r: &mut R, limit: u64) -> Result<Option<BoxHeader>, String> {
    let start = r.stream_position().map_err(|e| format!("seek pos: {e}"))?;
    if start >= limit || limit - start < 8 {
        return Ok(None);
    }
    let mut head = [0u8; 8];
    r.read_exact(&mut head)
        .map_err(|e| format!("read box header: {e}"))?;
    let raw_size = u32::from_be_bytes([head[0], head[1], head[2], head[3]]) as u64;
    let kind = [head[4], head[5], head[6], head[7]];
    let (size, header_size) = if raw_size == 1 {
        if limit - start < 16 {
            return Err("truncated extended ISO-BMFF box header".into());
        }
        let mut ext = [0u8; 8];
        r.read_exact(&mut ext)
            .map_err(|e| format!("read extended box size: {e}"))?;
        (u64::from_be_bytes(ext), 16)
    } else if raw_size == 0 {
        (limit - start, 8)
    } else {
        (raw_size, 8)
    };
    if size < header_size || start.saturating_add(size) > limit {
        return Err(format!(
            "invalid ISO-BMFF box {} size {size} at {start} (limit {limit})",
            String::from_utf8_lossy(&kind)
        ));
    }
    Ok(Some(BoxHeader {
        start,
        header_size,
        size,
        kind,
    }))
}

fn read_bytes<R: Read + Seek>(r: &mut R, pos: u64, len: usize) -> Result<Vec<u8>, String> {
    r.seek(SeekFrom::Start(pos))
        .map_err(|e| format!("seek {pos}: {e}"))?;
    let mut buf = vec![0u8; len];
    r.read_exact(&mut buf)
        .map_err(|e| format!("read {len} bytes at {pos}: {e}"))?;
    Ok(buf)
}

fn is_bmff(r: &mut File, file_len: u64) -> Result<bool, String> {
    if file_len < 12 {
        return Ok(false);
    }
    r.seek(SeekFrom::Start(4))
        .map_err(|e| format!("seek ftyp: {e}"))?;
    let mut tag = [0u8; 4];
    r.read_exact(&mut tag)
        .map_err(|e| format!("read ftyp: {e}"))?;
    Ok(&tag == b"ftyp")
}

fn parse_dfla(payload: &[u8]) -> Result<Vec<u8>, String> {
    if payload.len() < 4 + 4 + 34 {
        return Err("dfLa box is too short".into());
    }
    let blocks = payload[4..].to_vec();
    let mut pos = 0usize;
    let mut last_header_pos = None;
    let mut saw_streaminfo = false;
    while pos + 4 <= blocks.len() {
        let header = blocks[pos];
        let block_type = header & 0x7f;
        let block_len = u32::from_be_bytes([0, blocks[pos + 1], blocks[pos + 2], blocks[pos + 3]])
            as usize;
        if pos + 4 + block_len > blocks.len() {
            return Err("truncated FLAC metadata block inside dfLa".into());
        }
        if block_type == 0 {
            if block_len != 34 {
                return Err("invalid STREAMINFO length inside dfLa".into());
            }
            saw_streaminfo = true;
        }
        last_header_pos = Some(pos);
        pos += 4 + block_len;
        if (header & 0x80) != 0 {
            break;
        }
    }
    if !saw_streaminfo {
        return Err("dfLa box is missing STREAMINFO metadata block".into());
    }
    let mut out = blocks[..pos].to_vec();
    if let Some(last) = last_header_pos {
        out[last] |= 0x80;
    }
    Ok(out)
}

fn parse_sinf(buf: &[u8], info: &mut AudioTrackInfo) -> Result<(), String> {
    let mut pos = 0usize;
    while pos + 8 <= buf.len() {
        let size = u32::from_be_bytes([buf[pos], buf[pos + 1], buf[pos + 2], buf[pos + 3]]) as usize;
        if size < 8 || pos + size > buf.len() {
            break;
        }
        let kind = &buf[pos + 4..pos + 8];
        let body = &buf[pos + 8..pos + size];
        match kind {
            b"frma" if body.len() >= 4 => {
                info.original_codec.copy_from_slice(&body[..4]);
            }
            b"schm" if body.len() >= 8 => {
                info.scheme.copy_from_slice(&body[4..8]);
            }
            b"schi" => {
                let mut sp = 0usize;
                while sp + 8 <= body.len() {
                    let ssz = u32::from_be_bytes([
                        body[sp],
                        body[sp + 1],
                        body[sp + 2],
                        body[sp + 3],
                    ]) as usize;
                    if ssz < 8 || sp + ssz > body.len() {
                        break;
                    }
                    if &body[sp + 4..sp + 8] == b"tenc" {
                        let tenc = &body[sp + 8..sp + ssz];
                        if tenc.len() >= 24 {
                            let ver = tenc[0];
                            info.default_is_protected = tenc[6] != 0;
                            info.default_iv_size = tenc[7];
                            if ver >= 1 && info.default_iv_size == 0 && tenc.len() >= 25 {
                                let civ_len = tenc[24] as usize;
                                if tenc.len() >= 25 + civ_len {
                                    info.default_constant_iv =
                                        tenc[25..25 + civ_len].to_vec();
                                }
                            }
                        }
                    }
                    sp += ssz;
                }
            }
            _ => {}
        }
        pos += size;
    }
    Ok(())
}

fn parse_stsd(r: &mut File, stsd: &BoxHeader, info: &mut AudioTrackInfo) -> Result<bool, String> {
    if stsd.payload_size() < 8 {
        return Ok(false);
    }
    let count_buf = read_bytes(r, stsd.payload_start() + 4, 4)?;
    let count = u32::from_be_bytes([count_buf[0], count_buf[1], count_buf[2], count_buf[3]]);
    r.seek(SeekFrom::Start(stsd.payload_start() + 8))
        .map_err(|e| format!("seek stsd entries: {e}"))?;
    for _ in 0..count {
        let Some(entry) = read_box_header(r, stsd.end())? else {
            break;
        };
        let is_audio = matches!(
            &entry.kind,
            b"enca" | b"fLaC" | b"mp4a" | b"alac" | b"ec-3" | b"ac-3" | b"Opus"
        );
        if is_audio && entry.payload_size() >= 28 {
            info.sample_entry_pos = entry.start;
            info.sample_entry_type = entry.kind;
            info.original_codec = entry.kind;
            if &entry.kind == b"enca" {
                info.encrypted = true;
            }
            // AudioSampleEntry fixed header is 28 bytes before child boxes.
            r.seek(SeekFrom::Start(entry.payload_start() + 28))
                .map_err(|e| format!("seek audio sample children: {e}"))?;
            while let Some(child) = read_box_header(r, entry.end())? {
                if &child.kind == b"dfLa" {
                    let payload = read_bytes(r, child.payload_start(), child.payload_size() as usize)?;
                    info.dfla_blocks = Some(parse_dfla(&payload)?);
                } else if &child.kind == b"sinf" {
                    info.sinf_pos = Some(child.start);
                    info.encrypted = true;
                    let payload = read_bytes(r, child.payload_start(), child.payload_size() as usize)?;
                    parse_sinf(&payload, info)?;
                }
                r.seek(SeekFrom::Start(child.end()))
                    .map_err(|e| format!("seek next sample child: {e}"))?;
            }
            return Ok(true);
        }
        r.seek(SeekFrom::Start(entry.end()))
            .map_err(|e| format!("seek next stsd entry: {e}"))?;
    }
    Ok(false)
}

fn parse_moov(r: &mut File, moov: &BoxHeader) -> Result<Option<AudioTrackInfo>, String> {
    let mut found: Option<AudioTrackInfo> = None;
    let mut default_sizes: std::collections::BTreeMap<u32, u32> = Default::default();
    r.seek(SeekFrom::Start(moov.payload_start()))
        .map_err(|e| format!("seek moov: {e}"))?;
    while let Some(child) = read_box_header(r, moov.end())? {
        if &child.kind == b"trak" {
            let mut info = AudioTrackInfo::default();
            let mut is_sound = false;
            r.seek(SeekFrom::Start(child.payload_start()))
                .map_err(|e| format!("seek trak: {e}"))?;
            while let Some(tc) = read_box_header(r, child.end())? {
                if &tc.kind == b"tkhd" && tc.payload_size() >= 20 {
                    let head = read_bytes(r, tc.payload_start(), 20)?;
                    let ver = head[0];
                    info.track_id = if ver == 1 && tc.payload_size() >= 24 {
                        let ext = read_bytes(r, tc.payload_start() + 20, 4)?;
                        u32::from_be_bytes([ext[0], ext[1], ext[2], ext[3]])
                    } else {
                        u32::from_be_bytes([head[12], head[13], head[14], head[15]])
                    };
                } else if &tc.kind == b"mdia" {
                    r.seek(SeekFrom::Start(tc.payload_start()))
                        .map_err(|e| format!("seek mdia: {e}"))?;
                    while let Some(mc) = read_box_header(r, tc.end())? {
                        if &mc.kind == b"hdlr" && mc.payload_size() >= 12 {
                            let h = read_bytes(r, mc.payload_start() + 8, 4)?;
                            if &h == b"soun" {
                                is_sound = true;
                            }
                        } else if &mc.kind == b"minf" {
                            r.seek(SeekFrom::Start(mc.payload_start()))
                                .map_err(|e| format!("seek minf: {e}"))?;
                            while let Some(nc) = read_box_header(r, mc.end())? {
                                if &nc.kind == b"stbl" {
                                    parse_stbl(r, &nc, &mut info)?;
                                }
                                r.seek(SeekFrom::Start(nc.end()))
                                    .map_err(|e| format!("seek next minf: {e}"))?;
                            }
                        }
                        r.seek(SeekFrom::Start(mc.end()))
                            .map_err(|e| format!("seek next mdia: {e}"))?;
                    }
                }
                r.seek(SeekFrom::Start(tc.end()))
                    .map_err(|e| format!("seek next trak: {e}"))?;
            }
            if is_sound && info.sample_entry_pos != 0 {
                found = Some(info);
            }
        } else if &child.kind == b"mvex" {
            r.seek(SeekFrom::Start(child.payload_start()))
                .map_err(|e| format!("seek mvex: {e}"))?;
            while let Some(mc) = read_box_header(r, child.end())? {
                if &mc.kind == b"trex" && mc.payload_size() >= 24 {
                    let b = read_bytes(r, mc.payload_start(), 24)?;
                    let tid = u32::from_be_bytes([b[4], b[5], b[6], b[7]]);
                    let def_sz = u32::from_be_bytes([b[16], b[17], b[18], b[19]]);
                    default_sizes.insert(tid, def_sz);
                }
                r.seek(SeekFrom::Start(mc.end()))
                    .map_err(|e| format!("seek next mvex: {e}"))?;
            }
        }
        r.seek(SeekFrom::Start(child.end()))
            .map_err(|e| format!("seek next moov: {e}"))?;
    }
    if let Some(ref mut info) = found
        && let Some(&sz) = default_sizes.get(&info.track_id)
    {
        info.default_sample_size = sz;
    }
    Ok(found)
}

fn parse_stbl(r: &mut File, stbl: &BoxHeader, info: &mut AudioTrackInfo) -> Result<(), String> {
    r.seek(SeekFrom::Start(stbl.payload_start()))
        .map_err(|e| format!("seek stbl: {e}"))?;
    while let Some(sc) = read_box_header(r, stbl.end())? {
        match &sc.kind {
            b"stsd" => {
                let _ = parse_stsd(r, &sc, info)?;
            }
            b"stsz" if sc.payload_size() >= 12 => {
                let head = read_bytes(r, sc.payload_start(), 12)?;
                let sample_size = u32::from_be_bytes([head[4], head[5], head[6], head[7]]);
                let count = u32::from_be_bytes([head[8], head[9], head[10], head[11]]) as usize;
                if count > 0 {
                    if sample_size > 0 {
                        info.stsz_sizes = vec![sample_size; count];
                    } else if sc.payload_size() >= 12 + (count as u64) * 4 {
                        let raw = read_bytes(r, sc.payload_start() + 12, count * 4)?;
                        info.stsz_sizes = raw
                            .chunks_exact(4)
                            .map(|c| u32::from_be_bytes([c[0], c[1], c[2], c[3]]))
                            .collect();
                    }
                }
            }
            b"stsc" if sc.payload_size() >= 8 => {
                let head = read_bytes(r, sc.payload_start(), 8)?;
                let count = u32::from_be_bytes([head[4], head[5], head[6], head[7]]) as usize;
                if count > 0 && sc.payload_size() >= 8 + (count as u64) * 12 {
                    let raw = read_bytes(r, sc.payload_start() + 8, count * 12)?;
                    info.stsc_entries = raw
                        .chunks_exact(12)
                        .map(|c| {
                            let first_chunk = u32::from_be_bytes([c[0], c[1], c[2], c[3]]);
                            let per_chunk = u32::from_be_bytes([c[4], c[5], c[6], c[7]]);
                            (first_chunk, per_chunk)
                        })
                        .collect();
                }
            }
            b"stco" if sc.payload_size() >= 8 => {
                let head = read_bytes(r, sc.payload_start(), 8)?;
                let count = u32::from_be_bytes([head[4], head[5], head[6], head[7]]) as usize;
                if count > 0 && sc.payload_size() >= 8 + (count as u64) * 4 {
                    let raw = read_bytes(r, sc.payload_start() + 8, count * 4)?;
                    info.chunk_offsets = raw
                        .chunks_exact(4)
                        .map(|c| u32::from_be_bytes([c[0], c[1], c[2], c[3]]) as u64)
                        .collect();
                }
            }
            b"co64" if sc.payload_size() >= 8 => {
                let head = read_bytes(r, sc.payload_start(), 8)?;
                let count = u32::from_be_bytes([head[4], head[5], head[6], head[7]]) as usize;
                if count > 0 && sc.payload_size() >= 8 + (count as u64) * 8 {
                    let raw = read_bytes(r, sc.payload_start() + 8, count * 8)?;
                    info.chunk_offsets = raw
                        .chunks_exact(8)
                        .map(|c| u64::from_be_bytes([c[0], c[1], c[2], c[3], c[4], c[5], c[6], c[7]]))
                        .collect();
                }
            }
            _ => {}
        }
        r.seek(SeekFrom::Start(sc.end()))
            .map_err(|e| format!("seek next stbl: {e}"))?;
    }
    Ok(())
}

fn parse_senc(payload: &[u8], iv_size: u8) -> Result<Vec<(Vec<u8>, Vec<(u16, u32)>)>, String> {
    if payload.len() < 8 {
        return Err("truncated senc box".into());
    }
    let flags = u32::from_be_bytes([0, payload[1], payload[2], payload[3]]);
    let use_subsamples = (flags & 0x02) != 0;
    let count = u32::from_be_bytes([payload[4], payload[5], payload[6], payload[7]]) as usize;
    let mut pos = 8usize;
    let mut out = Vec::with_capacity(count);
    for _ in 0..count {
        let iv_len = iv_size as usize;
        if pos + iv_len > payload.len() {
            return Err("truncated IV entry in senc".into());
        }
        let iv = payload[pos..pos + iv_len].to_vec();
        pos += iv_len;
        let mut subsamples = Vec::new();
        if use_subsamples {
            if pos + 2 > payload.len() {
                return Err("truncated subsample count in senc".into());
            }
            let sc = u16::from_be_bytes([payload[pos], payload[pos + 1]]) as usize;
            pos += 2;
            if pos + sc * 6 > payload.len() {
                return Err("truncated subsample entries in senc".into());
            }
            subsamples.reserve(sc);
            for _ in 0..sc {
                let clear = u16::from_be_bytes([payload[pos], payload[pos + 1]]);
                let enc = u32::from_be_bytes([
                    payload[pos + 2],
                    payload[pos + 3],
                    payload[pos + 4],
                    payload[pos + 5],
                ]);
                pos += 6;
                subsamples.push((clear, enc));
            }
        }
        out.push((iv, subsamples));
    }
    Ok(out)
}

fn parse_moof_samples(
    r: &mut File,
    moof: &BoxHeader,
    info: &AudioTrackInfo,
) -> Result<(Vec<SampleRun>, Vec<u64>), String> {
    let mut runs = Vec::new();
    let mut aux_box_positions = Vec::new();
    let mut running_offset = moof.start;

    r.seek(SeekFrom::Start(moof.payload_start()))
        .map_err(|e| format!("seek moof: {e}"))?;
    while let Some(child) = read_box_header(r, moof.end())? {
        if &child.kind == b"traf" {
            let mut track_id = info.track_id;
            let mut base_data_offset = moof.start;
            let mut default_sample_size = info.default_sample_size;
            let mut truns: Vec<Vec<u8>> = Vec::new();
            let mut senc_entries: Option<Vec<(Vec<u8>, Vec<(u16, u32)>)>> = None;

            r.seek(SeekFrom::Start(child.payload_start()))
                .map_err(|e| format!("seek traf: {e}"))?;
            while let Some(tc) = read_box_header(r, child.end())? {
                match &tc.kind {
                    b"tfhd" => {
                        let b = read_bytes(r, tc.payload_start(), tc.payload_size() as usize)?;
                        if b.len() < 8 {
                            return Err("truncated tfhd box".into());
                        }
                        let flags = u32::from_be_bytes([0, b[1], b[2], b[3]]);
                        track_id = u32::from_be_bytes([b[4], b[5], b[6], b[7]]);
                        let mut p = 8usize;
                        if (flags & 0x000001) != 0 {
                            if p + 8 > b.len() {
                                return Err("truncated tfhd base_data_offset".into());
                            }
                            base_data_offset = u64::from_be_bytes([
                                b[p], b[p + 1], b[p + 2], b[p + 3], b[p + 4], b[p + 5], b[p + 6],
                                b[p + 7],
                            ]);
                            p += 8;
                        } else if (flags & 0x020000) != 0 {
                            base_data_offset = moof.start;
                        } else {
                            base_data_offset = running_offset;
                        }
                        if (flags & 0x000002) != 0 {
                            p = p.saturating_add(4); // sample_description_index
                        }
                        if (flags & 0x000008) != 0 {
                            p = p.saturating_add(4); // default_sample_duration
                        }
                        if (flags & 0x000010) != 0 && p + 4 <= b.len() {
                            default_sample_size =
                                u32::from_be_bytes([b[p], b[p + 1], b[p + 2], b[p + 3]]);
                        }
                    }
                    b"trun" => {
                        truns.push(read_bytes(r, tc.payload_start(), tc.payload_size() as usize)?);
                    }
                    b"senc" => {
                        aux_box_positions.push(tc.start);
                        let payload = read_bytes(r, tc.payload_start(), tc.payload_size() as usize)?;
                        let iv_size = if info.default_iv_size > 0 || !info.default_constant_iv.is_empty() {
                            info.default_iv_size
                        } else {
                            8
                        };
                        senc_entries = Some(parse_senc(&payload, iv_size)?);
                    }
                    b"saiz" | b"saio" | b"pssh" => {
                        aux_box_positions.push(tc.start);
                    }
                    _ => {}
                }
                r.seek(SeekFrom::Start(tc.end()))
                    .map_err(|e| format!("seek next traf: {e}"))?;
            }

            if track_id != info.track_id {
                continue;
            }
            let mut senc_idx = 0usize;
            for b in truns {
                if b.len() < 8 {
                    return Err("truncated trun box".into());
                }
                let flags = u32::from_be_bytes([0, b[1], b[2], b[3]]);
                let count = u32::from_be_bytes([b[4], b[5], b[6], b[7]]) as usize;
                let mut p = 8usize;
                let mut cur_offset = if (flags & 0x000001) != 0 {
                    if p + 4 > b.len() {
                        return Err("truncated trun data_offset".into());
                    }
                    let rel = i32::from_be_bytes([b[p], b[p + 1], b[p + 2], b[p + 3]]);
                    p += 4;
                    let abs = (base_data_offset as i128) + (rel as i128);
                    if abs < 0 {
                        return Err("negative trun sample offset".into());
                    }
                    abs as u64
                } else {
                    base_data_offset
                };
                if (flags & 0x000004) != 0 {
                    p = p.saturating_add(4); // first_sample_flags
                }
                let has_dur = (flags & 0x000100) != 0;
                let has_size = (flags & 0x000200) != 0;
                let has_flags = (flags & 0x000400) != 0;
                let has_cto = (flags & 0x000800) != 0;
                for _ in 0..count {
                    if has_dur {
                        p = p.saturating_add(4);
                    }
                    let size = if has_size {
                        if p + 4 > b.len() {
                            return Err("truncated trun sample_size".into());
                        }
                        let sz = u32::from_be_bytes([b[p], b[p + 1], b[p + 2], b[p + 3]]);
                        p += 4;
                        sz
                    } else {
                        default_sample_size
                    };
                    if has_flags {
                        p = p.saturating_add(4);
                    }
                    if has_cto {
                        p = p.saturating_add(4);
                    }
                    let (iv, subsamples) = if info.encrypted && info.default_is_protected {
                        if let Some(entries) = &senc_entries {
                            let entry = entries
                                .get(senc_idx)
                                .ok_or("senc sample count smaller than trun sample count")?;
                            senc_idx += 1;
                            let iv = if entry.0.is_empty() && !info.default_constant_iv.is_empty() {
                                info.default_constant_iv.clone()
                            } else {
                                entry.0.clone()
                            };
                            (iv, entry.1.clone())
                        } else if !info.default_constant_iv.is_empty() {
                            (info.default_constant_iv.clone(), Vec::new())
                        } else {
                            return Err("encrypted fragment is missing senc IV entries".into());
                        }
                    } else {
                        (Vec::new(), Vec::new())
                    };
                    runs.push(SampleRun {
                        offset: cur_offset,
                        size,
                        iv,
                        subsamples,
                    });
                    cur_offset = cur_offset.saturating_add(size as u64);
                }
                running_offset = cur_offset;
            }
        }
        r.seek(SeekFrom::Start(child.end()))
            .map_err(|e| format!("seek next moof: {e}"))?;
    }
    Ok((runs, aux_box_positions))
}

fn parse_key_candidates(raw: &str) -> Vec<Zeroizing<[u8; 16]>> {
    let mut out: Vec<Zeroizing<[u8; 16]>> = Vec::new();
    let mut push = |bytes: [u8; 16]| {
        if !out.iter().any(|existing| existing.as_slice() == bytes.as_slice()) {
            out.push(Zeroizing::new(bytes));
        }
    };
    let trimmed = raw.trim();
    if trimmed.is_empty() {
        return out;
    }
    let mut variants = vec![trimmed];
    if let Some((_, right)) = trimmed.rsplit_once(':')
        && !right.trim().is_empty()
    {
        variants.insert(0, right.trim());
    }
    for v in variants {
        let no_prefix = v
            .strip_prefix("0x")
            .or_else(|| v.strip_prefix("0X"))
            .unwrap_or(v);
        let hex: String = no_prefix
            .chars()
            .filter(|c| c.is_ascii_hexdigit())
            .collect();
        if hex.len() == 32
            && let Some(bytes) = decode_hex_16(&hex)
        {
            push(bytes);
        }
        let compact: String = no_prefix.chars().filter(|c| !c.is_whitespace()).collect();
        if let Ok(decoded) = BASE64_STD.decode(&compact)
            && decoded.len() == 16
        {
            let mut arr = [0u8; 16];
            arr.copy_from_slice(&decoded);
            push(arr);
        } else if let Ok(decoded) = BASE64_URL.decode(compact.trim_end_matches('='))
            && decoded.len() == 16
        {
            let mut arr = [0u8; 16];
            arr.copy_from_slice(&decoded);
            push(arr);
        }
    }
    out
}

fn decode_hex_16(hex: &str) -> Option<[u8; 16]> {
    let bytes = hex.as_bytes();
    if bytes.len() != 32 {
        return None;
    }
    let mut out = [0u8; 16];
    for i in 0..16 {
        let hi = hex_nibble(bytes[i * 2])?;
        let lo = hex_nibble(bytes[i * 2 + 1])?;
        out[i] = (hi << 4) | lo;
    }
    Some(out)
}

fn hex_nibble(b: u8) -> Option<u8> {
    match b {
        b'0'..=b'9' => Some(b - b'0'),
        b'a'..=b'f' => Some(b - b'a' + 10),
        b'A'..=b'F' => Some(b - b'A' + 10),
        _ => None,
    }
}

/// ISO/IEC 23001-7 `cenc` AES-128-CTR decryption for a single sample.
/// Uses the sample's 8- or 16-byte IV with a big-endian 64-bit block counter
/// in bytes `8..16`. For subsample encryption, the CTR keystream continues
/// seamlessly across protected ranges while clear ranges stay untouched.
fn decrypt_cenc_sample(
    cipher: &Aes128,
    data: &mut [u8],
    iv: &[u8],
    subsamples: &[(u16, u32)],
) -> Result<(), String> {
    let mut counter_block = [0u8; 16];
    match iv.len() {
        8 => counter_block[..8].copy_from_slice(iv),
        16 => counter_block.copy_from_slice(iv),
        other => return Err(format!("unsupported CENC IV length: {other}")),
    }

    let mut ks_buf = [0u8; 16];
    let mut ks_pos = 16usize;
    let mut apply = |slice: &mut [u8]| {
        for byte in slice.iter_mut() {
            if ks_pos == 16 {
                ks_buf = counter_block;
                cipher.encrypt_block((&mut ks_buf).into());
                let ctr = u64::from_be_bytes([
                    counter_block[8],
                    counter_block[9],
                    counter_block[10],
                    counter_block[11],
                    counter_block[12],
                    counter_block[13],
                    counter_block[14],
                    counter_block[15],
                ]);
                counter_block[8..16].copy_from_slice(&ctr.wrapping_add(1).to_be_bytes());
                ks_pos = 0;
            }
            *byte ^= ks_buf[ks_pos];
            ks_pos += 1;
        }
    };

    if subsamples.is_empty() {
        apply(data);
        return Ok(());
    }
    let mut pos = 0usize;
    for &(clear, enc) in subsamples {
        pos = pos.saturating_add(clear as usize);
        if pos > data.len() {
            return Err("subsample clear range exceeds sample length".into());
        }
        let end = pos.saturating_add(enc as usize);
        if end > data.len() {
            return Err("subsample encrypted range exceeds sample length".into());
        }
        apply(&mut data[pos..end]);
        pos = end;
    }
    Ok(())
}

fn validate_flac_file(path: &Path) -> Result<(), String> {
    let mut reader =
        claxon::FlacReader::open(path).map_err(|e| format!("FLAC header check failed: {e}"))?;
    let mut blocks = reader.blocks();
    let mut buffer = Vec::new();
    match blocks.read_next_or_eof(buffer) {
        Ok(Some(block)) => {
            if block.len() == 0 {
                return Err("first decoded FLAC frame is empty".into());
            }
            buffer = block.into_buffer();
            let _ = buffer;
            Ok(())
        }
        Ok(None) => Err("FLAC contains no audio frames".into()),
        Err(e) => Err(format!("FLAC frame verification failed: {e}")),
    }
}

fn non_fragmented_samples(info: &AudioTrackInfo) -> Vec<SampleRun> {
    let mut out = Vec::new();
    if info.stsz_sizes.is_empty() || info.stsc_entries.is_empty() || info.chunk_offsets.is_empty() {
        return out;
    }
    let mut sample_idx = 0usize;
    for (ci, &chunk_off) in info.chunk_offsets.iter().enumerate() {
        let chunk_num = (ci as u32) + 1;
        let mut per_chunk = info.stsc_entries[0].1;
        for &(first, count) in &info.stsc_entries {
            if first <= chunk_num {
                per_chunk = count;
            } else {
                break;
            }
        }
        let mut off = chunk_off;
        for _ in 0..per_chunk {
            let Some(&sz) = info.stsz_sizes.get(sample_idx) else {
                return out;
            };
            out.push(SampleRun {
                offset: off,
                size: sz,
                iv: Vec::new(),
                subsamples: Vec::new(),
            });
            off = off.saturating_add(sz as u64);
            sample_idx += 1;
        }
    }
    out
}

fn remux_to_flac(
    input: &mut File,
    file_len: u64,
    info: &AudioTrackInfo,
    dfla_blocks: &[u8],
    moofs: &[BoxHeader],
    cipher: Option<&Aes128>,
    out_path: &Path,
) -> Result<(), String> {
    let part = out_path.with_extension("flac.part");
    let res = (|| -> Result<(), String> {
        let out_file = File::create(&part).map_err(|e| format!("create temp FLAC: {e}"))?;
        let mut writer = BufWriter::with_capacity(64 * 1024, out_file);
        writer
            .write_all(b"fLaC")
            .map_err(|e| format!("write fLaC magic: {e}"))?;
        writer
            .write_all(dfla_blocks)
            .map_err(|e| format!("write dfLa blocks: {e}"))?;

        let mut buf = Vec::new();
        if moofs.is_empty() {
            if info.encrypted {
                return Err("encrypted non-fragmented FLAC-in-MP4 is not supported".into());
            }
            let samples = non_fragmented_samples(info);
            if samples.is_empty() {
                return Err("MP4 FLAC track has no sample offsets".into());
            }
            for s in samples {
                if s.offset.saturating_add(s.size as u64) > file_len {
                    return Err("FLAC sample extends past end of file".into());
                }
                buf.resize(s.size as usize, 0);
                input
                    .seek(SeekFrom::Start(s.offset))
                    .map_err(|e| format!("seek sample: {e}"))?;
                input
                    .read_exact(&mut buf)
                    .map_err(|e| format!("read sample: {e}"))?;
                writer
                    .write_all(&buf)
                    .map_err(|e| format!("write FLAC sample: {e}"))?;
            }
        } else {
            for moof in moofs {
                let (samples, _) = parse_moof_samples(input, moof, info)?;
                for s in samples {
                    if s.offset.saturating_add(s.size as u64) > file_len {
                        return Err("FLAC sample extends past end of file".into());
                    }
                    buf.resize(s.size as usize, 0);
                    input
                        .seek(SeekFrom::Start(s.offset))
                        .map_err(|e| format!("seek sample: {e}"))?;
                    input
                        .read_exact(&mut buf)
                        .map_err(|e| format!("read sample: {e}"))?;
                    if let Some(c) = cipher
                        && info.default_is_protected
                    {
                        decrypt_cenc_sample(c, &mut buf, &s.iv, &s.subsamples)?;
                    }
                    writer
                        .write_all(&buf)
                        .map_err(|e| format!("write FLAC sample: {e}"))?;
                }
            }
        }
        writer.flush().map_err(|e| format!("flush FLAC: {e}"))?;
        drop(writer);
        validate_flac_file(&part)?;
        fs::rename(&part, out_path).map_err(|e| format!("rename temp FLAC: {e}"))?;
        Ok(())
    })();
    if res.is_err() {
        let _ = fs::remove_file(&part);
    }
    res
}

fn decrypt_mp4_in_place(
    input_path: &Path,
    info: &AudioTrackInfo,
    moofs: &[BoxHeader],
    pssh_positions: &[u64],
    cipher: &Aes128,
    out_path: &Path,
) -> Result<(), String> {
    let part = out_path.with_extension("m4a.part");
    let res = (|| -> Result<(), String> {
        fs::copy(input_path, &part).map_err(|e| format!("stage M4A copy: {e}"))?;
        let file_len = fs::metadata(&part)
            .map_err(|e| format!("stat staged M4A: {e}"))?
            .len();
        let mut read_src = BufReader::new(File::open(input_path).map_err(|e| e.to_string())?);
        let mut rw = OpenOptions::new()
            .read(true)
            .write(true)
            .open(&part)
            .map_err(|e| format!("open staged M4A rw: {e}"))?;

        let mut buf = Vec::new();
        for moof in moofs {
            let (samples, aux_positions) = parse_moof_samples(read_src.get_mut(), moof, info)?;
            for s in samples {
                if s.offset.saturating_add(s.size as u64) > file_len {
                    return Err("M4A sample extends past end of file".into());
                }
                buf.resize(s.size as usize, 0);
                rw.seek(SeekFrom::Start(s.offset))
                    .map_err(|e| format!("seek sample: {e}"))?;
                rw.read_exact(&mut buf)
                    .map_err(|e| format!("read sample: {e}"))?;
                if info.default_is_protected {
                    decrypt_cenc_sample(cipher, &mut buf, &s.iv, &s.subsamples)?;
                }
                rw.seek(SeekFrom::Start(s.offset))
                    .map_err(|e| format!("seek write sample: {e}"))?;
                rw.write_all(&buf)
                    .map_err(|e| format!("write decrypted sample: {e}"))?;
            }
            for aux_pos in aux_positions {
                rw.seek(SeekFrom::Start(aux_pos + 4))
                    .map_err(|e| format!("seek aux box: {e}"))?;
                rw.write_all(b"free")
                    .map_err(|e| format!("clear aux box: {e}"))?;
            }
        }
        // Replace enca with original codec fourcc (e.g. mp4a / alac).
        rw.seek(SeekFrom::Start(info.sample_entry_pos + 4))
            .map_err(|e| format!("seek sample entry: {e}"))?;
        rw.write_all(&info.original_codec)
            .map_err(|e| format!("rewrite sample entry codec: {e}"))?;
        if let Some(sinf_pos) = info.sinf_pos {
            rw.seek(SeekFrom::Start(sinf_pos + 4))
                .map_err(|e| format!("seek sinf: {e}"))?;
            rw.write_all(b"free")
                .map_err(|e| format!("clear sinf: {e}"))?;
        }
        for &pssh_pos in pssh_positions {
            rw.seek(SeekFrom::Start(pssh_pos + 4))
                .map_err(|e| format!("seek pssh: {e}"))?;
            rw.write_all(b"free")
                .map_err(|e| format!("clear pssh: {e}"))?;
        }
        rw.flush().map_err(|e| format!("flush decrypted M4A: {e}"))?;
        drop(rw);
        fs::rename(&part, out_path).map_err(|e| format!("rename decrypted M4A: {e}"))?;
        Ok(())
    })();
    if res.is_err() {
        let _ = fs::remove_file(&part);
    }
    res
}

fn codec_label(fourcc: &[u8; 4]) -> String {
    match fourcc {
        b"fLaC" => "flac",
        b"mp4a" => "aac",
        b"alac" => "alac",
        b"Opus" => "opus",
        b"ec-3" => "eac3",
        b"ac-3" => "ac3",
        _ => return String::from_utf8_lossy(fourcc).trim().to_ascii_lowercase(),
    }
    .to_owned()
}

pub fn finalize_media(
    input_path: &Path,
    output_dir: &Path,
    decryption_key: &str,
) -> Result<FinalizeOutput, String> {
    let mut input =
        File::open(input_path).map_err(|e| format!("open downloaded media: {e}"))?;
    let file_len = input
        .metadata()
        .map_err(|e| format!("stat downloaded media: {e}"))?
        .len();
    let orig_ext = input_path
        .extension()
        .map(|e| format!(".{}", e.to_string_lossy().to_ascii_lowercase()))
        .unwrap_or_default();

    if !is_bmff(&mut input, file_len)? {
        return Ok(FinalizeOutput {
            file_path: input_path.to_path_buf(),
            extension: orig_ext,
            action: "unchanged",
            codec: String::new(),
        });
    }

    input
        .seek(SeekFrom::Start(0))
        .map_err(|e| format!("rewind top level: {e}"))?;
    let mut moov: Option<BoxHeader> = None;
    let mut moofs: Vec<BoxHeader> = Vec::new();
    let mut pssh_positions: Vec<u64> = Vec::new();
    while let Some(header) = read_box_header(&mut input, file_len)? {
        let next = header.end();
        match &header.kind {
            b"moov" => {
                input
                    .seek(SeekFrom::Start(header.payload_start()))
                    .map_err(|e| format!("scan moov pssh: {e}"))?;
                while let Some(child) = read_box_header(&mut input, header.end())? {
                    if &child.kind == b"pssh" {
                        pssh_positions.push(child.start);
                    }
                    input
                        .seek(SeekFrom::Start(child.end()))
                        .map_err(|e| format!("next moov child: {e}"))?;
                }
                moov = Some(header);
            }
            b"moof" => moofs.push(header),
            b"pssh" => pssh_positions.push(header.start),
            _ => {}
        }
        input
            .seek(SeekFrom::Start(next))
            .map_err(|e| format!("advance top level: {e}"))?;
    }

    let Some(moov) = moov else {
        return Ok(FinalizeOutput {
            file_path: input_path.to_path_buf(),
            extension: orig_ext,
            action: "unchanged",
            codec: String::new(),
        });
    };
    let Some(info) = parse_moov(&mut input, &moov)? else {
        return Ok(FinalizeOutput {
            file_path: input_path.to_path_buf(),
            extension: orig_ext,
            action: "unchanged",
            codec: String::new(),
        });
    };

    let codec = codec_label(&info.original_codec);
    let is_flac = &info.original_codec == b"fLaC";
    if !info.encrypted && !is_flac {
        return Ok(FinalizeOutput {
            file_path: input_path.to_path_buf(),
            extension: orig_ext,
            action: "unchanged",
            codec,
        });
    }

    let stem = input_path
        .file_stem()
        .map(|s| s.to_string_lossy().into_owned())
        .filter(|s| !s.is_empty())
        .unwrap_or_else(|| "track".into());
    fs::create_dir_all(output_dir).map_err(|e| format!("create finalize output dir: {e}"))?;

    if !info.encrypted && is_flac {
        let Some(ref dfla) = info.dfla_blocks else {
            return Err("FLAC-in-MP4 track is missing dfLa metadata".into());
        };
        let out_path = output_dir.join(format!("{stem}_final.flac"));
        remux_to_flac(&mut input, file_len, &info, dfla, &moofs, None, &out_path)?;
        return Ok(FinalizeOutput {
            file_path: out_path,
            extension: ".flac".into(),
            action: "remux_flac",
            codec,
        });
    }

    if &info.scheme != b"cenc" {
        return Err(format!(
            "Unsupported media encryption scheme: {}",
            String::from_utf8_lossy(&info.scheme)
        ));
    }
    let key_candidates = parse_key_candidates(decryption_key);
    if key_candidates.is_empty() {
        return Err("Provider returned an encrypted stream without a valid decryption key".into());
    }

    if is_flac {
        let Some(ref dfla) = info.dfla_blocks else {
            return Err("Encrypted FLAC-in-MP4 track is missing dfLa metadata".into());
        };
        let out_path = output_dir.join(format!("{stem}_final.flac"));
        let mut last_err = String::new();
        for key in &key_candidates {
            let cipher = Aes128::new((&**key).into());
            match remux_to_flac(
                &mut input,
                file_len,
                &info,
                dfla,
                &moofs,
                Some(&cipher),
                &out_path,
            ) {
                Ok(()) => {
                    return Ok(FinalizeOutput {
                        file_path: out_path,
                        extension: ".flac".into(),
                        action: "decrypted_remux_flac",
                        codec,
                    });
                }
                Err(e) => last_err = e,
            }
        }
        return Err(format!(
            "Could not decrypt FLAC stream with provider key: {last_err}"
        ));
    }

    if moofs.is_empty() {
        return Err("Encrypted non-fragmented MP4 is not supported".into());
    }
    let out_path = output_dir.join(format!("{stem}_final.m4a"));
    let cipher = Aes128::new((&*key_candidates[0]).into());
    decrypt_mp4_in_place(input_path, &info, &moofs, &pssh_positions, &cipher, &out_path)?;
    Ok(FinalizeOutput {
        file_path: out_path,
        extension: ".m4a".into(),
        action: "decrypted_m4a",
        codec,
    })
}

#[cfg(test)]
mod tests {
    use super::*;

    fn mkbox(kind: &[u8; 4], payload: &[u8]) -> Vec<u8> {
        let mut out = Vec::with_capacity(8 + payload.len());
        out.extend_from_slice(&((8 + payload.len()) as u32).to_be_bytes());
        out.extend_from_slice(kind);
        out.extend_from_slice(payload);
        out
    }

    fn mkfull(kind: &[u8; 4], ver: u8, flags: u32, payload: &[u8]) -> Vec<u8> {
        let mut body = Vec::with_capacity(4 + payload.len());
        body.push(ver);
        let fb = flags.to_be_bytes();
        body.extend_from_slice(&fb[1..4]);
        body.extend_from_slice(payload);
        mkbox(kind, &body)
    }

    fn build_synthetic_flac_frame() -> (Vec<u8>, Vec<u8>) {
        // Minimal valid 1-channel, 16-bit, 44100 Hz, blocksize=16 constant-0 FLAC frame.
        // STREAMINFO (34 bytes):
        let mut si = [0u8; 34];
        si[0..2].copy_from_slice(&16u16.to_be_bytes()); // min blocksize
        si[2..4].copy_from_slice(&16u16.to_be_bytes()); // max blocksize
        // sr=44100 (20 bits), ch-1=0 (3 bits), bps-1=15 (5 bits), samples=16 (36 bits)
        let packed: u64 = (44100u64 << 44) | (0u64 << 41) | (15u64 << 36) | 16u64;
        si[10..18].copy_from_slice(&packed.to_be_bytes());
        let mut dfla_payload = vec![0x80, 0x00, 0x00, 0x22];
        dfla_payload.extend_from_slice(&si);

        // FLAC frame: sync 0xFFF8, blocksize=16 (code 0x08?), use 192 -> code 0x01? Better:
        // Use reserved? No, code 0x6 => 8-bit (n-1) at end of header: 15 => 16 samples.
        // Byte0: 0xFF, Byte1: 0xF8 (fixed blocking), Byte2: 0x69 (bs=8-bit, sr=44100Hz),
        // Byte3: 0x08 (mono=0, bps=16bit=4 -> 0x08, reserved=0), Byte4: 0x00 (frame #0),
        // Byte5: 0x0F (blocksize-1 = 15).
        let mut frame = vec![0xFF, 0xF8, 0x69, 0x08, 0x00, 0x0F];
        frame.push(crc8_flac(&frame));
        // Subframe: CONSTANT (type 0x00), 16-bit sample = 0x0000
        frame.extend_from_slice(&[0x00, 0x00, 0x00]);
        let crc16 = crc16_flac(&frame);
        frame.extend_from_slice(&crc16.to_be_bytes());
        (dfla_payload, frame)
    }

    fn crc8_flac(data: &[u8]) -> u8 {
        let mut crc = 0u8;
        for &b in data {
            crc ^= b;
            for _ in 0..8 {
                crc = if (crc & 0x80) != 0 {
                    (crc << 1) ^ 0x07
                } else {
                    crc << 1
                };
            }
        }
        crc
    }

    fn crc16_flac(data: &[u8]) -> u16 {
        let mut crc = 0u16;
        for &b in data {
            crc ^= (b as u16) << 8;
            for _ in 0..8 {
                crc = if (crc & 0x8000) != 0 {
                    (crc << 1) ^ 0x8005
                } else {
                    crc << 1
                };
            }
        }
        crc
    }

    #[test]
    fn decrypts_and_remuxes_cenc_fmp4_flac_and_rejects_wrong_key() {
        let key: [u8; 16] = [
            0x00, 0x11, 0x22, 0x33, 0x44, 0x55, 0x66, 0x77, 0x88, 0x99, 0xaa, 0xbb, 0xcc, 0xdd,
            0xee, 0xff,
        ];
        let iv: [u8; 8] = [0x01, 0x02, 0x03, 0x04, 0x05, 0x06, 0x07, 0x08];
        let (dfla_blocks, plain_frame) = build_synthetic_flac_frame();

        let mut enc_frame = plain_frame.clone();
        let cipher = Aes128::new((&key).into());
        decrypt_cenc_sample(&cipher, &mut enc_frame, &iv, &[]).unwrap();

        let ftyp = mkbox(b"ftyp", b"mp41\x00\x00\x00\x00iso8isomdash");
        let tkhd = mkfull(b"tkhd", 0, 3, &{
            let mut b = vec![0u8; 80];
            b[8..12].copy_from_slice(&1u32.to_be_bytes());
            b
        });
        let hdlr = mkfull(b"hdlr", 0, 0, b"\x00\x00\x00\x00soun\x00\x00\x00\x00\x00\x00\x00\x00\x00\x00\x00\x00");
        let dfla = mkfull(b"dfLa", 0, 0, &dfla_blocks);
        let frma = mkbox(b"frma", b"fLaC");
        let schm = mkfull(b"schm", 0, 0, b"cenc\x00\x01\x00\x00");
        let mut tenc_body = vec![0u8; 20];
        tenc_body[2] = 1; // default_isProtected
        tenc_body[3] = 8; // default_Per_Sample_IV_Size
        let tenc = mkfull(b"tenc", 0, 0, &tenc_body);
        let schi = mkbox(b"schi", &tenc);
        let sinf = mkbox(b"sinf", &[frma, schm, schi].concat());
        let mut enca_body = vec![0u8; 28];
        enca_body.extend_from_slice(&dfla);
        enca_body.extend_from_slice(&sinf);
        let enca = mkbox(b"enca", &enca_body);
        let stsd = mkfull(b"stsd", 0, 0, &[1u32.to_be_bytes().as_slice(), &enca].concat());
        let stbl = mkbox(b"stbl", &stsd);
        let minf = mkbox(b"minf", &stbl);
        let mdia = mkbox(b"mdia", &[hdlr, minf].concat());
        let trak = mkbox(b"trak", &[tkhd, mdia].concat());
        let moov = mkbox(b"moov", &trak);

        // Build moof with tfhd + trun + senc
        let tfhd = mkfull(b"tfhd", 0, 0x020000, &1u32.to_be_bytes());
        let mut senc_body = Vec::new();
        senc_body.extend_from_slice(&1u32.to_be_bytes());
        senc_body.extend_from_slice(&iv);
        let senc = mkfull(b"senc", 0, 0, &senc_body);
        // Compute moof size with 1 trun entry (data_offset + sample_size)
        let trun_placeholder = mkfull(
            b"trun",
            0,
            0x000201,
            &[
                1u32.to_be_bytes().as_slice(),
                0i32.to_be_bytes().as_slice(),
                (enc_frame.len() as u32).to_be_bytes().as_slice(),
            ]
            .concat(),
        );
        let traf_len = 8 + tfhd.len() + trun_placeholder.len() + senc.len();
        let moof_len = 8 + traf_len;
        let data_offset = (moof_len + 8) as i32;
        let trun = mkfull(
            b"trun",
            0,
            0x000201,
            &[
                1u32.to_be_bytes().as_slice(),
                data_offset.to_be_bytes().as_slice(),
                (enc_frame.len() as u32).to_be_bytes().as_slice(),
            ]
            .concat(),
        );
        let traf = mkbox(b"traf", &[tfhd, trun, senc].concat());
        let moof = mkbox(b"moof", &traf);
        let mdat = mkbox(b"mdat", &enc_frame);

        let dir = std::env::temp_dir().join(format!("fc_finalize_test_{}", std::process::id()));
        let _ = fs::remove_dir_all(&dir);
        fs::create_dir_all(&dir).unwrap();
        let in_path = dir.join("track.m4a");
        fs::write(&in_path, [ftyp, moov, moof, mdat].concat()).unwrap();

        // Wrong key must fail and leave no output file.
        assert!(finalize_media(&in_path, &dir, "00000000000000000000000000000000").is_err());
        assert!(!dir.join("track_final.flac").exists());

        // Right key (kid:key format) must produce valid native FLAC.
        let out = finalize_media(
            &in_path,
            &dir,
            "deadbeefdeadbeefdeadbeefdeadbeef:00112233445566778899aabbccddeeff",
        )
        .unwrap();
        assert_eq!(out.extension, ".flac");
        assert_eq!(out.action, "decrypted_remux_flac");
        let mut reader = claxon::FlacReader::open(&out.file_path).unwrap();
        let samples: Vec<i32> = reader.samples().map(|s| s.unwrap()).collect();
        assert_eq!(samples, vec![0i32; 16]);

        let _ = fs::remove_dir_all(&dir);
    }

    #[test]
    fn key_candidate_parser_accepts_hex_kid_pair_and_base64() {
        let hex = "00112233445566778899aabbccddeeff";
        let expected = decode_hex_16(hex).unwrap();
        assert_eq!(parse_key_candidates(hex)[0].as_slice(), &expected);
        assert_eq!(
            parse_key_candidates("0x00112233445566778899aabbccddeeff")[0].as_slice(),
            &expected
        );
        assert_eq!(
            parse_key_candidates("aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa:00112233445566778899aabbccddeeff")[0]
                .as_slice(),
            &expected
        );
        let b64 = BASE64_STD.encode(expected);
        assert_eq!(parse_key_candidates(&b64)[0].as_slice(), &expected);
    }

    fn build_cenc_fmp4(
        codec: &[u8; 4],
        scheme: &[u8; 4],
        extra_sample_child: &[u8],
        enc_sample: &[u8],
        iv: &[u8; 8],
        subsamples: &[(u16, u32)],
    ) -> (Vec<u8>, usize) {
        let ftyp = mkbox(b"ftyp", b"mp41\x00\x00\x00\x00iso8isomdash");
        let tkhd = mkfull(b"tkhd", 0, 3, &{
            let mut b = vec![0u8; 80];
            b[8..12].copy_from_slice(&1u32.to_be_bytes());
            b
        });
        let hdlr = mkfull(
            b"hdlr",
            0,
            0,
            b"\x00\x00\x00\x00soun\x00\x00\x00\x00\x00\x00\x00\x00\x00\x00\x00\x00",
        );
        let frma = mkbox(b"frma", codec);
        let mut schm_body = Vec::with_capacity(8);
        schm_body.extend_from_slice(scheme);
        schm_body.extend_from_slice(&[0x00, 0x01, 0x00, 0x00]);
        let schm = mkfull(b"schm", 0, 0, &schm_body);
        let mut tenc_body = vec![0u8; 20];
        tenc_body[2] = 1; // default_isProtected
        tenc_body[3] = 8; // default_Per_Sample_IV_Size
        let tenc = mkfull(b"tenc", 0, 0, &tenc_body);
        let schi = mkbox(b"schi", &tenc);
        let sinf = mkbox(b"sinf", &[frma, schm, schi].concat());
        let mut enca_body = vec![0u8; 28];
        enca_body.extend_from_slice(extra_sample_child);
        enca_body.extend_from_slice(&sinf);
        let enca = mkbox(b"enca", &enca_body);
        let stsd = mkfull(b"stsd", 0, 0, &[1u32.to_be_bytes().as_slice(), &enca].concat());
        let stbl = mkbox(b"stbl", &stsd);
        let minf = mkbox(b"minf", &stbl);
        let mdia = mkbox(b"mdia", &[hdlr, minf].concat());
        let trak = mkbox(b"trak", &[tkhd, mdia].concat());
        let pssh = mkfull(b"pssh", 0, 0, &[0u8; 20]);
        let moov = mkbox(b"moov", &[trak, pssh].concat());

        let tfhd = mkfull(b"tfhd", 0, 0x020000, &1u32.to_be_bytes());
        let saiz = mkfull(b"saiz", 0, 0, &[8u8, 0, 0, 0, 1]);
        let saio = mkfull(b"saio", 0, 0, &[0, 0, 0, 1, 0, 0, 0, 0]);
        let mut senc_body = Vec::new();
        senc_body.extend_from_slice(&1u32.to_be_bytes());
        senc_body.extend_from_slice(iv);
        let senc_flags = if subsamples.is_empty() { 0u32 } else { 0x02u32 };
        if !subsamples.is_empty() {
            senc_body.extend_from_slice(&(subsamples.len() as u16).to_be_bytes());
            for &(clear, enc) in subsamples {
                senc_body.extend_from_slice(&clear.to_be_bytes());
                senc_body.extend_from_slice(&enc.to_be_bytes());
            }
        }
        let senc = mkfull(b"senc", 0, senc_flags, &senc_body);
        let trun_placeholder = mkfull(
            b"trun",
            0,
            0x000201,
            &[
                1u32.to_be_bytes().as_slice(),
                0i32.to_be_bytes().as_slice(),
                (enc_sample.len() as u32).to_be_bytes().as_slice(),
            ]
            .concat(),
        );
        let traf_len = 8 + tfhd.len() + trun_placeholder.len() + saiz.len() + saio.len() + senc.len();
        let moof_len = 8 + traf_len;
        let data_offset = (moof_len + 8) as i32;
        let trun = mkfull(
            b"trun",
            0,
            0x000201,
            &[
                1u32.to_be_bytes().as_slice(),
                data_offset.to_be_bytes().as_slice(),
                (enc_sample.len() as u32).to_be_bytes().as_slice(),
            ]
            .concat(),
        );
        let traf = mkbox(b"traf", &[tfhd, trun, saiz, saio, senc].concat());
        let moof = mkbox(b"moof", &traf);
        let mdat_header_end = ftyp.len() + moov.len() + moof.len() + 8;
        let mdat = mkbox(b"mdat", enc_sample);
        ([ftyp, moov, moof, mdat].concat(), mdat_header_end)
    }

    #[test]
    fn decrypts_cenc_non_flac_mp4a_alac_opus_and_clears_protection_boxes() {
        let key: [u8; 16] = [
            0x10, 0x20, 0x30, 0x40, 0x50, 0x60, 0x70, 0x80, 0x90, 0xa0, 0xb0, 0xc0, 0xd0, 0xe0,
            0xf0, 0x01,
        ];
        let hex_key = "102030405060708090a0b0c0d0e0f001";
        let iv: [u8; 8] = [0xaa, 0xbb, 0xcc, 0xdd, 0xee, 0xff, 0x00, 0x11];
        let cipher = Aes128::new((&key).into());

        for (codec, label) in [(b"mp4a", "aac"), (b"alac", "alac"), (b"Opus", "opus")] {
            let plain: Vec<u8> = (0u8..75).collect();
            let mut enc = plain.clone();
            decrypt_cenc_sample(&cipher, &mut enc, &iv, &[]).unwrap();
            let (file_bytes, payload_off) = build_cenc_fmp4(codec, b"cenc", &[], &enc, &iv, &[]);

            let dir = std::env::temp_dir().join(format!("fc_nonflac_{label}_{}", std::process::id()));
            let _ = fs::remove_dir_all(&dir);
            fs::create_dir_all(&dir).unwrap();
            let in_path = dir.join("stream.m4a");
            fs::write(&in_path, &file_bytes).unwrap();

            let out = finalize_media(&in_path, &dir, hex_key).unwrap();
            assert_eq!(out.extension, ".m4a");
            assert_eq!(out.action, "decrypted_m4a");
            assert_eq!(out.codec, label);

            let out_bytes = fs::read(&out.file_path).unwrap();
            assert_eq!(out_bytes.len(), file_bytes.len());
            assert_eq!(&out_bytes[payload_off..payload_off + plain.len()], &plain[..]);
            assert!(out_bytes.windows(4).any(|w| w == codec));
            for forbidden in [b"enca", b"sinf", b"pssh", b"senc", b"saiz", b"saio"] {
                assert!(
                    !out_bytes.windows(4).any(|w| w == forbidden),
                    "box {:?} should have been cleared to free for {label}",
                    String::from_utf8_lossy(forbidden)
                );
            }
            let _ = fs::remove_dir_all(&dir);
        }
    }

    #[test]
    fn decrypts_cenc_subsample_encryption_with_continuous_ctr_keystream() {
        let key: [u8; 16] = [
            0xde, 0xad, 0xbe, 0xef, 0x01, 0x23, 0x45, 0x67, 0x89, 0xab, 0xcd, 0xef, 0xfe, 0xdc,
            0xba, 0x98,
        ];
        let hex_key = "deadbeef0123456789abcdeffedcba98";
        let iv: [u8; 8] = [0x11, 0x22, 0x33, 0x44, 0x55, 0x66, 0x77, 0x88];
        let cipher = Aes128::new((&key).into());

        // 100 bytes spanning clear headers + multiple protected blocks crossing 16-byte AES boundaries.
        let subsamples = vec![(5u16, 23u32), (7u16, 31u32), (4u16, 30u32)];
        let plain: Vec<u8> = (0u8..100).map(|i| i.wrapping_mul(3).wrapping_add(7)).collect();
        let mut enc = plain.clone();
        decrypt_cenc_sample(&cipher, &mut enc, &iv, &subsamples).unwrap();
        // Clear prefix must remain unchanged, protected slice must differ.
        assert_eq!(&enc[0..5], &plain[0..5]);
        assert_ne!(&enc[5..28], &plain[5..28]);
        assert_eq!(&enc[28..35], &plain[28..35]);

        let (file_bytes, payload_off) = build_cenc_fmp4(b"mp4a", b"cenc", &[], &enc, &iv, &subsamples);
        let dir = std::env::temp_dir().join(format!("fc_subsamples_{}", std::process::id()));
        let _ = fs::remove_dir_all(&dir);
        fs::create_dir_all(&dir).unwrap();
        let in_path = dir.join("sub.m4a");
        fs::write(&in_path, &file_bytes).unwrap();

        let out = finalize_media(&in_path, &dir, hex_key).unwrap();
        assert_eq!(out.action, "decrypted_m4a");
        let out_bytes = fs::read(&out.file_path).unwrap();
        assert_eq!(&out_bytes[payload_off..payload_off + plain.len()], &plain[..]);
        let _ = fs::remove_dir_all(&dir);
    }

    #[test]
    fn remuxes_unencrypted_fragmented_and_non_fragmented_flac_mp4() {
        let (dfla_blocks, plain_frame) = build_synthetic_flac_frame();
        let ftyp = mkbox(b"ftyp", b"mp41\x00\x00\x00\x00iso8isom");
        let tkhd = mkfull(b"tkhd", 0, 3, &{
            let mut b = vec![0u8; 80];
            b[8..12].copy_from_slice(&1u32.to_be_bytes());
            b
        });
        let hdlr = mkfull(
            b"hdlr",
            0,
            0,
            b"\x00\x00\x00\x00soun\x00\x00\x00\x00\x00\x00\x00\x00\x00\x00\x00\x00",
        );
        let dfla = mkfull(b"dfLa", 0, 0, &dfla_blocks);
        let mut flac_body = vec![0u8; 28];
        flac_body.extend_from_slice(&dfla);
        let flac_entry = mkbox(b"fLaC", &flac_body);
        let stsd = mkfull(b"stsd", 0, 0, &[1u32.to_be_bytes().as_slice(), &flac_entry].concat());

        // 1) Fragmented unencrypted fLaC-in-MP4
        let moov_f = mkbox(
            b"moov",
            &mkbox(
                b"trak",
                &[tkhd.clone(), mkbox(b"mdia", &[hdlr.clone(), mkbox(b"minf", &mkbox(b"stbl", &stsd))].concat())].concat(),
            ),
        );
        let tfhd = mkfull(b"tfhd", 0, 0x020000, &1u32.to_be_bytes());
        let trun_ph = mkfull(
            b"trun",
            0,
            0x000201,
            &[1u32.to_be_bytes().as_slice(), 0i32.to_be_bytes().as_slice(), (plain_frame.len() as u32).to_be_bytes().as_slice()].concat(),
        );
        let data_offset = (8 + 8 + tfhd.len() + trun_ph.len() + 8) as i32;
        let trun = mkfull(
            b"trun",
            0,
            0x000201,
            &[1u32.to_be_bytes().as_slice(), data_offset.to_be_bytes().as_slice(), (plain_frame.len() as u32).to_be_bytes().as_slice()].concat(),
        );
        let moof = mkbox(b"moof", &mkbox(b"traf", &[tfhd, trun].concat()));
        let mdat = mkbox(b"mdat", &plain_frame);

        let dir = std::env::temp_dir().join(format!("fc_clear_flac_{}", std::process::id()));
        let _ = fs::remove_dir_all(&dir);
        fs::create_dir_all(&dir).unwrap();
        let frag_in = dir.join("frag.m4a");
        fs::write(&frag_in, [ftyp.clone(), moov_f, moof, mdat.clone()].concat()).unwrap();
        let out_f = finalize_media(&frag_in, &dir, "").unwrap();
        assert_eq!(out_f.action, "remux_flac");
        assert_eq!(out_f.extension, ".flac");
        let samples_f: Vec<i32> = claxon::FlacReader::open(&out_f.file_path).unwrap().samples().map(|s| s.unwrap()).collect();
        assert_eq!(samples_f, vec![0i32; 16]);

        // 2) Non-fragmented unencrypted fLaC-in-MP4 (stsz + stsc + stco)
        let stsz = mkfull(b"stsz", 0, 0, &[0u32.to_be_bytes().as_slice(), 1u32.to_be_bytes().as_slice(), (plain_frame.len() as u32).to_be_bytes().as_slice()].concat());
        let stsc = mkfull(b"stsc", 0, 0, &[1u32.to_be_bytes().as_slice(), 1u32.to_be_bytes().as_slice(), 1u32.to_be_bytes().as_slice(), 1u32.to_be_bytes().as_slice()].concat());
        let stco_ph = mkfull(b"stco", 0, 0, &[1u32.to_be_bytes().as_slice(), 0u32.to_be_bytes().as_slice()].concat());
        let stbl_ph = mkbox(b"stbl", &[stsd.clone(), stsz.clone(), stsc.clone(), stco_ph].concat());
        let moov_ph = mkbox(b"moov", &mkbox(b"trak", &[tkhd.clone(), mkbox(b"mdia", &[hdlr.clone(), mkbox(b"minf", &stbl_ph)].concat())].concat()));
        let payload_offset = (ftyp.len() + moov_ph.len() + 8) as u32;
        let stco = mkfull(b"stco", 0, 0, &[1u32.to_be_bytes().as_slice(), payload_offset.to_be_bytes().as_slice()].concat());
        let stbl_p = mkbox(b"stbl", &[stsd, stsz, stsc, stco].concat());
        let moov_p = mkbox(b"moov", &mkbox(b"trak", &[tkhd, mkbox(b"mdia", &[hdlr, mkbox(b"minf", &stbl_p)].concat())].concat()));
        let prog_in = dir.join("prog.m4a");
        fs::write(&prog_in, [ftyp, moov_p, mdat].concat()).unwrap();
        let out_p = finalize_media(&prog_in, &dir, "").unwrap();
        assert_eq!(out_p.action, "remux_flac");
        let samples_p: Vec<i32> = claxon::FlacReader::open(&out_p.file_path).unwrap().samples().map(|s| s.unwrap()).collect();
        assert_eq!(samples_p, vec![0i32; 16]);

        let _ = fs::remove_dir_all(&dir);
    }

    #[test]
    fn rejects_missing_key_and_unsupported_scheme() {
        let iv: [u8; 8] = [1, 2, 3, 4, 5, 6, 7, 8];
        let enc = vec![0u8; 32];
        let dir = std::env::temp_dir().join(format!("fc_reject_{}", std::process::id()));
        let _ = fs::remove_dir_all(&dir);
        fs::create_dir_all(&dir).unwrap();

        // Missing key
        let (bytes_cenc, _) = build_cenc_fmp4(b"mp4a", b"cenc", &[], &enc, &iv, &[]);
        let p1 = dir.join("nokey.m4a");
        fs::write(&p1, &bytes_cenc).unwrap();
        assert!(finalize_media(&p1, &dir, "").unwrap_err().contains("without a valid decryption key"));
        assert!(!dir.join("nokey_final.m4a").exists());

        // Unsupported cbcs scheme
        let (bytes_cbcs, _) = build_cenc_fmp4(b"mp4a", b"cbcs", &[], &enc, &iv, &[]);
        let p2 = dir.join("cbcs.m4a");
        fs::write(&p2, &bytes_cbcs).unwrap();
        assert!(finalize_media(&p2, &dir, "00112233445566778899aabbccddeeff").unwrap_err().contains("cbcs"));
        assert!(!dir.join("cbcs_final.m4a").exists());

        let _ = fs::remove_dir_all(&dir);
    }
}

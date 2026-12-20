#!/usr/bin/env python3
"""Build the offline stop-sign SQLite pack and the Java data class for Waze.

Reads an OpenStreetMap PBF extract, keeps nodes tagged highway=stop, and writes
a small SQLite database plus the generated StopSignsData.java embedded in the
audio-apps extension. No OSM tooling is needed; the PBF decoder below reads the
few protobuf messages used by dense nodes.

Usage:
  python tools/osm_stop_signs.py INPUT.osm.pbf OUTPUT.db VISIBILITY.java VERSION LABEL
"""

import argparse
import base64
import gzip
import io
import json
import os
import re
import sqlite3
import sys
import zlib

MAX_BLOB_BYTES = 64 * 1024 * 1024


def read_varint(buf, pos):
    result = 0
    shift = 0
    n = len(buf)
    while pos < n:
        b = buf[pos]
        pos += 1
        result |= (b & 0x7F) << shift
        if b < 0x80:
            return result, pos
        shift += 7
        if shift > 70:
            raise ValueError("varint too long")
    raise ValueError("truncated varint")


def zigzag(n):
    return (n >> 1) ^ -(n & 1)


def fields(buf):
    pos = 0
    n = len(buf)
    while pos < n:
        key, pos = read_varint(buf, pos)
        field = key >> 3
        wire = key & 7
        if wire == 0:
            val, pos = read_varint(buf, pos)
        elif wire == 2:
            size, pos = read_varint(buf, pos)
            if pos + size > n:
                raise ValueError("truncated length-delimited field")
            val = buf[pos:pos + size]
            pos += size
        elif wire == 1:
            val = buf[pos:pos + 8]
            pos += 8
        elif wire == 5:
            val = buf[pos:pos + 4]
            pos += 4
        else:
            raise ValueError("unsupported wire type %d" % wire)
        yield field, wire, val


def packed_varints(buf):
    out = []
    pos = 0
    n = len(buf)
    while pos < n:
        value, pos = read_varint(buf, pos)
        out.append(value)
    return out


def parse_dense_nodes(data, strings, granularity, lat_offset, lon_offset, emit):
    ids, lats, lons, keys_vals = [], [], [], None
    for field, wire, val in fields(data):
        if wire != 2:
            continue
        if field == 1:
            ids = packed_varints(val)
        elif field == 8:
            lats = packed_varints(val)
        elif field == 9:
            lons = packed_varints(val)
        elif field == 10:
            keys_vals = packed_varints(val)
    if not (len(ids) == len(lats) == len(lons)):
        raise ValueError("dense node arrays differ in length")
    cur_id = cur_lat = cur_lon = 0
    kpos = 0
    klen = len(keys_vals) if keys_vals is not None else 0
    for i in range(len(ids)):
        cur_id += zigzag(ids[i])
        cur_lat += zigzag(lats[i])
        cur_lon += zigzag(lons[i])
        lat = (lat_offset + granularity * cur_lat) * 1e-9
        lon = (lon_offset + granularity * cur_lon) * 1e-9
        stop = False
        if keys_vals is not None:
            if kpos < klen:
                while kpos < klen:
                    k = keys_vals[kpos]
                    kpos += 1
                    if k == 0:
                        break
                    if kpos >= klen:
                        raise ValueError("keys_vals has a key without a value")
                    v = keys_vals[kpos]
                    kpos += 1
                    if k < len(strings) and v < len(strings):
                        if strings[k] == b"highway" and strings[v] == b"stop":
                            stop = True
        else:
            # No keys_vals: every node has no tags.
            stop = False
        if stop:
            emit(cur_id, lat, lon)
    if keys_vals is not None and kpos != klen:
        raise ValueError("keys_vals did not line up with nodes")


def parse_primitive_block(data, emit):
    strings = []
    groups = []
    granularity = 100
    lat_offset = 0
    lon_offset = 0
    for field, wire, val in fields(data):
        if field == 1 and wire == 2:
            strings = [v for f, w, v in fields(val) if f == 1 and w == 2]
        elif field == 2 and wire == 2:
            groups.append(val)
        elif field == 17 and wire == 0:
            granularity = val
        elif field == 19 and wire == 0:
            lat_offset = val if val < (1 << 63) else val - (1 << 64)
        elif field == 20 and wire == 0:
            lon_offset = val if val < (1 << 63) else val - (1 << 64)
    for group in groups:
        for field, wire, val in fields(group):
            if field == 2 and wire == 2:
                parse_dense_nodes(val, strings, granularity, lat_offset, lon_offset, emit)
            elif field == 1 and wire == 2:
                # Less common non-dense node: parse id/lat/lon/tags directly.
                node_id = lat = lon = 0
                tags = []
                for nf, nw, nv in fields(val):
                    if nf == 1 and nw == 0:
                        node_id = nv
                    elif nf == 2 and nw == 2:
                        tag = {}
                        for tf, tw, tv in fields(nv):
                            if tw == 2:
                                tag[tf] = tv
                        if b"k" in tag and b"v" in tag:
                            tags.append((tag[b"k"], tag[b"v"]))
                    elif nf == 8 and nw == 0:
                        lat = nv
                    elif nf == 9 and nw == 0:
                        lon = nv
                if (b"highway", b"stop") in tags:
                    emit(node_id, (lat_offset + granularity * lat) * 1e-9,
                         (lon_offset + granularity * lon) * 1e-9)


def read_pbf(path, emit):
    with open(path, "rb") as fh:
        while True:
            head = fh.read(4)
            if not head:
                break
            if len(head) != 4:
                raise ValueError("truncated blob header length")
            header_len = int.from_bytes(head, "big")
            if header_len <= 0 or header_len > 65536:
                raise ValueError("bad blob header length %d" % header_len)
            header = fh.read(header_len)
            blob_type = None
            datasize = 0
            for field, wire, val in fields(header):
                if field == 1 and wire == 2:
                    blob_type = val
                elif field == 3 and wire == 0:
                    datasize = val
            if datasize <= 0 or datasize > MAX_BLOB_BYTES:
                raise ValueError("bad blob size %d" % datasize)
            blob = fh.read(datasize)
            if len(blob) != datasize:
                raise ValueError("truncated blob")
            if blob_type != b"OSMData":
                continue
            raw = None
            zdata = None
            for field, wire, val in fields(blob):
                if field == 1 and wire == 2:
                    raw = val
                elif field == 3 and wire == 2:
                    zdata = val
            if raw is not None:
                block = raw
            elif zdata is not None:
                block = zlib.decompress(zdata)
            else:
                continue
            parse_primitive_block(block, emit)


def build_db(rows, out_path, source, source_date, region):
    if os.path.exists(out_path):
        os.remove(out_path)
    con = sqlite3.connect(out_path)
    cur = con.cursor()
    cur.execute("PRAGMA journal_mode=OFF")
    cur.execute("PRAGMA synchronous=OFF")
    cur.execute("CREATE TABLE stop_signs (id INTEGER PRIMARY KEY, lat_e6 INTEGER NOT NULL, lon_e6 INTEGER NOT NULL)")
    cur.execute("CREATE INDEX idx_stop_signs_lat_lon ON stop_signs (lat_e6, lon_e6)")
    cur.execute("CREATE TABLE meta (key TEXT PRIMARY KEY, value TEXT)")
    cur.executemany("INSERT INTO stop_signs(id, lat_e6, lon_e6) VALUES (?,?,?)", rows)
    cur.executemany("INSERT INTO meta(key, value) VALUES (?,?)", [
        ("source", source),
        ("source_date", source_date),
        ("license", "ODbL-1.0"),
        ("attribution", "OpenStreetMap contributors"),
        ("region", region),
        ("nodes", str(len(rows))),
    ])
    con.commit()
    cur.execute("VACUUM")
    con.close()


def java_class(db_path, version, out_path):
    raw = open(db_path, "rb").read()
    packed = gzip.compress(raw, compresslevel=9, mtime=0)
    b64 = base64.b64encode(packed).decode("ascii")
    chunks = [b64[i:i + 8000] for i in range(0, len(b64), 8000)]
    lines = []
    lines.append("package io.github.forsigh.waze.extension.audioapps.radars;")
    lines.append("")
    lines.append("/** Generated by tools/osm_stop_signs.py. Offline OpenStreetMap stop nodes. */")
    lines.append("final class StopSignsData {")
    lines.append("    static final String VERSION = %s;" % json.dumps(version))
    lines.append("    private static final int RAW_BYTES = %d;" % len(raw))
    lines.append("    private static final String[] CHUNKS = {")
    for chunk in chunks:
        lines.append("        %s," % json.dumps(chunk))
    lines.append("    };")
    lines.append("")
    lines.append("    private StopSignsData() {")
    lines.append("    }")
    lines.append("")
    lines.append("    static byte[] bytes() throws Exception {")
    lines.append("        StringBuilder joined = new StringBuilder(%d);" % len(b64))
    lines.append("        for (String chunk : CHUNKS) joined.append(chunk);")
    lines.append("        byte[] packed = android.util.Base64.decode(joined.toString(), android.util.Base64.NO_WRAP);")
    lines.append("        java.io.ByteArrayInputStream in = new java.io.ByteArrayInputStream(packed);")
    lines.append("        java.util.zip.GZIPInputStream gz = new java.util.zip.GZIPInputStream(in);")
    lines.append("        java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream(RAW_BYTES);")
    lines.append("        byte[] buf = new byte[8192];")
    lines.append("        int n;")
    lines.append("        while ((n = gz.read(buf)) > 0) out.write(buf, 0, n);")
    lines.append("        gz.close();")
    lines.append("        return out.toByteArray();")
    lines.append("    }")
    lines.append("}")
    with open(out_path, "w", encoding="utf-8", newline="\n") as fh:
        fh.write("\n".join(lines) + "\n")
    return len(raw), len(packed), len(b64), len(chunks)


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("pbf")
    ap.add_argument("db")
    ap.add_argument("java")
    ap.add_argument("version")
    ap.add_argument("region")
    args = ap.parse_args()

    rows = []
    seen = set()

    def emit(node_id, lat, lon):
        if not (-90.0 <= lat <= 90.0 and -180.0 <= lon <= 180.0):
            return
        key = (round(lat * 1e6), round(lon * 1e6))
        if key in seen or node_id in seen:
            return
        seen.add(node_id)
        seen.add(key)
        rows.append((int(node_id), key[0], key[1]))

    read_pbf(args.pbf, emit)
    rows.sort(key=lambda r: r[0])
    if not rows:
        raise SystemExit("no highway=stop nodes found")
    date_match = re.search(r"\d{4}-\d{2}-\d{2}", args.version)
    source_date = date_match.group(0) if date_match else args.version
    build_db(rows, args.db, os.path.basename(args.pbf), source_date, args.region)
    raw_len, packed_len, b64_len, chunk_count = java_class(args.db, args.version, args.java)
    print("stop signs: %d nodes -> %s (%d bytes, gzip %d, base64 %d, %d chunks)" %
          (len(rows), args.db, raw_len, packed_len, b64_len, chunk_count))
    print("java: %s (%d bytes)" % (args.java, os.path.getsize(args.java)))
    print("first: %s" % (rows[:3],))
    print("last: %s" % (rows[-3:],))


if __name__ == "__main__":
    main()

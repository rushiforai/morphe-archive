"""The hosts an app contacted, read from an emulator packet capture (no TLS interception needed).

Two sources per packet: DNS queries (UDP port 53) and the server name (SNI) in TLS ClientHello
messages. Gates R4 (off = original) and T1 (every destination documented) compare these sets.

usage: python -I gates/netlog.py <capture.pcap>
"""
import struct
import sys


def packets(data):
    """(link type, frame bytes) for each packet of a classic pcap file."""
    magic = data[:4]
    endian = "<" if magic in (b"\xd4\xc3\xb2\xa1", b"\x4d\x3c\xb2\xa1") else ">"
    link = struct.unpack_from(endian + "I", data, 20)[0]
    offset = 24
    while offset + 16 <= len(data):
        length = struct.unpack_from(endian + "I", data, offset + 8)[0]
        yield link, data[offset + 16:offset + 16 + length]
        offset += 16 + length


def ip_payload(link, frame):
    """(protocol, source port, destination port, payload) of an IPv4/IPv6 TCP or UDP packet, or None."""
    if link == 1:  # Ethernet
        if len(frame) < 14:
            return None
        ethertype = struct.unpack_from(">H", frame, 12)[0]
        frame = frame[14:]
    elif link == 101:  # raw IP
        ethertype = 0x0800 if frame and frame[0] >> 4 == 4 else 0x86DD
    else:
        return None
    if ethertype == 0x0800 and len(frame) >= 20:
        header = (frame[0] & 0x0F) * 4
        protocol, body = frame[9], frame[header:]
    elif ethertype == 0x86DD and len(frame) >= 40:
        protocol, body = frame[6], frame[40:]
    else:
        return None
    if protocol == 17 and len(body) >= 8:
        source, destination = struct.unpack_from(">HH", body, 0)
        return "udp", source, destination, body[8:]
    if protocol == 6 and len(body) >= 20:
        source, destination = struct.unpack_from(">HH", body, 0)
        return "tcp", source, destination, body[(body[12] >> 4) * 4:]
    return None


def dns_query(payload):
    """The name asked in a DNS query, or None."""
    if len(payload) < 13 or payload[2] & 0x80:  # a response, not a query
        return None
    labels, offset = [], 12
    while offset < len(payload) and payload[offset]:
        length = payload[offset]
        if length & 0xC0:
            return None
        labels.append(payload[offset + 1:offset + 1 + length].decode("ascii", "replace"))
        offset += 1 + length
    return ".".join(labels).lower() or None


def tls_server_name(payload):
    """The SNI of a TLS ClientHello that starts in this segment, or None."""
    if len(payload) < 43 or payload[0] != 0x16 or payload[5] != 0x01:
        return None
    try:
        offset = 43
        offset += 1 + payload[offset]  # session id
        offset += 2 + struct.unpack_from(">H", payload, offset)[0]  # cipher suites
        offset += 1 + payload[offset]  # compression methods
        end = offset + 2 + struct.unpack_from(">H", payload, offset)[0]
        offset += 2
        while offset + 4 <= min(end, len(payload)):
            kind, length = struct.unpack_from(">HH", payload, offset)
            if kind == 0:  # server_name
                name_length = struct.unpack_from(">H", payload, offset + 7)[0]
                if offset + 9 + name_length > len(payload):
                    return None
                return payload[offset + 9:offset + 9 + name_length].decode("ascii", "replace").lower()
            offset += 4 + length
    except (struct.error, IndexError):
        return None
    return None


def hosts(data):
    """{"dns": {names}, "tls": {server names}} contacted in a capture."""
    found = {"dns": set(), "tls": set()}
    for link, frame in packets(data):
        parsed = ip_payload(link, frame)
        if not parsed:
            continue
        protocol, _, destination, payload = parsed
        if protocol == "udp" and destination == 53:
            name = dns_query(payload)
            if name:
                found["dns"].add(name)
        elif protocol == "tcp":
            name = tls_server_name(payload)
            if name:
                found["tls"].add(name)
    return found


if __name__ == "__main__":
    if len(sys.argv) != 2:
        sys.exit(__doc__)
    with open(sys.argv[1], "rb") as f:
        result = hosts(f.read())
    for kind in ("dns", "tls"):
        print(f"{kind}: {len(result[kind])}")
        for host in sorted(result[kind]):
            print(f"  {host}")

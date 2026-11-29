"""Search a Hermes bundle next to its hermes-dec disassembly. bin/hermes-find runs it; run with python3 -I.

    python3 -I bin/lib/hermes_find.py <hermes dir> --index <cache file> <command> [arguments]

The directory is the one bin/decompile writes: index.android.bundle, disassembly.hasm, header.txt.

  find <pattern> [function] [--all]   functions whose bytecode has the byte pattern, with the offset in each
                                      (hex bytes, ?? for any byte: '6f ?? ?? 01'); limited to one function
                                      when given, and to the first 40 hits without --all
  dis <function> [from [to]]          a function's disassembly between two offsets in its body (hex;
                                      from 0, to from + 0x80 when not given)
  bytes <function> <from> <length>    bytes of a function's body as hex (offset and length in hex)
  str <text> [--exact]                the bundle's strings that contain the text, with their string ids
  functions [text]                    the functions whose name contains the text (all without one):
                                      id, size, offset in the bundle, name

A function is given by its id (the number after "Function #" in the disassembly) or by its name when only
one function has it. Offsets inside a function are the ones the disassembly prints and a hermesPatch edit
takes. The function table is read from disassembly.hasm once and kept in the cache file.
"""

import argparse
import mmap
import re
import sys
from pathlib import Path

sys.dont_write_bytecode = True

FUNCTION = re.compile(r'^=> \[Function #(\d+) "?(.*?)"? of (\d+) bytes\].*@ offset 0x([0-9a-f]+)')
INSTRUCTION = re.compile(r"==> ([0-9a-f]{8}): (.*)")
STRING_ENTRY = re.compile(r"=> <StringKind\.(\w+): \d+>: (.*)")
SHOWN = 40


def read_functions(directory, cache):
    """[(id, name, size, offset in the bundle, line in disassembly.hasm)], from the cache when it is current."""
    disassembly = directory / "disassembly.hasm"
    if not disassembly.is_file():
        sys.exit(f"no {disassembly}: run bin/decompile for this app version (it writes the hermes directory)")
    stat = disassembly.stat()
    stamp = f"# {disassembly.resolve()} {stat.st_size} {stat.st_mtime_ns}"
    if cache.is_file():
        lines = cache.read_text(encoding="utf-8").splitlines()
        if lines and lines[0] == stamp:
            return [(int(i), name, int(size), int(offset), int(line))
                    for i, size, offset, line, name in (entry.split("\t", 4) for entry in lines[1:])]
    functions = []
    with open(disassembly, encoding="utf-8", errors="replace") as source:
        for number, line in enumerate(source, 1):
            if line.startswith("=> [Function #"):
                found = FUNCTION.match(line)
                if found:
                    functions.append((int(found[1]), found[2], int(found[3]), int(found[4], 16), number))
    cache.parent.mkdir(parents=True, exist_ok=True)
    cache.write_text(stamp + "\n" + "".join(f"{i}\t{size}\t{offset}\t{line}\t{name}\n"
                                              for i, name, size, offset, line in functions), encoding="utf-8")
    print(f"indexed {len(functions)} functions of {disassembly}", file=sys.stderr)
    return functions


def bundle(directory):
    path = directory / "index.android.bundle"
    if not path.is_file():
        sys.exit(f"no {path}")
    with open(path, "rb") as source:
        return mmap.mmap(source.fileno(), 0, access=mmap.ACCESS_READ)


def pick(functions, key):
    """The one function with this id, or else this name."""
    found = [f for f in functions if str(f[0]) == key] or [f for f in functions if f[1] == key]
    if len(found) != 1:
        some = ", ".join(f"#{f[0]} ({f[2]} bytes)" for f in found[:20])
        sys.exit(f"{len(found)} functions are called {key!r}{': ' + some if found else ''}; give the id")
    return found[0]


def pattern(text):
    """A regular expression over bytes for 'aa bb ?? cc'."""
    parts = []
    for token in text.split():
        if token == "??":
            parts.append(b"[\\s\\S]")
        elif re.fullmatch(r"[0-9a-fA-F]{2}", token):
            parts.append(re.escape(bytes([int(token, 16)])))
        else:
            sys.exit(f"'{token}' is neither a hex byte nor ??: write the pattern as '6f ?? ?? 01'")
    if not parts:
        sys.exit("empty pattern")
    return re.compile(b"".join(parts))


def hexadecimal(text, what):
    try:
        return int(text, 16)
    except ValueError:
        sys.exit(f"{what} is a hex number (as the disassembly prints offsets), got '{text}'")


def cmd_find(directory, functions, args):
    data, wanted, hits = bundle(directory), pattern(args.pattern), 0
    if args.function:
        functions = [pick(functions, args.function)]
    for number, name, size, offset, _ in functions:
        body = data[offset:offset + size]
        for found in wanted.finditer(body):
            hits += 1
            if args.all or hits <= SHOWN:
                print(f'#{number} "{name}" ({size} bytes) at 0x{found.start():x}: {found.group().hex(" ")}')
    more = f" (the first {SHOWN} shown; --all lists every one)" if hits > SHOWN and not args.all else ""
    print(f"{hits} hit{'' if hits == 1 else 's'}{more}")


def cmd_dis(directory, functions, args):
    number, name, size, offset, line = pick(functions, args.function)
    low = hexadecimal(args.start, "the start offset") if args.start else 0
    high = hexadecimal(args.end, "the end offset") if args.end else low + 0x80
    print(f'#{number} "{name}": {size} bytes at 0x{offset:x} in the bundle')
    with open(directory / "disassembly.hasm", encoding="utf-8", errors="replace") as source:
        for current, text in enumerate(source, 1):
            if current <= line:
                continue
            if text.startswith("=> [Function #"):
                break
            found = INSTRUCTION.match(text)
            if not found:
                continue
            at = int(found[1], 16)
            if at > high:
                break
            if at >= low:
                print(f"{at:05x}: {found[2].rstrip()}")


def cmd_bytes(directory, functions, args):
    number, name, size, offset, _ = pick(functions, args.function)
    start, length = hexadecimal(args.start, "the offset"), hexadecimal(args.length, "the length")
    if start + length > size:
        sys.exit(f'#{number} "{name}" has {size} (0x{size:x}) bytes')
    print(bundle(directory)[offset + start:offset + start + length].hex(" "))


def cmd_str(directory, functions, args):
    header = directory / "header.txt"
    if not header.is_file():
        sys.exit(f"no {header}")
    index = hits = 0
    with open(header, encoding="utf-8", errors="replace") as source:
        for line in source:
            found = STRING_ENTRY.match(line)
            if not found:
                continue
            kind, value = found[1], found[2].rstrip("\n")
            # hermes-dec prints the string as a Python literal: 'text' or "text".
            plain = value[1:-1] if len(value) >= 2 and value[0] == value[-1] and value[0] in "'\"" else value
            if (plain == args.text) if args.exact else (args.text in plain):
                hits += 1
                print(f"{index}\t{kind}\t{value[:200]}")
            index += 1
    print(f"{hits} of {index} strings", file=sys.stderr)


def cmd_functions(directory, functions, args):
    hits = 0
    for number, name, size, offset, _ in functions:
        if args.text is None or args.text in name:
            hits += 1
            print(f"#{number}\t{size}\t0x{offset:x}\t{name}")
    print(f"{hits} of {len(functions)} functions", file=sys.stderr)


def main():
    parser = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    parser.add_argument("directory", type=Path)
    parser.add_argument("--index", type=Path, required=True, help="where to keep the function table")
    commands = parser.add_subparsers(dest="command", required=True)
    find = commands.add_parser("find")
    find.add_argument("pattern")
    find.add_argument("function", nargs="?")
    find.add_argument("--all", action="store_true")
    find.set_defaults(run=cmd_find)
    dis = commands.add_parser("dis")
    dis.add_argument("function")
    dis.add_argument("start", nargs="?")
    dis.add_argument("end", nargs="?")
    dis.set_defaults(run=cmd_dis)
    raw = commands.add_parser("bytes")
    raw.add_argument("function")
    raw.add_argument("start")
    raw.add_argument("length")
    raw.set_defaults(run=cmd_bytes)
    strings = commands.add_parser("str")
    strings.add_argument("text")
    strings.add_argument("--exact", action="store_true")
    strings.set_defaults(run=cmd_str)
    listing = commands.add_parser("functions")
    listing.add_argument("text", nargs="?")
    listing.set_defaults(run=cmd_functions)
    args = parser.parse_args()
    if not args.directory.is_dir():
        sys.exit(f"no directory {args.directory}")
    functions = [] if args.command == "str" else read_functions(args.directory, args.index)
    args.run(args.directory, functions, args)


if __name__ == "__main__":
    main()

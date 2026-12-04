"""Canonicalize only semantically equivalent DEX instruction encodings.

String-pool growth can widen const-string and goto instructions and change
alignment of switch/array payloads. No executable instruction may be removed;
only an unlabelled, unreachable nop immediately before a data payload is padding.
"""
import re

STRING = re.compile(r"^([ \t]+)const-string/jumbo(?=[ \t]+[vp]\d+,)")
GOTO = re.compile(r"^([ \t]+)goto/(?:16|32)(?=[ \t]+:[\w$]+\s*$)")
TERMINAL = re.compile(r"^(?:return(?:-void|-wide|-object)?|throw|goto(?:/16|/32)?)(?:\s|$)")
PAYLOAD = {".packed-switch": ":pswitch_data_", ".sparse-switch": ":sswitch_data_", ".array-data": ":array_"}
ENDS = {".end packed-switch", ".end sparse-switch", ".end array-data"}


def canonical_method(raw):
    # Ignore whitespace-only separators but retain every debug directive, label,
    # annotation, operand and literal. Do not substitute label-like string text.
    lines = [line for line in raw.splitlines() if line.strip()]
    result = []
    for i, line in enumerate(lines):
        if line.strip() == "nop" and 0 < i < len(lines)-2:
            before = lines[i-1].strip()
            label = lines[i+1].strip()
            directive = lines[i+2].strip().split(None,1)[0]
            # A preceding label/debug directive disqualifies the nop. No jump
            # or exception handler can target a removed instruction. The prior
            # instruction must not fall through (or must be a data payload).
            prefix = PAYLOAD.get(directive)
            if prefix and re.fullmatch(re.escape(prefix)+r"[0-9a-fA-F]+",label) and (before in ENDS or TERMINAL.match(before)):
                continue
        result.append(GOTO.sub(r"\1goto", STRING.sub(r"\1const-string",line)))
    return "\n".join(result)

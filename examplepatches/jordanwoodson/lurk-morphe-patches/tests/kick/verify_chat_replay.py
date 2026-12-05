#!/usr/bin/env python3
"""Check the Fix chat replay edits and execute Kick's actual useChatReplayData with them.

Requires hermes-dec. Usage:
    python tests/kick/verify_chat_replay.py stock.bundle patched.apk
    python tests/kick/verify_chat_replay.py stock.bundle patched.bundle manifest.json

A recorded stream's chat comes from useChatReplayData. Every render it reads the player's position (whole
milliseconds), works out the five-second window the position is in and asks React Query for that window's messages,
with the window's start in the query key. Kick enables the query only while the position is an exact multiple of the
window, which a position that moves in the player's own steps almost never is, so the replay stays as it was when
the video opened. Then it takes the last 50 cached messages and drops the ones after the position, in that order, so
after seeking back, with 50 later messages cached, nothing is left.

The patch makes two edits in that function: the position test becomes true (the other conditions of `enabled` stay),
and the tail filters before it slices. This runs the stock and the patched function on a limited interpreter with a
mocked React (useQuery, useMemo, the player store, the query cache) and checks what each asks for and returns. The
interpreter rejects unknown instructions. It does not replace device tests: React Query's own caching, which turns
one query key per window into one request per window, isn't executed here.
"""
import argparse
from functools import cmp_to_key
from io import BytesIO
import json
from pathlib import Path
import runpy
from zipfile import is_zipfile, ZipFile

from hermes_dec.parsers.hbc_bytecode_parser import parse_hbc_bytecode
from hermes_dec.parsers.hbc_file_parser import HBCReader
from hermes_dec.parsers.serialized_literal_parser import unpack_slp_array

KEY = "fix_chat_replay"
WINDOW = 5000
UNDEFINED = object()
START = 1_700_000_000_000  # The stream's start, as milliseconds since the epoch.
# The start dates Kick takes for "no start", with their times.
EMPTY_DATES = {"0001-01-01T00:00:00Z": -62_135_596_800_000, "1970-01-01T00:00:00.000Z": 0}


class Closure:
    def __init__(self, function, environment):
        self.function, self.environment = function, environment


class Queries(list):
    """What queryClient.getQueriesData returns: here already the cached messages, which flatMap hands on."""


def verify(stock, embedded, manifest):
    structural = runpy.run_path(str(Path(__file__).with_name("test_hermes.py")))
    structural["verify"](stock, embedded, manifest)
    reader = HBCReader()
    reader.read_whole_file(BytesIO(stock))
    hooks = [index for index, h in enumerate(reader.function_headers)
             if reader.strings[h.functionName] == "useChatReplayData"]
    assert len(hooks) == 1, "expected one useChatReplayData"
    hook = reader.function_headers[hooks[0]]

    edits = [edit for edit in manifest["edits"] if edit["key"] == KEY]
    assert len(edits) == 2, "Fix chat replay must make exactly two edits"
    assert all(edit["default"] is True for edit in edits), "Fix chat replay must start on"
    for edit in edits:
        assert hook.offset <= edit["offset"] and \
            edit["offset"] + len(edit["original"]) // 2 <= hook.offset + hook.bytecodeSizeInBytes, \
            "an edit is outside useChatReplayData"
    selected = bytearray(stock)
    for edit in edits:
        after = bytes.fromhex(edit["replacement"])
        selected[edit["offset"]:edit["offset"] + len(after)] = after
    selected = bytes(selected)
    # With the switch on the embedded bundle holds the edits; off, the loader writes the originals back.
    assert all(embedded[e["offset"]:e["offset"] + len(e["original"]) // 2] == bytes.fromhex(e["replacement"])
               for e in edits), "the embedded bundle doesn't hold the edits"

    stock_code = {i.original_pos: i for i in structural["decoded"](reader, hook, stock)}
    patched_code = {i.original_pos: i for i in structural["decoded"](reader, hook, selected)}
    first, tail = sorted(edits, key=lambda edit: edit["offset"])
    position = first["offset"] - hook.offset
    assert stock_code[position].inst.name == "StrictEq" and len(first["original"]) == 8, \
        "the first edit isn't the position's comparison"
    assert [i.inst.name for offset, i in sorted(patched_code.items()) if position <= offset < position + 4] == \
        ["LoadConstZero", "LoadConstTrue"], "the position's comparison didn't become a constant"
    assert tail["offset"] - hook.offset + len(tail["original"]) // 2 == hook.bytecodeSizeInBytes, \
        "the second edit isn't the end of the function"

    def name(index):
        return reader.strings[index]

    def code_of(function, data):
        reader.file_buffer = BytesIO(data)
        return {i.original_pos: i for i in parse_hbc_bytecode(reader.function_headers[function], reader)}

    def truthy(value):
        return value not in (UNDEFINED, None, False, 0, "")

    def literal(value):
        if value == "undefined":
            return UNDEFINED
        if value in ("null", "true", "false"):
            return {"null": None, "true": True, "false": False}[value]
        try:
            return int(value)
        except ValueError:
            return value.strip("'\"")

    def run(data, progress, started_at, cached):
        """One render: what useQuery was given, the calls made on the message list, the effects and the result."""
        seen = {"queries": [], "calls": [], "effects": 0}

        def call(function, this, *arguments):
            if isinstance(function, Closure):
                return execute(function.function, function.environment, this, arguments)
            assert callable(function), "called a non-function"
            return function(this, *arguments)

        def date(value):
            """The mocked Date: times are "T<milliseconds>" strings, numbers, or one of Kick's two empty dates."""
            ms = value if isinstance(value, int) else EMPTY_DATES[value] if value in EMPTY_DATES else int(value[1:])
            return {"getTime": lambda this: ms, "toISOString": lambda this: f"T{ms}"}

        start = date(started_at)["getTime"](None)

        def method(target, key):
            """The array methods the hook uses, on Python lists."""
            if key == "flatMap":
                assert isinstance(target, Queries), "flatMap isn't called on the cached queries"
                return lambda this, function: record(key, [
                    dict(message, adjustedTimestamp=max(0, int(message["created_at"][1:]) - start))
                    for message in this])
            if key == "sort":
                return lambda this, function: record(key, sorted(this, key=cmp_to_key(
                    lambda a, b: call(function, UNDEFINED, a, b))))
            if key == "slice":
                return lambda this, begin: record(key, this[begin:])
            if key == "filter":
                return lambda this, function: record(key, [m for m in this if truthy(call(function, UNDEFINED, m))])
            raise AssertionError(f"Unsupported array method: {key}")

        def record(key, result):
            seen["calls"].append(key)
            return result

        def use_query(this, options):
            seen["queries"].append(options)
            return {}

        def use_effect(this, effect):
            assert isinstance(effect, Closure), "useEffect didn't get a function"
            seen["effects"] += 1

        math = {"max": lambda this, *values: max(values), "round": lambda this, value: round(value)}
        global_object = {"Math": math, "Date": date}
        store = {"activePlayerChatReplayProgressMs": progress}
        client = {"getQueriesData": lambda this, options: Queries(cached)}
        # The module's environment, by the slots the hook reads.
        module = {1: {"useQueryClient": lambda this: client, "useQuery": use_query},
                  2: {"useMemo": lambda this, make, deps: call(make, UNDEFINED), "useEffect": use_effect},
                  3: {"useMainPlayersStore": lambda this, selector: call(selector, UNDEFINED, store)},
                  4: {"asISOStringWithoutMs": lambda this, value: value},
                  5: WINDOW, 6: lambda this, *values: UNDEFINED}

        def execute(function, parent, this, arguments):
            header = reader.function_headers[function]
            code = code_of(function, data)
            frame = header.frameSize
            r, pc, environment = {}, 0, None

            def outgoing(count):
                # Outgoing arguments sit at the top of the frame: `this`, then each argument one register lower.
                return [r[frame - 8 - index] for index in range(count)]

            for _ in range(2000):
                i = code[pc]
                op = i.inst.name
                a = [getattr(i, f"arg{j}") for j in range(1, len(i.inst.operands) + 1)]
                pc = i.next_pos
                if op == "GetParentEnvironment":
                    target = parent
                    for _ in range(a[1]):
                        target = target["parent"]
                    r[a[0]] = target
                elif op == "CreateFunctionEnvironment":
                    environment = r[a[0]] = {"parent": parent, "slots": {}}
                elif op in ("StoreToEnvironment", "StoreNPToEnvironment"):
                    r[a[0]]["slots"][a[1]] = r[a[2]]
                elif op == "LoadFromEnvironment":
                    r[a[0]] = r[a[1]]["slots"][a[2]]
                elif op == "LoadParam":
                    r[a[0]] = arguments[a[1] - 1] if a[1] <= len(arguments) else UNDEFINED
                elif op == "LoadConstUndefined":
                    r[a[0]] = UNDEFINED
                elif op == "LoadConstNull":
                    r[a[0]] = None
                elif op == "LoadConstZero":
                    r[a[0]] = 0
                elif op == "LoadConstTrue":
                    r[a[0]] = True
                elif op == "LoadConstInt":
                    r[a[0]] = a[1]
                elif op in ("LoadConstString", "LoadConstStringLongIndex"):
                    r[a[0]] = name(a[1])
                elif op == "GetGlobalObject":
                    r[a[0]] = global_object
                elif op in ("GetById", "GetByIdShort", "TryGetById"):
                    target, key = r[a[1]], name(a[3])
                    r[a[0]] = method(target, key) if isinstance(target, list) else target.get(key, UNDEFINED)
                elif op == "Mov":
                    r[a[0]] = r[a[1]]
                elif op == "CreateClosure":
                    r[a[0]] = Closure(a[2], r[a[1]] if r[a[1]] is not UNDEFINED else None)
                elif op == "Call1":
                    r[a[0]] = call(r[a[1]], r[a[2]])
                elif op == "Call2":
                    r[a[0]] = call(r[a[1]], r[a[2]], r[a[3]])
                elif op == "Call3":
                    r[a[0]] = call(r[a[1]], r[a[2]], r[a[3]], r[a[4]])
                elif op == "CreateThisForNew":
                    r[a[0]] = {}
                elif op == "Construct":
                    r[a[0]] = r[a[1]](*outgoing(a[2])[1:])
                elif op == "SelectObject":
                    r[a[0]] = r[a[2]] if isinstance(r[a[2]], dict) else r[a[1]]
                elif op == "NewArray":
                    r[a[0]] = []
                elif op in ("NewArrayWithBuffer", "NewArrayWithBufferLong"):
                    values = unpack_slp_array(reader.literal_values[a[3]:], a[2], 99).to_strings(reader.strings)
                    r[a[0]] = [literal(value) for value in values]
                elif op == "DefineOwnInDenseArray":
                    assert len(r[a[0]]) == a[2], "an array isn't filled in order"
                    r[a[0]].append(r[a[1]])
                elif op in ("NewObjectWithBuffer", "NewObjectWithBufferLong"):
                    keys = reader.object_shape_keys[a[1]]
                    values = unpack_slp_array(reader.literal_values[a[2]:], len(keys), 99).to_strings(reader.strings)
                    r[a[0]] = {literal(k): literal(v) for k, v in zip(keys, values)}
                elif op == "PutOwnBySlotIdx":
                    r[a[0]][list(r[a[0]])[a[2]]] = r[a[1]]
                elif op == "Add":
                    r[a[0]] = r[a[1]] + r[a[2]]
                elif op == "Sub":
                    r[a[0]] = r[a[1]] - r[a[2]]
                elif op == "Mod":
                    r[a[0]] = r[a[1]] % r[a[2]]
                elif op == "Not":
                    r[a[0]] = not truthy(r[a[1]])
                elif op == "StrictEq":
                    r[a[0]] = type(r[a[1]]) is type(r[a[2]]) and r[a[1]] == r[a[2]]
                elif op == "StrictNeq":
                    r[a[0]] = not (type(r[a[1]]) is type(r[a[2]]) and r[a[1]] == r[a[2]])
                elif op == "LessEq":
                    r[a[0]] = r[a[1]] <= r[a[2]]
                elif op in ("JNotEqual", "JEqual"):
                    # Only ever against null here: `== null` holds for null and undefined.
                    nullish = [value in (None, UNDEFINED) for value in (r[a[1]], r[a[2]])]
                    equal = all(nullish) if any(nullish) else r[a[1]] == r[a[2]]
                    if equal == (op == "JEqual"):
                        pc = i.original_pos + a[0]
                elif op in ("JmpTrue", "JmpFalse"):
                    if truthy(r[a[1]]) == (op == "JmpTrue"):
                        pc = i.original_pos + a[0]
                elif op == "JmpTypeOfIs":
                    assert a[2] == 128, "an unknown typeof test"
                    if callable(r[a[1]]) or isinstance(r[a[1]], Closure):
                        pc = i.original_pos + a[0]
                elif op == "Ret":
                    return r[a[0]]
                else:
                    raise AssertionError(f"Unsupported executed instruction: {op}")
            raise AssertionError("Unexpected bytecode loop")

        result = execute(hooks[0], {"parent": None, "slots": module}, UNDEFINED,
                         ({"channelId": 42, "startedAt": started_at, "listRef": {"current": None}},))
        assert len(seen["queries"]) == 1 and seen["effects"] == 1, "a render must make one query and one effect"
        return seen["queries"][0], seen["calls"], result

    def message(offset):
        return {"id": offset, "created_at": f"T{START + offset}"}

    started = f"T{START}"
    # The position moves in the player's own steps: none of these but the first is a multiple of the window.
    positions = [0] + [step * 1000 + 37 * (step % 7) + 1 for step in range(1, 61)]
    for label, data, fires in (("stock", stock, lambda progress: progress % WINDOW == 0), ("patched", selected,
                                                                                            lambda progress: True)):
        keys = set()
        for progress in positions:
            query, _, _ = run(data, progress, started, [])
            now = START + progress
            window = max(START, now - now % WINDOW)
            assert query["queryKey"] == ["ChatHistory", "getMessagesByChannelV2", 42, START, f"T{window}"], \
                f"{label}: the query key isn't the position's window"
            assert query["gcTime"] == 300000 and isinstance(query["queryFn"], Closure), f"{label}: the query changed"
            assert query["enabled"] is fires(progress), f"{label}: enabled is {query['enabled']} at {progress} ms"
            if query["enabled"]:
                keys.add(query["queryKey"][4])
        expected = {f"T{START + first_ms}" for first_ms in range(0, 65000, WINDOW)} if label == "patched" \
            else {f"T{START}"}
        assert keys == expected, f"{label}: asked for {sorted(keys)}"
        # The other conditions of `enabled` are Kick's in both: one of its two empty start dates asks nothing, at a
        # position where stock would ask too.
        for empty in EMPTY_DATES:
            assert run(data, WINDOW, empty, [])[0]["enabled"] is False, f"{label}: enabled for a stream from {empty}"
        assert run(data, WINDOW, started, [])[0]["enabled"] is True, f"{label}: not enabled at a window's start"

    def replay(data, progress, cached):
        _, calls, result = run(data, progress, started, cached)
        return calls, [m["id"] for m in result]

    # 120 messages cached, one a second, in no order; the position is 30 s in.
    cached = [message(offset * 1000) for offset in list(range(60, 120)) + list(range(0, 60))]
    calls, shown = replay(stock, 30_000, cached)
    assert calls == ["flatMap", "sort", "slice", "filter"] and shown == [], \
        "stock no longer loses the replay with 50 later messages cached"
    calls, shown = replay(selected, 30_000, cached)
    assert calls == ["flatMap", "sort", "filter", "slice"], f"the patched order is {calls}"
    assert shown == [offset * 1000 for offset in range(0, 31)], "the patched replay isn't every message up to now"
    # At the end, the last 50, as Kick shows them; with fewer than 50 cached both agree.
    assert replay(selected, 119_000, cached)[1] == replay(stock, 119_000, cached)[1] == \
        [offset * 1000 for offset in range(70, 120)], "the last 50 differ at the end"
    few = [message(offset * 1000) for offset in (9, 3, 6, 12)]
    assert replay(selected, 7_000, few)[1] == replay(stock, 7_000, few)[1] == [3000, 6000], "a short replay differs"
    assert replay(selected, 0, [])[1] == [], "an empty cache isn't an empty replay"
    print("PASS: two edits in useChatReplayData; the window's query is enabled at any position (stock: only at a "
          "multiple of 5 s), one query key per 5 s window, Kick's other conditions kept; the replay is the last 50 "
          "messages up to the position after seeking back (stock: none)")


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("stock", type=Path)
    parser.add_argument("patched", type=Path)
    parser.add_argument("manifest", nargs="?", type=Path)
    args = parser.parse_args()
    if is_zipfile(args.patched):
        with ZipFile(args.patched) as apk:
            embedded = apk.read("assets/index.android.bundle")
            manifest = json.loads(apk.read("assets/lurk-hermes.json"))
    else:
        if args.manifest is None:
            parser.error("manifest is required for a raw bytecode file")
        embedded = args.patched.read_bytes()
        manifest = json.loads(args.manifest.read_text())
    verify(args.stock.read_bytes(), embedded, manifest)

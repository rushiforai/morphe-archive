#!/usr/bin/env python3
"""Execute the Interface patches' emitted Hermes edits, switch off and on.

Usage (hermes-dec Python): verify_interface.py stock.bundle patched.apk
Or: verify_interface.py stock.bundle patched.bundle manifest.json

For each edit in the APK's manifest the switch's bytes are applied to the stock bundle and the edited code runs
in a small interpreter with boundary doubles (the translation function, environments, memo caches); unknown
instructions fail the run. Covered, when the APK has them:
- Hide Clips: the Browse and channel tab lists lose their Clips entry with no hole, Chat moves up; the category
  header's screen list keeps Live only; the register the edits overwrite holds undefined there in stock code; the
  PopularClipsRow element becomes null.
- Hide subscription upsells: ChannelSubButton's unsubscribed path returns null, its subscribed path still jumps to
  the subscribed icon; the gift and leaderboard prompts return null at entry.
- Hide KICKs tipping, Hide Home sections, Block update prompts: each component returns null at entry when on, and
  runs its own first instruction when off.
- Black theme: the Colors.surface.default object literal, built by the actual instruction from the edited value
  buffer, for each choice.
- Hide mature content warning: the preferences selector state => state.isOver18 returns true when on, the stored
  value when off.
- Hide chat highlights' Hide leaderboard: LeaderboardRow, run with its store, queries and jsx as doubles, returns null
  at entry and calls none of its hooks when on; when off Kick's own code draws the row for a channel with gifts, and
  nothing when Kick's own Show leaderboard preference is off, gifts are off or the channel is still loading.
- Hide chat highlights' other switches: the pinned message, polls, predictions, goal, pinned KICKs, celebration and
  banner components return null at entry when on; the card for a new sub, a gift or a host is scheduled when off and
  never when on.
- Disable autoplay: the preferences slice, run whole, starts with showStreamPreviews false when on, and every other
  default and each of its functions as in stock.
- Skip VOD ad sessions: the session request's generator step ends with an empty answer and asks Kick for nothing when
  on; when off it sends Kick's own request.
- No automatic feed refresh: the app-state handler, run over short and long absences, reloads every query after more
  than five minutes away when off, and never when on; what it remembers stays the same.
- Lurk in account menu: AccountScreen's developer settings row, run from its role check for an account without
  staff roles, is drawn when on as an AccountMenuItem labelled "Lurk" whose href is Lurk's link, one expo-router
  hands to Linking.openURL; when off nothing is drawn, as in stock.
This doesn't run React Native; the device and the on-screen result are checked separately (docs/kick.md).
"""
import argparse
import ast
from io import BytesIO
import json
from pathlib import Path
import re
import struct
import sys
from zipfile import is_zipfile, ZipFile

from hermes_dec.parsers.hbc_bytecode_parser import parse_hbc_bytecode
from hermes_dec.parsers.hbc_file_parser import HBCReader
from hermes_dec.parsers.serialized_literal_parser import unpack_slp_array

sys.path.insert(0, str(Path(__file__).resolve().parent))  # Also under python -I.
from test_hermes import footer, selected_bytes, verify as structural  # noqa: E402

UNDEFINED = object()
HOLE = object()
# What the executed code reads of the global object: template strings call HermesInternal.concat.
GLOBAL = {"HermesInternal": {"concat": lambda this, *parts: this + "".join(parts)}}


class Returned(Exception):
    def __init__(self, value):
        super().__init__("returned")
        self.value = value


class Bundle:
    def __init__(self, stock, embedded, manifest):
        self.stock, self.embedded, self.manifest = stock, embedded, manifest
        self.reader = HBCReader()
        self.reader.read_whole_file(BytesIO(stock))
        self.strings = self.reader.strings
        self.literal_start = stock.find(bytes(self.reader.literal_values))
        assert self.literal_start > 0, "literal value buffer not found"

    def keys(self):
        return {edit["key"] for edit in self.manifest["edits"]}

    def state(self, values):
        """The bundle with each edit's bytes for its setting's value ("true"/"false" or a choice number); else off."""
        data = bytearray(self.stock)
        for edit in self.manifest["edits"]:
            value = values.get(edit["key"], "-7" if "values" in edit else "false")
            chosen = selected_bytes(edit, value)
            data[edit["offset"]:edit["offset"] + len(chosen)] = chosen
        return footer(data)

    def named(self, name):
        found = [h for h in self.reader.function_headers if self.strings[h.functionName] == name]
        assert len(found) == 1, f"expected one function named {name}"
        return found[0]

    def closure_loading(self, parent, *texts):
        """The one function [parent] creates as a closure (CreateClosure) that loads every string in [texts]."""
        header = self.named(parent)
        ids = sorted({i.arg3 for i in self.code(header, self.stock).values() if i.inst.name == "CreateClosure"})
        wanted = {self.strings.index(text) for text in texts}
        found = [self.reader.function_headers[f] for f in ids if wanted <= {
            i.arg2 for i in self.code(self.reader.function_headers[f], self.stock).values()
            if i.inst.name == "LoadConstString"}]
        assert len(found) == 1, f"expected one closure of {parent} loading {texts}, found {len(found)}"
        return found[0]

    def loading(self, *texts):
        """The one function that loads every string in [texts] (LoadConstString), for anonymous functions."""
        ids = [self.strings.index(text) for text in texts]
        patterns = [bytes([0x90]) + b"\x00" + struct.pack("<H", i) for i in ids]
        found = []
        for header in self.reader.function_headers:
            body = self.stock[header.offset:header.offset + header.bytecodeSizeInBytes]
            if not all(self._has_load(body, pattern) for pattern in patterns):
                continue
            loaded = {i.arg2 for i in self.code(header, self.stock).values() if i.inst.name == "LoadConstString"}
            if set(ids) <= loaded:
                found.append(header)
        unique = {h.offset: h for h in found}
        assert len(unique) == 1, f"expected one function loading {texts}, found {len(unique)}"
        return next(iter(unique.values()))

    @staticmethod
    def _has_load(body, pattern):
        # LoadConstString rX, id: any destination register.
        start = 0
        while True:
            at = body.find(pattern[:1], start)
            if at < 0 or at + 4 > len(body):
                return False
            if body[at + 2:at + 4] == pattern[2:]:
                return True
            start = at + 1

    def code(self, header, data):
        self.reader.file_buffer = BytesIO(data)
        return {i.original_pos: i for i in parse_hbc_bytecode(header, self.reader)}

    def closure(self, header, data, environment):
        """A function value for CreateClosure: called as (this, *arguments), it runs [header] and returns its result."""
        def call(this, *arguments):
            return returns(self, header, data, environments=(environment,), params=arguments)
        call.function = self.strings[header.functionName]
        return call

    def literal(self, value):
        if value == "undefined":
            return UNDEFINED
        if value in ("null", "true", "false"):
            return {"null": None, "true": True, "false": False}[value]
        return ast.literal_eval(value)

    def run(self, header, data, registers=None, environments=(), start=0, stop=(), params=()):
        """Executes from [start] until Ret (raises Returned) or until the next instruction is in [stop] (returns its
        offset and the registers)."""
        code = self.code(header, data)
        r = dict(registers or {})
        pc = start
        for _ in range(500):
            if pc in stop:
                return pc, r
            i = code[pc]
            op = i.inst.name
            a = [getattr(i, f"arg{j}") for j in range(1, len(i.inst.operands) + 1)]
            pc = i.next_pos
            if op == "GetParentEnvironment":
                r[a[0]] = environments[a[1]]
            elif op == "LoadParam":
                r[a[0]] = params[a[1] - 1]
            elif op == "LoadFromEnvironment":
                r[a[0]] = r[a[1]][a[2]]
            elif op == "CreateFunctionEnvironment":
                r[a[0]] = [UNDEFINED] * a[1]
            elif op in ("StoreToEnvironment", "StoreNPToEnvironment"):
                r[a[0]][a[1]] = r[a[2]]
            elif op == "LoadConstUInt8":
                r[a[0]] = a[1]
            elif op == "LoadConstUndefined":
                r[a[0]] = UNDEFINED
            elif op == "LoadConstNull":
                r[a[0]] = None
            elif op in ("LoadConstTrue", "LoadConstFalse"):
                r[a[0]] = op == "LoadConstTrue"
            elif op in ("LoadConstString", "LoadConstStringLongIndex"):
                r[a[0]] = self.strings[a[1]]
            elif op in ("Call1", "Call2", "Call3"):
                r[a[0]] = r[a[1]](*[r[x] for x in a[2:]])  # this, then the arguments
            elif op == "GetGlobalObject":
                r[a[0]] = GLOBAL
            elif op in ("GetById", "GetByIdShort", "TryGetById"):
                r[a[0]] = r[a[1]].get(self.strings[a[3]], UNDEFINED)
            elif op == "GetByIndex":
                r[a[0]] = r[a[1]][a[2]]
            elif op in ("NewObjectWithBuffer", "NewObjectWithBufferLong"):
                keys = self.reader.object_shape_keys[a[1]]
                values = data[self.literal_start + a[2]:self.literal_start + len(self.reader.literal_values)]
                parsed = unpack_slp_array(values, len(keys), 99).to_strings(self.strings)
                r[a[0]] = {self.literal(k): self.literal(v) for k, v in zip(keys, parsed)}
            elif op == "PutOwnBySlotIdx":
                r[a[0]][list(r[a[0]])[a[2]]] = r[a[1]]
            elif op == "NewObject":
                r[a[0]] = {}
            elif op == "NewArray":
                r[a[0]] = [HOLE] * a[1]
            elif op == "DefineOwnInDenseArray":
                array = r[a[0]]
                array.extend([HOLE] * (a[2] + 1 - len(array)))
                array[a[2]] = r[a[1]]
            elif op == "Mov":
                r[a[0]] = r[a[1]]
            elif op == "CreateClosure":
                r[a[0]] = self.closure(self.reader.function_headers[a[2]], data, r[a[1]])
            elif op in ("JStrictEqual", "JStrictEqualLong"):
                if r[a[1]] == r[a[2]]:
                    pc = i.original_pos + a[0]
            elif op == "JStrictNotEqual":
                if r[a[1]] != r[a[2]]:
                    pc = i.original_pos + a[0]
            elif op == "JNotGreater":
                if not r[a[1]] > r[a[2]]:
                    pc = i.original_pos + a[0]
            elif op == "Eq":
                empty = [r[x] is None or r[x] is UNDEFINED for x in a[1:]]
                r[a[0]] = all(empty) or not any(empty) and r[a[1]] == r[a[2]]
            elif op == "Sub":
                r[a[0]] = r[a[1]] - r[a[2]]
            elif op == "CreateRegExp":
                r[a[0]] = re.compile(self.strings[a[1]])
            elif op == "PutByIdStrict":
                r[a[0]][self.strings[a[3]]] = r[a[1]]
            elif op in ("JmpTrue", "JmpTrueLong", "JmpFalse", "JmpFalseLong"):
                truth = r[a[1]] is not UNDEFINED and bool(r[a[1]])
                if truth == op.startswith("JmpTrue"):
                    pc = i.original_pos + a[0]
            elif op == "Ret":
                raise Returned(r[a[0]])
            else:
                raise AssertionError(f"Unsupported executed instruction {op} at {i.original_pos:#x}")
        raise AssertionError("Unexpected bytecode loop")


def check(condition, what):
    if not condition:
        raise AssertionError(what)
    print(f"ok  {what}")


def returns(bundle, header, data, **kwargs):
    try:
        outcome = bundle.run(header, data, **kwargs)
    except Returned as returned:
        return returned.value
    raise AssertionError(f"{bundle.strings[header.functionName] or 'function'} didn't return: {outcome[0]:#x}")


def entry_returns_null(bundle, key, names):
    """Each component returns null as its first instruction with [key] on, and runs its own first one with it off."""
    on, off = bundle.state({key: "true"}), bundle.state({key: "false"})
    for name in names:
        header = bundle.named(name)
        check(returns(bundle, header, on) is None, f"{key}: {name} returns null at entry when on")
        first = bundle.code(header, off)[0]
        check(first.inst.name in ("GetParentEnvironment", "CreateFunctionEnvironment", "CreateTopLevelEnvironment",
                                  "LoadParam", "LoadThisNS"),
              f"{key}: {name} starts its own code when off ({first.inst.name})")


def back_button(bundle):
    key = "fix_back_button"
    edits = [e for e in bundle.manifest["edits"] if e["key"] == key]
    check(len(edits) == 1 and edits[0]["default"] is True, "one Home back edit, enabled by default")
    pos = edits[0]["offset"]
    handler, = [h for h in bundle.reader.function_headers if bundle.strings[h.functionName] == "onBackPress"
                and h.offset <= pos < h.offset + h.bytecodeSizeInBytes]
    for value in ("true", "false"):
        data = bundle.state({key: value})
        for route, expected in [(("(screens)", "(home)", "(index)"), value == "false"),
                                (("(bs)", "active-chatters"), False), (("(screens)", "profile"), True)]:
            actual = returns(bundle, handler, data, environments=([route],))
            check(actual is expected, f"Back on {route} with {key}={value} consumed={expected}")


def channel_links(bundle):
    key = "fix_channel_links"
    edits = [e for e in bundle.manifest["edits"] if e["key"] == key]
    check(len(edits) == 1 and edits[0]["default"] is True, "one channel link edit, enabled by default")
    pos = edits[0]["offset"]
    matcher, = [h for h in bundle.reader.function_headers if h.offset <= pos < h.offset + h.bytecodeSizeInBytes]
    operands = {}
    for value in ("true", "false"):
        code = bundle.code(matcher, bundle.state({key: value}))
        # The first expression cuts the path down to its first part; the second tests the name.
        rule = [i for i in code.values() if i.inst.name == "CreateRegExp"][-1]
        operands[value] = rule.arg2, rule.arg3, rule.arg4
        name = re.compile(bundle.strings[rule.arg2])
        for path, stock in [("absi", True), ("name2222", False), ("aaaaa", False), ("some-name_1", True)]:
            check(bool(name.search(path)) is (stock or value == "true"), f"{path} with {key}={value}")
        for path in ("absi/videos", "video/0123", "file.html", "a b"):
            check(not name.search(path), f"{path} is no channel with {key}={value}")
    # The pattern is only its source: the compiled one is another operand and has to belong to it.
    elsewhere = struct.pack("<III", *operands["true"])
    check(operands["true"] != operands["false"] and bundle.stock.count(elsewhere) >= 1,
          "the wider rule is one that Kick compiled")


def hide_clips(bundle):
    on, off = bundle.state({"hide_clips": "true"}), bundle.state({"hide_clips": "false"})
    translate = lambda this, key: key  # noqa: E731  The t() the producers call: the message key is enough.
    lists = [
        ("Browse", bundle.loading("categories.title.message", "browse.tabs.livechannels.title.message",
                                  "clips.title.message"), 0, ["categories", "livestreams", "clips"]),
        ("channel", bundle.loading("channel.tabs.home.message", "channel.tabs.clips.message", "channel.tabs.chat.message"),
         2, ["home", "about", "videos", "clips", "chat"]),
        # The category header's list (Live, Clips), a producer BrowseCategoriesHeader creates.
        ("category", bundle.closure_loading("BrowseCategoriesHeader", "browse.tabs.livechannels.title.message",
                                            "clips.title.message"), 0, ["livestreams", "clips"]),
    ]
    for what, header, slot, names in lists:
        environment = [{slot: translate}]
        stock = returns(bundle, header, off, environments=environment)
        check([tab["name"] for tab in stock] == names, f"Hide Clips off: the {what} tab list is stock")
        hidden = returns(bundle, header, on, environments=environment)
        check([tab["name"] for tab in hidden] == [n for n in names if n != "clips"] and HOLE not in hidden,
              f"Hide Clips on: the {what} tab list drops Clips with no hole")
        # The edits write undefined over r0; in stock code r0 is undefined wherever the edits run.
        code = bundle.code(header, off)
        for offset, instruction in code.items():
            if instruction.inst.name == "DefineOwnInDenseArray" and offset > 0:
                _, registers = bundle.run(header, off, environments=environment, stop={offset})
                check(registers.get(0, UNDEFINED) is UNDEFINED, f"{what} list: r0 is undefined at {offset:#x}")

    # ChannelHomeContent: jsx(PopularClipsRow, {channelSlug}) becomes null in the call's result register.
    edits = [e for e in bundle.manifest["edits"] if e["key"] == "hide_clips"]
    homes = [h for h in bundle.reader.function_headers if bundle.strings[h.functionName] == "ChannelHomeContent"
             and any(h.offset <= e["offset"] < h.offset + h.bytecodeSizeInBytes for e in edits)]
    check(len(homes) == 1, "one ChannelHomeContent carries the PopularClipsRow edit")
    home = homes[0]
    edit = next(e for e in edits if home.offset <= e["offset"] < home.offset + home.bytecodeSizeInBytes)
    start = edit["offset"] - home.offset
    call = bundle.code(home, off)[start]
    check(call.inst.name == "Call3", "the edit replaces the PopularClipsRow jsx call")
    seeded = {call.arg2: lambda *args: "element", call.arg3: UNDEFINED, call.arg4: "row", call.arg5: {}}
    _, registers = bundle.run(home, off, registers=seeded, start=start, stop={call.next_pos})
    check(registers[call.arg1] == "element", "Hide Clips off: the PopularClipsRow element is made")
    _, registers = bundle.run(home, on, registers=seeded, start=start, stop={call.next_pos})
    check(registers[call.arg1] is None, "Hide Clips on: the PopularClipsRow element is null")


class Anything(dict):
    """A closure environment whose every slot and property is another one: enough for the loads a run passes."""
    def __missing__(self, key):
        return Anything()


def hide_upsells(bundle):
    key = "hide_subscription_upsells"
    on, off = bundle.state({key: "true"}), bundle.state({key: "false"})
    header = bundle.named("ChannelSubButton")
    edit = next(e for e in bundle.manifest["edits"] if e["key"] == key and
                header.offset <= e["offset"] < header.offset + header.bytecodeSizeInBytes)
    index = edit["offset"] - header.offset
    code = bundle.code(header, off)
    positions = sorted(code)
    jump = code[positions[positions.index(index) - 1]]
    reads = [i for i in code.values() if i.inst.name in ("GetById", "GetByIdShort") and
             bundle.strings[i.arg4] == "subscription"]
    check(len(reads) == 1 and jump.inst.name in ("JmpTrue", "JmpTrueLong") and jump.arg2 == reads[0].arg1 and
          reads[0].original_pos < jump.original_pos and jump.arg1 > 0,
          "ChannelSubButton: the edit follows the forward branch on its subscription read")
    read = reads[0]
    subscribed_at = jump.original_pos + jump.arg1
    after = code[index].next_pos
    environments = {i.arg2: Anything() for i in code.values() if i.inst.name == "LoadFromEnvironment"}
    for subscribed in (True, False):
        seeded = {**environments, read.arg2: {"subscription": {"id": 1} if subscribed else None}}
        for data, state in ((off, "off"), (on, "on")):
            try:
                pc, _ = bundle.run(header, data, registers=seeded, start=read.original_pos, stop={subscribed_at, after})
                outcome = "subscribed icon" if pc == subscribed_at else "Subscribe button"
            except Returned as returned:
                outcome = "null" if returned.value is None else repr(returned.value)
            expected = "subscribed icon" if subscribed else ("null" if state == "on" else "Subscribe button")
            check(outcome == expected, f"Hide subscription upsells {state}, "
                  f"{'subscribed' if subscribed else 'not subscribed'}: {expected}")
    entry_returns_null(bundle, key, ["ChannelGiftSubButton", "LeaderboardSubsFooter"])


def amoled(bundle):
    edits = [e for e in bundle.manifest["edits"] if e["key"] == "amoled_black"]
    # The object literal (keys highest, base, lowest, ...) whose values start right before the edited string IDs.
    first = min(e["offset"] for e in edits) - bundle.literal_start
    found = []
    shapes = [n for n, keys in enumerate(bundle.reader.object_shape_keys) if list(keys[:3]) == ["'highest'", "'base'", "'lowest'"]]
    check(shapes, "Colors.surface shapes exist")
    for header in bundle.reader.function_headers:
        body = bundle.stock[header.offset:header.offset + header.bytecodeSizeInBytes]
        if not body:
            continue
        for shape in shapes:
            for opcode, encoded in ((0x01, struct.pack("<H", shape)), (0x02, struct.pack("<I", shape))):
                at = body.find(bytes([opcode]))
                while at >= 0:
                    if body[at + 2:at + 2 + len(encoded)] == encoded:
                        start = struct.unpack_from("<H" if opcode == 1 else "<I", body, at + 2 + len(encoded))[0]
                        if start <= first < start + 16:
                            found.append((header, at))
                    at = body.find(bytes([opcode]), at + 1)
    unique = {(h.offset, at): (h, at) for h, at in found}
    check(len(unique) == 1, "one Colors.surface.default literal reads the edited values")
    header, at = next(iter(unique.values()))
    expected = {"0": ("#1C1E20", "#141517", "#090A0B"), "1": ("#1C1E20", "#141517", "#000000"),
                "2": ("#1C1E20", "#0B0B0C", "#000000")}
    others = None
    for value, colours in expected.items():
        data = bundle.state({"amoled_black": value})
        instruction = bundle.code(header, data)[at]
        _, registers = bundle.run(header, data, start=at, stop={instruction.next_pos})
        surface = registers[instruction.arg1]
        check((surface["highest"], surface["base"], surface["lowest"]) == colours,
              f"Black theme {value}: highest, base, lowest = {', '.join(colours)}")
        rest = {k: v for k, v in surface.items() if k not in ("highest", "base", "lowest")}
        others = rest if others is None else others
        check(rest == others, f"Black theme {value}: the object's other values are unchanged")


def mature(bundle):
    """Hide mature content warning: the preferences selector `state => state.isOver18` says true when on."""
    key = "hide_mature_warning"
    edit = next(e for e in bundle.manifest["edits"] if e["key"] == key)
    found = [h for h in bundle.reader.function_headers if h.offset <= edit["offset"] < h.offset + h.bytecodeSizeInBytes]
    check(len(found) == 1, "one function carries the mature warning edit")
    header = found[0]
    code = list(bundle.code(header, bundle.stock).values())
    check([i.inst.name for i in code] == ["LoadParam", "GetById", "Ret"] and bundle.strings[code[1].arg4] == "isOver18",
          "it is the selector state => state.isOver18")
    on, off = bundle.state({key: "true"}), bundle.state({key: "false"})
    for stored in (False, True):
        state = {"isOver18": stored}
        check(returns(bundle, header, off, params=(state,)) is stored, f"off: the selector returns the stored {stored}")
        check(returns(bundle, header, on, params=(state,)) is True, f"on: the selector returns true over a stored {stored}")


def leaderboard(bundle):
    """Hide leaderboard: LeaderboardRow renders nothing, as with Kick's own Show leaderboard preference off."""
    key = "hide_leaderboard"
    header = bundle.named("LeaderboardRow")
    on, off = bundle.state({key: "true"}), bundle.state({key: "false"})
    check(off == bundle.state({}) and bundle.code(header, off)[0].inst.name == "GetParentEnvironment",
          f"{key}: LeaderboardRow is Kick's own code when off")

    class Modules(dict):
        """LeaderboardRow's environment: every slot is one module with all its imports (a slot it uses as a component too)."""
        def __getitem__(self, slot):
            return self

        def get(self, name, default=None):
            return dict.get(self, name, default)

    def render(data, shown=True, gifting=True, loading=False):
        """LeaderboardRow({channelSlug}) with its imports as doubles: what it returned and the hooks it called."""
        called = []

        def hook(name, result):
            def call(this, *arguments):
                called.append(name)
                return result(*arguments)
            return call

        modules = Modules({
            # Zustand's hook runs the selector the row passes, Kick's own `state => state.showLeaderboard`.
            "usePreferencesStore": hook("usePreferencesStore", lambda selector: selector(None, {"showLeaderboard": shown})),
            "ChannelQueries": {"info": lambda this, slug: ("ChannelQueries.info", slug)},
            "useQuery": hook("useQuery", lambda query: {"isLoading": loading}),
            "useHasChannelGiftsEnabled": hook("useHasChannelGiftsEnabled", lambda props: {"isGiftingEnabled": gifting}),
            "jsx": lambda this, kind, props: ("element", kind, props),
        })
        return returns(bundle, header, data, environments=(modules,), params=({"channelSlug": "lurk"},)), called

    hooks = ["usePreferencesStore", "useQuery", "useHasChannelGiftsEnabled"]
    element, called = render(off)
    check(isinstance(element, tuple) and element[0] == "element" and element[2] == {"channelSlug": "lurk"} and
          called == hooks, f"{key} off: a channel with gifts gets Kick's leaderboard row")
    for what, state in (("Kick's Show leaderboard preference off", {"shown": False}),
                        ("gifts off", {"gifting": False}), ("the channel still loading", {"loading": True})):
        element, called = render(off, **state)
        check(element is None and called == hooks, f"{key} off: no row with {what}, as in stock")
    for state in ({}, {"shown": False}, {"gifting": False}, {"loading": True}):
        check(render(on, **state) == (None, []), f"{key} on: no row and no hook runs ({state or 'gifts on'})")


# The components each Hide chat highlights switch keeps off the screen by returning null at entry. The cards for hosts
# and gifts, and the leaderboard, are run below.
HIGHLIGHTS = {
    "hide_pinned_messages": ["PinnedMessage"],
    "hide_polls_predictions": ["PollFloating", "PredictionBannerView"],
    "hide_goals": ["FloatingGoalCard"],
    "hide_pinned_kicks": ["PinnedKicks"],
    "hide_celebrations": ["ConsumingCelebration"],
    "hide_banners": ["DropsBanner", "StreamEventBanner"],
}


def owner(bundle, key, name, text=None):
    """The one function called [name], loading the string [text] if given, that an edit of [key] is in."""
    offsets = [e["offset"] for e in bundle.manifest["edits"] if e["key"] == key]
    found = {h.offset: h for h in bundle.reader.function_headers for offset in offsets
             if h.offset <= offset < h.offset + h.bytecodeSizeInBytes and bundle.strings[h.functionName] == name and
             (text is None or text in (bundle.strings[i.arg2] for i in bundle.code(h, bundle.stock).values()
                                       if i.inst.name in ("LoadConstString", "LoadConstStringLongIndex")))}
    assert len(found) == 1, f"expected one function {name or text} with an edit of {key}, found {len(found)}"
    return next(iter(found.values()))


def event_card(bundle, key, prefix):
    """The handler that puts a card above chat for a new sub, a gift or a host: scheduleOnUI(show, {id, type, eventType, data})."""
    header = owner(bundle, key, "", prefix + "-")
    for value in ("false", "true"):
        shown = []

        class Module(dict):
            """The handler's environment and its modules at once: every slot holds all its imports."""
            def __getitem__(self, slot):
                return self

        module = Module(scheduleOnUI=lambda this, show, card: shown.append(card), getUniqueID=lambda this: "7")
        result = returns(bundle, header, bundle.state({key: value}), environments=(module, module),
                         params=({"name": "lurk", "months": 1},))
        check(result is UNDEFINED, f"{key}={value}: the {prefix} card handler returns nothing, as in stock")
        if value == "true":
            check(shown == [], f"{key} on: no {prefix} card is scheduled")
        else:
            check(len(shown) == 1 and shown[0]["id"] == prefix + "-7" and shown[0]["data"] == {"name": "lurk", "months": 1},
                  f"{key} off: Kick's own {prefix} card is scheduled")


def previews(bundle):
    """Disable autoplay: preferencesSettingsSlice(set, get), the preferences' first state."""
    key = "disable_autoplay"
    header = owner(bundle, key, "preferencesSettingsSlice")
    slices = {value: returns(bundle, header, bundle.state({key: value}), params=("set", "get"))
              for value in ("false", "true")}
    plain = {value: {name: getattr(field, "function", field) for name, field in state.items()}
             for value, state in slices.items()}
    check(plain["false"]["showStreamPreviews"] is True, f"{key} off: previews play by default, as in stock")
    check(plain["true"] == {**plain["false"], "showStreamPreviews": False} and list(plain["true"]) == list(plain["false"]),
          f"{key} on: previews are off by default, and the other {len(plain['true']) - 1} defaults and functions are stock")


def vod_session(bundle):
    """Skip VOD ad sessions: the generator step of getVodSession that sends the request."""
    key = "bypass_vod_ad_sessions"
    header = owner(bundle, key, "?anon_0_getVodSession")
    for value in ("false", "true"):
        sent = []

        def send(this, request):
            sent.append(request)
            return {"manifestUrl": "https://example.com/session.m3u8"}

        step = ["https://example.com/vod", 0]  # The request's address and the generator's state.
        result = returns(bundle, header, bundle.state({key: value}), environments=(step, [{"APIRequest": {"send": send}}]),
                         params=(0, UNDEFINED))
        check(step[1] == 3 and result["done"] is True, f"{key}={value}: the generator finishes")
        if value == "true":
            check(sent == [] and result["value"] == {}, f"{key} on: no session is asked for, the answer names no video")
        else:
            check(sent == [{"method": "GET", "url": "https://example.com/vod", "parse": True}] and
                  result["value"] == {"manifestUrl": "https://example.com/session.m3u8"},
                  f"{key} off: Kick's own request and its answer")


class State(str):
    """An AppState string, whose match method the handler reads and calls."""
    def get(self, name, default=None):
        return (lambda this, pattern: pattern.search(this)) if name == "match" else default


def feed_refresh(bundle):
    """No automatic feed refresh: the app-state handler, called as React Native calls it, over a few absences."""
    key = "no_feed_refresh"
    edits = [e for e in bundle.manifest["edits"] if e["key"] == key]
    check(len(edits) == 1 and edits[0]["default"] is False, "one refresh on return edit, off by default")
    handler, = [h for h in bundle.reader.function_headers
                if h.offset <= edits[0]["offset"] < h.offset + h.bytecodeSizeInBytes]
    minute = 60_000
    for value in ("true", "false"):
        data = bundle.state({key: value})
        now, reloads = [0], []
        # The component's refs (state, time it was left) and query client; the module's clock and its limit.
        state, left = {"current": State("active")}, {"current": 0}
        client = {"invalidateQueries": lambda this, *filters: reloads.append((now[0], filters))}
        module = [None, None, None, {"getNow": lambda this: now[0]}, 5 * minute]
        for at, event in [(1 * minute, "background"), (5 * minute, "active"),  # Four minutes away.
                          (10 * minute, "inactive"), (10 * minute, "background"), (15 * minute, "active"),  # Exactly five.
                          (20 * minute, "background"), (25 * minute + 1, "active"),  # Over five.
                          (90 * minute, "active")]:  # No absence before it.
            now[0] = at
            returns(bundle, handler, data, environments=([state, left, client], module), params=(State(event),))
            assert state["current"] == event, f"{key}={value}: {event} at {at} ms isn't remembered"
        check(left["current"] == 20 * minute, f"{key}={value}: the app's state and the time it was left are still kept")
        expected = [] if value == "true" else [(25 * minute + 1, ())]
        check(reloads == expected, f"{key}={value}: reloads {reloads or 'nothing'}")


def lurk_menu(bundle):
    """Lurk in account menu: the developer settings row of AccountScreen, from its role check to the element."""
    key = "lurk_menu_entry"
    header = bundle.named("AccountScreen")
    stock = bundle.code(header, bundle.stock)
    order = sorted(stock)
    rows = []
    for position in order:
        i = stock[position]
        if i.inst.name not in ("NewObjectWithBuffer", "NewObjectWithBufferLong"):
            continue
        keys = [k.strip("'\"") for k in bundle.reader.object_shape_keys[i.arg2]]
        if keys != ["href", "icon", "label", "testID", "gaEvent"]:
            continue
        values = bundle.stock[bundle.literal_start + i.arg3:bundle.literal_start + len(bundle.reader.literal_values)]
        if bundle.literal(unpack_slp_array(values, 5, 99).to_strings(bundle.strings)[0]) == "/dev-settings":
            rows.append(position)
    check(len(rows) == 1, "one developer settings row in AccountScreen")
    index = order.index(rows[0])
    guards = [p for p in order[max(0, index - 12):index] if stock[p].inst.name == "JmpFalse"]
    check(len(guards) == 1, "one role check before the row")
    guard = stock[guards[0]]
    tested, skip = guard.arg2, guard.original_pos + guard.arg1
    translate = next(stock[p] for p in order[index:index + 4] if stock[p].inst.name == "Call2")

    def jsx(this, kind, props):
        return {"type": kind, "props": props}

    class Module(dict):
        def get(self, name, default=None):
            return jsx if name in ("jsx", "jsxs") else name

    class Environment:
        """A register loaded before the window: an environment (its slots are modules) or a module itself."""
        def __getitem__(self, slot):
            return Module()

        def get(self, name, default=None):
            return Module().get(name, default)

    for value in ("true", "false"):
        data = bundle.state({key: value})
        edited = Bundle(data, data, bundle.manifest)
        registers = {n: Environment() for n in range(256)}
        registers[translate.arg2] = lambda this, message: "t:" + message
        registers[tested] = False  # An account without staff roles.
        _, r = edited.run(edited.named("AccountScreen"), data, registers=registers, start=guard.original_pos,
                          stop={skip})
        element = r[tested]
        if value == "false":
            check(element is False, "off: no row for an account without staff roles, as in stock")
            continue
        row = element["props"]["children"]
        props = row["props"]
        check(element["type"] == "Fragment" and row["type"] == "AccountMenuItem", "on: an AccountMenuItem is drawn")
        check(props["label"] == "Lurk" and props["testID"] == "Lurk", "on: labelled Lurk, not translated")
        check(props["href"] == "lurk://settings" and EXTERNAL_LINK.match(props["href"]) is not None,
              "on: its href is lurk://settings, an external link for expo-router (Linking.openURL)")


# expo-router's hasUrlProtocolPrefix, which shouldLinkExternally checks first.
EXTERNAL_LINK = re.compile(r"^([\w\d_+.-]+:)?//")


def main():
    parser = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    parser.add_argument("stock", type=Path)
    parser.add_argument("patched", type=Path)
    parser.add_argument("manifest", nargs="?", type=Path)
    args = parser.parse_args()
    if is_zipfile(args.patched):
        with ZipFile(args.patched) as apk:
            embedded = apk.read("assets/index.android.bundle")
            manifest = json.loads(apk.read("assets/lurk-hermes.json"))
    else:
        embedded = args.patched.read_bytes()
        manifest = json.loads(args.manifest.read_text())
    stock = args.stock.read_bytes()
    structural(stock, embedded, manifest)
    bundle = Bundle(stock, embedded, manifest)
    keys = bundle.keys()
    covered = []
    if "hide_clips" in keys:
        hide_clips(bundle)
        covered.append("Hide Clips")
    if "hide_subscription_upsells" in keys:
        hide_upsells(bundle)
        covered.append("Hide subscription upsells")
    for key, names, what in (
        ("hide_kicks", ["KicksShopButton", "GetKicksButton", "LeaderboardKicksFooter"], "Hide KICKs tipping"),
        ("hide_home_featured", ["FeaturedStreamsRow"], "Hide Home sections"),
        ("hide_home_recommended", ["RecommendedStreamsRow"], "Hide Home sections"),
        ("hide_home_categories", ["CategoriesRow"], "Hide Home sections"),
        ("block_update_prompts", ["AppUpdateHandler"], "Block update prompts"),
    ):
        if key in keys:
            entry_returns_null(bundle, key, names)
            covered.append(what)
    if "fix_back_button" in keys:
        back_button(bundle)
        covered.append("Fix Back on Home")
    if "fix_channel_links" in keys:
        channel_links(bundle)
        covered.append("Fix channel links")
    if "amoled_black" in keys:
        amoled(bundle)
        covered.append("Black theme")
    if "hide_mature_warning" in keys:
        mature(bundle)
        covered.append("Hide mature content warning")
    if "hide_leaderboard" in keys:
        leaderboard(bundle)
        covered.append("Hide leaderboard")
    for key, names in HIGHLIGHTS.items():
        if key in keys:
            entry_returns_null(bundle, key, names)
            covered.append("Hide chat highlights")
    for key, prefix in (("hide_host_messages", "host"), ("hide_sub_messages", "sub"), ("hide_sub_messages", "gift")):
        if key in keys:
            event_card(bundle, key, prefix)
            covered.append("Hide chat highlights")
    if "disable_autoplay" in keys:
        previews(bundle)
        covered.append("Disable autoplay")
    if "bypass_vod_ad_sessions" in keys:
        vod_session(bundle)
        covered.append("Skip VOD ad sessions")
    if "no_feed_refresh" in keys:
        feed_refresh(bundle)
        covered.append("No automatic feed refresh")
    if "lurk_menu_entry" in keys:
        lurk_menu(bundle)
        covered.append("Lurk in account menu")
    assert covered, "the APK has none of the Interface patches this checks"
    print("PASS: executed " + ", ".join(dict.fromkeys(covered)))


if __name__ == "__main__":
    try:
        main()
    except AssertionError as e:
        sys.exit(f"FAIL: {e}")

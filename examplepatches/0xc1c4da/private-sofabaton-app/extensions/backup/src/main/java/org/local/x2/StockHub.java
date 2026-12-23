package org.local.x2;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import sofabaton.backup.Host.*;

/** Single-use listeners; all host interactions run on the main thread. */
public final class StockHub implements HubPort {
    Call active;

    @Override public String identity() {
        q90 socket = p90.OooO00o;
        s10 current = d5.OooO00o;
        if (socket == null || !socket.OooO0Oo || current == null
                || !(current.OooO0OO instanceof HubBean) || !current.OooOOOO()) return null;
        HubBean hub = (HubBean) current.OooO0OO;
        if (hub.hardware_version != 3 || hub.mac == null || hub.mac.trim().isEmpty()
                || hub.mac.indexOf('|') >= 0 || hub.firmware_version < 0) return null;
        return hub.mac + "|" + hub.hardware_version + "|" + hub.firmware_version;
    }

    private Call begin(Reply reply) {
        if (active != null) {
            reply.failed("X2 operation already in progress");
            return null;
        }
        String target = identity();
        if (target == null || !FeaturePolicy.enabled("backup")) {
            reply.failed("X2 not connected or backup disabled");
            return null;
        }
        active = new Call(this, reply, target);
        return active;
    }

    @Override public void read(String section, int id, Reply reply) {
        Call call = begin(reply);
        if (call == null) return;
        try {
            if ("power".equals(section)) {
                call.power = new PowerStateGets();
                call.send(call.power.get(id));
            } else {
                call.pages = new Pages(call, section);
                call.send(call.pages.getter.get(id));
            }
        } catch (RuntimeException invalid) {
            call.fail();
        }
    }

    @Override public void write(String section, String json, Reply reply) {
        Call call = begin(reply);
        if (call == null) return;
        try {
            call.send(Sets.encode(section, json));
        } catch (RuntimeException invalid) {
            call.fail();
        }
    }

    @Override public void sync(Reply reply) {
        Call call = begin(reply);
        if (call == null) return;
        try {
            // snyAll installs its own d60. Never detach a previous listener.
            q90 socket = p90.OooO00o;
            o90 previous = socket.OooO00o;
            try {
                SocketUtils.snyAll(call);
            } finally {
                if (socket.OooO00o != previous) call.listener = socket.OooO00o;
            }
            if (call.listener == null) call.fail();
        } catch (RuntimeException invalid) {
            call.fail();
        }
    }

    @Override public void cancel() {
        if (active != null) active.detach();
    }

    static final class Call extends d60 implements StateListener {
        private final StockHub owner;
        private final Reply reply;
        private final String target;
        o90 listener;
        Pages pages;
        PowerStateGets power;
        private boolean mapping;

        Call(StockHub owner, Reply reply, String target) {
            this.owner = owner;
            this.reply = reply;
            this.target = target;
        }

        void send(List<byte[]> frames) {
            // q90 silently ignores an empty command list; never treat that as an ACK.
            mapping = frames.get(0)[3] == 0x3e;
            q90 socket = p90.OooO00o;
            listener = this;
            socket.OooO0o0(listener);
            if (owner.active != this || socket.OooO00o != this || !target.equals(owner.identity())
                    || !FeaturePolicy.enabled("backup")) {
                fail();
                return;
            }
            socket.OooO0Oo(frames);
        }

        boolean detach() {
            // Listener replacement interrupts synchronously. Drop ownership first
            // and clear only our command queue, never the global event cache.
            if (owner.active != this) return false;
            owner.active = null;
            q90 socket = p90.OooO00o;
            if (listener != null && socket.OooO00o == listener) {
                socket.OooO00o = null;
                socket.OooO0OO = 0;
                socket.OooO0O0.clear();
            }
            return true;
        }

        @Override public void fail() {
            if (detach()) reply.failed("X2 request interrupted or invalid response");
        }

        void done(String json) {
            if (owner.active != this) return;
            if (listener == null || listener != p90.OooO00o.OooO00o
                    || !target.equals(owner.identity()) || !FeaturePolicy.enabled("backup")) {
                fail();
            } else if (detach()) {
                reply.done(json);
            }
        }

        @Override public void success() { done("true"); }
        @Override public void onFail(int reason) {
            super.onFail(reason);
            fail();
        }
        @Override public void onServerClosed() { fail(); }
        @Override public void onCreatedFail() { fail(); }
        @Override public void onAccept() { fail(); } // No replay on reconnect.

        @Override public void onReceived(r90 frame) {
            if (owner.active != this) return;
            try {
                byte[] bytes = frame.OooO0O0;
                if (bytes.length < 6 || bytes.length != (bytes[2] & 255) + 5
                        || !HexUtils.check(bytes)) {
                    fail();
                } else if (pages != null) {
                    // d60 marks its first response complete. Keep interruption
                    // handling live until the last page instead.
                    pages.onReceive(frame);
                } else if (power != null) {
                    if (bytes[3] != 0x42 || bytes.length < 7) fail();
                    else done(JSON.toJSONString(power.parse(frame)));
                } else if ((bytes[3] == 3 && bytes[4] == 0) || (mapping && bytes[3] == 0x3e)) {
                    super.onReceived(frame);
                } else {
                    fail();
                }
            } catch (RuntimeException invalid) {
                fail();
            }
        }

        @Override public void onReceive(r90 frame) { success(); }
    }

    /** Use the host's multi-object assembler, not its separate retry timer. */
    static final class Pages extends z90 {
        private final Call call;
        final XGets getter;
        private final int opcode;
        private int objects, records, object, page, lastPage;

        Pages(Call call, String section) {
            this.call = call;
            switch (section) {
                case "devices": getter = new DeviceGets(); opcode = 0x0b; break;
                case "activities": getter = new ActivityGets(); opcode = 0x3b; break;
                case "keys": getter = new CodesGets(); opcode = 0x0d; break;
                case "macros": getter = new MacroGets(); opcode = 0x13; break;
                case "mappings": getter = new KeyToKeyGets(); opcode = 0x3d; break;
                case "sort": getter = new KeySortGets(); opcode = 0x63; break;
                case "source": getter = new InputGets(); opcode = 0x47; break;
                default: throw new IllegalArgumentException();
            }
        }

        @Override public void onReceive(r90 frame) {
            byte[] bytes = frame.OooO0O0;
            Snapshot.require(bytes.length >= 9 && bytes[3] == opcode);
            int index = HexUtils.bytes2Int(bytes, 5, 2);
            if (index == 1) {
                Snapshot.require(bytes.length >= 11 && page == lastPage);
                int total = bytes[7] & 255;
                if (object == 0) {
                    if (total == 0) {
                        // Only an explicit payload-free header represents an empty result.
                        Snapshot.require(bytes.length == 11);
                        onReceives(Collections.emptyList());
                        return;
                    }
                    objects = records = total;
                    if (opcode == 0x3d) {
                        Snapshot.require(objects == 1 && bytes.length >= 12);
                        records = bytes[10] & 255;
                    }
                }
                Snapshot.require(total == objects && object < objects);
                object++;
                page = 0;
                lastPage = HexUtils.bytes2Int(bytes, 8, 2);
            }
            Snapshot.require((bytes[4] & 255) == object && index == page + 1 && index <= lastPage);
            page = index;
            super.onReceive(frame);
        }

        // The generic Signature annotation is a string, not a rewritable DEX
        // type. Keep this List opaque; only the host parser unpacks the frames.
        @Override public void onReceives(List<?> frames) {
            // Some host parsers return the partial list after a parse error.
            List<?> values = (List<?>) getter.parse(frames);
            if (values.size() != records) call.fail();
            else call.done(JSON.toJSONString(values));
        }
    }

    static final class Sets {
        private static <T> T bean(String json, Class<T> type) {
            return JSON.parseObject(json, type, Feature.SafeMode, Feature.IgnoreAutoType,
                    Feature.DisableSpecialKeyDetect);
        }

        static List<byte[]> encode(String section, String json) {
            switch (section) {
                case "editDevice": return X2Frames.edit(encode("devices", json), false);
                case "editActivity": return X2Frames.edit(encode("activities", json), true);
                case "devices": return new DeviceSets().parse(bean(json, BackupDevice.class));
                case "activities": return new ActivitySets().parse(bean(json, BackupDevice.class));
                case "power": return new PowerStateSets().parse(bean(json, BackupDevice.class));
                case "keys":
                    BackupKey[] keys = bean(json, BackupKey[].class);
                    Snapshot.require(keys.length <= 255);
                    // CodesSets skips short keys without adjusting its batch count.
                    for (BackupKey key : keys) Snapshot.require(key.librarydata.length() >= 4);
                    return new CodesSets().parse(Arrays.asList(keys));
                case "macros": return new MacroSets().parse(bean(json, BackupMacro.class));
                case "sort": return new KeySortSets().parse(bean(json, BackupkeySort.class));
                case "source":
                    BackupSource source = bean(json, BackupSource.class);
                    return X2Frames.input(new InputSets().parse(source), source.key_num);
                case "mappings":
                    List<byte[]> frames = new ArrayList<>();
                    KeyToKeySets sets = new KeyToKeySets();
                    for (BackupMapping row : bean(json, BackupMapping[].class)) frames.add(sets.parse(row));
                    return frames;
                default: throw new IllegalArgumentException();
            }
        }
    }
}

# Binding tools

Source-only helpers for deriving and re-checking the obfuscated Gboard members a port binds to.
Nothing here is compiled into the bundle or shipped; each tool runs from source. The audited values
they produced live in [`audits/`](audits/README.md), and each audit records how it was derived.

Run any of them with the patcher jar on the classpath — on Windows use `;` between entries:

```bash
JAVA="/c/Program Files/Eclipse Adoptium/jdk-25.0.4.101-hotspot/bin/java"
"$JAVA" -cp "libs/morphe-cli.jar" tools/bindings/MethodDump.java <apk> 'Lmdy;' '<clinit>'
```

- `Inventory.java <patches.mpp> <version> <patches-list.json>` — checks the bundle's patch list.
- `BindingAudit.java <audit.kt> <apk>` — resolves the `Gboard…Target(…)` declarations in an audit.
- `MethodDump.java <apk> '<class;>' [method]` — declared members, or one method's instructions.
- `MethodRefs.java <apk> '<owner;>' [name]` — methods that call a method.
- `FieldRefs.java <apk> '<class;>' [field]` — field reads and writes, with their methods.
- `StringRefs.java <apk> <substring> [--exact]` — methods that reference a string literal.
- `DexQuery.java <apk> index|sig|paramsig|field` — searches members by shape, or prints the whole
  `METHOD`/`FIELD` index so a release can be grepped.
- `StructuralFingerprint.java <apk> '<class;>' <method> '<params>' <return>` — prints the SHA-256 a
  patch compares a stock body against, using the algorithm in `GboardStructuralFingerprint.kt`.
- `ProposeRetarget.java` — suggests replacement targets for a drifted binding.
- `ShapeSearch.java <apk> <query> [args]` — finds declarations by member shape or by the
  instructions in their bodies: `subclasses`, `returns`, `holds`, `calls`, `literal`, `shape`.

Each exits 0 when something matched, 1 when nothing did, 2 on a usage or read error, so an empty
result is distinguishable from a failed run.

## Deriving the 18.8 backup-provider flag

The Backup & Restore port needs the rollout flag that decides whether Gboard's own backup data
providers are registered. Gboard renames the holder class every release, so the flag is derived from
the release's dex and then re-checked the same way. Values below are for
**18.8.0.1022711984-beta-arm64-v8a**, sha256
`d1406caa270011aaea2a58bf828a3ffd94a58927a53688dc7bcd26e537c4d34b`; they are what
`GboardBackupRestoreTargets.kt` records.

The literal is stable even though the class is not, so start from the string:

```bash
"$JAVA" -cp "libs/morphe-cli.jar" tools/bindings/StringRefs.java \
    "<the 18.8 APK>" enable_backup_delight5_personalized_data --exact
```

```
Lmdy;-><clinit>()V  "enable_backup_delight5_personalized_data"
```

That gives the holder (`Lmdy;`) but not the field. The constructor stores every flag definition in
order, so the literal's instruction index names the field it is written to:

```bash
"$JAVA" -cp "libs/morphe-cli.jar" tools/bindings/MethodDump.java \
    "<the 18.8 APK>" 'Lmdy;' '<clinit>' | grep -B2 -A3 enable_backup_delight5_personalized_data
```

```
  77: const-string v0  enable_backup_delight5_personalized_data
  78: invoke-static {v0, v6}  Ladfk;->a(Ljava/lang/String;Z)Ladfh;
  79: move-result-object v0
  80: sput-object v0  Lmdy;->q:Ladfh;
```

`Ladfk;->a(String;Z)Ladfh;` is the boolean-flag factory, so the target is `Lmdy;->q:Ladfh;`. The
last step is the one that matters: a field is only a flag worth forcing if something gates behaviour
on it, and the consumers are what distinguish a plural gate from a single provider:

```bash
"$JAVA" -cp "libs/morphe-cli.jar" tools/bindings/FieldRefs.java "<the 18.8 APK>" 'Lmdy;' q
```

```
sput-object Lmdy;->q  in  Lmdy;-><clinit>()V
sget-object Lmdy;->q  in  Lmgu;->getModuleDef(Landroid/content/Context;)Lagwf;
sget-object Lmdy;->q  in  Lmgw;->getModuleDef(Landroid/content/Context;)Lagwf;
```

Exactly two readers, both `getModuleDef(Landroid/content/Context;)Lagwf;`, i.e. the flag decides
whether two whole modules exist — the backup providers behind them are absent when it is off. The
same chain run for the neighbouring `enable_hmm_user_history_backup` gives a single reader:

```bash
"$JAVA" -cp "libs/morphe-cli.jar" tools/bindings/StringRefs.java "<the 18.8 APK>" enable_hmm_user_history_backup --exact
"$JAVA" -cp "libs/morphe-cli.jar" tools/bindings/FieldRefs.java "<the 18.8 APK>" 'Lotm;' c
```

```
Lotm;-><clinit>()V  "enable_hmm_user_history_backup"
sput-object Lotm;->c  in  Lotm;-><clinit>()V
sget-object Lotm;->c  in  Lour;->getModuleDef(Landroid/content/Context;)Lagwf;
```

One reader gates one provider, which is why that flag is not the gate this feature is built on.

Re-running these three commands against another build is the whole re-check: `StringRefs` finds the
holder, `MethodDump` names the field the literal is stored to, and `FieldRefs` shows what reads it.
If the consumer count or the consumer shape changes, the recorded row is stale even when the strings
match.

## Finding a target by instruction shape

`ProposeRetarget` only proposes same-name candidates, which is no help once the member is
renamed as well as moved. What identifies it then is what it is made of and what it does, and
`ShapeSearch` is the tool for that. The AI Writing Tools port is a worked example: 18.6.3's
`Lgzz;->a(Lhai;)Lmcv;` does not exist under any name on 18.8.1.

Enum constant names survive obfuscation as strings, so they identify the enums and the fields
they are stored into:

```bash
"$JAVA" -cp "libs/morphe-cli.jar" tools/bindings/ShapeSearch.java "<the 18.8 APK>" \
    literal INTENT_AUTO_FIX
```

```
literal Lbatv;-><clinit>()V  "INTENT_AUTO_FIX"
  stores at 18: Lbatv;->c:Lbatv;
```

The same query for `COMMAND_AMBIGUITY_TYPE_UNAMBIGUOUS` gives `Logs;->e:Logs;`. The gate is
then the method that takes the route and returns that enum, and the register count separates
the two gates 18.6.3 also had:

```bash
"$JAVA" -cp "libs/morphe-cli.jar" tools/bindings/ShapeSearch.java "<the 18.8 APK>" \
    shape --return 'Logs;' --params 'Loig;' --regs 6
```

```
shape Lohu;->a(Loig;)Logs; registers=6 access=0x11
```

`--contains` decides between candidates that match on shape alone. The route stopped exposing
its intent as a field and reads it through a getter, which is the difference the port has to
carry:

```bash
"$JAVA" -cp "libs/morphe-cli.jar" tools/bindings/ShapeSearch.java "<the 18.8 APK>" \
    shape --return 'Logs;' --contains 'Loig;->f()'
```

```
shape Lohu;->b(Loig;)Logs; registers=7 access=0x12
shape Lohu;->a(Loig;)Logs; registers=6 access=0x11
```

Two more queries carry the rest of a port. `subclasses` finds the concrete half of a class
that is now abstract - `subclasses 'Laadm;'` answers `Laaej;` - and `calls` prints a call
site's neighbouring instructions, which is how the access point factory was identified: every
caller of `Laadr;->m()` sets the label with `Laadm;->q(String)` immediately afterwards.

Every derivation in [`audits/`](audits/README.md) that says "matched by shape" should be
reproducible with these queries and the APK the row names.

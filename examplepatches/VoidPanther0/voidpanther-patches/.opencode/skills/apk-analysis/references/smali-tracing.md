# Smali Tracing

Narrow patterns for finding and verifying patch targets without flooding
context.

## Method definition
```bash
rg -n --glob '*.smali' '^\.method .*bar\(' workspace/<app>/apktool/smali*
```

## Callers of an exact descriptor
```bash
rg -n --glob '*.smali' 'Lcom/example/Foo;->bar\(' workspace/<app>/apktool/smali*
```

## All invokes touching a class
```bash
rg -n --glob '*.smali' 'invoke-[a-z/-]+.*Lcom/example/Foo;' workspace/<app>/apktool/smali*
```

## String anchor with small context window
```bash
rg -n --glob '*.smali' -C 3 'const-string.*"unique text"' workspace/<app>/apktool/smali*
```

## Field access
```bash
rg -n --glob '*.smali' '(sget|sput|iget|iput)-[a-z]+.*Lcom/example/Foo;->INSTANCE' workspace/<app>/apktool/smali*
```

## Build a method index once, then query it
```bash
rg --no-filename -o --glob '*.smali' 'L[^;]+;->[^ (]+\([^)]*\)[^ ]+' \
  workspace/<app>/apktool/smali* | sort -u > workspace/<app>/method-index.txt
rg -n 'bar\(' workspace/<app>/method-index.txt
```

## Tracing an obfuscated hook
1. Start from a unique string, resource ID, SDK class, error message, or stable
   field type.
2. Use `rg -l` to list only the matching files.
3. Inspect only the matching method:
   `sed -n '/\.method .*name/,/\.end method/p' <file>`.
4. Record the full descriptor and follow callers one hop at a time.
5. Stop once the deciding method (boolean/config/gate) is reached.

## Context budget
- Run `python tools/auto_extract.py` or `python tools/pipeline.py decompile` first; use tracing only to confirm surfaced targets.
- Never dump raw bulk stdout/full files when a tool or targeted range can filter.
- Prefer `rg -l` and `--max-count` over full output.
- Use `-C 2` or `-C 3`, never large context windows.
- Search all `smali_classes*` directories for split APKs.
- Save indexes and evidence under `workspace/<app>/`, not in chat.

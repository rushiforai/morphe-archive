# 診断と比較測定

これらは開発者向けのローカル補助であり、必須検証・実機測定の代替ではない。Morphe の標準出力や logcat の原本は非公開で保持し、共有用には認証情報、URL、個人情報を除く。ツールは自動匿名化しない。パスを渡してローカルで実行する。

## CI 結果を一度で取得・共有する

`python3 porting/quality-audit/ci_summary.py FULL_SHA --project-gate --brief-receipt NEW_PRIVATE_FILE` は、全件検証後に従来の詳細JSONを新規ファイルへ保存し、標準出力を短縮する。既存ファイルは上書きしない。完全SHA・run ID/attempt・各runの状態・確認した必須ジョブ中の成功数、失敗/欠落を省略しない。任意の全ジョブの成功やブランチ保護の充足を示すものではない。取得・検査異常や書込エラーは終了2（成功表示なし）、未完了・不合格は1、現時点のプロジェクトゲート合格のみ0。通信・ページング・最新attempt再確認の条件は従来どおりであり、再実行/全ログ取得は行わない。

引き継ぎは短縮表示を使い、詳細は保存済みJSON（出力中の `receipt_sha256` と照合）を必要な箇所だけ読む。保存後の状態変化・新しいSHA・再実行の可能性があれば新規ファイルへ再観測し、過去のreceiptを現在の合格や公開許可に流用しない。オプション省略時は従来どおり詳細を標準出力する。

## ログとキャッシュ

- `python3 porting/quality-audit/compact_log.py sample.log --limit 20`。threadtime/brief のレベル E/W/F と本文の異常語を別々に判定する。本文中の単独文字 w/e はレベルではない。例示数は分類を変えない。trace は同じ PID/TID/タグの親へ結び、孤立行と退避した文脈を明示する。パースできない形式で発生元が不明なら、親子の対応は確証にならない。
- 件数: デフォルト/最大 10,000 診断キー、最大512個の発生元、例示ごとのtraceは8行・各500文字まで。長いキーを SHA-256 化し、異なるキーの上限超過は下限と未追跡行数で返す。デフォルト出力の上限は例示20件。raw SHA/総バイト数/行数は原本の全バイトから計算する。
- 65,536 B（LFを除く）を超える行は本文判定せず `unclassified_oversize_lines` に数える。この場合 `matched_lines` は観測できた件数であり、0件でも異常なしとは言えない。UTF-8不正行は別計上し `classification_complete=false`。表示と種類数は処理可能だった表現に対する値である。
- `DiagnosticCache.report(path, full_commit_sha, limit=20, max_distinct=10000)` は (report, hit) を返す。RAM 限定、デフォルト16件＋シリアライズ結果4 MiB合計。Pythonオブジェクト/キーの管理領域はこのbyte値に含めず、件数制限も併用する。大きすぎる結果は保持しない。返却 JSON の変更は以降の結果に波及しない。
- 同じ入力 SHA・完全コミット SHA・設定・Python・読み込み済みツール識別子のみ再利用する。ヒット時も原本のハッシュを検証するので一定時間ではない。設定初回のミスは1回の読み取り、同設定で内容が変わった場合は同じ開いたファイルから最大2回読む。書換え・置換が観測されたら結果を登録しない。外部永続化、mtimeだけのヒット判定は行わない。

## patch/device の比較

`python3 porting/quality-audit/device_metrics.py patch --diagnostics run.log`。patch は1ファイル1回の成功ログ。patch/compile/total（ms）、最大ヒープ（ログ中のMB）が必須。任意指標が含まれる場合もグループ内で揃える。原バイトの SHA・trial 数・単位・format_version=2 を保存し、診断の有無で計測の合否は変えない。行をまたぐ成功/ヒープ/Source マーカーの直後の継続行に対応する。異なるパッチ版を同じグループに混ぜない。**失敗または巨大行で完全性を検証できない入力は測定失敗**とする。

比較条件はオペレーターが実際に確認し、JSONで明示する（各値は非空文字列）。比較に必要な条件を記録していない旧JSONは表示専用であり、合否を推測しない。

- patch: `host, os, patcher, stock_apk_sha256, cache, signing, build_kind`。例えばhostは機種/CPU、signingは同一署名条件を示す非秘密ラベル。鍵や個人名は渡さない。
- device: `device, os, refresh_rate, thermal, power, network, cache, compilation, dataset, procedure`。スクロールは同じ起点・スワイプ、コメントは同じ素材・密度・再生時刻を使う。実行時の対象コンポーネント・スワイプ/観測窓を照合する。起動やgfxinfoは動画ドロップ数・電力量の測定ではない。
- 例: `python3 porting/quality-audit/device_metrics.py --environment env.json --output baseline.json patch A1.log A2.log A3.log`。同条件で `python3 porting/quality-audit/device_metrics.py --environment env.json --baseline baseline.json --max-regression-percent 5 patch B1.log B2.log B3.log`。オプションは patch/device より前、ログ用の --diagnostics は patch の後に置く。
- 形式・環境・シナリオ・試行数・全指標・単位が一致したときのみ比較する。基準0は絶対差を示し率はnull。より悪い方向への0からの変化は正の閾値でも要確認とする。保存するp95はnearest-rank; 少数trialでは分位推定の証明ではない。診断例示が必要な時だけ --diagnostics を使う。

## 再現と負荷試験

```sh
python3 -m unittest discover -s porting/quality-audit -p 'test_*.py'
python3 porting/quality-audit/benchmark_diagnostics.py
# 大規模比較は手動のみ。Aは信頼済みの固定コミットから3ファイルだけ別ディレクトリへ。
A=$(mktemp -d)
for f in compact_log.py diagnostic_cache.py device_metrics.py; do
  git show "534d5d8a752a1b9699e7c34581ee6106a5fb1ce9:porting/quality-audit/$f" > "$A/$f" || exit 1
done
python3 porting/quality-audit/benchmark_diagnostics.py --baseline-tools "$A" --matrix --runs 5
python3 porting/quality-audit/benchmark_diagnostics.py --baseline-tools "$A" --metrics --runs 5
```

--matrixは1/10/100 MB（十進）×反復/多種類/単一巨大行。--metricsは1/10 MBのManager形式合成入力。既に匿名化した許可済みのログのみ --anonymized-log で追加できる。各アームをウォームアップ後、新規プロセスで順序を交互にし、試行数・範囲・中央値・原バイトSHAとメトリクス同一性を記録する。時間・Python割当の別実行・プロセスRSS・JSONバイト・cacheの初回/ヒットを区別する。デフォルトは候補のみの小さなsmokeで、旧版比を主張しない。CIの既存テスト入口を維持し、最大入力を通常pushに追加しない。

## 規則対応表（AGENTS.md の整理）

| 旧入口の範囲（534d5d8） | 現在の根拠 |
|---|---|
| 1–7, 19–20, 38–41, 45–62, 64–66 | 現行入口・実効入力・引き継ぎ・検証。固定資材/再現、Cast段階別、semantic-release、未完了棄却の規則を維持 |
| 9, 13–15, 21–37, 43, 48, 55, 63, 134 | [版別履歴](history-through-v2.6.3.md) に原文移管。48/55/63 の現行条件は入口・本書にも残す |
| 68–85, 98–112 | [UI 必須規則](ui-rules.md) にブロック単位で原文移管。AGENTSが編集前の参照を要求 |
| 87–96, 114–132, 137–153, 155–159 | AGENTS の更新/公開文面・WebView・リリース・Skills・v2.6.3固定経路と実機範囲を維持 |

## 適用後APKのDEX境界を確認する（ホストのみ）

MPP内のヘルパーDEXの参照予算と、MorpheがAPKへ再配置した後の各DEXの参照数は別物。個々のDEXのmethod ID上限は65,536件で、ちょうど65,536は有効。全DEXの空きの単純合計も、新しく追加できる固有メソッド数ではない。製品の機能を削ったりダミー型を足したりして、特定のDEXだけに空きを作らない。

通常のstock APKへの実適用・各DEXの上限・型/ABI/署名検査を維持する。満杯のDEXを検出したとき、またはPatcherの更新時には、追加で次の開発専用プローブを実行する。Morphe 2.9.1の同梱writerを使用し、MPP・入力APKを変更しない。互換性のないwriter API変更は再監査の対象とする。信頼できる検証済み入力のみ使う。

```sh
# JDK 21+。JAR: 検証済みMorphe CLI一式 / APK: 同一条件で適用済みのAPK
java -XX:ActiveProcessorCount=2 -Xmx1500m -cp "$JAR" \
  porting/quality-audit/AppliedDexRollover.java "$APK"
```

- 満杯のDEXに別のDEXの実在型（元表にないメソッドを宣言）を1個追加して、**同じ書き込み区画**で処理する。元DEXの全型名・メソッド参照表が維持され、次のDEXに追加型とそのメソッドが載ることを確認する。境界に到達しない入力は `NOT EXERCISED`（終了3）、検査失敗は非0、境界通過時だけ `PASS`（終了0）。実際の配置順の固定・全メソッド本体の同値性・端末速度を証明する試験ではない。
- v2.6.4-dev.6の実例（stock 6.49 / Patcher 2.9.1、CPU数2、署名前APK SHA-256 `7f4a908c018afef2fbebfbd5f316959f91d7a4377a3bd7e5d26ac5a1e1ec0aaf`）：classes/2/3/4.dex のメソッド参照数 65,514 / 18,576 / 65,536 / 28,470。classes3の7,307型・65,536参照を保持し、実在型1個（次DEXの参照2件）を取りこぼさず繰り越した。MPP内のヘルパーは55,766参照・空き9,770件で、既存の予約下限8,192件を満たす。
- dev.5→dev.6の同条件の実適用でも、APK全体の固有メソッド参照は156,726→156,737となり、既存の型2個がclasses3からclasses4へ自然に移った。Patcher 2.9.1は次の型で上限を**超える**場合に直前の状態を確定させ、新DEXでその型を再処理する。個別DEXの余白を指定する公開設定は見当たらず、満杯は新機能が追加不能という意味ではない。今後もPatcher更新・機能追加後の実適用で検証し、全シャードの合法性や単独クラスの収まりを無条件には保証しない。

### CI critical path (v2.6.4-dev.20 and later)

Measure separately: earliest runner start to private MPP readiness (the
`Private candidate ready UTC` log, after Android, QA, archive and digest gates),
and earliest runner start to final required-job completion. Queue time and
actual private delivery time are separate metrics. On SHA
`1769e2543fc8bb45041c79e369f3d31d3925aa57`, the prior measured runner interval
was about 650.6 s overall (CodeQL Java/Kotlin 648.8 s); the canonical MPP
builder finished after about 426.0 s from the first runner start. The historical
`dev-mpp` job took 514.2 s. The baseline excludes queue time; private Library
delivery was not timed by the workflow.

- Current private candidates have one canonical `buildAndroid` production
  path. CodeQL independently compiles the real host/helper and patch metadata
  sources without re-assembling the candidate; it also traces the cumulative
  Java build and QA tools. Do not cache compiled CodeQL outputs.
- Historical replay jobs retain their existing names and complete recipes.
  A dev push may reuse a successful full replay from the previous seven days
  only for isolated additions to a new private revision directory, a
  version-only properties change, or modifications to the two explicitly
  non-input documents AGENTS.md and this diagnostics document. The prior
  replay step must have actually succeeded, not merely been skipped.
  Missing evidence, other edits, changed CI files, or manual dispatch trigger
  the complete replay. The decision and proof commit/run are in the job summary.
- The Gradle dependency cache is read-only in the private and CodeQL build
  jobs. No private MPP, applied APK, stock APK or private cache is uploaded.
  For authorized local runners, `NICOID_VERIFIED_PARENT_DIR` can supply the
  immediately preceding MPP named `verified-2.6.4-dev.N.mpp` (or
  `official-v263.mpp` for dev.3). Both the imported and copied SHA-256 must
  match the locked parent; the version-owned builder and all QA still run.
  Missing inputs fall back to deterministic reconstruction; a mismatched
  supplied digest fails closed.
- Recheck baseline and improvement on the same runner class and comparable
  cache state. Do not report the effort targets (60/120/180 s) as measured
  results. A cold public hosted runner still has to reconstruct the private
  cumulative chain until an authorized persistent private store is available.

The first implementation (`c248951`, private run 51935163571, CodeQL
51935163581, dependency run 51935163594) passed all 11 required jobs (three
conditional jobs skipped). The dependency graph initially hit a transient
pinned Morphe plugin resolution failure and passed on the failed-job retry.
Runner interval: 437.7 s overall, about 316.3 s to validated MPP readiness,
206.3 s for Java/Kotlin CodeQL, 425.1 s for the historical dev-mpp job.
Historical replay was required because the CI recipes changed. These are
single-run measurements, not guaranteed SLOs.

Differential compression is available from dev.20: unchanged DEFLATE streams
are read only from the SHA-256-pinned prior MPP and checked by decompression,
CRC, full archive verification and the exact locked output digest. Ambiguous
streams are recomputed; a mismatch triggers the original reference compressor,
whose output must also match the locked digest. Set
`NICOID_REFERENCE_COMPRESSION=1` to force the reference path. No public cache
contains the candidate. A local dev.20 run with the verified dev.19 parent
reused 98 streams (compression stage 51.598 s -> 14.220 s; same artifact SHA).
Whole reproduction was 90.749 s with initial dependency acquisition and
29.551 s with warm dependencies; the two whole-run times are not a
same-cache comparison. Independent QA of the byte-identical output took
17.713 s. This does not imply a cold hosted build or all mandatory CI jobs
are within the effort targets.


Same-cache repeat measurement (JDK 21, verified dev.19 parent and already
downloaded SHA-pinned tools, sequential trials on the same local runner):
reference compression 48.292 s, optimized 18.159 s; total reproduction
62.611 s -> 34.286 s. Both outputs and the warm-up output matched
`c5a4a0d9893681193d43ac546c6222e7b74268c4d61392856b560a49c4dfae41`
(11,408,563 bytes). Independent QA of the optimized output passed in 17.696 s,
and archive/DEX checks passed. This comparison does not include Gradle host
compilation or GitHub queue/run times.

On private dev CI, the locked reproduction and canonical Gradle host/D8 build
now run concurrently within a single runner via
`.github/scripts/build-private-parallel.py`. Each runs once. The Gradle
finalizer requires the real host output, waits for an atomic, fresh same-job
handoff and checks the complete candidate digest, Android/QA gates and archive
checks. Worker failure cancels the other process and removes any unverified
delivery-named file. The ordinary local Gradle path remains unchanged when
there is no CI handoff. Never persist a handoff in a public cache.

#### Independent DEX workers

The integrated dev.19 checkpoint uses three bounded DEX workers, each with
its own temporary tree, retaining archive order and all per-type/payload pins.
In one paired local run (JDK 21, populated public dependency cache, no private
checkpoint reuse), serial vs. parallel uncompressed generation was 30.533 s
vs. 17.750 s; full checkpoint generation 49.027 s vs. 34.806 s. Both returned
the locked dev.19 SHA-256. This is not a full hosted CI timing.

The historical v2.4.2-dev.4–9 recipes overlap only independent host/Android
or helper/Cast work (maximum two workers). The original compiler versions,
all class audits, per-stage pins and regression tests remain in effect.
The final dev.9 output is additionally checked against the already locked
promotion input SHA-256. Changes to this scope require actual historical
replay, not a reused proof.

# Zenz 並べ替えの評価セット

`cases.tsv` は Zenz による候補の並べ替え（`ZenzRerankPolicy`）が変換の正解率を上げるか、下げるかを数値で確かめるための 3000 件の評価データです。PR の CI（`tools/zenz-native/host-test.sh`）で毎回採点し、次の基準を満たさない場合は失敗します。

- 閾値（`ZenzRerankPolicy.DEFAULT_MARGIN`）: 2.0
- 正味の改善（直した件数 − 壊した件数）: +1.0% 以上（実測 +2.13%）
- 悪化（第一候補が正解だったのに別の候補を先頭へ移した割合）: 4.5% 以下（実測 3.63%）

閾値ごとの実測値（3000 件、正解率の基準 83.00%）:

| 閾値 | 正味の改善 | 悪化 |
|---|---|---|
| 0 | -0.87% | 8.73% |
| 1.0 | +0.90% | 5.83% |
| 2.0 | +2.13% | 3.63% |
| 3.0 | +1.73% | 2.63% |
| 5.0 | +1.30% | 1.00% |

## データの作り方

`build_dataset.py` が青空文庫（新字新仮名の作品）から 1 文節ずつ切り出し、同じ読み・同じ品詞の同音異義語を候補として並べます。詳細はスクリプト冒頭のコメントを参照してください。

```
python3 -m venv venv; venv/bin/pip install sudachipy sudachidict_core
venv/bin/python build_dataset.py aozorabunko-dedupe-clean.jsonl.gz cases.tsv
```

入力は [globis-university/aozorabunko-clean](https://huggingface.co/datasets/globis-university/aozorabunko-clean) の `aozorabunko-dedupe-clean.jsonl.gz`（sha256 `3f41359c59b4bb1bf2d5692131463afc3f34a8208b987a563c1d60f9ab90d278`）です。

## 限界

- 候補の並び順はコーパス内の出現頻度で、実際の Mozc の順位ではありません。Mozc の第一候補が頻度順より賢い場合、実機での改善幅はこれより小さくなります。
- 青空文庫は古い文学作品が中心で、日常の入力（チャットや固有名詞）とは傾向が異なります。
- Zenz の学習データに青空文庫が含まれているかは確認できていません。含まれている場合、数値は実力より良く出ます。
- 表記ゆれ（終った／終わった など）は Sudachi の正規化形が同じものを同じ語として扱い、どちらも正解とみなします。

ライセンスはリポジトリの NOTICE を参照してください（CC BY 4.0、本文はパブリックドメイン）。

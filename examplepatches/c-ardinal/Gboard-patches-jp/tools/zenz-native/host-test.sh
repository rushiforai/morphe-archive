#!/usr/bin/env bash
# Builds the zenz scorer for the host, checks that the bundled model still picks the expected
# conversion in context (extensions/extension/native/zenz/test), and gates the rerank accuracy on the
# evaluation set in tools/zenz-eval. Run after tools/zenz-native/build.sh,
# which fetches the pinned llama.cpp checkout and the model this test reuses.
set -euo pipefail

root="$(cd "$(dirname "${BASH_SOURCE[0]}")/../.." && pwd)"
llama_dir="$root/build/zenz-native/llama.cpp"
model="$root/patches/src/main/resources/zenz-assets/zenz-v3.2-xsmall-q5_k_m.gguf"
for required in "$llama_dir/CMakeLists.txt" "$model"; do
  if [[ ! -f "$required" ]]; then
    echo "Missing $required: run tools/zenz-native/build.sh first" >&2
    exit 1
  fi
done

build_dir="$root/build/zenz-native/host"
cmake -S "$root/extensions/extension/native/zenz" -B "$build_dir" \
  -DCMAKE_BUILD_TYPE=Release \
  -DZENZ_BUILD_TESTS=ON \
  -DLLAMA_CPP_DIR="$llama_dir"
cmake --build "$build_dir" --parallel --target zenz_regression_test
"$build_dir/zenz_regression_test" "$model"

# Accuracy gate on the 3000-case evaluation set (tools/zenz-eval). MARGIN must match
# ZenzRerankPolicy.DEFAULT_MARGIN. Measured with it: +2.13% net, 3.63% harmed; the thresholds
# leave slack for llama.cpp / CPU differences.
cmake --build "$build_dir" --parallel --target zenz_eval
"$build_dir/zenz_eval" "$model" "$root/tools/zenz-eval/cases.tsv" 2.0 1.0 4.5 1.0 3.0

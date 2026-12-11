// Regression test for the zenz scorer on the host: for each case, the expected conversion must get
// the best score among Mozc-like candidates, given the left context. Run by tools/zenz-native/host-test.sh.
#include <cstdio>
#include <string>
#include <vector>

#include "zenz_core.h"

namespace {

const std::string kContextTag = "\xEE\xB8\x82";  // U+EE02
const std::string kInputTag = "\xEE\xB8\x80";    // U+EE00
const std::string kOutputTag = "\xEE\xB8\x81";   // U+EE01

struct Case {
    std::string context;
    std::string reading;  // katakana, as ZenzPrompt.build sends it
    std::vector<std::string> candidates;
    std::string expected;
};

}  // namespace

int main(int argc, char** argv) {
    if (argc < 2) {
        std::fprintf(stderr, "usage: %s model.gguf\n", argv[0]);
        return 2;
    }
    std::string error;
    gboardpatches::zenz::Engine* engine = gboardpatches::zenz::Engine::Create(argv[1], 2, &error);
    if (engine == nullptr) {
        std::fprintf(stderr, "model load failed: %s\n", error.c_str());
        return 1;
    }
    const std::vector<Case> cases = {
        {"雑誌に", "ノリマス", {"乗ります", "載ります", "海苔ます"}, "載ります"},
        {"車に", "ノリマス", {"載ります", "乗ります", "海苔ます"}, "乗ります"},
        {"有名な先生の", "コウエンニイク", {"公園に行く", "講演に行く", "後援に行く"}, "講演に行く"},
        {"", "キョウハイイテンキデスネ", {"京は良い天気ですね", "今日はいい天気ですね", "今日はいい転機ですね"},
         "今日はいい天気ですね"},
    };
    int failures = 0;
    for (const Case& test : cases) {
        const std::string prompt = kContextTag + test.context + kInputTag + test.reading + kOutputTag;
        const std::vector<float> scores = engine->Score(prompt, test.candidates);
        size_t best = 0;
        for (size_t i = 1; i < scores.size(); ++i) {
            if (scores[i] > scores[best]) best = i;
        }
        const bool ok = scores.size() == test.candidates.size() && test.candidates[best] == test.expected;
        std::printf("%s [%s|%s] best=%s expected=%s:", ok ? "PASS" : "FAIL", test.context.c_str(),
                    test.reading.c_str(), test.candidates[best].c_str(), test.expected.c_str());
        for (size_t i = 0; i < scores.size(); ++i) {
            std::printf(" %s=%.2f", test.candidates[i].c_str(), scores[i]);
        }
        std::printf("\n");
        if (!ok) ++failures;
    }
    delete engine;
    return failures == 0 ? 0 : 1;
}

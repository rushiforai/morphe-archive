// Evaluates zenz reranking on tools/zenz-eval/cases.tsv, using the same policy as
// ZenzRerankPolicy: the best-scoring candidate moves to the front when it beats the first one
// (the frequency-ordered stand-in for Mozc's choice) by at least the margin.
//
// usage: zenz_eval MODEL CASES MARGIN MIN_NET_GAIN MAX_HARM [REPORT_MARGINS...]
//   MIN_NET_GAIN: minimum (fixed - harmed) / cases, in percent
//   MAX_HARM:     maximum harmed / cases, in percent (harmed = first candidate was right, zenz moved
//                 a wrong one in front)
// Exit status 1 when the policy at MARGIN misses either threshold.
#include <chrono>
#include <cstdio>
#include <cstdlib>
#include <fstream>
#include <sstream>
#include <string>
#include <vector>

#include "zenz_core.h"

namespace {

const std::string kContextTag = "\xEE\xB8\x82";
const std::string kInputTag = "\xEE\xB8\x80";
const std::string kOutputTag = "\xEE\xB8\x81";

struct Case {
    std::string context;
    std::string reading;
    size_t correct = 0;
    std::vector<std::string> candidates;
    std::vector<int> variant;  // candidates of one group are spelling variants of one word
    std::vector<float> scores;

    bool Right(size_t chosen) const { return variant[chosen] == variant[correct]; }
};

std::vector<std::string> Split(const std::string& text, char separator) {
    std::vector<std::string> parts;
    std::string part;
    std::istringstream stream(text);
    while (std::getline(stream, part, separator)) parts.push_back(part);
    if (!text.empty() && text.back() == separator) parts.emplace_back();
    return parts;
}

struct Result {
    int correct = 0;
    int harmed = 0;
    int fixed = 0;
};

Result Apply(const std::vector<Case>& cases, float margin) {
    Result result;
    for (const Case& test : cases) {
        size_t best = 0;
        for (size_t i = 1; i < test.scores.size(); ++i) {
            if (test.scores[i] > test.scores[best]) best = i;
        }
        const size_t chosen = best != 0 && test.scores[best] - test.scores[0] >= margin ? best : 0;
        const bool baseline = test.Right(0);
        const bool now = test.Right(chosen);
        if (now) ++result.correct;
        if (baseline && !now) ++result.harmed;
        if (!baseline && now) ++result.fixed;
    }
    return result;
}

}  // namespace

int main(int argc, char** argv) {
    if (argc < 6) {
        std::fprintf(stderr, "usage: %s MODEL CASES MARGIN MIN_NET_GAIN MAX_HARM [REPORT_MARGINS...]\n", argv[0]);
        return 2;
    }
    const float margin = std::strtof(argv[3], nullptr);
    const double min_net_gain = std::strtod(argv[4], nullptr);
    const double max_harm = std::strtod(argv[5], nullptr);

    std::vector<Case> cases;
    std::ifstream input(argv[2]);
    std::string line;
    while (std::getline(input, line)) {
        if (line.empty() || line[0] == '#') continue;
        const std::vector<std::string> fields = Split(line, '\t');
        if (fields.size() != 5) {
            std::fprintf(stderr, "malformed line: %s\n", line.c_str());
            return 2;
        }
        Case test;
        test.context = fields[0];
        test.reading = fields[1];
        test.correct = static_cast<size_t>(std::strtoul(fields[2].c_str(), nullptr, 10));
        test.candidates = Split(fields[3], '|');
        for (const std::string& group : Split(fields[4], ',')) {
            test.variant.push_back(std::atoi(group.c_str()));
        }
        if (test.correct >= test.candidates.size() || test.variant.size() != test.candidates.size()) {
            std::fprintf(stderr, "bad answer index: %s\n", line.c_str());
            return 2;
        }
        cases.push_back(test);
    }
    if (cases.empty()) {
        std::fprintf(stderr, "no cases in %s\n", argv[2]);
        return 2;
    }

    std::string error;
    gboardpatches::zenz::Engine* engine = gboardpatches::zenz::Engine::Create(argv[1], 4, &error);
    if (engine == nullptr) {
        std::fprintf(stderr, "model load failed: %s\n", error.c_str());
        return 1;
    }
    const auto start = std::chrono::steady_clock::now();
    for (Case& test : cases) {
        test.scores = engine->Score(kContextTag + test.context + kInputTag + test.reading + kOutputTag,
                                    test.candidates);
    }
    const double seconds =
        std::chrono::duration<double>(std::chrono::steady_clock::now() - start).count();
    delete engine;

    const double n = static_cast<double>(cases.size());
    int baseline = 0;
    for (const Case& test : cases) baseline += test.Right(0) ? 1 : 0;
    std::printf("cases=%zu scoring=%.1fs (%.1f ms/case) baseline_top1=%.2f%%\n", cases.size(), seconds,
                1000.0 * seconds / n, 100.0 * baseline / n);
    std::vector<float> margins = {margin, 0.0f};
    for (int i = 6; i < argc; ++i) margins.push_back(std::strtof(argv[i], nullptr));
    for (float value : margins) {
        const Result result = Apply(cases, value);
        std::printf("margin=%.2f top1=%.2f%% fixed=%.2f%% harmed=%.2f%% net=%+.2f%%\n", value,
                    100.0 * result.correct / n, 100.0 * result.fixed / n, 100.0 * result.harmed / n,
                    100.0 * (result.fixed - result.harmed) / n);
    }
    if (const char* dump = std::getenv("ZENZ_EVAL_DUMP")) {
        std::FILE* out = std::fopen(dump, "w");
        for (const Case& test : cases) {
            std::fprintf(out, "%s\t%s\t%zu", test.context.c_str(), test.reading.c_str(), test.correct);
            for (size_t i = 0; i < test.candidates.size(); ++i) {
                std::fprintf(out, "\t%s=%d=%.2f", test.candidates[i].c_str(), test.variant[i], test.scores[i]);
            }
            std::fprintf(out, "\n");
        }
        std::fclose(out);
    }
    const Result result = Apply(cases, margin);
    const double net = 100.0 * (result.fixed - result.harmed) / n;
    const double harm = 100.0 * result.harmed / n;
    const bool ok = net >= min_net_gain && harm <= max_harm;
    std::printf("%s: margin %.2f net %+.2f%% (min %+.2f%%), harmed %.2f%% (max %.2f%%)\n", ok ? "PASS" : "FAIL",
                margin, net, min_net_gain, harm, max_harm);
    return ok ? 0 : 1;
}

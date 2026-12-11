#include "zenz_core.h"

#include <algorithm>
#include <cmath>
#include <cstdio>
#include <limits>

#include "llama.h"

// llama_batch / llama_decode are deprecated in favour of the batch_ext API but are kept by the
// pinned llama.cpp tag; they are the simplest way to evaluate several sequences in one pass.
#pragma GCC diagnostic ignored "-Wdeprecated-declarations"

namespace gboardpatches {
namespace zenz {
namespace {

// Each candidate is evaluated as its own sequence (prompt + candidate) in a single batch.
constexpr int kMaxSequences = 8;
constexpr int kSequenceTokens = 256;
constexpr float kNegativeInfinity = -std::numeric_limits<float>::infinity();

float LogSoftmaxAt(const float* logits, int n_vocab, int token) {
    float max = logits[0];
    for (int i = 1; i < n_vocab; ++i) max = std::max(max, logits[i]);
    double sum = 0;
    for (int i = 0; i < n_vocab; ++i) sum += std::exp(static_cast<double>(logits[i] - max));
    return logits[token] - max - static_cast<float>(std::log(sum));
}

void AddToken(llama_batch& batch, int token, int position, int sequence, bool wants_logits) {
    const int index = batch.n_tokens;
    batch.token[index] = token;
    batch.pos[index] = position;
    batch.n_seq_id[index] = 1;
    batch.seq_id[index][0] = sequence;
    batch.logits[index] = wants_logits;
    batch.n_tokens++;
}

}  // namespace

Engine* Engine::Create(const std::string& model_path, int n_threads, std::string* error) {
    static bool backend_ready = false;
    if (!backend_ready) {
        llama_backend_init();
        backend_ready = true;
    }
    llama_model_params model_params = llama_model_default_params();
    // zenz GGUFs name the "gpt2-small-japanese-char" pre-tokenizer, which upstream llama.cpp does
    // not know. Its vocabulary is per character (plus byte fallback), so the default
    // pre-tokenizer yields the same tokens as the original GPT2Tokenizer.
    static llama_model_kv_override overrides[2] = {};
    overrides[0].tag = LLAMA_KV_OVERRIDE_TYPE_STR;
    std::snprintf(overrides[0].key, sizeof(overrides[0].key), "%s", "tokenizer.ggml.pre");
    std::snprintf(overrides[0].val_str, sizeof(overrides[0].val_str), "%s", "default");
    overrides[1].key[0] = '\0';
    model_params.kv_overrides = overrides;

    llama_model* model = llama_model_load_from_file(model_path.c_str(), model_params);
    if (model == nullptr) {
        if (error != nullptr) *error = "failed to load " + model_path;
        return nullptr;
    }
    llama_context_params params = llama_context_default_params();
    params.n_ctx = kSequenceTokens * kMaxSequences;
    params.n_batch = kSequenceTokens * kMaxSequences;
    params.n_ubatch = kSequenceTokens * kMaxSequences;
    params.n_seq_max = kMaxSequences;
    params.n_threads = n_threads;
    params.n_threads_batch = n_threads;
    params.kv_unified = true;
    params.no_perf = true;
    llama_context* context = llama_init_from_model(model, params);
    if (context == nullptr) {
        llama_model_free(model);
        if (error != nullptr) *error = "failed to create the llama context";
        return nullptr;
    }
    return new Engine(model, context);
}

Engine::Engine(llama_model* model, llama_context* context)
    : model_(model), context_(context), end_token_(-1) {
    end_token_ = FindEndToken();
}

Engine::~Engine() {
    llama_free(context_);
    llama_model_free(model_);
}

int Engine::FindEndToken() const {
    // The GGUF metadata names <s> as EOS, but zenz ends every output with </s>.
    const llama_vocab* vocab = llama_model_get_vocab(model_);
    const int n_vocab = llama_vocab_n_tokens(vocab);
    for (int i = 0; i < n_vocab; ++i) {
        if (std::string(llama_vocab_get_text(vocab, i)) == "</s>") return i;
    }
    return llama_vocab_eos(vocab);
}

std::vector<int> Engine::Tokenize(const std::string& text) const {
    const llama_vocab* vocab = llama_model_get_vocab(model_);
    std::vector<llama_token> tokens(text.size() + 8);
    int count = llama_tokenize(vocab, text.data(), static_cast<int>(text.size()), tokens.data(),
                               static_cast<int>(tokens.size()), false, false);
    if (count < 0) {
        tokens.resize(static_cast<size_t>(-count));
        count = llama_tokenize(vocab, text.data(), static_cast<int>(text.size()), tokens.data(),
                               static_cast<int>(tokens.size()), false, false);
    }
    tokens.resize(static_cast<size_t>(std::max(count, 0)));
    return std::vector<int>(tokens.begin(), tokens.end());
}

std::vector<float> Engine::Score(const std::string& prompt, const std::vector<std::string>& candidates) {
    std::vector<float> scores(candidates.size(), kNegativeInfinity);
    const std::vector<int> prefix = Tokenize(prompt);
    if (prefix.empty()) return scores;
    const int n_vocab = llama_vocab_n_tokens(llama_model_get_vocab(model_));

    for (size_t start = 0; start < candidates.size(); start += kMaxSequences) {
        const size_t end = std::min(candidates.size(), start + kMaxSequences);
        llama_memory_clear(llama_get_memory(context_), true);
        llama_batch batch = llama_batch_init(kSequenceTokens * kMaxSequences, 0, 1);
        std::vector<size_t> indexes;
        std::vector<std::vector<int>> outputs;
        std::vector<std::vector<int>> rows;
        for (size_t c = start; c < end; ++c) {
            std::vector<int> output = Tokenize(candidates[c]);
            if (output.empty()) continue;
            output.push_back(end_token_);
            if (prefix.size() + output.size() > static_cast<size_t>(kSequenceTokens)) continue;
            const int sequence = static_cast<int>(indexes.size());
            std::vector<int> logit_rows;
            int position = 0;
            for (size_t i = 0; i < prefix.size(); ++i) {
                const bool last = i + 1 == prefix.size();
                if (last) logit_rows.push_back(batch.n_tokens);
                AddToken(batch, prefix[i], position++, sequence, last);
            }
            for (size_t i = 0; i + 1 < output.size(); ++i) {
                logit_rows.push_back(batch.n_tokens);
                AddToken(batch, output[i], position++, sequence, true);
            }
            indexes.push_back(c);
            outputs.push_back(output);
            rows.push_back(logit_rows);
        }
        if (batch.n_tokens > 0 && llama_decode(context_, batch) == 0) {
            for (size_t k = 0; k < indexes.size(); ++k) {
                double total = 0;
                for (size_t i = 0; i < outputs[k].size(); ++i) {
                    const float* logits = llama_get_logits_ith(context_, rows[k][i]);
                    total += LogSoftmaxAt(logits, n_vocab, outputs[k][i]);
                }
                scores[indexes[k]] = static_cast<float>(total);
            }
        }
        llama_batch_free(batch);
    }
    return scores;
}

std::string Engine::Generate(const std::string& prompt, int max_tokens) {
    const llama_vocab* vocab = llama_model_get_vocab(model_);
    const int n_vocab = llama_vocab_n_tokens(vocab);
    const std::vector<int> tokens = Tokenize(prompt);
    if (tokens.empty() || static_cast<int>(tokens.size()) + max_tokens > kSequenceTokens) return "";
    llama_memory_clear(llama_get_memory(context_), true);
    llama_batch batch = llama_batch_init(kSequenceTokens, 0, 1);
    for (size_t i = 0; i < tokens.size(); ++i) {
        AddToken(batch, tokens[i], static_cast<int>(i), 0, i + 1 == tokens.size());
    }
    std::string result;
    int position = static_cast<int>(tokens.size());
    for (int step = 0; step < max_tokens; ++step) {
        if (llama_decode(context_, batch) != 0) break;
        const float* logits = llama_get_logits_ith(context_, batch.n_tokens - 1);
        int best = 0;
        for (int i = 1; i < n_vocab; ++i) {
            if (logits[i] > logits[best]) best = i;
        }
        if (best == end_token_) break;
        char piece[64];
        const int length = llama_token_to_piece(vocab, best, piece, sizeof(piece), 0, false);
        if (length > 0) result.append(piece, static_cast<size_t>(length));
        batch.n_tokens = 0;
        AddToken(batch, best, position++, 0, true);
    }
    llama_batch_free(batch);
    return result;
}

}  // namespace zenz
}  // namespace gboardpatches

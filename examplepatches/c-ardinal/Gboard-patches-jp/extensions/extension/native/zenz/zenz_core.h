// Scores kana-kanji conversion candidates with a zenz GGUF model (GPT-2) through llama.cpp.
#pragma once

#include <string>
#include <vector>

struct llama_model;
struct llama_context;

namespace gboardpatches {
namespace zenz {

class Engine {
public:
    /** Loads the model; returns null and fills error on failure. */
    static Engine* Create(const std::string& model_path, int n_threads, std::string* error);
    ~Engine();

    Engine(const Engine&) = delete;
    Engine& operator=(const Engine&) = delete;

    /**
     * Log-probability of each candidate followed by the end token, given the prompt
     * (U+EE02 left context U+EE00 reading U+EE01). -inf when a candidate cannot be scored.
     */
    std::vector<float> Score(const std::string& prompt, const std::vector<std::string>& candidates);

    /** Greedy output after the prompt, up to max_tokens or the end token. */
    std::string Generate(const std::string& prompt, int max_tokens);

private:
    Engine(llama_model* model, llama_context* context);
    std::vector<int> Tokenize(const std::string& text) const;
    int FindEndToken() const;

    llama_model* model_;
    llama_context* context_;
    int end_token_;
};

}  // namespace zenz
}  // namespace gboardpatches

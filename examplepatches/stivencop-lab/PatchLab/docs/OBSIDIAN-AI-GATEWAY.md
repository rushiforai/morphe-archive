# PatchLab AI Gateway, Semantic Search & Vault RAG

- **Providers:** OpenAI-compatible, Anthropic Messages API, Google Gemini, OpenRouter, Ollama, LM Studio, llama.cpp server, custom HTTPS endpoints.
- **Security:** API keys stored exclusively in Android Keystore (`PatchLabKeystore`), injected natively in Java via `{{SECRET:...}}` placeholders — never exposed to community plugins or logs.
- **RAG Engine:** Heading/paragraph chunking, hybrid BM25/TF-IDF + remote embeddings, token budget enforcement, clickable `[[wikilink]]` citations, and automatic exclusion of `#private` and `patchlab-exclude: true` notes (verified in `UT-05`).
- **Benchmarks:** 1,000 notes indexed in 75ms (search 11ms); 10,000 notes indexed in 490ms (search 47ms).

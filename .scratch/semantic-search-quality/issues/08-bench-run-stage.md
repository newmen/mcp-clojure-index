# 08: Bench: the run stage

**What to build:** the run stage runs every query of the tasks file through every configuration via the search run parameters, and writes one rankings file per configuration (top 10 per channel and final, with scores). Configurations: embedding model {`bge-m3`, `qwen3-embedding:0.6b`, `qwen3-embedding:4b`, with its query instruction} × {dense, lexical, fused, fused + reranker}. The lexical variants and weights (1.0, 0.7, 0.5, 0.3) are crossed only with a model named on the command line. Each model is embedded into a collection and cache directory of the bench, never the server's.

**Blocked by:** 03, 04, 06, 07

**Status:** ready-for-agent

- [ ] A run on `multilingual_project` writes one file per configuration with a ranking for every query
- [ ] The server's collection is untouched by a bench run
- [ ] A second run reuses the bench's embeddings (no re-embedding of unchanged units)
- [ ] A subset of configurations can be selected, so one model can be run alone
- [ ] Whether the expected unit reached the pool (`:search/top-k`) is recordable from the output

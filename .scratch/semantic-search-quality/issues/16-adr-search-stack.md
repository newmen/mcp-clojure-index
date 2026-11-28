# 16: ADR-0012: search stack, embedding model, lexical variant, weight

**What to build:** an ADR in the style of ADR-0008 with the measured table (model × lexical variant × reranker × weight, top-3, nDCG@5, in-pool) and the decisions: stay on Ollama + `llama-server` unless sparse clearly wins; the embedding model; the lexical variant; the default lexical weight. It says `:search/min-relevance` must be re-measured if the model or reranker changes. The corpus is described only as "a private project, N Search units, language mix".

**Blocked by:** 15

**Status:** ready-for-agent

- [ ] Every decision cites its number from the report
- [ ] No name, docstring or query of the private project appears
- [ ] If sparse wins, the ADR says so and names a follow-up spec instead of adopting it here

# 03: Search run parameters (prefactor)

**What to build:** semantic search takes an explicit set of run parameters: embedding model, optional query instruction, channels, weight per channel, rerank on/off, pool size, lexical word normalizer. It returns the final ranking and every channel's ranking. The server builds the parameters from its configuration, so no answer changes. This is the seam the bench and the later tickets use.

**Blocked by:** None (can start immediately)

**Status:** ready-for-agent

- [ ] Parameters built from the default configuration give exactly the ranking `semantic_search` shows today (existing tool tests green, case 12 integration green)
- [ ] The result carries the dense, lexical and fused rankings and, when reranked, the reranked one
- [ ] A run with only the dense channel, or only the lexical one, returns that channel's order
- [ ] A run with reranking off returns the fused order

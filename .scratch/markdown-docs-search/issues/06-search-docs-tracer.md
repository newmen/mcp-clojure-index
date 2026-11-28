# 06: `search_docs`, first end-to-end version

**What to build:** a new tool `search_docs` (`query` required, `limit`, `offset`) searches Document sections through the search run parameters: dense from the documentation's collection, lexical over chain of headings and text, weighted fusion, the reranker. It answers one Compact line per section: `path:first-last  heading › chain  first sentence`. It shows the stale note while embeddings are pending, answers that it is unavailable without Qdrant or Ollama (ADR-0003), and its description says when to use it instead of `semantic_search`, that the ranges are for reading the lines directly, and the freshness guarantee.

**Blocked by:** 05, .scratch/semantic-search-quality/issues/03 (search run parameters)

**Status:** ready-for-agent

- [ ] With faked Ollama and Qdrant, a query returns the expected section lines with exact ranges
- [ ] Unavailable and stale answers match `semantic_search`'s wording
- [ ] The tool definitions tests cover the new tool (required fields, freshness statement)
- [ ] `semantic_search` answers are unchanged

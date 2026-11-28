# 10: Search exclusions and the confidence note for documentation

**What to build:** `:search/exclude` (Search exclusions) keeps Markdown files out of `search_docs` as it keeps code out of `semantic_search`, without them being checked or reported stale. When the best relevance is below `:search/min-relevance`, the answer starts with the same "no confident matches" note as `semantic_search`.

**Blocked by:** 06

**Status:** ready-for-agent

- [ ] A file under a Search exclusion is never a hit and never counted stale
- [ ] A weak best hit gets the note before the hits; a strong one does not

# 18: Query instruction in the product (only if ADR-0012 adopts `qwen3-embedding`)

**What to build:** a Cold key `:ollama/query-instruction` (nil by default, so `bge-m3` is unaffected) fed into the run parameters of ticket 06; the vector size probe and Search unit embedding take the document path. If ADR-0012 keeps `bge-m3`, this ticket is closed as `wontfix`.

**Blocked by:** 16

**Status:** ready-for-agent

- [ ] With the key set, `semantic_search` queries are embedded with the instruction; Search units are not
- [ ] A changed value is reported as needing a restart, like other Cold keys
- [ ] With nil every answer is unchanged

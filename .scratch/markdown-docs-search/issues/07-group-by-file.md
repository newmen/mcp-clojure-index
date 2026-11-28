# 07: Group hits by file

**What to build:** the answer of `search_docs` lists files ordered by their best section: the path on its own line, the best section's line under it, then one `+N in this file: a-b, c-d` line for the file's other matching sections (above the relevance floor, or in the pool without a reranker). `limit` (default 10) and `offset` count files, within the Output budget, with the usual Truncation note.

**Blocked by:** 06

**Status:** ready-for-agent

- [ ] Three matching sections of one file and one of another give two file groups, the first with `+2 in this file`
- [ ] Paging by `offset` continues with the next file
- [ ] The answer never exceeds the Output budget

# 08: `path` filter

**What to build:** an optional `path` parameter of `search_docs`, a prefix of a directory or file relative to the project root, keeps only Document sections of files under it.

**Blocked by:** 06

**Status:** ready-for-agent

- [ ] `path: "docs/adr"` returns only ADR sections; a file path returns only that file's sections
- [ ] A prefix that matches no file answers that no Markdown file is under it
- [ ] The filter applies before the pool is cut to `:search/top-k`, so recall inside the prefix is not lost

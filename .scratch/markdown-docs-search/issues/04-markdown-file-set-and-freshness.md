# 04: Markdown file set and freshness

**What to build:** the server knows every `*.md` file under the project root not excluded by `:index/exclude`, `.scratch/` included, and keeps their Document sections in memory. Before every answer, files added, changed (by mtime) or removed since the last answer are re-sectioned, like code files (ADR-0005).

**Blocked by:** 01, 03

**Status:** ready-for-agent

- [ ] Files under `.scratch/` are included; files under an `:index/exclude` pattern are not
- [ ] An edited, added or deleted Markdown file is reflected in the next answer's sections
- [ ] Unchanged files are not re-read
- [ ] The precise tools' answers and timings for code are not affected

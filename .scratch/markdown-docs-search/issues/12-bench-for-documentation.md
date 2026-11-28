# 12: Bench for documentation

**What to build:** the bench of spec `semantic-search-quality` measures `search_docs`: Document sections as a unit kind in export, run, pool and report; tasks may have several needed sections; the report adds recall (share of needed sections that reach the answer) and tokens per task for the compact answer, for `text: true`, and for grep plus reads (as ADR-0009 measures them).

**Blocked by:** .scratch/semantic-search-quality/issues/10 (bench report), 09

**Status:** ready-for-agent

- [ ] A run on the fixture of ticket 11 produces recall and token numbers
- [ ] Code tasks are measured exactly as before

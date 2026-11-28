# 10: Bench: the report stage

**What to build:** the report stage computes per configuration, overall and per language class: top-1/3/5/10 of the first needed unit, mean reciprocal rank, nDCG@5 (needed = 2, close = 1, miss = 0), and the share of tasks whose needed unit reached the pool. It writes a Markdown report into the workspace, and lists ungraded units that block a metric.

**Blocked by:** 09

**Status:** ready-for-agent

- [ ] Metrics match hand-computed values on a small synthetic grades file
- [ ] A task with ungraded pooled units is reported as incomplete, not scored as a miss
- [ ] The report names no unit in its aggregate tables, so its tables can be copied to an ADR

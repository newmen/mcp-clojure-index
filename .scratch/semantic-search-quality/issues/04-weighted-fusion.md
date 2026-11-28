# 04: Weighted fusion and `:search/lexical-weight`

**What to build:** reciprocal rank fusion adds `weight / (k + rank)` per channel. The lexical weight is the Hot key `:search/lexical-weight` (non-negative number, default 1.0, validated by the config spec). The dense weight is fixed at 1.0.

**Blocked by:** 03

**Status:** ready-for-agent

- [ ] With weight 1.0 every answer is unchanged
- [ ] With weight 0 a Search unit found only by the lexical channel is not among the hits
- [ ] A changed value in the Project config applies from the next answer
- [ ] A negative or non-numeric value is rejected like other invalid settings

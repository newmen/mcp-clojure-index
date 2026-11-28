# 17: Apply the defaults ADR-0012 chose

**What to build:** the default `:search/lexical-weight` becomes the measured value; the chosen lexical variant (if any) becomes the default normalizer and its library a product dependency; the default embedding model changes if the ADR says so, with the READMEs and `config.edn` updated.

**Blocked by:** 16

**Status:** ready-for-agent

- [ ] Defaults match ADR-0012
- [ ] Tests that pinned the old defaults are updated with the ADR as the reason
- [ ] The `^:integration` case 12 and case 9 tests pass

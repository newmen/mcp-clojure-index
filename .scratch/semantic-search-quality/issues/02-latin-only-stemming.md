# 02: Latin suffix stemming for Latin-script words only

**What to build:** the suffixes `ing/ed/es/s` and the minimum stem length apply only to Latin-script words; Cyrillic words stay whole. English behaviour is unchanged.

**Blocked by:** 01

**Status:** ready-for-agent

- [ ] Latin words stem exactly as before (existing tests green)
- [ ] Cyrillic words are not changed: `присел` and `пересел`, `выдачу` and `выдача` stay distinct terms
- [ ] A Cyrillic word ending in `с` or `ес` is not cut
- [ ] The `^:integration` case 12 test does not regress

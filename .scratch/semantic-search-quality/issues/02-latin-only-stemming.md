# 02: Latin suffix stemming for Latin-script words only

**What to build:** the suffixes `ing/ed/es/s` and the minimum stem length apply only to Latin-script words; Cyrillic words stay whole. English behaviour is unchanged.

**Blocked by:** 01

**Status:** resolved

- [x] Latin words stem exactly as before (existing tests green)
- [x] Cyrillic words are not changed: `присел` and `пересел`, `выдачу` and `выдача` stay distinct terms
- [x] A Cyrillic word ending in `с` or `ес` is not cut
- [x] The `^:integration` case 12 test does not regress

**Note:** the suffixes are ASCII, so pure Cyrillic words were never cut; the two Cyrillic criteria are guards. The change in behaviour is for mixed-script tokens (`бизнесs`), covered by `suffix-rules-apply-to-latin-words-only`. Case 12 was run against Ollama after the review fixes and passes.

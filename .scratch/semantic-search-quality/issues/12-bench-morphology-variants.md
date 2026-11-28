# 12: Bench: morphology variants

**What to build:** the bench can run the lexical channel with a light Russian stemmer, a Snowball Russian stemmer and a dictionary lemmatizer (Lucene analysis and morfologik with a Russian dictionary as dev-only dependencies), each applied to Cyrillic words only, and includes them in the lexical-variant part of the matrix.

**Blocked by:** 05, 08

**Status:** ready-for-agent

- [ ] Each variant maps `выдачу`/`выдача` (and `должникам`/`должник`) to one term
- [ ] Latin words go through the default rule under every variant
- [ ] The product's dependencies (uberjar) do not change

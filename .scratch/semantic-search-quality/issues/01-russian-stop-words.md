# 01: Russian stop words in the lexical channel

**What to build:** the lexical channel of `semantic_search` ignores Russian function words (the Snowball Russian list, see the spec's Further Notes) as it ignores English ones, so `для`, `при`, `если` in a query or a Description never make a Search unit match.

**Blocked by:** None (can start immediately)

**Status:** ready-for-agent

- [ ] A query made only of Russian stop words finds no lexical match
- [ ] A Russian stop word in a Description does not add to a unit's lexical score
- [ ] Every existing lexical and `semantic_search` test passes unchanged

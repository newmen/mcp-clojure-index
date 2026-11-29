# 01: Russian stop words in the lexical channel

**What to build:** the lexical channel of `semantic_search` ignores Russian function words (the Snowball Russian list, see the spec's Further Notes) as it ignores English ones, so `для`, `при`, `если` in a query or a Description never make a Search unit match.

**Blocked by:** None (can start immediately)

**Status:** resolved

- [x] A query made only of Russian stop words finds no lexical match
- [x] A Russian stop word in a Description does not add to a unit's lexical score
- [x] A stop word spelled with `ё` (`её`, `ещё`, `всё`) is dropped like its `е` form in the list; `ё` and `е` match each other
- [x] Every existing lexical and `semantic_search` test passes unchanged

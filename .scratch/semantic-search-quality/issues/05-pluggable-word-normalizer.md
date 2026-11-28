# 05: Pluggable word normalizer in the lexical channel

**What to build:** the lexical channel takes its word normalizer from the run parameters. The default is the rule of ticket 02. Another normalizer, such as a Russian stemmer passed by the bench, changes which words match.

**Blocked by:** 02, 03

**Status:** ready-for-agent

- [ ] With the default normalizer every answer is unchanged
- [ ] A test normalizer that maps two different words to one term makes a query with one find a unit with the other
- [ ] Stop words are removed before normalization, as now

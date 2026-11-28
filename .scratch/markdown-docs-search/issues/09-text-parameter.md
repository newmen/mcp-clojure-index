# 09: `text: true`

**What to build:** with `text: true`, each shown section's text follows its line in the answer, cut by the Output budget with the Truncation note and `offset`. The parameter's description tells the agent to use it when it will read the hits anyway, and that the text is cut by the Output budget.

**Blocked by:** 07

**Status:** ready-for-agent

- [ ] Without `text`, answers are unchanged
- [ ] With it, the best section of each shown file carries its full text when it fits
- [ ] A text that does not fit ends with a Truncation note that pages correctly

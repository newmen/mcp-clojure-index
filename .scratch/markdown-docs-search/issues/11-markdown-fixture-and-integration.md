# 11: Markdown fixture and integration test

**What to build:** a small fixture project of Russian and English Markdown documents (a glossary, a couple of ADRs, a spec with a long section, a roadmap mentioning the same topic) and an `^:integration` test: for a handful of Russian, English and mixed queries the expected sections are in the top 3, and a topic spread over several files brings each of them as its own group.

**Blocked by:** 07

**Status:** ready-for-agent

- [ ] The test passes with the default models and reranker
- [ ] The fixture includes a fenced block with `#` lines and a long heading-less section

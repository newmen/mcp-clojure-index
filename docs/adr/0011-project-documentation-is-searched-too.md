# Project documentation is searched too, by the same server

ADR-0001 scopes the server to Clojure code, but an agent also spends tokens finding knowledge in the project's Markdown (ADRs, glossary, specs and issues under `.scratch/`): it greps, opens whole files and greps again. The server now indexes every `*.md` file of the project as Document sections and answers `search_docs`, with the same freshness check before every answer (ADR-0005), the same embedding model, reranker and lexical channel, the same Project config and Search exclusions. The goal of ADR-0001 is unchanged and now covers documentation: an answer smaller than grep plus reads, and more precise.

## Considered options

- **markdex** (a separate Markdown search service, dense + sparse `bge-m3` with a cross-encoder) was the trigger. It ingests on request and does not notice edits, needs a Python sidecar and Docker, and would be a second MCP server with its own index of the same repository. Adding live re-indexing to it means rebuilding what this server already has.
- **Mixing Document sections into `semantic_search`** was rejected: prose of ADRs would crowd out code in "where is this done" answers and the other way round. Two tools, one index of the project.

## Consequences

- One new tool, `search_docs`: a Compact answer of `path:first-last`, the chain of headings and the first sentence; the agent reads the lines itself, or asks for the sections' text with `text: true` (within the Output budget) when it will read the hits anyway. No outline tool (`rg -n '^#'` already gives it) and no agent memory (knowledge is the Markdown on disk; a file the agent writes is searchable from the next answer).
- Without Qdrant or Ollama `search_docs` answers that it is unavailable, as `semantic_search` does (ADR-0003); there is no lexical-only mode.
- Document sections live in their own Qdrant collection, named after the code's: the two tools never search together, and a change of sectioning rebuilds only the documentation.
- `.scratch/` is indexed by default: specs and issues are the project's decision history, which is what agents grep for.
- Sections follow the heading structure: a short document or section stays whole with its subsections, a long one splits on its shallowest headings, a long section without headings splits on paragraph boundaries.

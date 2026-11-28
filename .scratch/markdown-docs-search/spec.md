# Spec: `search_docs`, semantic search over the project's Markdown

Status: ready-for-agent

Blocked by: `.scratch/semantic-search-quality` (ADR-0012 decides the embedding model, the lexical variant and the fusion weight this tool uses).

## Problem Statement

A project's knowledge lives in its Markdown as much as in its code: the glossary, ADRs, architecture and roadmap notes, specs and issues under `.scratch/`. To find what was decided about a topic, an agent greps with `rg`, opens whole files to see the context of a hit, and greps again with other words. That is several rounds and many tokens, and the grep's words must match the document's words.

The same knowledge appears in several forms: a paragraph of the architecture note, a line of the roadmap, a spec that settles the question, an ADR that records it. An agent needs all of them, not three fragments of the longest one.

Separate services such as markdex index Markdown semantically. But they ingest on request and do not notice edits, they need their own stack, and they would be a second MCP server holding a second index of the same repository. ADR-0011 extends this server's purpose to the project's documentation.

## Solution

The server indexes every `*.md` file of the project as Document sections and answers a new tool, `search_docs`. It is kept fresh like the code: files changed since the last answer are re-read before every answer. It searches with the same models, the same channels, the same reranker, the same Project config and the same Search exclusions as `semantic_search`.

Its answer is compact and grouped by file. The best section of each file comes with its line range, chain of headings and first sentence, so the agent sees every document that covers the topic and reads exactly the lines it needs. On request (`text: true`) the answer carries the sections' text.

## User Stories

1. As an agent, I want to search the project's Markdown by meaning, so that I find the decision about a topic without guessing the document's words.
2. As an agent, I want each hit as `path:first-last`, so that I read exactly the section's lines with my own read tool and never a whole file.
3. As an agent, I want each hit to show the chain of headings above the section, so that I know where it sits (an ADR's "Consequences", a spec's "Out of Scope") without opening it.
4. As an agent, I want each hit's first sentence, so that I can tell whether to read it.
5. As an agent, I want hits grouped by file with the path once, so that the answer is short and the path tells me what kind of document it is (ADR, roadmap, spec, issue).
6. As an agent, I want the best section of each file shown and the file's other matching sections collapsed into one `+N in this file: a-b, c-d` line, so that one long spec cannot take every slot and the architecture note, the roadmap and the ADR all reach me.
7. As an agent, I want every file above the relevance floor, up to about 10 files and within the Output budget, so that I get all the forms of the knowledge and not a fixed few.
8. As an agent, I want `limit` and `offset` paging and a Truncation note, as in the other tools, so that I can get the rest.
9. As an agent, I want `text: true` to return the shown sections' text under their lines, so that when I will read the hits anyway I save the extra reads.
10. As an agent, I want the tool description to tell me when `text: true` pays off and that the text is cut by the Output budget, so that I use it deliberately.
11. As an agent, I want an optional `path` prefix (a directory or a file), so that I can search only the ADRs or only one spec.
12. As an agent, I want edits to Markdown files visible in the next answer, so that a section I or another agent just wrote is searchable at once.
13. As an agent, I want a note when some files' embeddings are still being computed, so that I know a missing hit may be pending, as with `semantic_search`.
14. As an agent, I want a "no confident matches" note when the best hit is weak, so that I rephrase instead of opening random sections.
15. As an agent, I want `search_docs` to say it is unavailable when Qdrant or Ollama is down, so that I fall back to `rg` knowingly.
16. As an agent, I want the tool description to say when to use `search_docs` and when `semantic_search`, so that I look for decisions in documents and for code in code.
17. As an agent, I want a short document to come back as one section, so that a short ADR is found and read whole.
18. As an agent, I want a long document split along its own headings, so that each hit is a coherent part and not an arbitrary window.
19. As an agent, I want a long section without subheadings split between paragraphs, lists, tables or code blocks, never mid-word or mid-block, so that every hit reads as text.
20. As an agent, I want `#` lines inside code blocks not taken as headings, so that shell comments in examples do not break the structure.
21. As an agent, I want the text before a document's first heading to be a section titled by the file's name, so that front matter and introductions are searchable.
22. As a project maintainer, I want `.scratch/` searched by default, so that the history of specs and issues is what agents find.
23. As a project maintainer, I want `:index/exclude` and `:search/exclude` to keep paths out of `search_docs` too, so that one setting controls both searches.
24. As a project maintainer, I want no new setting needed to enable documentation search, so that it works on every project the server already indexes.
25. As a project maintainer, I want changing the sectioning to rebuild only the documentation's collection, so that the code's thousands of Search units are not re-embedded.
26. As a project maintainer, I want a model change to rebuild both collections, as today for code, so that vectors of different models never mix.
27. As the owner, I want `search_docs` measured on the same bench as `semantic_search`, with tasks about my private project's documentation, so that its quality is a number.
28. As the owner, I want the bench to measure recall (how many of the needed sections reach the answer), not only the rank of the first, so that the "several forms of the same knowledge" need is checked.
29. As the owner, I want the tokens per task measured for the compact answer, for `text: true`, and for grep plus reads (ADR-0009), so that the saving is proved.
30. As an agent, I want `semantic_search` answers unchanged, so that adding documentation does not crowd code out of code answers.

## Implementation Decisions

- **Document sections** are built by a pure function from a file's text. It walks ATX headings, ignoring lines inside fenced code blocks; the closing fence must match the opening one.
  - A document or heading range of at most 2000 characters is one section, together with its subheadings.
  - A longer range splits on the shallowest heading level present inside it, recursively.
  - The text before the first child heading stays a section of its parent's heading.
  - A long range without headings splits into consecutive pieces at block boundaries: blank-line paragraphs, whole lists, whole tables, whole fenced blocks. A single block longer than the limit splits at line boundaries.
  - Text before the first heading of a file is a section titled by the file name.
  - Every section has a file, a first and a last line, the chain of headings above it, and its text.
  - The text embedded and the text the lexical channel and reranker see are the chain of headings followed by the section's text.
  - This follows markdex's splitter, but splits windows at block boundaries instead of character offsets and adds no overlap. It also adds line ranges and drops deduplication and token counting.
- **File set**: every `*.md` under the project root not excluded by `:index/exclude`. `.scratch/` is included. `:search/exclude` (the Search exclusions) applies to Document sections as to Search units.
- **Freshness**: the same mtime check before every answer as for code (ADR-0005). Added, changed and removed Markdown files are re-sectioned at once. Their embeddings are recomputed in the background, with the same "stale for N files" note as `semantic_search`.
- **Storage**: a separate Qdrant collection, its name derived from `:qdrant/collection` (no new key). It has its own payload format version, so a sectioning change rebuilds only this collection. It records the embedding model like the code collection and is rebuilt on a model change. The embedding cache is shared per model.
- **Retrieval**: the same pipeline as `semantic_search`: dense candidates, lexical candidates over heading chain and text, weighted fusion with the weight ADR-0012 sets, the same reranker, the same `:search/top-k`. The relevance floor starts as `:search/min-relevance`. If the bench shows documentation needs another value, a separate Hot key is added then.
- **Diversity and grouping**:
  - ranking is by section;
  - the answer shows files ordered by their best section;
  - under each file comes its best section's line, then one line listing the file's other matching sections' ranges;
  - "matching" means above the relevance floor, or within the pool when no reranker runs;
  - the default `limit` counts files (10), within the Output budget.
- **Answer line**: `path` on its own line, then `first-last  heading › chain  first sentence`. With `text: true` the section's text follows its line. The text is cut to the Output budget with the usual Truncation note and `offset`.
- **Parameters**:
  - `query` is required;
  - `path` is an optional prefix of a directory or file relative to the project root;
  - `text` is an optional boolean, false by default;
  - `limit` and `offset` work as in the other tools.
- **Unavailable**: without Qdrant or Ollama the tool answers that it is unavailable, like `semantic_search` (ADR-0003); there is no lexical-only mode. A lost or emptied collection marks every Markdown file stale, as for code.
- **Tool description**:
  - when to use it (decisions, conventions, specs, history) and when to use `semantic_search` (where something is done in code);
  - that line ranges are for reading the section directly;
  - when `text: true` pays off;
  - the freshness guarantee.
- **Vocabulary**: Document section (GLOSSARY.md). ADR-0011 records the scope decision.

## Testing Decisions

- Good tests check what the agent receives: sections' ranges and headings, the answer's lines and notes. They do not check how sections are stored.
- The section builder, through its pure function, with Markdown strings in the test, as Search units are tested today:
  - a short document is one section;
  - long documents split on the shallowest headings;
  - parent intro text;
  - paragraph, list, table and fence windows;
  - `#` inside fences;
  - text before the first heading;
  - correct first and last lines;
  - Cyrillic headings.
- `search_docs` through the tool, with the faked Ollama and Qdrant of the `semantic_search` tool tests:
  - grouping and the `+N in this file` line;
  - ordering of files;
  - `path` filtering;
  - `text: true` within the Output budget and paging;
  - the confidence note;
  - the stale note;
  - the unavailable answer;
  - Search exclusions and `:index/exclude`;
  - an edited file visible in the next answer;
  - `semantic_search` answers unaffected.
- The tool definitions tests cover the new tool's required fields and the freshness statement in its description.
- An `^:integration` test on a new small fixture of Russian and English Markdown documents: expected sections reach the top 3 for a handful of queries, as case 12 does for code.
- Acceptance on the private project is a bench run with documentation tasks (spec `semantic-search-quality`). It measures recall of needed sections, the rank of the first needed section, and tokens per task (compact, `text: true`, grep plus reads). The numbers go into the closing ticket, as aggregates only.

## Out of Scope

- Mixing Document sections into `semantic_search`.
- A document outline tool (`rg -n '^#'` gives it), and a tool that returns a section by line (the answer's range plus the agent's read tool does that).
- Agent memory (remember/forget): knowledge is the Markdown on disk.
- A lexical-only mode without Qdrant and Ollama.
- Setext headings, HTML blocks as structure, and other formats (AsciiDoc, Org).
- Sparse vectors, unless ADR-0012 adopts them for both searches.
- Markdown outside the project root.

## Further Notes

- The trigger was markdex (dense + sparse `bge-m3`, H1 topics split recursively, windows with overlap, breadcrumb prefixed to the embedded text). Its MCP tools are `search` with `expand`, `list_collections`, `list_headings` and memory tools. Only search maps onto this server (ADR-0011).
- The private project used for acceptance has about 25 Markdown documents outside `.scratch/` and about 300 inside it. In this repository it is named only as "a private project".

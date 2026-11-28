# Spec: measuring and improving semantic search quality on a real corpus

Status: ready-for-agent

## Problem Statement

`semantic_search` was tuned on two fixtures: `semantic_project` and `multilingual_project` (40 Search units with Russian docstrings). Both have fewer Search units than `:search/top-k`, so with a reranker running every unit is reordered and the fixtures cannot tell the embedding models or the channels apart. On a real project of thousands of Search units only a few percent reach the reranker, and which ones do is decided by the vector channel, the lexical channel and their fusion. Nobody has measured that.

Open questions came from an outside analysis (see Further Notes) and from the markdex project, which uses `bge-m3` dense and sparse vectors on a Python/torch stack:

- Would sparse `bge-m3` beat our lexical channel? Is it worth a Python sidecar?
- Would `qwen3-embedding` (0.6b, 4b) beat `bge-m3`?
- The lexical channel is English-only: English stop words, Latin suffixes `ing/ed/es/s`, also applied to Cyrillic words. Would Russian morphology help, or would it add noise?
- Fusion is unweighted reciprocal rank fusion. On `multilingual_project` dense alone has the expected Definition in the top 3 for 12 of 12 queries, fused with lexical for 9 of 12. A noisy channel pulls the strong one down.

The measurements so far were done by throwaway scripts outside the repository, on the saturated fixture, and cannot be repeated. The owner's projects mix Russian docstrings, English docstrings and Russian text with English terms, and quality of search matters more than latency or how hard the environment is to set up.

## Solution

A search-quality bench is committed under `dev/`. It runs every configuration of interest against any project, writes everything it measures into a workspace directory outside the repository, and turns the owner's grades into a report. It is run once against a private project of the owner (about 3000 Search units, mixed languages). From its numbers an ADR chooses the embedding model, the lexical variant, whether sparse is worth adopting, and the weight of the lexical channel in fusion.

Two changes are safe without measuring and go in first: Russian stop words, and Latin suffix stemming applied to Latin-script words only. The weight of the lexical channel becomes a setting whose default the ADR sets.

## User Stories

1. As the owner, I want a single command that measures `semantic_search` quality on a project I name by its path, so that every later change of model, weights or lexicon is measured the same way.
2. As the owner, I want the bench to write its inputs and results only into a workspace directory I pass, so that nothing of my private project lands in this repository or in the private project's repository.
3. As the owner, I want the bench to refuse to run without a workspace directory, so that results are never written to a default location by accident.
4. As the owner, I want to write my tasks the way I would ask an agent, so that the measurement reflects real use and not docstring wording.
5. As the agent preparing the measurement, I want to write the search queries I would actually send for each task, so that the queries are the agent's, as in real sessions.
6. As the owner, I want tasks tagged by language class (Russian, English, mixed, identifier, agent wording), so that the report shows where each configuration wins or loses.
7. As the owner, I want to grade each found Search unit once, from its name and Docstring summary, as needed, close or miss, so that grading hundreds of hits is fast.
8. As the owner, I want the units to grade pooled from the top 10 of every configuration, so that each configuration is judged against the same grades.
9. As the owner, I want grades kept between runs, so that a new configuration only asks me to grade the units nobody has graded yet.
10. As the owner, I want the report to give, per configuration and per language class, the rank of the first needed unit, top-1/top-3/top-5 hits and nDCG@5, so that I can compare configurations by quality.
11. As the owner, I want the report to say whether the needed unit reached the reranker's pool (`:search/top-k`) per configuration, so that I can tell a recall problem from an ordering problem.
12. As the owner, I want `bge-m3`, `qwen3-embedding:0.6b` and `qwen3-embedding:4b` compared, so that a stronger model is adopted if it is clearly better.
13. As the owner, I want `qwen3-embedding` measured with its query instruction, so that it is not handicapped by the missing prefix it was trained with.
14. As the owner, I want dense only, lexical only, fused and fused-then-reranked measured for every embedding model, so that the contribution of each channel is visible.
15. As the owner, I want sparse `bge-m3` measured alone and fused with dense, so that I know whether it beats our lexical channel before paying for a Python sidecar.
16. As the owner, I want the lexical channel measured as it is, with Russian stop words, and with Russian stemming and lemmatization variants, so that morphology is decided by numbers on a real corpus and not on the 40-unit fixture.
17. As the owner, I want fused results measured for several lexical weights, so that the default weight is chosen by measurement.
18. As the owner, I want the torch environment for the sparse measurement to live inside the workspace directory, so that I can remove it with the workspace.
19. As the owner, I want instructions to set up that environment myself if the agent cannot, so that the measurement is not blocked.
20. As an agent using `semantic_search` on a Russian-docstring project, I want Russian function words ignored by the lexical channel, so that `для`, `при`, `если` do not make random units match.
21. As an agent, I want Cyrillic words not cut by English suffix rules, so that `книгами` and `книга` are not mangled in ways nobody chose.
22. As an agent searching English code, I want the lexical channel to behave exactly as before for Latin-script words, so that identifiers like `with-redefs` and `test-paths` keep matching.
23. As a project maintainer, I want the weight of the lexical channel in fusion as a Hot key, so that a project with mostly Russian docstrings can lower it without a restart.
24. As a project maintainer, I want the default behaviour unchanged until the ADR sets new defaults, so that measuring does not change what agents get.
25. As a future reader, I want an ADR with the measured table (model × lexical variant × reranker × weight), so that nobody re-opens "should we use sparse / HF / another model" without new numbers.
26. As a future reader, I want the ADR to contain only aggregates and the corpus' size and language mix, so that the private project stays private.
27. As the owner, I want the bench runnable on `multilingual_project` too, so that it can be smoke-tested without the private project.
28. As an implementer, I want the bench to drive the same search code the server runs, so that what is measured is what agents get.

## Implementation Decisions

- **Search run parameters.** The search module accepts an explicit set of run parameters: embedding model, optional query instruction, the channels to use (dense, lexical), a weight per channel, whether to rerank, the pool size and the lexical word normalizer. It returns the final ranking together with the ranking of every channel. The server builds these parameters from its configuration, so its answers do not change. The bench sets them per configuration. This is the one new seam of the spec.
- **Weighted fusion.** Reciprocal rank fusion adds `weight / (k + rank)` per channel, with k unchanged. A weight of 1.0 for every channel is the current behaviour.
- **`:search/lexical-weight`**: a Hot key, a non-negative number, validated by the config spec. Its default stays 1.0 until the ADR ticket sets the measured one. The dense weight is fixed at 1.0.
- **Lexical channel, without measuring:**
  - a Russian stop word list (the common Snowball list) joins the English one;
  - the suffixes `ing/ed/es/s` and the minimum stem length apply to Latin-script words only;
  - Cyrillic words stay whole. Measured on the fixture as neutral: 7/12 in the top 3, same positions.
- **Pluggable word normalizer** in the lexical channel. The default is the rule above. The bench passes the morphology variants: a light Russian stemmer, a Snowball Russian stemmer, a dictionary lemmatizer. Their libraries are dev-only dependencies. Only a variant the ADR adopts becomes a product dependency.
- **Query instruction for `qwen3-embedding`** exists only in the bench at first: the query is embedded as `Instruct: <task>\nQuery: <query>`, documents as they are. If the ADR adopts `qwen3`, the product gets it then: a Cold key for the instruction (nil by default, so `bge-m3` is unaffected) and a separate "embed query" path. The vector size probe must take the document path.
- **The bench** follows the pattern of the token benchmark (ADR-0009): a dev script run with `lein run`, taking the project root, the workspace directory (required) and the stage to run. Stages:
  1. *export*: write the project's Search units (name, Description, kind, file, line, embedded text) to the workspace, for the sparse script;
  2. *run*: run every configuration over every query of the tasks file and write one rankings file per configuration;
  3. *pool*: write the units still to grade, one line each (name and Docstring summary per task);
  4. *report*: compute the metrics from the grades and write a Markdown report.
- **Workspace layout**: tasks (task text by the owner, language class, the agent's queries), runs (rankings per configuration), grades (per task and unit: needed, close or miss), the export, the report. All of it is EDN or JSON, except the report.
- **Configurations**: embedding model {`bge-m3`, `qwen3-embedding:0.6b`, `qwen3-embedding:4b`} × {dense, lexical, fused, fused + reranker}, with `bge-reranker-v2-m3`. The lexical variants and the weights (1.0, 0.7, 0.5, 0.3) are crossed only with the best embedding model, to keep the run count reasonable. Changing the model re-embeds the project into its own collection and cache directory, which the existing per-model cache already supports.
- **Sparse script**: a Python script under `dev/` that reads the export and the tasks, computes `bge-m3` dense and sparse scores with FlagEmbedding, and writes rankings in the bench's format (sparse alone, sparse fused with dense, optionally three-way). It runs in a virtual environment inside the workspace, set up with `uv` (Python 3.12, torch with CUDA). It is not part of the product and not run in CI.
- **Grading** uses graded relevance: needed = 2, close = 1, miss = 0 for nDCG. "First needed" counts needed only.
- **Metrics per configuration**: top-1/3/5/10 of the first needed unit, mean reciprocal rank, nDCG@5, whether the needed unit is in the pool, and reindex time for information only. Latency is not a criterion, but should still be reported in the results.
- **ADR-0012** (the last ticket) records the stack decision: Ollama + `llama-server` and no HF stack, unless sparse clearly wins. It chooses the embedding model, the lexical variant and the default lexical weight. It states that `:search/min-relevance` must be re-measured if the model or reranker changes (ADR-0008). Its corpus is described only as "a private project, N Search units, language mix". It then applies the chosen defaults.

## Testing Decisions

- Good tests check external behaviour: what `semantic_search` answers, and which terms the lexical channel matches. They do not check how rankings are computed inside.
- `mcp.lexical` through its ranking function, as in the existing lexical tests:
  - Russian stop words do not match;
  - Latin words stem as before;
  - Cyrillic words are not stemmed (`присел` ≠ `пересел`, `выдачу` ≠ `выдача`);
  - every existing English test still passes.
- `semantic_search` through the tool, with the faked Ollama and Qdrant of the existing tool tests:
  - with lexical weight 0, a unit found only by the lexical channel is not among the hits;
  - with weight 1.0, the answers are unchanged;
  - the Hot key applies from the next answer.
- The search run seam: run parameters built from the default configuration produce the same final ranking the tool shows, and the per-channel rankings are returned.
- The `^:integration` case 12 test does not regress (12/12 with the reranker).
- The bench gets one `^:integration` smoke run on `multilingual_project` with a tiny tasks file: every stage writes its files and the report shows the 12 queries. The sparse script is not tested in CI.

## Out of Scope

- Sparse vectors, named vectors or Qdrant-side hybrid queries in the product. They are possible only as a follow-up if ADR-0012 adopts sparse.
- `qwen3-embedding:8b`: too slow to re-embed for an embedding model.
- Pool depth and skipping the reranker (raising `:search/top-k`, reranking only the leaders).
- Rewriting queries with a local LLM (HyDE-lite).
- ColBERT multi-vectors.
- Replacing `bge-reranker-v2-m3` with a smaller reranker: the BCE reranker cannot separate Russian docstrings (ADR-0008).
- Searching Markdown documentation: spec `markdown-docs-search`, which follows this one.

## Further Notes

- A previous analysis made on another machine (macOS) on `multilingual_project`. Its numbers, top-3 of 12 queries:

  | Channel | Top-3 |
  |---|---|
  | BM25 | 7/12 |
  | dense `bge-m3` | 12/12 |
  | sparse `bge-m3` | 5/12 |
  | dense + BM25 | 9/12, matching ADR-0008 |
  | dense + sparse | 7/12 |

  Russian Snowball stemming, pymorphy3 lemmatization, ending stripping and common-prefix matching all scored 5/12. Cutting Cyrillic words to their first 4 letters scored 7/12, but it keeps the prefix and drops the root (`перенос`, `переход`, `перевод` → `пере`) and must not be used. The fixture's IDF over 40 units is the reason those numbers are not trusted: this spec re-measures them on a real corpus.
- Ollama serves only dense vectors for `bge-m3`. Adopting sparse means a Python process next to the server, and a Docker-style setup instead of `java -jar`.
- The owner's local Ollama already has `qwen3-embedding:0.6b` and `4b`.
- Below the list of Russian stop words: minimal set (the Snowball Russian list) of the previous analysis:

"""
и в во не что он на я с со как а то все она так его но да ты к у же
вы за бы по только ее мне было вот от меня еще нет о из ему теперь когда даже ну вдруг ли
если уже или ни быть был него до вас нибудь опять уж вам ведь там потом себя ничего ей
может они тут где есть надо ней для мы тебя их чем была сам чтоб без будто чего раз тоже
себе под будет ж тогда кто этот того потому этого какой совсем ним здесь этом один почти
мой тем чтобы нее сейчас были куда зачем всех никогда можно при наконец два об другой хоть
после над больше тот через эти нас про всего них какая много разве три эту моя впрочем
хорошо свою этой перед иногда лучше чуть том нельзя такой им более всегда конечно всю
между
"""

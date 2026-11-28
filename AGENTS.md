## Clojure codebase

To investigate the current project Clojure codebase, **always** use the MCP-Server: `clojure-code-index`.

To check any Clojure functionality, **always** use the `/clojure-eval` skill. Use this when you need to test code, check if edited files compile, verify function behavior, or interact with a running REPL session.

External tools:
- **parinfer-rust** - Faster delimiter repair when on PATH; falls back to parinferish if not available

### AOT and the REPL

Only the `:uberjar` profile AOT-compiles, into `target/uberjar/classes`. Keep AOT output out of `target/classes`: it is on the REPL classpath, and `require` prefers an `__init.class` newer than its `.clj`, so stale classes would shadow edited sources. A checkout built before this layout still has them there: delete `target/classes` (or `lein clean`) once.

## Preferred CLI Tools

Prefer the following tools for their respective tasks:

- **`rg` (ripgrep)** — search file contents. Use it instead of `grep` for project-wide and recursive searches. Leverage file type filters (`-t`), glob filters (`-g`), and context options (`-C`, `-A`, `-B`).
- **`fd` (fdfind)** — find files and directories. Use it instead of `find` for filesystem searches. Leverage glob patterns and type filters.
- **`jq`** — parse, query, filter, and transform JSON. Use it instead of manually processing JSON with `grep`, `sed`, or other text-processing tools.

### Guidelines

- Prefer these tools over traditional Unix utilities whenever they provide a clearer or more efficient solution.
- Combine them in shell pipelines when appropriate.
- Avoid reading entire files or directory trees when targeted searches can provide the required information.
- Do not use text-based tools (`grep`, `sed`, `awk`) to parse structured JSON when `jq` is appropriate.
- Do not assume these tools are installed. Check availability and use standard Unix alternatives only when necessary.
- Use traditional Unix utilities when their specific functionality, POSIX portability, or stream-processing semantics make them a better choice.

## Agent skills

### Issue tracker

Issues and specs are local markdown files under `.scratch/`. See `docs/agents/issue-tracker.md`.

### Triage labels

Default five-role vocabulary (`needs-triage`, `needs-info`, `ready-for-agent`, `ready-for-human`, `wontfix`). See `docs/agents/triage-labels.md`.

### Domain docs

Single-context: one `GLOSSARY.md` + `docs/adr/` at the repo root. See `docs/agents/domain.md`.

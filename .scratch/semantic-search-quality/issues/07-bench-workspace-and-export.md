# 07: Bench: workspace and the export stage

**What to build:** a dev script, run with `lein run` like the token benchmark (ADR-0009), taking the project root, a workspace directory and a stage. It refuses to run without the workspace directory and never writes anywhere else. The export stage writes the project's Search units (name, Description, kind, file, line, embedded text) as JSON. The tasks file format is documented in the script: task text, language class (ru, en, mixed, identifier, agent wording), the agent's queries.

**Blocked by:** None (can start immediately)

**Status:** ready-for-agent

- [ ] Without a workspace argument the script exits with a usage message and writes nothing
- [ ] The export of `multilingual_project` holds its 40 Search units with all listed fields
- [ ] The measured project's Project config applies, as in the server
- [ ] An example tasks file for `multilingual_project` (case 12 queries) lives next to the script

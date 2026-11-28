# 06: Query instruction in the run parameters

**What to build:** with a query instruction in the run parameters, the query is embedded as `Instruct: <instruction>\nQuery: <query>`; Search units are embedded as they are. Without it nothing changes. Bench-only for now: no config key yet (see ticket 18).

**Blocked by:** 03

**Status:** ready-for-agent

- [ ] With an instruction, the text sent to the embedding model for the query has the prefix; with none it is the bare query
- [ ] Embedding of Search units, and the vector size probe, never get the prefix

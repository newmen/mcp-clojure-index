# 11: Bench: smoke test on `multilingual_project`

**What to build:** an `^:integration` test runs export, run (one model), pool and report on `multilingual_project` with the example tasks file and pre-filled grades in a temporary workspace.

**Blocked by:** 10

**Status:** ready-for-agent

- [ ] Every stage writes its files into the temporary workspace only
- [ ] The report shows the 12 case 12 queries and dense top-3 of at least 9/12

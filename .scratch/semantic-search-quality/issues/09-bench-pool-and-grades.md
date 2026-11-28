# 09: Bench: pool and incremental grades

**What to build:** the pool stage merges the top 10 of every configuration per task and writes the units not graded yet, one line each (task, name, Docstring summary), in a file the owner fills with needed, close or miss. Grades are kept between runs; a new configuration only adds the units nobody has graded.

**Blocked by:** 08

**Status:** ready-for-agent

- [ ] Each pooled unit appears once per task, whatever number of configurations found it
- [ ] Already graded units are not asked again
- [ ] A malformed grade line is reported with its line number, not silently dropped

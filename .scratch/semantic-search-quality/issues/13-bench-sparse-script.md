# 13: Bench: sparse `bge-m3` script

**What to build:** a Python script under `dev/` reads the export and the tasks, computes `bge-m3` dense and sparse scores with FlagEmbedding, and writes rankings in the bench's format: sparse alone, dense + sparse fused, dense + sparse + lexical fused. Its header documents setting up a virtual environment inside the workspace with `uv` (Python 3.12, torch with CUDA) and keeping the HF cache there.

**Blocked by:** 07, 08

**Status:** ready-for-agent

- [ ] The pool and report stages accept its rankings like any other configuration
- [ ] It writes nothing outside the workspace (HF cache included)
- [ ] The setup instructions can be followed by a human step by step

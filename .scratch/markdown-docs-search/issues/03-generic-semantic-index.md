# 03: Semantic index over a unit source (prefactor)

**What to build:** the background embedding sync (prepare the collection, stale files, embed, store, collection-lost handling, retry) works over a "unit source" — the collection's config, the file set, the units of one file, the payload format version — instead of being tied to Search units and the one collection. Search units become the first source. No behaviour changes.

**Blocked by:** None (can start immediately)

**Status:** ready-for-agent

- [ ] Every existing semantic index, `semantic_search` and server test passes unchanged
- [ ] A second source with another collection name can be created and synced in a test without touching the first collection

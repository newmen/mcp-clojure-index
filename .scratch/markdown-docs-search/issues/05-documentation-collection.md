# 05: The documentation's collection

**What to build:** Document sections are embedded in the background into their own Qdrant collection, named after `:qdrant/collection` (no new key), with its own payload format version and the embedding model recorded, through the unit source of ticket 03. The embedded text is the chain of headings followed by the section's text. A model change rebuilds it; a sectioning change (format version bump) rebuilds only it. The embedding cache is shared per model.

**Blocked by:** 03, 04

**Status:** ready-for-agent

- [ ] Sections of a new or changed Markdown file are stored after a sync; sections of a deleted one are removed
- [ ] Bumping the documentation's format version leaves the code collection's points untouched
- [ ] A lost or emptied documentation collection marks every Markdown file stale

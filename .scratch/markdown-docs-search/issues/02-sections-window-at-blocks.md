# 02: Long sections without headings split at block boundaries

**What to build:** a range longer than 2000 characters with no headings inside splits into consecutive sections at block boundaries: blank-line paragraphs, whole lists, whole tables, whole fenced blocks. A single block longer than the limit splits at line boundaries. No overlap. Each piece keeps the chain of headings of its range.

**Blocked by:** 01

**Status:** ready-for-agent

- [ ] No piece is longer than the limit unless one line is
- [ ] No piece ends inside a paragraph, list, table or fence that fits the limit
- [ ] The pieces' line ranges are contiguous and cover the range

# 01: Document sections by headings

**What to build:** a pure function turns a Markdown file's text into Document sections. It walks ATX headings, ignoring lines inside fenced code blocks (the closing fence matches the opening one). A document or heading range of at most 2000 characters is one section with its subheadings. A longer one splits on the shallowest heading level inside it, recursively, and the text before the first child heading stays a section of the parent. Text before a file's first heading is a section titled by the file name. Every section has a first and a last line, its chain of headings and its text.

**Blocked by:** None (can start immediately)

**Status:** ready-for-agent

- [ ] A short document is one section spanning the whole file
- [ ] A long document splits on its H2s when it has no other H1, on H3s inside a long H2, and so on
- [ ] `#` lines inside fences are not headings; a `~~~` inside a backtick fence does not close it
- [ ] First and last lines are exact for every section; Cyrillic headings keep their text
- [ ] An empty or heading-only range yields no section

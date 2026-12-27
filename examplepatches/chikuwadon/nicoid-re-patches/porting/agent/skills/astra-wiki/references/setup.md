# Set up (once)

1. Create `docs/wiki/index.md` and `docs/wiki/log.md`.
2. Read the README, AGENTS.md, the build and test scripts and the recent commits. Write 3 to 5 starter pages: how to run, architecture, gotchas.
3. If the project's AGENTS.md doesn't mention the wiki yet, propose this line for it:
   ```
   - Read docs/wiki/index.md before you start. After work that changes how the project works, update the wiki: update the page, update its line in index.md, and add one entry to log.md.
   ```
4. Show the user the new pages and the diff before you commit.

Useful pages for a code project: how to run, test and release; the architecture on one page; decisions with the date and the reason; gotchas (what broke and the fix); words that mean something special in this project.

## Background

Based on Andrej Karpathy's [LLM Wiki](https://gist.github.com/karpathy/442a6bf555914893e9891c11519de94f) idea file. Its point: the model keeps a wiki of markdown pages up to date, so "The knowledge is compiled once and then *kept current*, not re-derived on every query." His gist is an idea, not code, and has no license. This skill is our own version of it for a code project.

A new Codex chat does not see earlier chats. Local memories, when turned on, carry only part of what they learned, so keep shared project knowledge in the repository. AGENTS.md holds the short hard rules. The wiki holds the rest: why things are the way they are, what broke before and how to run what. In his gist, AGENTS.md is the "schema" that tells the model how the wiki works.

Karpathy on the schema: "You and the LLM co-evolve this over time as you figure out what works for your domain." Change the layout when the project needs it, and log the change.

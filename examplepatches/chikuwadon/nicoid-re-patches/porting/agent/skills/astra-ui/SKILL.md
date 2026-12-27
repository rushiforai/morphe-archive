---
name: astra-ui
description: Build UI with GPT-6.3 Astra the way OpenAI's build-web-apps plugin does it. Concept image first, a small design system, code that matches it, then a check in the built-in browser on desktop and mobile with a fidelity ledger. Use for new pages, screens and redesigns.
---

# Build UI that matches the concept

OpenAI's frontend blog (written for GPT-5.4): "When prompts are underspecified, models often fall back to high-frequency patterns from the training data." So give Astra a concept and a design system, then make it check the render against them.

## 1. Concept first

frontend-app-builder: "Use Image Gen for the visual concept unless the user explicitly opts out". Then: "Once accepted, the concept is a production design spec. No creative liberties during implementation".

## 2. Design system before code

frontend-app-builder: "Before coding, build a small design system from the accepted image: tokens, typography, component families, variants, spacing, icon treatment, and container rules."

## 3. Build

- Use real copy and real product context, not filler text.
- Blog: "Keep fixed or floating UI elements from overlapping text, buttons, or other key content across screen sizes."

## 4. Check in a real browser

frontend-app-builder: "Verify in the Browser plugin / built-in browser first. Use Playwright Chromium only when Browser/IAB is unavailable or unreliable, and state the fallback reason." The built-in browser is in the Codex app, not in Codex CLI. In the CLI, use Playwright.

1. Sizes. "Check desktop, current browser viewport, and a mobile-sized viewport." frontend-testing-debugging: "Check the first viewport before scrolling, plus desktop and one mobile-sized viewport when practical."
2. Basics, from frontend-testing-debugging: no blank page, no framework error overlay, no console errors, a screenshot as evidence. Keep temporary test scripts outside the repo.
3. Compare. "Final handoff is blocked until you use `view_image` on both the accepted concept and the latest browser screenshot."
4. Write a fidelity ledger with at least five comparison points. Each row has the mismatch, the concept evidence, the render evidence and the fix.

## Don't

- Don't code a new page before a concept is accepted, unless the user opts out.
- Don't take creative liberties once the concept is accepted.
- Don't replace concept assets with CSS drawings, gradients or placeholders.
- Don't skip the mobile viewport.
- Don't hand off without `view_image` on the concept and the latest screenshot.
- In the Codex app, don't start with Playwright when the built-in browser works. If you fall back, say why.
- Don't add motion that is only decoration.

## References

- references/design.md: read it when you make the concepts or the design system.
- references/build.md: read it when you write the code, add motion, pick the effort or find old frontend prompts.
- references/check.md: read it when you check the render, write the fidelity ledger or fix from a screenshot.
- references/sources.md: read it when you need the sources or OpenAI's full plugin.

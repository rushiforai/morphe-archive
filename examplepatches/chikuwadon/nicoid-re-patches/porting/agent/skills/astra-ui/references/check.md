# Check and fix

## 4. Check in a real browser

Write a fidelity ledger with at least five comparison points. Each row has the mismatch, the concept evidence, the render evidence and the fix.

```md
| # | Mismatch | Concept | Render | Fix |
|---|---|---|---|---|
| 1 | <what differs> | <what the concept shows> | <what the screenshot shows> | <change made> |
```

Blog test for images: "If the first viewport still works after removing the image, the image is too weak."

Paste this at the end of a UI task:

```text
Open the page in the built-in browser (in Codex CLI, use Playwright). Screenshot the first viewport on desktop and on a mobile-sized viewport. Check the console and for an error overlay. Use view_image on the accepted concept and on the latest screenshots, then write a fidelity ledger with at least five points: mismatch, concept, render, fix. Fix the mismatches and repeat once.
```

## 5. Fix with screenshots

From Codex's prompting docs:
- "Point out the area that matters instead of relying on the image alone."
- "Include behavior the image doesn't show in text, such as hover states, validation rules, or keyboard interactions."
- Change in small steps: ask it to "Propose 2-3 styling improvements", then say "Change only the header".

Afterlight write-up: "Then ask it to save the view and repeat the same movement after the fix."

```text
In this screenshot the pricing cards overlap the footer on mobile (top right). Fix only that. Then reload at the same size, take a new screenshot, and compare it with the concept using view_image.
```

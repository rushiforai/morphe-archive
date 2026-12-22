# Interaction invariants

General rules that hold for almost any app. Sweep each category while writing a contract, and add a row or a reason it does not apply. Add new rules here in general terms when a reported problem reveals one that is missing.

## 1. Changing the question vs changing the view

- **New question, new answer.** Changing a query, filter, sort, scope or date range produces a new result set. Scroll goes back to the top, selection and expanded items clear, and work for the old question is cancelled. The old results must never flash in or mix with the new ones.
- **Same question, different view.** Switching between sibling views of one result (tabs, sections, list or grid) keeps each view's own scroll position for as long as the question stays the same.
- **Refinement keeps context only when it is truly the same list.** Loading more, or a live update that adds items, must not move what the user is reading.

## 2. Navigation and return

- **Back returns to the exact previous state:** query, filters, tab, scroll position, focus and open sheets. Nothing in between may appear, not even for a frame.
- **Interrupted or cancelled gestures restore everything.** A back swipe that is started and then cancelled leaves the screen exactly as it was.
- **A restored screen is complete in its first frame.** Scroll position, sticky headers, counts and selection are applied before anything is drawn, not one layout pass later.
- **Each entry point has one exit.** A screen opened from A goes back to A, never to a host screen the user did not come from.
- **Opening a destination goes straight to it.** Do not route through an unrelated screen (for example opening search in order to reach a detail view). If a detail needs its own surface, build that surface.

## 3. Motion and speed

- **Respond within one frame.** Every tap or gesture changes something visible right away, even when data is still loading. Start the transition immediately and fill in content afterwards.
- **Duration budgets:** small state changes take 100 to 150 ms, enters 180 to 250 ms, exits 150 to 200 ms. Nothing that blocks the user may take more than 300 ms. Exits are faster than enters. An enter may settle for longer on a decelerating curve when the new screen is usable from its first frame and covers most of the space within the budget: a long, soft tail reads as smoother than a short, abrupt one.
- **Measure a reference app before tuning motion.** Record the platform's best example of the same transition and read offset, opacity and timing per frame. Copy its shape (where it starts, what fades, what stays still), not only its length.
- **Match the actual navigation route.** Trace the destination and its selected transition in both directions. Check the first drawn frame and the spacing between frames at low and high refresh rates, including any capture and layout work.
- **Let the screen behind stay still** unless the reference moves it. Moving two layers at once doubles the motion the eye has to follow.
- **Run motion in parallel.** Chained steps (fade out, then move, then fade in) add up and feel slow.
- **Animate only cheap properties:** translation, scale and alpha. Do not change layout, inflate views or bind large lists during the motion. Prepare the next state before the animation or after it.
- **Indicators that follow a gesture track it continuously** (for example a tab underline that follows the pager's scroll offset), and settle with the same curve the content uses. They must not jump between positions or wait for the gesture to end.
- **Use one set of motion constants** per surface so that speed is tuned in one place.
- **Going back moves the screen being left.** It slides away and reveals the previous one, which may shift slightly beneath it. If the leaving screen cannot be shown during the motion, do not slide the returning one over it; cut instead. A partial fade reads as a veil left over the screen. Waiting a little before the motion, with the old screen still in place, is better than the wrong motion.
- **Never wait inside a frame for a result that is queued behind that frame.** A callback posted to the main thread cannot run while the main thread holds a frame for it, so the wait always times out when the app is busy. Deliver it on another thread, or start the timeout at the first held frame.
- **A faster budget never shortens a safety wait.** Speeding up a transition must not cut a timeout that guards correctness (a capture, a load, a settle). Check what each wait protects before changing it.
- **Typing never builds screens.** Prepare what a live search shows before the first letter, attach a row once, and let each letter only show or hide. Measure the first letter, not just the last.

## 4. Loading, progress and feedback

- Show progress when work may take longer than about 300 ms, and only then. Remove it as soon as the work ends.
- **Placement:** progress must not shift the layout, and must not sit where it reads as part of another control (for example right under a tab strip, where it looks like the selected tab's underline). When a screen adds a top bar or sticky filter strip above or inside a scrollable list, offset the list's refresh indicator by that strip's height so it drops cleanly below the strip and never collides with or hides behind it. Prefer a thin bar at the edge of the region that is loading.
- Use a determinate indicator when the total is known.
- Loading never blocks input that is still valid, such as typing, cancelling or going back.
- Define the empty, partial, error and offline states with the same care as the loaded one.
- **Only the source ends a list.** A paged list stops only when its source says there is nothing more. A failed, slow or rate-limited page leaves the cursor in place so scrolling or the host's retry can ask again, and a page whose rows were all filtered out moves on to the next page instead of reading as the end.

## 5. Content fidelity

- Check final placement after asynchronous content and intrinsic sizes settle. A filled last page must still get its positioning correction. Keep search metadata independent of visible captions.


- **Every name opens what it names.** A label that names a place (`u/name`, `r/name`, an avatar or community icon) opens that place on every surface that shows it, the way the host's own items do. When you build items yourself, copy the host's link shape from a live reply and check it with one test that walks every node your builders return, so a new surface is covered by listing it.
- **A relationship has two directions.** When behaviour depends on a block, follow, mute or similar link between two accounts, define and check both directions (they blocked you, you blocked them). Each can hide content from a different request.
- Show media at its own aspect ratio unless the design says to crop it. If space is fixed, fit inside it and do not cut the content off.
- Give items stable identity so that updates do not reorder or flicker them.
- Render text that may be long, empty, right-to-left or contain emoji without breaking the layout.

- A lower-resolution preview must not change the content bounds. Check a downsampled asset, a recycled cell and a high-density screen.

## 6. Layout and visual language

- **Use the host's own components and theme tokens** for text, surfaces, dividers and accents. Check contrast in light and dark themes. Do not invent colours.
- **Match the host page's own background,** not a neighbouring surface. Hosts often have several close greys (page, canvas, card, field); compare against the screen you sit on in light and dark.
- **Keep modal overlays above their page layer.** Any sheet or overlay mounted on the shared activity content host must sit at a higher Z-elevation (`translationZ`) than the open page beneath it so it is never drawn or touch-intercepted behind the page.
- **Segmented controls and tab strips** either fill the width evenly or are deliberately left-aligned. Leftover space must not suggest a missing item.
- **No duplicate controls.** When extending a host screen, either own the whole surface or add only what is new. The same action must never appear twice.
- Only add sections that have content the product actually supports. Remove placeholders for features the host does not have.
- **A built object needs an id of its own.** Hosts that cache by id (Apollo) merge objects that share one, and the screen then reads back the wrong type. Give each nested object you build its own id, never its parent's or a real object's. Test it.
- **Mark recovered state quietly.** Keep the plain name as the title and add one short line in the host's own secondary-text slot (bio, description). No banners, repeated disclaimers or new rows. Floating status indicators (dots or pills) sit in the app bar's edge chrome, never centered over feed, media or search content, and never steal taps from adjacent buttons.
- **Media keeps its own shape.** Grids show each picture at its own proportions, as the host's own media grid does. Never crop or stretch pictures to level columns; cap only extreme shapes and say which edge is kept. Group by the same headings as the host's other lists (for example day dividers) instead of repeating a date on every tile.
- **Stay inside the host's comfortable capacity.** When the user can add items to a host control (tabs, chips, actions), cap them at what the control shows in its normal look. Do not lean on the host's crowded fallback (icons without labels, shrunk text). Say the limit where the choice is made, and refuse the extra item with a reason.
- Touch targets are at least 48 dp (or the platform's equivalent). No focus rings or keyboard-only highlights appear on touch input.
- **A borrowed page looks at home.** When a host screen is shown somewhere the host did not put it, check every flag that screen reads about its surroundings, with the flag off. A toolbar, title or inset meant for a page of its own must not appear inside a tab.

## 7. Gestures and input

- When gestures compete (vertical scroll inside horizontal paging, swipe-to-go-back inside a pager), decide who wins, by direction and distance, and write it down.
- Rapid repeated taps are harmless: the action runs once, or each run is idempotent.
- The keyboard opens and closes on purpose, never as a side effect of navigation.
- **Keyboard and soft actions match.** Submitting from a text field works identically for both the soft action key and hardware Enter, and allows an empty query whenever the active destination supports queryless browsing.
- **Opening closes the keyboard.** A sheet, dialog or page opened while typing closes the keyboard first, so nothing it shows is covered. Do it where these surfaces open, not in each caller.
- **Fixed controls give way.** Siblings scroll alike: if one tab hides its controls on scroll, a tab whose controls sit outside the list must too.

## 8. Settings and control

- **Every added feature can be turned off** in the place where users look for settings, using the host's own setting rows, with a clear name and description.
- **Off means untouched.** With a feature off, the host behaves exactly as it does without the change: no UI changes, no extra work, no background threads.
- **Defaults are stated** and match the contract.
- **Only core switches start on.** Applying a patch turns on its main behaviour only. Anything that sends data to a third party, reorders or restyles Reddit, or logs starts off. Distinct optional features each get their own opt-in switch starting off rather than being bundled into an unrelated toggle. When a default changes, an install that ran an earlier version keeps the value it had for every switch the user never touched.
- **Disabling keeps saved data until cleared explicitly.** Turning a local index off or switching to a live mode preserves saved local data on disk; give the user a dedicated data management view to inspect and clear it with confirmation. When a control requires enabling an index or prerequisite mode first, offer a native confirmation dialog explaining why instead of hiding or ignoring the control.
- **Settings can be searched.** A search field on the first settings page finds any row by its name, description or choices, and by the titles of its section and page, with every word typed. Result rows work in place. Build the index from the pages themselves, never from a second hand-kept list, so a new row is searchable by construction.
- **Names say what the user gets.** A setting's title names the outcome in plain words, and its description says when or why to use it. Leave out mechanism, numbers and jargon (page sizes, timeouts, "index") unless the user chooses them.
- **Changes apply without restarting** where possible. If a restart is required, say so in the setting.
- **Name the effect.** A title says what changes and each choice reads on its own ("Compact, like Reddit"), never a product or internal word alone. The current value must not repeat the title.

## 9. Lifecycle and resources

- Work tied to a screen stops when the screen goes away. No views, listeners or callbacks leak into the next screen.
- Survive rotation, backgrounding and process death without losing the user's place or replaying actions.
- Never block the main thread with disk, database or network work.
- A page that is torn down and rebuilt shows its content again. Test several leaves and returns: the old page may be let go after the new one is built, and its clean-up must only touch its own views.
- Do not shorten how long the host keeps a page alive without checking every page it holds, including those you did not add.

## 10. Accessibility

- Every control has a label. The reading order follows the visual order.
- The layout works at the largest font scale and with display zoom.
- Controls added to a host row leave room for everything the host draws beside them, in every variant of that row. Check the longest label and an active state, not only the default.
- Motion respects the system's reduced-motion setting.

## 11. Functional coverage

- Keep a reachable path to undo customization, including after restoring older layouts or losing a host destination.
- Decide emptiness across the entire result stream. A limited scan with a cursor is unfinished, and an empty last page cannot erase earlier hits.


- When changing one destination, verify its siblings remain reachable after selection, paging and restoration. Check the actual displayed values against a known source. Distinguish client-generated bookkeeping from evidence of another user’s action. An item decoration must preserve the host’s grouping and avoid duplicating group metadata.

- Preserve native destination order and selection across submit and edit. Verify cache hits produce the same user-visible state as fresh loads, and distinguish navigation-only content from results.
- **Inventory every reachable action.** Include every tappable name, icon and thumbnail on items you build, nested menus, alternative launch paths, defaults, restored settings and conditionally shown variants. Record what owns each transition and which output proves that the action worked.
- **Exercise the host contract before interaction.** Check required fields, resource availability, callback types, identity, equality and hashing on the actual host models. Validate complete collections including unopened branches. Keep the host fallback intact if construction fails.
- **Verify the effect.** Drive the production decision path with inputs that produce distinguishable results for each choice. Include a counterexample, a second page, empty and partial replies, delayed or failed sources, reset, cancellation and a cold restart. Check output identity, ordering, scope, presentation and the number of external calls. Do not equate an HTTP success with a working control.
- **Handle unsupported capabilities.** Confirm the provider understands each option. Implement a bounded local alternative with explicit limits or omit an unavailable action. Do not silently present one mode under another name.
- **Check the complete loop on device.** Open, apply, verify changed content, reopen, switch, reset and return. Check a second surface showing the same entity and a disabled control. Record device/build, observed outcomes, test names and any untested paths in the feature spec. Keep open failures in the backlog.

- For multiple producers of one view, test both completion orders and a late empty, stale or failed reply. Resolve ordering metadata before displaying the first sorted list. A placeholder must never evict a known result for the same identity and scope.

- Reorder by stable destination identity across surfaces. Keep each action paired with its label, skip absent destinations and never grant access through a layout preference. Suppress generic metadata placeholders when no real caption exists.

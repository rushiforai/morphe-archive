# eduVULCAN pull-to-refresh implementation plan

**Goal** — Extend the existing Messages patch to eight school screens while preserving sideways navigation, selected data and cached content.

**Architecture** — Place Flutter's existing RefreshIndicator around the active vertical scrollable inside each page. Reuse the app's synchronization and completion paths. Share native code only where the Dart calling convention, object layouts and live references agree.

**Tech stack** — eduVULCAN 26.09.01 (G), build 1037, ARM64 Dart AOT, Blutter, LLVM, Kotlin, JUnit 5 and JDK 27.

**Specification** — The screen and gesture tables below define the requested behavior. Use the [build analysis and hook rebuild instructions](../../eduvulcan-analysis.md) as the baseline.

## Global constraints

- Keep one default-enabled Add pull-to-refresh patch. Preserve Messages with either backend, existing access checks, Dashboard and Timeline behavior. Keep the patch independent of the other two selections.
- Keep exact archive and native checks. Use only build 1037. Keep archives outside the repository. No new Android service, global pointer interception or changes to Flutter-wide gesture settings.
- A successful pull starts one logical sync for the visible student's data, even shortly after the previous completed pull. A sync may involve several requests. Join compatible work already running or suppress a duplicate. Preserve normal background scheduling.
- Show progress until the app finishes synchronizing and updating the visible data, or reports failure. Keep the last good rows on failure. Allow retry. Never clear the screen merely to trigger loading.
- Preserve the active account, tab, date, filters, controller and scroll position where still valid. Ignore stale UI completions after navigation, account changes or disposal.
- Keep changes local to eduVULCAN. Leave detail views, editors, justification forms, settings, directories, meetings, lesson topics and menus outside this release.

## Review focus

1. A slight sideways drift during a downward pull must not switch Attendance tabs or weeks.
2. An empty or short page must accept a vertical pull while still allowing a deliberate horizontal swipe.
3. A sync completion from a previous student, week or semester must not replace the current view.
4. A spinner must correspond to real synchronization, including on a second pull within 60 seconds.
5. An offline pull or timeout must preserve cached rows and leave the next pull usable.

## Screen scope

| Screen | Target and state to preserve | Starting point in the build |
| --- | --- | --- |
| Messages | Existing Received, Sent and Deleted folders, pagination and locked state | Existing RefreshEdits |
| School announcements | School list, read state and filters | SchoolAnnouncementCubit.forceRefresh and getAnnouncements |
| Attendance | Regular weekly, monthly and yearly views, selected day and pending selections, portrait and landscape | AttendancesWeekCubit, AttendancesMonthCubit, AttendancesYearCubit |
| Grades | Current, list, summary and diagnostic views where available, semester, grouping and options | GradesPartialCubit, GradesListCubit, GradesSummaryCubit, GradesDiagnosticCubit |
| Homework | Selected week and day, completion flags and pending edits | HomeworkCubit.getWeekHomework |
| Exams | Selected week and day, event badges | ExamsCubit.getWeekExams |
| Praises and remarks | Both categories, selected category and grouping | NotesCubit.getNotes |
| Calendar | Selected date, visible range, filters and event badges | TimetableCubit._refresh, warmupSpan and TimetableCache |
| Lesson plan | Selected day or week, substitutions and orientation | PlanCubit.getLessonPlan and getSubstitutions |

These are investigation targets. Confirm the visible route and data source for each. The app has separate announcement and school_announcement routes, and separate timetable and plan routes. Verify labels on-device. Attendance statistics and kindergarten variants are outside the initial target. Record any uncovered variant explicitly.

## Files and interfaces

Use these paths from the repository root.

- `docs/eduvulcan-analysis.md` records route mappings, sync traces, native edit map, hashes and device results.
- `docs/eduvulcan-refresh.S` and `docs/eduvulcan-refresh.ld` are the source of truth for the ARM64 code and hook addresses.
- Under `patches/src/main/kotlin/io/github/wunderwungiel/patches/eduvulcan/`, keep `RefreshEdits.kt` responsible for the combined edit list, checked payload and application. Keep `RefreshEdits.edits`, `checkedPayload(bytes: ByteArray): ByteArray` and `RefreshEdits::apply` as the integration points. Put verified school screen hook windows in a new `SchoolRefreshEdits.kt` with `internal object SchoolRefreshEdits` exposing `val edits: List<NativeEdit>`. Keep one linked payload.
- In the same package update `EduVulcanBuild.kt` for derived sizes and hashes and `PullToRefreshPatch.kt` for the final description.
- Under `patches/src/test/kotlin/io/github/wunderwungiel/patches/eduvulcan/`, extend `RefreshEditsTest.kt`, `EduVulcanCompositionTest.kt`, `EduVulcanArchiveTest.kt` and `PullToRefreshPatchTest.kt`. Add `SchoolRefreshEditsTest.kt` for per-screen hook expectations.
- Regenerate `patches-list.json` through Gradle.

## Task 1 — Baseline and sync traces

- [x] Verify build 1037, the archive, ABI and original library. See [supported build](../../eduvulcan-analysis.md#supported-build).
- [x] Trace the routes and local reload paths. Stock Timeline and Dashboard have indicators. The tested school pages do not. Informacje is the school announcements route. Ogłoszenia is separate.
- [ ] Compare a controlled server change from a second client with the no-pull baseline. Account for periodic sync.

## Task 2 — Prove gesture handling on Attendance first

The weekly portrait view contains list allocations at `0xdd337c` and `0xdd4a04` plus several SingleChildScrollView branches. The regular portrait and landscape tab views allocate TabBarView at `0xc0f700` and `0xc0f2f4`. These are inspection points. Verify the actual widget nesting and axes before selecting hook addresses.

- [ ] Record the failing gestures below on the stock app. Repeat on the same tab, orientation and data after the prototype. Start inside the list body, including blank space below the last row. Separately test the date strip, tab header and horizontal grids.
- [x] Identify the vertical scrollable that owns the visible content in each weekly branch. Put the indicator inside the horizontal page and directly around that scrollable. Keep headers, date selectors and horizontal controls outside its scope. Preserve the existing controller and parent physics.
- [x] Ensure short content participates in vertical drag recognition with AlwaysScrollableScrollPhysics. Give a genuinely empty body a viewport-sized vertical scrollable. Avoid wrapping an existing list in a second vertical scroller.
- [ ] Accept only user-driven vertical notifications from the intended scrollable at its leading edge. Check notification depth in the actual tree. Filtering notifications cannot fix a horizontal recognizer that already won the gesture. If the pager still wins, inspect hit testing, nested physics and competing drag handlers before changing placement.
- [ ] Use the native edit cycle below to build a weekly prototype. If downward drift still moves tabs, isolate the responsible recognizer and test a page-local change only. Preserve intentional sideways swipes. Do not ship a branch where the two actions compete unreliably.

### Gesture acceptance matrix

Use the app's normal pull threshold. Test slow drags and quick flicks, both leftward and rightward drift, and repeat each direction five times. Ratios describe test paths, not new thresholds in Flutter.

| Gesture | Required outcome |
| --- | --- |
| Pull straight down from the top beyond threshold | One indicator, one sync, same tab and date |
| Pull down with roughly 3 units down for 1 sideways | Same result in either direction, no lateral page movement |
| Swipe sideways with roughly 3 units across for 1 down | Existing page, week or tab navigation works, zero refreshes |
| Near 45 degrees, or change direction after recognition | At most one action, no simultaneous paging and refresh, no stuck indicator |
| Pull below threshold, cancel, or drag upward | No sync |
| Start midway down a long list and drag back to the top | Normal scrolling, a fresh pull at the top can refresh |
| Swipe a header, date strip or horizontal grid | Original control works, no incidental refresh |
| Pull while already refreshing, then deliberately switch tabs | No duplicate sync, navigation works, old result cannot replace the new page |

Run the matrix on populated, short and empty pages in both orientations where supported. Repeat on every other horizontally navigable target. Test a real finger as well as reproducible straight swipe paths.

## Native edit cycle for Tasks 2–6

Apply this cycle separately to each screen before proceeding to the next. Keep each change independently buildable.

- [ ] Add a failing test in SchoolRefreshEditsTest named after the screen and branch. Pin the original instruction window, unique match, exact replacement, branch destination, callback target and continuation. Include empty and populated paths. Change one byte in each anchor and assert rejection without partial edits. Identify hooks by address and window when multiple sites share an instruction.
- [ ] Run the focused command below. Verify the failure is the missing hook or incorrect destination.

```bash
./gradlew :patches:test --tests '*SchoolRefreshEditsTest' --tests '*RefreshEditsTest' --no-daemon
```

- [ ] Add named assembly and linker sections for verified sites. Reuse existing Flutter constructors and asynchronous paths. Check frame slots, compressed references, stack maps and mapped allocator return PCs at each site. Preserve live roots across allocation. Keep the injected payload frameless with no new safepoints. Leave the normal Timeline callback and throttle intact.
- [ ] Capture the active scope at pull time. Await the verified sync and visible reload through the app's existing completion path. Check scope and lifetime before publishing results. Exercise failure, cancellation and timeout. Avoid a fixed-duration spinner or a global busy flag.
- [ ] Rebuild using [the LLVM commands](../../eduvulcan-analysis.md#rebuild-the-refresh-hooks). Require zero relocations and compare linked sections with Kotlin bytes. Keep the web selector region `[0x129e3a0, 0x129e3c4)` intact. The payload must fit in `[0x129e3c4, 0x12a0000)` including Messages. Track size after each addition. If space runs short, consolidate proven identical paths and reassess remaining coverage without relaxing bounds.
- [ ] Register the exact windows and payload. Derive ELF sizes and the four refresh-containing SHA-256 values from independently checked outputs. Preserve the four other hashes. Update composition tests and the edit map. Run the focused tests and Task 1 suite, then confirm device behavior. A passing byte test alone cannot establish Flutter behavior.
- [ ] Record the outcome and commit the verified screen as a separate Conventional Commit during implementation. Keep intermediate prototypes local until verified.

## Task 3 — Complete Attendance and school announcements

The native hooks and archive checks are in place. See [school refresh lifecycle](../../eduvulcan-analysis.md#school-refresh-lifecycle). The earlier prototype was tested on portrait Week only. Repeat the matrix on the revised payload before closing these items.

- [ ] Extend the weekly prototype to the remaining regular week, month and year layouts using the native edit cycle. Inspect landscape grids separately. Verify date selection, pending justifications and scroll position survive sync. No pull may submit a justification.
- [ ] Implement the verified school announcements route. Confirm the correct list updates after a controlled change and that refreshing never opens a detail or marks unrelated items read.
- [ ] Test an empty list receiving its first item, offline cached content, retry after reconnect and leaving the page during a slow request on both screens.

## Task 4 — Grades and praises or remarks

Grades uses NestedScrollView with a TabBarView at `0xd7630c`. Check per-subject providers separately. Diagnostic grades use a direct API at `0xd70e84` and the tab was absent on the baseline profile. Notes loads a school year of data and marks entries read.

- [ ] Apply the cycle to each reachable Grades tab. Map its dataset and semester explicitly. Refresh dependent averages and summaries through the existing state update path. Check tab swipes and subject expansion.
- [ ] Change semester during a slow pull. Verify the old completion cannot restore the previous semester, selection or rows. Verify unavailable tabs remain unavailable.
- [ ] Apply the cycle to Notes. Verify positive and other entries refresh from the correct data, including an empty category. Preserve category selection and existing read behavior.

## Task 5 — Homework and exams

Start at the selected-date handlers at `0xe333cc` and `0xe17494`. Both weekly queries set read markers and rely on subscribed events.

- [ ] Implement Homework and Exams separately using the cycle. Use the selected week, including when it crosses a month or year boundary. Verify list contents and date badges agree.
- [ ] Test an in-progress homework completion change during refresh. Preserve the user's edit and verify no extra write. Test switching weeks during a slow sync and sideways swipes on short lists.

## Task 6 — Calendar and lesson plan

Trace TimetableCubit warmup at `0xd8e138` through the per-date cache streams. Plan reloads at `0xba0450` and `0xb9f548` queue work and read cached data before completion.

- [ ] Trace Calendar cache invalidation for the visible span. Confirm a changed event appears with the same date and filters selected. Refresh the agenda body while preserving calendar swipes, event taps and any existing expand or collapse gestures.
- [ ] Trace the lesson plan and substitution paths together. Verify a changed lesson or cancellation appears in the selected range. Test portrait lists and landscape grids separately, including horizontal scrolling and rotation mid-sync.
- [ ] Apply the native edit cycle to each verified layout. Repeat the Attendance gesture matrix on each. Document any layout that has no safe vertical pull surface.

## Task 7 — Integration, regression and release

- [ ] Extend composition and archive checks for all selections and patch orders, exact hashes, ELF sizes, non-overlap, unchanged unrelated bytes and rejection of altered inputs. Inspect the final linked payload and branch targets independently.
- [ ] On each supported screen check a controlled server change, two completed pulls less than 60 seconds apart, overlapping pulls, offline and timeout recovery, app backgrounding, student switching and disposal. Record observed sync counts separately from visual results. Label untested conditions explicitly.
- [ ] Verify Messages pagination, folder selection, cached rows and locked state. Check both backends where available. Confirm Dashboard and Timeline retain their original indicators and behavior.
- [ ] Update the description and PullToRefreshPatchTest to list only verified coverage. Update the analysis with the final matrix, remaining limitations, addresses, sizes and hashes. Regenerate the catalog through the normal workflow.

```bash
test -f "$EDUVULCAN_TEST_ARCHIVE" && \
./gradlew build generatePatchesList --no-daemon
git diff --check
git status --short
```

- [ ] Confirm the archive suite executed, the bundle exists under `patches/build/libs/` and the catalog retains one default-enabled patch. Review the diff for accidental binaries, generated diagnostics and personal data.
- [ ] Use `feat(eduvulcan): extend pull-to-refresh to school screens` for the integrated feature. Follow the [normal release workflow](../../releases.md).

Completion requires a recorded outcome for every target. List any remaining coverage gaps explicitly and keep unsupported layouts unchanged.

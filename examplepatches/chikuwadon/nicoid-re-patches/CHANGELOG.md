## v2.7.2 (2027-01-01)

### 🐛 Bug Fixes
- **nicoid:** Fix settings import failing when the backup contains boolean settings

## v2.7.1 (2026-12-31)

### ✨ Features
- **nicoid:** Add comment counts to the Shorts video list

### 🐛 Bug Fixes
- **nicoid:** Fix comment search failing to match hiragana, katakana, and full-width or half-width characters interchangeably
- **nicoid:** Fix comment rendering frame rates remaining at their previous values after changing the setting during playback
- **nicoid:** Fix display refresh rate hints not being reapplied after the comment rendering surface is recreated
- **nicoid:** Fix comment rendering overriding refresh rate settings used by other components
- **nicoid:** Fix invalid comment frame rate settings causing errors or inconsistent behavior across rendering modes
- **nicoid:** Fix duplicate search controls and incorrect recommendation restoration in Shorts
- **nicoid:** Fix missing transparency on Shorts like, follow, and series controls
- **nicoid:** Fix incorrect icon colors and unwanted backgrounds in Shorts playback
- **nicoid:** Fix inconsistent or missing interaction animations across app bars, search history, and multiple selection controls

### 🔧 Improvements
- **nicoid:** Completely redesign the Shorts video list with immersive thumbnail layouts, adaptive columns, and improved video metadata visibility
- **nicoid:** Redesign Shorts playback controls to match the standard video player, including glass effects, comment input, and navigation controls
- **nicoid:** Improve Shorts metadata styling, including publication dates, playback duration, and accent-colored statistics
- **nicoid:** Increase the initial Shorts recommendation loading target to approximately 100 videos while retaining progressive loading
- **nicoid:** Improve Shorts loading indicators and compact loading messages
- **nicoid:** Expand Material 3 Expressive icon animations throughout the app
- **nicoid:** Enhance interaction animations with more pronounced press, bounce, and recovery effects
- **nicoid:** Improve animations for search, overflow menus, sorting, bookmarks, multiple selection, My Page services, and playlist controls
- **nicoid:** Optimize comment search performance and reduce temporary memory allocations
- **nicoid:** Optimize glass effect background processing and reduce unnecessary rendering operations
- **nicoid:** Reduce unnecessary object allocations during comment rendering

## v2.7.0 (2026-12-30)

### ✨ Features
- **nicoid:** Add local NG filters independent of account NG filters, with support for keywords, user IDs, and commands in videos and NicoLive
- **nicoid:** Add advanced local NG rules with partial, exact, and regular expression matching for keywords, video-specific filtering, expiration dates, and individual enable/disable controls
- **nicoid:** Add local NG list import and export
- **nicoid:** Add comment search with real-time filtering and match highlighting
- **nicoid:** Add video bookmarks with playback position markers, custom names, and notes
- **nicoid:** Add bookmark management with search, sorting, and multiple selection
- **nicoid:** Add series watch progress tracking and resume playback
- **nicoid:** Add series management with registration, progress filtering, and manual watch status controls
- **nicoid:** Support backing up and restoring local NG rules, bookmarks, and series progress
- **nicoid:** Add playlist repair, recovery, and reset options with undo support
- **nicoid:** Add options to retain or remove video entries when deleting playlists
- **nicoid:** Support opening NicoLive watch URLs directly in the app

### 🐛 Bug Fixes
- **nicoid:** Fix series metadata and video list retrieval for supported series formats
- **nicoid:** Fix playlist entries appearing empty when videos are hidden by content filters
- **nicoid:** Fix multiple selection mode closing unexpectedly when no items are selected
- **nicoid:** Fix playlist controls being hidden when entering multiple selection mode
- **nicoid:** Fix tab navigation from the cached video screen
- **nicoid:** Fix overlapping tab bars and obscured search fields in playback NG management
- **nicoid:** Fix incorrect comment selection when registering NG rules by long-pressing comments
- **nicoid:** Fix missing video and audio saving options in the playback menu
- **nicoid:** Improve recovery from video decoder resource errors without restarting paused playback
- **nicoid:** Fix missing glass effects and incorrect backgrounds in dialogs and nested menus
- **nicoid:** Fix incorrect icon alignment and touch feedback
- **nicoid:** Fix incorrect accessibility labels when reopening the comment panel

### 🔧 Improvements
- **nicoid:** Redesign NG management, registration, and editing interfaces with Material 3 Expressive and glass effects
- **nicoid:** Redesign the content filter interface with improved search, filtering, and editing controls
- **nicoid:** Improve bookmark and series interfaces with more compact layouts, video thumbnails, and refined visual hierarchy
- **nicoid:** Improve bookmark timestamp styling, multiline note spacing, and action button alignment
- **nicoid:** Improve multiple selection interfaces with full-width selection highlights
- **nicoid:** Improve icon quality, touch feedback, and interaction animations
- **nicoid:** Improve search fields, input fields, filter chips, and segmented buttons
- **nicoid:** Improve tab transitions, menu layouts, and dialog consistency
- **nicoid:** Improve comment search behavior by restoring scroll position and automatic playback position tracking after closing search
- **nicoid:** Improve watch history titles to distinguish local and account watch history
- **nicoid:** Improve localization and standardize UI terminology across supported languages
- **nicoid:** Optimize comment search performance and reduce temporary memory allocations
- **nicoid:** Optimize local NG matching and reduce unnecessary object allocations

## v2.6.7 (2026-12-29)

### ✨ New Features
- **nicoid:** Add an Unlimited comment rendering frame-rate option that follows the active display refresh rate
- **nicoid:** Apply the selected comment rendering frame rate to Niconico Live, including Unlimited mode
- **nicoid:** Add Copy URL, Open in another app, and Share actions to the video information and playback overflow menus, even before playback starts
- **nicoid:** Display series thumbnails alongside series information when an image is available
- **nicoid:** Extend WebView connection diagnostics with the device's UTC time, Android security patch date, and the status of relevant system certificate authorities

### 🐛 Bug Fixes
- **nicoid:** Fix accumulated comment timing errors at distant playback positions using a high-resolution monotonic clock while retaining video synchronization and playback-speed behavior
- **nicoid:** Fix loss of scrolling-comment position precision during extended playback by periodically rebasing the rendering timeline
- **nicoid:** Fix legacy SurfaceView comment rendering not adapting to changes in display refresh rate or frame-rate settings during playback
- **nicoid:** Fix rendering-worker lifecycle races when the legacy comment surface is recreated or destroyed
- **nicoid:** Fix videos incorrectly reported as not belonging to a series when the initial watch response omits deferred series metadata
- **nicoid:** Distinguish confirmed absence of series membership from failed or malformed metadata requests so retrieval errors can be retried
- **nicoid:** Fix stale series information being displayed after switching videos, changing tabs, or changing login sessions
- **nicoid:** Restore previous-video, next-video, and series navigation for videos whose series information is loaded separately
- **nicoid:** Prevent video link actions from targeting an inactive or previously displayed video when switching tabs or advancing playback
- **nicoid:** Prevent duplicate Open in another app and Share entries in the video information menu
- **nicoid:** Improve GlobalSign R46 certificate-chain compatibility on Android 8–13 by adding the official GlobalSign Root R46 trust anchor alongside existing system trust for nicovideo.jp and its subdomains only, while preserving standard certificate validation

### 🔧 Improvements
- **nicoid:** Enable subpixel text positioning for scrolling video comments and live comments while preserving existing text styles and effects
- **nicoid:** Support fractional and changing display refresh rates in the legacy SurfaceView rendering path without forcing a change to TextureView
- **nicoid:** Reduce unnecessary catch-up drawing after rendering delays and coalesce live comment redraw requests
- **nicoid:** Stop unnecessary live-comment redraw callbacks when playback is paused, the comment view is hidden or detached, or no comments need to be drawn
- **nicoid:** Preserve the 25, 30, 60, 90, and 120 fps options and the 60 fps default, and support saving and restoring Unlimited mode through settings backup and restore
- **nicoid:** Clarify the comment rendering frame-rate setting description
- **nicoid:** Retain the existing 30 fps Cast comment rendering limit in Unlimited mode when the load-reduction setting is enabled
- **nicoid:** Unify series metadata retrieval and caching between the video information and playback pages
- **nicoid:** Unify video URL copying, external app opening, and sharing across video menus using validated public HTTPS links
- **nicoid:** Update the Morphe Patcher build dependency to 2.9.2 and extend compatibility validation to newer official Patcher runtimes

## v2.6.6 (2026-12-28)

### 🐛 Bug Fixes

- **nicoid:** Fix a crash when playing cached videos
- **nicoid:** Fix patching failures with newer Morphe Patcher versions

## v2.6.5 (2026-12-28)

### ✨ New Features
- **nicoid:** Add a unified playback queue for normal, continuous, and shuffled playback
- **nicoid:** Allow the active playback queue to be reordered, edited, and used to start playback from a selected item regardless of the playback mode
- **nicoid:** Add direct access to the playback queue from the playlist overflow menu
- **nicoid:** Show the current queue position, video thumbnails, individual durations, and the known total playback duration in the playback queue
- **nicoid:** Add playback indicators to video lists and distinguish the current occurrence when the same video appears more than once in a queue
- **nicoid:** Redesign the playlist and mylist registration dialogs with a shared destination selector and search across folders
- **nicoid:** Add Material 3 Expressive motion to playback menu icons and video playback controls
- **nicoid:** Add confirmation-aware feedback to likes, follows, registrations, comment posting, copying, and saving
- **nicoid:** Add subtle shape animations to video tags when tapped
- **nicoid:** Remember the last selected NicoRepo category and restore it on startup
- **nicoid:** Add navigation-aware, privacy-preserving WebView connection diagnostics
- **nicoid:** Add confirmation-aware feedback when a cache operation finishes successfully
- **nicoid:** Add a transition when the confirmed video quality label changes

### 🐛 Bug Fixes
- **nicoid:** Fix temporary playback-speed changes not working when a video is opened in an inline tab
- **nicoid:** Fix invalid settings-row lookups during pending layouts
- **nicoid:** Fix NicoRepo-only overflow actions appearing on unrelated list screens
- **nicoid:** Fix playback queue state losing synchronization across playback modes and player owners
- **nicoid:** Fix duplicate videos, stale playback callbacks, and source-list updates incorrectly affecting the active queue
- **nicoid:** Fix available thumbnail and duration metadata being lost when videos are transferred from playlists or restored playback tabs to the queue
- **nicoid:** Fix queue totals treating missing video duration information incorrectly
- **nicoid:** Fix stale registration results being applied after an account or view changes
- **nicoid:** Fix registration dialogs displaying incorrect folder icons and opaque list backgrounds in Glass mode
- **nicoid:** Fix rectangular press highlights extending outside the rounded playlist creation button
- **nicoid:** Fix oversized registration dialog rows and unnecessary blank space beneath short destination lists
- **nicoid:** Fix the search field touching the first registration destination row
- **nicoid:** Fix Glass effects sampling stale, hidden, or unrelated window content during view changes
- **nicoid:** Fix WebView resource requests incorrectly rejected by overly restrictive application-level method and header rules
- **nicoid:** Fix site scripting and navigation handling for supported My Page WebView pages while preserving certificate validation and authentication boundaries
- **nicoid:** Fix old WebView navigation errors affecting the status of a subsequent page
- **nicoid:** Fix stale like and follow results, duplicate actions, and incorrect like count updates across video views
- **nicoid:** Fix the central play/pause icon animation jumping directly to its final shape under nested video backgrounds or repeated state bindings
- **nicoid:** Fix player ripple color bookkeeping without restoring the old whole-view fade

### 🔧 Improvements
- **nicoid:** Improve long-term compatibility with new Morphe Patcher versions through public class removal and extension APIs while retaining verified older-runtime support
- **nicoid:** Optimize Cast SDK migration and bytecode reference checks while preserving patch integrity validation
- **nicoid:** Optimize patch application by separating unchanged helper and Material code from frequently updated application code
- **nicoid:** Reduce overhead from repeated preference-change notifications
- **nicoid:** Reduce transient allocations in Glass blur probes, bitmap drawing, playlist glyphs, video controls, and other frequently drawn icons
- **nicoid:** Improve Glass ownership checks for detached views, cached content, and overlapping windows
- **nicoid:** Improve split-button shape animation and keyboard focus visibility without changing touch targets
- **nicoid:** Apply grouped Material 3 Expressive shapes to playlist creation and video information action menus
- **nicoid:** Adopt shared expressive checkbox styling for creator and series playback controls
- **nicoid:** Improve neutral selection and press highlights across playlist and mylist registration, playback queues, and video menus
- **nicoid:** Remove persistent background highlights from ambient, comment, and loop toggles while retaining their actual state indicators and press feedback
- **nicoid:** Position compact playback indicators in the top-left of thumbnails without reducing the number of visible list rows
- **nicoid:** Improve the playback queue layout, current-position navigation, and drag feedback while retaining the existing row density
- **nicoid:** Improve NicoRepo date-header spacing and preserve the selected filter across restarts
- **nicoid:** Improve player glyph animations with action-specific motion, stronger shape changes, and smooth interruption and reversal
- **nicoid:** Improve play/pause icon readability over videos using a soft shadow while retaining the existing morph and straight seek bar with a round thumb
- **nicoid:** Respect system animation, accessibility, power-saving, and visibility settings throughout the new feedback animations
- **nicoid:** Improve patch reproducibility and package efficiency while preserving existing application features and compatibility

## v2.6.4 (2026-12-26)

### ✨ New Features
- **nicoid:** Adopt Material 3 Expressive buttons for video information and playlist split-button menus
- **nicoid:** Adopt Material 3 checkbox styling in ambient mode settings
- **nicoid:** Add state-aware shape transitions for pressed, selected, and focused controls
- **nicoid:** Add animated expansion and collapse to the playlist floating action button menu
- **nicoid:** Add spring-based motion to the tab selection indicator
- **nicoid:** Add animated play/pause icon transitions in normal and popup playback
- **nicoid:** Add interactive size feedback to the circular seek bar thumb while retaining the straight track
- **nicoid:** Add smoother mini-player control appearance and double-tap resizing animations
- **nicoid:** Add direction-aware transitions when navigating settings and playlist folders
- **nicoid:** Add animation feedback to multi-selection controls and the tab restoration bar
- **nicoid:** Add animated search entry and count update transitions
- **nicoid:** Add animated chevron transitions to video and playlist split buttons
- **nicoid:** Add continuous, interruption-aware animations when reordering playlists
- **nicoid:** Extend swipe animations to video information and playback tabs
- **nicoid:** Unify the animated outline-and-dot loading indicator across playback, video information, creator pages, NicoRepo, and other supported loading screens
- **nicoid:** Add pull-to-refresh shape transitions, threshold haptic feedback, and smooth cancellation
- **nicoid:** Add predictive back gesture feedback to supported Niconico Live and video tabs on Android 14 and later
- **nicoid:** Add thumbnail transitions when opening supported video information pages
- **nicoid:** Open supported creator pages directly from video lists without an intermediate video information screen

### 🐛 Bug Fixes
- **nicoid:** Fix unnecessary reloading of previously displayed tabs
- **nicoid:** Prevent different videos from overwriting an existing video information or playback tab
- **nicoid:** Improve restoration of the originating tab when closing a video tab
- **nicoid:** Fix outdated glass-style tab bar backgrounds during scrolling and navigation
- **nicoid:** Fix stale glass-style backgrounds when entering, leaving, or switching multi-selection modes
- **nicoid:** Fix playlist registration from the playback menu and preserve available video metadata
- **nicoid:** Fix loop playback synchronization between the video menu, playback controls, and saved state
- **nicoid:** Fix settings exports failing with valid playlist sorting options
- **nicoid:** Fix document-picker and file-writing compatibility issues when exporting or importing settings
- **nicoid:** Protect existing settings and video title data when backup restoration fails
- **nicoid:** Fix in-app WebView page completion handling for equivalent Niconico Info and lottery page URLs
- **nicoid:** Improve lottery page session initialization and connection error handling
- **nicoid:** Fix incorrect comment timing after resuming playback from buffering or paused states
- **nicoid:** Prevent delayed image callbacks from displaying outdated video thumbnails or interrupting the current thumbnail transition
- **nicoid:** Fix unreleased cached-image streams when decoding video information thumbnails
- **nicoid:** Prevent outdated Cast session callbacks from replacing or disconnecting the current session
- **nicoid:** Prevent playback commands and volume changes from reaching an outdated Cast receiver during session changes

### 🔧 Improvements
- **nicoid:** Expand the in-memory page response cache to 12 entries and improve reuse of previously loaded screens
- **nicoid:** Improve cache expiration handling to retain valid cached pages and reduce redundant requests
- **nicoid:** Improve initial video information transitions without waiting for the entire page to load
- **nicoid:** Reduce redundant login-state checks and reuse valid saved sessions across supported features
- **nicoid:** Improve NicoRepo incremental loading and preserve visible content while additional items load
- **nicoid:** Improve comment list auto-follow performance for time-sorted comments
- **nicoid:** Reduce redundant list and search updates, settings processing, and playlist reordering work
- **nicoid:** Optimize glass-style blur rendering, animation lifecycle handling, and unnecessary memory allocations
- **nicoid:** Reduce patch download size by approximately 5.25% without removing application resources or features
- **nicoid:** Improve compatibility and DEX capacity for future updates

## v2.6.3 (2026-12-24)

### ✨ New Features

- **nicoid:** Add an option to remember the mini player size and position, enabled by default

### 🐛 Bug Fixes

- **nicoid:** Fix the top tab bar overlapping the video player and unexpected vertical layout shifts when navigating within video tabs
- **nicoid:** Fix the top glass tab bar obscuring fixed page headers and controls, including Shorts and Series on creator pages
- **nicoid:** Fix the multi-selection bar overlapping the top tab bar
- **nicoid:** Fix multi-selection targeting the wrong list when related videos are displayed
- **nicoid:** Fix video information opening outside the current tab when opened from playlists with tab mode enabled
- **nicoid:** Fix the current page closing unexpectedly when opening related videos from video information
- **nicoid:** Fix missing video durations and incorrect total playback duration when adding multiple videos to playlists
- **nicoid:** Fix video durations and publication dates being lost when moving duplicate playlist entries
- **nicoid:** Fix creator pages returning to the profile overview instead of restoring the last page within the same tab after restarting the app
- **nicoid:** Fix unnecessary full-page secure connection errors in Niconico Info and lottery pages when secondary resources fail to load
- **nicoid:** Fix paused or stopped videos resuming automatically when switching from normal playback to the mini player
- **nicoid:** Fix memory retention when leaving or recreating screens in multi-selection mode
- **nicoid:** Fix comment timing advancing during buffering, playback suppression, or other non-playing states
- **nicoid:** Fix conflicts between simultaneous local playback sessions using the legacy playback relay
- **nicoid:** Fix malformed watch URLs interfering with navigation to videos with valid IDs
- **nicoid:** Fix malformed values being displayed as valid video statistics
- **nicoid:** Fix compatibility issues when opening download and Cast selection dialogs on Android 8 and 8.1
- **nicoid:** Fix MP4 and MP3 processing compatibility and incomplete sample handling on older Android versions

### 🔧 Improvements

- **nicoid:** Move multi-selection to the overflow menu directly below Playback Queue on search, ranking, related video, and creator video lists
- **nicoid:** Unify glass effects for top and bottom multi-selection bars and tab bars using the shared glass settings
- **nicoid:** Improve glass effects while scrolling, switching screens, and exiting multi-selection mode
- **nicoid:** Refine the video information overflow menu order for faster access to playback, related videos, downloads, and queue controls
- **nicoid:** Improve playlist duration recovery using available local metadata while preserving unknown durations and existing valid values
- **nicoid:** Improve mini player positioning across screen sizes and orientation changes
- **nicoid:** Strengthen HTTPS certificate hostname verification and authentication cookie handling for legacy playback connections
- **nicoid:** Improve in-app WebView security and restrict unsupported or unsafe link schemes
- **nicoid:** Update Media3 to 1.11.2 with updated audio playback timing components
- **nicoid:** Update Okio to 3.19.0 and modernize bundled Kotlin and supporting networking libraries
- **nicoid:** Update AndroidX, Kotlin, and other supporting libraries used by Cast
- **nicoid:** Refresh the supporting libraries used by Material 3 Expressive progress indicators, switches, checkboxes, and shared controls
- **nicoid:** Reduce redundant legacy library code while preserving application compatibility
- **nicoid:** Update the development and patching toolchains and improve dependency management

## v2.6.2 (2026-12-24)

### ✨ New Features

- **nicoid:** Add an option to continue video playback when switching tabs, enabled by default
- **nicoid:** Add independent continuous playback and shuffle controls for playlists
- **nicoid:** Add a split playback button to playlists with normal, popup, background, and fullscreen playback options
- **nicoid:** Add direct playback from the playlist list
- **nicoid:** Add search functionality for playlists and folders
- **nicoid:** Add video search within playlists by title, uploader, and video ID
- **nicoid:** Add playback of filtered playlist search results
- **nicoid:** Add playlist cover thumbnails, video counts, and total playback duration
- **nicoid:** Add an alternative local settings export option for Amazon devices

### 🐛 Bug Fixes

- **nicoid:** Fix a compatibility issue that could prevent patches from appearing in Morphe Manager on Android 8
- **nicoid:** Fix overflow and cascading menu compatibility issues affecting older Android versions and foldable devices
- **nicoid:** Fix missing video publication dates when adding multiple videos to playlists
- **nicoid:** Fix incorrect playlist sorting by video publication date
- **nicoid:** Fix incorrect navigation through the uncategorized folder when returning from playlists
- **nicoid:** Fix incorrect playlist tab titles and icons when navigating between folders
- **nicoid:** Fix playlist scroll position and navigation state restoration
- **nicoid:** Fix missing, duplicated, or outdated multi-selection icons in My Lists, Watch Later, and watch history
- **nicoid:** Fix playlist items being obscured by the floating action button
- **nicoid:** Fix playback crashes when switching between tabs
- **nicoid:** Fix playback stopping when tab playback continuity is enabled
- **nicoid:** Fix unintended playback resumption when switching tabs while paused
- **nicoid:** Fix playback initialization issues when opening videos in new tabs
- **nicoid:** Fix playback initialization for directly playable HLS streams
- **nicoid:** Fix continuous playback and shuffle settings not being applied correctly from playlist entries
- **nicoid:** Fix incorrect playback queue handling when switching playback modes
- **nicoid:** Fix incorrect video selection and duplicate entries in general playback queues
- **nicoid:** Fix unintended playlist looping when continuous playback reaches the end
- **nicoid:** Fix incorrect playback positions when the same video appears multiple times in a playlist
- **nicoid:** Fix playback conflicts caused by delayed events from previous videos

### 🔧 Improvements

- **nicoid:** Redesign the playlist and folder interface with a more compact and modern layout
- **nicoid:** Redesign playlist detail screens with compact headers and improved playback controls
- **nicoid:** Redesign playlist creation menus with Material 3 Expressive-inspired styling
- **nicoid:** Add animated transitions to playlist creation buttons and menus
- **nicoid:** Improve playlist video cards with consistent thumbnail sizes, metadata, and statistics
- **nicoid:** Improve playlist sorting, searching, selection, and reordering controls
- **nicoid:** Improve playlist and folder item count displays
- **nicoid:** Unify multi-selection interfaces, icons, selection indicators, and action buttons across supported screens
- **nicoid:** Extend glass effects to the bottom tab bar on playlist screens
- **nicoid:** Improve glass effects during side menu gestures and transitions
- **nicoid:** Improve split playback button colors and visibility across light, dark, and AMOLED themes
- **nicoid:** Refine playback button sizes and spacing for a more compact interface
- **nicoid:** Unify auxiliary action buttons across video details, related works, series, activity feeds, shorts, channels, and follower lists
- **nicoid:** Improve button spacing and visual consistency across supported screens
- **nicoid:** Improve playlist playback integration with the multi-tab system
- **nicoid:** Preserve playback queues and positions when switching between normal, popup, background, and fullscreen playback
- **nicoid:** Improve playback queue stability when searching, sorting, or modifying playlists
- **nicoid:** Improve manual playback queue handling and transitions between videos
- **nicoid:** Improve playback state restoration and lifecycle management
- **nicoid:** Improve compatibility with older Android versions

## v2.6.1 (2026-12-23)

### ✨ New Features

* **nicoid:** Add playback speed, video quality, Cast, ambient mode, comment visibility, loop playback, and fullscreen controls to the video menu
* **nicoid:** Add direct comment input without opening a separate dialog
* **nicoid:** Add automatically expanding comment input fields
* **nicoid:** Add a floating comment input panel for fullscreen playback
* **nicoid:** Add a dark mode toggle to in-app WebViews
* **nicoid:** Add adjustable inertial movement duration for popup playback and mini players
* **nicoid:** Add more cache capacity options

### 🐛 Bug Fixes

* **nicoid:** Fix crashes when opening WebView content from My Page
* **nicoid:** Fix loading failures on official Niconico service pages
* **nicoid:** Fix automatic comment scrolling not being disabled when manually scrolling the comment list
* **nicoid:** Fix inconsistent comment list row heights
* **nicoid:** Fix double-tap seeking not working during fullscreen playback in newly opened tabs
* **nicoid:** Fix incorrect display of the screen cutout area during fullscreen playback
* **nicoid:** Fix incorrect playback speed displayed in the video menu
* **nicoid:** Fix missing glass effects on the playback speed dialog
* **nicoid:** Fix missing glass effects on the bottom tab bar during video playback
* **nicoid:** Fix comment input being cleared when posting fails
* **nicoid:** Fix duplicate comment submissions
* **nicoid:** Fix loss of unsent comments and commands when recreating the playback screen
* **nicoid:** Fix inconsistent alignment of comment input controls

### 🔧 Improvements

* **nicoid:** Redesign the video playback menu with a compact grouped layout
* **nicoid:** Redesign the comment command dialog with improved selection controls and color palettes
* **nicoid:** Unify comment input interfaces across normal and fullscreen playback
* **nicoid:** Improve keyboard handling during fullscreen comment input
* **nicoid:** Unify playback speed dialogs across playback controls and the video menu
* **nicoid:** Improve playback speed and video quality state synchronization
* **nicoid:** Simplify cache and media saving controls in the video menu
* **nicoid:** Redesign My Page with a more compact layout
* **nicoid:** Unify in-app WebView interfaces and navigation controls
* **nicoid:** Improve compatibility with official Niconico web services
* **nicoid:** Improve WebView loading indicators
* **nicoid:** Improve sliders with default value indicators, snapping, and haptic feedback
* **nicoid:** Improve comment frame rate adjustment with discrete slider values
* **nicoid:** Improve shared NG level and cache capacity settings
* **nicoid:** Improve setting descriptions and default value handling
* **nicoid:** Enable multiple tabs by default
* **nicoid:** Refine Material 3 Expressive components across the app
* **nicoid:** Improve glass effects and ambient lighting consistency
* **nicoid:** Unify chevron icons across the app
* **nicoid:** Optimize playback control state updates
* **nicoid:** Optimize internal DEX organization and capacity

## v2.6.0 (2026-12-22)

### ✨ New Features

* **nicoid:** Introduce Material 3 Expressive components across settings, playback controls, dialogs, and other parts of the app
* **nicoid:** Redesign My Page with a compact profile, account statistics, and organized shortcuts to libraries, notifications, and services
* **nicoid:** Add direct access to personal notifications, Niconico Info, Creator Support, campaigns, and other Niconico services from My Page
* **nicoid:** Open supported Niconico services in an integrated WebView using the current login session
* **nicoid:** Add light and dark mode switching, reload controls, and connection diagnostics to supported in-app web pages
* **nicoid:** Add dedicated tabs for followers, followed Mylists, and series from My Page
* **nicoid:** Add a compact layout option to NicoRepo
* **nicoid:** Add NicoRepo search by video title and creator name
* **nicoid:** Add a searchable following list with multiple creator selection to NicoRepo
* **nicoid:** Show relative event timestamps in both standard and compact NicoRepo layouts
* **nicoid:** Allow opening creator profiles in tabs by long-pressing creator icons in NicoRepo
* **nicoid:** Add a split playback button to Video Info for normal, popup, background, and fullscreen playback
* **nicoid:** Add direct access to related videos from the Video Info menu
* **nicoid:** Add default value indicators to supported settings sliders
* **nicoid:** Allow dismissing the tab restoration bar by swiping in either direction

### 🐛 Bug Fixes

* **nicoid:** Fix a crash when opening video menus in NicoRepo
* **nicoid:** Fix certain creator tabs becoming inaccessible after switching between tabs
* **nicoid:** Fix adjacent video tabs becoming unresponsive while NicoRepo is open
* **nicoid:** Fix closed creator tabs remaining visible after removal
* **nicoid:** Restore the originating tab when closing a related videos tab
* **nicoid:** Keep uploaded videos, Shorts, and series within the current creator tab
* **nicoid:** Restore the previously selected creator section after restarting the app
* **nicoid:** Fix unnecessary tab bar movement when switching, closing, or navigating within tabs
* **nicoid:** Prevent white flashes when navigating between pages within the same tab
* **nicoid:** Fix the entire tab bar disappearing when opening the side menu
* **nicoid:** Prevent multi-selection controls from overlapping the bottom tab bar
* **nicoid:** Fix supported My Page services failing to load due to restricted navigation and resource requests
* **nicoid:** Fix links within supported Niconico web pages failing to open, including news articles and campaign pages
* **nicoid:** Restore supported in-app web pages after screen rotation or activity recreation
* **nicoid:** Prevent WebView loading screens from remaining visible indefinitely
* **nicoid:** Fix glass blur settings not being applied correctly during normal and fullscreen playback
* **nicoid:** Fix missing glass styling in dialogs, nested menus, video lists, and creator pages
* **nicoid:** Fix misaligned glass backgrounds in dialogs and dropdown menus
* **nicoid:** Fix playback button background flickering while scrolling through Video Info
* **nicoid:** Fix inconsistent button styling and checkbox alignment in selection screens
* **nicoid:** Fix ranking selection controls and loading indicators displaying incorrectly
* **nicoid:** Improve text contrast in NicoRepo when using custom themes

### 🔧 Improvements

* **nicoid:** Expand Material 3 styling to sliders, switches, buttons, selection controls, and progress indicators
* **nicoid:** Refine glass styling across navigation bars, playback controls, menus, dialogs, and selection bars
* **nicoid:** Improve the consistency of icons, spacing, rounded corners, and accent colors throughout the app
* **nicoid:** Refine slider thickness, thumb appearance, and default value markers for more precise adjustments
* **nicoid:** Modernize comment display settings and playback speed controls
* **nicoid:** Add swipe animations when switching between NicoRepo filters
* **nicoid:** Unify NicoRepo video menus with standard video list menus
* **nicoid:** Improve the layout and usability of the NicoRepo following list
* **nicoid:** Improve NicoRepo and settings search by normalizing Hiragana, Katakana, and full-width and half-width characters
* **nicoid:** Expand settings search to include nested settings and available options
* **nicoid:** Add distinct tab icons for Video Info, playback, creator profiles, and followed content
* **nicoid:** Reduce unused space in inactive tabs and improve close button placement
* **nicoid:** Improve loading feedback when opening Video Info
* **nicoid:** Display detected resolutions in mobile network video quality settings
* **nicoid:** Refine multi-selection controls in Mylists, playlists, and watch history
* **nicoid:** Unify WebView navigation controls across My Page, NicoNico Ads, and login screens
* **nicoid:** Reduce bright flashes when opening web pages in dark mode
* **nicoid:** Improve loading animations for Shorts, downloads, cache operations, and NicoNico Ads
* **nicoid:** Improve accessibility announcements for selected tabs, display modes, and playback controls
* **nicoid:** Reduce unnecessary network requests when retrieving video and series information
* **nicoid:** Reduce redundant glass background rendering and animation processing
* **nicoid:** Optimize live stream URL parsing, thumbnail extraction, and cache file processing

## v2.5.6 (2026-12-20)

### ✨ New Features
* **nicoid:** Add the current video to a local playlist directly from the playback menu

### 🐛 Bug Fixes
* **nicoid:** Apply video menu visibility and order settings correctly to popup and background playback
* **nicoid:** Show Add to Mylist and Add to Temporary Mylist in watch history when available

## v2.5.5 (2026-12-20)

### 🐛 Bug Fixes
* **nicoid:** Apply glass styling to the Content Filter and playback button customization dialogs
* **nicoid:** Keep the underlying dialog visible and blurred when glass dialogs overlap
* **nicoid:** Respect saved NG command filters, including color commands, in videos and live streams
* **nicoid:** Prevent newly loaded video comments from disappearing when NG settings change during loading

## v2.5.4 (2026-12-20)

### 🐛 Bug Fixes
* **nicoid:** Fix stale rendering callbacks after video player release
* **nicoid:** Fix duplicate timer scheduling during popup playback transitions
* **nicoid:** Fix stale comment callbacks when switching NicoLive streams
* **nicoid:** Fix tab scroll position loss when rebuilding the tab bar
* **nicoid:** Fix stale scroll restoration callbacks interfering with tab navigation
* **nicoid:** Fix residual video background colors in glass-style UI

### 🔧 Improvements
* **nicoid:** Optimize video player lifecycle and asynchronous processing
* **nicoid:** Optimize video rendering during window resizing
* **nicoid:** Optimize comment rendering and synchronization overhead
* **nicoid:** Reduce unnecessary processing when comments are hidden
* **nicoid:** Optimize tab selection and scroll restoration
* **nicoid:** Optimize glass-style UI rendering and gradient updates
* **nicoid:** Reduce memory allocations during image cache key generation
* **nicoid:** Improve overall performance and stability

## v2.5.3 (2026-12-19)

### ✨ New Features
* **nicoid:** Add a separate glass-style controls setting for normal playback, off by default
* **nicoid:** Extend the fullscreen glass style to the top toolbar and the area around the seek bar

### 🐛 Bug Fixes
* **nicoid:** Restore vertical swipe actions, including volume and brightness controls, during in-tab playback
* **nicoid:** Respect the video opening preference when opening Video Info from popup playback
* **nicoid:** Fix the settings list jumping briefly when a checkbox is toggled
* **nicoid:** Restore taps and dragging on the landscape split-view divider during in-tab playback
* **nicoid:** Resume scrolling comments when playback is manually retried in the same player after a video loading error
* **nicoid:** Fix the solid background showing outside the rounded corners of the tab bar in ambient mode
* **nicoid:** Hide outlines on glass-style playback controls when the outline setting is off
* **nicoid:** Fix misaligned backgrounds in glass-style dropdown menus in search and watch history
* **nicoid:** Draw playback time labels above the comment activity graph where they overlap
* **nicoid:** Keep the Undo bar clear of the bottom tab bar so it remains tappable after closing a tab
* **nicoid:** Dismiss stale Undo bars after restoring a tab and preserve other tab changes when canceling a reorder

### 🔧 Improvements
* **nicoid:** Reduce redundant updates while dragging the popup player and adjust its inertia after release
* **nicoid:** Reduce per-row processing while scrolling video lists such as search results, watch history, and rankings
* **nicoid:** Remove the shadow from the Niconico Ad button to match the neighboring controls

## v2.5.2 (2026-12-16)

### 🐛 Bug Fixes

- **nicoid:** Fix black video when returning from background or popup playback to normal or fullscreen playback
- **nicoid:** Restore playback position and scrolling comments on return, and fix the Back action failing to resume background playback afterward
- **nicoid:** Prevent old media controls and notifications from lingering after returning to the player or interrupting the return
- **nicoid:** Restore the second-tap gesture on the mini-player to return to normal playback
- **nicoid:** Fix incorrect fullscreen return labels, fullscreen choices reverting for taps and links, and playback speed summaries disagreeing with the actual speed
- **nicoid:** Prevent duplicate entries in local watch history and keep the list in sync after deletion
- **nicoid:** Fix single-item deletion unexpectedly entering selection mode in local and account watch history
- **nicoid:** Fix Niconico Live failing to reconnect on resume when a retry became due while paused
- **nicoid:** Fix Niconico Live comment positioning after changes to the player size, comment size, or font
- **nicoid:** Clean up failed MP4 and MP3 download starts and prevent stale progress notifications
- **nicoid:** Prevent exporting backups that are too large to restore and allow retrying if the file picker fails

### 🔧 Improvements

- **nicoid:** Reduce repeated font and text size updates when drawing Niconico Live comments with different colors or opacity
- **nicoid:** Avoid unnecessary reads during out-of-range or cancelled seeks when the video server ignores byte-range requests

## v2.5.1 (2026-12-15)

### 🐛 Bug Fixes

- **nicoid:** Fix horizontal swipes on the video switching tabs instead of seeking
- **nicoid:** Fix the background playback bar briefly appearing after closing the mini-player
- **nicoid:** Avoid reusing cached search results when Android manages cookies for the request

### 🔧 Improvements

- **nicoid:** Reduce memory allocations when loading cached Shorts thumbnails

## 2.5.0 (2026-12-14)

## ✨ New Features

* **nicoid:** Open video playback, video information, and related videos in tabs
* **nicoid:** Choose whether to open videos in the same video tab, in a new tab, or using the previous behavior
* **nicoid:** Long-press a video tab to view its history and jump back to an earlier video
* **nicoid:** Add optional glass styling for dialogs, menus, the tab bar, the side menu, fullscreen controls, and NicoLive navigation and refresh controls
* **nicoid:** Add a glass preview, adjustable blur strength, and an optional border under Appearance

## 🐛 Bug Fixes

* **nicoid:** Fix fixed-quality playback choosing a lower resolution for portrait Shorts
* **nicoid:** Prevent a pending resume operation from overriding Go Live in NicoLive
* **nicoid:** Preserve result counts when loading cached search results
* **nicoid:** Allow playback session setup to retry if audio-output monitoring fails to initialize

## 🔧 Improvements

* **nicoid:** Preserve playback position and play or pause state when returning to a video tab from pop-up, mini-player, or background playback
* **nicoid:** Respect the configured app-switch, resume, and Back actions when playing in a video tab
* **nicoid:** Reuse recent video tabs without unnecessary reloads or autoplay, and cancel pending work when the selected tab changes
* **nicoid:** Reduce fullscreen control icon sizes and tighten spacing below the seek bar without shrinking touch targets
* **nicoid:** Toggle mini-player controls without collapsing the player into the title strip
* **nicoid:** Reduce redundant redraw requests and text measurements for NicoLive comments, and reduce temporary allocations when reading video comment settings
* **nicoid:** Skip redundant view updates when recycling video list rows
* **nicoid:** Apply the same validation rules when importing and exporting settings
* **nicoid:** Keep raw network exception details out of search and related-video diagnostic logs

## 2.4.7 (2026-12-13)

## 🐛 Bug Fixes

* **nicoid:** Fix patching failures caused by Morphe Manager using a cached version of the previous patch bundle

## 2.4.6 (2026-12-13)

## ✨ New Features

* **nicoid:** Add an uploader information option to video context menus
* **nicoid:** Redesign settings summaries to distinguish setting values from descriptions using accent colors and typography

## 🐛 Bug Fixes

* **nicoid:** Fix comment frame rate requests not being applied correctly on Android 15 and later
* **nicoid:** Fix missing English and Traditional Chinese translations in video menus and watch history
* **nicoid:** Fix unnecessary warnings during patching with newer versions of Morphe

## 🔧 Improvements

* **nicoid:** Improve compatibility with Android 17
* **nicoid:** Optimize video and live comment rendering
* **nicoid:** Optimize live comment delivery and synchronization
* **nicoid:** Optimize landscape split-screen layout processing
* **nicoid:** Optimize HLS playlist processing
* **nicoid:** Optimize video list rendering and numeric formatting
* **nicoid:** Improve memory management and thumbnail cache handling
* **nicoid:** Improve WebView security for login and Nico Nico Advertising
* **nicoid:** Improve privacy by preventing sensitive information from appearing in diagnostic logs
* **nicoid:** Simplify language settings by moving the app language option to General and removing the obsolete comment and video details language option
* **nicoid:** Improve the appearance of the saved login information indicator

## 2.4.5 (2026-12-11)

## ✨ New Features

* **nicoid:** Add low-latency viewing and automatic live catch-up settings for NicoLive, both enabled by default
* **nicoid:** Add configurable visibility for the landscape split-screen adjustment handle

## 🐛 Bug Fixes

* **nicoid:** Fix ambient mode rendering after returning from popup playback in landscape split-screen mode
* **nicoid:** Apply the popup corner radius setting to NicoLive playback
* **nicoid:** Honor the low-latency setting when there is no previous playback position to resume
* **nicoid:** Remove the duplicate NicoLive resume setting from the video list and menu category

## 🔧 Improvements

* **nicoid:** Improve NicoLive catch-up behavior and the control for jumping to the latest playback position
* **nicoid:** Improve NicoLive settings accessibility and localization
* **nicoid:** Standardize the description format for the landscape split-screen adjustment setting

## 2.4.4 (2026-12-09)

## ✨ New Features

* **nicoid:** Add an adjustable split-screen layout for landscape playback with real-time video resizing
* **nicoid:** Save the landscape split-screen width and restore it in later playback sessions

## 🐛 Bug Fixes

* **nicoid:** Fix an app crash when starting video playback after connecting to a Cast device

* **nicoid:** Fix media playback controls remaining visible and unresponsive after removing the app from Recents
* **nicoid:** Fix the local watch history not respecting the configured retention limit
* **nicoid:** Keep the current scroll position when refreshing the local watch history

## 🔧 Improvements

* **nicoid:** Improve ambient mode rendering in the adjustable landscape layout
* **nicoid:** Wrap long comments instead of truncating them in the split-screen comment list

## 2.4.3 (2026-12-08)

## 🐛 Bug Fixes

* **nicoid:** Fix unintended horizontal swipe seeking in normal and fullscreen playback when the setting is disabled ([#191](https://github.com/chikuwadon/nicoid-re-patches/issues/191))
* **nicoid:** Improve discovery compatibility for Cast devices that do not appear in the device picker

## 🔧 Improvements

* **nicoid:** Improve Predictive Back handling in video screens on Android 13 and later
* **nicoid:** Centralize playback position and play state used when switching playback modes
* **nicoid:** Improve gesture compatibility with settings saved by older versions

## 2.4.2 (2026-12-08)

## 🐛 Bug Fixes

* **nicoid:** Fix delayed comment display in NicoLive TV commentary streams
* **nicoid:** Fix playback quality and comment visibility not being preserved when switching between normal and popup playback
* **nicoid:** Prevent outdated search suggestions, list updates, and thumbnail loading results from being applied
* **nicoid:** Fix compatibility issues with legacy settings and settings backups

## 🔧 Improvements

* **nicoid:** Improve Google Cast device discovery with active scanning and continuous device list updates
* **nicoid:** Unify the Cast device selection dialog across playback controls and settings
* **nicoid:** Improve Cast device selection dialog layout and item spacing
* **nicoid:** Improve Cast discovery lifecycle management
* **nicoid:** Disable the Cast disconnect and logout options when unavailable
* **nicoid:** Improve playback position and playback state management across floating playback modes
* **nicoid:** Preserve playback quality and comment preferences when initiating Cast playback
* **nicoid:** Adjust the inertial movement duration of popup playback and mini players
* **nicoid:** Improve Predictive Back behavior in login and NicoLive screens
* **nicoid:** Optimize asynchronous processing and screen lifecycle management
* **nicoid:** Improve playback preference management and backward compatibility
* **nicoid:** Improve patching reliability with automatic fallback for dependency optimization failures
* **nicoid:** Improve compatibility with Morphe Patcher

## 2.4.1 (2026-12-07)

## ✨ New Features

* **nicoid:** Add a customizable Cast button to normal, fullscreen, and popup playback controls with device selection and disconnection support
* **nicoid:** Add optional inertial movement for popup playback and mini players in Niconico Video and Niconico Live, enabled by default

## 🐛 Bug Fixes

* **nicoid:** Fix crashes when opening the Cast device selection dialog by correcting inconsistent Cast SDK type references
* **nicoid:** Fix keyword and tag searches from the home screen returning to a previously selected tab without displaying results
* **nicoid:** Fix popup playback windows being unable to reach the bottom of the available screen area
* **nicoid:** Fix the inertial movement setting disappearing after changing the app language
* **nicoid:** Fix missing localization of the video tag chip display setting title and description

## 🔧 Improvements

* **nicoid:** Refine the Cast device selection dialog with a compact layout, device icons, discovery indicators, and connection status controls
* **nicoid:** Standardize playback control icon sizes, alignment, stroke widths, and customization previews
* **nicoid:** Unify rounded ripple effects for playback controls, including comment posting and video information buttons in fullscreen playback
* **nicoid:** Refine floating player movement with smooth deceleration, velocity-sensitive dragging, screen boundary handling, and immediate interruption on touch
* **nicoid:** Move the inertial movement setting to Player controls and the video tag chip display setting to Video lists and menus

## 2.4.0 (2026-12-04)

## ✨ New Features

* **nicoid:** Add an optional playback timestamp display above the seek bar while seeking
* **nicoid:** Add an explicit Auto video quality option to normal playback, popup playback, and mobile network settings
* **nicoid:** Add seamless video quality switching without restarting playback when supported
* **nicoid:** Add Predictive Back support to compatible screens on Android 13 and later while preserving existing Back button behavior
* **nicoid:** Add smooth sliding animations to selected tab indicators
* **nicoid:** Add entrance and exit animations to dialogs and popup menus
* **nicoid:** Add subtle entrance animations to settings screens and various video lists
* **nicoid:** Add fade-in animations for newly loaded video thumbnails

## 🐛 Bug Fixes

* **nicoid:** Fix incorrect fixed video quality selection during normal, popup, and Cast playback
* **nicoid:** Fix excessively low initial video quality and delayed recovery on fast network connections
* **nicoid:** Fix intermittent loss of video list scroll positions after restarting the app
* **nicoid:** Fix scroll restoration failing when the previous position is beyond the initially loaded page
* **nicoid:** Fix video lists unexpectedly jumping to the top or shifting position after refreshing
* **nicoid:** Fix scroll restoration being unintentionally interrupted by horizontal tab gestures
* **nicoid:** Fix thumbnail flickering and interrupted fade-in animations when refreshing video lists
* **nicoid:** Fix uneven scrolling comment motion on 120Hz displays when the comment frame rate is set to 60fps
* **nicoid:** Fix inconsistent background colors and visible bands in dropdown menus
* **nicoid:** Fix incorrect or missing settings dialog titles
* **nicoid:** Fix inconsistent button padding, icon alignment, and touch feedback
* **nicoid:** Fix potential drawable rendering and touch feedback issues when ambient lighting is enabled
* **nicoid:** Improve the positioning and visibility of playback controls when starting queued playback
* **nicoid:** Fix potential cache consistency issues during simultaneous page refresh and cache operations
* **nicoid:** Fix patching failures with newer versions of Morphe Patcher

## 🔧 Improvements

* **nicoid:** Modernize the overall UI and UX with consistent rounded surfaces, animations, and touch feedback
* **nicoid:** Redesign popup menus with rounded corners, borderless surfaces, and improved dark mode colors
* **nicoid:** Improve primary and secondary dialog button ripple effects with theme-aware contrast
* **nicoid:** Refine tab designs with rounded selection indicators and capsule-shaped touch feedback
* **nicoid:** Unify translucent touch feedback for play, pause, previous, and next playback controls
* **nicoid:** Improve transitions between playback control icons
* **nicoid:** Unify touch feedback for like, follow, and NicoLive controls
* **nicoid:** Improve consistency of icons, colors, padding, and spacing throughout the app
* **nicoid:** Respect system animation settings across newly introduced UI transitions
* **nicoid:** Improve adaptive bitrate estimation using recent measured network performance
* **nicoid:** Accelerate initial video quality recovery without unnecessary playback restarts or forced seeking
* **nicoid:** Improve video list refresh processing while preserving visible video positions
* **nicoid:** Improve deep scroll restoration through automatic loading of previously viewed pages
* **nicoid:** Improve scroll position persistence and restoration responsiveness
* **nicoid:** Add short-lived disk caching for public search and tag results to accelerate tab restoration
* **nicoid:** Optimize page cache invalidation and background cleanup to reduce UI blocking
* **nicoid:** Optimize video thumbnail rendering and avoid redundant image updates
* **nicoid:** Optimize video list processing, row lookup, and layout updates
* **nicoid:** Optimize playback control rendering and reduce unnecessary object allocations
* **nicoid:** Optimize scrolling comment rendering and frame pacing for smoother playback
* **nicoid:** Optimize comment graph rendering and list divider updates
* **nicoid:** Improve network response processing and reduce unnecessary memory allocations
* **nicoid:** Improve NicoLive navigation, rendering efficiency, and background task management
* **nicoid:** Improve compatibility with newer versions of Morphe Manager, Patcher, and Desktop
* **nicoid:** Reduce dependence on specific Morphe Patcher versions to improve long-term compatibility
* **nicoid:** Improve overall application stability, responsiveness, and resource efficiency

## 2.3.2 (2026-12-03)

## 🐛 Bug Fixes

* **nicoid:** Fix scrolling comment stuttering when ambient lighting is enabled
* **nicoid:** Fix patching failures with newer versions of Morphe Manager and Patcher
* **nicoid:** Fix potential cache collisions between requests with different HTTP headers
* **nicoid:** Fix outdated in-flight requests interfering with page refresh operations

## 🔧 Improvements

* **nicoid:** Optimize ambient lighting update frequency to reduce rendering overhead during video playback
* **nicoid:** Reduce APK size by removing unused Google Cast Framework and Google Play Services components
* **nicoid:** Improve dependency management and reduce redundant internal code while preserving compatibility
* **nicoid:** Improve page cache reliability and concurrent request handling
* **nicoid:** Strengthen compatibility with newer versions of Morphe Manager, Patcher, and Desktop
* **nicoid:** Improve overall application stability and performance

## 2.3.1 (2026-12-02)

## 🐛 Bug Fixes

* **nicoid:** Fix a crash when starting video playback caused by an incompatibility in the migrated Google Cast implementation
* **nicoid:** Fix patching failures when using original nicoid v6.49 APKs with identical contents but different ZIP packaging

## 🔧 Improvements

* **nicoid:** Improve original APK integrity verification while maintaining strict protection against modified or corrupted APKs
* **nicoid:** Improve patching compatibility across supported Morphe Patcher versions

## 2.3.0 (2026-12-02)

## ✨ New Features

* **nicoid:** Add an option to synchronize scrolling comment speed with video playback speed
* **nicoid:** Add a chip-style display option for video tags, with the ability to switch back to the traditional list layout
* **nicoid:** Add video tag editing from video information and Shorts screens ([#188](https://github.com/chikuwadon/nicoid-re-patches/issues/188))
* **nicoid:** Add independent playback control customization for normal, fullscreen, and popup playback with interactive previews
* **nicoid:** Add a configurable corner radius for the popup player with a real-time preview
* **nicoid:** Add the total number of search results to the video search results screen

## 🐛 Bug Fixes

* **nicoid:** Fix scrolling comment speed not being correctly updated when changing video playback speed
* **nicoid:** Fix incorrect and outdated like counts in uploaded video lists
* **nicoid:** Fix scrolling comments remaining on the right side of the screen after seeking when comment overlap prevention is enabled
* **nicoid:** Address frame rate and display refresh rate control issues on supported Android devices ([#184](https://github.com/chikuwadon/nicoid-re-patches/issues/184))
* **nicoid:** Fix incorrect settings titles and category assignments
* **nicoid:** Fix low-contrast accent colors and description links in Light mode
* **nicoid:** Fix inconsistent colors in theme and playback control customization previews
* **nicoid:** Fix inconsistent visibility of the popup player close button
* **nicoid:** Fix uneven spacing and inconsistent sizes of playback control buttons
* **nicoid:** Fix unwanted background effects around video tag expansion controls
* **nicoid:** Fix redundant hashtag prefixes in Shorts video tags
* **nicoid:** Fix incorrect calendar alignment and excessive empty space on the right side of the date selection dialog
* **nicoid:** Fix Cast playback queue navigation issues when all entries are skipped, the queue is empty, or the selected index is invalid
* **nicoid:** Fix incorrect Cast device selection when multiple devices have the same name
* **nicoid:** Address a security vulnerability in the legacy Google Play Services Basement implementation (CVE-2022-2390)

## 🔧 Improvements

* **nicoid:** Refine video tag presentation with compact, rounded chips, automatic wrapping, optimized spacing, and improved readability
* **nicoid:** Redesign the video tag editing button and improve its placement in both chip and traditional list layouts
* **nicoid:** Improve the video tag editing dialog, keyboard handling, and tag data refresh processing
* **nicoid:** Unify video tag display and editing behavior between regular videos and Shorts
* **nicoid:** Refine Light mode accent colors and improve color consistency across Light, Dark, AMOLED, Material You, and custom themes
* **nicoid:** Improve theme customization previews to more accurately reflect actual app bar, tab bar, and application colors
* **nicoid:** Reorganize playback control customization settings and improve button visibility, ordering, alignment, and preview layouts
* **nicoid:** Refine popup player controls and redesign the ambient mode icon
* **nicoid:** Redesign the tab switching settings dialog
* **nicoid:** Improve settings organization, descriptions, localization, and visual consistency
* **nicoid:** Optimize search result count handling without additional network requests
* **nicoid:** Improve scrolling comment speed synchronization and rendering behavior during playback speed changes
* **nicoid:** Improve frame rate and display refresh rate management during video playback
* **nicoid:** Refine timestamp synchronization for Niconico Jikkyo to reduce comment delays ([#189](https://github.com/chikuwadon/nicoid-re-patches/issues/189))
* **nicoid:** Modernize Google Play Services and remove obsolete SDK implementations
* **nicoid:** Migrate the legacy Google Cast implementation to the modern Google Cast Framework
* **nicoid:** Improve Cast device discovery, device selection, connection management, and session resumption using official public APIs
* **nicoid:** Modernize Cast message communication, playback state synchronization, callback handling, and volume controls
* **nicoid:** Improve Cast playback queue navigation and skipped item handling
* **nicoid:** Strengthen PendingIntent security in notification and authentication-related processing
* **nicoid:** Migrate legacy video playback, comment authentication, video information, Cast playback, and dictionary URLs from HTTP to HTTPS
* **nicoid:** Strengthen original APK integrity verification to prevent patching modified or corrupted input files
* **nicoid:** Improve compatibility with newer versions of Morphe Manager, Patcher, and Desktop
* **nicoid:** Optimize patching, DEX reconstruction, and internal dependency management
* **nicoid:** Improve overall application stability, security, and performance

## 📝 Note

The patch bundle and patched APK are larger in this release due to the migration to modern Google Play Services and Google Cast Framework, including their required dependencies

## 2.2.0 (2026-11-27)

## ✨ New Features

* **nicoid:** Add pull-to-refresh support to playlists, Mylists, Watch Later, public Mylists, uploaded videos, local viewing history, and cached video lists, allowing users to reload content directly without navigating away from the current screen
* **nicoid:** Add a configurable comment length limit from 1 to 100 characters, including an unlimited option, to provide greater control over comment visibility and readability ([#185](https://github.com/chikuwadon/nicoid-re-patches/issues/185))
* **nicoid:** Add a separate option to apply the comment length limit to fixed top and bottom comments ([#185](https://github.com/chikuwadon/nicoid-re-patches/issues/185))

## 🐛 Bug Fixes

* **nicoid:** Fix unnecessarily low-resolution playback during initial video loading by refining the initial adaptive bitrate selection
* **nicoid:** Reduce unnecessary delays when switching to higher video quality after playback starts
* **nicoid:** Fix inaccurate network bandwidth estimation caused by locally cached video data being treated as network transfers
* **nicoid:** Fix incorrect scroll position restoration when refreshing Mylists, preventing the list from unexpectedly returning to its previous position
* **nicoid:** Improve recovery from temporary loading failures in Mylists, Watch Later, and account viewing history
* **nicoid:** Fix pull-to-refresh indicators remaining visible or behaving inconsistently after requests complete
* **nicoid:** Fix conflicts between pull-to-refresh gestures, vertical scrolling, and touch event handling
* **nicoid:** Fix resource leaks caused by improperly closed streams when reading cached video information, comments, thumbnails, bookmarks, and viewing history
* **nicoid:** Fix potential crashes and race conditions caused by concurrent reading and closing of network response streams
* **nicoid:** Fix inconsistent like status when loading video information from the local cache
* **nicoid:** Fix like button rendering and state synchronization issues when switching between videos
* **nicoid:** Fix residual black overlays caused by incomplete mini player cleanup
* **nicoid:** Prevent unintended playback transitions and unexpected playback resumption after closing the popup player or mini player
* **nicoid:** Fix inconsistent playback state restoration when transitioning between background playback and popup playback
* **nicoid:** Prevent duplicate playback and network requests during transitions between playback modes
* **nicoid:** Fix socket closure errors and improve connection cleanup when shutting down the internal local server
* **nicoid:** Improve related-video retrieval by attempting alternative retrieval paths when the initial tag-based request fails
* **nicoid:** Prevent modern HLS playlist URLs from being incorrectly processed as legacy comment data
* **nicoid:** Correct misplaced playback and comment settings to improve settings organization and consistency

## 🔧 Improvements

* **nicoid:** Extensively modernize the internal networking architecture by migrating legacy communication paths to a more consistent and maintainable HTTP infrastructure
* **nicoid:** Modernize core networking libraries, including OkHttp and Okio, to improve connection management, request handling, stream processing, and compatibility with modern network environments
* **nicoid:** Modernize Kotlin runtime components, Guava, Apache Commons Lang, and related dependencies while reducing reliance on obsolete library implementations
* **nicoid:** Modernize AndroidX components, including AppCompat, Core, Lifecycle, RecyclerView, ViewPager, and SwipeRefreshLayout
* **nicoid:** Improve interoperability between updated libraries and existing application components while maintaining compatibility with supported Android versions
* **nicoid:** Improve Activity lifecycle handling to ensure more consistent initialization, state restoration, and resource cleanup
* **nicoid:** Improve Fragment lifecycle compatibility and reduce potential inconsistencies during screen transitions
* **nicoid:** Improve saved UI state management when navigating between screens, switching tabs, or restoring application state
* **nicoid:** Improve compatibility with modern Android versions through updated framework integrations and lifecycle-aware processing
* **nicoid:** Modernize the pull-to-refresh implementation to provide more consistent refresh behavior across supported screens
* **nicoid:** Improve pull-to-refresh animations, progress indicators, and gesture responsiveness
* **nicoid:** Improve nested scrolling coordination between scrollable content and surrounding UI components
* **nicoid:** Refine swipe gesture recognition to reduce unintended interactions during scrolling and tab navigation
* **nicoid:** Improve fling behavior and scrolling responsiveness, particularly during rapid list navigation
* **nicoid:** Improve touch event processing and gesture conflict resolution across list-based interfaces
* **nicoid:** Improve thumbnail image quality in Android media controls and playback notifications by retrieving more suitable artwork
* **nicoid:** Improve artwork retrieval, retry handling, and fallback behavior when preferred thumbnail images are unavailable
* **nicoid:** Strengthen thumbnail response validation to prevent invalid or incomplete image data from being used
* **nicoid:** Modernize authentication-related communication and improve consistency across authenticated network requests
* **nicoid:** Modernize video information retrieval and improve the handling of network failures and unexpected responses
* **nicoid:** Migrate Mylist and Watch Later communication paths to the modernized networking infrastructure
* **nicoid:** Modernize comment retrieval, including request execution, response processing, and connection lifecycle management
* **nicoid:** Modernize comment posting and improve authenticated request handling
* **nicoid:** Improve video streaming session management, including session initialization, renewal, and cleanup
* **nicoid:** Improve network communication for video downloads and reduce unnecessary connection and stream handling overhead
* **nicoid:** Improve authenticated HTTP request processing through more consistent header and cookie management
* **nicoid:** Improve authentication cookie handling and reduce unnecessary reliance on legacy cookie implementations
* **nicoid:** Strengthen cookie domain and path validation to improve authentication security and request isolation
* **nicoid:** Improve HTTP response validation and error handling across modernized communication paths
* **nicoid:** Improve recovery from interrupted, incomplete, malformed, or otherwise unexpected network responses
* **nicoid:** Improve network request cancellation and connection cleanup to prevent unnecessary background processing
* **nicoid:** Improve input and output stream lifecycle management to reduce resource leaks and redundant allocations
* **nicoid:** Refine initial adaptive bitrate selection to allow more appropriate starting resolutions while preserving existing bandwidth and buffering safeguards
* **nicoid:** Improve bandwidth estimation by separating locally cached data transfers from actual network throughput measurements
* **nicoid:** Optimize scrolling comment rendering to reduce unnecessary per-frame processing and improve rendering efficiency
* **nicoid:** Optimize fixed top and bottom comment rendering to reduce repeated positioning and layout calculations
* **nicoid:** Optimize fixed-comment collision detection and placement to reduce computational overhead when many comments are displayed simultaneously
* **nicoid:** Improve comment rendering efficiency under heavy comment loads while preserving existing comment visibility and placement behavior
* **nicoid:** Improve comment source synchronization and incremental updates to reduce unnecessary reconstruction of active comment data
* **nicoid:** Reduce temporary object allocations and redundant calculations in frequently executed comment rendering paths
* **nicoid:** Improve playback session lifecycle management across normal playback, fullscreen playback, popup playback, mini player, and background playback
* **nicoid:** Improve playback resource ownership, allocation, and release to reduce unnecessary player and rendering resource retention
* **nicoid:** Improve cached video playback handling and coordination between cached content and network-based playback
* **nicoid:** Improve cached file access, stream management, and cleanup to reduce unnecessary resource consumption
* **nicoid:** Remove obsolete HTTP and networking library implementations after migrating their remaining communication paths
* **nicoid:** Remove obsolete advertising SDKs and associated application components that are no longer required
* **nicoid:** Remove unnecessary advertising-related resources, configuration files, and residual references
* **nicoid:** Remove unused AndroidX classes and components while retaining those required by existing application features
* **nicoid:** Remove unused optional library components and redundant compatibility implementations
* **nicoid:** Remove unnecessary annotation, reflection, and auxiliary library components from the final application payload
* **nicoid:** Introduce reference-aware class removal and validation to safely eliminate obsolete classes without breaking required application dependencies
* **nicoid:** Eliminate 5,500 unnecessary classes, reducing the combined class count from 16,914 to 11,414, a reduction of approximately 32.5%
* **nicoid:** Reduce unnecessary memory allocations, retained resources, and processing overhead throughout the application
* **nicoid:** Improve compatibility with recent Morphe Manager and Patcher versions, including support for optimized STRIP_SAFE patch compilation
* **nicoid:** Strengthen network security through modernized communication libraries and stricter connection handling
* **nicoid:** Improve certificate pinning and HTTPS connection validation
* **nicoid:** Strengthen URL, request, input, and response validation across network communication paths
* **nicoid:** Improve protection against excessive memory allocation when processing unexpected or oversized data
* **nicoid:** Address known vulnerabilities by modernizing bundled libraries and removing obsolete dependencies
* **nicoid:** Restrict unnecessary unencrypted network communication and improve secure connection handling
* **nicoid:** Improve privacy protection by reducing the exposure of sensitive authentication and network information in application logs
* **nicoid:** Improve patch build reproducibility and strengthen integrity verification to ensure that published patch bundles match their verified build outputs
* **nicoid:** Extensive application-wide stability improvements, performance optimizations, dependency consolidation, and internal code cleanup

## 2.1.9 (2026-11-24)

### ✨ New Features

* **nicoid:** Add a dedicated option to clear temporary app caches, including thumbnail files and in-memory thumbnail and tab previews, without deleting cached videos, saved MP4 and MP3 files, settings, sign-in information, or viewing history
* **nicoid:** Expand playlist sorting options to include upload date, registration date, title, view count, comment count, Mylist count, and video duration in both ascending and descending order, while retaining custom ordering where supported

### 🐛 Bug Fixes

* **nicoid:** Fix the destination tab preview appearing prematurely when swiping to the tab on the left
* **nicoid:** Fix inconsistent tab transition animations and improve the handling of interrupted swipe gestures
* **nicoid:** Prevent cache deletion from targeting an unintended storage location when the cache destination changes after confirmation
* **nicoid:** Prevent interrupted cache downloads from deleting partial files in an unrelated storage location
* **nicoid:** Prevent potential errors when the cache file inventory cannot be retrieved
* **nicoid:** Fix untranslated cache management settings and confirmation dialogs
* **nicoid:** Fix cache management labels not updating correctly after changing the app language

### 🔧 Improvements

* **nicoid:** Clearly distinguish temporary app cache deletion, cached video deletion, and deletion of cached videos from the old storage location
* **nicoid:** Standardize cache deletion confirmation dialog titles, file size information, descriptions, and layout
* **nicoid:** Improve Japanese, English, and Traditional Chinese translations for cache management and playlist sorting
* **nicoid:** Improve playlist sorting accuracy for video statistics, upload dates, and video duration while preserving existing custom ordering
* **nicoid:** Improve tab transition responsiveness and reduce unnecessary processing when generating tab previews
* **nicoid:** Improve tab state management and release temporary animation resources when leaving a screen
* **nicoid:** Reduce unnecessary object allocations during scrolling-comment rendering
* **nicoid:** Reduce comment rendering overhead and improve recovery diagnostics for drawing failures
* **nicoid:** Optimize thumbnail disk-cache loading to reduce unnecessary memory allocations and data copying
* **nicoid:** Optimize cached video deletion by eliminating redundant video ID extraction
* **nicoid:** Update bundled libraries to improve stability, security, and compatibility

## 2.1.8 (2026-11-22)

### 🐛 Bug Fixes

* **nicoid:** Fix the central play/pause button disappearing when switching between normal and fullscreen playback while the video is paused

### 🔧 Improvements

* **nicoid:** Improve paused fullscreen transitions by keeping playback controls available without waiting for another decoded video frame

## 2.1.7 (2026-11-22)

### 🐛 Bug Fixes

* **nicoid:** Fix videos opened from external links always starting in normal playback regardless of the configured playback method
* **nicoid:** Restore correct external-link playback behavior for the playback selection prompt, video information, popup playback, background playback, and fullscreen playback
* **nicoid:** Fix the normal playback screen shifting underneath the status bar after exiting fullscreen in landscape mode, causing the video information tabs and other content to become obscured

### 🔧 Improvements

* **nicoid:** Apply external-link playback preference changes immediately by synchronizing the corresponding Android link-handling activities without requiring an app restart
* **nicoid:** Preserve existing saved preferences and in-app playback behavior while updating external-link routing
* **nicoid:** Restore status-bar inset handling after fullscreen exit, including repeated transitions, without accumulating extra top spacing

## 2.1.6 (2026-11-21)

### 🐛 Bug Fixes

* **nicoid:** Fix visibly uneven scrolling-comment motion in fullscreen and popup playback even when comment drawing callbacks are running near the configured frame rate
* **nicoid:** Fix excessive comment Canvas processing overhead at larger playback sizes, especially in fullscreen mode, by using hardware-accelerated drawing where supported
* **nicoid:** Prevent comment rendering interruptions and inconsistent presentation when transitioning between normal playback, fullscreen, the in-app mini-player, and popup playback
* **nicoid:** Fix the in-app mini-player's view layout parameters becoming incompatible with their parent after playback view transitions, preventing incorrect sizing and layout failures
* **nicoid:** Fix the app-switch playback preference not changing an existing in-app mini-player or background playback session to popup playback when Popup playback is selected
* **nicoid:** Prevent premature or duplicate popup conversion during app transitions, and avoid launching a popup on screen lock or when the required overlay permission is unavailable
* **nicoid:** Improve continued audio playback with the screen off by retaining the existing foreground media service when Screen-off audio playback is enabled ([#181](https://github.com/chikuwadon/nicoid-re-patches/issues/181))
* **nicoid:** Improve retention of background playback across consecutive videos instead of unexpectedly returning to normal playback ([#122](https://github.com/chikuwadon/nicoid-re-patches/issues/122))
* **nicoid:** Improve recovery from temporary Media3 network failures, including DNS resolution, socket timeouts, and connection errors, without replacing the active media item or playback session
* **nicoid:** Fix the Default playback speed setting showing only its description instead of the currently selected speed
* **nicoid:** Fix fullscreen playback selections being displayed as ordinary playback in certain settings summaries
* **nicoid:** Fix missing or stale selected-value summaries in supported playback, video-quality, startup, history, and display settings

### 🔧 Improvements

* **nicoid:** Accelerate scrolling-comment rendering in normal playback, fullscreen, the in-app mini-player, and popup playback with `Surface.lockHardwareCanvas()` on supported windows
* **nicoid:** Retain the same comment drawing surface when a playback view is moved or resized, and release the owned surface when its `SurfaceTexture` is replaced or destroyed
* **nicoid:** Fall back to the original software Canvas rendering when hardware drawing is unavailable or encounters an error, without changing the video decoder output surface
* **nicoid:** Preserve existing comment movement speed, size, on-screen positions, display lifetime, overlap-prevention behavior, and the configured drawing frame-rate limit while optimizing the drawing pipeline
* **nicoid:** Recheck mini-player view layout compatibility before layout traversal when necessary, while preserving the existing Media3 player, playback queue, and playback position
* **nicoid:** Improve popup handoff reliability with short, bounded retries while retaining the existing background playback session if conversion cannot complete
* **nicoid:** Add bounded Media3 re-preparation attempts for temporary network interruptions without resetting playback position or overriding the user's play/pause intent
* **nicoid:** Show the currently selected value before the descriptions of supported settings, updating the display after preference changes without altering stored preferences or defaults
* **nicoid:** Improve the Japanese, English, and Traditional Chinese descriptions for supported playback and display settings

## 2.1.5 (2026-11-20)

### ✨ New Features

* **nicoid:** Add Select multiple to video-list menus for search results, rankings, related videos, public Mylists, and other supported video lists
* **nicoid:** Allow multiple selected videos to be added together to local playlists and folders, account Mylists, or the Temporary Mylist
* **nicoid:** Support choosing an existing account Mylist or creating a new Mylist when registering multiple videos
* **nicoid:** Add a persistent multi-selection button beside the sort control in local playlists, Mylists, the Temporary Mylist, viewing histories, and the cache list

### 🐛 Bug Fixes

* **nicoid:** Fix scrolling-comment rendering being limited to approximately 39–40fps even when 60fps was selected, by synchronizing drawing with the display VSYNC
* **nicoid:** Fix a Media3 playback stall where seeking could leave playback in BUFFERING without progress, using a bounded recovery that preserves the playback position and the user's play/pause intent
* **nicoid:** Prevent stalled-seek recovery from affecting paused playback, active scrubbing, a changed media item, or a player being handed off or released
* **nicoid:** Fix stale comment frame callbacks interfering with new scheduling when switching or restoring playback views
* **nicoid:** Fix scrolling-comment layout inconsistencies when the viewport or comment display dimensions change, while preserving the timing, lane, and lifetime of comments already on screen
* **nicoid:** Prevent newly arriving scrolling comments from unnecessarily overlapping when Prevent comments from overlapping is enabled, waiting briefly for space and omitting only comments that still cannot be placed
* **nicoid:** Fix Select multiple in video-list menus failing to start the native selection mode in certain lists
* **nicoid:** Remove the inappropriate Delete action from multi-selection footers in discovery lists such as search results and rankings, replacing it with Add
* **nicoid:** Avoid displaying a redundant Add action in Mylists and saved lists that already provide the relevant Move operation
* **nicoid:** Fix multi-selection controls failing to follow the current selection state after entering the mode through an alternate action
* **nicoid:** Fix the cache-list selection button targeting a hidden sort control instead of the currently visible sort bar
* **nicoid:** Improve local-playlist deletion confirmation text so it identifies the number of selected videos and, where available, the affected titles instead of showing only a number
* **nicoid:** Fix untranslated Playback queue, Select multiple, Select all, Deselect all, Move, Done, and related video-list actions and dialogs
* **nicoid:** Fix newly added selection and registration dialogs not consistently following the language selected inside the app
* **nicoid:** Fix incorrect localization of uploader video-list titles in English and Traditional Chinese
* **nicoid:** Fix a duplicated Refresh action in the NicoReport three-dot menu
* **nicoid:** Fix the NicoReport three-dot menu showing items left over from a previously opened tab, including playlist-specific actions, instead of its own Refresh action

### 🔧 Improvements

* **nicoid:** Let the selection button switch between entering multi-selection mode and finishing it, with synchronized icons and selection state
* **nicoid:** Add Add to multi-selection actions in both local and account viewing histories while retaining their existing Delete action
* **nicoid:** Show the selection count and provide Select all, Deselect all, and Done controls when selecting videos in supported lists
* **nicoid:** Add a cache/storage icon to the left of the Cache list tab title in the bottom tab bar
* **nicoid:** Use `Choreographer.FrameCallback` and nanosecond-based frame deadlines for more consistent comment rendering across supported screen refresh rates and configured frame rates
* **nicoid:** Skip obsolete frame deadlines rather than issuing rapid catch-up draws when rendering falls behind
* **nicoid:** Retain the optimized direct-text comment renderer and remove the experimental Bitmap cache and its temporary comparison setting after performance evaluation
* **nicoid:** Reduce unnecessary comment overlap in normal scenes while preserving dense danmaku when overlap prevention is disabled; previously retrieved comments remain available in the comment list
* **nicoid:** Improve admission of scrolling comments under crowded conditions by checking additional pending entries instead of allowing a blocked leading entry to stall the queue
* **nicoid:** Refine comment rendering diagnostics to help distinguish frame pacing, glyph-drawing time, and total drawing-call time
* **nicoid:** Display the currently selected value before the existing Drawing frame rate setting description, without changing its wording, available choices, stored value, or default
* **nicoid:** Improve the readability and touch accessibility of multi-selection controls
* **nicoid:** Keep existing list sorting, custom playlist order, and Move behavior while providing faster access to multi-selection
* **nicoid:** Deduplicate selected video IDs before batch registration while preserving their displayed order and available video metadata
* **nicoid:** Process account Mylist additions sequentially, guard against duplicate concurrent submissions, and report successful, skipped, and failed registrations as applicable
* **nicoid:** Preserve existing playlist storage and duplicate-detection behavior when adding several videos to a local playlist
* **nicoid:** Improve Japanese, English, and Traditional Chinese labels for multi-selection, playback queue, registration actions, deletion confirmations, and related dialogs
* **nicoid:** Improve Media3 seek recovery safeguards and isolate network-client resources by media source while retaining existing playback and handoff behavior

## 2.1.4 (2026-11-20)

### 🐛 Bug Fixes

* **nicoid:** Fix scrolling comments disappearing when overlap prevention is turned off during playback
* **nicoid:** Fix deferred scrolling comments appearing partway across the screen instead of entering from the right edge
* **nicoid:** Prevent comments already on screen from unexpectedly changing speed or vertical position when additional comments arrive or display settings change
* **nicoid:** Fix scrolling comments becoming stuck in crowded scenes by briefly waiting for space, then allowing controlled overlap without discarding comments

### 🔧 Improvements

* **nicoid:** Significantly reduce scrolling comment processing overhead by indexing comment timestamps and avoiding redundant full-list scans
* **nicoid:** Optimize lane collision calculations to reduce unnecessary overlap when space is available while preserving dense danmaku in crowded scenes
* **nicoid:** Spread large bursts of comment preparation and placement across successive frames, preserving comment order and retaining pending comments without dropping them
* **nicoid:** Reduce comment rendering overhead by sharing playback-time samples, reusing drawing resources, and reducing time spent holding the SurfaceHolder lock
* **nicoid:** Reduce allocations when drawing video statistics icons in lists and optimize first-line text extraction
* **nicoid:** Reuse Ambient Mode opacity gradients when only sampled colors change, avoiding unnecessary shader creation
* **nicoid:** Reduce unnecessary wake-ups between independent search and ranking page requests
* **nicoid:** Optimize Media3 playback diagnostics by using the public player interface while preserving existing playback behavior
* **nicoid:** Clarify overlap-prevention descriptions in Japanese, English, and Traditional Chinese

## 2.1.3 (2026-11-19)

### 🐛 Bug Fixes

* **nicoid:** Fix an MPP packaging issue that caused Morphe Manager to display 0 available patches and prevented patch application

## 2.1.2 (2026-11-19)

### ✨ New Features

* **nicoid:** Add independent app-resume behavior settings for background and popup playback, allowing each playback mode to have its own return action
* **nicoid:** Extend Export settings and Import settings to back up and restore local playlists, including folders, video entries, sorting preferences, customized video titles, and additional user settings such as ranking presets, gesture assignments, playback preferences, and NG comment lists

### 🐛 Bug Fixes

* **nicoid:** Fix paused videos unexpectedly resuming when switching between normal, popup, mini-player, and background playback
* **nicoid:** Fix automatic playback requests overriding an explicitly paused playback session during playback mode transitions
* **nicoid:** Fix app-resume callbacks restoring an outdated playback session or interfering with newly started popup playback
* **nicoid:** Fix background playback not being restored correctly when the retained playback service is still initializing
* **nicoid:** Fix playback state inconsistencies when returning from popup or background playback to normal playback
* **nicoid:** Fix interrupted Media3 scrubbing states potentially interfering with subsequent playback and seeking operations
* **nicoid:** Fix explicit playback commands not properly preparing an idle player after a failed seek
* **nicoid:** Prevent unlimited recovery attempts after recoverable playback errors and improve error handling when recovery fails
* **nicoid:** Prevent delayed mini-player cleanup from closing a newer or unrelated playback session
* **nicoid:** Fix orphaned mini-player panels remaining visible after closing or replacing a playback session
* **nicoid:** Fix Ambient Mode lighting disappearing when switching between related videos, comments, and playback menu tabs
* **nicoid:** Fix ambient backgrounds being overwritten when playback menus, buttons, or tab layouts are recreated or rethemed
* **nicoid:** Fix dark or unlit areas appearing behind transparent playback menus and comment panels
* **nicoid:** Fix uneven ambient lighting around centered videos, including side margins and 4:3 video layouts
* **nicoid:** Fix incorrect ambient lighting boundaries caused by inconsistent video coordinates and color sampling
* **nicoid:** Fix selected videos changing unexpectedly between local playlist destination selection and move confirmation
* **nicoid:** Fix navigation state conflicts when opening and returning from Mylist folders in separate tabs
* **nicoid:** Prevent customized video titles from being omitted when exporting settings and local playlists
* **nicoid:** Fix playlist-specific sorting preferences and certain saved app settings being omitted from settings backups
* **nicoid:** Prevent older settings-only backups from unnecessarily removing existing local playlists or customized video titles

### 🔧 Improvements

* **nicoid:** Improve Media3 playback state management across normal, fullscreen, popup, mini-player, and background modes
* **nicoid:** Preserve playback intent, playback position, and the current seek target during playback transitions and recovery
* **nicoid:** Improve app-resume session tracking to restore the correct playback owner without affecting newer sessions
* **nicoid:** Refine popup playback handoff timing to reduce interruptions during app switching
* **nicoid:** Improve mini-player lifecycle cleanup while preserving active playback sessions and unrelated videos
* **nicoid:** Improve Media3 network recovery with bounded retries and safeguards against stale playback callbacks
* **nicoid:** Expand playback diagnostics to record player commands, state transitions, and recovery activity
* **nicoid:** Refine Ambient Mode rendering across playback tabs, menus, comments, and video information screens
* **nicoid:** Improve ambient lighting coverage and color consistency around transparent controls and unused screen areas
* **nicoid:** Reduce redundant ambient background updates, gradient reconstruction, and unnecessary compositing
* **nicoid:** Improve ambient background restoration during tab transitions, scrolling, and theme changes
* **nicoid:** Reduce unnecessary redraws and diagnostic processing during playback and settings operations
* **nicoid:** Preserve independent background and popup return preferences while maintaining compatibility with existing settings
* **nicoid:** Improve local playlist navigation and video selection consistency during folder operations
* **nicoid:** Preserve custom playlist ordering, video metadata, folder associations, and saved sorting preferences in exported backups
* **nicoid:** Increase the maximum settings backup import file size to 16 MiB to accommodate larger local playlists
* **nicoid:** Validate backup data types, playlist structure, and customized title information before restoring settings
* **nicoid:** Improve backup consistency by synchronizing export and import operations with pending local playlist changes
* **nicoid:** Improve backup restoration reliability with rollback protection for customized video titles when settings restoration fails
* **nicoid:** Maintain compatibility with existing settings backup files while preserving data not included in older backups
* **nicoid:** Add explanatory descriptions to Export settings and Import settings
* **nicoid:** Maintain the existing settings, user preferences, and default values while improving backup coverage and restoration behavior

## 2.1.1 (2026-11-18)

### ✨ New Features

* **nicoid:** Add support for moving multiple selected videos between folders in Mylist and local playlists
* **nicoid:** Add a confirmation dialog after choosing a destination for multiple selected videos
* **nicoid:** Add an Open in new tab action to folder long-press menus in Mylist and local playlists
* **nicoid:** Allow local playlist folders to remain open in separate tabs for easier browsing
* **nicoid:** Add distinct tab icons for Mylist, Temporary Mylist, local playlists, and NicoReport

### 🐛 Bug Fixes

* **nicoid:** Fix incorrect destination and selected-video arguments when moving videos in account-based Mylists
* **nicoid:** Fix a selection changing unexpectedly while the move confirmation dialog is open
* **nicoid:** Fix the Back action not returning to the Mylist folder list when navigating within the current tab
* **nicoid:** Fix folder actions potentially targeting the wrong folder after sorting or refreshing a list
* **nicoid:** Fix folder rename results potentially being applied to the wrong list entry
* **nicoid:** Prevent duplicate rename requests from running for the same folder
* **nicoid:** Fix unnecessary tab state updates when the selected playlist or folder has not changed
* **nicoid:** Fix ambient lighting flickering during scrolling and layout updates
* **nicoid:** Fix inconsistent ambient background effects around uploader information, tags, input fields, and playback menu items
* **nicoid:** Fix redundant popup playback control redraws when several settings changes occur together
* **nicoid:** Fix request parameters and headers used by the initial related-video metadata fallback
* **nicoid:** Fix connections not being properly released after failed related-video requests
* **nicoid:** Fix connections remaining open after failed search or ranking page requests

### 🔧 Improvements

* **nicoid:** Improve Ambient Mode coverage across uploader details, tags, text fields, buttons, and video playback menus
* **nicoid:** Improve ambient lighting consistency when scrolling through video information and interacting with controls
* **nicoid:** Avoid unnecessary ambient compositing outside the visible glow and reduce temporary rendering layers
* **nicoid:** Reuse ambient gradients when their positions and colors are unchanged, and update transparency without rebuilding gradients
* **nicoid:** Improve ambient rendering for both transparent and non-transparent controls
* **nicoid:** Unify the Video/Audio Save button rendering with other customizable playback controls
* **nicoid:** Enable the popup-only Normal playback control by default and when restoring default control settings
* **nicoid:** Preserve explicitly disabled popup controls and customized button order
* **nicoid:** Consolidate popup control refreshes and cancel pending redraws when the control view is detached
* **nicoid:** Keep the selected videos consistent throughout Mylist and playlist destination selection and confirmation
* **nicoid:** Improve folder opening, renaming, and updating by using stable folder identifiers
* **nicoid:** Avoid unnecessary tab state saves when playlist or folder selection remains unchanged
* **nicoid:** Align initial related-video metadata requests with the existing video-viewing request format
* **nicoid:** Add safer HTTP response handling and connection cleanup for related-video retrieval
* **nicoid:** Improve search and ranking request handling while preserving cached results, manual refresh, and retry behavior
* **nicoid:** Improve consistency of recently fetched video metadata shared between playback and video-list operations

## 2.1.0 (2026-11-18)

### ✨ New Features

* **nicoid:** Migrate video playback from the legacy ExoPlayer implementation to AndroidX Media3, unifying playback across normal, fullscreen, popup, mini-player, and background modes
* **nicoid:** Add a movable, resizable in-app mini-player that keeps the current video visible while browsing other screens
* **nicoid:** Add mini-player actions for returning to the player, play/pause, popup playback, background playback, and closing the player
* **nicoid:** Support double-tap expansion, dragging, and pinch-to-resize gestures for the in-app mini-player
* **nicoid:** Add a Background playback display setting with Mini player and Bottom panel options, with Mini player selected by default
* **nicoid:** Add Spread across the entire screen to Ambient Mode settings, allowing the glow to extend beyond the immediate video margins while retaining the existing display when disabled (default: off)
* **nicoid:** Add Prevent comments from overlapping to comment display settings, allowing scrolling comments to wait for available space while retaining the existing dense-comment behavior by default (default: off)
* **nicoid:** Redesign the Shorts browsing screen with a search field, a two-column video grid, clearer navigation, and a simpler action layout
* **nicoid:** Add vertical swipe navigation to move between short videos while watching
* **nicoid:** Add a dedicated Loaded Shorts list for reviewing videos retrieved from the Shorts feed
* **nicoid:** Add sorting for loaded Shorts by feed order, most viewed, newest, most liked, random order, and saved order
* **nicoid:** Add manual rearrangement and saving of the order of loaded Shorts
* **nicoid:** Add video actions to Shorts through thumbnail long-press and the video menu
* **nicoid:** Expand Shorts retrieval beyond the previous fixed initial set, with an option to load more videos
* **nicoid:** Add playback counts, like counts, and publication dates to the redesigned Shorts list
* **nicoid:** Display publication timestamps with calendar dates and times instead of relative-day labels in the loaded Shorts list
* **nicoid:** Add the ability to customize video titles in playlists, mylists, the temporary mylist, and the cache list
* **nicoid:** Add a Rename video title action to applicable video menus
* **nicoid:** Add an option for placing videos in the temporary mylist from the customizable video menu
* **nicoid:** Mark customized video titles with an edit indicator and restore the original title when an empty title is saved
* **nicoid:** Add a dedicated Niconico Live settings category, connected to the settings available from the live playback screen
* **nicoid:** Add Resume catch-up playback in Niconico Live, returning to the previous position when reopening the same available program
* **nicoid:** Add Niconico Live settings for the refresh button, exit confirmation, initial tab, time display, tap action, and app bar placement

### 🐛 Bug Fixes

* **nicoid:** Fix a crash caused by class-access restrictions when opening a video with the Media3-based player
* **nicoid:** Fix a class-access issue when advancing to the next video during continuous background playback
* **nicoid:** Fix a crash when changing videos during mini-player playback
* **nicoid:** Fix playback unexpectedly switching back to normal mode when moving to the next video in background playback ([#122](https://github.com/chikuwadon/nicoid-re-patches/issues/122))
* **nicoid:** Fix media controls being unnecessarily recreated when switching apps during mini-player playback
* **nicoid:** Fix the mini-player appearing behind the tab bar or bottom playback controls
* **nicoid:** Fix mini-player playback controls appearing misaligned or off-center
* **nicoid:** Fix delayed or unresponsive mini-player dragging after tapping to show controls
* **nicoid:** Fix touch conflicts between mini-player gestures and horizontal navigation gestures
* **nicoid:** Fix background playback returning to a completed video and automatically restarting it from the beginning
* **nicoid:** Fix missing controls or an unresponsive playback screen after returning to a video that finished in the background
* **nicoid:** Fix explicit play/restart and seeking after a retained video reaches its end position
* **nicoid:** Fix automatic playback requests overriding the stopped state of a completed background video
* **nicoid:** Fix unsuccessful popup-to-normal playback restoration leaving the playback service active
* **nicoid:** Fix loss of playback intent or position when returning from popup playback
* **nicoid:** Fix unexpected Shorts navigation from sideways drags, multiple fingers, or stale touch states
* **nicoid:** Fix short, quick swipes on Shorts being ignored or causing an incorrect transition
* **nicoid:** Fix returning from fullscreen Shorts playback to normal playback
* **nicoid:** Fix scrolling comments already on screen appearing too small after switching from normal to fullscreen playback ([#162](https://github.com/chikuwadon/nicoid-re-patches/issues/162))
* **nicoid:** Fix scrolling comments using only a narrow central area when playing portrait Shorts
* **nicoid:** Fix missing playback controls when casting portrait videos
* **nicoid:** Fix ambient lighting missing or appearing weaker along the right side of portrait videos
* **nicoid:** Fix gaps and uneven brightness when Spread across the entire screen is enabled
* **nicoid:** Fix expanded ambient lighting appearing over video titles, information, or playback controls
* **nicoid:** Fix portrait-video ambient effects being calculated from an incorrect picture area
* **nicoid:** Fix missing like counts for cached videos shown in local viewing history
* **nicoid:** Fix Shorts titles overlapping playback counts and other metadata
* **nicoid:** Fix sorting and popup menu controls being positioned incorrectly in the Loaded Shorts list
* **nicoid:** Fix untranslated labels and inconsistent descriptions in video menus and Niconico Live settings

### 🔧 Improvements

* **nicoid:** Improve continuity of playback state, playback position, seeking, and comment timing across Media3 playback mode transitions
* **nicoid:** Reduce unnecessary player recreation when transitioning between normal, fullscreen, popup, mini-player, and background playback
* **nicoid:** Improve video and audio handoff when moving into and out of background playback
* **nicoid:** Improve restoration of the active playback session when returning to the app
* **nicoid:** Keep a finished background video paused on its final frame and at its end position until the user explicitly plays or seeks
* **nicoid:** Improve mini-player placement, resizing, and control visibility for both landscape and portrait videos
* **nicoid:** Improve mini-player touch feedback and distinguish dragging from taps and navigation swipes
* **nicoid:** Improve transitions from Shorts playback to the mini-player and back to the full player
* **nicoid:** Keep mini-player video and controls above navigation bars and other app content where appropriate
* **nicoid:** Improve Shorts initial loading, additional-result requests, and handling of duplicate or unavailable recommendations
* **nicoid:** Improve Shorts search, ranking access, and navigation between the Shorts home screen and loaded-video list
* **nicoid:** Improve vertical Shorts swipe thresholds, preview movement, and transitions to the preceding or following video
* **nicoid:** Improve the Shorts video grid with clearer typography and presentation of views, likes, dates, and video duration
* **nicoid:** Improve the presentation and persistence of the selected sort order and manually arranged Shorts
* **nicoid:** Improve normal portrait-video playback to use available screen space more effectively, reducing unnecessary side margins
* **nicoid:** Improve the size and display region of scrolling comments in portrait-video playback
* **nicoid:** Extend ambient-light coverage into unused screen areas while preserving video-image boundaries and readable controls
* **nicoid:** Improve Ambient Mode behavior in both full-screen spread and conventional modes, including portrait and 4:3 video layouts
* **nicoid:** Refine Ambient Mode brightness, glow boundaries, and coverage along the right, upper, and lower edges
* **nicoid:** Improve scrolling-comment collision handling without relocating or accelerating comments already on screen
* **nicoid:** Retain the option to prioritize dense, immersive comment displays when overlap prevention is disabled
* **nicoid:** Improve Niconico Live recovery and reuse the same setting values between the live player and app settings
* **nicoid:** Refine Niconico Live refresh and catch-up playback options with checkbox-style settings
* **nicoid:** Improve custom-title editing dialogs and distinguish user-edited titles from original titles
* **nicoid:** Clarify the names, descriptions, and availability of customizable video menu actions
* **nicoid:** Refine Japanese, English, and Traditional Chinese text for newly added playback, Shorts, menu, and Niconico Live options

## 2.0.6 (2026-11-16)

### ✨ New Features

* **nicoid:** Add fullscreen playback options for video taps, external links, and video menus
* **nicoid:** Add an option to return to fullscreen playback when resuming the app
* **nicoid:** Add fullscreen playback to customizable video menu items, including visibility and ordering controls

### 🐛 Bug Fixes

* **nicoid:** Fix ambient lighting appearing inside the video during dark scenes
* **nicoid:** Fix video menu items not following the configured visibility and order in long-press and overflow menus
* **nicoid:** Fix incorrect playback behavior when selecting normal playback from video menus
* **nicoid:** Fix scrolling comments disappearing unexpectedly during playback and comment updates
* **nicoid:** Fix inconsistent scrolling comment positioning and timing during playback and seeking

### 🔧 Improvements

* **nicoid:** Improve scrolling comment placement to reduce unnecessary overlaps while preserving dense comment displays
* **nicoid:** Keep active scrolling comments' positions and speeds stable when additional comments are loaded
* **nicoid:** Improve delayed comment handling, duplicate prevention, and synchronization when seeking
* **nicoid:** Improve ambient lighting boundaries to keep lighting outside the video image
* **nicoid:** Refine fullscreen playback settings, playback option ordering, and menu consistency

## 2.0.5 (2026-11-15)

### ✨ New Features

* **nicoid:** Add an option to choose the initial player panel when opening a video or advancing to the next video ([#138](https://github.com/chikuwadon/nicoid-re-patches/issues/138))
* **nicoid:** Remember and restore the comment panel's auto-follow setting across videos and panel switches ([#137](https://github.com/chikuwadon/nicoid-re-patches/issues/137))
* **nicoid:** Add options to keep popup playback active or return to normal playback when returning to the app ([#139](https://github.com/chikuwadon/nicoid-re-patches/issues/139))

### 🐛 Bug Fixes

* **nicoid:** Fix previously liked videos appearing with an inactive Like button ([#135](https://github.com/chikuwadon/nicoid-re-patches/issues/135))
* **nicoid:** Fix the app return setting not restoring normal playback from background playback ([#141](https://github.com/chikuwadon/nicoid-re-patches/issues/141))
* **nicoid:** Fix visible tab transition animations when opening a video with a custom initial player panel ([#138](https://github.com/chikuwadon/nicoid-re-patches/issues/138))
* **nicoid:** Fix brief comment list flickering and unexpected jumps to the beginning during updates and screen transitions
* **nicoid:** Reduce audio interruptions when switching to background playback
* **nicoid:** Fix settings and navigation labels remaining untranslated after changing the app language
* **nicoid:** Fix the sidebar's "Setting" heading remaining in English when Japanese is selected
* **nicoid:** Improve security when processing channel feeds and malformed video URLs

### 🔧 Improvements

* **nicoid:** Reorganize settings into 18 categories for easier navigation while preserving existing settings and preferences
* **nicoid:** Expand Japanese, English, and Traditional Chinese localization across settings, navigation, and Niconico Live
* **nicoid:** Improve scrolling comment placement to reduce unnecessary overlaps and sudden appearances while preserving comment visibility
* **nicoid:** Refine the comment panel toolbar with right-aligned sorting controls, balanced spacing, and better Ambient Mode integration
* **nicoid:** Improve playback transitions and session continuity when switching between normal, popup, and background playback
* **nicoid:** Refine player control icon sizing, default visibility, and dialog corner styling for a more consistent interface
* **nicoid:** Remove the redundant Sleep Playback setting while retaining screen-off audio playback
* **nicoid:** Reduce unnecessary UI updates and improve resource management during drawer navigation and comment list updates

## 2.0.4 (2026-11-14)

### 🐛 Bug Fixes

* **nicoid:** Fix patch application failure with Morphe Patcher 2.3.0

## 2.0.3 (2026-11-14)

### ✨ New Features

* **nicoid:** Add MP3 audio downloads with selectable bitrates of 128, 192, and 256 kbps
* **nicoid:** Add customizable Back button behavior for videos opened from external links ([#132](https://github.com/chikuwadon/nicoid-re-patches/issues/132))
* **nicoid:** Add a movable and resizable Niconico Live mini-player with live comments

### 🐛 Bug Fixes

* **nicoid:** Fix background and popup playback being interrupted when advancing to the next video ([#122](https://github.com/chikuwadon/nicoid-re-patches/issues/122))
* **nicoid:** Fix black bars, portrait flashes, and orientation changes during fullscreen video transitions ([#123](https://github.com/chikuwadon/nicoid-re-patches/issues/123))
* **nicoid:** Fix the navigation drawer being obscured by the tab bar or mini-player ([#124](https://github.com/chikuwadon/nicoid-re-patches/issues/124))
* **nicoid:** Fix inconsistent system media controls when switching between playback modes or apps ([#127](https://github.com/chikuwadon/nicoid-re-patches/issues/127))
* **nicoid:** Fix missing thumbnails for user broadcasts in Niconico Live media controls ([#133](https://github.com/chikuwadon/nicoid-re-patches/issues/133))
* **nicoid:** Fix overlapping previous, play, and next buttons during playback startup and queue transitions
* **nicoid:** Fix playback controls appearing incorrectly during initial buffering
* **nicoid:** Fix fullscreen and return-to-player behavior in Niconico Live mini-player playback
* **nicoid:** Fix incorrect popup fullscreen behavior and unintended playback mode changes
* **nicoid:** Fix video menu visibility settings being applied incorrectly
* **nicoid:** Fix uneven ambient lighting and missing edge effects around 4:3 and portrait videos
* **nicoid:** Fix seeking and playback state inconsistencies in background media controls
* **nicoid:** Fix navigation drawer interaction issues while mini-player playback is active

### 🔧 Improvements

* **nicoid:** Unify MP4 and MP3 downloads into a compact format and quality selection dialog
* **nicoid:** Redesign download list rows with clearer progress, file sizes, and estimated totals
* **nicoid:** Reduce unnecessary download list updates and improve UI responsiveness
* **nicoid:** Improve fullscreen playback continuity and eliminate unnecessary transition animations
* **nicoid:** Refine playback button icons, fullscreen skip controls, and initial control positioning
* **nicoid:** Enhance Niconico Live mini-player gestures, four-corner resizing, and touch handling
* **nicoid:** Improve media notification controls and playback session management
* **nicoid:** Enhance ambient lighting coverage, symmetry, and blending without obscuring playback controls or comments
* **nicoid:** Improve navigation drawer layering and mini-player positioning
* **nicoid:** Unify six playback-related settings with selected values and descriptive summaries

## 2.0.2 (2026-11-13)

### ✨ New Features

* **nicoid:** Add six customizable app bar and tab bar layouts with adjustable tab bar height and a live preview
* **nicoid:** Add three app bar position options for Niconico Live
* **nicoid:** Add an Intense ambient mode preset

### 🐛 Bug Fixes

* **nicoid:** Fix the tab bar disappearing in certain layout configurations
* **nicoid:** Fix misaligned viewer and comment count icons in Niconico Live
* **nicoid:** Remove an unintended drag handle from Niconico Live popup playback
* **nicoid:** Prevent accidental playback termination during Niconico Live popup interactions

### 🔧 Improvements

* **nicoid:** Enhance ambient mode presets and expand effect customization ranges
* **nicoid:** Improve app bar and tab bar layout previews and height adjustment controls
* **nicoid:** Support four-corner resizing and improve touch handling in Niconico Live popup playback
* **nicoid:** Refine the Niconico Live overflow menu layout and positioning

## 2.0.1 (2026-11-13)

### ✨ New Features

* **nicoid:** Add customizable gesture controls to local playlist folders and video lists
* **nicoid:** Add a long-press menu for Niconico Live broadcasts to select normal or popup playback

### 🐛 Bug Fixes

* **nicoid:** Fix missing thumbnails for user broadcasts in Niconico Live watch history ([#117](https://github.com/chikuwadon/nicoid-re-patches/issues/117))
* **nicoid:** Fix gesture traces not appearing in Niconico Live lists when enabled
* **nicoid:** Fix media controls remaining after closing a video or ending playback
* **nicoid:** Fix missing background colors in uploader information panels when using light mode
* **nicoid:** Fix incorrect scroll-position restoration caused by overlapping tab navigation and loading operations
* **nicoid:** Fix potential stalls when receiving live comments under abnormal network conditions

### 🔧 Improvements

* **nicoid:** Increase the in-memory tab cache to 12 screens to reduce unnecessary reloading while preserving fresh data loading on app startup
* **nicoid:** Improve tab navigation and scroll-position restoration with immediate list display and smoother transitions
* **nicoid:** Shorten success and error notifications when posting Niconico Live comments
* **nicoid:** Improve Niconico Live history thumbnail retrieval and reduce unnecessary image loading delays
* **nicoid:** Refine the central playback button with a thinner outline
* **nicoid:** Update the Niconico Live sidebar description

## 2.0.0 (2026-11-12)

### ✨ New Features

* **nicoid:** Add Niconico Live support with HLS playback, real-time comments, quality selection, fullscreen playback, popup playback, and background playback.
* **nicoid:** Add six Niconico Live navigation sections: Live, Ranking, Timetable, Following, Watch History, and Timeshift Reservations.
* **nicoid:** Add a searchable live broadcast list with filters for all, user, official, and channel broadcasts. Support searching by title, program ID, or URL.
* **nicoid:** Add live broadcast sorting by start time, viewer count, and comment count.
* **nicoid:** Add live broadcast rankings with separate user and official/channel categories and filters for live, upcoming, and ended broadcasts.
* **nicoid:** Add a timetable for official and channel broadcasts, with date navigation covering the previous and next seven days.
* **nicoid:** Add followed live broadcasts with overview, live, upcoming, and ended filters.
* **nicoid:** Add live broadcast watch history with thumbnails and long-press deletion.
* **nicoid:** Add timeshift reservation management, including reservation counts, reservation lists, and actions to reserve or cancel reservations.
* **nicoid:** Display broadcast status and viewing restriction labels, including paid, member-free, and partially free programs, with alerts for unmet viewing requirements.
* **nicoid:** Support real-time live comments, comment posting, anonymous comments, comment copying, and NG filtering by user or keyword.
* **nicoid:** Add draggable and resizable live popup playback, allowing users to browse nicoid Re while watching broadcasts.
* **nicoid:** Add Android media controls for live broadcasts, including program artwork, playback controls, and notification actions.
* **nicoid:** Add Niconico Live settings for startup navigation, broadcast time display, floating refresh button, program tap behavior, and exit confirmation.
* **nicoid:** Add an option to show or hide Niconico Live in the sidebar and support opening it through customizable gestures.
* **nicoid:** Add options to position the multiple-tab bar at the top or bottom and adjust its height from 28 to 64 dp.
* **nicoid:** Add an option to recognize horizontal-only gestures independently of vertical-only gesture recognition ([#115](https://github.com/chikuwadon/nicoid-re-patches/issues/115))
* **nicoid:** Add an option to enable or disable rounded thumbnails across video lists, video information screens, playback screens, and Niconico Live.
* **nicoid:** Add three exit confirmation modes: No Confirmation, Dialog, and Press Back Twice.
* **nicoid:** Add manual drag-and-drop reordering to local playlists, with a persistent Custom Order sorting option.

### 🐛 Bug Fixes

* **nicoid:** Fix recurring live playback interruptions caused by compatibility issues with encrypted low-latency HLS streams.
* **nicoid:** Fix AES-128 decryption failures and malformed MP4 parsing errors during live playback.
* **nicoid:** Fix crashes, black screens, and playback interruptions when switching between normal and popup live playback.
* **nicoid:** Fix the app closing when starting live popup playback, allowing the broadcast and browsing screen to remain active.
* **nicoid:** Fix playback session conflicts between regular NicoNico videos and live broadcasts.
* **nicoid:** Fix duplicate comment connections, outdated playback callbacks, and stale streaming sessions affecting active broadcasts.
* **nicoid:** Fix missing thumbnails in live watch history and improve recovery from incomplete broadcast information.
* **nicoid:** Fix inconsistent live broadcast lists and missing entries when loading multiple pages or combining different broadcast categories.
* **nicoid:** Fix incorrect live playback controls, popup touch handling, and layout behavior during screen transitions.
* **nicoid:** Fix timeshift reservation and cancellation requests being interrupted by concurrent list refreshes.
* **nicoid:** Fix live media controls displaying incomplete artwork and incorrect playback states.
* **nicoid:** Fix overlapping comment outlines becoming excessively dark when comment opacity is reduced.
* **nicoid:** Fix visible boundaries between Ambient Mode lighting and the surrounding background, including noticeable seams in landscape mode.
* **nicoid:** Fix local playlist thumbnails disappearing after adding manual reordering.
* **nicoid:** Fix local playlists reopening at the wrong folder level when restoring the last selected tab.
* **nicoid:** Fix the navigation drawer button incorrectly returning to the previous folder in local playlists.
* **nicoid:** Fix playlist scroll positions being lost when entering or leaving reordering mode.

### 🔧 Improvements

* **nicoid:** Redesign the Niconico Live interface with compact navigation, integrated search controls, category filters, and a six-section bottom navigation bar.
* **nicoid:** Improve live broadcast lists with clearer thumbnails, program titles, broadcaster names, viewer counts, comment counts, broadcast status, and reservation information.
* **nicoid:** Improve live ranking, timetable, and following screens with more intuitive navigation, filtering, sorting, and presentation.
* **nicoid:** Automatically load additional broadcast pages, remove duplicate entries, and preserve available results during refresh failures.
* **nicoid:** Improve the live player layout, comment panel, program information screen, and playback controls across portrait and landscape orientations.
* **nicoid:** Improve transitions between live playback and broadcast lists while preserving the active playback session.
* **nicoid:** Add quick access to the currently playing broadcast, including an option to stop playback directly from the broadcast list.
* **nicoid:** Improve encrypted HLS compatibility by refreshing AES-128 keys and prioritizing complete CMAF segments over low-latency partial segments for more stable continuous playback.
* **nicoid:** Prevent unnecessary player initialization when live stream information is refreshed without changes to the media URL or quality.
* **nicoid:** Improve live authentication handling by updating session cookies without interrupting active playback.
* **nicoid:** Improve WebSocket connection management, viewing session maintenance, automatic recovery, and reconnection handling.
* **nicoid:** Improve live comment synchronization, rendering efficiency, and connection management during long-running broadcasts.
* **nicoid:** Improve live media notifications with program artwork, accurate playback states, and synchronized playback actions.
* **nicoid:** Improve login handling, viewing restriction messages, reservation error reporting, and recovery from network failures.
* **nicoid:** Add detailed Niconico Live diagnostics to the existing debug log export, including playback errors, HLS processing, HTTP communication, and WebSocket status, without exposing authentication credentials.
* **nicoid:** Refine live broadcast menus, dialogs, playback controls, status labels, and theme integration for a more consistent interface.
* **nicoid:** Improve multiple-tab settings with configurable placement, adjustable height, and more consistent setting descriptions.
* **nicoid:** Refine gesture recognition settings with separate horizontal and vertical options, clearer defaults, and compact information dialogs.
* **nicoid:** Improve rounded thumbnail rendering while preserving viewing progress indicators and existing video information.
* **nicoid:** Improve local playlist management with persistent manual ordering, per-playlist sorting preferences, and restored navigation states.
* **nicoid:** Improve Ambient Mode lighting with smoother falloff and more natural blending along video edges, corners, and landscape split-screen boundaries.
* **nicoid:** Improve playback stability, resource management, and asynchronous processing while preserving existing features and compatibility.

## 1.11.1 (2026-11-11)

### 🐛 Bug Fixes
* **nicoid:** Fix Ambient Mode lighting overlapping comments, text, icons, and playback controls.
* **nicoid:** Fix the Ambient Mode toggle occasionally becoming unresponsive.
* **nicoid:** Fix the video player overlapping the status bar after exiting fullscreen in landscape tablet mode.

### 🔧 Improvements
* **nicoid:** Improve Ambient Mode lighting spread and intensity during normal playback.
* **nicoid:** Extend ambient lighting below the tab bar and around the right edge and corners in landscape mode.
* **nicoid:** Smooth lighting transitions and reduce visible boundaries between the video player and surrounding UI.

## 1.11.0 (2026-11-10)

### ✨ New Features
* **nicoid:** Add Ambient Mode with customizable lighting effects that respond to video colors.
* **nicoid:** Add customizable single-tap regions for showing and hiding playback controls, supporting normal, fullscreen, and popup playback.
* **nicoid:** Add Ranking to the tab selection menu, allowing ranking categories to be opened as tabs.
* **nicoid:** Expand gesture assignments with direct access to navigation menus and app actions.
* **nicoid:** Add customization options for tab bar button labels.

### 🐛 Bug Fixes
* **nicoid:** Fix black screens and playback issues when returning from background playback or notifications.
* **nicoid:** Fix single-tap control regions not working correctly during normal and fullscreen playback.
* **nicoid:** Fix missing ambient lighting on the right side during fullscreen playback.
* **nicoid:** Fix Ambient Mode and single-tap region settings not being included in settings backups.
* **nicoid:** Fix app resume behavior not correctly restoring normal playback.

### 🔧 Improvements
* **nicoid:** Improve seamless transitions between normal, background, and notification playback.
* **nicoid:** Improve media notification information and playback continuity.
* **nicoid:** Improve ranking navigation, tab management, and dialog layouts.
* **nicoid:** Improve Ambient Mode lighting, color transitions, and black-bar detection.
* **nicoid:** Optimize Ambient Mode to avoid unnecessary frame processing when lighting is disabled.
* **nicoid:** Refine the single-tap region editor with more compact controls and precise adjustments.

## 1.10.6 (2026-11-09)

### ✨ New Features

* **nicoid:** Add a vertical tab list accessible from the tab bar or customizable gestures, with tab switching, closing, restoration, and drag-and-drop reordering.
* **nicoid:** Add options to show or hide the tab list and add-tab buttons.
* **nicoid:** Add an optional audio focus setting, disabled by default.
* **nicoid:** Add an option to recognize vertical-only gestures, disabled by default.

### 🐛 Bug Fixes

* **nicoid:** Fix playback controls and the seek bar not responding to taps in popup playback.
* **nicoid:** Prevent duplicate tabs from opening for the same ranking category and period.
* **nicoid:** Fix account watch history tabs not restoring correctly.

### 🔧 Improvements

* **nicoid:** Update ranking periods within the current tab without reopening the screen or triggering unnecessary transition animations.
* **nicoid:** Improve tab management with distinct tab icons, consistent button colors, and smoother closing and restoration.
* **nicoid:** Refine gesture recognition to prevent accidental activation during vertical scrolling.
* **nicoid:** Improve gesture sensitivity descriptions and tab-related settings.

## 1.10.5 (2026-11-08)

### 🐛 Bug Fixes

* **nicoid:** Fix comment posting failures and restore the display of newly posted comments during playback.
* **nicoid:** Prevent posted comments from appearing in the wrong playback session or being duplicated after refreshing.
* **nicoid:** Fix crashes and double-tap closing issues in popup playback.
* **nicoid:** Fix public mylist tabs showing "nicoid Re" instead of the actual mylist title.

### 🔧 Improvements

* **nicoid:** Improve popup touch handling to prevent accidental closing and unwanted playback controls during dragging and resizing.
* **nicoid:** Refine double-tap recognition while preserving responsive closing and normal playback controls.
* **nicoid:** Preserve custom tab names and display long public mylist titles with automatic truncation.
* **nicoid:** Reduce redundant requests during comment posting and limit background comment retrieval rates to mitigate HTTP 429 errors.

## 1.10.4 (2026-11-08)

### ✨ New Features

* **nicoid:** Display additional historical comments progressively while retrieval continues.

### 🔧 Improvements

* **nicoid:** Set playback controls and seek bar visibility to 2 seconds in normal and popup playback.
* **nicoid:** Batch comment updates to avoid excessive refreshes during retrieval.
* **nicoid:** Avoid redundant comment parsing and unnecessary processing before updates.
* **nicoid:** Reduce memory allocations by eliminating redundant comment-list copies and releasing temporary retrieval data earlier.

## 1.10.3 (2026-11-07)

### ✨ New Features

* **nicoid:** Add an option to continue audio playback when the screen turns off during normal playback, enabled by default. ([#112](https://github.com/chikuwadon/nicoid-re-patches/issues/112))
* **nicoid:** Support adding videos to local playlists directly from NicoNico video URLs or video IDs.
* **nicoid:** Add "Add to playlist" to the video information menu.
* **nicoid:** Add an unlimited comment retrieval option with memory protection and support for existing retrieval limits.

### 🐛 Bug Fixes

* **nicoid:** Fix the custom color picker preview not reflecting RGB adjustments.
* **nicoid:** Fix incorrect completion detection for packed video caches when using the optimized cache index.
* **nicoid:** Fix deep scroll positions being lost or incorrectly clamped while paginated lists are loading.
* **nicoid:** Fix unintended scroll position changes when executing, cancelling, or leaving My Page gestures unassigned.
* **nicoid:** Fix temporary cache index state not being released after exceptional loading failures.

### 🔧 Improvements

* **nicoid:** Reduce the swipe distance required to switch tabs for more responsive navigation.
* **nicoid:** Extend customizable gesture controls to My Page.
* **nicoid:** Improve scroll position restoration for asynchronously loaded lists, reducing redundant loading requests and restoration attempts.
* **nicoid:** Save video upload dates and playback statistics when adding videos to local playlists.
* **nicoid:** Automatically retrieve missing metadata for existing playlist entries, preserving scroll positions and limiting background requests to visible items.
* **nicoid:** Optimize cache listing performance with single-pass file indexing and fallback validation.
* **nicoid:** Improve gesture lifecycle handling and memory management by releasing unused view references and visual feedback resources.
* **nicoid:** Unify dialog appearance and improve comment retrieval setting descriptions.

## 1.10.2 (2026-11-06)

### ✨ New Features

* **nicoid:** Add an option to restore tab scroll positions after restarting the app.
* **nicoid:** Add an option to return to normal playback when switching back to the app. ([#111](https://github.com/chikuwadon/nicoid-re-patches/issues/111))
* **nicoid:** Add an optional confirmation dialog when exiting the app.
* **nicoid:** Add an option to inspect and delete video caches from the previous storage location.

### 🐛 Bug Fixes

* **nicoid:** Fix missing move and remove actions in local playlist menus.
* **nicoid:** Fix missing thumbnails in local playlists.
* **nicoid:** Fix navigation drawer and Back button behavior in playlist screens.
* **nicoid:** Fix playlist lists not refreshing immediately after changes.
* **nicoid:** Fix scroll position restoration for initially opened tabs and asynchronously loaded lists.
* **nicoid:** Fix status bar spacing after exiting fullscreen playback.

### 🔧 Improvements

* **nicoid:** Improve vertical gesture recognition while preserving normal scrolling behavior. ([#109](https://github.com/chikuwadon/nicoid-re-patches/issues/109))
* **nicoid:** Improve background playback transitions when returning to the app.
* **nicoid:** Improve tab scroll restoration and reduce unnecessary retries.
* **nicoid:** Simplify Back button behavior when using multiple tabs.
* **nicoid:** Show cache size and file counts before deletion, and report the actual freed space afterward.
* **nicoid:** Improve playlist thumbnail loading and reduce redundant list updates.
* **nicoid:** Refine settings organization, descriptions, and dynamic updates.
* **nicoid:** Improve localization of MP4 storage settings.
* **nicoid:** Optimize settings screen lifecycle handling and memory usage.

## 1.10.1 (2026-11-04)

### ✨ New Features

* **nicoid:** Add a playback queue with options to play next, reorder, and remove videos.
* **nicoid:** Show watch progress on video thumbnails, with an option to turn it off.
* **nicoid:** Add settings to show, hide, and reorder video menu items.
* **nicoid:** Add custom colors for the accent, top bar, background, and text.
* **nicoid:** Add a setting for the number of videos retained in local watch history.
* **nicoid:** Add an option to open the last selected tab at startup.

### 🐛 Bug Fixes

* **nicoid:** Fix the Shorts screen turning black after pressing the like button. ([#98](https://github.com/chikuwadon/nicoid-re-patches/issues/98))
* **nicoid:** Fix the final video in a playback queue retaining an incorrectly sized image when the popup player is resized after playback ends.

### 🔧 Improvements

* **nicoid:** Allow settings categories to be collapsed and expanded.
* **nicoid:** Add an option to enable or disable tab-switching animations.
* **nicoid:** Keep the screen in place once gesture input is recognized, and restore its original position when a registered gesture is completed. ([#109](https://github.com/chikuwadon/nicoid-re-patches/issues/109))
* **nicoid:** Add icons for search, ranking, local watch history, and account watch history tabs.
* **nicoid:** Shorten uploaded-video tab titles and display the uploader’s icon.
* **nicoid:** Show saved download sizes alongside their status and allow deletion by long-pressing.
* **nicoid:** Display a cache indicator in video lists.
* **nicoid:** Reduce unnecessary video-list and thumbnail updates.

## 1.10.0 (2026-11-01)

### ✨ New Features

* **nicoid:** Add customizable gestures for closing and restoring tabs, refreshing lists, opening search, jumping to the top or loaded end of a list, and switching tabs.
* **nicoid:** Add MP4 downloads from video menus, long-press dialogs, and the player menu, with selectable video quality.
* **nicoid:** Add a Downloads page showing active, queued, saved, and failed downloads, including progress, file size, and available transfer speed and remaining time.
* **nicoid:** Add an MP4 destination folder setting. Saved MP4 files are intended for external players; the existing cache list remains available separately.
* **nicoid:** Add minimum and maximum view-count filters to search, using snapshot search only when a view-count range is specified. ([#104](https://github.com/chikuwadon/nicoid-re-patches/issues/104))

### 🐛 Bug Fixes

* **nicoid:** Fix crashes, outdated background playback controls, and playback remaining stuck loading after switching apps or changing playback modes. ([#97](https://github.com/chikuwadon/nicoid-re-patches/issues/97))
* **nicoid:** Improve player restoration when returning from popup or background playback. ([#103](https://github.com/chikuwadon/nicoid-re-patches/issues/103))
* **nicoid:** Restore the browsing screen and selected tab correctly after returning from background playback, and allow returning to browsing from the restored normal player.
* **nicoid:** Preserve the transparent background of the Shorts video information overlay. ([#98](https://github.com/chikuwadon/nicoid-re-patches/issues/98))
* **nicoid:** Fix series loading stopping prematurely when an intermediate page contains fewer than 100 videos. ([#99](https://github.com/chikuwadon/nicoid-re-patches/issues/99))
* **nicoid:** Fix uploader ID filtering not being applied consistently to search and ranking results. ([#100](https://github.com/chikuwadon/nicoid-re-patches/issues/100))
* **nicoid:** Fix search tab titles and results failing to update immediately after editing the search terms.
* **nicoid:** Fix Nico Reports pull-to-refresh remaining active after loading finishes.
* **nicoid:** Keep the existing overflow menu open when toggling continuous or shuffle playback, and prevent duplicate menus.
* **nicoid:** Reduce comment disappearance and position changes after additional comments are loaded by preserving active comment state and avoiding unnecessary renderer restarts.

### 🔧 Improvements

* **nicoid:** Save continuous and shuffle playback settings separately for each tab. ([#102](https://github.com/chikuwadon/nicoid-re-patches/issues/102))
* **nicoid:** Preserve the playback queue when switching between normal, popup, and background playback. ([#102](https://github.com/chikuwadon/nicoid-re-patches/issues/102))
* **nicoid:** Open new tabs immediately to the right of the current tab and select the tab on the left after closing the current tab.
* **nicoid:** Update the current search tab when changing its search conditions from the toolbar.
* **nicoid:** Improve content-filter editing with separate drafts for each category, input clearing, regular-expression validation, and uploader ID editing. ([#101](https://github.com/chikuwadon/nicoid-re-patches/issues/101))
* **nicoid:** Reduce playback interruptions during transitions between normal, popup, and background playback.
* **nicoid:** Use underline tabs with horizontal swipe navigation in Downloads, keep the Close button at the bottom, and allow failed or canceled entries to be removed by long-pressing.
* **nicoid:** Display cache titles in Downloads and refresh saved entries when MP4 files are deleted outside the app.
* **nicoid:** Refine search range dialog spacing and numeric input behavior.
* **nicoid:** Improve comment timing during rendering delays and reduce contention between comment loading and drawing.
* **nicoid:** Improve resource cleanup and prevent delayed work from updating destroyed screens.

## 1.9.12 (2026-10-30)

### ✨ New Features

* **nicoid:** Add a Refresh action to reload the current tab.
* **nicoid:** Add a close button to the selected tab with an Undo action.

### 🐛 Bug Fixes

* **nicoid:** Fix crashes and playback getting stuck when switching from popup to background playback and returning to the normal player.
* **nicoid:** Fix video information remaining stuck loading after returning from background playback.
* **nicoid:** Use the mini player when starting background playback from customized playback controls, and correct the background playback and mute icons. ([#94](https://github.com/chikuwadon/nicoid-re-patches/issues/94))
* **nicoid:** Fix popup playback crashing when activating hold-to-speed playback. ([#96](https://github.com/chikuwadon/nicoid-re-patches/issues/96))
* **nicoid:** Fix popup playback controls and the seek bar flickering when set to remain visible.
* **nicoid:** Fix playback speed and quality text overlapping when resizing the popup.
* **nicoid:** Place the popup play/pause button in the toolbar when playback controls are set to remain visible.
* **nicoid:** Fix popup resizing gestures interfering with the seek bar.
* **nicoid:** Fix videos failing to be removed from Watch Later.
* **nicoid:** Fix the notification close button not responding after the app process exits.
* **nicoid:** Fix long-pressing a tab unexpectedly switching tabs, and correct the available tab movement actions.
* **nicoid:** Prevent related videos from creating tabs labeled “nicoid Re.”
* **nicoid:** Fix search suggestions not returning after being disabled and enabled again.
* **nicoid:** Correct the size of the Cast stop icon in normal playback. ([#88](https://github.com/chikuwadon/nicoid-re-patches/issues/88))

### 🔧 Improvements

* **nicoid:** Keep the selected tab visible in the tab bar when switching with horizontal swipes.
* **nicoid:** Improve tab switching stability and recovery from empty video lists.
* **nicoid:** Reduce unnecessary layout updates when resizing popup playback.
* **nicoid:** Cancel unnecessary search suggestion requests when changing the search text or leaving the search dialog.
* **nicoid:** Improve resource cleanup after popup playback ends.
* **nicoid:** Improve video list initialization and remove redundant processing.

## 1.9.11 (2026-10-29)

### 🐛 Bug Fixes

* **nicoid:** Fix the comment activity graph remaining visible after playback controls disappear, becoming hidden in fullscreen, or appearing too dark. ([#84](https://github.com/chikuwadon/nicoid-re-patches/issues/84))
* **nicoid:** Fix the center playback button remaining visible after popup playback controls disappear.
* **nicoid:** Fix the notification close button leaving playback or the mini player active.

### 🔧 Improvements

* **nicoid:** Keep hold-to-speed playback active when moving a finger after the long press begins. ([#87](https://github.com/chikuwadon/nicoid-re-patches/pull/87))
* **nicoid:** Adjust swipe-seek feedback size and text outlines for normal and fullscreen playback.
* **nicoid:** Restrict authentication cookies to appropriate destinations and improve redirect handling during cache downloads.
* **nicoid:** Strengthen validation of notification playback actions.
* **nicoid:** Improve login WebView security and clear its cookies when logging out.

## 1.9.10 (2026-10-28)

### ✨ New Features

* **nicoid:** Add an option to enable or disable horizontal swipe seeking independently of the seek bar and double-tap seeking. ([#93](https://github.com/chikuwadon/nicoid-re-patches/issues/93))

### 🐛 Bug Fixes

* **nicoid:** Fix the ranking period shown in the toolbar not updating when the selected period changes. ([#89](https://github.com/chikuwadon/nicoid-re-patches/issues/89))
* **nicoid:** Fix popup playback resizing and the final video frame remaining fixed when the popup is moved or resized. ([#90](https://github.com/chikuwadon/nicoid-re-patches/issues/90))
* **nicoid:** Fix a white bar remaining visible over the video during playback. ([#91](https://github.com/chikuwadon/nicoid-re-patches/issues/91))
* **nicoid:** Use the mini player when starting background playback from video lists or video information, and preserve playback when returning to the normal player. ([#92](https://github.com/chikuwadon/nicoid-re-patches/issues/92))
* **nicoid:** Fix outdated thumbnails remaining visible when video list rows are reused.
* **nicoid:** Fix some video dates being displayed incorrectly.
* **nicoid:** Fix the patch version shown in settings not matching the installed version.

### 🔧 Improvements

* **nicoid:** Add icons to distinguish ranking and search tabs.
* **nicoid:** Improve horizontal tab switching with a smoother swipe transition.
* **nicoid:** Reduce unnecessary screen refreshes when returning to Nico Reports.
* **nicoid:** Reduce repeated loading and rendering when opening device playlists.
* **nicoid:** Reduce unnecessary processing when displaying and scrolling video lists.
* **nicoid:** Improve keyword filtering performance.
* **nicoid:** Reduce repeated drawing calculations for the comment activity graph.
* **nicoid:** Improve playback resource management and overall stability.
* **nicoid:** Adjust the size of playback icons in fullscreen.
* **nicoid:** Adjust the spacing in the search dialog.
* **nicoid:** Move the double-tap seek and popup double-tap seek settings to the Player category.
* **nicoid:** Add descriptions for the playback control visibility and video details button settings.
* **nicoid:** Make punctuation consistent in setting descriptions.
* **nicoid:** Include app, patch, and device information in exported debug logs.

## 1.9.9 (2026-10-27)

### ✨ New Features

* **nicoid:** Replace the previous in-app background playback bar with a mini player for continuing playback while browsing. Tap or swipe up to return to normal playback.
* **nicoid:** Add optional, persistent tabs for searches, watch history, playlists, and other video lists. Save up to 64 tabs, switch with horizontal swipes, and reorder by dragging.
* **nicoid:** Add configurable actions for switching apps and pressing Back during playback.
* **nicoid:** Add an option to keep playback controls hidden during double-tap seeking and hold-to-speed playback. ([#79](https://github.com/chikuwadon/nicoid-re-patches/issues/79))
* **nicoid:** Add optional swipe gestures for entering popup playback, entering landscape fullscreen, and returning to portrait playback. ([#80](https://github.com/chikuwadon/nicoid-re-patches/issues/80)) ([#81](https://github.com/chikuwadon/nicoid-re-patches/issues/81)) ([#83](https://github.com/chikuwadon/nicoid-re-patches/issues/83))
* **nicoid:** Add a customizable popup playback button for returning directly to portrait playback. ([#85](https://github.com/chikuwadon/nicoid-re-patches/issues/85))

### 🐛 Bug Fixes

* **nicoid:** Fix videos failing to be removed from the Watch Later list.
* **nicoid:** Fix the comment activity graph appearing darker in fullscreen playback. ([#84](https://github.com/chikuwadon/nicoid-re-patches/issues/84))
* **nicoid:** Fix the Cast disconnect button appearing too small and playback controls and video information being hidden when casting Shorts. ([#88](https://github.com/chikuwadon/nicoid-re-patches/issues/88))
* **nicoid:** Fix the ranking period shown in the toolbar not matching the selected period. ([#89](https://github.com/chikuwadon/nicoid-re-patches/issues/89))

### 🔧 Improvements

* **nicoid:** Show the cumulative seek distance during repeated double-tap seeking. ([#82](https://github.com/chikuwadon/nicoid-re-patches/issues/82))
* **nicoid:** Update Mylist and Watch Later video menus to allow removal from the current list while retaining registration to the other list.
* **nicoid:** Consolidate background playback, popup playback, and fullscreen swipe options into the “Vertical swipes” settings dialog. Make swipe-down background and popup playback mutually exclusive.
* **nicoid:** Place “Use multiple tabs” under General.
* **nicoid:** Move the video-list tap action, “When switching apps,” and “When going back during playback” settings under General.
* **nicoid:** Integrate the popup-only “Normal playback” button into playback control customization.

## 1.9.8 (2026-10-24)

### ✨ New Features

* **nicoid:** Add optional fixed quality for Google Cast: highest available, 720p, 480p, or 360p. Fixed mode selects the best available format up to the chosen resolution from playback startup and buffers instead of switching to a lower quality. Applies to the next Cast playback. ([#77](https://github.com/chikuwadon/nicoid-re-patches/issues/77))
* **nicoid:** Add a one-tap Cast disconnect button to the playback controls. ([#77](https://github.com/chikuwadon/nicoid-re-patches/issues/77))

### 🐛 Bug Fixes

* **nicoid:** Fix the portrait seek bar remaining visible after playback controls hide in normal and Shorts playback, while preserving the always-visible controls setting. ([#78](https://github.com/chikuwadon/nicoid-re-patches/issues/78))
* **nicoid:** Fix the phone’s comment list appearing empty during Google Cast playback. ([#77](https://github.com/chikuwadon/nicoid-re-patches/issues/77))
* **nicoid:** Fix double-tapping a comment seeking the inactive local player instead of the Cast receiver. ([#77](https://github.com/chikuwadon/nicoid-re-patches/issues/77))

### 🔧 Improvements

* **nicoid:** Keep comment-list following synchronized with the Cast playback position. ([#77](https://github.com/chikuwadon/nicoid-re-patches/issues/77))
* **nicoid:** Reuse fetched Cast comments without additional downloads and prevent outdated session results from replacing the current video’s comment list. ([#77](https://github.com/chikuwadon/nicoid-re-patches/issues/77))

## 1.9.7 (2026-10-23)

### 🐛 Bug Fixes

* **nicoid:** Fix silent playback and playback progress repeatedly moving backward when switching from popup to background playback.
* **nicoid:** Prevent outdated popup playback retries from restarting paused playback or affecting a different video.
* **nicoid:** Fix playback API connections not being released when a request fails.
* **nicoid:** Reject malformed or incomplete local cache playback requests before they cause excessive memory usage.

### 🔧 Improvements

* **nicoid:** Reduce memory usage when loading large thumbnails and cached notification artwork while preserving their display resolution.
* **nicoid:** Skip unnecessary artwork reads for outdated playback notifications.
* **nicoid:** Validate playback API redirects before forwarding authentication data and limit excessively large responses.
* **nicoid:** Remove unused generated code from playback and image-loading components.

## 1.9.6 (2026-10-23)

### ✨ New Features

* **nicoid:** Add adjustable hold-to-speed playback in normal and popup players. Hold the video to temporarily change playback speed, then release to restore the previous speed. ([#76](https://github.com/chikuwadon/nicoid-re-patches/issues/76))
* **nicoid:** Add a “Playback speed while holding” slider below the default playback speed setting. The default is 2.0×, and moving the slider to the far left disables the feature. ([#76](https://github.com/chikuwadon/nicoid-re-patches/issues/76))
* **nicoid:** Add a translucent comment activity graph to the seek bar in normal and popup players, highlighting moments with more fetched comments. Enabled by default and configurable in settings.

### 🐛 Bug Fixes

* **nicoid:** Fix unresponsive seeking and playback controls failing to hide automatically when playback is locked to landscape orientation.
* **nicoid:** Fix upper playback controls becoming compressed or displaced during initial layout in tablet mode. ([#75](https://github.com/chikuwadon/nicoid-re-patches/issues/75))
* **nicoid:** Fix mobile data quality settings selecting an incorrect resolution, including when a VPN uses a mobile connection.
* **nicoid:** Fix playback starting at a lower resolution than the configured quality.
* **nicoid:** Select video quality by available resolution rather than stream order, and use an available fallback when the requested resolution is unavailable.
* **nicoid:** Fix blank space and incorrect movement and resize boundaries in popup playback for some video resolutions and aspect ratios.
* **nicoid:** Fix popup resizing and saved window dimensions when using hold-to-speed.
* **nicoid:** Fix a crash after popup touch operations.
* **nicoid:** Fix videos incorrectly appearing as unregistered in a series. Distinguish retrieval failures from confirmed absence of series information and allow retrying failed requests.
* **nicoid:** Handle incomplete or failed comment responses without blocking Google Cast playback startup. ([#70](https://github.com/chikuwadon/nicoid-re-patches/issues/70))

### 🔧 Improvements

* **nicoid:** Add fMP4 HLS playback compatibility to the legacy Google Cast receiver to address playback remaining on “Preparing,” while preserving television-side comments and existing playback controls. ([#70](https://github.com/chikuwadon/nicoid-re-patches/issues/70))
* **nicoid:** Improve Google Cast cleanup when switching videos or ending playback, and prevent delayed loading callbacks from restarting an obsolete playback request. ([#70](https://github.com/chikuwadon/nicoid-re-patches/issues/70))
* **nicoid:** Expand Google Cast diagnostics to include receiver connections, media requests, loading progress and playback errors. ([#70](https://github.com/chikuwadon/nicoid-re-patches/issues/70))
* **nicoid:** Show a compact, translucent speed indicator below the upper playback controls while holding.
* **nicoid:** Restore the previous playback speed when dragging the popup, while prioritizing corner resizing and two-finger scaling.
* **nicoid:** Position the portrait seek bar inside the bottom edge of the player and keep its placement consistent across playback control settings.
* **nicoid:** Raise the fullscreen seek bar slightly to reduce interference at the bottom edge of the screen and make seeking easier.
* **nicoid:** Retrieve series information through Niconico’s V4 additional-information API, automatically refresh expired request credentials and briefly cache successful results.
* **nicoid:** Reuse valid playback URLs and recently retrieved metadata to reduce redundant requests and unnecessary playback-session creation while preserving quality switching and video caching.
* **nicoid:** Reuse fetched comment data for the activity graph without additional downloads, video decoding or playback polling. Share graph data between normal and popup players, and keep it aligned with control visibility and window resizing.
* **nicoid:** Reduce unnecessary processing during video quality selection and graph drawing, and release player view listeners and overlays when they are no longer needed.
* **nicoid:** Show a clear login-required message when sensitive videos cannot be played while signed out.
* **nicoid:** Suppress repeated notifications about partial statistics refresh failures while continuing to update available statistics.

## 1.9.5 (2026-10-19)

### 🐛 Bug Fixes

* **nicoid:** Fix a crash when changing playback quality.
* **nicoid:** Fix popup player movement bounds.
* **nicoid:** Fix playback controls being positioned outside the visible area in tablet mode. ([#75](https://github.com/chikuwadon/nicoid-re-patches/issues/75))
* **nicoid:** Fix a crash when updating the displayed playback time.

### 🔧 Improvements

* **nicoid:** Improve playback quality switching in normal and popup players. Switch between available video tracks without reloading the stream when supported, while preserving playback position and paused state.
* **nicoid:** Preserve the current playback position and playback state when a stream reload is required for a quality change.
* **nicoid:** Keep user selections synchronized across Nico Report tabs.
* **nicoid:** Improve Google Cast startup diagnostics, including playback request submission and results, to investigate playback remaining on “Preparing.” ([#70](https://github.com/chikuwadon/nicoid-re-patches/issues/70))

## 1.9.4 (2026-10-18)

### 🐛 Bug Fixes

* **nicoid:** Fix crashes when opening videos in landscape or with the player orientation locked to landscape.
* **nicoid:** Keep video titles updating after the title bar moves into the fullscreen overlay, and safely handle delayed updates when player views are no longer available.
* **nicoid:** Prevent crashes during fullscreen transitions when the destination layout is not yet ready.
* **nicoid:** Reconnect playback controls to newly created views instead of retaining detached controls after player-view recreation.
* **nicoid:** Restore playback-control placement and fullscreen window state when the player view is removed or leaves fullscreen.
* **nicoid:** Prevent the normal-playback toolbar from moving behind the status bar in tablet mode, while avoiding duplicate inset spacing. ([#73](https://github.com/chikuwadon/nicoid-re-patches/issues/73))
* **nicoid:** Fix crashes when returning from settings after changing the theme or app language.
* **nicoid:** Avoid repeated screen recreation when the applied theme and language have not changed, and cancel pending recreation for screens that are closing or have already been destroyed.
* **nicoid:** Update Startup screen and other choice-setting summaries immediately after selection, including custom-ranking choices, without requiring users to leave and reopen settings.
* **nicoid:** Preserve dynamic setting summaries after translation so the displayed label continues to follow the selected value.
* **nicoid:** Fix Nico Reports failing to load immediately after app startup by restoring saved sign-in information before the first feed request. ([#74](https://github.com/chikuwadon/nicoid-re-patches/issues/74))
* **nicoid:** Prevent an empty or uninitialized sign-in store from masking a saved session, while keeping the current active session and explicit sign-out state authoritative. ([#74](https://github.com/chikuwadon/nicoid-re-patches/issues/74))
* **nicoid:** Keep cached list responses separate when sign-in cookies, language or other request headers differ.
* **nicoid:** Prevent requests started before a manual refresh from putting outdated responses back into the page cache.
* **nicoid:** Keep saved settings, identifiers and other non-interface values outside UI translation, preventing unintended changes to stored data.
* **nicoid:** Correct invalid Google Cast relay addresses when legacy Wi-Fi information reports `0.0.0.0`, using an available Wi-Fi or Ethernet address instead. ([#70](https://github.com/chikuwadon/nicoid-re-patches/issues/70))

### 🔧 Improvements

* **nicoid:** Share simultaneous requests for the same search or ranking page to reduce duplicate downloads and response processing.
* **nicoid:** Reduce temporary allocations when checking and processing search and ranking page responses.
* **nicoid:** Reuse parsed timestamps and date formatters when displaying video rows, reducing repeated date parsing and object creation.
* **nicoid:** Speed up content filtering for large video lists by removing excluded rows in a single pass while preserving the order of the remaining videos.
* **nicoid:** Remove canceled waiting tasks from the work queue promptly so obsolete requests do not retain unnecessary data or delay newer work.
* **nicoid:** Keep cleanup of canceled connections off the caller thread, including connections that arrive after cancellation.
* **nicoid:** Release obsolete thumbnail requests when rows are detached or reused, while preserving downloads still needed by other visible rows.
* **nicoid:** Allow idle thumbnail workers to shut down and restart when needed, reducing unnecessary background thread retention.
* **nicoid:** Reduce temporary drawing-object creation and repeated view lookups when drawing the fullscreen playback-control background.
* **nicoid:** Keep theme changes responsive while saving preference updates.
* **nicoid:** Center Nico Reports content within a readable width on tablets and wide screens while preserving the existing phone layout. ([#73](https://github.com/chikuwadon/nicoid-re-patches/issues/73))
* **nicoid:** Improve the consistency of checked, selected, active and disabled control colors across light, dark and AMOLED themes.
* **nicoid:** Improve primary-button text contrast against the actual accent color in each theme.
* **nicoid:** Apply consistent theme colors to dialog text, links, text fields, hints, cursors, selection highlights, switches and progress controls.
* **nicoid:** Correct remaining default purple or pink control tints where the app's theme accent should be used.
* **nicoid:** Preserve the intended borders, underlines and spacing of custom input fields when shared dialog styling is applied.
* **nicoid:** Adapt dialog action-button placement to the available width so longer translated labels remain visible on narrow screens, returning to a horizontal layout when space allows.
* **nicoid:** Preserve button order and touch-target sizes when dialog actions switch between horizontal and vertical layouts.
* **nicoid:** Refresh previously opened screens after theme or language changes so returning to them uses the current settings.
* **nicoid:** Expand English and Traditional Chinese translations across settings, player controls, comment appearance options, cache actions, playlists, dialogs and error messages.
* **nicoid:** Improve consistency in translated setting labels, action names and related interface terminology.
* **nicoid:** Correct English singular and plural forms for comment-row counts and time values.
* **nicoid:** Recognize additional locale spelling variants and legacy Chinese language names.
* **nicoid:** Use the Japanese fallback consistently when the system language is not supported.
* **nicoid:** Preserve translation of interface text while keeping selected setting values and user-provided names unchanged, including custom-ranking names containing percent signs.

## 1.9.3 (2026-10-18)

### ✨ New Features

* **nicoid:** Add pull-to-refresh to Nico Reports.

### 🐛 Bug Fixes

* **nicoid:** Fix the Multiple Selection menu action failing to enter selection mode in local and account watch histories. ([#67](https://github.com/chikuwadon/nicoid-re-patches/issues/67))
* **nicoid:** Prevent crashes when returning to the ranking list after deleting a custom ranking. ([#68](https://github.com/chikuwadon/nicoid-re-patches/issues/68))
* **nicoid:** Apply player-button visibility settings in normal playback without requiring a fullscreen transition. ([#72](https://github.com/chikuwadon/nicoid-re-patches/issues/72))
* **nicoid:** Fix Nico Reports failing to load when opened immediately after app startup. ([#74](https://github.com/chikuwadon/nicoid-re-patches/issues/74))
* **nicoid:** Fix popup position jumps during dragging and resizing, and preserve the adjusted window position.
* **nicoid:** Correct automatic transitions to popup playback when switching apps and preserve the playback position.
* **nicoid:** Prevent duplicate player openings when returning from background or popup playback.
* **nicoid:** Prevent screen rotation from incorrectly triggering app-switch playback actions.

### 🔧 Improvements

* **nicoid:** Rework fullscreen control placement to remove unnecessary outer margins and improve icon sizing, title spacing and seek-bar accessibility.
* **nicoid:** Improve popup control alignment and sizing as the playback window changes size.
* **nicoid:** Retain tab contents and scroll positions in Nico Reports and Following, avoiding repeated loading when switching tabs.
* **nicoid:** Adapt the comment appearance editor to landscape and tablet layouts so the preview does not crowd out the settings. ([#73](https://github.com/chikuwadon/nicoid-re-patches/issues/73))
* **nicoid:** Improve font rendering, sizing and comment placement in the appearance preview.

## 1.9.2 (2026-10-17)

### ✨ New Features

* **nicoid:** Add a dedicated comment appearance editor with a preview, custom font support, finer font-weight adjustment, and controls for text size, opacity, shadows, display duration and maximum rows. ([#66](https://github.com/chikuwadon/nicoid-re-patches/issues/66))
* **nicoid:** Add one-tap background playback.
* **nicoid:** Add customizable player buttons with visibility controls, drag reordering and a reset option.
* **nicoid:** Extend always-visible playback controls to popup playback, with options for normal playback, popup playback, both or neither.
* **nicoid:** Add visibility settings for follow, like and Niconi Ads buttons in video details.
* **nicoid:** Allow the popup video-information button to be placed on the left or right.
* **nicoid:** Add tag suggestions to custom-ranking conditions using the existing search suggestion system. ([#68](https://github.com/chikuwadon/nicoid-re-patches/issues/68))
* **nicoid:** Add bulk watch-history deletion and improve access to selection controls. ([#67](https://github.com/chikuwadon/nicoid-re-patches/issues/67))

### 🐛 Bug Fixes

* **nicoid:** Fix account watch-history deletion and remove entries from the list only after successful deletion. ([#67](https://github.com/chikuwadon/nicoid-re-patches/issues/67))
* **nicoid:** Fix custom rankings failing to display when tag conditions are specified. ([#68](https://github.com/chikuwadon/nicoid-re-patches/issues/68))
* **nicoid:** Improve series continuous-playback handling and restore playback queues correctly when list views are recreated. ([#62](https://github.com/chikuwadon/nicoid-re-patches/issues/62))
* **nicoid:** Prevent crashes caused by uninitialized playback lists when taking screenshots or recreating player views.
* **nicoid:** Fix popup playback startup crashes caused by controls being customized before native views are initialized.
* **nicoid:** Restore the translucent popup toolbar background and prevent the center playback button from remaining visible after controls are hidden.
* **nicoid:** Refresh video statistics during pull-to-refresh instead of retaining outdated values.
* **nicoid:** Add an authenticated HLS relay for Google Cast playback, including playlist, audio, video and encryption-key delivery, to address playback remaining stuck on the preparation screen. ([#70](https://github.com/chikuwadon/nicoid-re-patches/issues/70))

### 🔧 Improvements

* **nicoid:** Display tag-filtered rankings after collecting the first 100 matching videos, then load further results as needed.
* **nicoid:** Improve pull-to-refresh behavior, retain existing results while loading, and preserve the displayed data when updates fail.
* **nicoid:** Standardize selection-count, select-all and clear-selection controls across supported lists. Keep selection mode active after clearing the selection.
* **nicoid:** Refine comment-preview control spacing, center dropdown text and improve the visibility of the back button.
* **nicoid:** Set the default comment shadow size to 0.5 dp and place comment appearance settings first in the comment category.
* **nicoid:** Improve player icon sizing and use thinner outlines for the center playback icons.
* **nicoid:** Distinguish follow states with neutral-colored icons for unfollowed creators and accent-colored icons for followed creators.
* **nicoid:** Clarify button-setting names and add explanatory summaries.

## 1.9.1 (2026-10-15)

### ✨ New Features

* **nicoid:** Organize local playlists into folders, with create, rename, move and delete actions.
* **nicoid:** Add a confirmation dialog for stopping ongoing cache acquisition.
* **nicoid:** Long-press an NG rule to open its individual deletion confirmation.

### 🐛 Bug Fixes

* **nicoid:** Correct interactions between series continuous playback and single-video repeat, keeping playback behavior and the repeat indicator synchronized. ([#62](https://github.com/chikuwadon/nicoid-re-patches/issues/62))
* **nicoid:** Correct theme application to dialogs, dropdowns and video-information controls, removing unintended purple and pink colors. ([#63](https://github.com/chikuwadon/nicoid-re-patches/issues/63))
* **nicoid:** Allow horizontal tab navigation from blank areas below short or empty lists.
* **nicoid:** Stop related cache acquisition before deleting cached files to prevent interrupted transfers from recreating them.
* **nicoid:** Keep playlist creation and selection actions fixed at the bottom, including when lists contain few or no items.

### 🔧 Improvements

* **nicoid:** Display video posting dates below statistics in mylists, separately from mylist registration dates.
* **nicoid:** Standardize video-list typography, thumbnail proportions, uploader placement and statistics across rankings, search, caches, watch histories, mylists and playlists.
* **nicoid:** Use `YYYY/MM/DD HH:mm` timestamps with posting, registration or viewing labels. Show each screen’s primary date first and supplementary posting dates below statistics.
* **nicoid:** Preserve watch counts, cache capacity and acquisition status, mylist notes and playlist playback controls within the shared row layout.
* **nicoid:** Retain the original large ranking-number overlay, with a small right-edge margin.
* **nicoid:** Standardize multiple-selection controls with fixed Delete and Done actions, selection counts above the list, and Select All/Clear Selection in the overflow menu.
* **nicoid:** Refine NG editor and list spacing, enlarge confirmation buttons and provide consistent touch targets.
* **nicoid:** Unify list separators using the subtle playlist-list appearance.
* **nicoid:** Replace decorative shadows and gradients with flat styling across light and dark themes while preserving existing shapes and interaction feedback.
* **nicoid:** Give video tags independent flat backgrounds with small gaps, and improve dark-mode uploader-background contrast.
* **nicoid:** Refresh legacy UI icons.
* **nicoid:** Adjust the video-row long-press delay to reduce accidental menu activation while retaining extended-hold selection.

## 1.9.0 (2026-10-14)

### ✨ New Features

* **nicoid:** Customize ranking genre order and visibility.
* **nicoid:** Create custom rankings by combining genres and tag conditions, with support for startup-screen selection.
* **nicoid:** Load additional ranking entries up to 1,000th place.
* **nicoid:** Open Niconi Ads in the in-app browser from video details.
* **nicoid:** Follow and unfollow public mylists.
* **nicoid:** Organize followed users, channels and mylists into tabs with animated swipe navigation.

### 🐛 Bug Fixes

* **nicoid:** Prevent comments from being clipped when playback controls remain visible.
* **nicoid:** Remove unintended purple and pink colors from dark-mode controls and dialogs.

### 🔧 Improvements

* **nicoid:** Redesign custom-ranking management with a fixed create button, drag reordering and batch deletion.
* **nicoid:** Refine search-dialog alignment and date/duration controls.
* **nicoid:** Standardize following-list row heights and circular user/channel icons.
* **nicoid:** Improve spacing in dialogs and video-detail controls.
* **nicoid:** Use a flat, single-color triangle for video-list actions.

## 1.8.6 (2026-10-14)

### ✨ New Features

* **nicoid:** Add cache re-acquisition from the cache list.
* **nicoid:** Add continuous and shuffle playback controls to creator Shorts lists, and shuffle playback to series lists and mylists.
* **nicoid:** Add sorting to device and account watch histories.

### 🐛 Bug Fixes

* **nicoid:** Fix cache-mode playback controls, automatic acquisition, acquisition failures and repeated downloads of completed cached videos. Allow playback while acquisition runs and report acquisition progress. ([#53](https://github.com/chikuwadon/nicoid-re-patches/issues/53))
* **nicoid:** Make the series continuous-playback checkbox correctly enable and disable playback in the current player. ([#62](https://github.com/chikuwadon/nicoid-re-patches/issues/62))
* **nicoid:** Restore the theme setting and correct theme application to video-information panels, including tablet layouts. ([#63](https://github.com/chikuwadon/nicoid-re-patches/issues/63))
* **nicoid:** Restore Shorts playback when returning from normal playback, preserving the selected video and playback position. ([#64](https://github.com/chikuwadon/nicoid-re-patches/issues/64))
* **nicoid:** Correct completed-cache detection and displayed cache sizes.
* **nicoid:** Keep cache acquisition-date sorting unchanged when video information or comments are refreshed.
* **nicoid:** Apply dark-mode colors to public mylist descriptions.
* **nicoid:** Display video durations on series and creator Shorts thumbnails.
* **nicoid:** Preserve available uploader names and posting dates in watch histories during cached playback.

### 🔧 Improvements

* **nicoid:** Refresh video information, statistics and comments during cached playback when permitted by the cache-only setting, while continuing to play the saved video.
* **nicoid:** Organize comment settings and restore missing comment-count and Google Cast controls.
* **nicoid:** Show the current playback mode and comment-fetch count with explanatory summaries.
* **nicoid:** Standardize watch-history row layout and playback-menu ordering.

## 1.8.5 (2026-10-13)

### 🐛 Bug Fixes

* **nicoid:** Initialize an unspecified upload-date range to today's date instead of reusing an old saved range.
* **nicoid:** Keep video-duration text fields, slider handles and unlimited-range controls in sync.
* **nicoid:** Preserve existing cached comments when replacement fails and recover interrupted updates.
* **nicoid:** Correct transfer-size estimates for HLS segments with implicit byte-range offsets.
* **nicoid:** Handle malformed local playlist data without crashing or overwriting the stored snapshot.

### 🔧 Improvements

* **nicoid:** Limit cache-file lookups to the relevant video folder, reuse metadata and refresh it after writes.
* **nicoid:** Keep playlist lists and scroll positions during selection, reuse video rows and save changes in the background.
* **nicoid:** Reduce repeated thumbnail-cache scans while retaining expiry and storage limits.
* **nicoid:** Verify implementation ownership and packaged helper behavior to prevent source changes from being masked by older overrides.

## 1.8.4 (2026-10-13)

### 🐛 Bug Fixes

* **nicoid:** Remove the obsolete ad-removal purchase option from settings and keep its purchase functionality disabled.
* **nicoid:** Restore patch version information when the settings entry is missing.
* **nicoid:** Reject fractional, incorrectly typed and overflowing numeric values when importing settings.
* **nicoid:** Recover cached comments from the legacy file when the compressed copy is unreadable.
* **nicoid:** Stop additional comment-history requests after the player closes or the video changes, and avoid retaining unused player instances.

### 🔧 Improvements

* **nicoid:** Avoid rewriting unchanged cache-folder settings and repeatedly compiling cache filename patterns.
* **nicoid:** Remove duplicate legacy comment files without recompressing an existing valid copy.
* **nicoid:** Reuse parsed search conditions and remove unused search-dialog adapter initialization.
* **nicoid:** Ensure updated helper implementations are included in the patch and expand regression checks for settings, storage and playback integration.

## 1.8.3 (2026-10-13)

### ✨ New Features

* **nicoid:** Add settings export and import for backups.
* **nicoid:** Add configurable search ranges for upload dates and video duration, with date pickers, duration sliders and second-precision input.
* **nicoid:** Add optional double-tap seeking during popup playback, using the normal playback seek interval. Show a dedicated close button when enabled. Disabled by default.

### 🐛 Bug Fixes

* **nicoid:** Fix comment posting for official-channel videos by selecting the designated posting thread and correct watch identity. ([#44](https://github.com/chikuwadon/nicoid-re-patches/issues/44))
* **nicoid:** Fix crashes when opening the cache list or downloading cached videos, and prompt for a storage folder when none is selected. ([#49](https://github.com/chikuwadon/nicoid-re-patches/issues/49))
* **nicoid:** Restore cache playback, reuse completed downloads and allow normal pause and resume without starting another download. ([#53](https://github.com/chikuwadon/nicoid-re-patches/issues/53))
* **nicoid:** Fix incorrect row removal and crashes when unfollowing users, and enable long-press unfollowing for official channels. ([#60](https://github.com/chikuwadon/nicoid-re-patches/issues/60))
* **nicoid:** Preserve full video details when reopening the Shorts information popup. ([#61](https://github.com/chikuwadon/nicoid-re-patches/issues/61))
* **nicoid:** Restore uploader names in account watch history.
* **nicoid:** Fix upload-date and video-duration filters not being applied to search results.
* **nicoid:** Restore formatted upload dates, uploader names and statistic icons in the cache list.
* **nicoid:** Fix clipped search-range labels and inconsistent dark-theme colors in search and cache-copy dialogs.

### 🔧 Improvements

* **nicoid:** Require an explicitly selected folder for video caches instead of using app-private storage.
* **nicoid:** Set upload-date presets relative to today: today only, one week ago, one month ago or one year ago through today.
* **nicoid:** Compress cached comments and remove orphan comment files to reduce unnecessary storage use.
* **nicoid:** Mark cache entries without completed video data as incomplete, and preserve statistic icons during progress updates.
* **nicoid:** Refine search buttons, popup close-button sizing and play/pause icon outlines.
* **nicoid:** Remove the experimental cache acceleration feature.

## 1.8.2 (2026-10-11)

### ✨ New Features

* **nicoid:** Support comment commands for named and hexadecimal colors, fixed top and bottom placement, and text sizes.
* **nicoid:** Add creator-page Shorts and series lists, portrait Shorts playback with swiping through the creator’s uploads, and continuous series playback. ([#56](https://github.com/chikuwadon/nicoid-re-patches/issues/56))
* **nicoid:** Show followed channels alongside followed users, with separate category headers, and add access to followed mylists. ([#54](https://github.com/chikuwadon/nicoid-re-patches/issues/54))
* **nicoid:** Open Shorts from Nico Reports in portrait playback and swipe through uploads in the current creator filter and chronological order. ([#58](https://github.com/chikuwadon/nicoid-re-patches/issues/58))
* **nicoid:** Add 90 fps and 120 fps comment-rendering options, with display refresh-rate requests on supported devices.
* **nicoid:** Add an optional mode that keeps player controls and the seek bar visible outside the video, disabled by default.

### 🐛 Bug Fixes

* **nicoid:** Fix crashes when scrolling the comment list immediately after opening a video with a large comment-fetch limit. ([#50](https://github.com/chikuwadon/nicoid-re-patches/issues/50))
* **nicoid:** Fix comment posting for official-channel videos by using the correct watch identity. ([#44](https://github.com/chikuwadon/nicoid-re-patches/issues/44))
* **nicoid:** Fix cache-list access after switching from shared storage to app-private storage. ([#49](https://github.com/chikuwadon/nicoid-re-patches/issues/49))
* **nicoid:** Reuse completed cached videos without downloading them again, and restore normal pause and resume controls during cache playback. ([#53](https://github.com/chikuwadon/nicoid-re-patches/issues/53))
* **nicoid:** Fix incorrect comment-download failure messages and update download progress while caching is in progress. ([#55](https://github.com/chikuwadon/nicoid-re-patches/issues/55))
* **nicoid:** Fix cache-list progress updates on the first visit and prevent successful downloads from being reported as interrupted.
* **nicoid:** Fix incorrect row selection when entering multiple-selection mode in the cache list.
* **nicoid:** Restore the AMOLED theme option and apply its colors consistently to search dialogs, video-ID entry and overflow menus. ([#51](https://github.com/chikuwadon/nicoid-re-patches/issues/51))
* **nicoid:** Apply dark and AMOLED theme colors to tablet player information panels and navigation tabs. ([#59](https://github.com/chikuwadon/nicoid-re-patches/issues/59))
* **nicoid:** Fit the entire Shorts video into the playback area without cropping its top or bottom. ([#59](https://github.com/chikuwadon/nicoid-re-patches/issues/59))
* **nicoid:** Restore switching from portrait Shorts playback to the normal player, and keep Shorts playback active when dismissing video information. ([#57](https://github.com/chikuwadon/nicoid-re-patches/issues/57))
* **nicoid:** Synchronize play and pause icons with the actual playback state after Android media-control actions in both normal and Shorts playback. ([#57](https://github.com/chikuwadon/nicoid-re-patches/issues/57))
* **nicoid:** Restore Shorts overlays, like controls and comments across the full portrait playback area.
* **nicoid:** Fix creator Shorts detection and display the creator’s name in Shorts and series pages. ([#56](https://github.com/chikuwadon/nicoid-re-patches/issues/56))
* **nicoid:** Update quality-setting summaries immediately after selection.
* **nicoid:** Fix stalled seek-bar updates, clipped controls and playback-completion freezes when controls are always visible outside the video.

### 🔧 Improvements

* **nicoid:** Improve comment frame pacing with precise timing for 60 fps, 90 fps and 120 fps rendering.
* **nicoid:** Remove the total retrieval limits for followed channels, creator Shorts and creator series, and remove the 200-video playback limit for creator Shorts. ([#54](https://github.com/chikuwadon/nicoid-re-patches/issues/54), [#56](https://github.com/chikuwadon/nicoid-re-patches/issues/56))
* **nicoid:** Show live download percentages and downloaded sizes in the cache list.
* **nicoid:** Use the configured default video quality when downloading cached videos.
* **nicoid:** Restore cached-comment identity metadata required for Nicoru actions.
* **nicoid:** Expand Shorts video information with upload dates, statistic icons, tags, uploader comments and working creator navigation.
* **nicoid:** Use wrapping hashtag chips, a circular creator avatar and a compact like icon in Shorts video information.
* **nicoid:** Show upload dates and statistic icons in creator Shorts and series video lists, using smaller text than video titles.
* **nicoid:** Match followed-channel row and icon sizes to followed-user rows, and remove duplicate following shortcuts.
* **nicoid:** Remove the extra creator Shorts and series button from video information.
* **nicoid:** Refine always-visible player controls with compact sizing, reordered actions, a dedicated play/pause button and a comment area that stays clear of the controls.
* **nicoid:** Show descriptive selected-item counts in deletion confirmations and place Done before Delete in multiple-selection controls.
* **nicoid:** Improve image loading, reuse completed caches and cancel obsolete requests when switching creator-page tabs.

## 1.8.1 (2026-10-09)

### ✨ New Features

* **nicoid:** Add double-tap seeking with a 1–60 second slider and an Off position at the left end. ([#41](https://github.com/chikuwadon/nicoid-re-patches/issues/41))
* **nicoid:** Open video actions in a popup on long press.
* **nicoid:** Add an uploader-blocking action with confirmation, registering the uploader or channel name as an exact-match content filter.
* **nicoid:** Add device-local playlists with folder creation and deletion, video moves, and single or batch video deletion.
* **nicoid:** Add checkbox controls for continuous and shuffle playback within the current playlist folder, supporting normal, popup and background playback.
* **nicoid:** Add shuffle playback to device and account watch history.
* **nicoid:** Allow folder creation when choosing an account mylist for video registration.
* **nicoid:** Show series, parent works and child works for Shorts, and support creator following. ([#43](https://github.com/chikuwadon/nicoid-re-patches/issues/43))

### 🐛 Bug Fixes

* **nicoid:** Restore channel following and correct navigation to creator pages. ([#42](https://github.com/chikuwadon/nicoid-re-patches/issues/42))
* **nicoid:** Fix crashes when posting comments. ([#44](https://github.com/chikuwadon/nicoid-re-patches/issues/44))
* **nicoid:** Restore Watch Later registration using the current endpoint. ([#45](https://github.com/chikuwadon/nicoid-re-patches/issues/45))
* **nicoid:** Restore portrait Shorts playback when entering fullscreen from the normal player. ([#46](https://github.com/chikuwadon/nicoid-re-patches/issues/46))
* **nicoid:** Restore official-channel uploaded-video lists, including thumbnails and statistics, using the same row layout as user uploads. ([#47](https://github.com/chikuwadon/nicoid-re-patches/issues/47))
* **nicoid:** Show downloaded thumbnail artwork in media controls during offline cache playback. ([#48](https://github.com/chikuwadon/nicoid-re-patches/issues/48))
* **nicoid:** Restore app-private cache storage as the default and a selectable location, allowing downloads without choosing a shared-storage folder. ([#49](https://github.com/chikuwadon/nicoid-re-patches/issues/49))
* **nicoid:** Remove empty cache folders after deleting their cached videos.
* **nicoid:** Preserve the settings screen and scroll position when changing the app language.
* **nicoid:** Fix video-list taps and honor the configured playback mode in playlists.
* **nicoid:** Synchronize Shorts overlays with playback controls and resume paused Shorts on video taps.
* **nicoid:** Clear selected rows when leaving multiple-selection mode.
* **nicoid:** Fix crashes when opening settings, creator pages, Shorts and video-action popups.

### 🔧 Improvements

* **nicoid:** Match device-playlist layouts and selection controls to account mylists.
* **nicoid:** Use an extended long press to enter multiple-selection mode in watch history, mylists, cache lists and playlists, while retaining the action popup on a regular long press.
* **nicoid:** Unify multiple-selection controls, show the selected-item count, remove the Copy action, and remove Delete all history from overflow menus.
* **nicoid:** Simplify the Shorts overlay with compact creator and title text, translucent like and follow icons, and an oval comment entry while preserving the bottom controls.
* **nicoid:** Apply consistent dark-mode and theme colors to action popups, comment forms, folder dialogs and playback-setting sliders.
* **nicoid:** Add a reset-to-default control for the default playback speed.
* **nicoid:** Clarify content-filter setting summaries.

## 1.8.0 (2026-10-08)

### ✨ New Features

* **nicoid:** Restore Nico Reports with creator and activity filters, including video-view milestones.
* **nicoid:** Add My Page with profile information and shortcuts to account pages.
* **nicoid:** Add creator follow and unfollow controls to video information, with an option to hide the follow button. ([#39](https://github.com/chikuwadon/nicoid-re-patches/issues/39))
* **nicoid:** Show series, parent works and child works in video information, with thumbnails, expandable lists and in-app playback for videos.
* **nicoid:** Add settings search.
* **nicoid:** Add an NG comment manager with rule creation, deletion and batch deletion.
* **nicoid:** Expand content filtering with partial, exact and regular-expression matching, rule enable/disable controls, and confirmed single or batch deletion.

### 🐛 Bug Fixes

* **nicoid:** Restore normal playback at the current position when returning to the app from automatic background playback. ([#37](https://github.com/chikuwadon/nicoid-re-patches/issues/37))
* **nicoid:** Fix a crash when returning to normal playback after extended popup playback.
* **nicoid:** Fix deletion of account watch history. ([#38](https://github.com/chikuwadon/nicoid-re-patches/issues/38))
* **nicoid:** Apply dark-mode colors to the license dialog and content-filter forms.
* **nicoid:** Fix the missing English translation for the startup-screen setting.

### 🔧 Improvements

* **nicoid:** Rename the Content filter settings category to Other and move content filtering, search suggestions, sidebar Shorts visibility and creator follow-button visibility into it.
* **nicoid:** Use compact My Page rows and a circular follow icon with a distinct following state.
* **nicoid:** Keep all Nico Reports activity filters visible without horizontal scrolling and select Content uploads by default.
* **nicoid:** Reuse loaded series and work lists when expanding them again.

## 1.7.2 (2026-10-07)

### 🐛 Bug Fixes

* **nicoid:** Fix settings-screen theming when using the legacy Android PreferenceActivity.
* **nicoid:** Fix background playback when switching apps and preserve the playback position during the transition. ([#37](https://github.com/chikuwadon/nicoid-re-patches/issues/37))

## 1.7.1 (2026-10-07)

### ✨ New Features

* **nicoid:** Add a bold-comments setting.
* **nicoid:** Add a comment retrieval target in 500-comment steps, up to 10,000 comments, and merge additional modern comment history without duplicates.
* **nicoid:** Add a search-suggestions toggle.

### 🐛 Bug Fixes

* **nicoid:** Restore video titles and thumbnails in Android media controls during normal playback. ([#28](https://github.com/chikuwadon/nicoid-re-patches/issues/28))
* **nicoid:** Apply dark-mode and Material You colors consistently to NG input fields and the empty saved-NG message. ([#27](https://github.com/chikuwadon/nicoid-re-patches/issues/27))
* **nicoid:** Restore single-tap expansion of truncated comments, reserve NG actions for long presses, and recognize rapid double taps correctly. ([#31](https://github.com/chikuwadon/nicoid-re-patches/issues/31))
* **nicoid:** Keep auto-follow and sort controls visible while scrolling, and retain auto-follow until manually disabled. ([#34](https://github.com/chikuwadon/nicoid-re-patches/issues/34))
* **nicoid:** Follow the last comment at or before the current playback position and align it with the bottom of the list. ([#36](https://github.com/chikuwadon/nicoid-re-patches/issues/36))
* **nicoid:** Prevent internal video navigation from triggering app-switch background playback, and let other videos open normally during background playback. ([#37](https://github.com/chikuwadon/nicoid-re-patches/issues/37))
* **nicoid:** Rebind media controls and clear the previous player session when switching between background videos, fixing stopped playback and stale playback times. ([#37](https://github.com/chikuwadon/nicoid-re-patches/issues/37))
* **nicoid:** Align search and NG-input carets with their underlines and use theme-aware video-ID input backgrounds.
* **nicoid:** Complete missing Japanese, English, and Traditional Chinese translations, including reset buttons, startup options, and comment settings.

### 🔧 Improvements

* **nicoid:** Use subdued NG buttons, reduce delete-button size, and confirm before deleting a saved NG rule.
* **nicoid:** Center comment text vertically and reduce comment-list text size to display more rows.
* **nicoid:** Move tap behavior below link behavior in General and remove the empty Video list category.
* **nicoid:** Save debug logs to Downloads after confirmation using `nicoid-re_log_yyyyMMddHHmmss.txt` filenames.
* **nicoid:** Shorten the cast comment-reduction description and clarify the comment retrieval summary.
* **nicoid:** Reduce settings-translation work and comment-history parsing allocations to improve responsiveness.

## 1.7.0 (2026-10-06)

### ✨ New Features

* **nicoid:** Add Android media controls for normal, background, and popup playback, including lock-screen controls. ([#28](https://github.com/chikuwadon/nicoid-re-patches/issues/28))
* **nicoid:** Add an AMOLED dark theme with pure-black backgrounds. ([#30](https://github.com/chikuwadon/nicoid-re-patches/issues/30))
* **nicoid:** Jump to a comment’s playback time by double-tapping it in the comment list. ([#31](https://github.com/chikuwadon/nicoid-re-patches/issues/31))
* **nicoid:** Adjust scrolling-comment speed through the comment display-duration setting. ([#33](https://github.com/chikuwadon/nicoid-re-patches/issues/33))
* **nicoid:** Automatically follow the current playback position in the comment list, including after seeking. ([#34](https://github.com/chikuwadon/nicoid-re-patches/issues/34))
* **nicoid:** Show nicoru counts and selected states, send and undo nicoru reactions, and sort comments by nicoru count. ([#35](https://github.com/chikuwadon/nicoid-re-patches/issues/35))
* **nicoid:** Add video likes with a rounded outline and a fixed label.
* **nicoid:** Add a startup-screen selector, search suggestions, and a separate mobile-data quality setting.

### 🐛 Bug Fixes

* **nicoid:** Fix unreadable NG-registration input fields in dark mode and Material You. ([#27](https://github.com/chikuwadon/nicoid-re-patches/issues/27))
* **nicoid:** Increase comment sizes for full-screen Shorts and keep comments within the viewport. ([#29](https://github.com/chikuwadon/nicoid-re-patches/issues/29))
* **nicoid:** Redraw comment sorting immediately and keep nicoru buttons enabled for undo. ([#35](https://github.com/chikuwadon/nicoid-re-patches/issues/35))
* **nicoid:** Fix ranking refresh behavior and refine playback and popup handling.

### 🔧 Improvements

* **nicoid:** Add sliders for comment size, opacity, shadow size, maximum rows, and display duration.
* **nicoid:** Show saved NG rules with per-item deletion and rounded theme-aware registration/deletion buttons.
* **nicoid:** Refine reaction icons, ranking period selection, search suggestions, and theme consistency.

## 1.6.3 (2026-10-05)

### ✨ New Features

* **nicoid:** Choose Light mode, Dark mode, or Material You from theme settings.

### 🐛 Bug Fixes

* **nicoid:** Restore playback controls in landscape tablet mode. ([#26](https://github.com/chikuwadon/nicoid-re-patches/issues/26))

### 🔧 Improvements

* **nicoid:** Increase playback-control sizes and spacing in tablet mode.
* **nicoid:** Remove the encyclopedia indicator from video tags because article-existence information is unreliable.

## 1.6.2 (2026-10-05)

### 🐛 Bug Fixes

* **nicoid:** Use icons consistently for video statistics in local and account watch history, and hide unavailable account watch counts.

### 🔧 Improvements

* **nicoid:** Display views, comments, likes, and mylists as icons in video information, with additional spacing around the statistics row.

## 1.6.1 (2026-10-05)

### 🐛 Bug Fixes

* **nicoid:** Complete missing English and Traditional Chinese translations for playback-speed controls, volume/brightness swipe settings, cache operations, permissions, Cast status, sorting, playlists, following, and video statistics.

## 1.6.0 (2026-10-05)

### ✨ New Features
* **nicoid:** Choose a cache folder using the Android folder picker.
* **nicoid:** Adjust playback speed from 0.1× to 3.0× in 0.05× steps with a slider, including the default speed setting.
* **nicoid:** Add optional vertical-swipe volume and brightness controls with accidental-swipe protection.

### 🐛 Bug Fixes
* **nicoid:** Restore offline playback of cached videos and local watch-history persistence.
* **nicoid:** Keep scrolling comments at normal speed during faster playback and fix popup comment outlines and crashes.
* **nicoid:** Keep unrelated comment files out of the selected cache folder and prevent unplayable cache markers from appearing in gallery apps.
* **nicoid:** Apply dark mode to comment-command dialogs and show the default playback speed correctly.

### 🔧 Improvements
* **nicoid:** Group each cached video in its own video-ID folder and consolidate HLS segments into a cache container.
* **nicoid:** Refresh playback icons and refine control sizes, spacing, translucent backgrounds, and fullscreen title bars.
* **nicoid:** Center translucent volume and brightness indicators on the video and use icons with percentage values.
* **nicoid:** Unify rounded dialog styling and improve text-field spacing and underline alignment.
* **nicoid:** Notify when a cache download starts as well as when it finishes.

## 1.5.0 (2026-10-04)

### ✨ New Features
* **nicoid:** Add logout to account settings.
* **nicoid:** Add keyword and channel filters to hide matching videos.
* **nicoid:** Show paid labels on video thumbnails.

### 🐛 Bug Fixes
* **nicoid:** Fix deleted local watch history reappearing after reload and remove duplicated watch-count text.
* **nicoid:** Simplify saved-login summaries and quality labels before loading a video.
* **nicoid:** Support authenticated HLS delivery in Google Cast forwarding.

### 🔧 Improvements
* **nicoid:** Reduce repeated list and thumbnail requests and cancel obsolete loading tasks.

## 1.5.0-dev.8 (2026-10-04)

### 🐛 Bug Fixes

* **nicoid:** Refine paid labels with top-left placement, duration-matched text, a rounded bottom-right corner, and a dark gray background in dark mode.

## 1.5.0-dev.7 (2026-10-04)

### 🐛 Bug Fixes

* **nicoid:** Fix paid labels not appearing when video list rows are first displayed.

## 1.5.0-dev.6 (2026-10-04)

### ✨ New Features

* **nicoid:** Label paid videos in video lists.

## 1.5.0-dev.5 (2026-10-04)

### 🐛 Bug Fixes

* **nicoid:** Reduce repeated ranking/search requests and thumbnail downloads, and optimize content filtering.
* **nicoid:** Cancel obsolete Shorts requests when leaving a screen.

## 1.5.0-dev.4 (2026-10-04)

### 🐛 Bug Fixes

* **nicoid:** Show keyword and channel filters directly below comment settings.
* **nicoid:** Preserve delivery authentication and relay HLS playlists and resources for Google Cast.

## 1.5.0-dev.3 (2026-10-04)

### 🐛 Bug Fixes

* **nicoid:** Show keyword and channel filters directly below comment settings.
* **nicoid:** Preserve delivery authentication and relay HLS playlists and resources for Google Cast.

## 1.5.0-dev.2 (2026-10-04)

### ✨ New Features

* **nicoid:** Add a channel-name filter and place content filters directly below comment settings.

### 🐛 Bug Fixes

* **nicoid:** Add Google Cast diagnostics to distinguish discovery, receiver launch, and stream transfer failures.

## 1.5.0-dev.1 (2026-10-03)

### ✨ New Features

* **nicoid:** Add sign-out and a keyword content filter for video lists and Shorts.

### 🐛 Bug Fixes

* **nicoid:** Fix deleted local watch history reappearing after reload.
* **nicoid:** Remove redundant sign-in, quality, and watch-count descriptions.

## 1.4.1 (2026-10-03)

### 🐛 Bug Fixes

* **nicoid:** Show video statistics with play, comment, heart, and folder icons in the official order.
* **nicoid:** Dim video statistics icons in dark mode and remove the registration prompt and divider from video information.

## 1.4.1-dev.2 (2026-10-03)

### 🐛 Bug Fixes

* **nicoid:** Dim video statistics icons in dark mode and remove the registration prompt and divider from video information.

## 1.4.1-dev.1 (2026-10-03)

### 🐛 Bug Fixes

* **nicoid:** Show video statistics with play, comment, heart, and folder icons in the official order.

## 1.4.0 (2026-10-03)

### ✨ New Features

* **nicoid:** Add manual session-cookie sign-in for devices that cannot use the WebView sign-in screen.

### 🐛 Bug Fixes

* **nicoid:** Restore video cache downloads with the required delivery cookie and Origin header.
* **nicoid:** Open external pop-up playback links without bringing the main app to the foreground.

## 1.4.0-dev.1 (2026-10-03)

### ✨ New Features

* **nicoid:** Add manual session-cookie sign-in for devices that cannot use the WebView sign-in screen, with Japanese, English, and Traditional Chinese UI.

### 🐛 Bug Fixes

* **nicoid:** Restore video cache downloads with the required delivery cookie and Origin header.
* **nicoid:** Open external pop-up playback links without bringing the main app to the foreground.

## 1.3.5-dev.3 (2026-10-03)

### 🐛 Bug Fixes

* **nicoid:** Keep the originating app in front when opening a video link in pop-up playback mode.

* **nicoid:** Fix an installation failure introduced in the previous development build.

## 1.3.5-dev.2 (2026-10-03)

### 🐛 Bug Fixes

* **nicoid:** Keep the originating app in front when opening a video link in pop-up playback mode.

## 1.3.5-dev.1 (2026-10-03)

### 🐛 Bug Fixes

* **nicoid:** Restore the delivery credential used by video cache downloads.
* **nicoid:** Suppress the outdated Android 11 migration prompt for the current app-specific folder.
* **nicoid:** Clarify cache storage options.

## 1.3.4 (2026-10-02)

### 🐛 Bug Fixes

* **nicoid:** Apply selected language to added UI ([0c1f182](https://github.com/chikuwadon/nicoid-re-patches/commit/0c1f1820679bfeafc4eb8230a844889da19e5ce6))

## 1.3.4-dev.1 (2026-10-02)

### 🐛 Bug Fixes

* **nicoid:** Apply selected language to added UI ([0c1f182](https://github.com/chikuwadon/nicoid-re-patches/commit/0c1f1820679bfeafc4eb8230a844889da19e5ce6))

## 1.3.3 (2026-10-02)

### 🐛 Bug Fixes

* **nicoid:** Add missing English and Traditional Chinese translations and improve interface wording.
* **nicoid:** Update the patch description in Morphe Manager to English.

## 1.3.2 (2026-10-02)

### 🐛 Bug Fixes

* **nicoid:** Minor fixes have been made.

## 1.3.1 (2026-10-02)

### 🐛 Bug Fixes

* **nicoid:** Minor fixes have been made.

## 1.3.0 (2026-10-02)

### 🐛 Bug Fixes

* **nicoid:** Fix pull-to-refresh getting stuck on search results.
* **nicoid:** Fix Shorts video sizing, seek bar visibility, and swipe navigation.
* **nicoid:** Apply Material You colors to loading indicators and new screens.

### ✨ New Features

* **nicoid:** Add NicoNico Shorts playback with full-screen portrait video and comments.
* **nicoid:** Add swipe navigation and tap-to-show controls for the Shorts list, home, and video information.
* **nicoid:** Add a Shorts home with horizontal thumbnails, keyword search, and refresh.
* **nicoid:** Add an option to hide the Shorts menu entry.
* **nicoid:** Add pull-to-refresh for search results.
* **nicoid:** Add app restart to the menu and debug log sharing to settings.

## [1.3.0-dev.4](https://github.com/chikuwadon/nicoid-re-patches/compare/v1.3.0-dev.3...v1.3.0-dev.4) (2026-10-02)

### 🐛 Bug Fixes

* center the niconico return icon on Shorts home ([98fe020](https://github.com/chikuwadon/nicoid-re-patches/commit/98fe020d27062bec57fe4e243a5004b02c255b4c))

## [1.3.0-dev.3](https://github.com/chikuwadon/nicoid-re-patches/compare/v1.3.0-dev.2...v1.3.0-dev.3) (2026-10-02)

### 🐛 Bug Fixes

* hide Shorts controls, search short videos and finalize home menu ([5b0aefc](https://github.com/chikuwadon/nicoid-re-patches/commit/5b0aefcce6f9a2b1dd80ca6217c8ebc33e06a1ad))
* verify the short-only search endpoint in helper builds ([eaf384a](https://github.com/chikuwadon/nicoid-re-patches/commit/eaf384a9061e6bd8635b548cb268505e722fcaf2))

## [1.3.0-dev.2](https://github.com/chikuwadon/nicoid-re-patches/compare/v1.3.0-dev.1...v1.3.0-dev.2) (2026-10-02)

### 🐛 Bug Fixes

* fill Shorts video area and reorganize playback and menu controls ([475d654](https://github.com/chikuwadon/nicoid-re-patches/commit/475d6549613774ef288f364a319be1916a8fad5c))
* import Shorts list and debug preference widgets ([c3e75d1](https://github.com/chikuwadon/nicoid-re-patches/commit/c3e75d1d15efc8806648f4e7a6ee31545a2ea984))

## [1.3.0-dev.1](https://github.com/chikuwadon/nicoid-re-patches/compare/v1.2.1...v1.3.0-dev.1) (2026-10-02)

### 🐛 Bug Fixes

* check DEX using stable markers ([9553293](https://github.com/chikuwadon/nicoid-re-patches/commit/9553293b64aa45105da9016e2df220f43d704ded))
* create D8 output directory ([b981cec](https://github.com/chikuwadon/nicoid-re-patches/commit/b981cece710eee160dc568466fef01b789b9258a))
* generate patch version before helper compilation ([4882741](https://github.com/chikuwadon/nicoid-re-patches/commit/488274103bb0f3009fb07c6006bd7941368735e3))
* match shorts loading text in build check ([efa1ac9](https://github.com/chikuwadon/nicoid-re-patches/commit/efa1ac9fd99f53fd0c1929f9b6ba2e7dede75a9d))
* preserve existing helper classes when building DEX ([4c0d77a](https://github.com/chikuwadon/nicoid-re-patches/commit/4c0d77ad992b9811c8391a513b5e5846b984064c))
* refresh search via normal loading flow and theme indicator ([073d422](https://github.com/chikuwadon/nicoid-re-patches/commit/073d422c7f32c9de7901a3f182dcb6adaa1a5668))
* retain Morphe package repository for CI builds ([80f5caa](https://github.com/chikuwadon/nicoid-re-patches/commit/80f5caaff1ba6809b1689db62c8926c87fee5150))
* update patch description ([6bd9db6](https://github.com/chikuwadon/nicoid-re-patches/commit/6bd9db6520e61f2612ad8380dc47fac327e60e8c))

### ✨ New Features

* add portrait short-video feed and guarded swipe navigation ([887b3ee](https://github.com/chikuwadon/nicoid-re-patches/commit/887b3eea6cc90befe77c2a38681f8eb48f669128))
* improve Shorts playback and refresh behavior ([2aa2401](https://github.com/chikuwadon/nicoid-re-patches/commit/2aa2401939456fbc8362179966ea4442b689ce61))
* modernize shorts feed, settings and refresh behavior ([1d8e74e](https://github.com/chikuwadon/nicoid-re-patches/commit/1d8e74e72e0168d28518dae8e94e273bb5877129))
* refresh ranking and search lists with pull gesture ([d440fae](https://github.com/chikuwadon/nicoid-re-patches/commit/d440fae35d0f87aee9b0ecd4b88d2df395c373d9))
* rename patch entry to nicoid Re ([92a8b53](https://github.com/chikuwadon/nicoid-re-patches/commit/92a8b53acd552940b3af128fa4648399a4bb1476))

## [1.2.0](https://github.com/chikuwadon/nicoid-re-patches/compare/v1.1.0...v1.2.0) (2026-10-01)

### ✨ New Features

* **nicoid:** rename patch entry to nicoid Re ([3852687](https://github.com/chikuwadon/nicoid-re-patches/commit/3852687e134c206f02e70a98159be229aaf5b4fa))

## [1.2.0-dev.8](https://github.com/chikuwadon/nicoid-re-patches/compare/v1.2.0-dev.7...v1.2.0-dev.8) (2026-10-02)

### ✨ New Features

* improve Shorts playback and refresh behavior ([2aa2401](https://github.com/chikuwadon/nicoid-re-patches/commit/2aa2401939456fbc8362179966ea4442b689ce61))

## [1.2.0-dev.7](https://github.com/chikuwadon/nicoid-re-patches/compare/v1.2.0-dev.6...v1.2.0-dev.7) (2026-10-02)

### 🐛 Bug Fixes

* preserve existing helper classes when building DEX ([4c0d77a](https://github.com/chikuwadon/nicoid-re-patches/commit/4c0d77ad992b9811c8391a513b5e5846b984064c))

## [1.2.0-dev.6](https://github.com/chikuwadon/nicoid-re-patches/compare/v1.2.0-dev.5...v1.2.0-dev.6) (2026-10-02)

### 🐛 Bug Fixes

* check DEX using stable markers ([9553293](https://github.com/chikuwadon/nicoid-re-patches/commit/9553293b64aa45105da9016e2df220f43d704ded))
* create D8 output directory ([b981cec](https://github.com/chikuwadon/nicoid-re-patches/commit/b981cece710eee160dc568466fef01b789b9258a))
* generate patch version before helper compilation ([4882741](https://github.com/chikuwadon/nicoid-re-patches/commit/488274103bb0f3009fb07c6006bd7941368735e3))
* match shorts loading text in build check ([efa1ac9](https://github.com/chikuwadon/nicoid-re-patches/commit/efa1ac9fd99f53fd0c1929f9b6ba2e7dede75a9d))
* retain Morphe package repository for CI builds ([80f5caa](https://github.com/chikuwadon/nicoid-re-patches/commit/80f5caaff1ba6809b1689db62c8926c87fee5150))

### ✨ New Features

* modernize shorts feed, settings and refresh behavior ([1d8e74e](https://github.com/chikuwadon/nicoid-re-patches/commit/1d8e74e72e0168d28518dae8e94e273bb5877129))

## [1.2.0-dev.5](https://github.com/chikuwadon/nicoid-re-patches/compare/v1.2.0-dev.4...v1.2.0-dev.5) (2026-10-01)

### ✨ New Features

* add portrait short-video feed and guarded swipe navigation ([887b3ee](https://github.com/chikuwadon/nicoid-re-patches/commit/887b3eea6cc90befe77c2a38681f8eb48f669128))

## [1.2.0-dev.4](https://github.com/chikuwadon/nicoid-re-patches/compare/v1.2.0-dev.3...v1.2.0-dev.4) (2026-10-01)

### 🐛 Bug Fixes

* refresh search via normal loading flow and theme indicator ([073d422](https://github.com/chikuwadon/nicoid-re-patches/commit/073d422c7f32c9de7901a3f182dcb6adaa1a5668))

## [1.2.0-dev.3](https://github.com/chikuwadon/nicoid-re-patches/compare/v1.2.0-dev.2...v1.2.0-dev.3) (2026-10-01)

### ✨ New Features

* refresh ranking and search lists with pull gesture ([d440fae](https://github.com/chikuwadon/nicoid-re-patches/commit/d440fae35d0f87aee9b0ecd4b88d2df395c373d9))

## [1.2.0-dev.2](https://github.com/chikuwadon/nicoid-re-patches/compare/v1.2.0-dev.1...v1.2.0-dev.2) (2026-10-01)

### 🐛 Bug Fixes

* update patch description ([6bd9db6](https://github.com/chikuwadon/nicoid-re-patches/commit/6bd9db6520e61f2612ad8380dc47fac327e60e8c))

## [1.2.0-dev.1](https://github.com/chikuwadon/nicoid-re-patches/compare/v1.1.0...v1.2.0-dev.1) (2026-10-01)

### ✨ New Features

* rename patch entry to nicoid Re ([92a8b53](https://github.com/chikuwadon/nicoid-re-patches/commit/92a8b53acd552940b3af128fa4648399a4bb1476))

## [1.1.0](https://github.com/chikuwadon/nicoid-mod-patches/compare/v1.0.0...v1.1.0) (2026-10-01)

### 🐛 Bug Fixes

* **nicoid:** expose popup and background playback in related-video menus ([cd0fa3d](https://github.com/chikuwadon/nicoid-mod-patches/commit/cd0fa3dffd2f250495bfcedf787fa3f10a2ffb21))

### ✨ New Features

* **nicoid:** add playback policies and improve popup and video information ([3ea7f8a](https://github.com/chikuwadon/nicoid-mod-patches/commit/3ea7f8a56b7c11f3659d5bb78a8958313f50b116))
* **nicoid:** release nicoid Re v1.1.0 ([5946e79](https://github.com/chikuwadon/nicoid-mod-patches/commit/5946e79a9135c620021c37e743c2ba1b84aaa6a2))

## [1.1.0-dev.2](https://github.com/chikuwadon/nicoid-mod-patches/compare/v1.1.0-dev.1...v1.1.0-dev.2) (2026-10-01)

### 🐛 Bug Fixes

* expose popup and background playback in related-video menus ([cd0fa3d](https://github.com/chikuwadon/nicoid-mod-patches/commit/cd0fa3dffd2f250495bfcedf787fa3f10a2ffb21))

## [1.1.0-dev.1](https://github.com/chikuwadon/nicoid-mod-patches/compare/v1.0.0...v1.1.0-dev.1) (2026-10-01)

### ✨ New Features

* add playback policies and improve popup and video information ([3ea7f8a](https://github.com/chikuwadon/nicoid-mod-patches/commit/3ea7f8a56b7c11f3659d5bb78a8958313f50b116))

## 1.0.0 (2026-10-01)

Changes from the original nicoid 6.49 to nicoid Re v1.0.0.

### ✨ New Features

* **nicoid:** Add an in-app web login using the current NicoNico account page and save the authenticated session.
* **nicoid:** Add optional Material You wallpaper colors on Android 12 and later.
* **nicoid:** Resize popup playback with a two-finger pinch, preserving the video aspect ratio and saving the window bounds.
* **nicoid:** Add popup quality, playback-speed (0.75×, 1×, 1.25×, 1.5×, and 2×), and loop controls.
* **nicoid:** Add five comment sizes (60%, 80%, 100%, 120%, and 140%) for normal and popup playback, applied from the next playback.

### 🐛 Bug Fixes

* **nicoid:** Restore video loading and playback through current watch metadata and authenticated HLS delivery APIs.
* **nicoid:** Restore comment loading through the current comment-thread API.
* **nicoid:** Update ranking, keyword/tag search, and account watch-history retrieval for current service endpoints and response formats.
* **nicoid:** Adapt video caching and cached-comment loading to HLS playback.
* **nicoid:** Fix the comment-renderer transfer crash when returning from popup to normal playback.
* **nicoid:** Preserve the playback position and playing/paused state when changing quality, and map high quality to the highest available stream.
* **nicoid:** Fix light-theme uploader/action backgrounds and comment-list text, including when the system uses dark mode.

### 🔧 Improvements

* **nicoid:** Show available video resolutions in quality settings after metadata loads, with video-dependent descriptions before loading.
* **nicoid:** Place compact, right-aligned popup controls at the top so the seek bar stays unobstructed, and improve text-control readability and touch areas.
* **nicoid:** Clamp popup resizing and movement to screen bounds and suppress button/seek actions during pinch gestures while retaining single-finger movement and corner resizing.
* **nicoid:** Move Google Cast connect/disconnect controls below the comment settings and remove their duplicate menu/sidebar entries.
* **nicoid:** Disable advertising requests and banner creation, and remove advertising startup registrations and the ad-removal billing screen.
* **nicoid:** Identify the modified app as nicoid Re with the separate package `com.sauzask.nicoid.hls` and show the patch version in Settings while retaining app version 6.49.

## 1.0.0-dev.1 (2026-09-30)

### ✨ New Features

* prepare stable nicoid mod v1.00 release ([491641d](https://github.com/chikuwadon/nicoid-mod-patches/commit/491641d5f521bacf0e7b72e51ff1124a22398cdd))

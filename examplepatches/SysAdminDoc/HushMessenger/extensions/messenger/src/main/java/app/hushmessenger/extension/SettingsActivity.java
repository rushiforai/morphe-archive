package app.hushmessenger.extension;

import android.app.Activity;
import android.app.ActivityManager;
import android.content.ClipData;
import android.content.ClipDescription;
import android.content.ClipboardManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.graphics.Rect;
import android.view.Gravity;
import android.os.Build;
import android.os.Bundle;
import android.os.PersistableBundle;
import android.view.DisplayCutout;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.view.WindowManager;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.text.Editable;
import android.util.TypedValue;
import android.text.TextWatcher;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Locale;
import java.util.Set;

/** A launcher entry keeps settings discoverable without replacing a Messenger menu action. */
public final class SettingsActivity extends Activity {
    // Package-private for the sections that live in classes of their own.
    SettingsUi ui;
    SettingsText text;
    private LinearLayout controlsPage;
    private LinearLayout header, brand, controlsContent;
    /** The main page's groups of category rows, the rows under them, a category page's top room and the account notice. */
    private LinearLayout homeGroups, homeBottom, hero, riskNotice, suspendedSteps;
    /** The bar's names: Search settings, a category's, and HushMessenger's logo and name. Only one shows at a time. */
    private TextView searchTitle, pageName;
    private LinearLayout brandMark;
    /** The bar's search button, the search field's row, and the tabs' row with Page up, Page down and Restart at its end. */
    private android.widget.ImageButton searchButton;
    private LinearLayout searchRow, tabsRow;
    /** Whether the search button opened the field, which otherwise stays folded until there's something typed in it. */
    private boolean searchOpen;
    /** Each category's row on the main page, by section id. */
    private final Map<String, LinearLayout> categoryRows = new java.util.LinkedHashMap<>();
    /** Each category's tile in the grid, by section id. */
    private final Map<String, LinearLayout> categoryTiles = new java.util.LinkedHashMap<>();
    /** Each group on the main page: its label, its grid of tiles (null with no categories) and its card of rows. */
    private final List<View[]> homeGroupParts = new ArrayList<>();
    /** The main page's own rows a search can find, each with the words that find it, and the ones the search found. */
    private final Map<View, String> homeFinds = new java.util.LinkedHashMap<>();
    private final java.util.Set<View> homeFound = new java.util.HashSet<>();
    /** The chips on a category's page. */
    private CategoryStrip strip;
    /** Each Controls category's Reset to defaults, shown only on that category's own page. */
    private final Map<String, Button> pageResets = new java.util.LinkedHashMap<>();
    /** #356: the App group's Lock these settings row, and the screen in settings' place while the lock asks. */
    final SettingsLockRow settingsLock = new SettingsLockRow(this);
    private ScrollView controlsScroll;
    private TextView gmsCoreNotice;
    private EditText search;
    private SettingsDialog licenses;
    private boolean compact, scrollHeader, binding, lightTheme, recreatingTheme, lightRowFollows;
    /** The Light theme row, rebuilt in place when Follow your phone's dark mode turns on or off under it. */
    private LinearLayout lightRow;
    /** The scroll to put back after a restore, and the main page's while a category page shows, for coming back to it. */
    private int restoreControlsScroll = -1, homeScroll;
    private final List<Switch> switches = new ArrayList<>();
    private final List<RadioButton> bubbleModes = new ArrayList<>();
    private final Map<String, TextView> activityLabels = new java.util.HashMap<>();
    private final Map<Switch, CharSequence> switchDescriptions = new java.util.HashMap<>();
    private final UpdateCheck updates = new UpdateCheck(this);
    private final MessageLogSheet messageLog = new MessageLogSheet(this);
    private final AutoReplySheet autoReplies = new AutoReplySheet(this);
    private final ThemeColors themeColors = new ThemeColors(this);
    private final ChoicesBackup backup = new ChoicesBackup(this);
    private final FontFileRow fontFile = new FontFileRow(this);
    private final HomeHeaderRow homeHeader = new HomeHeaderRow(this);
    private final HiddenWordsRow hiddenWords = new HiddenWordsRow(this);
    private final TabIconsRow tabIcons = new TabIconsRow(this);
    private final ChatsBackgroundRow chatsBackground = new ChatsBackgroundRow(this);
    private final OwnChatSoundsRow ownChatSounds = new OwnChatSoundsRow(this);
    private final MessageActionsRow messageActions = new MessageActionsRow(this);
    private final ChatMenuItemsRow chatMenuItems = new ChatMenuItemsRow(this);
    private final ProfileMenuRow profileMenuItems = new ProfileMenuRow(this);
    private final InvisibleButtonsRow invisibleButtons = new InvisibleButtonsRow(this);
    private final MenuRowsRow menuRows = new MenuRowsRow(this);
    private final CallCaptionsRow callCaptions = new CallCaptionsRow(this);
    private final RefreshRateRow refreshRates = new RefreshRateRow(this);
    private final SettingsLanguageRow settingsLanguage = new SettingsLanguageRow(this);
    final NewRowMarkRow newRowMark = new NewRowMarkRow(this);
    private final SeeThroughTabBarRow seeThroughLevels = new SeeThroughTabBarRow(this);
    private final StoryRowSizeRow storyRowSizes = new StoryRowSizeRow(this);
    private final MessageEffectRow messageEffects = new MessageEffectRow(this);
    private final ThinStoryRingsRow thinRingWidths = new ThinStoryRingsRow(this);
    private final BubbleCornersRow bubbleCorners = new BubbleCornersRow(this);
    private final AutoReplyWaitRow autoReplyWaits = new AutoReplyWaitRow(this);
    private final AutoReplyPickRow autoReplyPicks = new AutoReplyPickRow(this);
    private final EmojiFontRow emojiFont = new EmojiFontRow(this);
    private final CallRecordingRow callRecording = new CallRecordingRow(this);
    final CallRecordingsSheet recordingsSheet = new CallRecordingsSheet(this);
    private final ReadReceiptChatsRow readReceiptChats = new ReadReceiptChatsRow(this);
    private final SpecialContactsRow specialContacts = new SpecialContactsRow(this);
    final ScheduledMessagesRow scheduledMessages = new ScheduledMessagesRow(this);
    final ChatFoldersRow chatFolders = new ChatFoldersRow(this);
    final ChatTagsRow chatTags = new ChatTagsRow(this);
    private final QuietModeRow quietMode = new QuietModeRow(this);
    private final SharedPreferences.OnSharedPreferenceChangeListener preferenceListener = (preferences, key) -> {
        if (key == null || "paused".equals(key) || Settings.SUB_SWITCHES.containsKey(key) || Settings.installed.contains(key))
            backup.choicesChanged();
        refreshChoices();
        if (key == null || "check_updates".equals(key)) updates.syncUpdateChoice(true);
    };
    /** "home" for the main page, else the id of the category page on show. */
    private String page = "home";
    private final List<View> controlRows = new ArrayList<>();
    /** The rows under Hide chosen chats, or null while the controls page isn't built. */
    private LinearLayout hiddenChats;
    /** The switch for each chat that called lately under Quiet incoming calls, or null while the page isn't built. */
    private LinearLayout quietCallers;
    private final List<Switch> quietCallerSwitches = new ArrayList<>();
    private LinearLayout recordCallers;
    private final List<Switch> recordCallerSwitches = new ArrayList<>();
    /** The switch for each chat under Hide read receipts, or null while the page isn't built. */
    private LinearLayout seenChats;
    private final List<Switch> seenChatSwitches = new ArrayList<>();
    /** The switch for each chat that wrote lately under Auto reply, or null while the page isn't built (#332). */
    private LinearLayout autoReplyChats;
    private final List<Switch> autoReplyChatSwitches = new ArrayList<>();
    private final List<String[]> installedControls = new ArrayList<>();
    private final List<LinearLayout> groups = new ArrayList<>();
    /** The dots on switches added since settings were last opened (#149), or null when its store can't be read. */
    private NewRowDots dots;
    /**
     * HushGram's list switch: every page's settings on the main page under their labels, instead of a row for each
     * category. Kept in a store of its own, so it isn't a settings change and never reaches a backup.
     */
    static final String SECTIONS_STORE = "hushmessenger_sections", LIST_VIEW = "list";
    /** HushGram's descriptions switch, in the same store: true puts what each switch does back under its name. */
    static final String DESCRIPTIONS = "descriptions";
    /** HushGram's grid switch, in the same store: true shows the main page's categories as tiles instead of rows. */
    static final String GRID_VIEW = "grid";
    /** A category page to open on arrival, for a link or a check that has to reach a row inside it. */
    static final String OPEN_EXTRA = "app.hushmessenger.open";
    private boolean listView, descriptionsShown, gridView;
    /** A category page's switch rows with a "?": title, description line (or null), key, title words, description words. */
    private final Map<TextView, Object[]> described = new java.util.WeakHashMap<>();
    /** The help sheet a "?" opened, closed with settings. */
    private android.app.Dialog helpSheet;
    /** Each section's label row and body, by id. */
    private final Map<String, LinearLayout[]> sections = new java.util.LinkedHashMap<>();
    /** True while a search is typed: every page's matches show on one list. */
    private boolean searching;
    /** The Controls sections with a match for the search typed. */
    private final Set<String> matchedSections = new java.util.HashSet<>();
    /** What the system's Back does inside a category page or a search, on Android 13 and newer. */
    private android.window.OnBackInvokedCallback backCallback;
    private TextView searchStatus, enabledCount, setupNote;
    private Button safeModeAction, clearQuery;
    private Button drawerSearchLink, batteryUse;
    private LinearLayout emptyState;
    /** Shown on every page while a change waits for Messenger to restart. */
    private LinearLayout restartRow;
    /** The list switch's row, and the card it sits on: at the bottom of the main page, or under Search in the long list. */
    private LinearLayout viewToggle, viewCard, descriptionsToggle, gridToggle;
    /** Shown above the page for a few seconds after Clear log, which acts at once with no dialog. */
    private Button undoButton;
    /** What Undo does and when its time runs out. Main thread only, null when nothing can be taken back. */
    private Runnable undoAction, undoExpiry;
    /** Whether the header last laid out with Undo showing, so the page only makes up for Undo coming or going. */
    private boolean undoLaidOut;
    /** Between onStart and onStop. A Clear that finishes while settings are out of sight is final at once. */
    boolean started;
    /** Between onResume and onPause. */
    private boolean resumed;
    /** Whether settings are built. False while Lock these settings asks (#356), when the screen holds only its question. */
    private boolean built;
    /** What a remade screen was given, kept for building once the lock opens. */
    private Bundle lockedState;
    /** Results from other screens that came in while the lock asked, handed over once settings are built. */
    private final List<Runnable> afterUnlock = new ArrayList<>();
    static final int UNDO_MILLIS = 10_000;
    /** The room over a category's first card past the page's own 12 dp, so the tabs' hairline sits 16 dp above it. */
    static final int HERO_ROOM_DP = 4;
    static final int SAVE_CHOICES = 7101, READ_CHOICES = 7102, PICK_FONT = 7103, PICK_AUTO_REPLY_PICTURE = 7104, SAVE_MESSAGE_LOG = 7105,
        PICK_HOME_HEADER = 7106, PICK_TAB_ICON = 7107, PICK_RECORDING_FOLDER = 7108, SAVE_THEME = 7109, READ_THEME = 7110,
        PICK_HOME_HEADER_FONT = 7111, PICK_CHAT_SOUND = 7112, PICK_EMOJI_FONT = 7113, SAVE_MESSAGE_LOG_MEDIA = 7114,
        PICK_CHATS_BACKGROUND = 7115;
    /**
     * The switch for each way back in (#22, HushFacebook#146), and the help and reason each was built with. Turning one
     * way off can change what the others say or whether they can turn off, so they're rebuilt when that changes.
     */
    private final Map<String, LinearLayout> wayControls = new java.util.LinkedHashMap<>();
    private final Map<String, String> wayBuilt = new java.util.HashMap<>();
    /** The App group's line on how to get back here, which names the Menu row only while it shows. */
    private TextView accessHelp;
    private String accessHelpId;
    private boolean accessHelpMenuRow;
    // Process-wide so a page recreated by the theme switch can still replace the last toast.
    static Toast toast;
    static final String SUPPORT_PAGE = "https://ko-fi.com/X8K126YVER";
    /** The switches that take a way into these settings away, each with a reason when it can't turn on. */
    static final Set<String> WAYS_IN = Set.of("hide_menu_row", Settings.HIDE_ICON_SHORTCUTS, Settings.HIDE_LOGO_PRESS);
    /** Switches whose effect hasn't been confirmed on a phone. Each shows the Experimental badge. */
    static final Set<String> EXPERIMENTAL = Set.of("pinned_chats", "hidden_chats", ScheduledMessages.KEY, "nearby_scans", "phone_id_sync", "mark_read_button", "story_hold", "chat_preview", "chat_preview_size", PreviewTaps.KEY, "chat_menu_items", "quiet_calls", QuietMode.KEY, "save_voice", "gallery_to_chat", PastePhoto.KEY, InstantGallery.KEY, InstantGalleryButton.KEY, "call_recording", "inbox_search_bar", "inbox_typing", "media_caption", "landscape", "restricted_notify", "tab_bar_scroll_away", TabSwipe.KEY, StoryEye.KEY, SpecialContacts.KEY, CallCaptions.KEY, TabIcons.KEY, LinkPlayer.KEY, "profile_menu_items", "chat_bar_plus", "recovery_code_row", "longer_notes", "refresh_rate", "thin_story_rings", SearchSections.SUGGESTED, SearchSections.REELS, SearchSections.STRANGERS, SearchSections.AI_CHATS, StoryTray.KEY, StoryTray.OTHERS_KEY, MaterialYouTheme.BLACK_SURFACES_KEY, StoryRowSize.KEY, PinnedBar.KEY, OpenChatSound.KEY, OwnChatSounds.KEY, Settings.SHOW_INSTANTS_TAB, Settings.SHOW_SEARCH_TAB, "mark_read_locally", MarkAllRead.KEY, StrangerSend.KEY, "remove_contact", Settings.SHOW_MENU_TAB, FriendButton.KEY, SelectAllChats.KEY, UnsendMore.KEY, "hide_call_games", "quiet_chat_head_notice", ChatTranslate.KEY, ChatLock.KEY, ChatFolders.KEY, NotificationChatList.KEY, "hide_call_invite", "voice_autoplay", "voice_keep_playing", ChatGroups.KEY, RequestNotify.KEY, "quick_reaction", PluginGate.QR_CODE, PluginGate.GET_STARTED_TIP, StoryReactions.KEY, BubbleCorners.ROUND, BubbleCorners.SQUARE, ChatsBackground.KEY, ExactTime.KEY, ChatTags.KEY, "strip_photo_details", ThemeHistory.KEY, ForwardSeveral.KEY, StatusBar.KEY, EnterSends.KEY, MessageEffect.KEY, ComposerBox.KEYBOARD, ComposerBox.CURSOR, "keep_old_icons", CallRecordings.VIDEO, CallRecordings.LISTS, FolderChips.KEY, FacebookLinksApp.KEY, MessageLogSent.KEY);
    static final String[][] CONTROLS = {
        {"people", "Hide People You May Know", "Hides suggested people in chats, search and stories, and on the People and Notifications tabs. Good if you only want people you know.", "inbox"},
        {"friend_requests", "Hide friend request cards", "Hides friend request cards in your chat list. It doesn't accept or decline anyone.", "inbox"},
        {"community_inbox", "Hide joined community chats", "Hides joined community chats from your main chat list. Search and community folders still show them. The list updates the next time it refreshes.", "inbox"},
        {"growth", "Hide growth prompts", "Hides prompts to add more people, tip sheets in notes like Make my notes public, and the Share your own story card.", "inbox"},
        {"inbox_promotions", "Hide inbox promotions", "Hides promotion banners in your chat list.", "inbox"},
        {"qr_code", "Hide QR code", "Takes the QR code button out of your chat list's top bar and search bar, and the QR code out of the side menu and your profile. Restart Messenger to see it go.", "inbox"},
        {"get_started_tip", "Hide the Get started tip", "Takes the Get started title and the Tap to send a message line off an empty chat list. Restart Messenger to see it go.", "inbox"},
        {"subtabs", "Hide inbox tabs", "Hides the All, Unread and Groups tabs above your chats.", "inbox"},
        {"inbox_typing", "Typing in your chat list", "Writes typing over a chat's last message in your list while the other person types, instead of only showing it once you're in the chat. Messenger carries this already and Meta's server keeps it off. Restart Messenger to see it start.", "inbox"},
        {"exact_time", "Exact times in your chat list", "Shows the time each chat's last message came in your chat list, like 3:42 PM, instead of how long ago it was. Chats from the last week add the day, and older ones the date.", "inbox"},
        {"chat_tags", "Chat tags", "Adds Tags to the menu you get when you press and hold a chat, so you can label chats your own way, like Work or Family, each tag in a color. A chat's tags show as small colored labels in front of its last message in your chat list. Tags stay on this phone. Make, rename, recolor and delete tags below.", "inbox"},
        {"mark_all_read", "Mark all as read", "Press and hold Chats in the bar at the bottom for a menu. Mark all as read marks every unread chat in your list read, the same way Mark as read on one chat does, so senders see Seen unless Mark as read stays on this phone is on. Clear the unread number takes a stuck number off Chats and the app icon, and new messages count from there. Restart Messenger after turning it on.", "inbox"},
        {"confirm_strangers", "Ask before messaging people you don't know", "Holds the first Send in a chat with someone you aren't friends with and asks you to tap Send again. A second tap within 5 seconds sends it as a message request. Groups, pages and chats where they've written to you send right away.", "inbox"},
        {"stories", "Hide stories and notes", "Hides the row of stories and notes above your chats, and the story rings around profile pictures.", "stories_notes"},
        {"story_create_tile", "Hide Create story", "Takes the Create story tile off the start of the row of stories and notes above your chats. Your own story and note sit on that tile, so they go with it.", "stories_notes"},
        {"story_others", "Only your own story and note", "Keeps your own tile, with your story and your note, in the row of stories and notes above your chats, and takes everyone else's out of it.", "stories_notes"},
        {"longer_notes", "Write longer notes", "Lets the note box take up to 600 characters instead of 60. Facebook decides whether a long note goes through.", "stories_notes"},
        {"inbox_search_bar", "Keep the search bar", "Brings back the search bar at the top of your chat list when Messenger has swapped it for a search icon. Restart Messenger to see the change. Nothing changes if you never got the icon.", "search"},
        {"tab_search_show", "Show Search tab", "Puts Search in the bar at the bottom, where Messenger has it on some accounts, and takes the search bar or search icon off the top of your chat list. Turn on Keep the search bar too to keep both. Restart Messenger to see the change.", "search"},
        {"search_suggested", "Hide Suggested in search", "Hides the suggested people at the top of search before you type anything. People still come up when you search for them.", "search"},
        {"search_reels", "Hide recent reels in search", "Hides the reels you watched lately from search before you type anything.", "search"},
        {"search_strangers", "Hide people you don't know in search", "Hides the people you aren't friends with when you type in search, so you don't message a stranger by mistake. Your friends and groups still come up.", "search"},
        {"mark_read_action", "Hide Mark as read", "Hides Mark as read in the menu you get when you press and hold a chat in your chat list, so you can't mark a chat read by accident. Mark as unread stays.", "chat_menu"},
        {"pinned_chats", "Pin more chats", "Lets you pin chats past Messenger's limit and puts Pin back on chats that don't offer it. Pins past the limit stay on this phone, so they won't show on your other devices.", "chat_menu"},
        {"hidden_chats", "Hide chosen chats", "Adds Hide from chat list to the menu you get when you press and hold a chat. A hidden chat stays off your chat list when new messages come in, and search still finds it. Hiding stays on this phone, and you can unhide chats in HushMessenger settings. It doesn't stop notifications, so mute the chat in Messenger for that.", "chat_menu"},
        {"chat_folders", "Chat folders", "Adds Add to folder to the menu you get when you press and hold a chat, so you can sort chats into folders of your own, like Family or Work. Press and hold the Messenger logo at the top of the chat list to show one folder, and its name takes the logo's place until you pick All chats. Folders stay on this phone, and search and notifications still reach every chat. Make, rename and delete folders below.", "chat_menu"},
        {"special_contacts", "Special contacts", "Adds Track this person to the menu you get when you press and hold a chat with one person. HushMessenger then keeps a history of when they come online, go offline, type to you and change their name, from what Messenger already shows you. The history stays on this phone, and you can read it in HushMessenger settings.", "chat_menu"},
        {"scheduled_messages", "Scheduled messages", "Adds Schedule a message to the menu you get when you press and hold a chat. Write the message and pick a day and time, and HushMessenger sends it from this phone then, through Messenger's own notification reply, so encrypted chats work too. The phone has to be on, and you can see or cancel what's waiting in HushMessenger settings.", "chat_menu"},
        {"chat_export", "Export chat", "Adds Export chat to the menu you get when you press and hold a chat. It saves the messages with words that Messenger already keeps on this phone for that chat into a text file in Download/Messenger. Nothing is downloaded or scrolled for it, so older messages your phone never kept aren't in the file. Android 10 or newer.", "chat_menu"},
        {"chat_lock", "Lock chosen chats", "Adds Lock this chat to the menu you get when you press and hold a chat. A locked chat stays blank until your fingerprint, face or screen lock opens it, and locks again when you leave Messenger. Its notifications say New message, without the words or who sent them. Needs Android 11 or newer and a screen lock. Pause all changes turns this off too, so lock HushMessenger's settings as well.", "chat_menu"},
        {"chat_menu_items", "Hide chat menu items", "Hides the items you pick from the menu you get when you press and hold a chat in your chat list. Press and hold any chat once, and that menu's items show up under this switch for you to pick.", "chat_menu"},
        {"profile_menu_items", "Hide profile menu items", "Hides the items you pick from the menu you get when you tap someone's picture beside their message in a chat. Tap one picture once, and that menu's items show up under this switch for you to pick.", "chat_menu"},
        {"remove_contact", "Show Remove contact", "Adds Remove contact back to the menu you get when you press and hold a chat with one person, or someone in search or the row of people above your chats, for people you aren't friends with. It takes them out of your Messenger contacts without blocking them.", "chat_menu"},
        {"hide_customize", "Hide Customize", "Takes the Customize button off the details page you get by tapping a chat's name, in group chats and in chats with one person.", "chat_menu"},
        {"select_all_chats", "Select all chats", "Adds a Select all button next to Delete, Archive and Hide when you pick chats with Select chats. It picks every chat your list has loaded, and once they're all picked it reads Unselect all.", "chat_menu"},
        {"unsend_more", "Unsend several messages", "Adds a Pick more button to the Unsend dialog you get by holding a message you sent. It lists your messages the chat has loaded, with Select all, and unsends the ones you pick one after another, the same way Unsend does for one. Where holding a message offers Delete instead, Delete messages gets a Select all button too. Scroll up in the chat first to reach older ones.", "chat_menu"},
        {"forward_several", "Forward several messages", "Hold a message and tap Forward to get a list of the messages the chat has loaded, with the one you held already ticked. Pick more and Messenger's forward screen opens once for each, one after another, so you choose who gets it and tap Send each time. Scroll up in the chat first to reach older ones.", "chat_menu"},
        {"chat_preview", "Preview chats on long press", "Press and hold a chat to peek at it in Messenger's own preview, with the chat's menu under it, without opening the chat.", "chat_previews"},
        {"chat_preview_size", "Bigger chat preview", "Gives the chat more room in the preview you get when you press and hold a chat, and lets you scroll back through it there. The menu under it keeps a set height and scrolls when it has more items.", "chat_previews"},
        {"chat_preview_taps", "Keep taps in the chat preview", "A tap on the chat in the preview you get when you press and hold a chat no longer opens it. Your taps go to the chat itself, so its arrow down to the newest message works, and Open chat at the top of the menu under it opens the chat.", "chat_previews"},
        {"facebook", "Hide Facebook shortcuts", "Hides Facebook buttons, profile and sharing shortcuts, and the Also from Meta and Subscriptions sections in the Menu tab. Handy if you only use Messenger.", "navigation"},
        {"meta_ai", "Hide Meta AI", "Hides the Meta AI floating button, toolbar button, tab and menu entries, AI in search and in @ suggestions, and the offer to summarize a chat's unread messages. Restart Messenger to see the tab go.", "navigation"},
        {"ai_chat_block", "Block Meta AI chats", "Stops chats with Meta AI and other AI bots from opening, from search, a link or your chat list. A group with an AI in it still opens.", "navigation"},
        {"moments", "Hide Chat Moments", "Hides Chat Moments in the menu.", "navigation"},
        {"reels_badge", "Hide Reels badge", "Hides the Reels notification badge.", "navigation"},
        {"chat_animation", "Slide chats in and out", "Slides a chat in from the side when you open it and out when you go back. Chat heads and bubbles aren't affected.", "navigation"},
        {"story_hold", "Hold stories at the end", "Keeps a story on screen when it ends instead of moving on to the next one, so you go on with a tap or a swipe. Photos and videos both wait, and the last story stays open until you close it.", "navigation"},
        {"story_reaction_pick", "React to stories with any emoji", "Adds a + at the end of the emoji row under a story. Tap it, type or paste any emoji, and it goes out as your reaction. The last few you picked stay in the row.", "navigation"},
        {"tab_swipe", "Swipe between tabs", "Swipe sideways on your chats to move to the next tab in the bar at the bottom, instead of reaching down for its button. Hidden tabs are skipped, and a list that scrolls sideways keeps the swipe. Restart Messenger after you turn it on.", "navigation"},
        {"tab_people", "Hide People tab", "Hides the People tab in the bar at the bottom. Restart Messenger to see the tab go.", "tab_bar"},
        {"tab_people_show", "Show People tab", "Puts the People tab back in the bar at the bottom, right after Chats, on accounts where Messenger took it away. Hide People tab wins if both are on. Restart Messenger to see the tab.", "tab_bar"},
        {"tab_settings_show", "Show settings tab", "Puts Messenger's own settings tab at the end of the bar at the bottom, with your picture on it, so your account settings are one tap away. Restart Messenger to see the tab.", "tab_bar"},
        {"tab_instants_show", "Show Instants tab", "Puts Instants in the middle of the bar at the bottom, where Messenger has it on some accounts. Turn on Hide the Instants button too to take the + out of Chats. Restart Messenger to see the tab.", "tab_bar"},
        {"instants_button", "Hide the Instants button", "Hides the + button that slides in at the right edge of your chat list and the one under your chat heads. Both open Instants.", "tab_bar"},
        {"tab_menu_show", "Show Menu tab", "Puts Messenger's own Menu tab in the bar at the bottom on accounts that get the side menu instead. Restart Messenger to see the tab.", "tab_bar"},
        {"tab_badges", "Hide tab badges", "Hides the red dots and counts on the tabs at the bottom and on the Facebook button at the top. Turn on Keep for any you still want. Restart Messenger to see the change.", "tab_bar"},
        {"hide_tab_labels", "Hide tab labels", "Takes the words off the tabs at the bottom and leaves the icons on their own. Screen readers still name every tab. Restart Messenger to see the change.", "tab_bar"},
        {"tab_icons", "Your own tab icons", "Swaps the icons in the bar at the bottom for plain outlined ones, and lets you put your own picture on any tab. Restart Messenger to see the change.", "tab_bar"},
        {"tab_notifications", "Hide Notifications tab", "Hides the Notifications tab in the bar at the bottom. Restart Messenger to see the tab go.", "tab_bar"},
        {"tab_stories", "Hide Stories tab", "Hides the Stories tab in the bar at the bottom. Restart Messenger to see the tab go.", "tab_bar"},
        {"tab_instants", "Hide Instants tab", "Hides the Instants tab some accounts get in the middle of the bar at the bottom, the pencil that opens the Instants camera. Restart Messenger to see the tab go.", "tab_bar"},
        {"tab_bar_scroll_away", "Hide the tab bar while scrolling", "Slides the tab bar at the bottom out of the way as you scroll down your chats and brings it back when you scroll up. Restart Messenger to see the change.", "tab_bar"},
        {"floating_tab_bar", "Floating tab bar", "Switches the tab bar at the bottom to the floating style Messenger is trying out, which sits over your chats instead of below them. Messenger may keep its usual bar on some screens. Restart Messenger to see the change.", "tab_bar"},
        {"see_through_tab_bar", "See-through tab bar", "Lets your chats show through the floating tab bar at the bottom, as much as you pick below. The tab you're on and the icons stay as they are. Needs Floating tab bar, or Messenger's own floating bar. Restart Messenger to see the change.", "tab_bar"},
        {"ai_stickers", "Hide AI sticker tools", "Hides the Generate and Generate AI sticker buttons, the AI sticker tab and AI sticker suggestions. Custom and music stickers in the Generate menu go with it.", "stickers"},
        {"avatar_stickers", "Hide avatar stickers", "Hides the avatar tab in the sticker keyboard.", "stickers"},
        {"emoji_drawer", "Restore old emoji drawer", "Brings back the earlier emoji keyboard layout by turning off Meta's redesign. Restart Messenger to see the change. Nothing changes if you never got the redesign.", "stickers"},
        {"emoji_search", "Keep emoji search on emoji", "Typing while the emoji keyboard is open no longer jumps to sticker search. The keyboard stays on emoji.", "stickers"},
        {"message_effect", "Send every message with an effect", "Text messages you type in a chat go out with the effect you pick below, like Love or Fire, as if you'd picked it from Messenger's own effect row. A message you give an effect yourself keeps yours, and photos, stickers and likes go as they are.", "stickers"},
        {"chat_promotions", "Hide chat promotions", "Hides promotion banners inside conversations.", "conversations"},
        {"event_prompts", "Hide event prompts", "Hides event promotion prompts inside chats.", "conversations"},
        {"hide_add_friend", "Hide Add friend", "Takes the Add friend button out of the top bar of a chat with someone you aren't friends with. You can still add them from the chat's details page.", "conversations"},
        {"typing", "Hide typing indicator", "Stops Messenger from showing others when you're typing, even in end-to-end encrypted chats.", "conversations"},
        {"disappearing_swipe", "Ignore the swipe up for disappearing messages", "Swiping up at the bottom of a chat no longer turns on disappearing messages. Scrolling works as usual, and you can still set them in the chat's settings.", "conversations"},
        {"message_actions", "Customize message actions", "Choose the order of the actions you get when you press and hold a message, and hide the ones you don't use, separately for messages you sent and messages you got. The first ones show in the row under the message and the rest under More. Press and hold a message once and its actions show up below.", "conversations"},
        {"auto_reply", "Auto reply", "Answers a message with a reply you write below when it has words you pick, or any message if you leave the words empty. Replies go out through Messenger's own notification reply, encrypted chats too, once every five minutes per chat unless you pick another wait below. One-to-one chats only unless you allow groups. A chat with disappearing messages on gets no notification reply from Messenger, so it isn't answered.", "conversations"},
        {"text_style", "Bold and italic text", "Select words you typed and pick Bold or Italic in the menu that pops up (it can be behind the three dots). Pick it again to undo. Bold changes the letters A to Z (accents are fine) and digits. Italic changes only the letters, and other alphabets stay as they are. They're special Unicode letters, so they show on any phone, but screen readers may read them oddly.", "conversations"},
        {"local_chat_search", "Search saved messages", "Adds a button to a chat's search results that searches the messages saved on this phone. It helps with old chats Messenger's own search finds nothing in. It works in chats that aren't end-to-end encrypted, and it can only find what the phone has loaded, so scroll up in the chat first.", "conversations"},
        {"translate_messages", "Translate messages", "Shows messages written in another language in your phone's language, with the original words under them. Your phone does the translating itself, so nothing is sent anywhere, and a language it has no translation for stays as it is. A message on screen before its translation is ready changes the next time the chat draws it, like after you scroll away and back.", "conversations"},
        {"chat_jump", "Jump to the first message or a date", "Long press a chat's name at the top of the chat to jump to its first message or to a day you pick. An arrow at the bottom left of a chat goes to its first message, and a long press on the arrow asks for a day. Tapping one of the dates between the messages opens the same day picker on that day. Messenger loads a chat a page at a time, so it scrolls back with a count on screen until it gets there, and Cancel stops it. It can only go as far back as Messenger can load. When the chat has messages you hadn't read, the long press also offers the first of them.", "conversations"},
        {"keep_emoticons", "Keep typed emoticons as text", "Messenger draws :) :( :/ :D ;) :P and the like as emoji, in the message box and in your chats. With this on they stay the way you typed them on your phone. What you send was always the text, so the other person's app still draws it its own way.", "conversations"},
        {"pinned_bar", "Show pinned messages", "Shows a bar under the chat's name with its newest pinned message, in end-to-end encrypted chats. Tap it to jump to the message.", "conversations"},
        {"chat_bar_plus", "Chat bar buttons in the + menu", "Only + stays next to the message box. The camera, gallery and mic buttons become rows in the menu + opens, and they work the same from there. Needs Android 10 or newer.", "conversations"},
        {"quick_reaction", "Hide the quick reaction button", "Takes the like, or the emoji your chat uses instead, off the end of the message box, so a slip of the thumb can't send it. Start typing and Send shows up there as usual.", "conversations"},
        {"ad_context_banner", "Hide ad banners in business chats", "In a chat you started from a business's ad, hides the banner that shows that ad.", "business_chats"},
        {"suggested_replies", "Hide business reply suggestions", "Hides suggested replies in conversations with businesses.", "business_chats"},
        {"business_suggestions", "Hide business typing suggestions", "Hides business suggestions that pop up as you type.", "business_chats"},
        {"quiet_mode", "Quiet mode", "A break from Messenger. Pick 15 minutes, an hour, two hours, eight hours or until you end it yourself, and nothing from Messenger makes a sound or vibrates for that long. Messages and calls still arrive and wait in the notification shade, so nothing goes missing while you're away from it. Every night, under it, does the same between two times you pick. Anyone on your Special contacts list still comes through, whether they message you or call.", "notifications"},
        {"notification_chat_list", "Open the chat list from notifications", "Tapping a message notification opens Messenger on your chat list instead of the chat, so the chat doesn't open and isn't marked Seen until you pick it from the list. Messenger starts over on the chat list, so a screen you left open in it closes. Reply and the notification's other buttons work as before.", "notifications"},
        {"chat_groups", "Group chat notifications", "Chats from different people go up as one Messenger notification that expands to show each chat, instead of a notification each. Every chat still rings the way it does now, and Reply works on each one.", "notifications"},
        {"restricted_notify", "Notify for restricted chats", "Chats with people you've restricted notify you like your other chats, unless they're end-to-end encrypted. A chat you've muted stays quiet. Restricted people still can't see when you're active or when you've read their messages.", "notifications"},
        {"request_notify", "Notify for message requests", "Messages from people you aren't friends with notify you like your other chats instead of waiting unseen in Message requests. Spam still doesn't notify, and end-to-end encrypted chats aren't covered. The chat stays in Message requests until you accept it.", "notifications"},
        {"open_chat_sound", "Sound in the open chat", "Plays Messenger's in-app message sound when a message comes into the chat you have open. Messenger already does that for likes and stickers. A silent phone or Messenger's own In-app sounds switch still keeps it quiet.", "notifications"},
        {"own_chat_sounds", "Your own chat sounds", "Plays sound files you pick instead of Messenger's sounds as you send a message, once it has gone through, for a new message while Messenger is open, and when someone sees your message or starts typing in the chat you have open. Choose them below, or turn any of them off. Any you leave alone stay Messenger's own, and Messenger still decides when each one plays. A new-message notification can ring with one of yours too, on a channel of its own in Android's notification settings.", "notifications"},
        {"car_messages", "Android Auto messages", "Lets Android Auto read your messages out loud and send the replies you speak, on its own messaging screen. Android Auto only shows apps from the Play Store. Unknown sources in its developer settings opens that up on a desktop head unit, and a real car can still leave Messenger out. Playing a message aloud marks the chat read and shows Seen, even with Hide read receipts on.", "notifications"},
        {"quiet_chat_head_notice", "Quiet the chat heads notice", "Keeps the Chat heads active notice off a paired watch and stops it alerting again each time another chat head opens. Android needs the notice on the phone while chat heads run, so it stays in the notification shade, silent and at the bottom.", "notifications"},
        {"quiet_calls", "Quiet incoming calls", "Calls still come in, but Messenger doesn't ring, vibrate or pop the call up over your screen. The call waits in the notification shade with Answer and Decline. A call you miss still shows in the chat. Only chosen chats keeps this to the chats you pick, and every other call rings. If the Facebook app is on your phone, it can still ring for the same call.", "calls"},
        {"call_recording", "Record calls", "Adds a Record button over Messenger during a call. The call goes into one sound file in Recordings/Messenger Calls on your phone (Music/Messenger Calls on Android 10 and 11). While it's on, calls use Android's regular audio path instead of Messenger's own, and Messenger needs a restart after you change it. Messenger doesn't tell the other people, and recording laws differ from place to place, so get everyone's OK first.", "calls"},
        {"call_captions", "Live captions on calls", "Shows what the other people say during a call as captions over Messenger. Your phone makes them itself, and it can translate them into your language and read them aloud. It needs Android 13 or newer with speech recognition on the phone. While it's on, calls use Android's regular audio path instead of Messenger's own, and Messenger needs a restart after you change it.", "calls"},
        {"hide_call_buttons", "Hide call buttons", "Takes the audio and video call buttons out of a chat's top bar, business chats and the New message screen, so you can't tap one by accident. Calls still ring, and you can still join one that's going.", "calls"},
        {"call_confirm", "Ask before a call", "Tapping an audio or video call button asks first, so a stray tap doesn't ring anyone. That covers a chat's top bar, the menu on someone's picture, business chats and the New message screen. Call starts it, Cancel doesn't. Calls coming in aren't affected.", "calls"},
        {"hide_call_games", "Hide games in calls", "Takes the games out of video calls, so nobody starts one by accident. They leave the call's menu and the list of things you can share in a call. Your next call picks up the change.", "calls"},
        {"hide_call_invite", "Hide Add people in calls", "Takes the Add people button off the top right of the call screen, so nobody gets pulled into a call by a stray tap. Everything else on the call screen stays where it was. Your next call picks up the change.", "calls"},
        {"original_photo", "Send photos at original quality", "With HD on, sends JPEG photos at their full size, not a smaller copy. Location is still removed. Photos over 20 MB are still made smaller.", "photos_videos"},
        {"strip_photo_details", "Remove photo details", "Takes where and when a photo was taken, and the camera it came from, out of the photos you send. The photo still shows the right way up. Small photos that Messenger would send untouched get re-saved first, like bigger ones already are.", "photos_videos"},
        {"original_video", "Send videos without re-encoding", "Sends a video as the original file when Messenger allows it, instead of a recompressed copy. Videos over 25 MB and edited videos are still compressed.", "photos_videos"},
        {"xhe_audio", "Fix videos that won't send", "Some videos fail with \"Unable to send\", even in stock Messenger, because of a newer sound format (xHE-AAC) or a tag Samsung's screen recorder adds. This fixes the sound or drops the tag before the video goes out, whether you share it into Messenger or pick it in a chat. The picture isn't touched.", "photos_videos"},
        {"media_caption", "Put your words above the photo", "Type something, attach a photo or video, and your words go out first, as their own message above it, instead of underneath it. Mentions come along. With nothing typed, the photo goes out on its own, the way it always did.", "photos_videos"},
        {"recent_media", "Hide the recent photo card", "Opening a chat right after you take a screenshot, photo or video no longer shows a card above the message box offering to send it. You can still pick it from the gallery.", "photos_videos"},
        {"share_story", "Hide Your story when sharing", "When you share a photo, video or link into Messenger from another app, your phone's share menu no longer offers Messenger's Your story, so it goes straight to Chats. The Send to list drops Your story too, so a tap on Add can't post it by mistake. Your chats and groups are still there.", "photos_videos"},
        {"system_camera", "Use the phone's camera app", "The camera button in a chat opens your phone's camera app. The photo opens in Messenger's editor, ready to send. Turn on Ask photo or video to record videos too.", "photos_videos"},
        {"external_gallery", "Open your gallery app", "The gallery button in a chat opens your phone's own gallery app. One photo or video opens in Messenger's editor for that chat, ready to send. Pick several and Messenger's Send to sheet opens with all of them and that chat at the top.", "photos_videos"},
        {"gallery_to_chat", "Put gallery picks in the chat", "With Open your gallery app on, what you pick goes into the chat's message box like Messenger's own gallery, instead of the editor or the Send to sheet. Nothing sends until you tap Send. A chat that was already open needs opening again.", "photos_videos"},
        {"paste_photo", "Paste a photo into the chat", "A photo you paste into a chat goes into the chat's message box like a pick from your gallery, instead of going out on its own. Nothing sends until you tap Send, so you can add a caption or change your mind. Pasted text and the keyboard's GIFs work as they did. A chat that was already open needs opening again.", "photos_videos"},
        {"instant_gallery", "Send Instants from your gallery", "Tapping the shutter in Instants opens your phone's gallery app instead of taking a photo. The photo you pick goes out as the Instant, cut to the camera's shape. Back out of the gallery and nothing is sent.", "photos_videos"},
        {"view_once_anywhere", "Offer View once in every chat", "Messenger's gallery shows the View once toggle in some chats only, so a group never gets it. This offers it everywhere the gallery opens. Whether the other side's Messenger treats it as View once is still up to Meta.", "photos_videos"},
        {"save_stories", "Save any story", "Adds Save to the More options menu on other people's stories, so you can keep the photo or video on your phone.", "photos_videos"},
        {"save_voice", "Save voice messages you play", "Each voice message you play is also saved to Recordings/Messenger on your phone (Music/Messenger on Android 10 and 11), where a file manager or another player can open it. Playing it again doesn't save another copy.", "voice_messages"},
        {"save_voice_menu", "Save button for voice messages", "Hold a voice message and tap More: Save voice message is the top row there, for saving just that one. It goes in the same folder as Save voice messages you play, and that switch can stay off.", "voice_messages"},
        {"voice_autoplay", "Play the next voice message", "When a voice message you play reaches its end, the next voice message further down the chat starts by itself, so a run of them plays through. It stops after the last one, and pausing works as usual.", "voice_messages"},
        {"voice_keep_playing", "Keep voice messages playing", "A voice message you're playing keeps going when you leave the chat or Messenger, with Pause and Stop in a notification. It still stops at its end, when you pause it, or when another app starts playing sound.", "voice_messages"},
        {"copy_transcript", "Copy voice message transcripts", "Hold a voice message and tap More: when Messenger is showing that message's transcript, Copy transcript is there and puts its words on your clipboard, so you can paste them anywhere.", "voice_messages"},
        {"external_browser", "Open web links externally", "Opens web links (http and https) in your default browser. Other link types work as before.", "links_bubbles"},
        {"link_player", "Play video links in the chat", "A shared YouTube, TikTok, Instagram or Facebook video plays in a window over the chat instead of sending you to the app or the browser. The video comes from the site's own player, and the window keeps no cookies. Shortened links (youtu.be aside), Facebook stories and anything that isn't a video page open the way they always did.", "links_bubbles"},
        {"facebook_links_app", "Open Facebook links in the Facebook app", "Opens Facebook links (facebook.com, fb.com and fb.watch) in the Facebook app instead of Messenger's own browser. A patched Messenger can't tell that Facebook is signed in to your account, so without this it opens every Facebook link in its browser. Without the Facebook app, links open the way they always did.", "links_bubbles"},
        {"bubbles", "Allow chat bubbles", "Choose Stock, Chat heads or Android bubbles below. Android bubbles need Android 11 or newer, a supported account and notification permission. Restart Messenger after changing.", "links_bubbles"},
        {"analytics_uploads", "Stop analytics uploads", "Stops Messenger's background services from uploading usage statistics. It still records them on your phone, keeping the newest 16 MB, and those can upload after you turn this off.", "tracking"},
        {"attribution_uploads", "Stop ad attribution uploads", "Stops the job that reads your phone's advertising ID and sends it to Meta with your ad tracking setting. The ID itself doesn't change.", "tracking"},
        {"ad_events", "Stop inbox and ad link logging", "Stops two reports Messenger logs. One says which part of your chat list was on screen, which Messenger files under inbox ads. The other says which ad brought you in when a link from an ad opens a chat.", "tracking"},
        {"dwell_tracking", "Stop attention time logging", "Stops the report Messenger files when you leave a screen, which says how long you looked at each thing on it, in what order, and how often you came back.", "tracking"},
        {"mqtt_telemetry", "Stop live connection logging", "Drops the health reports and push logging Messenger sends over its live connection (MQTT). Messenger sends most of its traffic another way, so there's often little for it to drop. Messages, calls and active status keep working.", "tracking"},
        {"nearby_scans", "Stop nearby scans", "Stops Messenger from reading the list of Wi-Fi networks around you, and hides the name and hardware address of the one you're connected to, the way Android does when Messenger can't see your location. Also stops the timer it can run while it's open to check your location and scan for Wi-Fi networks and Bluetooth devices.", "tracking"},
        {"phone_id_sync", "Stop app list and device ID sharing", "Stops Messenger from going through the apps on your phone to find other Meta apps, and from asking them for the device ID Meta uses to link the apps on one phone. Messenger keeps the ID it already has.", "tracking"},
        {"message_log", "Keep a message log", "Saves each message when its notification arrives, so you can read it after it's unsent, and marks the ones that were. Works in encrypted chats. Stays on your phone. In a chat with disappearing messages on, Messenger leaves the words out of its notification, so those messages aren't logged.", "privacy"},
        {"allow_screenshot", "Allow screenshots", "Lets you screenshot protected chat media, such as view-once photos and Quicksnap, and stops screenshot notices. A switch under it puts a Save button on the view-once viewer. It doesn't add replay.", "privacy"},
        {"secure_chat", "Block screenshots in chats", "Stops a screenshot or a screen recording of a chat you have open on this phone, and leaves the chat out of the app switcher's preview. Android refuses the screenshot itself, so it covers every chat and not only the disappearing ones. A chat that was already open needs opening again. The person you're chatting with still has their own phone to screenshot on.", "privacy"},
        {"appear_offline", "Appear offline", "Stops Messenger from telling people you're active, while you keep seeing who else is. Messenger's own Active status setting stays on, so the green dots in your chat list and the People tab work as they always did, and only what Messenger reports about you changes. It takes effect the next time Messenger goes to the background or comes back, so restarting it makes the change land right away.", "privacy"},
        {"hide_read_receipts", "Hide read receipts", "Opening a chat no longer tells people you read their message, and the chat stays unread here. Marking it read yourself, replying or reacting to a message marks it read and shows Seen, like Messenger does. Group chats aren't tested. Messenger's own Read receipts setting under Privacy & safety marks chats read without Seen.", "privacy"},
        {"mark_read_button", "Mark as read button", "Puts Messenger's Mark as read icon in a chat's top bar while Hide read receipts is on. Opening the chat still sends nothing. Tap the icon when you want the sender to see Seen, and the chat turns read here too. When the bar is full it takes the place of the chat details button (tapping the chat's name opens the same page), or of another button that isn't for calls when a chat doesn't have one, so the call buttons stay put.", "privacy"},
        {"read_chats_locally", "Mark chats read on this phone", "Clears the unread look of a chat you've opened while Hide read receipts is on, so the chat list stops showing it bold with a count. Nothing goes to Messenger, so the other person still isn't told you read it. A new message in the chat brings the unread look back.", "privacy"},
        {"mark_read_locally", "Mark as read stays on this phone", "Messenger's Mark as read on a chat in your list tells the other person you read their message. With this on it clears the unread look on this phone only and nothing goes to Messenger. A new message in the chat brings the unread look back.", "privacy"},
        {"keep_unsent", "Keep unsent messages", "Keeps messages on screen after someone unsends them. In encrypted chats it keeps the words you already saw in the chat or a notification, and still has them after Messenger restarts. Group chats aren't tested. Your own unsends may be limited.", "privacy"},
        {"hidden_words", "Hide messages with your words", "Hides messages that have words you choose. Type them below, separated by commas. A message that arrives with one of them shows as [hidden] in the chat instead of its words, and no notification goes up for it. Nothing is sent back and nothing is deleted, so the message is still there for whoever sent it, and the messages you send go out as they always did. The chat list's last line still shows Messenger's own preview of the message.", "privacy"},
        {"anonymous_stories", "View stories anonymously", "Opens other people's stories and Instants without adding you to their viewer list. Messenger still marks them as seen on your side.", "privacy"},
        {"blocked_list_pictures", "Hide pictures on the Blocked list", "Hides people's profile pictures on the list of people you've blocked, under Privacy and safety. Their names and Unblock stay.", "privacy"},
        {"passkey_login", "Skip passkey sign-in", "Signing in no longer offers a passkey from this phone, so Facebook falls back to approving the login from another device you're signed in on, the way it does for an account with no passkey. A patched Messenger can't pass Facebook's passkey check, and that's what leaves some logins going round the browser check again and again. While it's on, Messenger can't use a passkey for its encrypted backups either, so leave it off unless a login is stuck. Long-press Messenger's home screen icon to reach these settings without signing in.", "privacy"},
        {"recovery_code_row", "Show the 40-character code option", "Adds Messenger's own Generate 40-character code row to Message storage when your account only shows More options. Everything else on that page stays the same.", "privacy"},
        {"material_you", "Material You theme", "Colors Messenger's dark mode with your wallpaper colors on Android 12 and newer, and a fixed blue on Android 11. Turn on dark mode in Messenger first. Light mode keeps its colors unless you turn on Light mode accent.", "theme"},
        {"avatar_shape", "Square profile pictures", "Shows people's profile pictures as squares instead of circles. Turn on Round the corners below for rounded squares. Restart Messenger to see the change.", "theme"},
        {"round_bubbles", "Round chat bubbles", "Gives every message bubble full round corners, so messages sent one after another don't get tighter corners where they meet. Restart Messenger to see it.", "theme"},
        {"square_bubbles", "Square chat bubbles", "Draws message bubbles with squarer corners, all at the size you pick below, like LINE or KakaoTalk. It wins over Round chat bubbles when both are on. Restart Messenger to see it.", "theme"},
        {"theme_history", "Recent themes first", "Remembers the themes each chat has had on this phone and puts that chat's recent ones first in Messenger's theme picker, so a theme you changed by accident is one tap away. A theme Messenger no longer offers stays gone.", "theme"},
        {"chats_background", "Your own Chats background", "Puts a picture you pick here behind your chat list, dimmed as much as you choose so names and messages stay easy to read. Other tabs keep Messenger's background. Restart Messenger to see the change.", "theme"},
        {"thin_story_rings", "Thin story rings", "Draws the colored ring around a profile picture with a story thinner, at the width you pick below, so it takes less room.", "theme"},
        {"story_row_size", "Smaller stories row", "Draws the row of stories and notes above your chats smaller, by the size you pick below, so more of it fits across the screen. A tap still opens the story or note under your finger.", "theme"},
        {"home_header", "Your own home header", "Puts words or a picture of your own at the top of the chat list in place of Messenger's wordmark. Type the words or choose the picture below. With neither, the wordmark stays. Center it and Color below work on the wordmark too. Restart Messenger to see a change.", "theme"},
        {"hide_new_message", "Hide the new message button", "Takes the new message button off the top of your chat list. You can still start a chat by searching for someone.", "theme"},
        {"menu_blur", "Blur behind menus", "Blurs the screen behind the menu you get when you press and hold a chat or a message, and behind Messenger's other pop-up menus and sheets, like on an iPhone. It needs Android 12 or newer.", "theme"},
        {"invisible_buttons", "Invisible buttons", "Makes buttons you pick below invisible or partly see-through while they keep their place, their size and what they do, so a tap still lands on them. Works on the chat list, inside chats and in menus, HushMessenger's own buttons included. Every button Messenger has shown you is listed by the name a screen reader says for it, so use Messenger for a bit to fill the list.", "theme"},
        {"ios_bars", "Translucent chat bars", "The chat's top bar and message box go see-through, with the messages scrolling under them and showing through blurred, the way the bars on an iPhone do it. Needs Android 12 or newer.", "theme"},
        {"keep_old_icons", "Keep the old icons", "Keeps the icons you know in the tab bar, chats and menus when Meta tries its redrawn icons on your account. If Messenger never gave you the new icons, nothing changes. Restart Messenger after you change it.", "theme"},
        {"custom_font", "Use your own font", "Shows Messenger's text in your phone's font instead of Meta's, or in a .ttf or .otf font file you choose below, which you can also make larger or smaller and move up or down. Emoji don't change. Restart Messenger to see a change.", "fonts_screen"},
        {"use_system_emoji", "Use system emoji", "Shows emoji in your phone's own style instead of Messenger's built-in set.", "fonts_screen"},
        {"refresh_rate", "Screen refresh rate", "Asks your screen for the refresh rate you pick below every time a Messenger screen opens, like 60 Hz to save battery or the fastest your screen does for smoother scrolling. Your phone can still overrule it, for example in power saving mode or when its own motion smoothness setting caps the rate.", "fonts_screen"},
        {"landscape", "Allow landscape", "Lets Messenger turn sideways with your phone, for a wider keyboard and bigger photos and videos. It follows your phone's auto-rotate setting. Calls, the camera, payments and a few other screens stay upright. Restart Messenger after you change it.", "fonts_screen"},
        {"hide_status_bar", "Hide the status bar", "Hides Android's status bar, with the clock and battery, on Messenger's screens, chats, calls and these settings included. Swipe down from the top of the screen to see it for a moment. Android's navigation bar at the bottom stays as it is.", "fonts_screen"},
        {"enter_sends", "Send with Enter on a keyboard", "In a chat, the Enter key of a keyboard you plugged in or paired sends your message, and Shift+Enter starts a new line. The on-screen keyboard's Enter stays as it is.", "fonts_screen"},
        {"hide_keyboard_on_send", "Hide the keyboard after you send", "Closes the on-screen keyboard once you send a message from a chat's message box, so more of the chat shows. Tap the box to bring it back.", "fonts_screen"},
        {"thick_cursor", "Thicker cursor in the message box", "Draws the blinking cursor in a chat's message box thicker, in Messenger's blue or your Material You color when that's on, so it's easier to spot. Needs Android 10 or newer.", "fonts_screen"},
    };

    static final String DRAWER_ALIAS = "app.hushmessenger.extension.SettingsLauncher";

    /**
     * Shows or hides the app drawer entry, an alias of this screen that only a patched Messenger has.
     * The screen itself stays enabled for the long-press shortcut and the Menu tab row.
     */
    static void syncDrawerIcon(Context context) {
        applyDrawerIcon(context, Settings.drawerIconHidden());
    }

    static void applyDrawerIcon(Context context, boolean hidden) {
        PackageManager packages = context.getPackageManager();
        ComponentName alias = new ComponentName(context.getPackageName(), DRAWER_ALIAS);
        try {
            boolean disabled = packages.getComponentEnabledSetting(alias) == PackageManager.COMPONENT_ENABLED_STATE_DISABLED;
            if (hidden != disabled) {
                // Android closes a screen opened through the icon when the icon goes, so the hide can wait for it.
                if (hidden && DrawerIconWait.holdHide(context)) return;
                packages.setComponentEnabledSetting(alias, hidden ? PackageManager.COMPONENT_ENABLED_STATE_DISABLED
                    : PackageManager.COMPONENT_ENABLED_STATE_DEFAULT, PackageManager.DONT_KILL_APP);
            }
        } catch (IllegalArgumentException | SecurityException missing) {
            android.util.Log.w("HushMessenger", "Can't change the app drawer icon", missing);
        }
    }

    @Override @SuppressWarnings("deprecation") public void onCreate(Bundle state) {
        // Other apps can start the app drawer entry with any extras, so a launch that didn't name this screen keeps only
        // a page and a section. The sheets below open only for Messenger's own launches.
        if (!SettingsEntry.fromInside(getIntent())) setIntent(SettingsEntry.trimmed(getIntent()));
        // On a Root Mount install this screen can be the first thing in the process, before any hook. Then the start
        // below has just read Settings, so they aren't read a second time.
        boolean readBefore = Settings.preferences != null;
        HostScreens.start(this);
        if (readBefore || Settings.preferences == null) Settings.initialize(this);
        DrawerIconWait.opened(this);
        syncDrawerIcon(this);
        boolean light = SettingsTheme.light(this);
        lightTheme = light;
        setTheme(light ? android.R.style.Theme_Material_Light_NoActionBar : android.R.style.Theme_Material_NoActionBar);
        super.onCreate(state);
        text = new SettingsText(this);
        ui = new SettingsUi(this, light);
        dots = NewRowDots.create(this);
        setTitle(text.get(Settings.preview ? "preview_title" : "settings"));
        // Hosted in a stock Messenger screen, recents would otherwise label this task "Messenger".
        if (HostScreens.hosted(this)) setTaskDescription(new android.app.ActivityManager.TaskDescription(getTitle().toString()));
        getWindow().setNavigationBarColor(ui.background);
        getWindow().setStatusBarColor(ui.background);
        getWindow().getDecorView().setSystemUiVisibility(light ? View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR : 0);
        getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
        // #356: with Lock these settings on, every way in (the Menu tab row, the logo's long press, the shortcuts and the
        // drawer entry, a reopen after a restart) lands here, so this asks first and builds nothing behind it. The message
        // log, a chat's Schedule a message and the folder sheets only show their sheet, which isn't settings.
        if (SettingsLock.asks(this) && !onlyForTheLog() && !onlyForTheSchedule() && !onlyForFolders() && !onlyForRecordings()) {
            lockedState = state;
            setContentView(settingsLock.gate(this::unlocked));
            return;
        }
        build(state);
    }

    /** The page the intent asks for: back on the one a restart was asked from, or the category a link names. */
    private String openedFor() {
        String asked = getIntent().getStringExtra(OPEN_EXTRA);
        return asked != null ? asked : getIntent().getStringExtra(SettingsReopen.EXTRA);
    }

    /** The lock said yes: settings build now, where they were headed, and catch up on what they missed while it asked. */
    private void unlocked() {
        if (isFinishing() || isDestroyed() || built) return;
        build(lockedState);
        lockedState = null;
        if (started) Settings.preferences.registerOnSharedPreferenceChangeListener(preferenceListener);
        if (resumed) whileShown();
        List<Runnable> missed = new ArrayList<>(afterUnlock);
        afterUnlock.clear();
        for (Runnable result : missed) result.run();
    }

    @SuppressWarnings("deprecation")
    private void build(Bundle state) {
        built = true;
        if (state != null) {
            page = SettingsReopen.page(state.getString("page", "home"));
            restoreControlsScroll = state.getInt("controls_scroll");
            homeScroll = state.getInt("home_scroll");
        } else {
            page = SettingsReopen.page(openedFor());
            // Safe mode has every change paused, and its Resume button is on the Pause page, so settings open there.
            if ("home".equals(page) && CrashGuard.isSafeMode()) page = "pause";
        }
        listView = sectionStore().getBoolean(LIST_VIEW, false);
        // The list of open sections older versions kept here, which any launch could once add to.
        if (sectionStore().contains("open")) sectionStore().edit().remove("open").apply();
        descriptionsShown = sectionStore().getBoolean(DESCRIPTIONS, false);
        gridView = sectionStore().getBoolean(GRID_VIEW, false);
        // What Messenger read as it started, as near as settings can tell, so the restart row knows what changed since.
        RestartWaiting.baseline(Settings.preferences, readAtStart());
        LinearLayout root = new LinearLayout(this) {
            private int availableHeight = -1;
            private boolean revealSearch;

            @Override protected void onMeasure(int width, int height) {
                int nextHeight = View.MeasureSpec.getSize(height) - getPaddingTop() - getPaddingBottom();
                if (nextHeight != availableHeight) {
                    availableHeight = nextHeight;
                    revealSearch = search != null && search.hasFocus();
                }
                adaptToHeight(nextHeight);
                super.onMeasure(width, height);
            }

            @Override protected void onLayout(boolean changed, int left, int top, int right, int bottom) {
                super.onLayout(changed, left, top, right, bottom);
                if (!revealSearch) return;
                revealSearch = false;
                if (!search.hasFocus() || !search.isShown()) return;
                // From the search row down a whole page, so its filters and first matches show above the keyboard too.
                View row = (View) search.getParent();
                int viewport = controlsScroll.getHeight() - controlsScroll.getPaddingTop() - controlsScroll.getPaddingBottom();
                // The header above can leave a short list of matches too little page to lift the search to the top,
                // so the page grows while the search has focus, and then the reveal runs again.
                int room = row.getTop() + Math.max(row.getHeight(), viewport) + controlsContent.getPaddingBottom();
                if (controlsContent.getHeight() < room && controlsContent.getMinimumHeight() < room) {
                    revealSearch = true;
                    controlsContent.post(() -> controlsContent.setMinimumHeight(room));
                    return;
                }
                row.requestRectangleOnScreen(new Rect(0, 0, row.getWidth(), Math.max(row.getHeight(), viewport)), false);
            }
        };
        root.setOrientation(LinearLayout.VERTICAL);
        // Every view here gets its id from View.generateViewId, whose count starts over in a new process. Android hands
        // a page brought back after the process was stopped its views' saved state by id, so a text field's state could
        // land on a switch that took its old id and crash the page (#314). The page keeps what it needs in
        // onSaveInstanceState and the prefs, so the views save nothing of their own.
        root.setSaveFromParentEnabled(false);
        root.setLayoutDirection(text.layoutDirection());
        // Mirrored text starts with an override mark, so first-strong detection would align it left.
        if (text.layoutDirection() == View.LAYOUT_DIRECTION_RTL) root.setTextDirection(View.TEXT_DIRECTION_RTL);
        root.setBackgroundColor(ui.background);
        root.setFocusableInTouchMode(true);
        root.setOnApplyWindowInsetsListener((view, insets) -> {
            // Edge-to-edge windows can sit under a camera cutout, which the system window insets leave out.
            DisplayCutout cutout = insets.getDisplayCutout();
            int left = insets.getSystemWindowInsetLeft(), top = insets.getSystemWindowInsetTop();
            int right = insets.getSystemWindowInsetRight(), bottom = insets.getSystemWindowInsetBottom();
            if (cutout != null) {
                left = Math.max(left, cutout.getSafeInsetLeft());
                top = Math.max(top, cutout.getSafeInsetTop());
                right = Math.max(right, cutout.getSafeInsetRight());
                bottom = Math.max(bottom, cutout.getSafeInsetBottom());
            }
            view.setPadding(left, top, right, bottom);
            return insets.consumeSystemWindowInsets().consumeDisplayCutout();
        });
        setContentView(root);
        buildHeader(root);
        // HushGram's one page: the main page's groups of categories, and each category's own page in the same list.
        controlsPage = ui.column();
        controlsPage.setTag("controls_page");
        root.addView(controlsPage, new LinearLayout.LayoutParams(-1, 0, 1));
        controlsScroll = scrollPage(controlsPage);
        controlsContent = pageContent(controlsScroll);
        buildControls(controlsContent);
        // What a changed Messenger means for the account, until Got it, first on the page. Made once the switches are in,
        // so See them shows only for a build with a red ! switch.
        if (!RiskNotice.dismissed(Settings.preferences)) {
            riskNotice = RiskNotice.create(this, ui, text, anyMetaSees() ? this::seeMetaSees : null, this::dismissRiskNotice);
            LinearLayout.LayoutParams noticeSpace = new LinearLayout.LayoutParams(-1, -2);
            // The first group's label keeps its own 14 dp above.
            noticeSpace.bottomMargin = ui.dp(4);
            controlsContent.addView(riskNotice, 0, noticeSpace);
        }
        // No standing "restart to apply" line under the list: the green Tap to apply changes shows when a change waits on one.
        buildApp(controlsContent);
        buildHome(controlsContent);
        // A tab for each category, in the main page's order.
        List<String[]> chips = new ArrayList<>();
        for (String id : categoryRows.keySet()) chips.add(new String[] {id, text.get(titleId(id))});
        strip.fill(chips, this::showPage);
        // A page this build doesn't have (an older build's id, a category with nothing installed) opens the main page.
        if (!sections.containsKey(page)) page = "home";
        paintNewSections();
        searchOpen = state != null && state.getBoolean("search_open");
        search.setText(state == null ? "" : state.getString("query", ""));
        if (state != null) {
            int length = search.length();
            search.setSelection(Math.max(0, Math.min(length, state.getInt("selection_start", length))),
                Math.max(0, Math.min(length, state.getInt("selection_end", length))));
        }
        filterControls(search.getText().toString());
        showPage(page, false);
        updateSetup();
        if (state != null) {
            String focused = state.getString("focused_control");
            if (focused != null) root.post(() -> {
                View target = root.findViewWithTag(focused);
                if (target != null && target.isShown()) target.requestFocus();
            });
            Bundle draft = state.getBundle("auto_reply_draft");
            // The picker's answer arrives before the posted sheet is back, so the card it's for is known now.
            if (draft != null) autoReplies.restorePick(draft);
            messageLog.restoreState(state);
            backup.restoreState(state);
            if (draft != null) root.post(() -> autoReplies.showAutoReplies(draft));
            else if (state.getBoolean("message_log_open")) root.post(messageLog::showMessageLog);
            else if (state.getBundle(ScheduledMessagesRow.STATE) != null) root.post(() -> scheduledMessages.restoreState(state));
        }
        messageLog.adopt(getLastNonConfigurationInstance(), root);
        // The top bar's message log button opens straight into the log, and a chat menu's row into that chat's part of it.
        // Coming back from a rotation or a restart keeps whatever was showing.
        if (state == null && onlyForTheLog()) {
            String thread = getIntent().getStringExtra(MessageLogSheet.THREAD_EXTRA);
            root.post(() -> messageLog.showMessageLog(thread));
        }
        // #275: a chat menu's Schedule a message opens straight into its sheet, the same way.
        if (state == null && onlyForTheSchedule()) root.post(() -> scheduledMessages.show(getIntent().getStringExtra(ScheduledMessages.OPEN_EXTRA),
            getIntent().getStringExtra(ScheduledMessages.NAME_EXTRA), null, 0));
        // #425: a chat menu's Add to folder and the logo's long press open straight into their folder sheet too.
        if (state == null && onlyForFolders()) root.post(() -> {
            // #448: a chat menu's Tags... opens straight into that chat's tags the same way.
            if (getIntent().getStringExtra(ChatTags.CHAT_EXTRA) != null) chatTags.showSheet(getIntent());
            else chatFolders.showSheet(getIntent());
        });
        // #443: a call in the Calls list, a chat's menu or its details page open straight into that list of recordings.
        if (state == null && onlyForRecordings()) root.post(() -> recordingsSheet.show(getIntent()));
        // #248: opened for the log, settings never shows behind it, and closing the log closes this screen too.
        if (onlyForTheLog() || onlyForTheSchedule() || onlyForFolders() || onlyForRecordings()) root.setVisibility(View.INVISIBLE);
    }

    /** Whether this screen was opened by the clock, the Menu tab row or a chat menu's row, just to show the log. */
    boolean onlyForTheLog() {
        return getIntent().getBooleanExtra(MessageLogSheet.OPEN_EXTRA, false);
    }

    /** Whether a chat menu's Schedule a message opened this screen, just for its sheet. */
    boolean onlyForTheSchedule() {
        return getIntent().getStringExtra(ScheduledMessages.OPEN_EXTRA) != null;
    }

    /** Whether a chat menu's Add to folder or Tags..., or the logo's long press, opened this screen just for its sheet. */
    boolean onlyForFolders() {
        return getIntent().getStringExtra(ChatFolders.CHAT_EXTRA) != null || getIntent().getBooleanExtra(ChatFolders.PICK_EXTRA, false)
            || getIntent().getStringExtra(ChatTags.CHAT_EXTRA) != null;
    }

    /** Whether a call or a chat opened this screen, just for its list of call recordings. */
    boolean onlyForRecordings() {
        return getIntent().getBooleanExtra(CallRecordingLists.OPEN_EXTRA, false);
    }

    /** Closing the schedule sheet or a folder sheet goes back to Messenger when that's all this screen was opened for. */
    void finishIfOnlyForASheet() {
        if ((onlyForTheSchedule() || onlyForFolders() || onlyForRecordings()) && !isChangingConfigurations() && !isFinishing()) finish();
    }

    @Override public Object onRetainNonConfigurationInstance() { return built ? messageLog.retained() : null; }

    @Override protected void onStart() {
        super.onStart();
        started = true;
        // Out of sight too long, and the lock asks again when settings show (onResume).
        SettingsLock.back();
        if (built) Settings.preferences.registerOnSharedPreferenceChangeListener(preferenceListener);
    }

    @Override protected void onResume() {
        super.onResume();
        resumed = true;
        tripStarted = false;
        // Back on screen, so Back can close settings for good without leaving a card (#54).
        inRecents(this, false);
        // #356: locked again while they were away. After any result from a screen they opened has arrived, so remaking
        // the screen keeps it, along with the page and any open sheet.
        if (built && SettingsLock.asks(this) && !onlyForTheLog() && !onlyForTheSchedule() && !onlyForFolders() && !onlyForRecordings()) {
            View content = findViewById(android.R.id.content);
            if (content != null) content.setVisibility(View.INVISIBLE);
            recreate();
            return;
        }
        if (built) whileShown();
    }

    /** What settings catch up on each time they show: choices changed elsewhere and the lists that come from Messenger. */
    private void whileShown() {
        refreshChoices();
        if (hiddenChats != null) fillHiddenChats();
        if (quietCallers != null) fillQuietCallers();
        fillRecordCallers();
        fillReadReceiptChats();
        if (autoReplyChats != null) fillAutoReplyChats();
        messageLog.showKeptMedia();
        messageActions.fill(null);
        chatMenuItems.fill(null);
        profileMenuItems.fill(null);
        invisibleButtons.fill(null);
        menuRows.fill(null);
        specialContacts.fill(null);
        scheduledMessages.fill(null);
        chatFolders.fill();
        chatTags.fill();
        quietMode.fill();
        updates.syncUpdateChoice(false);
        showGmsCoreNotice();
    }

    private void showGmsCoreNotice() {
        if (gmsCoreNotice != null) gmsCoreNotice.setVisibility(GmsCore.withoutPush(this) ? View.VISIBLE : View.GONE);
    }

    @Override protected void onPause() {
        resumed = false;
        // Coming back from an Android screen measures the list again, and a focused search then pulls it back up to its
        // cursor. One scrolled out of sight lets go, so the list stays where it was.
        if (search != null && search.hasFocus() && !inList(search)) search.clearFocus();
        // Before the window hides: what's on show now has been seen.
        if (dots != null && built) {
            dots.markShown();
            dots.save();
        }
        super.onPause();
    }

    @Override protected void onStop() {
        // Leaving settings makes a Clear final, one still running included.
        started = false;
        if (built) {
            homeHeader.saveWords();
            hiddenWords.saveWords();
            messageLog.stop();
            endUndo();
        }
        Settings.preferences.unregisterOnSharedPreferenceChangeListener(preferenceListener);
        // A rotation or a dark mode change isn't leaving.
        if (!isChangingConfigurations()) SettingsLock.away();
        super.onStop();
    }

    @Override protected void onDestroy() {
        if (built) {
            autoReplies.destroy();
            messageLog.destroy();
            scheduledMessages.destroy();
            backup.destroy();
            themeColors.destroy();
            updates.cancelUpdateCheck();
            if (licenses != null) licenses.dialog.dismiss();
        }
        settingsLock.destroy();
        if (helpSheet != null) helpSheet.dismiss();
        // Closed for good, and the next open asks. A screen remade for a turn or a lock that asks again isn't closing.
        if (isFinishing() && !isChangingConfigurations()) SettingsLock.closed();
        super.onDestroy();
    }

    /** Whether settings themselves are starting the screen that's about to show, like a file picker or a web page. */
    private boolean tripStarted;

    @Override public void startActivityForResult(Intent intent, int request, Bundle options) {
        tripStarted = true;
        try {
            super.startActivityForResult(intent, request, options);
        } catch (RuntimeException failed) {
            tripStarted = false;
            throw failed;
        }
    }

    /**
     * #207: settings left open with Home or the Recents button keep their card in Recents, to come back where they were.
     * The manifest keeps their task out of Recents (#54), which with this off still takes the card away on leaving.
     */
    static final String IN_RECENTS = "settings_in_recents";

    @Override protected void onUserLeaveHint() {
        super.onUserLeaveHint();
        // #356: Home or Recents locks settings at once. A screen settings open themselves doesn't.
        if (!tripStarted) SettingsLock.closed();
        if (Settings.preferences.getBoolean(IN_RECENTS, false)) inRecents(this, true);
    }

    /** Lets this screen's task into Recents, or keeps it out again. Nothing changes when the task can't be found. */
    static void inRecents(Activity activity, boolean shown) {
        try {
            ActivityManager activities = activity.getSystemService(ActivityManager.class);
            if (activities == null) return;
            for (ActivityManager.AppTask task : activities.getAppTasks()) {
                ActivityManager.RecentTaskInfo info = task.getTaskInfo();
                @SuppressWarnings("deprecation") int id = Build.VERSION.SDK_INT >= 29 ? info.taskId : info.persistentId;
                if (id != activity.getTaskId()) continue;
                task.setExcludeFromRecents(!shown);
                return;
            }
        } catch (RuntimeException gone) {
            android.util.Log.w("HushMessenger", "Can't change the settings card in Recents", gone);
        }
    }


    /** The help a way's switch shows, which names only the ways back that are still on. */
    private String wayHelp(String key) {
        if (!"hide_menu_row".equals(key)) return key + "_help";
        if (!Settings.iconShortcutsShown(this)) return Settings.logoPressOn() ? "hide_menu_row_help_without_shortcut" : "hide_menu_row_help_plain";
        return Settings.logoPressOn() ? "hide_menu_row_help" : "hide_menu_row_help_without_logo";
    }

    /** Why a way's switch can't turn on, or null when it can. */
    private String wayReason(String key) {
        if (Settings.available(key)) return null;
        if (!"hide_menu_row".equals(key)) return "last_way_in";
        if (Settings.iconShortcutsShown(this)) return "menu_row_needs_shortcut";
        return Settings.logoPressOn() ? "menu_row_needs_logo" : "menu_row_needs_way";
    }

    private LinearLayout wayControl(String key) {
        String help = wayHelp(key);
        wayBuilt.put(key, help + "|" + wayReason(key));
        LinearLayout row = controlRow(key, text.format(key), text.format(help), false);
        wayControls.put(key, row);
        return row;
    }

    /** Swaps each way's switch whose help or reason has changed for one built with the current ones. */
    private void rebuildWayControls() {
        for (String key : new ArrayList<>(wayControls.keySet())) {
            LinearLayout old = wayControls.get(key);
            LinearLayout parent = (LinearLayout) old.getParent();
            if (parent == null || (wayHelp(key) + "|" + wayReason(key)).equals(wayBuilt.get(key))) continue;
            switches.remove(old.findViewWithTag(key));
            int at = parent.indexOfChild(old);
            ViewGroup.LayoutParams params = old.getLayoutParams();
            LinearLayout row = wayControl(key);
            parent.removeViewAt(at);
            parent.addView(row, at, params);
        }
        shareReasons();
    }

    /**
     * A reason several greyed switches in one card share shows once, under the first of them on show (HushGram's "Turn on
     * X first." once per card), so a card of "Keep another way in" lines reads as one. Each row still reads its reason out.
     */
    private void shareReasons() {
        for (LinearLayout[] parts : sections.values()) markReasons(parts[0], new java.util.HashSet<>(), true);
    }

    /** Walks [view], [visible] saying whether everything above it shows. A reason line's own visibility is this pass's to set. */
    private static void markReasons(View view, java.util.Set<String> shown, boolean visible) {
        if (view instanceof TextView && String.valueOf(view.getTag()).startsWith("unavailable_")) {
            // A row out of sight keeps its line, so it has one when a search shows it alone.
            boolean repeat = visible && !shown.add(((TextView) view).getText().toString());
            int next = repeat ? View.GONE : View.VISIBLE;
            if (view.getVisibility() != next) view.setVisibility(next);
            return;
        }
        if (!(view instanceof ViewGroup)) return;
        ViewGroup group = (ViewGroup) view;
        for (int i = 0; i < group.getChildCount(); i++) {
            View child = group.getChildAt(i);
            boolean line = child instanceof TextView && String.valueOf(child.getTag()).startsWith("unavailable_");
            markReasons(child, shown, visible && (line || child.getVisibility() == View.VISIBLE));
        }
    }

    /** The Light theme row, usable only while Follow your phone's dark mode is off. */
    private LinearLayout lightControl() {
        lightRowFollows = SettingsTheme.followsPhone();
        return lightRow = controlRow(SettingsTheme.LIGHT, text.format("light"), text.format("light_help"), false);
    }

    /** Follow your phone's dark mode flipped without the look changing, so only the Light theme row above it does. */
    private void rebuildLightControl() {
        if (lightRow == null || lightRowFollows == SettingsTheme.followsPhone()) return;
        LinearLayout old = lightRow, parent = (LinearLayout) old.getParent();
        if (parent == null) return;
        switches.remove(old.findViewWithTag(SettingsTheme.LIGHT));
        int at = parent.indexOfChild(old);
        ViewGroup.LayoutParams params = old.getLayoutParams();
        LinearLayout row = lightControl();
        parent.removeViewAt(at);
        parent.addView(row, at, params);
    }

    /**
     * Without configChanges Android remakes this screen when the phone's dark mode changes. A Root Mount host screen
     * that takes the change itself keeps it, so this screen follows here instead.
     */
    @Override public void onConfigurationChanged(android.content.res.Configuration configuration) {
        super.onConfigurationChanged(configuration);
        if (lightTheme == SettingsTheme.light(this)) return;
        if (built) refreshChoices();
        else recreate();
    }

    private String accessHelpText() {
        // The Menu row patch also makes the Messenger logo open settings where it finds the logo's handler, and that keeps
        // working while the row is hidden, unless its own switch turns it off.
        boolean logo = Settings.logoPressOn();
        boolean menuRow = accessHelpMenuRow && !Settings.menuRowHidden();
        if (!Settings.iconShortcutsShown(this)) {
            StringBuilder ways = new StringBuilder();
            if (menuRow) ways.append(text.get("way_menu")).append(' ');
            if (logo) ways.append(text.get("way_logo")).append(' ');
            if (Settings.drawerIconShown(this)) ways.append(text.get("way_drawer")).append(' ');
            return ways.append(text.get("way_shortcuts_hidden")).toString();
        }
        if (!accessHelpMenuRow) return text.get(accessHelpId);
        if (!menuRow) return text.get(accessHelpId + (logo ? "_logo" : ""));
        return text.get(accessHelpId + (logo ? "_menu" : "_menu_without_logo"));
    }

    /** A restore wrote lists and words this page drew as it opened, so it opens again, the way a theme change does. */
    void reloadAfterRestore() {
        if (!recreatingTheme) {
            recreatingTheme = true;
            recreate();
        }
    }

    /** A restore wrote these choices without their rows, so what flipping each row also updates follows now. */
    void followRestored(Set<String> changed) {
        if (changed.contains("hide_drawer_icon")) syncDrawerIcon(this);
        if (changed.contains(Settings.SHARE_STORY) || changed.contains("paused")) Settings.syncStoryShareTarget(this);
        if (changed.contains(Settings.HIDE_ICON_SHORTCUTS) || (changed.contains(Settings.HIDE_LOGO_PRESS) || changed.contains("hide_drawer_icon"))
                && Settings.preferences.getBoolean(Settings.HIDE_ICON_SHORTCUTS, false)) HostScreens.refreshShortcuts(this, () -> runOnUiThread(() -> {
            if (!isFinishing() && !isDestroyed()) refreshChoices();
        }));
    }

    void refreshChoices() {
        if (lightTheme != SettingsTheme.light(this)) {
            if (!recreatingTheme) {
                recreatingTheme = true;
                recreate();
            }
            return;
        }
        rebuildLightControl();
        // Opening settings from the long-press shortcut can bring this screen back rather than a new one, and turning one
        // way in off changes what the others can do.
        rebuildWayControls();
        if (accessHelp != null) {
            String help = accessHelpText();
            if (!help.contentEquals(accessHelp.getText())) accessHelp.setText(help);
        }
        binding = true;
        try {
            for (Switch control : switches) {
                control.setChecked(Settings.preferences.getBoolean((String) control.getTag(), false));
                refreshStatus(control);
            }
            for (RadioButton mode : bubbleModes) mode.setChecked(mode.getTag().equals("bubble_" + Settings.selectedBubbleMode()));
            themeColors.showStyle();
        } finally { binding = false; }
        // Coming back from Android's battery prompt or app info shows what was chosen there.
        if (batteryUse != null) {
            String label = batteryLabel();
            if (!label.contentEquals(batteryUse.getText())) batteryUse.setText(label);
        }
        fontFile.refreshFontFile();
        callRecording.fill();
        readReceiptChats.fill();
        updateSetup();
    }

    private void adaptToHeight(int height) {
        if (header == null || homeBottom == null || height <= 0) return;
        float fontScale = Math.max(1f, getResources().getConfiguration().fontScale);
        boolean next = height < ui.dp(Math.round(480 * fontScale));
        // Let focused content use the full viewport when the keyboard leaves little room.
        boolean nextScrollHeader = height < ui.dp(Math.round(160 * fontScale));
        if (compact == next && scrollHeader == nextScrollHeader) return;
        compact = next;
        scrollHeader = nextScrollHeader;
        // Content pages already pad 16 dp, so a header moved inside them adds none.
        header.setPadding(ui.dp(scrollHeader ? 0 : 16), ui.dp(compact ? 4 : 8), ui.dp(scrollHeader ? 0 : 16), 0);
        placeBrand();
        placeHeader();
        // A short window keeps its height for the rows, so the bar names the page instead.
        applyMode();
    }

    /** Messenger's version name, or null when Android doesn't say. */
    private String hostVersion() {
        try {
            return getPackageManager().getPackageInfo(getPackageName(), 0).versionName;
        } catch (PackageManager.NameNotFoundException unknown) {
            return null;
        }
    }

    /**
     * The bar's name, after HushGram's showTitle: Search settings while there's a search, else the category's name on its
     * page, and HushMessenger's logo and name on the main page. The search button ends it while the field is folded.
     */
    private void updateBarTitle() {
        if (pageName == null || search == null) return;
        boolean home = "home".equals(page);
        boolean typed = search.length() > 0;
        if (!typed && !home) {
            String name = text.get(titleId(page));
            if (!name.contentEquals(pageName.getText())) pageName.setText(name);
        }
        showIn(searchTitle, typed);
        showIn(pageName, !typed && !home);
        showIn(brandMark, !typed && home);
        // A build with nothing installed has nothing to search.
        showIn(searchButton, !searchUnfolded() && !controlRows.isEmpty());
    }

    /** Shows or hides [view], touching it only when that changes, so a page change asks for no needless layout. */
    private static void showIn(View view, boolean shown) {
        int visibility = shown ? View.VISIBLE : View.GONE;
        if (view.getVisibility() != visibility) view.setVisibility(visibility);
    }

    /** Whether the search field shows: the bar's button opened it, or something is typed in it. */
    private boolean searchUnfolded() {
        return searchOpen || search.length() > 0;
    }

    /** The bar's search button: the field unfolds at the top of the page with the keyboard's focus. */
    private void openSearch() {
        searchOpen = true;
        applyMode();
        controlsScroll.scrollTo(0, 0);
        search.requestFocus();
        ((InputMethodManager) getSystemService(INPUT_METHOD_SERVICE)).showSoftInput(search, InputMethodManager.SHOW_IMPLICIT);
    }

    /** Ends a search: the field empties and folds, and lets go of the keyboard. */
    private void foldSearch() {
        searchOpen = false;
        if (search.hasFocus()) {
            search.clearFocus();
            ((InputMethodManager) getSystemService(INPUT_METHOD_SERVICE)).hideSoftInputFromWindow(search.getWindowToken(), 0);
        }
        // Emptying the field runs the filter, which shows the page again.
        if (search.length() > 0) search.setText("");
        else applyMode();
    }

    private void placeBrand() {
        if (brand == null || controlsContent == null) return;
        LinearLayout parent = compact ? controlsContent : header;
        if (brand.getParent() == parent) return;
        ((ViewGroup) brand.getParent()).removeView(brand);
        LinearLayout.LayoutParams params = brandSpace(parent);
        params.bottomMargin = ui.dp(compact ? 12 : 0);
        parent.addView(brand, 0, params);
    }

    /**
     * The bar's place: into its parent's padding, so Back's touch area starts 4 dp from the edge and its arrow 16, and the
     * search button's ends the same way at the other edge.
     */
    private LinearLayout.LayoutParams brandSpace(LinearLayout parent) {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, -2);
        // The header and a page both pad 16 dp.
        params.setMarginStart(-ui.dp(12));
        params.setMarginEnd(-ui.dp(12));
        return params;
    }

    private void placeHeader() {
        LinearLayout parent = scrollHeader ? controlsContent : (LinearLayout) controlsPage.getParent();
        if (header.getParent() != parent) {
            ((ViewGroup) header.getParent()).removeView(header);
            // Inside a page the bar keeps the 16 dp line it has above one, which is the page's own padding.
            parent.addView(header, 0, new LinearLayout.LayoutParams(-1, -2));
        }
        placeRestartBar(parent);
    }

    /**
     * The restart bar sits under the list, on the cards' 16 dp line and above the gesture bar the window pads for. When the keyboard
     * leaves the list almost no room, it goes into the page under the bar, with the header, and scrolls away with it.
     */
    private void placeRestartBar(LinearLayout parent) {
        if (restartRow.getParent() == parent) return;
        if (restartRow.getParent() != null) ((ViewGroup) restartRow.getParent()).removeView(restartRow);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, -2);
        // A page's content already pads 16 dp at the sides.
        int side = ui.dp(scrollHeader ? 0 : SettingsUi.CARD_SIDE);
        params.setMargins(side, ui.dp(8), side, ui.dp(8));
        if (scrollHeader) parent.addView(restartRow, parent.indexOfChild(header) + 1, params);
        else parent.addView(restartRow, params);
    }

    @SuppressWarnings("deprecation")
    private void buildHeader(LinearLayout root) {
        // A toolbar, like HushGram's: Back and the page's name, with no banner above the settings.
        header = ui.column();
        header.setPadding(ui.dp(16), ui.dp(8), ui.dp(16), 0);
        // The bar reaches into the padding, so Back's arrow lines up 16 dp from the edge with all 48 dp of it tappable.
        header.setClipToPadding(false);
        ui.add(root, header, 0);
        // HushGram's bar (the 2026-12-28 redesign): Back, then the one name that fits the moment, then search at the end.
        // Its children keep that order in every state. Open Messenger is a row in the App group.
        brand = ui.row();
        brand.setTag("bar");
        brand.setGravity(Gravity.CENTER_VERTICAL);
        // The bar's glyphs are the title's color, as HushGram's are, not the blue of links and focus rings.
        android.widget.ImageButton back = headerIcon("back", text.get("back"), SettingsIcons.icon(this, SettingsIcons.BACK, ui.text),
            // What the system Back does, so a settings screen opened from the app drawer closes the same way.
            view -> onBackPressed());
        back.setTooltipText(null);
        LinearLayout.LayoutParams backSpace = new LinearLayout.LayoutParams(ui.dp(48), ui.dp(48));
        backSpace.setMarginEnd(ui.dp(8));
        brand.addView(back, backSpace);
        LinearLayout names = ui.column();
        names.setTag("bar_names");
        searchTitle = SettingsHeader.name(this, ui, text.get("search_settings"));
        searchTitle.setTag("search_title");
        searchTitle.setEllipsize(android.text.TextUtils.TruncateAt.END);
        names.addView(searchTitle, new LinearLayout.LayoutParams(-1, -2));
        pageName = SettingsHeader.name(this, ui, "");
        pageName.setTag("page_name");
        // A long name shrinks to fit rather than losing its last letters.
        pageName.setAutoSizeTextTypeUniformWithConfiguration(14, SettingsHeader.NAME_SP, 1, TypedValue.COMPLEX_UNIT_SP);
        names.addView(pageName, new LinearLayout.LayoutParams(-1, -2));
        brandMark = SettingsHeader.brand(this, ui);
        names.addView(brandMark, new LinearLayout.LayoutParams(-1, -2));
        // Only a preview build, a Root Mount over the wrong build or GmsCore support without microG-RE says anything
        // under the name, since those are warnings.
        if (Settings.preview) {
            TextView notice = ui.text(text.get("preview_notice"), 13, ui.warning, false);
            notice.setTag("preview_notice");
            ui.add(names, notice, 4);
        } else if (MountedBuild.find(this) != null) {
            TextView notice = ui.text(MountedBuild.notice(text), 13, ui.warning, false);
            notice.setTag("mounted_build_mismatch");
            ui.add(names, notice, 4);
        } else if (GmsCore.patchedIn(this)) {
            // Added whenever the patch is in and shown only while microG-RE is missing, so installing it and coming
            // back clears the warning (onResume).
            gmsCoreNotice = ui.text(text.get("gmscore_without_microg", GmsCore.microGName()), 13, ui.warning, false);
            gmsCoreNotice.setTag("gmscore_without_microg");
            ui.add(names, gmsCoreNotice, 4);
            showGmsCoreNotice();
        }
        brand.addView(names, new LinearLayout.LayoutParams(0, -2, 1));
        searchButton = headerIcon("search_button", text.get("search_settings"), SettingsIcons.icon(this, SettingsIcons.SEARCH, ui.text),
            view -> openSearch());
        brand.addView(searchButton);
        header.addView(brand, brandSpace(header));
        // HushGram's Restart now (SettingsDialog.restartBar and paintRestart): off until a change waits on a restart, then
        // one green button under the list on every page (placeRestartBar puts it there), in every look. The restart glyph's
        // tile leads and a white chevron as wide as the tile ends it, so "Tap to apply changes" sits in the true middle.
        restartRow = ui.row();
        restartRow.setTag("restart_row");
        restartRow.setGravity(Gravity.CENTER_VERTICAL);
        android.graphics.drawable.GradientDrawable restartSurface = new android.graphics.drawable.GradientDrawable();
        restartSurface.setColor(SettingsUi.RESTART_GREEN);
        restartSurface.setCornerRadius(ui.dp(SettingsUi.RESTART_RADIUS));
        restartRow.setBackground(new android.graphics.drawable.RippleDrawable(
            android.content.res.ColorStateList.valueOf(SettingsUi.RESTART_TINT), restartSurface, restartSurface));
        restartRow.setElevation(ui.dp(6));
        restartRow.setMinimumHeight(ui.dp(56));
        restartRow.setClickable(true);
        restartRow.setFocusable(true);
        restartRow.setOnClickListener(view -> HostScreens.restartInto(this, page));
        // How many changes wait is said with the button's words, and said again when the count changes.
        restartRow.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
        restartRow.setAccessibilityDelegate(new View.AccessibilityDelegate() {
            @Override public void onInitializeAccessibilityNodeInfo(View host, android.view.accessibility.AccessibilityNodeInfo info) {
                super.onInitializeAccessibilityNodeInfo(host, info);
                info.setClassName(Button.class.getName());
            }
        });
        TextView restartNow = ui.text(text.get("apply_changes"), 15, android.graphics.Color.WHITE, true);
        restartNow.setTag("restart_now");
        restartNow.setTypeface(android.graphics.Typeface.create("sans-serif", android.graphics.Typeface.BOLD));
        restartNow.setGravity(Gravity.CENTER);
        restartNow.setMinHeight(ui.dp(56));
        restartNow.setPaddingRelative(ui.dp(16), ui.dp(12), ui.dp(16), ui.dp(12));
        restartNow.setCompoundDrawablePadding(ui.dp(14));
        android.graphics.drawable.Drawable restartTile = CategoryTiles.tile(this, SettingsIcons.TOOLS, SettingsUi.RESTART_TINT,
            CategoryTiles.TILE_DP, CategoryTiles.GLYPH_INSET_DP, CategoryTiles.RADIUS_DP);
        restartTile.setBounds(0, 0, ui.dp(CategoryTiles.TILE_DP), ui.dp(CategoryTiles.TILE_DP));
        Chevron restartChevron = new Chevron(android.graphics.Color.WHITE, ui.dp(2));
        restartChevron.setBounds(0, 0, ui.dp(CategoryTiles.TILE_DP), ui.dp(24));
        restartNow.setCompoundDrawablesRelative(restartTile, null, restartChevron, null);
        // The button takes the tap and the screen reader's focus.
        restartNow.setClickable(false);
        restartNow.setFocusable(false);
        restartNow.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        restartRow.addView(restartNow, new LinearLayout.LayoutParams(-1, -2));
        restartRow.setVisibility(View.GONE);
        // HushGram's tabs (CategoryStrip): every category, on a category's page only. Under the bar, they stay at the top
        // while the page scrolls, over the hairline. They span the screen, past the bar's 16 dp.
        strip = new CategoryStrip(ui);
        tabsRow = ui.row();
        tabsRow.setTag("tabs_row");
        tabsRow.setBackground(CategoryStrip.surface(ui));
        // #207: Page up and Page down for the long list, and Restart whether or not a change waits on one. They end the
        // tabs, where they were first asked for, since the bar now holds the page's name and search. Under large text and on
        // screens under 360 dp (ui.largeText) the tabs need the whole width, so the buttons go under them at the end. Their
        // glyphs are the bar's title color too.
        LinearLayout pageTools = ui.row();
        pageTools.setTag("page_tools");
        pageTools.addView(headerIcon("page_up", text.get("page_up"), SettingsIcons.turned(this, SettingsIcons.BACK, ui.text, 90),
            view -> pageBy(-1)));
        pageTools.addView(headerIcon("page_down", text.get("page_down"), SettingsIcons.turned(this, SettingsIcons.BACK, ui.text, -90),
            view -> pageBy(1)));
        pageTools.addView(headerIcon("restart_icon", text.get("restart"), SettingsIcons.icon(this, SettingsIcons.TOOLS, ui.text),
            view -> HostScreens.restartInto(this, page)));
        LinearLayout.LayoutParams toolsSpace = new LinearLayout.LayoutParams(-2, -2);
        if (ui.largeText) {
            tabsRow.setOrientation(LinearLayout.VERTICAL);
            tabsRow.addView(strip.view(), new LinearLayout.LayoutParams(-1, -2));
            toolsSpace.gravity = Gravity.END;
            toolsSpace.setMarginEnd(ui.dp(4));
        } else {
            tabsRow.addView(strip.view(), new LinearLayout.LayoutParams(0, -2, 1));
            // Back's 4 dp from the edge, mirrored, so Restart's glyph sits on the bar's 16 dp line.
            toolsSpace.setMarginEnd(ui.dp(4));
        }
        tabsRow.addView(pageTools, toolsSpace);
        LinearLayout.LayoutParams stripSpace = new LinearLayout.LayoutParams(-1, -2);
        stripSpace.setMarginStart(-ui.dp(16));
        stripSpace.setMarginEnd(-ui.dp(16));
        header.addView(tabsRow, stripSpace);
        tabsRow.setVisibility(View.GONE);
        undoButton = ui.button("");
        undoButton.setTag("undo");
        undoButton.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
        undoButton.setOnClickListener(view -> undo());
        undoButton.setVisibility(View.GONE);
        // On the cards' 16 dp line, which the header's own padding already is.
        LinearLayout.LayoutParams undoSpace = new LinearLayout.LayoutParams(-1, -2);
        undoSpace.topMargin = ui.dp(8);
        header.addView(undoButton, undoSpace);
        // The header sits above the page, so Undo coming or going would slide every row under the finger. The page scrolls
        // by what the header grew or shrank instead, leaving the swatch or button just tapped where it was.
        header.addOnLayoutChangeListener((changed, left, top, right, bottom, oldLeft, oldTop, oldRight, oldBottom) -> {
            boolean shown = undoButton.getVisibility() == View.VISIBLE;
            if (shown == undoLaidOut) return;
            undoLaidOut = shown;
            int grew = (bottom - top) - (oldBottom - oldTop);
            ScrollView scroll = controlsScroll;
            if (scrollHeader || oldBottom == oldTop || grew == 0 || scroll == null || !scroll.isShown()) return;
            scroll.scrollBy(0, grew);
        });
    }

    /** A 48 dp icon button on the bar, pressed like Back, named for TalkBack and for a long press. */
    private android.widget.ImageButton headerIcon(String tag, String name, android.graphics.drawable.Drawable icon, View.OnClickListener tap) {
        android.widget.ImageButton button = new android.widget.ImageButton(this);
        button.setTag(tag);
        button.setImageDrawable(icon);
        button.setScaleType(android.widget.ImageView.ScaleType.CENTER);
        button.setPadding(0, 0, 0, 0);
        // Clear at rest: Page up, Page down and Restart fill the tabs row's height, and a filled one hid its hairline.
        button.setBackground(ui.interactive(0x00000000, 0, 12, ui.heading));
        button.setContentDescription(name);
        button.setTooltipText(name);
        button.setOnClickListener(tap);
        button.setLayoutParams(new LinearLayout.LayoutParams(ui.dp(48), ui.dp(48)));
        return button;
    }

    /** Scrolls the page by nine tenths of what fits, so the rows at the old edge stay on screen to read on from. */
    private void pageBy(int direction) {
        ScrollView scroll = controlsScroll;
        int viewport = scroll.getHeight() - scroll.getPaddingTop() - scroll.getPaddingBottom();
        if (viewport <= 0) return;
        scroll.smoothScrollBy(0, direction * viewport * 9 / 10);
    }

    /** Shows Undo for [what] until it's tapped, its time runs out, something else takes its place or settings close. */
    void offerUndo(String what, Runnable action) {
        endUndo();
        undoAction = action;
        undoButton.setText(text.get("undo_action", what));
        undoButton.setVisibility(View.VISIBLE);
        long millis = UNDO_MILLIS;
        // TalkBack and Switch Access users can ask for longer, and this timeout takes a button away.
        android.view.accessibility.AccessibilityManager access = getSystemService(android.view.accessibility.AccessibilityManager.class);
        if (Build.VERSION.SDK_INT >= 29 && access != null) millis = access.getRecommendedTimeoutMillis(UNDO_MILLIS,
            android.view.accessibility.AccessibilityManager.FLAG_CONTENT_TEXT | android.view.accessibility.AccessibilityManager.FLAG_CONTENT_CONTROLS);
        undoExpiry = this::endUndo;
        undoButton.postDelayed(undoExpiry, millis);
    }

    void undo() {
        Runnable action = undoAction;
        messageLog.undoTaken();
        endUndo();
        if (action != null) action.run();
    }

    /** Lets go of what Undo held, so the change stands, and hides the button. */
    private void endUndo() {
        if (undoExpiry != null) undoButton.removeCallbacks(undoExpiry);
        undoExpiry = null;
        undoAction = null;
        if (undoButton != null) undoButton.setVisibility(View.GONE);
        messageLog.undoEnded();
    }

    /**
     * Choices Messenger reads only as it starts, as they'd apply now: Pause, safe mode and a phone that can't run bubbles
     * count as Stock. Font choices count only while the font is in use.
     */
    private java.util.Map<String, Object> readAtStart() {
        java.util.Map<String, Object> values = new java.util.LinkedHashMap<>();
        SharedPreferences prefs = Settings.preferences;
        if (Settings.installed.contains("bubbles")) values.put("bubbles",
            Settings.available("bubbles") && Settings.wouldUse("bubbles") ? Settings.selectedBubbleMode() : "stock");
        if (Settings.installed.contains(OwnFont.KEY) && Settings.wouldUse(OwnFont.KEY)) {
            // The copy's size and time too, so a new file under the same name still counts.
            java.io.File copy = FontFile.file(this);
            values.put(OwnFont.NAME_KEY, prefs.getString(OwnFont.NAME_KEY, "") + "\n" + copy.length() + "\n" + copy.lastModified());
            values.put(OwnFont.SCALE_KEY, OwnFont.scale(prefs));
            values.put(OwnFont.SHIFT_KEY, OwnFont.shift(prefs));
        }
        // The header is drawn once as the chat list opens, so new words or a new picture wait for a restart.
        if (Settings.installed.contains(HomeHeader.KEY)) values.put(HomeHeader.KEY, HomeHeader.inUse(this));
        // Messenger loads its emoji font once a run, so a picked emoji font waits for a restart while Use system emoji is on.
        if (Settings.installed.contains("use_system_emoji") && Settings.wouldUse("use_system_emoji"))
            values.put(OwnEmojiFont.NAME_KEY, OwnEmojiFont.inUse(this));
        // The bar at the bottom is built once as Messenger opens, so a picked tab icon waits for a restart too.
        if (Settings.installed.contains(TabIcons.KEY)) values.put(TabIcons.KEY, TabIcons.inUse(this));
        // So is the home screen, which reads the Chats background and its dim as it's built.
        if (Settings.installed.contains(ChatsBackground.KEY)) values.put(ChatsBackground.KEY, ChatsBackground.inUse(this));
        // Messenger reads its bubble corners once a run, so a new corner size waits for a restart while Square is in use.
        if (Settings.installed.contains(BubbleCorners.SQUARE) && Settings.wouldUse(BubbleCorners.SQUARE))
            values.put(BubbleCorners.SIZE, BubbleCorners.picked());
        // Messenger reads the encrypted chats' mute check as it starts, so Log chats that don't notify waits for one there.
        if (Settings.installed.contains(MessageLog.KEY)) values.put(MuteQuery.RESTART_KEY, QuietChats.wanted());
        return values;
    }

    void updateRestartRow() {
        if (restartRow == null) return;
        List<String> keys = new ArrayList<>();
        for (String[] spec : installedControls) keys.add(spec[0]);
        int waiting = RestartWaiting.count(Settings.preferences, keys, readAtStart());
        restartRow.setVisibility(waiting > 0 ? View.VISIBLE : View.GONE);
        if (waiting > 0) {
            String said = text.get("apply_changes") + ". " + text.count("restart_waiting", waiting);
            if (!android.text.TextUtils.equals(said, restartRow.getContentDescription())) restartRow.setContentDescription(said);
        }
    }

    /** Whether some of a view in the controls list shows in the list's window. */
    private boolean inList(View view) {
        if (controlsScroll == null || !view.isShown()) return false;
        Rect spot = new Rect();
        view.getDrawingRect(spot);
        controlsScroll.offsetDescendantRectToMyCoords(view, spot);
        int top = controlsScroll.getScrollY();
        return spot.bottom > top && spot.top < top + controlsScroll.getHeight();
    }

    /**
     * Keeps [anchor] where it is on screen through the next frame, scrolling its page by however far a change above it
     * moved it. A line of text above a row growing or shrinking would otherwise slide the row out from under the finger.
     */
    void keepInPlace(View anchor) {
        View list = anchor;
        while (list != null && !(list instanceof ScrollView)) list = list.getParent() instanceof View ? (View) list.getParent() : null;
        if (list == null || !anchor.isLaidOut() || !anchor.isShown()) return;
        ScrollView scroll = (ScrollView) list;
        int[] spot = new int[2];
        anchor.getLocationInWindow(spot);
        int before = spot[1];
        // After the frame's layout, which has already made up for Undo coming or going in the header.
        anchor.getViewTreeObserver().addOnPreDrawListener(new ViewTreeObserver.OnPreDrawListener() {
            @Override public boolean onPreDraw() {
                anchor.getViewTreeObserver().removeOnPreDrawListener(this);
                if (!anchor.isShown()) return true;
                anchor.getLocationInWindow(spot);
                scroll.scrollBy(0, spot[1] - before);
                return true;
            }
        });
    }

    private ScrollView scrollPage(LinearLayout parent) {
        ScrollView view = new ScrollView(this);
        view.setFillViewport(true);
        view.addOnLayoutChangeListener((changed, left, top, right, bottom, oldLeft, oldTop, oldRight, oldBottom) -> {
            if (!view.isShown() || view.getHeight() == 0) return;
            if (view == controlsScroll && restoreControlsScroll >= 0) {
                view.scrollTo(0, restoreControlsScroll);
                restoreControlsScroll = -1;
            }
        });
        parent.addView(view, new LinearLayout.LayoutParams(-1, 0, 1));
        return view;
    }

    private LinearLayout pageContent(ScrollView scroll) {
        LinearLayout content = ui.column();
        // HushGram's card line: cards, search and the restart bar all sit 16 dp in from the screen edge.
        content.setPadding(ui.dp(SettingsUi.CARD_SIDE), ui.dp(12), ui.dp(SettingsUi.CARD_SIDE), ui.dp(24));
        // A short window moves the bar in here, and Back's touch area reaches into the padding.
        content.setClipToPadding(false);
        scroll.addView(content);
        return content;
    }

    private void buildControls(LinearLayout content) {
        // HushGram's order under the bar and the notice: Search, folded until the bar's button opens it, then a category's
        // card. The field is filled in the cards' color with 12 dp corners and a magnifier, and takes a ring with focus.
        search = ui.field(text.get("search_settings"), 100, true);
        search.setTag("find_control");
        search.setBackground(ui.interactive(ui.card, 0, SettingsUi.CARD_RADIUS, ui.heading, 2));
        android.graphics.drawable.Drawable magnifier = SettingsIcons.icon(this, SettingsIcons.SEARCH, ui.hint);
        magnifier.setBounds(0, 0, ui.dp(20), ui.dp(20));
        search.setCompoundDrawablesRelative(magnifier, null, null, null);
        search.setCompoundDrawablePadding(ui.dp(10));
        search.setPaddingRelative(ui.dp(SettingsUi.CARD_TEXT - 2), ui.dp(10), ui.dp(12), ui.dp(10));
        search.setImeOptions(android.view.inputmethod.EditorInfo.IME_ACTION_SEARCH);
        // The room a reveal added under the matches goes with the keyboard.
        search.setOnFocusChangeListener((view, focused) -> { if (!focused) controlsContent.setMinimumHeight(0); });
        search.setOnEditorActionListener((view, action, event) -> {
            if (action != android.view.inputmethod.EditorInfo.IME_ACTION_SEARCH) return false;
            ((InputMethodManager) getSystemService(INPUT_METHOD_SERVICE)).hideSoftInputFromWindow(search.getWindowToken(), 0);
            return true;
        });
        searchRow = ui.row();
        searchRow.setTag("search_row");
        searchRow.addView(search, new LinearLayout.LayoutParams(0, -2, 1));
        clearQuery = ui.button(text.get("search_clear"));
        clearQuery.setTag("clear_query");
        clearQuery.setContentDescription(text.get("search_clear_description"));
        clearQuery.setOnClickListener(view -> { search.setText(""); search.requestFocus(); });
        LinearLayout.LayoutParams clearQueryParams = new LinearLayout.LayoutParams(-2, -2);
        clearQueryParams.setMarginStart(ui.dp(8));
        searchRow.addView(clearQuery, clearQueryParams);
        ui.add(content, searchRow, 0);
        searchStatus = ui.text("", 12, ui.muted, false);
        searchStatus.setTag("search_status");
        searchStatus.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
        ui.add(content, searchStatus, 6);
        drawerSearchLink = ui.button(text.get("drawer_search"));
        drawerSearchLink.setTag("find_drawer_icon");
        drawerSearchLink.setOnClickListener(view -> {
            // The drawer switches live in Quick access, so the link ends the search and opens that page.
            search.setText("");
            showPage("quick_access");
        });
        ui.add(content, drawerSearchLink, 8);
        // A category page has no header row of its own (HushGram's PageHero, 2026-12-28): its name is in the bar, and only
        // a little room stays between the tabs and the first card.
        hero = ui.row();
        hero.setTag("page_hero");
        hero.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        hero.setMinimumHeight(ui.dp(HERO_ROOM_DP));
        hero.setVisibility(View.GONE);
        ui.add(content, hero, 0);
        // One small card: how many controls are on, and Pause. It's the Pause page, first in the App group.
        LinearLayout setup = ui.panel();
        // 12 dp in from the card, so its text starts on the rows' 30 dp icon line.
        setup.setPadding(ui.dp(12), ui.dp(10), ui.dp(12), ui.dp(2));
        enabledCount = ui.text("", 15, ui.text, true);
        enabledCount.setTag("enabled_count");
        ui.add(setup, enabledCount, 0);
        setupNote = ui.text("", 12, ui.muted, false);
        ui.add(setup, setupNote, 4);
        safeModeAction = ui.button("");
        safeModeAction.setTag("resume_safe_mode");
        safeModeAction.setOnClickListener(view -> {
            boolean paused = Settings.preferences.getBoolean("paused", false);
            if (!CrashGuard.clearSafeMode()) {
                refreshChoices();
                feedback(text.get("safe_mode_save_failed"), Toast.LENGTH_LONG);
                return;
            }
            refreshChoices();
            feedback(text.get(paused ? "safe_mode_cleared" : "changes_resumed"), Toast.LENGTH_SHORT);
            Settings.syncStoryShareTarget(this);
        });
        ui.add(setup, safeModeAction, 8);
        ui.rule(setup, 8);
        ui.add(setup, controlRow("paused", text.format("paused"), "", false), 0);
        section(content, "pause", setup);
        LinearLayout group = null;
        LinearLayout groupBody = null;
        String last = "";
        for (String[] spec : CONTROLS) {
            if (!Settings.installed.contains(spec[0])) continue;
            if (!last.equals(spec[3])) {
                last = spec[3];
                groupBody = ui.column();
                // Inside the section's 1 dp outline, with HushGram's 4 dp more above the first row and below the last.
                groupBody.setPadding(ui.dp(1), ui.dp(4), ui.dp(1), ui.dp(4));
                // Lines only between shown controls: none above the first, none over the card's own border under the last.
                // Each starts where the rows' names do (HushGram's inset hairlines) and runs to the card's end.
                android.graphics.drawable.GradientDrawable divider = ui.shape(ui.divider, 0, 0);
                divider.setSize(1, ui.dp(1));
                int dividerInset = ui.dp(SettingsUi.CARD_TEXT - 1);
                boolean mirrored = text.layoutDirection() == View.LAYOUT_DIRECTION_RTL;
                groupBody.setDividerDrawable(new android.graphics.drawable.InsetDrawable(divider, mirrored ? 0 : dividerInset, 0,
                    mirrored ? dividerInset : 0, 0));
                groupBody.setShowDividers(LinearLayout.SHOW_DIVIDER_MIDDLE);
                group = section(content, last, groupBody);
                groups.add(group);
                addPageReset(group, last);
            }
            LinearLayout row = controlRow(spec[0], text.control(spec, 1), text.control(spec, 2), true);
            if ("bubbles".equals(spec[0]) || "facebook".equals(spec[0]) || Settings.TAB_BADGES.equals(spec[0]) || OwnFont.KEY.equals(spec[0])
                    || MessageLog.KEY.equals(spec[0]) || AutoReply.KEY.equals(spec[0]) || Settings.AVATAR_SHAPE.equals(spec[0])
                    || QuietCalls.KEY.equals(spec[0]) || HomeHeader.KEY.equals(spec[0]) || ChatHiding.KEY.equals(spec[0])
                    || HiddenWords.KEY.equals(spec[0])
                    || TabIcons.KEY.equals(spec[0]) || OwnChatSounds.KEY.equals(spec[0]) || ChatsBackground.KEY.equals(spec[0])
                    || MessageActions.KEY.equals(spec[0]) || ChatMenuItems.KEY.equals(spec[0]) || ProfileMenu.KEY.equals(spec[0]) || CameraActivity.KEY.equals(spec[0])
                    || InvisibleButtons.KEY.equals(spec[0]) || QuietMode.KEY.equals(spec[0])
                    || StoryEye.OWNER.equals(spec[0]) || SpecialContacts.KEY.equals(spec[0]) || CallCaptions.KEY.equals(spec[0])
                    || MenuBlur.KEY.equals(spec[0]) || "hide_read_receipts".equals(spec[0]) || CallRecording.KEY.equals(spec[0])
                    || RefreshRate.KEY.equals(spec[0]) || ChatJump.KEY.equals(spec[0]) || SeeThroughTabBar.KEY.equals(spec[0])
                    || StoryRowSize.KEY.equals(spec[0]) || TabSwipe.KEY.equals(spec[0]) || "use_system_emoji".equals(spec[0])
                    || Settings.THIN_STORY_RINGS.equals(spec[0]) || ScheduledMessages.KEY.equals(spec[0]) || ChatFolders.KEY.equals(spec[0]) || LocalPins.KEY.equals(spec[0]) || BubbleCorners.SQUARE.equals(spec[0])
                    || ExactTime.KEY.equals(spec[0]) || MessageEffect.KEY.equals(spec[0]) || ChatTags.KEY.equals(spec[0])
                    || InstantGallery.KEY.equals(spec[0])
                    || ("allow_screenshot".equals(spec[0]) && Build.VERSION.SDK_INT >= 29)) {
                // Below the row, where TalkBack reaches them: the row's label column hides its descendants.
                LinearLayout wrapper = ui.column();
                ui.add(wrapper, row, 0);
                if ("bubbles".equals(spec[0])) addBubbleModes(wrapper);
                else if ("facebook".equals(spec[0])) ui.add(wrapper, controlRow(Settings.KEEP_FACEBOOK_PROFILE,
                    text.format("facebook_keep_profile"), text.format("facebook_keep_profile_help"), false), 8);
                else if (Settings.AVATAR_SHAPE.equals(spec[0])) ui.add(wrapper, controlRow(Settings.AVATAR_ROUNDED,
                    text.format(Settings.AVATAR_ROUNDED), text.format("avatar_shape_rounded_help"), false), 8);
                else if (CameraActivity.KEY.equals(spec[0])) ui.add(wrapper, controlRow(CameraActivity.ASK,
                    text.format(CameraActivity.ASK), text.format("system_camera_ask_help"), false), 8);
                else if (StoryEye.OWNER.equals(spec[0])) ui.add(wrapper, controlRow(StoryEye.KEY,
                    text.format(StoryEye.KEY), text.format("story_seen_button_help"), false), 8);
                else if ("allow_screenshot".equals(spec[0])) ui.add(wrapper, controlRow(ViewOnceSave.KEY,
                    text.format(ViewOnceSave.KEY), text.format("save_view_once_help"), false), 8);
                else if (MenuBlur.KEY.equals(spec[0])) ui.add(wrapper, controlRow(FloatingMenu.KEY,
                    text.format(FloatingMenu.KEY), text.format("floating_menu_help"), false), 8);
                else if ("hide_read_receipts".equals(spec[0])) {
                    ui.add(wrapper, controlRow(Settings.HIDE_DELIVERED, text.format(Settings.HIDE_DELIVERED), text.format("hide_delivered_help"), false), 8);
                    // #365: whether a reply, and a reaction, lets the held Seen go out.
                    ui.add(wrapper, controlRow(Settings.KEEP_SEEN_REPLY, text.format(Settings.KEEP_SEEN_REPLY), text.format("keep_seen_on_reply_help"), false), 8);
                    ui.add(wrapper, controlRow(Settings.KEEP_SEEN_REACT, text.format(Settings.KEEP_SEEN_REACT), text.format("keep_seen_on_react_help"), false), 8);
                    // Which chats it keeps unseen, with the chats to pick under it.
                    readReceiptChats.addTo(wrapper);
                    addReadReceiptChats(wrapper);
                }
                else if (ChatJump.KEY.equals(spec[0])) ui.add(wrapper, controlRow(ChatJump.PAGES,
                    text.format(ChatJump.PAGES), text.format("chat_page_buttons_help"), false), 8);
                else if (LocalPins.KEY.equals(spec[0])) ui.add(wrapper, controlRow(LocalPins.SORT,
                    text.format(LocalPins.SORT), text.format("pinned_chats_by_activity_help"), false), 8);
                else if (ExactTime.KEY.equals(spec[0])) ui.add(wrapper, controlRow(ExactTime.FULL,
                    text.format(ExactTime.FULL), text.format("exact_time_full_help"), false), 8);
                else if (InstantGallery.KEY.equals(spec[0])) ui.add(wrapper, controlRow(InstantGalleryButton.KEY,
                    text.format(InstantGalleryButton.KEY), text.format("instant_gallery_button_help"), false), 8);
                else if (Settings.TAB_BADGES.equals(spec[0])) {
                    for (String keep : Settings.KEEP_BADGES.values()) ui.add(wrapper, controlRow(keep, text.format(keep), "", false), 8);
                }
                else if (QuietCalls.KEY.equals(spec[0])) addQuietCallChats(wrapper);
                else if (QuietMode.KEY.equals(spec[0])) quietMode.addTo(wrapper,
                    controlRow(QuietMode.DAILY, text.format(QuietMode.DAILY), text.format("quiet_mode_daily_help"), false));
                else if (ChatHiding.KEY.equals(spec[0])) addHiddenChats(wrapper);
                else if (SpecialContacts.KEY.equals(spec[0])) specialContacts.addTo(wrapper);
                else if (ScheduledMessages.KEY.equals(spec[0])) scheduledMessages.addTo(wrapper);
                else if (ChatFolders.KEY.equals(spec[0])) {
                    ui.add(wrapper, controlRow(FolderChips.KEY, text.format(FolderChips.KEY), text.format("chat_folder_chips_help"), false), 8);
                    chatFolders.addTo(wrapper);
                }
                else if (ChatTags.KEY.equals(spec[0])) {
                    ui.add(wrapper, controlRow(ChatTags.IN_PLACE, text.format(ChatTags.IN_PLACE), text.format("chat_tags_in_place_help"), false), 8);
                    ui.add(wrapper, controlRow(ChatTags.AS_FOLDERS, text.format(ChatTags.AS_FOLDERS), text.format("chat_tags_folders_help"), false), 8);
                    chatTags.addTo(wrapper);
                }
                else if (OwnFont.KEY.equals(spec[0])) fontFile.addTo(wrapper);
                else if (HomeHeader.KEY.equals(spec[0])) {
                    homeHeader.addTo(wrapper);
                    ui.add(wrapper, controlRow(HomeHeader.CENTER, text.format(HomeHeader.CENTER), text.format("home_header_center_help"), false), 8);
                    homeHeader.addColors(wrapper);
                }
                else if (HiddenWords.KEY.equals(spec[0])) hiddenWords.addTo(wrapper);
                else if (TabIcons.KEY.equals(spec[0])) tabIcons.addTo(wrapper);
                else if (ChatsBackground.KEY.equals(spec[0])) chatsBackground.addTo(wrapper);
                else if (OwnChatSounds.KEY.equals(spec[0])) ownChatSounds.addTo(wrapper);
                else if (MessageActions.KEY.equals(spec[0])) messageActions.addTo(wrapper);
                else if (ChatMenuItems.KEY.equals(spec[0])) chatMenuItems.addTo(wrapper);
                else if (ProfileMenu.KEY.equals(spec[0])) profileMenuItems.addTo(wrapper);
                else if (InvisibleButtons.KEY.equals(spec[0])) {
                    ui.add(wrapper, controlRow(InvisibleButtonsPick.KEY, text.format(InvisibleButtonsPick.KEY),
                        text.format("invisible_buttons_pick_help"), false), 8);
                    invisibleButtons.addTo(wrapper);
                }
                else if (RefreshRate.KEY.equals(spec[0])) refreshRates.addTo(wrapper);
                else if (SeeThroughTabBar.KEY.equals(spec[0])) seeThroughLevels.addTo(wrapper);
                else if (StoryRowSize.KEY.equals(spec[0])) storyRowSizes.addTo(wrapper);
                else if (MessageEffect.KEY.equals(spec[0])) messageEffects.addTo(wrapper);
                else if (Settings.THIN_STORY_RINGS.equals(spec[0])) thinRingWidths.addTo(wrapper);
                else if (BubbleCorners.SQUARE.equals(spec[0])) bubbleCorners.addTo(wrapper);
                else if ("use_system_emoji".equals(spec[0])) emojiFont.addTo(wrapper);
                else if (TabSwipe.KEY.equals(spec[0])) {
                    ui.add(wrapper, controlRow(TabFollow.KEY, text.format(TabFollow.KEY), text.format("tab_swipe_follow_help"), false), 8);
                    ui.add(wrapper, controlRow(TabSlide.KEY, text.format(TabSlide.KEY), text.format("tab_bar_slide_help"), false), 8);
                }
                else if (CallRecording.KEY.equals(spec[0])) {
                    callRecording.addScopeTo(wrapper);
                    addRecordCallChats(wrapper);
                    callRecording.addFolderTo(wrapper);
                    callRecording.addFormatTo(wrapper);
                    callRecording.addBitrateTo(wrapper);
                    callRecording.addTracksTo(wrapper);
                    callRecording.addKeepTo(wrapper);
                    ui.add(wrapper, controlRow(CallRecordings.NOTIFY, text.format(CallRecordings.NOTIFY),
                        text.format("call_recording_notify_help"), false), 8);
                    ui.add(wrapper, controlRow(CallRecordings.HIDE_BUTTONS, text.format(CallRecordings.HIDE_BUTTONS),
                        text.format("call_recording_hide_buttons_help"), false), 8);
                    ui.add(wrapper, controlRow(CallRecordings.FOLD_BUTTONS, text.format(CallRecordings.FOLD_BUTTONS),
                        text.format("call_recording_fold_buttons_help"), false), 8);
                    ui.add(wrapper, controlRow(CallRecordings.VIDEO, text.format(CallRecordings.VIDEO),
                        text.format("call_recording_video_help"), false), 8);
                    callRecording.addVideoQualityTo(wrapper);
                    ui.add(wrapper, controlRow(CallRecordings.HEVC, text.format(CallRecordings.HEVC),
                        text.format("call_recording_video_hevc_help"), false), 8);
                    ui.add(wrapper, controlRow(CallRecordings.LISTS, text.format(CallRecordings.LISTS),
                        text.format("call_recording_lists_help"), false), 8);
                    Button seeRecordings = ui.button(text.get("call_recording_see_all"));
                    seeRecordings.setTag("call_recording_see_all");
                    seeRecordings.setOnClickListener(view -> recordingsSheet.showAll());
                    ui.add(wrapper, seeRecordings, 8);
                }
                else if (CallCaptions.KEY.equals(spec[0])) {
                    callCaptions.addTo(wrapper);
                    ui.add(wrapper, controlRow(CallCaptions.SPEAK, text.format(CallCaptions.SPEAK), text.format("call_captions_speak_help"), false), 8);
                    ui.add(wrapper, controlRow(CallCaptions.DUCK, text.format(CallCaptions.DUCK), text.format("call_captions_duck_help"), false), 8);
                }
                else if (AutoReply.KEY.equals(spec[0])) {
                    autoReplies.addAutoReplyActions(wrapper);
                    autoReplyPicks.addTo(wrapper);
                    autoReplyWaits.addTo(wrapper);
                    addAutoReplyChats(wrapper);
                }
                else {
                    messageLog.addMessageLogActions(wrapper);
                    ui.add(wrapper, controlRow(MessageLogButton.KEY, text.format(MessageLogButton.KEY), text.format("message_log_button_help"), false), 8);
                    if (Settings.installed.contains("menu_row")) ui.add(wrapper, controlRow(MessageLogButton.MENU_KEY,
                        text.format(MessageLogButton.MENU_KEY), text.format("message_log_menu_row_help"), false), 8);
                    ui.add(wrapper, controlRow(MessageLogButton.CHAT_KEY, text.format(MessageLogButton.CHAT_KEY),
                        text.format("message_log_chat_row_help"), false), 8);
                    ui.add(wrapper, controlRow(QuietChats.KEY, text.format(QuietChats.KEY), text.format("message_log_quiet_chats_help"), false), 8);
                    ui.add(wrapper, controlRow(MessageLogSent.KEY, text.format(MessageLogSent.KEY), text.format("message_log_own_help"), false), 8);
                    ui.add(wrapper, controlRow(MessageLog.KEEP_PHOTOS, text.format(MessageLog.KEEP_PHOTOS),
                        text.format("message_log_keep_photos_help"), false), 8);
                    ui.add(wrapper, controlRow(MessageLog.KEEP_VIDEOS, text.format(MessageLog.KEEP_VIDEOS),
                        text.format("message_log_keep_videos_help"), false), 8);
                    ui.add(wrapper, controlRow(MessageLog.KEEP_VOICE, text.format(MessageLog.KEEP_VOICE),
                        text.format("message_log_keep_voice_help"), false), 8);
                    if (Build.VERSION.SDK_INT >= 29) ui.add(wrapper, controlRow(MessageLog.SAVE_EXPIRING,
                        text.format(MessageLog.SAVE_EXPIRING), text.format("message_log_save_expiring_help"), false), 8);
                }
                // The wrapper takes the row's side padding, so the row's extras line up with its name.
                row.setPadding(0, row.getPaddingTop(), 0, row.getPaddingBottom());
                wrapper.setPadding(ui.dp(SettingsUi.CARD_TEXT - 1), 0, ui.dp(SettingsUi.CARD_TEXT - 1), ui.dp(12));
                row = wrapper;
            }
            row.setTag(spec[3]);
            ui.add(groupBody, row, 0);
            controlRows.add(row);
            installedControls.add(spec);
        }
        if (installedControls.isEmpty()) {
            // Nothing to search; the status line explains how to add controls.
            search.setVisibility(View.GONE);
        }
        emptyState = ui.panel();
        emptyState.setTag("empty_state");
        TextView emptyTitle = ui.title(text.get("empty_title"), 18);
        emptyTitle.setTag("empty_title");
        ui.add(emptyState, emptyTitle, 0);
        ui.add(emptyState, ui.text(text.get("empty_help"), 14, ui.muted, false), 10);
        Button clearSearch = ui.button(text.get("clear"));
        clearSearch.setTag("clear_filters");
        clearSearch.setOnClickListener(view -> {
            search.setText("");
            filterControls("");
        });
        ui.add(emptyState, clearSearch, 16);
        ui.add(content, emptyState, 20);
        search.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) { filterControls(s.toString()); }
            @Override public void afterTextChanged(Editable value) { }
        });
    }

    /** Only chosen chats, then a switch for each chat that called lately, under its name. */
    private void addQuietCallChats(LinearLayout content) {
        ui.add(content, controlRow(QuietCalls.CHOSEN_ONLY, text.format(QuietCalls.CHOSEN_ONLY),
            text.format("quiet_calls_chosen_help"), false), 8);
        quietCallers = ui.column();
        quietCallers.setTag("quiet_calls_recent_list");
        ui.add(content, quietCallers, 0);
        fillQuietCallers();
    }

    /** Filled again on every return, so a chat that called while settings sat behind Messenger shows up here too. */
    private void fillQuietCallers() {
        switches.removeAll(quietCallerSwitches);
        quietCallerSwitches.clear();
        quietCallers.removeAllViews();
        List<String[]> chats = QuietCalls.recent();
        if (chats.isEmpty()) {
            TextView none = ui.text(text.get("quiet_calls_recent_empty"), 13, ui.muted, false);
            none.setTag("quiet_calls_recent_empty");
            ui.add(quietCallers, none, 8);
        }
        for (String[] chat : chats) {
            int before = switches.size();
            ui.add(quietCallers, controlRow(QuietCalls.CHAT_PREFIX + chat[0], chat[1], "", false), 8);
            quietCallerSwitches.addAll(switches.subList(before, switches.size()));
        }
    }

    /** The chats Auto reply may answer: a switch for each chat that wrote lately, under its name (#332). */
    private void addAutoReplyChats(LinearLayout content) {
        ui.add(content, ui.text(text.get("auto_reply_chats_title"), 14, ui.text, true), 4);
        ui.add(content, ui.text(text.get("auto_reply_chats_help"), 13, ui.muted, false), 4);
        autoReplyChats = ui.column();
        autoReplyChats.setTag("auto_reply_chats_list");
        ui.add(content, autoReplyChats, 0);
        fillAutoReplyChats();
    }

    /** Filled again on every return, so a chat that wrote while settings sat behind Messenger shows up here too. */
    private void fillAutoReplyChats() {
        switches.removeAll(autoReplyChatSwitches);
        autoReplyChatSwitches.clear();
        autoReplyChats.removeAllViews();
        List<String[]> chats = AutoReply.recent(Settings.preferences);
        if (chats.isEmpty()) {
            TextView none = ui.text(text.get("auto_reply_chats_empty"), 13, ui.muted, false);
            none.setTag("auto_reply_chats_empty");
            ui.add(autoReplyChats, none, 8);
        }
        for (String[] chat : chats) {
            int before = switches.size();
            ui.add(autoReplyChats, controlRow(AutoReply.CHAT_PREFIX + chat[0], chat[1], "", false), 8);
            autoReplyChatSwitches.addAll(switches.subList(before, switches.size()));
        }
    }

    /** A switch for each chat that called lately, shown only while Only chosen chats is the scope picked (#193). */
    private void addRecordCallChats(LinearLayout content) {
        recordCallers = ui.column();
        recordCallers.setTag("call_recording_recent_list");
        ui.add(content, recordCallers, 0);
        fillRecordCallers();
    }

    /** Filled again on every return, so a chat that called while settings sat behind Messenger shows up here too. */
    void fillRecordCallers() {
        if (recordCallers == null) return;
        switches.removeAll(recordCallerSwitches);
        recordCallerSwitches.clear();
        recordCallers.removeAllViews();
        if (!CallRecordings.CHOSEN.equals(CallRecordings.scope())) {
            recordCallers.setVisibility(View.GONE);
            return;
        }
        recordCallers.setVisibility(View.VISIBLE);
        List<String[]> chats = QuietCalls.recent();
        if (chats.isEmpty()) {
            TextView none = ui.text(text.get("call_recording_recent_empty"), 13, ui.muted, false);
            none.setTag("call_recording_recent_empty");
            ui.add(recordCallers, none, 8);
        }
        for (String[] chat : chats) {
            int before = switches.size();
            ui.add(recordCallers, controlRow(CallRecordings.CHAT_PREFIX + chat[0], chat[1], "", false), 8);
            recordCallerSwitches.addAll(switches.subList(before, switches.size()));
        }
    }

    /** A switch for each chat the chat list showed lately, shown only while the scope picked is one that picks chats. */
    private void addReadReceiptChats(LinearLayout content) {
        seenChats = ui.column();
        seenChats.setTag("hide_read_receipts_chats_list");
        ui.add(content, seenChats, 0);
        fillReadReceiptChats();
    }

    /** Filled again on every return, so a chat the list showed while settings sat behind Messenger shows up here too. */
    void fillReadReceiptChats() {
        if (seenChats == null) return;
        switches.removeAll(seenChatSwitches);
        seenChatSwitches.clear();
        seenChats.removeAllViews();
        if (ReadReceiptChats.ALL.equals(ReadReceiptChats.scope())) {
            seenChats.setVisibility(View.GONE);
            return;
        }
        seenChats.setVisibility(View.VISIBLE);
        List<String[]> chats = ReadReceiptChats.recent();
        if (chats.isEmpty()) {
            // The list comes from the chat list's hook, which a build without Hide chosen chats or Special contacts lacks.
            String none = ChatHiding.readsChatList() ? "hide_read_receipts_chats_empty" : "hide_read_receipts_chats_unlisted";
            TextView line = ui.text(text.get(none), 13, ui.muted, false);
            line.setTag(none);
            ui.add(seenChats, line, 8);
        }
        for (String[] chat : chats) {
            int before = switches.size();
            ui.add(seenChats, controlRow(ReadReceiptChats.CHAT_PREFIX + chat[0], chat[1], "", false), 8);
            seenChatSwitches.addAll(switches.subList(before, switches.size()));
        }
    }

    /** This account's hidden chats, each under its name with Unhide, or a line saying where they'll show up. */
    private void addHiddenChats(LinearLayout content) {
        hiddenChats = ui.column();
        hiddenChats.setTag("hidden_chats_list");
        ui.add(content, hiddenChats, 0);
        fillHiddenChats();
    }

    /** Filled again on every return, so a chat hidden while settings sat behind the chat list shows up here too. */
    private void fillHiddenChats() {
        LinearLayout content = hiddenChats;
        content.removeAllViews();
        TextView none = ui.text(text.get("hidden_chats_empty"), 13, ui.muted, false);
        none.setTag("hidden_chats_empty");
        ui.add(content, none, 8);
        List<String[]> chats = ChatHiding.chosen();
        none.setVisibility(chats.isEmpty() ? View.VISIBLE : View.GONE);
        for (String[] chat : chats) {
            LinearLayout row = ui.row();
            if (ui.largeText) row.setOrientation(LinearLayout.VERTICAL);
            String name = chat[1].isEmpty() ? text.get("hidden_chats_unnamed") : chat[1];
            row.addView(ui.text(name, 15, ui.text, false), new LinearLayout.LayoutParams(ui.largeText ? -1 : 0, -2, ui.largeText ? 0 : 1));
            Button unhide = ui.button(text.get("hidden_chats_unhide"));
            unhide.setTag("hidden_chats_unhide_" + chat[0]);
            unhide.setContentDescription(text.get("hidden_chats_unhide") + ", " + name);
            unhide.setOnClickListener(view -> {
                ChatHiding.unhide(chat[0]);
                content.removeView(row);
                if (ChatHiding.chosen().isEmpty()) none.setVisibility(View.VISIBLE);
                feedback(text.get("hidden_chats_shown"), Toast.LENGTH_SHORT);
            });
            row.addView(unhide, new LinearLayout.LayoutParams(ui.largeText ? -1 : -2, -2));
            ui.add(content, row, 8);
        }
    }

    /** Turns a control on the way a tap on its own switch would, for a row under it that can't work with it off. */
    void turnOn(String key) {
        Switch control = getWindow().getDecorView().findViewWithTag(key);
        if (control != null && !control.isChecked()) control.performClick();
    }

    /** One choice of a RadioGroup, in the page's colors. */
    RadioButton radio(String tag, String label) {
        RadioButton choice = new RadioButton(this);
        choice.setId(View.generateViewId());
        choice.setTag(tag);
        choice.setText(label);
        choice.setTextColor(new android.content.res.ColorStateList(
            new int[][] {{-android.R.attr.state_enabled}, {}}, new int[] {ui.muted, ui.text}));
        choice.setTextSize(16);
        choice.setMinHeight(ui.dp(48));
        choice.setPadding(ui.dp(8), ui.dp(8), ui.dp(8), ui.dp(8));
        choice.setButtonTintList(new android.content.res.ColorStateList(
            new int[][] {{-android.R.attr.state_enabled}, {android.R.attr.state_checked}, {}}, new int[] {ui.outline, ui.accent, ui.muted}));
        choice.setBackground(ui.choice(8));
        return choice;
    }

    private void addBubbleModes(LinearLayout content) {
        RadioGroup modes = new RadioGroup(this);
        modes.setOrientation(LinearLayout.VERTICAL);
        for (String mode : new String[] {"stock", "chat_heads", "native"}) {
            RadioButton choice = radio("bubble_" + mode, text.get("bubble_" + mode));
            choice.setChecked(mode.equals(Settings.selectedBubbleMode()));
            choice.setEnabled(Settings.available("bubbles") || "stock".equals(mode));
            choice.setOnClickListener(view -> {
                Settings.preferences.edit().putBoolean("bubbles", !"stock".equals(mode))
                    .putBoolean(Settings.BUBBLE_CHAT_HEADS, "chat_heads".equals(mode)).apply();
                refreshChoices();
                feedback(text.get("bubble_changed", text.base("bubble_" + mode)), Toast.LENGTH_SHORT);
            });
            modes.addView(choice, new RadioGroup.LayoutParams(-1, -2));
            bubbleModes.add(choice);
        }
        ui.add(content, modes, 8);
        // An unavailable bundle already says so in the row's description.
        if (Settings.available("bubbles")) ui.add(content, ui.text(text.get("bubble_help"), 13, ui.muted, false), 8);
        batteryUse = ui.button(batteryLabel());
        batteryUse.setTag("bubble_battery");
        batteryUse.setOnClickListener(view -> openBatterySettings());
        ui.add(content, batteryUse, 8);
        if (Build.VERSION.SDK_INT >= 30) {
            Button permissions = ui.button(text.get("bubble_permissions"));
            permissions.setTag("bubble_permissions");
            permissions.setOnClickListener(view -> openNotificationSettings(android.provider.Settings.ACTION_APP_NOTIFICATION_BUBBLE_SETTINGS));
            ui.add(content, permissions, 8);
        }
        Button notifications = ui.button(text.get("bubble_notifications"));
        notifications.setTag("bubble_notifications");
        notifications.setOnClickListener(view -> openNotificationSettings(android.provider.Settings.ACTION_APP_NOTIFICATION_SETTINGS));
        ui.add(content, notifications, 8);
        if (Build.VERSION.SDK_INT >= 30) {
            Button conversations = ui.button(text.get("bubble_conversations"));
            conversations.setTag("bubble_conversations");
            conversations.setOnClickListener(view -> openNotificationSettings("android.settings.CONVERSATION_SETTINGS"));
            ui.add(content, conversations, 8);
        }
    }

    private void openNotificationSettings(String action) {
        // The conversation action may be restricted or absent on a vendor phone.
        Intent intent = new Intent(action);
        if (!"android.settings.CONVERSATION_SETTINGS".equals(action))
            intent.putExtra(android.provider.Settings.EXTRA_APP_PACKAGE, getPackageName());
        // Samsung's settings homepage can otherwise reuse an unrelated screen for a new deep link.
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        try {
            if (getPackageManager().resolveActivity(intent, 0) == null) throw new android.content.ActivityNotFoundException();
            startActivity(intent);
        } catch (RuntimeException unavailable) {
            feedback(text.get("bubble_settings_missing"), Toast.LENGTH_LONG);
        }
    }

    private boolean unrestrictedBattery() {
        android.os.PowerManager power = getSystemService(android.os.PowerManager.class);
        return power != null && power.isIgnoringBatteryOptimizations(getPackageName());
    }

    private String batteryLabel() {
        return text.get(unrestrictedBattery() ? "bubble_battery_on" : "bubble_battery_off");
    }

    private void openBatterySettings() {
        // On Optimized battery Android refuses the chat head service whenever a message arrives while Messenger is
        // running in the background. Messenger holds the permission to ask for Unrestricted, and app info is where
        // someone turns it back.
        boolean ask = !unrestrictedBattery() && checkSelfPermission(
            android.Manifest.permission.REQUEST_IGNORE_BATTERY_OPTIMIZATIONS) == PackageManager.PERMISSION_GRANTED;
        String[] actions = ask
            ? new String[] {android.provider.Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS, android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS}
            : new String[] {android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS};
        for (String action : actions) {
            Intent intent = new Intent(action, android.net.Uri.parse("package:" + getPackageName()));
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            try {
                if (getPackageManager().resolveActivity(intent, 0) == null) continue;
                startActivity(intent);
                return;
            } catch (RuntimeException unavailable) {
                // The next route, or the note below.
            }
        }
        feedback(text.get("bubble_battery_missing"), Toast.LENGTH_LONG);
    }

    @SuppressWarnings("deprecation")
    private LinearLayout controlRow(String key, String title, String description, boolean divided) {
        boolean overlay = !"paused".equals(key) && !ui.largeText;
        // Light theme waits while the phone's dark mode decides, and keeps its choice for when that's off again.
        boolean available = Settings.available(key) && !(SettingsTheme.LIGHT.equals(key) && SettingsTheme.followsPhone());
        String reason = available ? "" : text.format(SettingsTheme.LIGHT.equals(key) ? "light_follows_phone"
            : CameraActivity.KEY.equals(key) ? "camera_unsupported"
            : GalleryPicker.KEY.equals(key) ? "gallery_unsupported"
            : LocalChatSearch.KEY.equals(key) ? "local_search_unsupported"
            : CallRecording.KEY.equals(key) ? "call_recording_unsupported"
            : CallCaptions.KEY.equals(key) || ChatTranslate.KEY.equals(key) ? "call_captions_unsupported"
            : ScheduledMessages.KEY.equals(key) ? "scheduled_messages_unsupported"
            : WAYS_IN.contains(key) ? wayReason(key)
            : "bubbles".equals(key) && Build.VERSION.SDK_INT >= 30 ? "bubble_unsupported" : "unavailable");
        LinearLayout row = ui.row();
        LinearLayout labels = ui.column();
        labels.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
        LinearLayout titleLine = ui.row();
        titleLine.setTag("title_line_" + key);
        // The name sits in the middle of the switch's height, so a row with nothing under its name has both on one line.
        titleLine.setGravity(Gravity.CENTER_VERTICAL);
        // As tall as the switch track beside it, so the description starts under the track.
        if (overlay) titleLine.setMinimumHeight(ui.dp(SettingsUi.TRACK_HEIGHT_DP));
        // HushGram's row type since its 2026-12-28 redesign: a 17 sp regular title over a 14 sp summary, both wrapping, an
        // unusable row's dimmed. With a "?", the name spans the line so the "?" ends it in a column beside the switch
        // (DescriptionInfo).
        TextView titleView = ui.text(text.display(title), SettingsUi.TITLE_SP, ui.text, false);
        titleView.setLineSpacing(0, 1);
        if (!available) titleView.setAlpha(0.38f);
        boolean fresh = dots != null && dots.fresh(key);
        if (fresh) dots.mark(titleView, key, ui.accent);
        titleLine.addView(titleView, new LinearLayout.LayoutParams(-2, -2));
        labels.addView(titleLine, new LinearLayout.LayoutParams(-1, -2));
        // An experimental switch says so behind its "?" (HushGram puts "Experimental." in the description) rather than in an
        // amber tag on its name.
        if (EXPERIMENTAL.contains(key)) description = description.isEmpty() ? text.format("experimental") + "."
            : text.format("experimental") + ". " + description;
        TextView summary = null;
        if (!description.isEmpty()) {
            summary = ui.text(text.display(description), SettingsUi.SUMMARY_SP, ui.muted, false);
            summary.setLineSpacing(0, 1);
            if (!available) summary.setAlpha(0.75f);
            ui.add(labels, summary, 4);
        }
        // HushGram's "?" (item 12): a category page's switch keeps what it does behind it (applyDescriptions). The App
        // group's pages keep theirs in sight, since they say how to find settings again, and get a "?" only for a picture.
        boolean category = !sectionOf(key).isEmpty();
        if (category && summary != null || Sketches.has(key)) {
            Object[] described = {titleView, category ? summary : null, key, text.display(title), text.display(description)};
            this.described.put(titleView, described);
            describe(described);
        }
        // #345: a switch that changes what Messenger tells Meta says so in the account notice's red, under its words, led
        // by the red !, and reads it out after them. Rows have no leading icon since the 2026-12-28 redesign.
        if (MetaSees.marked(key)) {
            TextView sees = MetaSees.line(ui, text.get("meta_sees"), available);
            sees.setTag("meta_sees_" + key);
            ui.add(labels, sees, 4);
            description = description.isEmpty() ? text.format("meta_sees") : description + " " + text.format("meta_sees");
        }
        // Why the switch is off limits, on its own line at full strength: dimmed with the summary it fell under 4.5:1.
        if (!available) {
            TextView why = ui.text(text.display(reason), SettingsUi.SUMMARY_SP, ui.muted, false);
            why.setTag("unavailable_" + key);
            why.setLineSpacing(0, 1);
            ui.add(labels, why, 4);
            description = description.isEmpty() ? reason : description + " " + reason;
        }
        // A switch records a use only when Messenger reaches its screen or event, so an off switch shows nothing.
        // A failure newer than the last use means the switch isn't doing its job, so that shows instead.
        TextView activeLabel = null;
        if (divided) {
            activeLabel = ui.text("", SettingsUi.SUMMARY_SP, ui.muted, false);
            activeLabel.setTag("active_" + key);
            activityLabels.put(key, activeLabel);
            ui.add(labels, activeLabel, 4);
        }
        LinearLayout.LayoutParams labelSpace = new LinearLayout.LayoutParams(overlay ? -1 : 0, -2, overlay ? 0 : 1);
        // Over the switch's end of the row, every line keeps the switch's width and 8 dp clear of it, so a long second line
        // never runs under it. A margin, since relative padding set before the row is attached stays on the right in a
        // mirrored layout.
        if (overlay) labelSpace.setMarginEnd(ui.dp(SettingsUi.TRACK_WIDTH_DP + 8));
        row.addView(labels, labelSpace);
        Switch control = ui.toggle(key, text.display(title), text.display((fresh ? text.format("new_setting") + ". " : "")
            + description), Settings.preferences.getBoolean(key, false));
        LinearLayout.LayoutParams switchParams = new LinearLayout.LayoutParams(ui.dp(SettingsUi.TRACK_WIDTH_DP), -2);
        // Normal-size App descriptions span the panel. Large text reserves a separate switch column.
        switchParams.setMarginStart(ui.dp(overlay ? -SettingsUi.TRACK_WIDTH_DP : 12));
        if (overlay) {
            row.setGravity(Gravity.TOP);
            control.setGravity(Gravity.TOP | Gravity.CENTER_HORIZONTAL);
        }
        row.addView(control, switchParams);
        switches.add(control);
        if (divided) {
            switchDescriptions.put(control, control.getContentDescription());
            refreshStatus(control);
        }
        control.setEnabled(available);
        control.setOnCheckedChangeListener((button, checked) -> {
            refreshStatus(control);
            if (binding) return;
            if ("paused".equals(key) && !checked && CrashGuard.isSafeMode() && !CrashGuard.clearSafeMode()) {
                refreshChoices();
                feedback(text.get("safe_mode_save_failed"), Toast.LENGTH_LONG);
                return;
            }
            Settings.preferences.edit().putBoolean(key, checked).apply();
            refreshChoices();
            feedback("paused".equals(key) ? text.get(checked ? "changes_paused" : "changes_resumed")
                : text.get(checked ? "choice_on" : "choice_off", title), Toast.LENGTH_SHORT);
            if ("hide_drawer_icon".equals(key)) applyDrawerIcon(this, checked);
            // This screen hides or gives back its own status bar now. Messenger's screens follow as they come back.
            if (StatusBar.KEY.equals(key) || "paused".equals(key)) StatusBar.screenShown(this);
            // Another app's share sheet reads the Your story target as it opens, so it follows the switch and Pause now.
            if (Settings.SHARE_STORY.equals(key) || "paused".equals(key)) Settings.syncStoryShareTarget(this);
            // The icon shortcuts follow their switch now, and stand in when another way in goes while they're hidden.
            if (Settings.HIDE_ICON_SHORTCUTS.equals(key) || (Settings.HIDE_LOGO_PRESS.equals(key) || "hide_drawer_icon".equals(key))
                    && Settings.preferences.getBoolean(Settings.HIDE_ICON_SHORTCUTS, false)) HostScreens.refreshShortcuts(this, () -> runOnUiThread(() -> {
                // Hide the Menu row asks whether Patch controls is published, which is known only now.
                if (!isFinishing() && !isDestroyed()) refreshChoices();
            }));
        });
        row.setOnClickListener(view -> { if (control.isEnabled()) control.toggle(); });
        row.setEnabled(available);
        row.setFocusable(false);
        control.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        row.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_YES);
        row.setScreenReaderFocusable(true);
        row.setAccessibilityDelegate(new View.AccessibilityDelegate() {
            @Override public void onInitializeAccessibilityNodeInfo(View host, AccessibilityNodeInfo info) {
                super.onInitializeAccessibilityNodeInfo(host, info);
                info.setClassName(Switch.class.getName());
                info.setCheckable(true);
                info.setChecked(control.isChecked());
                info.setEnabled(control.isEnabled());
                info.setContentDescription(control.getContentDescription());
                if (Build.VERSION.SDK_INT >= 30) {
                    AccessibilityNodeInfo switchInfo = control.createAccessibilityNodeInfo();
                    info.setStateDescription(switchInfo.getStateDescription());
                    switchInfo.recycle();
                }
            }
            @Override public void onInitializeAccessibilityEvent(View host, AccessibilityEvent event) {
                super.onInitializeAccessibilityEvent(host, event);
                event.setClassName(Switch.class.getName());
                event.setChecked(control.isChecked());
                event.setContentDescription(control.getContentDescription());
            }
            @Override public boolean performAccessibilityAction(View host, int action, Bundle arguments) {
                if (action == AccessibilityNodeInfo.ACTION_CLICK && !control.isEnabled()) return false;
                return super.performAccessibilityAction(host, action, arguments);
            }
        });
        // A group draws the lines between its controls, so a control's own buttons sit above the line, not below it. No
        // leading icon (HushGram's 2026-12-28 rows): the name starts 16 dp in from a section card's edge.
        row.setBackground(ui.interactive(0, 0, 6));
        // After the background, which would otherwise set the padding.
        int side = ui.dp(divided ? SettingsUi.CARD_TEXT - 1 : 0);
        row.setPadding(side, ui.dp(divided ? 10 : 0), side, ui.dp(divided ? 10 : 0));
        if (divided) row.setMinimumHeight(ui.dp(SettingsUi.ROW_MIN));
        return row;
    }

    /** The category [key]'s switch sits in, or "" for the App group's own rows. */
    static String sectionOf(String key) {
        // A switch under another one takes that one's section, derived from Settings.SUB_SWITCHES so new sub-switches can't drift.
        String owner = Settings.SUB_SWITCHES.get(key);
        String parent = owner != null ? owner
            : CallRecordings.NOTIFY.equals(key) || key.startsWith(CallRecordings.CHAT_PREFIX) ? CallRecording.KEY
            : key.startsWith(QuietCalls.CHAT_PREFIX) ? QuietCalls.KEY
            : key.startsWith(AutoReply.CHAT_PREFIX) ? AutoReply.KEY
            : key.startsWith(ReadReceiptChats.CHAT_PREFIX) ? ReadReceiptChats.KEY
            : key;
        for (String[] spec : CONTROLS) if (spec[0].equals(parent)) return spec[3];
        return "";
    }

    /** Each section's icon, for its rows that have none of their own. */
    static String sectionIcon(String section) {
        switch (section) {
            case "inbox": return SettingsIcons.CHATS;
            case "stories_notes": return SettingsIcons.STORIES;
            case "search": return SettingsIcons.SEARCH;
            case "chat_menu": return SettingsIcons.CHATS;
            case "chat_previews": return SettingsIcons.CHATS;
            case "navigation": return SettingsIcons.MENU;
            case "tab_bar": return SettingsIcons.TAB_BAR;
            case "stickers": return SettingsIcons.LIKE;
            case "conversations": return SettingsIcons.WRITING;
            case "business_chats": return SettingsIcons.MARKETPLACE;
            case "notifications": return SettingsIcons.NOTIFICATIONS;
            case "calls": return SettingsIcons.PHONE;
            case "photos_videos": return SettingsIcons.STORIES;
            case "voice_messages": return SettingsIcons.PLAYBACK;
            case "links_bubbles": return SettingsIcons.LINKS;
            case "privacy": return SettingsIcons.PRIVACY;
            case "tracking": return SettingsIcons.NETWORK;
            case "theme": return SettingsIcons.APPEARANCE;
            case "fonts_screen": return SettingsIcons.LAYOUT;
            case "quick_access": return SettingsIcons.OPENING;
            case "appearance": return SettingsIcons.MOON;
            case "about": return SettingsIcons.ABOUT;
            case "pause": return SettingsIcons.PAUSE;
            case "menu_tab": return SettingsIcons.MENU;
            case "choices": return SettingsIcons.STORAGE;
            default: return SettingsIcons.SETTINGS;
        }
    }

    private void refreshStatus(Switch control) {
        String key = (String) control.getTag();
        TextView label = activityLabels.get(key);
        if (label == null) return;
        long used = Settings.lastActive(key), failedAt = Settings.hookErrorAt(key);
        boolean paused = Settings.preferences.getBoolean("paused", false) || CrashGuard.isSafeMode();
        boolean failed = failedAt > 0 && failedAt >= used;
        // A control that keeps its first answer for the run says so until a restart, even with its switch now off.
        Boolean held = Settings.heldUntilRestart(key);
        String status = held != null ? text.get(("meta_ai".equals(key) ? "meta_ai_tab_pending_" : Settings.BOTTOM_TABS.contains(key) ? key + "_pending_"
                : "restart_pending_") + (held ? "off" : "on"))
            : paused ? text.get("changes_paused") : failed ? formatSince(failedAt, "error_now", "error_ago")
            : used == 0 ? text.get("keep_unsent".equals(key) ? "unsent_not_active" : "not_active") : formatSince(used, "active_now", "active_ago");
        if (!status.contentEquals(label.getText())) label.setText(status);
        label.setTextColor(held != null || (!paused && failed) ? ui.warning : !paused && used > 0 ? ui.accent : ui.muted);
        boolean shown = control.isChecked() || held != null;
        label.setVisibility(shown ? View.VISIBLE : View.GONE);
        // Hidden labels share the description exposed by the row's switch node.
        String description = switchDescriptions.get(control).toString() + (shown ? " " + status : "");
        if (!description.contentEquals(control.getContentDescription())) control.setContentDescription(description);
    }

    /** The App group's own pages: Quick access, the Menu tab's rows, Appearance, About, Your choices and Using your controls. */
    private void buildApp(LinearLayout content) {
        LinearLayout access = ui.panel();
        access.setPadding(ui.dp(12), ui.dp(14), ui.dp(12), ui.dp(14));
        // The Menu tab row is its own patch, recorded as menu_row only when it applied.
        boolean menuRow = Settings.installed.contains("menu_row");
        // A Root Mount install has no drawer entry to mention or hide.
        boolean hosted = HostScreens.hosted(this);
        boolean drawerAlias = false;
        if (!hosted) try {
            getPackageManager().getActivityInfo(new ComponentName(getPackageName(), DRAWER_ALIAS), PackageManager.MATCH_DISABLED_COMPONENTS);
            drawerAlias = true;
        } catch (PackageManager.NameNotFoundException | SecurityException unavailable) {
            // Some bundles have settings activities but omit the launcher alias.
        }
        accessHelpId = hosted ? "access_help_hosted" : drawerAlias ? "access_help" : "access_help_missing";
        accessHelpMenuRow = menuRow;
        accessHelp = ui.text(accessHelpText(), 13, ui.muted, false);
        accessHelp.setTag("access_help");
        ui.add(access, accessHelp, 0);
        // Without the Menu row, a launcher that has no app shortcuts would leave no way back in.
        if (menuRow && drawerAlias && !hosted) {
            ui.rule(access, 12);
            ui.add(access, controlRow("hide_drawer_icon", text.format("hide_drawer_icon"), text.format("hide_drawer_icon_help"), false), 10);
        } else {
            TextView drawerHelp = ui.text(text.get(hosted ? "drawer_root" : !drawerAlias ? "drawer_missing" : "drawer_requires_menu"), 14, ui.muted, false);
            drawerHelp.setTag("drawer_help");
            ui.add(access, drawerHelp, 14);
        }
        wayControls.clear();
        wayBuilt.clear();
        // #22: the Menu row can go once another way back has proved it works here.
        if (menuRow) {
            ui.rule(access, 12);
            ui.add(access, wayControl("hide_menu_row"), 10);
        }
        // HushFacebook#146: every install has the icon shortcuts, and the logo's long press comes with the Menu row.
        ui.rule(access, 12);
        ui.add(access, wayControl(Settings.HIDE_ICON_SHORTCUTS), 10);
        if (Settings.logoOpensSettings()) {
            ui.rule(access, 12);
            ui.add(access, wayControl(Settings.HIDE_LOGO_PRESS), 10);
        }
        // A Root Mount install shows settings inside a stock screen, which never hears that it was left.
        if (!hosted) {
            ui.rule(access, 12);
            ui.add(access, controlRow(IN_RECENTS, text.format(IN_RECENTS), text.format(IN_RECENTS + "_help"), false), 10);
        }
        if (drawerAlias && !hosted) {
            // Amber, since uninstalling from there wipes Messenger's data along with the icon.
            TextView sharedInstall = ui.notice(text.get("shared_install_help"), true);
            sharedInstall.setTag("shared_install_help");
            ui.add(access, sharedInstall, 12);
        }
        section(content, "quick_access", access);
        // #189: the Menu tab's own rows, which only the Menu row patch reaches.
        if (menuRow) {
            LinearLayout menu = ui.panel();
            menu.setPadding(ui.dp(12), ui.dp(14), ui.dp(12), ui.dp(14));
            ui.add(menu, ui.text(text.get("menu_rows_help"), 13, ui.muted, false), 0);
            menuRows.addTo(menu);
            ui.rule(menu, 12);
            if (LogOut.available()) {
                ui.add(menu, controlRow(MenuRows.LOG_OUT, text.format(MenuRows.LOG_OUT), text.format("menu_log_out_help"), false), 10);
            } else {
                TextView noLogOut = ui.text(text.get("log_out_unavailable"), 13, ui.muted, false);
                noLogOut.setTag("menu_log_out_unavailable");
                ui.add(menu, noLogOut, 10);
            }
            section(content, "menu_tab", menu);
        }
        LinearLayout appearance = ui.panel();
        appearance.setPadding(ui.dp(12), ui.dp(14), ui.dp(12), ui.dp(14));
        settingsLanguage.addTo(appearance);
        ui.rule(appearance, 10);
        ui.add(appearance, lightControl(), 10);
        // Under Light theme the way a switch sits under its control, since it decides for Light theme while it's on.
        ui.add(appearance, controlRow(SettingsTheme.FOLLOW_PHONE, text.format(SettingsTheme.FOLLOW_PHONE),
            text.format("follow_phone_theme_help"), false), 8);
        if (Settings.installed.contains("material_you")) {
            ui.rule(appearance, 10);
            ui.add(appearance, controlRow("material_you_black", text.format("material_you_black"), text.format("material_you_black_help"), false), 12);
            // Under Pure black dark mode, since it only works while that switch is on.
            ui.add(appearance, controlRow(MaterialYouTheme.BLACK_SURFACES_KEY, text.format(MaterialYouTheme.BLACK_SURFACES_KEY),
                text.format("material_you_black_surfaces_help"), false), 8);
            ui.rule(appearance, 10);
            ui.add(appearance, controlRow(MaterialYouTheme.LIGHT_KEY, text.format(MaterialYouTheme.LIGHT_KEY), text.format("material_you_light_help"), false), 12);
            ui.rule(appearance, 10);
            ui.add(appearance, controlRow(MaterialYouTheme.LIGHT_GRAYS_KEY, text.format(MaterialYouTheme.LIGHT_GRAYS_KEY),
                text.format("material_you_light_grays_help"), false), 12);
            ui.rule(appearance, 10);
            themeColors.addTo(appearance);
        }
        ui.rule(appearance, 10);
        ui.add(appearance, ui.text(text.get("theme_help"), 13, ui.muted, false), 12);
        section(content, "appearance", appearance);
        LinearLayout about = ui.panel();
        about.setPadding(ui.dp(12), ui.dp(14), ui.dp(12), ui.dp(14));
        // The version line the main page's header row carried, with the Messenger build it's for.
        TextView version = ui.text(SettingsHeader.versionLine(text, hostVersion()), 14, ui.text, false);
        version.setTag(SettingsHeader.VERSION);
        version.setPadding(0, ui.dp(3), 0, ui.dp(3));
        ui.add(about, version, 0);
        int art = ScreenArt.artDpi.applyAsInt(this), screen = getResources().getDisplayMetrics().densityDpi;
        if (ScreenArt.blurry(art, screen)) {
            TextView blurry = ui.text(text.get("screen_art_blurry", text.number(art), text.number(screen)), 13, ui.warning, false);
            blurry.setTag("screen_art_blurry");
            ui.add(about, blurry, 8);
        }
        ui.rule(about, 10);
        infoRow(about, text.get("installed"), text.number(installedControls.size()));
        // Update checks sit with the version they compare against.
        ui.rule(about, 10);
        ui.add(about, controlRow("check_updates", text.format("check_updates"), text.format("check_updates_help"), false), 4);
        updates.addTo(about);
        // The whole account warning the main page's card cut to one sentence, here whether or not Got it was tapped.
        ui.rule(about, 10);
        ui.add(about, RiskNotice.full(ui, text), 10);
        section(content, "about", about);
        updates.syncUpdateChoice(true);
        LinearLayout choices = ui.panel();
        choices.setPadding(ui.dp(12), ui.dp(14), ui.dp(12), ui.dp(14));
        Button copy = ui.button(text.get("copy"));
        copy.setTag("copy_setup");
        copy.setOnClickListener(view -> copySetup());
        ui.add(choices, copy, 0);
        ui.add(choices, ui.text(text.get("copy_help"), 13, ui.muted, false), 8);
        backup.addTo(choices);
        section(content, "choices", choices);
        // Words alone, with nothing to tap, so a grey note with no card or box (HushGram's ScreenColors.note): the lines in
        // the summary gray on the labels' inset, and "Missing a setting?" titled like a group label.
        LinearLayout usage = ui.column();
        usage.setTag("usage_note");
        usage.setPaddingRelative(ui.dp(CategoryRows.LABEL_START_DP), 0, ui.dp(CategoryRows.LABEL_START_DP), ui.dp(4));
        ui.add(usage, ui.text(text.get("save_help"), SettingsUi.SUMMARY_SP, ui.muted, false), 4);
        ui.add(usage, ui.text(text.get("pause_help"), SettingsUi.SUMMARY_SP, ui.muted, false), 10);
        ui.add(usage, ui.text(text.get("account_help"), SettingsUi.SUMMARY_SP, ui.muted, false), 10);
        ui.add(usage, ui.label(text.get("missing")), CategoryRows.LABEL_ABOVE_DP);
        ui.add(usage, ui.text(text.get("missing_help"), SettingsUi.SUMMARY_SP, ui.muted, false), CategoryRows.LABEL_BELOW_DP);
        section(content, "usage", usage);
        usage.setBackground(null);
    }

    /**
     * The main page's groups, after HushGram's CategoryGroups, in its order: Privacy, Content, Media and storage, Look and
     * App. A category this build doesn't have leaves its row out, and a group left empty goes too. A category added
     * later that no group names lands in Content.
     */
    static final String[][] HOME_GROUPS = {
        {"privacy", "privacy", "tracking"},
        {"group_content", "inbox", "stories_notes", "search", "conversations", "business_chats", "chat_menu", "chat_previews", "navigation", "notifications", "calls", "stickers", "links_bubbles"},
        {"group_media", "photos_videos", "voice_messages"},
        {"group_look", "theme", "fonts_screen", "tab_bar"},
        {"app", "pause", "quick_access", "menu_tab", "appearance", "about", "choices", "usage"},
    };

    /** The text id of a category's name: Pause's page is named for its switch. */
    static String titleId(String section) { return "pause".equals(section) ? "paused" : section; }

    /** The main page under Search: the groups of categories, then HushGram's rows at the bottom. */
    private void buildHome(LinearLayout content) {
        boolean rightToLeft = text.layoutDirection() == View.LAYOUT_DIRECTION_RTL;
        homeGroups = ui.column();
        homeGroups.setTag("home_groups");
        Set<String> grouped = new java.util.HashSet<>();
        for (String[] group : HOME_GROUPS) for (int i = 1; i < group.length; i++) grouped.add(group[i]);
        for (String[] group : HOME_GROUPS) {
            List<String> ids = new ArrayList<>();
            for (int i = 1; i < group.length; i++) if (sections.containsKey(group[i])) ids.add(group[i]);
            if ("group_content".equals(group[0])) for (String id : sections.keySet()) if (!grouped.contains(id)) ids.add(id);
            boolean app = "app".equals(group[0]);
            if (ids.isEmpty() && !app) continue;
            LinearLayout card = CategoryRows.card(ui, rightToLeft);
            card.setTag("home_card_" + group[0]);
            Map<String, String> names = new java.util.HashMap<>(), icons = new java.util.HashMap<>();
            for (String id : ids) {
                LinearLayout row = CategoryRows.row(ui, "category_" + id, sectionIcon(id), text.get(titleId(id)), true,
                    () -> showPage(id));
                categoryRows.put(id, row);
                card.addView(row, new LinearLayout.LayoutParams(-1, -2));
                names.put(id, text.get(titleId(id)));
                icons.put(id, sectionIcon(id));
            }
            if (app) addAppActions(card);
            TextView label = CategoryRows.label(ui, text.get(group[0]), "home_group_" + group[0]);
            homeGroups.addView(label, new LinearLayout.LayoutParams(-1, -2));
            // The same categories as tiles, for the grid switch. The App group's own rows stay on its card under them.
            LinearLayout grid = null;
            if (!ids.isEmpty()) {
                grid = CategoryGrid.build(ui, ids, names, icons, categoryTiles, this::showPage);
                grid.setTag("home_grid_" + group[0]);
                homeGroups.addView(grid, CategoryGrid.space(ui));
            }
            homeGroups.addView(card, new LinearLayout.LayoutParams(-1, -2));
            homeGroupParts.add(new View[] {label, grid, card});
        }
        content.addView(homeGroups, new LinearLayout.LayoutParams(-1, -2));

        homeBottom = ui.column();
        homeBottom.setTag("home_bottom");
        // Built when tapped, so the controls listed are the ones on right then.
        homeCard(rightToLeft, 22).addView(findable(explained(CategoryRows.row(ui, "report_problem", SettingsIcons.BUG, text.get("report"), true, () -> openPage(ProblemReport.issueUrl(reportFacts()))), "report"), "report", "bug crash issue feedback"),
            new LinearLayout.LayoutParams(-1, -2));
        // HushGram's list switch: every page's settings on the main page under their names, or a row for each category.
        viewCard = homeCard(rightToLeft, 22);
        viewToggle = CategoryRows.row(ui, "view_toggle", SettingsIcons.MENU, text.get("show_as_list"), false,
            this::flipSectionView);
        viewCard.addView(viewToggle, new LinearLayout.LayoutParams(-1, -2));
        // HushGram's grid switch: the categories as tiles, two to a line, or as rows.
        gridToggle = CategoryRows.row(ui, "view_grid", SettingsIcons.LAYOUT, text.get("show_as_grid"), false,
            this::flipGrid);
        viewCard.addView(gridToggle, new LinearLayout.LayoutParams(-1, -2));
        // HushGram's descriptions switch: what each switch does under its name, or behind a "?" beside it.
        descriptionsToggle = CategoryRows.row(ui, "descriptions_toggle", SettingsIcons.ABOUT, text.get("show_descriptions"), false, this::flipDescriptions);
        viewCard.addView(descriptionsToggle, new LinearLayout.LayoutParams(-1, -2));
        // #373: how long the dot after a new switch stays. A card of its own, since a search hides the view switches.
        homeCard(rightToLeft, 22).addView(findable(newRowMark.row(), NewRowMarkRow.ROW, "dot dots badge new update updates"),
            new LinearLayout.LayoutParams(-1, -2));
        // Copy and Paste, and Save to a file and Restore from a file (#430), the same as Your choices' buttons.
        LinearLayout backupCard = homeCard(rightToLeft, 22);
        backupCard.addView(findable(CategoryRows.row(ui, "home_export", SettingsIcons.EXPORT, text.get("export"),
            false, backup::exportChoices), "export", "backup copy save"), new LinearLayout.LayoutParams(-1, -2));
        backupCard.addView(findable(CategoryRows.row(ui, "home_import", SettingsIcons.DOWNLOADS, text.get("import_choices"), false, backup::importChoices), "import_choices", "backup paste restore"), new LinearLayout.LayoutParams(-1, -2));
        backupCard.addView(findable(CategoryRows.row(ui, "home_save_file", SettingsIcons.STORAGE, text.get("save_choices_file"), false, backup::saveFile), "save_choices_file", "backup file export save json zip"),
            new LinearLayout.LayoutParams(-1, -2));
        backupCard.addView(findable(CategoryRows.row(ui, "home_read_file", SettingsIcons.STORAGE, text.get("read_choices_file"), false, backup::readFile), "read_choices_file", "backup file import restore load json zip"),
            new LinearLayout.LayoutParams(-1, -2));
        // "If your account gets suspended" opens in place, with its chevron turned down.
        LinearLayout suspendedCard = homeCard(rightToLeft, 22);
        LinearLayout suspended = CategoryRows.row(ui, RiskNotice.SUSPENDED, SettingsIcons.BLOCK, text.get("suspended"), true, this::toggleSuspended);
        suspendedCard.addView(findable(suspended, "suspended", "banned ban blocked disabled account"), new LinearLayout.LayoutParams(-1, -2));
        // TalkBack says expanded or collapsed from the action it's offered.
        suspended.setAccessibilityDelegate(new View.AccessibilityDelegate() {
            @Override public void onInitializeAccessibilityNodeInfo(View host, android.view.accessibility.AccessibilityNodeInfo info) {
                super.onInitializeAccessibilityNodeInfo(host, info);
                info.setClassName(Button.class.getName());
                info.addAction(suspendedSteps.getVisibility() == View.VISIBLE
                    ? android.view.accessibility.AccessibilityNodeInfo.AccessibilityAction.ACTION_COLLAPSE
                    : android.view.accessibility.AccessibilityNodeInfo.AccessibilityAction.ACTION_EXPAND);
            }
            @Override public boolean performAccessibilityAction(View host, int action, Bundle args) {
                if (action == android.view.accessibility.AccessibilityNodeInfo.ACTION_EXPAND
                        || action == android.view.accessibility.AccessibilityNodeInfo.ACTION_COLLAPSE) {
                    if ((action == android.view.accessibility.AccessibilityNodeInfo.ACTION_EXPAND) != (suspendedSteps.getVisibility() == View.VISIBLE))
                        toggleSuspended();
                    return true;
                }
                return super.performAccessibilityAction(host, action, args);
            }
        });
        suspendedSteps = RiskNotice.steps(ui, text, () -> openPage(RiskNotice.HELP_PAGE));
        suspendedSteps.setVisibility(View.GONE);
        suspendedCard.addView(suspendedSteps, new LinearLayout.LayoutParams(-1, -2));
        paintSuspended();
        homeCard(rightToLeft, 22).addView(findable(CategoryRows.row(ui, "support", SettingsIcons.LIKE, text.get("support"),
            true, () -> openPage(SUPPORT_PAGE)), "support", "coffee donate donation ko-fi kofi tip"), new LinearLayout.LayoutParams(-1, -2));
        TextView credits = ui.text(text.get("credits"), 12, ui.muted, false);
        credits.setPaddingRelative(ui.dp(CategoryRows.LABEL_START_DP), 0, ui.dp(CategoryRows.LABEL_START_DP), 0);
        ui.add(homeBottom, credits, 20);
        TextView independent = ui.text(text.get("independent"), 12, ui.muted, false);
        independent.setPaddingRelative(ui.dp(CategoryRows.LABEL_START_DP), 0, ui.dp(CategoryRows.LABEL_START_DP), 0);
        ui.add(homeBottom, independent, 12);
        content.addView(homeBottom, new LinearLayout.LayoutParams(-1, -2));
    }

    /**
     * Puts what [row] does, text [id]'s "_help", behind a "?" at the end of its name's line and in what TalkBack reads, for
     * a row that acts (HushGram's Row.explained): the name alone shows, so the rows under the categories read as a list.
     */
    private LinearLayout explained(LinearLayout row, String id) {
        String help = text.get(id + "_help");
        CategoryRows.help(ui, row, () -> showHelp(id, text.get(id), help));
        row.setContentDescription(text.get(id) + ". " + help);
        return row;
    }

    /** A new card at the main page's bottom, [top] dp under the one before. */
    private LinearLayout homeCard(boolean rightToLeft, int top) {
        LinearLayout card = CategoryRows.card(ui, rightToLeft);
        LinearLayout.LayoutParams space = new LinearLayout.LayoutParams(-1, -2);
        space.topMargin = ui.dp(top);
        homeBottom.addView(card, space);
        return card;
    }

    /**
     * The App group's rows that act rather than open a category: Messenger's App lock page (#256), Lock these settings
     * (#356), Log out (#88), Source and licenses, Open Messenger and Restart Messenger. One this build or phone can't use
     * says why under its name.
     */
    private void addAppActions(LinearLayout card) {
        // Messenger hides its Privacy and safety row on some accounts and phones while a lock already on keeps locking,
        // so this is the way back to its switch. A build without the page says where to look.
        LinearLayout appLock = CategoryRows.row(ui, "app_lock", SettingsIcons.LOCK, text.get("app_lock"), true,
            this::openAppLock);
        if (AppLock.available(this)) explained(appLock, "app_lock");
        else CategoryRows.unavailable(ui, appLock, text.get("app_lock_unavailable"));
        card.addView(findable(appLock, "app_lock", "pin password fingerprint"), new LinearLayout.LayoutParams(-1, -2));
        // #356: a PIN or password on these settings, apart from Messenger's App lock just above.
        settingsLock.addTo(card);
        findable(card.findViewWithTag(SettingsLockRow.ROW), SettingsLockRow.ROW, "pin password fingerprint");
        // Messenger's own Log out, no dialog in front of it. It acts on the spot, so it gets no chevron.
        LinearLayout logOut = CategoryRows.row(ui, "log_out", SettingsIcons.PERSON, text.get("log_out"), false,
            this::logOut);
        if (LogOut.available()) explained(logOut, "log_out");
        else CategoryRows.unavailable(ui, logOut, text.get("log_out_unavailable"));
        card.addView(findable(logOut, "log_out", "sign out account"), new LinearLayout.LayoutParams(-1, -2));
        // NOTICE itself, in the app, so Morphe's notice reaches whoever uses it with no page to load.
        card.addView(findable(CategoryRows.row(ui, "source_licenses", SettingsIcons.LICENSE, text.get("source"), true,
            this::showLicenses), "source", "licenses notice open source credits"), new LinearLayout.LayoutParams(-1, -2));
        card.addView(findable(CategoryRows.row(ui, "open_messenger", SettingsIcons.OPENING, text.get("open_messenger"), true, this::openMessenger), "open_messenger", ""), new LinearLayout.LayoutParams(-1, -2));
        card.addView(findable(CategoryRows.row(ui, "restart_messenger", SettingsIcons.TOOLS, text.get("restart"),
            false, () -> HostScreens.restartInto(this, page)), "restart", "reboot reload apply"), new LinearLayout.LayoutParams(-1, -2));
    }

    /**
     * Lets a search find one of the main page's own rows (the settings template's item 4: "coffee" finds Support) by its
     * name in this language and in English, and by [aliases].
     */
    private LinearLayout findable(LinearLayout row, String id, String aliases) {
        homeFinds.put(row, text.get(id) + " " + SettingsText.english(id) + " " + aliases);
        return row;
    }

    /**
     * The main page's own rows during a search: the ones it found, with the matching switches, wherever it was typed,
     * and none of the rest. Without a search the main page shows them all. Says whether a bottom row was found.
     */
    private boolean showFoundHomeRows() {
        for (View row : homeFinds.keySet()) row.setVisibility(!searching || homeFound.contains(row) ? View.VISIBLE : View.GONE);
        boolean any = false;
        for (int i = 0; i < homeBottom.getChildCount(); i++) {
            View child = homeBottom.getChildAt(i);
            boolean shown = !searching;
            // A card shows for a row it holds that was found; the view switches, credits and the rest wait for the search to end.
            if (searching && child != viewCard && child instanceof LinearLayout card)
                for (int j = 0; j < card.getChildCount() && !shown; j++) shown = homeFound.contains(card.getChildAt(j));
            child.setVisibility(shown ? View.VISIBLE : View.GONE);
            any |= shown;
        }
        // The long list puts the view switches back under Search when a search ends, outside this block, so they come
        // back here and not only while they sit in it.
        viewCard.setVisibility(searching ? View.GONE : View.VISIBLE);
        return any;
    }

    /** Got it: the notice goes at once and never comes back. */
    private void dismissRiskNotice() {
        RiskNotice.dismiss(Settings.preferences);
        if (riskNotice == null) return;
        // Search is folded on the main page, so the bar's button takes the focus the card held.
        if (riskNotice.hasFocus() && searchButton != null && searchButton.isShown()) searchButton.requestFocus();
        ((ViewGroup) riskNotice.getParent()).removeView(riskNotice);
        riskNotice = null;
    }

    /** Whether this build has a switch with the red !, so See them has something to list. */
    private boolean anyMetaSees() {
        for (String[] spec : installedControls) if (MetaSees.marked(spec[0])) return true;
        return false;
    }

    /**
     * The notice's See them, after HushGram's SEE_THEM: there's no page of red ! switches here, so it searches for the red
     * line each of them carries, and the list shows exactly those.
     */
    private void seeMetaSees() {
        searchOpen = true;
        search.setText(text.get("meta_sees"));
        search.setSelection(search.length());
        controlsScroll.post(() -> controlsScroll.scrollTo(0, 0));
    }

    private void toggleSuspended() {
        suspendedSteps.setVisibility(suspendedSteps.getVisibility() == View.VISIBLE ? View.GONE : View.VISIBLE);
        paintSuspended();
    }

    /** The suspended row's chevron points down while shut and up while open. */
    private void paintSuspended() {
        LinearLayout row = (LinearLayout) ((View) suspendedSteps.getParent()).findViewWithTag(RiskNotice.SUSPENDED);
        boolean open = suspendedSteps.getVisibility() == View.VISIBLE;
        ((android.widget.ImageView) row.getChildAt(2)).setImageDrawable(new Chevron(ui.muted, ui.dp(2), open ? -1 : 1));
    }

    /**
     * What Report a problem fills in: versions, the phone, the English titles of the controls saved on with the ones not
     * used yet marked, and the controls whose hook failed since its last use.
     */
    private ProblemReport.Facts reportFacts() {
        String messenger = "";
        long code = 0;
        try {
            PackageInfo host = getPackageManager().getPackageInfo(getPackageName(), 0);
            messenger = host.versionName;
            code = host.getLongVersionCode();
        } catch (PackageManager.NameNotFoundException unknown) {
            // The report says "unknown" instead.
        }
        Map<String, String> failures = Settings.lastHookErrors();
        java.util.function.Predicate<String> switchOn = key -> Settings.preferences.getBoolean(key, false);
        List<String> on = ProblemReport.titlesOn(installedControls, switchOn, Settings::lastActive, failures,
            ProblemReport.subSwitchesOn(Settings.SUB_SWITCHES, switchOn, key -> SettingsText.ENGLISH.getOrDefault(key, key)));
        return new ProblemReport.Facts(BuildConfig.VERSION_NAME, messenger, code,
            ProblemReport.patchedFrom(HostScreens.originalBuild(), Settings.preview), Build.MANUFACTURER, Build.MODEL,
            Build.VERSION.RELEASE, Build.VERSION.SDK_INT, Settings.preferences.getBoolean("paused", false), CrashGuard.isSafeMode(), on,
            GalleryPicker.reportLine(), LastCrash.read(getFilesDir(), System.currentTimeMillis()), reportNotifications(),
            ProblemReport.errors(installedControls, Settings::lastActive, failures), LinkPlayerSheet.reportLine());
    }

    /** Whether Messenger's notifications can pop up, for the report: Android's switches and each channel's importance. */
    private String reportNotifications() {
        try {
            android.app.NotificationManager manager = getSystemService(android.app.NotificationManager.class);
            if (manager == null) return "";
            List<String[]> channels = new ArrayList<>();
            for (android.app.NotificationChannel channel : manager.getNotificationChannels()) {
                // A conversation's own channel carries its chat in the id, so it never goes in.
                String id = Build.VERSION.SDK_INT >= 30 && channel.getConversationId() != null ? "" : channel.getId();
                channels.add(new String[] {id, Integer.toString(channel.getImportance())});
            }
            return ProblemReport.notificationsLine(manager.areNotificationsEnabled(), Settings.selectedBubbleMode(),
                android.provider.Settings.canDrawOverlays(this), Build.VERSION.SDK_INT >= 34 ? manager.canUseFullScreenIntent() : null,
                channels);
        } catch (RuntimeException error) {
            Settings.hookFailedPrivately("report_problem", "Couldn't read the notification settings for the report", error);
            return "";
        }
    }

    private void copySetup() {
        try {
            ClipData clip = ClipData.newPlainText(text.get("clipboard"), SetupSummary.build(this, text));
            PersistableBundle extras = new PersistableBundle();
            extras.putBoolean(Build.VERSION.SDK_INT >= 33 ? ClipDescription.EXTRA_IS_SENSITIVE : "android.content.extra.IS_SENSITIVE", true);
            clip.getDescription().setExtras(extras);
            ClipboardManager clipboard = getSystemService(ClipboardManager.class);
            if (clipboard == null) throw new IllegalStateException("Clipboard service unavailable");
            clipboard.setPrimaryClip(clip);
            if (Build.VERSION.SDK_INT < 33) feedback(text.get("copied"), Toast.LENGTH_SHORT);
        } catch (PackageManager.NameNotFoundException | SecurityException | IllegalStateException error) {
            android.util.Log.e("HushMessenger", "Can't copy setup", error);
            feedback(text.get("copy_failed"), Toast.LENGTH_LONG);
        }
    }

    String formatSince(long timestamp, String now, String ago) {
        long seconds = (System.currentTimeMillis() - timestamp) / 1000;
        if (seconds < 10) return text.get(now);
        if (seconds < 60) return text.get(ago, text.format("seconds_short", seconds));
        long minutes = seconds / 60;
        if (minutes < 60) return text.get(ago, text.format("minutes_short", minutes));
        long hours = minutes / 60;
        if (hours < 48) return text.get(ago, text.format("hours_short", hours));
        return text.get(ago, text.format("days_short", hours / 24));
    }

    @Override protected void onActivityResult(int request, int result, Intent data) {
        // A picker's answer for settings brought back while the lock asks waits for them to be built.
        if (!built) {
            afterUnlock.add(() -> onActivityResult(request, result, data));
            return;
        }
        super.onActivityResult(request, result, data);
        if (request == SAVE_MESSAGE_LOG) {
            messageLog.saveResult(result, data);
            return;
        }
        if (request == SAVE_MESSAGE_LOG_MEDIA) {
            messageLog.saveMediaResult(result, data);
            return;
        }
        if (request == PICK_AUTO_REPLY_PICTURE) {
            autoReplies.pictureResult(result, data);
            return;
        }
        if (request == PICK_HOME_HEADER) {
            homeHeader.pictureResult(result, data);
            return;
        }
        if (request == PICK_HOME_HEADER_FONT) {
            homeHeader.fontResult(result, data);
            return;
        }
        if (request == PICK_EMOJI_FONT) {
            emojiFont.fontResult(result, data);
            return;
        }
        if (request == PICK_TAB_ICON) {
            tabIcons.pictureResult(result, data);
            return;
        }
        if (request == PICK_CHATS_BACKGROUND) {
            chatsBackground.pictureResult(result, data);
            return;
        }
        if (request == PICK_CHAT_SOUND) {
            ownChatSounds.soundResult(result, data);
            return;
        }
        if (request == PICK_FONT) {
            // Cancelled: nothing to do and nothing to say.
            if (result != RESULT_OK || data == null || data.getData() == null) return;
            if ("content".equals(data.getData().getScheme())) fontFile.copyFontFile(data.getData());
            else feedback(text.get("font_file_unreadable"), Toast.LENGTH_LONG);
            return;
        }
        if (request == SAVE_THEME || request == READ_THEME) {
            themeColors.documentResult(request, result, data);
            return;
        }
        if (request == PICK_RECORDING_FOLDER) {
            // Cancelled: the folder already saved stays the one in use.
            if (result != RESULT_OK || data == null || data.getData() == null) return;
            callRecording.folderChosen(data.getData());
            return;
        }
        if (request != SAVE_CHOICES && request != READ_CHOICES) return;
        backup.documentResult(request, result, data);
    }

    private void infoRow(LinearLayout parent, String title, String value) {
        LinearLayout row = ui.row();
        row.setPadding(0, ui.dp(3), 0, ui.dp(3));
        row.addView(ui.text(title, 14, ui.text, false), new LinearLayout.LayoutParams(0, -2, 1));
        row.addView(ui.text(value, 14, ui.muted, false));
        ui.add(parent, row, 0);
    }

    private android.content.SharedPreferences sectionStore() { return getSharedPreferences(SECTIONS_STORE, MODE_PRIVATE); }

    /**
     * One category's settings: its name as a grey sentence-case label, with a count the Controls categories fill in,
     * over its card. The name shows in the long list and in search; a category's own page has its header instead.
     */
    private LinearLayout section(LinearLayout parent, String id, View body) {
        LinearLayout group = ui.column();
        group.setTag(id);
        LinearLayout header = ui.row();
        header.setTag("section_" + id);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPaddingRelative(ui.dp(CategoryRows.LABEL_START_DP), ui.dp(CategoryRows.LABEL_ABOVE_DP), ui.dp(CategoryRows.LABEL_START_DP),
            ui.dp(CategoryRows.LABEL_BELOW_DP));
        TextView title = CategoryRows.label(ui, text.get(titleId(id)), "section_title_" + id);
        title.setPadding(0, 0, 0, 0);
        header.addView(title, new LinearLayout.LayoutParams(0, -2, 1));
        TextView count = ui.text("", 12, ui.muted, false);
        LinearLayout.LayoutParams countParams = new LinearLayout.LayoutParams(-2, -2);
        countParams.setMarginStart(ui.dp(8));
        header.addView(count, countParams);
        ui.add(group, header, 0);
        // HushGram's card, one per category.
        body.setBackground(ui.cardShape());
        ui.add(group, body, 0);
        ui.add(parent, group, 0);
        sections.put(id, new LinearLayout[] {group, header});
        return group;
    }

    /** HushGram's Reset to defaults, under a Controls category's card. applyMode shows it on that category's page only. */
    private void addPageReset(LinearLayout group, String id) {
        Button reset = ui.button(text.get("page_reset"));
        reset.setTag("page_reset_" + id);
        reset.setOnClickListener(view -> resetPage(id));
        reset.setVisibility(View.GONE);
        LinearLayout.LayoutParams space = new LinearLayout.LayoutParams(-2, -2);
        space.gravity = Gravity.CENTER_HORIZONTAL;
        space.topMargin = ui.dp(16);
        group.addView(reset, space);
        pageResets.put(id, reset);
    }

    /**
     * Reset to defaults: every switch on [id]'s page that's on goes off at once, sub-switches included, and Undo turns
     * the same ones back on. A switch that can't be used here and a chat's own call recording or read receipt switch stay
     * as they are, and so do the page's levels, times, picked files and typed words.
     */
    private void resetPage(String id) {
        LinearLayout[] parts = sections.get(id);
        if (parts == null) return;
        Set<String> reset = new java.util.LinkedHashSet<>();
        for (Switch control : switches) {
            String key = (String) control.getTag();
            if (key == null || key.startsWith(CallRecordings.CHAT_PREFIX) || key.startsWith(ReadReceiptChats.CHAT_PREFIX)
                || !control.isEnabled() || !within(control, parts[0])) continue;
            if (Settings.preferences.getBoolean(key, false)) reset.add(key);
        }
        if (reset.isEmpty()) {
            feedback(text.get("page_reset_none"), Toast.LENGTH_SHORT);
            return;
        }
        SharedPreferences.Editor off = Settings.preferences.edit();
        for (String key : reset) off.putBoolean(key, false);
        off.apply();
        refreshChoices();
        followRestored(reset);
        offerUndo(text.get("page_reset_change"), () -> {
            SharedPreferences.Editor on = Settings.preferences.edit();
            for (String key : reset) on.putBoolean(key, true);
            on.apply();
            refreshChoices();
            followRestored(reset);
        });
    }

    /** Whether [view] sits somewhere inside [parent]. */
    private static boolean within(View view, View parent) {
        for (android.view.ViewParent up = view.getParent(); up != null; up = up.getParent()) if (up == parent) return true;
        return false;
    }

    /** The list switch's tap: every page's settings on the main page, or a row for each category. Kept for next time. */
    private void flipSectionView() {
        if (dots != null) dots.markShown();
        listView = !listView;
        sectionStore().edit().putBoolean(LIST_VIEW, listView).apply();
        applyMode();
        if (listView) controlsScroll.post(() -> controlsScroll.scrollTo(0, 0));
    }

    /** The grid switch's tap: the main page's categories as tiles, or as rows. Kept for next time. */
    private void flipGrid() {
        gridView = !gridView;
        sectionStore().edit().putBoolean(GRID_VIEW, gridView).apply();
        applyMode();
    }

    /** The descriptions switch's tap: what each switch does under its name, or behind its "?". Kept for next time. */
    private void flipDescriptions() {
        descriptionsShown = !descriptionsShown;
        sectionStore().edit().putBoolean(DESCRIPTIONS, descriptionsShown).apply();
        applyDescriptions();
        updateViewToggle();
    }

    /**
     * Puts each category page's switch descriptions under the names or behind a "?", as the descriptions switch says.
     * A search shows them, since a row may match by a word of its description, and so does a screen reader exploring by
     * touch, which reads the row's words instead. A row with a picture keeps its "?" either way, except then.
     */
    private void applyDescriptions() {
        for (Object[] row : new ArrayList<>(described.values())) describe(row);
    }

    private void describe(Object[] row) {
        android.view.accessibility.AccessibilityManager access = getSystemService(android.view.accessibility.AccessibilityManager.class);
        boolean reader = access != null && access.isTouchExplorationEnabled();
        TextView title = (TextView) row[0], summary = (TextView) row[1];
        String key = (String) row[2], words = (String) row[3], help = (String) row[4];
        DescriptionInfo.bind(ui, title, summary, !descriptionsShown && !searching && !reader && summary != null,
            Sketches.has(key) && !searching && !reader, () -> showHelp(key, words, help));
    }

    /** The help sheet for [key]'s row, in place of one already open. */
    private void showHelp(String key, String title, String words) {
        if (helpSheet != null) helpSheet.dismiss();
        helpSheet = HelpSheet.show(this, ui, text, key, title, words);
    }

    /** Words the list switch for what a tap shows: the long list, or the categories. */
    private void updateViewToggle() {
        if (descriptionsToggle != null) {
            String says = text.get(descriptionsShown ? "hide_descriptions" : "show_descriptions");
            TextView words = CategoryRows.title(descriptionsToggle);
            if (!says.contentEquals(words.getText())) {
                words.setText(says);
                descriptionsToggle.setContentDescription(says);
            }
        }
        if (gridToggle != null) {
            // The long list has no categories to lay out, so the grid switch waits for them.
            gridToggle.setVisibility(listView ? View.GONE : View.VISIBLE);
            String says = text.get(gridView ? "show_as_rows" : "show_as_grid");
            TextView words = CategoryRows.title(gridToggle);
            if (!says.contentEquals(words.getText())) {
                words.setText(says);
                gridToggle.setContentDescription(says);
            }
        }
        if (viewToggle == null) return;
        String label = text.get(listView ? "show_by_category" : "show_as_list");
        TextView title = CategoryRows.title(viewToggle);
        if (label.contentEquals(title.getText())) return;
        title.setText(label);
        viewToggle.setContentDescription(label);
        // Stacked rows for the categories, lines for the long list, after HushGram.
        ((android.widget.ImageView) viewToggle.getChildAt(0)).setImageDrawable(CategoryRows.glyph(ui, listView ? SettingsIcons.FEED : SettingsIcons.MENU));
    }

    /** A category with a new switch in it gets a dot after its name, on the main page and over its card (#149). */
    private void paintNewSections() {
        if (dots == null) return;
        // A first open stores every switch it built as seen.
        dots.save();
        android.content.res.ColorStateList accent = android.content.res.ColorStateList.valueOf(ui.accent);
        for (Map.Entry<String, LinearLayout[]> entry : sections.entrySet()) {
            LinearLayout[] parts = entry.getValue();
            if (!NewRowDots.anyDot(parts[0].getChildAt(1))) continue;
            TextView label = (TextView) parts[1].getChildAt(0);
            NewRowDots.paint(label, accent);
            // In the table's case, so a screen reader doesn't spell out the capitals.
            label.setContentDescription(text.get(titleId(entry.getKey())) + ". " + text.get("new_setting"));
            LinearLayout tile = categoryTiles.get(entry.getKey());
            if (tile != null) {
                NewRowDots.paint(CategoryGrid.title(tile), accent);
                tile.setContentDescription(text.get(titleId(entry.getKey())) + ". " + text.get("new_setting"));
            }
            LinearLayout row = categoryRows.get(entry.getKey());
            if (row == null) continue;
            NewRowDots.paint(CategoryRows.title(row), accent);
            row.setContentDescription(text.get(titleId(entry.getKey())) + ". " + text.get("new_setting"));
        }
    }

    /** Opens the main page or a category's page, at the top, or the main page where it was left. */
    void showPage(String name) { showPage(name, true); }

    private void showPage(String name, boolean scroll) {
        if (dots != null) dots.markShown();
        String next = "home".equals(name) || sections.containsKey(name) ? name : "home";
        if (search.hasFocus()) {
            search.clearFocus();
            ((InputMethodManager) getSystemService(INPUT_METHOD_SERVICE)).hideSoftInputFromWindow(search.getWindowToken(), 0);
        }
        // An open field with nothing in it folds away as the page changes.
        if (search.length() == 0) searchOpen = false;
        if ("home".equals(page) && !"home".equals(next)) homeScroll = controlsScroll.getScrollY();
        page = next;
        placeBrand();
        placeHeader();
        applyMode();
        if (!scroll) return;
        int top = "home".equals(page) ? homeScroll : 0;
        controlsScroll.post(() -> controlsScroll.scrollTo(0, top));
    }

    /**
     * Shows what the page and the search call for. The main page: the notice, the groups and the bottom rows, or every
     * page's settings under their names in the long list. A category's page: its tabs and card. A search: the field, and
     * every category's matches under their names, wherever it was typed.
     */
    private void applyMode() {
        if (controlsContent == null || homeBottom == null) return;
        boolean home = "home".equals(page);
        boolean list = home && listView && !searching;
        boolean unfolded = searchUnfolded();
        if (riskNotice != null) riskNotice.setVisibility(home && !unfolded ? View.VISIBLE : View.GONE);
        searchRow.setVisibility(unfolded ? View.VISIBLE : View.GONE);
        hero.setVisibility(!home && !searching ? View.VISIBLE : View.GONE);
        for (Map.Entry<String, LinearLayout[]> entry : sections.entrySet()) {
            String id = entry.getKey();
            LinearLayout[] parts = entry.getValue();
            boolean shown = searching ? groups.contains(parts[0]) && matchedSections.contains(id) : home ? listView : id.equals(page);
            parts[0].setVisibility(shown ? View.VISIBLE : View.GONE);
            parts[1].setVisibility(searching || list ? View.VISIBLE : View.GONE);
            Button reset = pageResets.get(id);
            if (reset != null) reset.setVisibility(!home && !searching ? View.VISIBLE : View.GONE);
        }
        tabsRow.setVisibility(!home && !searching ? View.VISIBLE : View.GONE);
        if (!home) strip.select(page);
        placeViewCard(list);
        boolean bottomFound = showFoundHomeRows();
        // The long list shows every category's settings, so only the App group's own rows stay. The grid shows the
        // categories as tiles in place of their rows. A search shows only the rows it found.
        boolean tiles = gridView && !listView && !searching, groupFound = false;
        for (LinearLayout row : categoryRows.values()) row.setVisibility(listView || tiles || searching ? View.GONE : View.VISIBLE);
        for (View[] part : homeGroupParts) {
            LinearLayout card = (LinearLayout) part[2];
            boolean any = false;
            for (int j = 0; j < card.getChildCount() && !any; j++) any = card.getChildAt(j).getVisibility() == View.VISIBLE;
            card.setVisibility(any ? View.VISIBLE : View.GONE);
            if (part[1] != null) part[1].setVisibility(tiles ? View.VISIBLE : View.GONE);
            part[0].setVisibility(any || part[1] != null && tiles ? View.VISIBLE : View.GONE);
            groupFound |= any;
        }
        homeGroups.setVisibility(searching ? groupFound ? View.VISIBLE : View.GONE : home ? View.VISIBLE : View.GONE);
        homeBottom.setVisibility(searching ? bottomFound ? View.VISIBLE : View.GONE : home ? View.VISIBLE : View.GONE);
        // A search shows the status line; without one, only a build with nothing installed has something to say there.
        searchStatus.setVisibility(searching || controlRows.isEmpty() ? View.VISIBLE : View.GONE);
        if (!home && !searching) drawerSearchLink.setVisibility(View.GONE);
        controlsPage.setAccessibilityPaneTitle(home ? text.get("settings") : text.get(titleId(page)));
        updateViewToggle();
        applyDescriptions();
        shareReasons();
        syncBackCallback();
        updateBarTitle();
    }

    /** In the long list, the switch back to the categories sits right under Search; otherwise it's at the bottom. */
    private void placeViewCard(boolean underSearch) {
        LinearLayout parent = underSearch ? controlsContent : homeBottom;
        if (viewCard.getParent() == parent) return;
        LinearLayout.LayoutParams space = (LinearLayout.LayoutParams) viewCard.getLayoutParams();
        ((ViewGroup) viewCard.getParent()).removeView(viewCard);
        // Under Search and the lines that follow it, or back after Report a problem.
        int at = underSearch ? controlsContent.indexOfChild(drawerSearchLink) + 1 : 1;
        parent.addView(viewCard, at, space);
    }

    /**
     * Back inside settings, after HushGram's closeCategory: an open search ends first and its field folds, typed in or not,
     * then a category's page goes back to the main page.
     */
    private boolean backInside() {
        // While the lock asks, Back leaves for Messenger.
        if (!built) return false;
        if (search != null && searchUnfolded()) {
            // On a phone the keyboard's own Back closes it first, so the search is done with: let go of it, or a later
            // change of the page's height would scroll back up to the empty field.
            foldSearch();
            return true;
        }
        if (!"home".equals(page)) {
            showPage("home");
            return true;
        }
        return false;
    }

    // Below Android 13 only: syncBackCallback's OnBackInvokedCallback takes Back from 13 on.
    @Override @SuppressWarnings("deprecation") @android.annotation.SuppressLint("GestureBackNavigation") public void onBackPressed() {
        if (!backInside()) super.onBackPressed();
    }

    /**
     * On Android 13 and newer, a host that takes predictive back never calls onBackPressed, so a callback takes Back
     * while there's an open search or a category's page to leave, and lets go on the main page.
     */
    private void syncBackCallback() {
        if (Build.VERSION.SDK_INT < 33 || search == null) return;
        boolean inside = !"home".equals(page) || searchUnfolded();
        if (inside == (backCallback != null)) return;
        if (inside) {
            backCallback = this::backInside;
            getOnBackInvokedDispatcher().registerOnBackInvokedCallback(android.window.OnBackInvokedDispatcher.PRIORITY_DEFAULT, backCallback);
        } else {
            getOnBackInvokedDispatcher().unregisterOnBackInvokedCallback(backCallback);
            backCallback = null;
        }
    }

    /** Each Controls category's name counts the switches on out of those on show, like 8/9 (#207). During a search, out of its matches. */
    private void updateTallies() {
        for (LinearLayout group : groups) {
            int shown = 0, on = 0;
            for (int i = 0; i < controlRows.size(); i++) {
                if (!controlRows.get(i).getTag().equals(group.getTag()) || controlRows.get(i).getVisibility() != View.VISIBLE) continue;
                shown++;
                if (Settings.preferences.getBoolean(installedControls.get(i)[0], false)) on++;
            }
            TextView tally = (TextView) ((LinearLayout) group.getChildAt(0)).getChildAt(1);
            String counted = text.get("group_on", on, shown);
            if (!counted.contentEquals(tally.getText())) tally.setText(counted);
            tally.setContentDescription(text.get("group_on_help", on, shown));
        }
    }

    private void updateSetup() {
        updateTallies();
        if (enabledCount == null) return;
        int enabled = 0, saved = 0;
        for (String[] spec : installedControls) if (Settings.preferences.getBoolean(spec[0], false)) {
            saved++;
            if (Settings.available(spec[0])) enabled++;
        }
        boolean safeMode = CrashGuard.isSafeMode();
        boolean paused = Settings.preferences.getBoolean("paused", false);
        safeModeAction.setVisibility(safeMode ? View.VISIBLE : View.GONE);
        safeModeAction.setText(text.get(paused ? "clear_safe_mode" : "resume"));
        if (safeMode) {
            enabledCount.setText(text.get("safe_mode"));
            setupNote.setText(text.get(paused ? "safe_mode_help_paused" : "safe_mode_help"));
        } else if (paused) {
            enabledCount.setText(text.get("changes_paused"));
            setupNote.setText(text.count("saved", saved));
        } else {
            enabledCount.setText(text.count("enabled", enabled));
            setupNote.setText(text.get("saved"));
        }
        updateRestartRow();
    }

    private void filterControls(String query) {
        if (dots != null) dots.markShown();
        // Every word typed, in any order, with accents and case ignored (SettingsSearch).
        List<String> terms = SettingsSearch.terms(query);
        clearQuery.setVisibility(query.isEmpty() ? View.GONE : View.VISIBLE);
        String drawerWords = "hide app drawer icon launcher settings menu row shortcuts " + text.get("hide_drawer_icon") + " "
            + text.get("hide_menu_row") + " " + text.get("hide_icon_shortcuts") + " " + text.get("hide_logo_press")
            + " recents " + text.get(IN_RECENTS);
        // One letter matches almost anything, so the link waits for a second one.
        drawerSearchLink.setVisibility(controlRows.isEmpty() || (query.trim().length() >= 2 && SettingsSearch.matches(terms, drawerWords)) ? View.VISIBLE : View.GONE);
        int visible = 0;
        for (int i = 0; i < controlRows.size(); i++) {
            String[] spec = installedControls.get(i);
            // A switch inside a control's block is found by its own words too.
            String inside = "facebook".equals(spec[0]) ? text.get("facebook_keep_profile") + " " + text.get("facebook_keep_profile_help") : "";
            if (Settings.TAB_BADGES.equals(spec[0])) for (String keep : Settings.KEEP_BADGES.values()) inside += " " + text.get(keep);
            if (Settings.AVATAR_SHAPE.equals(spec[0])) inside = text.get(Settings.AVATAR_ROUNDED) + " " + text.get("avatar_shape_rounded_help");
            if (CameraActivity.KEY.equals(spec[0])) inside = text.get(CameraActivity.ASK) + " " + text.get("system_camera_ask_help");
            if (StoryEye.OWNER.equals(spec[0])) inside = text.get(StoryEye.KEY) + " " + text.get("story_seen_button_help");
            if ("allow_screenshot".equals(spec[0])) inside = text.get(ViewOnceSave.KEY) + " " + text.get("save_view_once_help");
            if (MenuBlur.KEY.equals(spec[0])) inside = text.get(FloatingMenu.KEY) + " " + text.get("floating_menu_help");
            if ("hide_read_receipts".equals(spec[0])) inside = text.get(Settings.HIDE_DELIVERED) + " " + text.get("hide_delivered_help") + " "
                + text.get(Settings.KEEP_SEEN_REPLY) + " " + text.get("keep_seen_on_reply_help") + " " + text.get(Settings.KEEP_SEEN_REACT) + " "
                + text.get("keep_seen_on_react_help") + " " + text.get(ReadReceiptChats.SCOPE) + " "
                + text.get(ReadReceiptChats.SCOPE + "_" + ReadReceiptChats.EXCEPT) + " " + text.get(ReadReceiptChats.SCOPE + "_" + ReadReceiptChats.ONLY)
                + " " + text.get("hide_read_receipts_scope_help");
            if (ChatJump.KEY.equals(spec[0])) inside = text.get(ChatJump.PAGES) + " " + text.get("chat_page_buttons_help");
            if (LocalPins.KEY.equals(spec[0])) inside = text.get(LocalPins.SORT) + " " + text.get("pinned_chats_by_activity_help");
            if (ExactTime.KEY.equals(spec[0])) inside = text.get(ExactTime.FULL) + " " + text.get("exact_time_full_help");
            if (InstantGallery.KEY.equals(spec[0])) inside = text.get(InstantGalleryButton.KEY) + " " + text.get("instant_gallery_button_help");
            if (ChatFolders.KEY.equals(spec[0])) inside = text.get(FolderChips.KEY) + " " + text.get("chat_folder_chips_help");
            if (ChatTags.KEY.equals(spec[0])) inside = text.get(ChatTags.IN_PLACE) + " " + text.get("chat_tags_in_place_help") + " "
                + text.get(ChatTags.AS_FOLDERS) + " " + text.get("chat_tags_folders_help");
            if (InvisibleButtons.KEY.equals(spec[0])) inside = text.get(InvisibleButtonsPick.KEY) + " " + text.get("invisible_buttons_pick_help");
            if (TabSwipe.KEY.equals(spec[0])) inside = text.get(TabFollow.KEY) + " " + text.get("tab_swipe_follow_help") + " "
                + text.get(TabSlide.KEY) + " " + text.get("tab_bar_slide_help");
            if (CallCaptions.KEY.equals(spec[0])) inside = text.get("call_captions_heard_title") + " " + text.get("call_captions_shown_title") + " "
                + text.get(CallCaptions.SPEAK) + " " + text.get("call_captions_speak_help") + " " + text.get(CallCaptions.DUCK) + " "
                + text.get("call_captions_duck_help");
            if (HomeHeader.KEY.equals(spec[0])) inside = text.get("home_header_words") + " " + text.get("home_header_choose") + " "
                + text.get("home_header_help", HomeHeaderPicture.MAX_MEGABYTES) + " " + text.get(HomeHeader.CENTER) + " "
                + text.get("home_header_center_help") + " " + text.get("home_header_color") + " " + text.get("home_header_color_help");
            if (HiddenWords.KEY.equals(spec[0])) inside = text.get("hidden_words_words") + " " + text.get("hidden_words_help");
            if (ChatsBackground.KEY.equals(spec[0])) inside = text.get("home_header_choose") + " "
                + text.get("chats_background_help", HomeHeaderPicture.MAX_MEGABYTES) + " " + text.get(ChatsBackground.DIM) + " "
                + text.get("chats_background_dim_help");
            if (TabIcons.KEY.equals(spec[0])) {
                inside = text.get("tab_icons_choose") + " " + text.get("tab_icons_help", HomeHeaderPicture.MAX_MEGABYTES);
                for (String tab : TabIcons.SHOWN) inside += " " + text.get("tab_icons_tab_" + tab);
                inside += " " + text.get(TabIcons.SIZE) + " " + text.get("tab_icons_size_help",
                    text.percent(Integer.parseInt(TabIcons.SIZES[0])), text.percent(Integer.parseInt(TabIcons.STANDARD)));
            }
            if (BubbleCorners.SQUARE.equals(spec[0])) inside = text.get(BubbleCorners.SIZE) + " " + BubbleCornersRow.help(text);
            if (OwnChatSounds.KEY.equals(spec[0])) {
                inside = text.get("own_chat_sounds_choose") + " " + text.get("own_chat_sounds_silent") + " "
                    + text.get("own_chat_sounds_help", OwnChatSounds.MAX_MEGABYTES);
                for (String sound : OwnChatSounds.SOUNDS) inside += " " + text.get("own_chat_sounds_sound_" + sound);
                inside += " " + text.get("own_chat_sounds_volume_title");
                for (String volume : OwnChatSounds.VOLUMES) inside += " " + text.get(OwnChatSounds.VOLUME + "_" + volume);
                inside += " " + text.get("own_chat_sounds_level_title");
                for (String level : OwnChatSounds.LEVELS) inside += " " + text.get(OwnChatSounds.LEVEL + "_" + level);
            }
            if (AutoReply.KEY.equals(spec[0])) {
                inside = text.get("auto_reply_pick_title") + " " + text.get("auto_reply_pick_help");
                for (String pick : AutoReply.PICKS) inside += " " + text.get(AutoReply.PICK + "_" + pick);
                inside += " " + text.get("auto_reply_chats_title") + " " + text.get("auto_reply_chats_help");
                for (String[] chat : AutoReply.recent(Settings.preferences)) inside += " " + chat[1];
            }
            if (QuietCalls.KEY.equals(spec[0])) {
                inside = text.get(QuietCalls.CHOSEN_ONLY) + " " + text.get("quiet_calls_chosen_help");
                for (String[] chat : QuietCalls.recent()) inside += " " + chat[1];
            }
            if (CallRecording.KEY.equals(spec[0])) {
                inside = text.get(CallRecordings.SCOPE) + " " + text.get("call_recording_scope_help");
                for (String scope : CallRecordings.SCOPES) inside += " " + text.get(CallRecordings.SCOPE + "_" + scope);
                if (CallRecordings.CHOSEN.equals(CallRecordings.scope()))
                    for (String[] chat : QuietCalls.recent()) inside += " " + chat[1];
                inside += " " + text.get(CallRecordings.FOLDER) + " " + text.get("call_recording_folder_help")
                    + " " + text.get("call_recording_folder_choose") + " " + text.get("call_recording_folder_reset");
                inside += " " + text.get(CallRecordings.FORMAT) + " " + text.get("call_recording_format_help");
                for (String format : CallRecordings.FORMATS) inside += " " + text.get(CallRecordings.FORMAT + "_" + format);
                inside += " " + text.get(CallRecordings.BITRATE) + " " + text.get("call_recording_bitrate_help");
                for (String bitrate : CallRecordings.BITRATES) inside += " " + CallRecordingRow.bitrateLabel(text, bitrate);
                inside += " " + text.get(CallRecordings.TRACKS) + " " + text.get("call_recording_tracks_help");
                for (String tracks : CallRecordings.TRACK_CHOICES)
                    inside += " " + text.get(CallRecordings.TRACKS + "_" + tracks);
                inside += " " + text.get("call_recording_keep") + " " + text.get("call_recording_keep_help");
                for (String days : CallRecordings.KEEP_CHOICES)
                    inside += " " + text.get("0".equals(days) ? "call_recording_keep_all" : "call_recording_keep_days", days);
                inside += " " + text.get(CallRecordings.NOTIFY) + " " + text.get("call_recording_notify_help");
                inside += " " + text.get(CallRecordings.HIDE_BUTTONS) + " " + text.get("call_recording_hide_buttons_help");
                inside += " " + text.get(CallRecordings.FOLD_BUTTONS) + " " + text.get("call_recording_fold_buttons_help");
                inside += " " + text.get(CallRecordings.VIDEO) + " " + text.get("call_recording_video_help");
                inside += " " + text.get(CallRecordings.VIDEO_QUALITY) + " " + text.get("call_recording_video_quality_help");
                for (String quality : CallRecordings.VIDEO_QUALITIES) inside += " " + CallRecordingRow.videoQualityLabel(text, quality);
                inside += " " + text.get(CallRecordings.HEVC) + " " + text.get("call_recording_video_hevc_help");
                inside += " " + text.get(CallRecordings.LISTS) + " " + text.get("call_recording_lists_help") + " " + text.get("call_recording_see_all");
            }
            if (QuietMode.KEY.equals(spec[0])) {
                inside = text.get("quiet_mode_break") + " " + text.get(QuietMode.DAILY) + " " + text.get("quiet_mode_daily_help");
                for (int minutes : QuietMode.BREAKS) inside += " " + QuietMode.breakChoice(text, minutes);
            }
            if (MessageLog.KEY.equals(spec[0])) {
                inside = text.get("message_log_keep") + " " + text.get("message_log_space_delete");
                for (int days : MessageLog.KEEP_CHOICES) inside += " " + text.get("message_log_keep_" + days);
                inside += " " + text.get(MessageLogButton.KEY) + " " + text.get("message_log_button_help");
                if (Settings.installed.contains("menu_row"))
                    inside += " " + text.get(MessageLogButton.MENU_KEY) + " " + text.get("message_log_menu_row_help");
                inside += " " + text.get(MessageLogButton.CHAT_KEY) + " " + text.get("message_log_chat_row_help");
                inside += " " + text.get(QuietChats.KEY) + " " + text.get("message_log_quiet_chats_help");
                inside += " " + text.get(MessageLogSent.KEY) + " " + text.get("message_log_own_help");
                inside += " " + text.get(MessageLog.KEEP_VOICE) + " " + text.get("message_log_keep_voice_help");
                inside += " " + text.get(MessageLog.KEEP_PHOTOS) + " " + text.get("message_log_keep_photos_help");
                inside += " " + text.get(MessageLog.KEEP_VIDEOS) + " " + text.get("message_log_keep_videos_help");
                if (Build.VERSION.SDK_INT >= 29) inside += " " + text.get(MessageLog.SAVE_EXPIRING) + " " + text.get("message_log_save_expiring_help");
            }
            // A red ! switch is found by its red line too, which is how See them lists them.
            if (MetaSees.marked(spec[0])) inside += " " + text.get("meta_sees");
            boolean match = SettingsSearch.matches(terms, spec[1], spec[2],
                SettingsText.english(spec[3]), text.display(text.control(spec, 1)), text.display(text.control(spec, 2)), text.get(spec[3]), inside);
            controlRows.get(i).setVisibility(match ? View.VISIBLE : View.GONE);
            if (match) visible++;
        }
        matchedSections.clear();
        for (View row : controlRows) if (row.getVisibility() == View.VISIBLE) matchedSections.add((String) row.getTag());
        updateTallies();
        // The main page's own rows too: Support for "coffee", Report a problem for "bug".
        homeFound.clear();
        if (!terms.isEmpty())
            for (Map.Entry<View, String> find : homeFinds.entrySet()) if (SettingsSearch.matches(terms, find.getValue())) homeFound.add(find.getKey());
        // A search shows every category's matches on one list for as long as it's typed.
        searching = !terms.isEmpty();
        boolean none = visible == 0 && homeFound.isEmpty();
        searchStatus.setText(controlRows.isEmpty() ? text.get("none_installed") :
            none ? text.get("no_matches") : text.get(text.plural("results", controlRows.size()), visible, controlRows.size()));
        // With nothing installed, the status line already explains what to do.
        emptyState.setVisibility(none && !controlRows.isEmpty() ? View.VISIBLE : View.GONE);
        applyMode();
    }

    @Override protected void onSaveInstanceState(Bundle state) {
        if (!built) {
            // Still asking: what settings were going to show is kept for when they're built.
            if (lockedState != null) state.putAll(lockedState);
            else if (getIntent() != null) state.putString("page", SettingsReopen.page(openedFor()));
            super.onSaveInstanceState(state);
            return;
        }
        Bundle draft = autoReplies.autoReplyDraft();
        if (draft != null) state.putBundle("auto_reply_draft", draft);
        messageLog.saveState(state);
        scheduledMessages.saveState(state);
        backup.saveState(state);
        state.putString("page", page);
        state.putString("query", search.getText().toString());
        state.putBoolean("search_open", searchOpen);
        state.putInt("selection_start", search.getSelectionStart());
        state.putInt("selection_end", search.getSelectionEnd());
        View focused = getCurrentFocus();
        if (focused != null && focused.getTag() instanceof String) state.putString("focused_control", (String) focused.getTag());
        state.putInt("controls_scroll", restoreControlsScroll >= 0 ? restoreControlsScroll : controlsScroll.getScrollY());
        state.putInt("home_scroll", homeScroll);
        super.onSaveInstanceState(state);
    }

    private void openMessenger() {
        Intent query = new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER).setPackage(getPackageName());
        for (android.content.pm.ResolveInfo match : getPackageManager().queryIntentActivities(query, 0)) {
            var activity = match.activityInfo;
            if (activity == null || !getPackageName().equals(activity.packageName) || activity.name == null ||
                activity.name.startsWith("app.hushmessenger.extension.") ||
                (activity.targetActivity != null && activity.targetActivity.startsWith("app.hushmessenger.extension.")) ||
                !RestartActivity.enabledNow(getPackageManager(), getPackageName(), activity)) continue;
            try {
                startActivity(new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED)
                    .setComponent(new ComponentName(getPackageName(), activity.name)));
                return;
            } catch (android.content.ActivityNotFoundException | SecurityException error) {
                android.util.Log.e("HushMessenger", "Messenger launcher is unavailable", error);
            }
        }
        feedback(text.get("open_help"), Toast.LENGTH_LONG);
    }

    private void showLicenses() {
        if (licenses != null && licenses.dialog.isShowing()) return;
        if (isFinishing() || isDestroyed()) return;
        licenses = LicenseSheet.show(this);
    }

    /** For tests: the Source and licenses sheet last opened, or null. */
    SettingsDialog licensesSheet() {
        return licenses;
    }

    /** Opens a web page in the phone's browser, or says why it couldn't. */
    void openPage(String url) {
        try { startActivity(new Intent(Intent.ACTION_VIEW, android.net.Uri.parse(url)).addCategory(Intent.CATEGORY_BROWSABLE)); }
        catch (android.content.ActivityNotFoundException error) { feedback(text.get("no_browser"), Toast.LENGTH_LONG); }
        catch (SecurityException denied) {
            // Android can refuse a launch it would otherwise resolve. The page and the platform's message stay out of the log.
            android.util.Log.w("HushMessenger", "The phone refused to open a web page from settings");
            feedback(text.get("page_blocked"), Toast.LENGTH_LONG);
        }
    }

    /** #256: opens Messenger's App lock page over settings, so Back from it lands here again. Nothing reads the lock. */
    private void openAppLock() {
        try { startActivity(AppLock.page(this)); }
        catch (android.content.ActivityNotFoundException | SecurityException error) {
            // The platform's message can name the component, so only the fact goes in the log.
            android.util.Log.w("HushMessenger", "Messenger's App lock page didn't open: " + error.getClass().getSimpleName());
            feedback(text.get("app_lock_failed"), Toast.LENGTH_SHORT);
        }
    }

    /** Hands over to Messenger's account screen, which signs out, and closes settings so Back doesn't land here. */
    private void logOut() {
        if (LogOut.start(this, HostScreens.logoutRoute())) finish();
        else feedback(text.get("log_out_failed"), Toast.LENGTH_LONG);
    }

    /** One toast at a time, built on the app context so no destroyed page is kept alive. */
    void feedback(String message, int length) {
        if (toast != null) toast.cancel();
        toast = Toast.makeText(getApplicationContext(), message, length);
        toast.show();
    }

}

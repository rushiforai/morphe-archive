/**
 * Custom semantic-release plugin that generates standardized release notes for
 * GitHub Releases, CHANGELOG.md, and patches-bundle.json.
 *
 * Keep APP_REGISTRY in sync with AGENTS.md whenever a new app is added.
 */

export const SECTIONS = [
  { type: "feat", heading: "## ✨ New Features" },
  { type: "bump", heading: "## 🎯 Updated App Support" },
  { type: "perf", heading: "## 🔧 Improvements" },
  { type: "fix", heading: "## 🐛 Bug Fixes" },
];

const SECTION_BY_TYPE = new Map(SECTIONS.map((s) => [s.type, s.heading]));

/**
 * Canonical app metadata: emoji, display name, and accepted commit scopes/aliases.
 * Ordered with more specific names before shorter prefixes (e.g. Auto Clicker (for Games)
 * before Auto Clicker) for unambiguous substring detection on unscoped commits.
 */
export const APP_REGISTRY = [
  {
    name: "17TRACK",
    emoji: "📦",
    aliases: ["17track", "seventrack", "yqtrack"],
  },
  {
    name: "AmpereFlow",
    emoji: "🔋",
    aliases: ["ampereflow", "ampere-flow", "ampere flow", "batterymeter"],
  },
  {
    name: "Auto Clicker (for Games)",
    emoji: "🕹️",
    aliases: [
      "auto-clicker-for-games",
      "autoclicker-for-games",
      "autoclickerforgames",
      "auto clicker (for games)",
      "auto clicker for games",
    ],
  },
  {
    name: "Auto Clicker",
    emoji: "👆",
    aliases: ["auto-clicker", "autoclicker", "auto clicker"],
  },
  {
    name: "CleanX",
    emoji: "🧹",
    aliases: ["cleanx"],
  },
  {
    name: "Daylio",
    emoji: "📓",
    aliases: ["daylio"],
  },
  {
    name: "Easy Voice Recorder",
    emoji: "🎙️",
    aliases: [
      "easy-voice-recorder",
      "easyvoicerecorder",
      "easy voice recorder",
    ],
  },
  {
    name: "HabitNow",
    emoji: "✅",
    aliases: ["habitnow", "habit-now"],
  },
  {
    name: "Libra Weight Manager",
    emoji: "⚖️",
    aliases: [
      "libra",
      "libra-weight-manager",
      "libraweightmanager",
      "libra weight manager",
    ],
  },
  {
    name: "Lollipop Screen Recorder",
    emoji: "🍭",
    aliases: [
      "lollipop-screen-recorder",
      "lollipopscreenrecorder",
      "lollipop screen recorder",
      "lollipop",
    ],
  },
  {
    name: "MyTherapy",
    emoji: "💊",
    aliases: ["mytherapy", "my-therapy"],
  },
  {
    name: "New Star Soccer",
    emoji: "⚽",
    aliases: ["new-star-soccer", "newstarsoccer", "new star soccer", "nss"],
  },
  {
    name: "Notisave",
    emoji: "🔔",
    aliases: ["notisave"],
  },
  {
    name: "Period Calendar",
    emoji: "🩸",
    aliases: ["period-calendar", "periodcalendar", "period calendar"],
  },
  {
    name: "POCO Launcher",
    emoji: "🏠",
    aliases: ["poco-launcher", "pocolauncher", "poco launcher"],
  },
  {
    name: "Readest",
    emoji: "📚",
    aliases: ["readest"],
  },
  {
    name: "Recover Deleted Messages",
    emoji: "💬",
    aliases: [
      "recover-deleted-messages",
      "recoverdeletedmessages",
      "recover deleted messages",
    ],
  },
  {
    name: "Retro Bowl",
    emoji: "🏈",
    aliases: ["retro-bowl", "retrobowl", "retro bowl"],
  },
  {
    name: "Sleep Cycle",
    emoji: "🌙",
    aliases: ["sleep-cycle", "sleepcycle", "sleep cycle"],
  },
  {
    // Placed before "The Catapult" since the shorter name is a substring of the "2" variant.
    name: "The Catapult 2",
    emoji: "🏹",
    aliases: [
      "the-catapult-2",
      "thecatapult2",
      "the catapult 2",
      "catapult 2",
    ],
  },
  {
    name: "The Catapult",
    emoji: "🏹",
    aliases: ["the-catapult", "thecatapult", "the catapult"],
  },
  {
    name: "The Couple (Days in Love)",
    emoji: "💑",
    aliases: [
      "the-couple",
      "thecouple",
      "the couple",
      "the couple (days in love)",
      "days-in-love",
      "days in love",
    ],
  },
  {
    name: "The Day Before",
    emoji: "🗓️",
    aliases: ["the-day-before", "thedaybefore", "the day before"],
  },
  {
    name: "Action Notch",
    emoji: "📱",
    aliases: ["action-notch", "actionnotch", "action notch", "touch-the-notch", "touchthenotch"],
  },
  {
    name: "TheNotch",
    emoji: "🏝️",
    aliases: ["thenotch", "the-notch", "the notch", "thenotch-dynamic-island"],
  },
  {
    name: "TDM",
    emoji: "📥",
    aliases: ["tdm", "tdm-manager", "tdm manager"],
  },
  {
    name: "Video Downloader",
    emoji: "⬇️",
    aliases: ["video-downloader", "videodownloader", "video downloader"],
  },
  {
    name: "Wrestling Revolution",
    emoji: "🤼",
    aliases: [
      "wrestling-revolution",
      "wrestlingrevolution",
      "wrestling revolution",
    ],
  },
  {
    name: "XRecorder",
    emoji: "🎥",
    aliases: ["xrecorder", "x-recorder"],
  },
  {
    name: "YourLife Simulator",
    emoji: "🎮",
    aliases: [
      "yourlife-simulator",
      "yourlifesimulator",
      "yourlife simulator",
      "yourlife",
    ],
  },
  {
    name: "Universal",
    emoji: "🌐",
    aliases: ["universal", "shared"],
  },
  {
    name: "Repository",
    emoji: "🛠️",
    aliases: ["repo", "repository", "docs", "ci", "build", "deps", "tooling"],
  },
];

const REPOSITORY_ENTRY = { name: "Repository", emoji: "🛠️" };

const CONVENTIONAL_RE = /^([a-z]+)(?:\(([^)]+)\))?(!)?:\s+(.+)$/i;
const VERSION_TOKEN = "(?:v?\\d+(?:\\.\\d+)+|RELEASE-[A-Za-z0-9._-]+)";
const BUMP_PREFIX_RE = new RegExp(
  `^(${VERSION_TOKEN})\\s*(?:->|→)\\s*(${VERSION_TOKEN})\\s*(?:—|--|-|:)\\s*(.+)$`
);
const VERSION_PREFIX_RE = new RegExp(
  `^(${VERSION_TOKEN})\\s*(?:—|--|-|:)\\s*(.+)$`
);

function normalizeKey(value) {
  return value.trim().toLowerCase().replace(/[_\s]+/g, "-");
}

function titleCaseScope(scope) {
  return scope
    .trim()
    .split(/[-_\s]+/)
    .filter(Boolean)
    .map((word) => word[0].toUpperCase() + word.slice(1))
    .join(" ");
}

function buildLookup(extraApps = []) {
  const entries = [...extraApps, ...APP_REGISTRY];
  const byAlias = new Map();
  for (const entry of entries) {
    byAlias.set(normalizeKey(entry.name), entry);
    for (const alias of entry.aliases || []) {
      byAlias.set(normalizeKey(alias), entry);
      byAlias.set(alias.trim().toLowerCase(), entry);
    }
  }
  return { entries, byAlias };
}

export function formatVersionPill(raw) {
  const trimmed = raw.trim().replace(/^`|`$/g, "");
  if (/^\d+(?:\.\d+)+$/.test(trimmed)) {
    return `\`v${trimmed}\``;
  }
  if (/^v\d+(?:\.\d+)+$/i.test(trimmed)) {
    return `\`v${trimmed.slice(1)}\``;
  }
  return `\`${trimmed}\``;
}

export function normalizeRepositoryUrl(repositoryUrl) {
  if (!repositoryUrl) {
    return "https://github.com/rimixyz/morphe-patches";
  }
  let url = repositoryUrl.trim();
  url = url.replace(/^git\+/, "");
  if (url.startsWith("git@")) {
    const match = url.match(/^git@([^:]+):(.+?)(?:\.git)?$/);
    if (match) {
      return `https://${match[1]}/${match[2]}`;
    }
  }
  // Strip embedded credentials such as https://x-access-token:...@github.com/...
  url = url.replace(/^(https?:\/\/)[^@/]+@/, "$1");
  url = url.replace(/\.git$/, "").replace(/\/+$/, "");
  return url;
}

function capitalizeFirst(text) {
  if (!text) return text;
  // Preserve leading markdown formatting (e.g. **Breaking:** or `code`)
  if (/^[*_`]/.test(text)) return text;
  return text[0].toUpperCase() + text.slice(1);
}

function cleanDescription(text) {
  let result = text.trim();
  // Remove trailing PR reference only? Keep PR numbers if intentional, strip trailing periods.
  result = result.replace(/\s+/g, " ").replace(/\.+$/, "");
  return capitalizeFirst(result);
}

function escapeRegExp(str) {
  return str.replace(/[.*+?^${}()|[\]\\]/g, "\\$&");
}

function resolveAppFromScope(scope, lookup) {
  const key = normalizeKey(scope);
  const direct = lookup.byAlias.get(key) || lookup.byAlias.get(scope.trim().toLowerCase());
  if (direct) {
    return { name: direct.name, emoji: direct.emoji };
  }
  return { name: titleCaseScope(scope), emoji: "📱" };
}

function detectAppAndVersionFromFreeform(rawSubject, lookup) {
  let text = rawSubject.trim();
  let matchedApp = null;

  // Match longest canonical name or alias first
  for (const entry of lookup.entries) {
    if (entry.name === "Repository") continue;
    const candidates = [entry.name, ...(entry.aliases || [])].sort(
      (a, b) => b.length - a.length
    );
    for (const candidate of candidates) {
      if (candidate.length < 3) continue;
      const re = new RegExp(`(?<![A-Za-z0-9])${escapeRegExp(candidate)}(?![A-Za-z0-9])`, "i");
      if (re.test(text)) {
        matchedApp = { name: entry.name, emoji: entry.emoji, matchedToken: candidate };
        break;
      }
    }
    if (matchedApp) break;
  }

  let versionPart = "";
  const bumpMatch = text.match(
    new RegExp(`(${VERSION_TOKEN})\\s*(?:->|→|\\bto\\b)\\s*(${VERSION_TOKEN})`, "i")
  );
  if (bumpMatch) {
    versionPart = `${formatVersionPill(bumpMatch[1])} → ${formatVersionPill(bumpMatch[2])}`;
  } else {
    const verMatch = text.match(new RegExp(`\\b(${VERSION_TOKEN})\\b`));
    if (verMatch) {
      versionPart = formatVersionPill(verMatch[1]);
    }
  }

  if (!matchedApp) {
    return {
      app: REPOSITORY_ENTRY,
      versionPart: "",
      description: cleanDescription(text),
    };
  }

  // Clean up common freeform commit phrasing like "add Foo 1.2.3 support with ..."
  let desc = text;
  const appRe = new RegExp(
    `^add\\s+${escapeRegExp(matchedApp.matchedToken)}(?:\\s+${VERSION_TOKEN})?\\s+support\\s+(?:with\\s+)?`,
    "i"
  );
  if (appRe.test(desc)) {
    desc = desc.replace(appRe, "");
    // Also strip trailing "for v1.2.3" if version was extracted
    desc = desc.replace(new RegExp(`\\s+for\\s+${VERSION_TOKEN}$`, "i"), "");
  } else if (matchedApp.name === "Universal") {
    desc = desc.replace(/^add\s+universal\s+/i, "");
  }

  return {
    app: { name: matchedApp.name, emoji: matchedApp.emoji },
    versionPart,
    description: cleanDescription(desc),
  };
}

function parseEntry(commit, lookup) {
  const rawSubject = (commit.subject || (commit.message || "").split("\n")[0] || "").trim();
  if (!rawSubject) return null;

  const match = rawSubject.match(CONVENTIONAL_RE);
  if (!match) return null;

  const type = match[1].toLowerCase();
  const scope = match[2] ? match[2].trim() : null;
  const isBreaking =
    Boolean(match[3]) ||
    /BREAKING[\s-]CHANGE:/i.test(commit.body || "") ||
    /BREAKING[\s-]CHANGE:/i.test(commit.message || "");
  const rest = match[4].trim();

  let heading = SECTION_BY_TYPE.get(type);
  if (!heading) {
    if (isBreaking) {
      heading = "## ✨ New Features";
    } else {
      return null;
    }
  }

  let app;
  let versionPart = "";
  let description;

  if (scope) {
    app = resolveAppFromScope(scope, lookup);
    const bumpMatch = rest.match(BUMP_PREFIX_RE);
    const verMatch = !bumpMatch ? rest.match(VERSION_PREFIX_RE) : null;
    if (bumpMatch) {
      versionPart = `${formatVersionPill(bumpMatch[1])} → ${formatVersionPill(bumpMatch[2])}`;
      description = cleanDescription(bumpMatch[3]);
    } else if (verMatch) {
      versionPart = formatVersionPill(verMatch[1]);
      description = cleanDescription(verMatch[2]);
    } else {
      description = cleanDescription(rest);
    }
  } else {
    const parsed = detectAppAndVersionFromFreeform(rest, lookup);
    app = parsed.app;
    versionPart = parsed.versionPart;
    description = parsed.description;
  }

  if (isBreaking) {
    description = `**Breaking:** ${description}`;
  }

  const versionSegment = versionPart ? ` ${versionPart}` : "";
  const bullet = `- ${app.emoji} **${app.name}**${versionSegment} — ${description}`;

  return {
    heading,
    appName: app.name,
    isRepo: app.name === "Repository",
    bullet,
  };
}

function formatUtcDate(dateInput) {
  const date = dateInput ? new Date(dateInput) : new Date();
  return date.toISOString().slice(0, 10);
}

/**
 * semantic-release generateNotes lifecycle hook.
 */
export async function generateNotes(pluginConfig = {}, context) {
  const { commits = [], lastRelease = {}, nextRelease = {}, options = {} } = context;
  const lookup = buildLookup(pluginConfig.apps || []);

  const version = (nextRelease.version || "").replace(/^v/, "");
  const nextTag = nextRelease.gitTag || `v${version}`;
  const releaseDate = formatUtcDate(pluginConfig.now);
  const repoUrl = normalizeRepositoryUrl(options.repositoryUrl);

  const grouped = new Map(SECTIONS.map((s) => [s.heading, []]));
  const seen = new Map(SECTIONS.map((s) => [s.heading, new Set()]));

  for (const commit of commits) {
    const entry = parseEntry(commit, lookup);
    if (!entry) continue;
    const bucket = grouped.get(entry.heading);
    const bucketSeen = seen.get(entry.heading);
    if (!bucket || bucketSeen.has(entry.bullet)) continue;
    bucketSeen.add(entry.bullet);
    bucket.push(entry);
  }

  const hasAny = Array.from(grouped.values()).some((items) => items.length > 0);
  if (!hasAny) {
    grouped.get("## 🔧 Improvements").push({
      heading: "## 🔧 Improvements",
      appName: "Repository",
      isRepo: true,
      bullet: "- 🛠️ **Repository** — Maintenance release & dependency updates",
    });
  }

  const lines = [`# 🚀 v${version} (${releaseDate})`];

  for (const { heading } of SECTIONS) {
    const items = grouped.get(heading);
    if (!items || items.length === 0) continue;
    items.sort((a, b) => {
      if (a.isRepo !== b.isRepo) return a.isRepo ? 1 : -1;
      return a.appName.localeCompare(b.appName, "en", { sensitivity: "base" });
    });
    lines.push("", heading, "");
    for (const item of items) {
      lines.push(item.bullet);
    }
  }

  lines.push("", "---", "");
  if (lastRelease.gitTag) {
    lines.push(
      `🔗 **Full Changelog:** [\`${lastRelease.gitTag}...${nextTag}\`](${repoUrl}/compare/${lastRelease.gitTag}...${nextTag})`
    );
  } else {
    lines.push(
      `🎉 **Initial Release:** [\`${nextTag}\`](${repoUrl}/commits/${nextTag})`
    );
  }

  return lines.join("\n");
}

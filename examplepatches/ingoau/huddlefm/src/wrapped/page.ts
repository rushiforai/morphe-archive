// Builds one person's Wrapped: a self-contained HTML story whose last page is their share card.
// The page draws its own PNGs for copy and save.
import {
  fillProfiles,
  fontCss,
  Images,
  type Fetcher,
  type ProfileResolver,
} from "./assets.ts";

// HuddleFM's 28x28 pixel-art logo, inlined so the Docker image doesn't need clients/.
const logoUrl =
  "data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAABwAAAAcCAYAAAByDd+UAAABM0lEQVR4nL2WvQ6CQAzHy4WRkVGfgM3ExcFnYPIRWNydmd1ZeAQnnsHBhcSNJ8DR0R0HUzzuel9I/SckwF3za3ttAUBSU3RDU3QDMEpQLzmhGjCvs4gLpkmOjDu1k/NjT6kK4ExrbAOlycoY6fP1mOUUaYSgtuqNhtvjehZY25wmq8EGosAhUC2FJhhGBKBHHgL1PjOXKCBV7WPjq9Ht9pvJxvJ8GC9q3dfZ2LRwu96thq51lFz5TdEN2mgLKRjZpq16ryhjAD2dVFGEOqaeHz6TX4u5wihNsMWBqtTJlddZZCyapUF47xVhW/VQni6LOMOaUkreKW2rfqxW2/hzjbigM5zTo6oEwGcOUr0WKp/mFwDfxv8HVKibuaGCGmucULItEPorGKEyOHL9UrhawVfYMm8sGrhQSGkH+AAAAABJRU5ErkJggg==";
import {
  clock,
  dayMonth,
  duration,
  esc,
  hourLabel,
  hoursMinutes,
  listing,
  monthName,
  n,
  short,
  times,
} from "./format.ts";
import type { UserStats } from "./stats.ts";
import { Style, type Headline } from "./style.ts";

const asset = (name: string) => Bun.file(new URL(name, import.meta.url)).text();
// The browser build (UMD), which defines window.modernScreenshot when inlined as a classic script.
const screenshotLibrary = () =>
  Bun.file(require.resolve("modern-screenshot/dist/index.js")).text();

/** Page paper: a, b, c and d are the person's four stocks; flood is solid top ink. */
type Paper = "a" | "b" | "c" | "d" | "flood";
type Page = { paper: Paper; ms: number; html: string; label: string };

const CAPABILITIES: Record<string, string> = {
  skip: "skipping",
  volume: "changing the volume",
  pause: "pausing",
  "configure-settings": "changing settings",
  clear: "clearing the queue",
  add: "adding songs",
  "manage-queue": "moving songs around",
  "end-session": "ending the session",
  outside: "using the controls from outside the huddle",
  "remove-own": "removing songs",
};

function mark(px: number) {
  return (
    `<span class="mark"><img class="logo" src="${logoUrl}" alt="" width="${px}" height="${px}">` +
    `<span>HuddleFM</span></span>`
  );
}

/** Big type printed in two inks: the main plate (read by screen readers) and the top plate. */
function ink(text: string | number, cls = "") {
  const t = esc(text);
  return (
    `<span class="reg ${cls}"><span class="plate b">${t}</span>` +
    `<span class="plate p" aria-hidden="true">${t}</span></span>`
  );
}

/** Ink type sized to fill the page width. Letters that hang below the line get room underneath. */
function fit(text: string | number, cls: Headline | "wide") {
  const desc = /[gjpqyQ,;()]/.test(String(text)) ? " desc" : "";
  return `<div class="fitbox">${ink(text, `fit ${cls}${desc}`)}</div>`;
}

/** A picture printed as two duotone plates. */
function duo(image: string | undefined, cls = "") {
  if (!image)
    return `<span class="duo blank ${cls}" aria-hidden="true"></span>`;
  return (
    `<span class="duo ${cls}" aria-hidden="true"><span class="layer b ${image}"></span>` +
    `<span class="layer p ${image}"></span></span>`
  );
}

function section(page: Page, cls = "") {
  return (
    `<section class="slide ${cls}" data-paper="${page.paper}" data-d="${page.ms}" ` +
    `data-label="${esc(page.label)}" aria-label="${esc(page.label)}">${page.html}</section>`
  );
}

async function pages(d: UserStats, im: Images, st: Style): Promise<Page[]> {
  const { user: u, totals: t } = d;
  const first = esc(short(u));
  const head = st.head;
  const out: Page[] = [];
  const singleDay = d.period.from === d.period.to;
  const period = singleDay
    ? dayMonth(d.period.from)
    : `${dayMonth(d.period.from)} to ${dayMonth(d.period.to)}`;
  const rangePhrase = singleDay ? `on ${period}` : `from ${period}`;

  // Cover
  const coverLede = st.pick(
    `${first}, this is what played in your huddles ${rangePhrase}.`,
    `${first}, here's your HuddleFM, ${rangePhrase}.`,
  );
  const yearText = String(d.year);
  const avatar = duo(await im.avatar(u, 512), "avatar big");
  out.push({
    paper: "a",
    ms: 6500,
    label: "Cover",
    html:
      st.cover === "stack"
        ? `<div class="cover-art">${avatar}</div>
        <div class="stack low">${fit("Wrapped", head)}${fit(yearText, "wide")}
          <p class="lede">${coverLede}</p><p class="hint">Tap to start</p></div>`
        : `<div class="stack">${fit(yearText, "wide")}</div>
        <div class="cover-art mid">${avatar}</div>
        <div class="stack">${fit("Wrapped", head)}
          <p class="lede">${coverLede}</p><p class="hint">Tap to start</p></div>`,
  });

  // Minutes
  const days = t.minutes / 1440;
  const fullDays = (count: number) =>
    `${count} full ${count === 1 ? "day" : "days"}`;
  const approx =
    days >= 1
      ? days % 1 > 0.5
        ? ` That's almost ${fullDays(Math.round(days))}.`
        : ` That's more than ${fullDays(Math.floor(days))}.`
      : days > 0.5
        ? " That's almost 1 full day."
        : "";
  const rankLine =
    t.rank === 1
      ? "Nobody listened more."
      : `Only ${t.rank === 2 ? "one person" : `${t.rank - 1} people`} out of ${n(t.listeners)} listened more.`;
  const months = Object.entries(d.timing.months);
  let figure: string;
  if (st.minutes === "dots" || months.length < 3) {
    // 16 across and at most 12 rows, so the dots never push the number off the page.
    const hours = t.minutes / 60;
    const per =
      [1, 2, 3, 4, 5, 6, 8, 10, 12, 24, 48].find((k) => hours / k <= 192) ?? 96;
    const count = Math.max(1, Math.round(hours / per));
    const unit = per === 1 ? "an hour" : per === 24 ? "a day" : `${per} hours`;
    figure =
      `<div class="dots" role="img" aria-label="${count} ${count === 1 ? "dot" : "dots"}, each one ${unit}">${"<i></i>".repeat(count)}</div>` +
      `<p class="aside dots-key">Each dot is ${unit}.</p>`;
  } else {
    // Only reached with three or more months, which a chart of one or two would say nothing about.
    const top = Math.max(...months.map(([, v]) => v), 1);
    const busiest = months.reduce((a, b) => (b[1] > a[1] ? b : a))[0];
    figure = `<figure class="months" aria-label="Minutes by month">${months
      .map(
        ([key, value]) =>
          `<div class="mo"><span class="mbar${key === busiest ? " pk" : ""}" style="--h:${Math.max(2, Math.round((value / top) * 100))}%"></span>` +
          `<b>${n(value)}</b><span>${monthName(key, true)}</span></div>`,
      )
      .join("")}</figure>`;
  }
  out.push({
    paper: "b",
    ms: 7000,
    label: "Minutes",
    html: `${figure}<div class="stack low">
      <p class="lede">${st.pick("You heard", "You spent")}</p>${fit(n(t.minutes), "wide")}
      <p class="lede">${st.pick("minutes of music in huddles.", "minutes listening in huddles.")}${approx}</p>
      <p class="aside">${rankLine}</p></div>`,
  });

  // Huddles and totals
  const facts: [string, string][] = [
    [n(t.plays), "songs played while you were there"],
    [n(t.distinctSongs), "different songs"],
    [n(t.artists), "different artists"],
    [n(t.added), "songs you added yourself"],
  ];
  const roundedHours = Math.round(t.huddleHours);
  const roundedMinutes = Math.max(1, Math.round(t.huddleHours * 60));
  const huddleSpan =
    roundedHours >= 1
      ? `${n(roundedHours)} ${roundedHours === 1 ? "hour" : "hours"} of ${t.huddles === 1 ? "it" : "them"}, start to finish.`
      : `${n(roundedMinutes)} ${roundedMinutes === 1 ? "minute" : "minutes"}, start to finish.`;
  out.push({
    paper: "c",
    ms: 8000,
    label: "Huddles",
    html: `<div class="stack"><p class="lede">${st.pick("You were in", "You showed up to")}</p>
      ${fit(`${t.huddles} ${t.huddles === 1 ? "huddle" : "huddles"}`, head)}
      <p class="lede">${huddleSpan}</p></div>
      <dl class="facts">${facts.map(([v, l]) => `<div><dt>${v}</dt><dd>${esc(l)}</dd></div>`).join("")}</dl>`,
  });

  // Top artist, top artists, top songs
  const [topArtist] = d.topArtists;
  if (topArtist) {
    out.push({
      paper: "d",
      ms: 7000,
      label: "Top artist",
      html: `<div class="cover-art">${duo(await im.remote(topArtist.artwork), "art big")}</div>
        <div class="stack low"><p class="lede">${st.pick("The artist you added most was", "Nobody got queued by you more than")}</p>
        ${fit(topArtist.name, head)}<p class="lede">You queued their songs ${times(topArtist.adds)}.</p></div>`,
    });
    const rows: string[] = [];
    for (const [i, artist] of d.topArtists.entries())
      rows.push(
        `<li>${st.lists === "thumbs" ? duo(await im.remote(artist.artwork, 160), "thumb") : ""}<span class="rk">${i + 1}</span>` +
          `<span class="nm">${esc(artist.name)}</span><span class="ct">${times(artist.adds)}</span></li>`,
      );
    out.push({
      paper: "b",
      ms: 8000,
      label: "Top artists",
      html: `<div class="stack">${fit("Top artists", head)}<p class="aside">The artists you added to the queue most.</p></div>
        <ol class="ranks ${st.lists}">${rows.join("")}</ol>`,
    });
  }
  if (d.topSongs.length) {
    const rows: string[] = [];
    for (const [i, song] of d.topSongs.entries())
      rows.push(
        `<li>${st.lists === "thumbs" ? duo(await im.remote(song.artwork, 160), "thumb") : ""}<span class="rk">${i + 1}</span>` +
          `<span class="nm">${esc(song.title)}<small>${esc(song.artist)}</small></span><span class="ct">${times(song.adds)}</span></li>`,
      );
    out.push({
      paper: "a",
      ms: 8500,
      label: "Top songs",
      html: `<div class="stack">${fit("Top songs", head)}<p class="aside">The songs you added to the queue most.</p></div>
        <ol class="ranks ${st.lists}">${rows.join("")}</ol>`,
    });
  }

  // Records
  const records: string[] = [];
  const { longestHuddle: lh, mostAdds, longestSong } = d.records;
  if (lh) {
    const names = lh.people.map(short);
    const company =
      lh.peopleCount === 0
        ? "just you and the bot"
        : lh.peopleCount > 3
          ? `with ${names.slice(0, 2).join(", ")} and ${lh.peopleCount - 2} ${lh.peopleCount - 2 === 1 ? "other" : "others"}`
          : `with ${listing(names)}`;
    const faces: string[] = [];
    for (const person of lh.people.slice(0, 5))
      faces.push(duo(await im.avatar(person, 192), "face"));
    records.push(`<div class="rec"><p class="cap">Longest huddle</p>${ink(hoursMinutes(lh.seconds), "num wide")}
      <p>On ${dayMonth(lh.date)}, ${n(lh.songs)} ${lh.songs === 1 ? "song" : "songs"}, ${esc(company)}.</p><div class="faces">${faces.join("")}</div></div>`);
  }
  if (mostAdds)
    records.push(`<div class="rec"><p class="cap">Most songs you added to one huddle</p>${ink(mostAdds.count, "num wide")}
      <p>On ${dayMonth(mostAdds.date)}.</p></div>`);
  if (longestSong)
    records.push(`<div class="rec"><p class="cap">Longest track you queued</p>${ink(duration(longestSong.seconds), "num wide")}
      <p>${esc(longestSong.title)} by ${esc(longestSong.artist)}.</p></div>`);
  if (records.length)
    out.push({
      paper: "c",
      ms: 10000,
      label: "Records",
      html: `<div class="stack">${fit("Your records", head)}</div><div class="recs">${records.join("")}</div>`,
    });

  // Timing
  if (t.plays > 0) {
    const { hours, weekdays } = d.timing;
    const peak = hours.indexOf(Math.max(...hours));
    const dayNames = [
      "Monday",
      "Tuesday",
      "Wednesday",
      "Thursday",
      "Friday",
      "Saturday",
      "Sunday",
    ];
    const busiestDay = weekdays.indexOf(Math.max(...weekdays));
    const [busiestMonth, busiestMinutes] = months.reduce(
      (a, b) => (b[1] > a[1] ? b : a),
      ["", 0],
    );
    const late = d.timing.latest;
    const lateLine = late
      ? `<p class="aside">Latest night: you queued ${esc(late.title)} by ${esc(late.artist)} at ${clock(late.time)} on ${dayMonth(late.time)}.</p>`
      : "";
    const bars = (
      values: number[],
      top: number,
      peakAt: number,
      title: (v: number) => string,
    ) =>
      values
        .map(
          (v, k) =>
            `<span class="bar${k === peakAt ? " pk" : ""}" style="--h:${Math.max(2, Math.round((v / (top || 1)) * 100))}%" title="${title(v)}"></span>`,
        )
        .join("");
    const monthLine = busiestMonth ? monthName(busiestMonth) : "";
    const hoursSummary = monthLine
      ? `${dayNames[busiestDay]}s were your biggest day, and ${monthLine} your biggest month, with ${n(busiestMinutes)} minutes.`
      : `${dayNames[busiestDay]}s were your biggest day.`;
    const weekSummary = monthLine
      ? `Things got busiest around ${hourLabel(peak)}, and ${monthLine} was your biggest month, with ${n(busiestMinutes)} minutes.`
      : `Things got busiest around ${hourLabel(peak)}.`;
    out.push({
      paper: "b",
      ms: 9000,
      label: "Timing",
      html:
        st.timing === "hours"
          ? `<div class="stack"><p class="lede">Your huddles peaked at</p>${fit(hourLabel(peak), "wide")}</div>
          <figure class="clock" aria-label="Minutes listened by hour of day, peaking at ${hourLabel(peak)}">
            <div class="bars">${bars(hours, Math.max(...hours), peak, (v) => `${n(Math.round(v))} min`)}</div>
          <div class="ticks"><span>12am</span><span>6am</span><span>12pm</span><span>6pm</span><span>12am</span></div></figure>
          <div class="stack"><p class="lede">${hoursSummary}</p>${lateLine}</div>`
          : `<div class="stack"><p class="lede">Your biggest day was</p>${fit(dayNames[busiestDay]!, head)}</div>
          <figure class="clock week" aria-label="Minutes listened by day of the week, peaking on ${dayNames[busiestDay]}">
            <div class="bars">${bars(weekdays, Math.max(...weekdays), busiestDay, (v) => `${n(Math.round(v))} min`)}</div>
            <div class="ticks">${dayNames.map((day) => `<span>${day.slice(0, 3)}</span>`).join("")}</div></figure>
          <div class="stack"><p class="lede">${weekSummary}</p>${lateLine}</div>`,
    });
  }

  // People vs autoplay
  const hv = d.humanVsAlgo;
  if (hv.human + hv.algorithm) {
    const algo = Math.round((hv.algorithm / (hv.human + hv.algorithm)) * 100);
    out.push({
      paper: "d",
      ms: 8000,
      label: "Human vs algorithm",
      html: `<div class="stack">${fit(`${algo}%`, "wide")}
        <p class="lede">of what you heard was picked by autoplay.${algo < 50 ? " People picked the rest." : ""}</p></div>
        <div class="split" role="img" aria-label="${100 - algo}% picked by people, ${algo}% by autoplay">
          <span class="hum" style="--w:${100 - algo}%"></span><span class="alg" style="--w:${algo}%"></span></div>
        <div class="legend"><span><i class="hum"></i>People, ${n(hv.human)} songs</span><span><i class="alg"></i>Autoplay, ${n(hv.algorithm)} songs</span></div>
        <p class="aside">${n(hv.yours)} of the people-picked songs were yours.</p>`,
    });
  }

  // This person's songs, skipped
  const sk = d.skippedYou;
  if (sk.ofPlayed) {
    const who = sk.topSkipper
      ? `<div class="who">${duo(await im.avatar(sk.topSkipper, 192), "face lg")}
        <p>${esc(short(sk.topSkipper))} skipped you the most, ${times(sk.topSkipper.count ?? 0)}.</p></div>`
      : "";
    // Glyph-art titles print as boxes, and one skip isn't a pattern.
    const ms =
      sk.mostSkipped &&
      !/[─-◿]/.test(sk.mostSkipped.title) &&
      sk.mostSkipped.count > 1
        ? sk.mostSkipped
        : undefined;
    out.push({
      paper: "b",
      ms: 8000,
      label: "Skipped",
      html: `<div class="stack">${fit(n(sk.count), "wide")}
        <p class="lede">of the ${n(sk.ofPlayed)} songs you queued were skipped by someone else. That's ${Math.round((sk.count / sk.ofPlayed) * 100)}%.</p></div>
        ${who}<div class="stack"><p class="aside">You skipped your own songs ${times(sk.self)}.</p>
        ${ms ? `<p class="aside">Most skipped: ${esc(ms.title)} by ${esc(ms.artist)}, ${times(ms.count)}.</p>` : ""}</div>`,
    });
  }

  // At the controls
  const c = d.controls;
  const items = (
    [
      [
        c.skips,
        "skips",
        c.skipsAutoplay ? `${n(c.skipsAutoplay)} were autoplay picks` : "",
      ],
      [c.seeks, "seeks", ""],
      [
        c.volume,
        "volume changes",
        `${n(c.volumeDown)} down, ${n(c.volumeUp)} up`,
      ],
      [
        c.removed,
        "songs removed",
        c.removedOthers ? `${n(c.removedOthers)} weren't yours` : "",
      ],
      [c.paused, "pauses", ""],
      [c.playSomething, "times you hit Play something", ""],
      [c.reorders, "songs moved in the queue", ""],
      [c.previous, "times you went back a song", ""],
      [c.liked, "songs liked", ""],
      [c.hostClaimed, "times you took over as host", ""],
      [c.shuffles, "shuffles", ""],
      [c.cleared, "queues cleared", ""],
      [c.videoMode, "times you switched to video", ""],
    ] as [number, string, string][]
  )
    .filter(([v]) => v)
    .sort((a, b) => b[0] - a[0])
    .slice(0, 8);
  if (items.length) {
    const ratio = (a: number, b: number) => Math.round(a / b);
    const volumeLine =
      c.volumeDown > 0 && c.volumeUp > 0 && c.volumeDown >= 2 * c.volumeUp
        ? `You turned the volume down ${ratio(c.volumeDown, c.volumeUp)} times as often as up.`
        : c.volumeUp > 0 && c.volumeDown > 0 && c.volumeUp >= 2 * c.volumeDown
          ? `You turned the volume up ${ratio(c.volumeUp, c.volumeDown)} times as often as down.`
          : "";
    out.push({
      paper: "a",
      ms: 9500,
      label: "Controls",
      html: `<div class="stack">${fit("At the controls", head)}</div>
        <dl class="facts tight">${items
          .map(
            ([v, l, s]) =>
              `<div><dt>${n(v)}</dt><dd>${esc(l)}${s ? `<small>${esc(s)}</small>` : ""}</dd></div>`,
          )
          .join(
            "",
          )}</dl>${volumeLine ? `<p class="aside">${volumeLine}</p>` : ""}`,
    });
  }

  // Communism mode
  const cm = d.communism;
  if (cm.you > 0 || cm.everyone > 0)
    out.push({
      paper: "flood",
      ms: cm.you ? 8000 : 7000,
      label: "Communism",
      html: cm.you
        ? `<div class="stack low"><p class="lede">You started communism mode</p>${fit(times(cm.you), head)}
          <p class="lede">Everyone in the huddle could do everything, and nobody could take over as host.</p>
          <p class="aside">${
            cm.rank === 1
              ? "Nobody started it more."
              : `${cm.comrades} ${cm.comrades === 1 ? "person" : "people"} started it ${cm.everyone} ${cm.everyone === 1 ? "time" : "times"} in all. Only ${cm.rank! - 1} of them started it more than you.`
          }</p></div>`
        : `<div class="stack low"><p class="lede">You never started communism mode.</p>${fit(n(cm.everyone), "wide")}
          <p class="lede">${cm.everyone === 1 ? "huddle" : "huddles"} went that way anyway, started by ${cm.comrades} ${cm.comrades === 1 ? "person" : "people"}.</p></div>`,
    });

  // Denied
  const deniedTotal = d.denied.reduce((a, [, v]) => a + v, 0);
  if (deniedTotal) {
    const top = d.denied[0]![1];
    const label = (key: string) => {
      const text = CAPABILITIES[key] ?? key;
      return text[0]!.toUpperCase() + text.slice(1);
    };
    out.push({
      paper: "b",
      ms: 9000,
      label: "Denied",
      html: `<div class="stack"><p class="lede">HuddleFM said no to you</p>${fit(times(deniedTotal), head)}
        <p class="lede">Here's what you tried to do:</p></div>
        <ul class="hbars">${d.denied
          .map(
            ([key, v]) =>
              `<li><span class="lbl">${esc(label(key))}</span><span class="track"><span class="fill" style="--w:${Math.round((v / top) * 100)}%"></span></span><span class="v">${v}</span></li>`,
          )
          .join("")}</ul>`,
    });
  } else if (d.deniedEveryone.length) {
    const [key, v] = d.deniedEveryone[0]!;
    const all = d.deniedEveryone.reduce((a, [, x]) => a + x, 0);
    out.push({
      paper: "b",
      ms: 7000,
      label: "Denied",
      html: `<div class="stack low"><p class="lede">Times HuddleFM said no to you</p>${fit("0", "wide")}
        <p class="lede">Everyone else was told no ${n(all)} times. Most of it was over ${esc(CAPABILITIES[key] ?? key)}: ${n(v)} times.</p></div>`,
    });
  }

  // People
  const [buddy, ...regulars] = d.people.buddies;
  if (buddy) {
    const dj = d.people.dj;
    const djLine = !dj
      ? ""
      : dj.id !== buddy.id
        ? `<p class="aside">${esc(short(dj))} added more of the songs you heard than anyone else: ${n(dj.count ?? 0)}.</p>`
        : `<p class="aside">They also added more of the songs you heard than anyone else: ${n(dj.count ?? 0)}.</p>`;
    const crew: string[] = [];
    for (const person of regulars.slice(0, 4))
      crew.push(
        `<li>${duo(await im.avatar(person, 192), "face")}<span>${esc(short(person))}</span><small>${person.count} ${person.count === 1 ? "huddle" : "huddles"}</small></li>`,
      );
    out.push({
      paper: "c",
      ms: 9000,
      label: "People",
      html: `<div class="cover-art">${duo(await im.avatar(buddy, 512), "avatar big")}</div>
        <div class="stack low"><p class="lede">${st.pick("You shared the most huddles with", "Your most regular huddle buddy was")}</p>
        ${fit(short(buddy), head)}<p class="lede">${buddy.count} ${buddy.count === 1 ? "huddle" : "huddles"} together.</p>${djLine}</div>
        ${crew.length ? `<div class="crew-wrap"><p class="aside">Your other regulars:</p><ul class="crew">${crew.join("")}</ul></div>` : ""}`,
    });
  }

  // Order varies a little, and neighbouring pages never share a paper.
  const swap = (a: string, b: string) => {
    const i = out.findIndex((p) => p.label === a);
    const j = out.findIndex((p) => p.label === b);
    if (i >= 0 && j >= 0) [out[i], out[j]] = [out[j]!, out[i]!];
  };
  if (st.swapMiddle) swap("Timing", "Human vs algorithm");
  if (st.swapLate) swap("Skipped", "Controls");
  const other: Record<string, Paper> = { a: "c", b: "d", c: "a", d: "b" };
  for (let k = 1; k < out.length; k++)
    if (out[k]!.paper === out[k - 1]!.paper && out[k]!.paper !== "flood")
      out[k]!.paper = other[out[k]!.paper]!;
  return out;
}

/** The 1080x1920 share card, shown scaled down on the last page and drawn full size when copied. */
async function card(d: UserStats, im: Images, st: Style) {
  const { user: u, totals: t } = d;
  const lh = d.records.longestHuddle;
  const facts: [string, string][] = [
    [n(t.huddles), "huddles"],
    [n(t.added), "songs added"],
  ];
  if (lh) facts.push([hoursMinutes(lh.seconds), "longest huddle"]);
  const list = (items: string[]) =>
    items
      .map((item, i) => `<li><b>${i + 1}</b><span>${esc(item)}</span></li>`)
      .join("");
  const cols: string[] = [];
  if (d.topArtists.length)
    cols.push(
      `<div><h2>Most added artists</h2><ol>${list(d.topArtists.map((a) => a.name))}</ol></div>`,
    );
  if (d.topSongs.length)
    cols.push(
      `<div><h2>Most added songs</h2><ol>${list(d.topSongs.map((s) => s.title))}</ol></div>`,
    );
  const footRange =
    d.period.from === d.period.to
      ? `${dayMonth(d.period.from)} ${d.year}`
      : `${dayMonth(d.period.from)} to ${dayMonth(d.period.to)} ${d.year}`;
  const html = `
    <div class="card-head ${st.card}">${duo(await im.avatar(u, 512))}
      <div class="stack"><p class="who-line">${esc(short(u))}'s year on HuddleFM</p>${fit(`Wrapped ${d.year}`, st.head)}</div></div>
    <div class="stack">${fit(n(t.minutes), "wide")}<p class="lede">minutes of music in huddles</p></div>
    ${cols.length ? `<div class="card-cols">${cols.join("")}</div>` : ""}
    <dl class="facts" style="grid-template-columns:repeat(${facts.length},auto);justify-content:space-between;margin-top:0">${facts
      .map(([v, l]) => `<div><dt>${v}</dt><dd>${esc(l)}</dd></div>`)
      .join("")}</dl>
    <div class="card-foot">${mark(84)}<p>#${t.rank} of ${n(t.listeners)} ${t.listeners === 1 ? "listener" : "listeners"}<br>${footRange}</p></div>`;
  return `<div class="frame card" style="width:1080px;height:1920px;max-width:none;aspect-ratio:auto">${section(
    { paper: "b", ms: 0, label: "Share card", html },
    "on",
  )}</div>`;
}

const COPY_ICON =
  '<svg viewBox="0 0 24 24" aria-hidden="true"><rect x="8" y="8" width="12" height="12" rx="1"/><path d="M16 8V5a1 1 0 0 0-1-1H5a1 1 0 0 0-1 1v10a1 1 0 0 0 1 1h3"/></svg>';
const SAVE_ICON =
  '<svg viewBox="0 0 24 24" aria-hidden="true"><path d="M12 4v11M7 10l5 5 5-5M5 20h14"/></svg>';

export type BuildOptions = {
  fetcher: Fetcher;
  resolveProfile?: ProfileResolver;
};

/** One person's Wrapped as a single self-contained HTML file. */
export async function buildWrapped(stats: UserStats, options: BuildOptions) {
  const d = structuredClone(stats);
  await fillProfiles(d, options.resolveProfile);
  const st = new Style(d.user.id, d.year);
  const im = new Images(options.fetcher);
  const first = short(d.user);
  const list = await pages(d, im, st);
  const shareCard = await card(d, im, st);
  list.push({
    paper: list.at(-1)!.paper === "a" ? "d" : "a",
    ms: 0,
    label: "Your card",
    html: `<div class="stack">${fit("That's a wrap", st.head)}<p class="lede">Save or copy your card and post it in the huddle thread.</p></div>
      <div class="card-img" role="img" aria-label="${esc(first)}'s HuddleFM Wrapped card: ${n(d.totals.minutes)} minutes${
        d.topArtists[0] ? `, top artist ${esc(d.topArtists[0].name)}` : ""
      }">${shareCard}</div>
      <div class="ctas"><button class="cta primary" type="button" data-act="save">Save image</button>
        <button class="cta primary" type="button" data-act="copy">Copy image</button>
        <button class="cta wide-cta" type="button" data-replay>Watch again</button></div>`,
  });
  const who =
    first
      .toLowerCase()
      .replace(/[^a-z0-9]+/g, "-")
      .replace(/^-|-$/g, "") || "you";
  const visibleTexts = list.map((page) => page.html.replace(/<[^>]+>/g, " "));
  const [css, fitJs, storyJs, screenshot, fonts] = await Promise.all([
    asset("./story.css"),
    asset("./fit.js"),
    asset("./story-client.js"),
    screenshotLibrary(),
    fontCss(visibleTexts, options.fetcher),
  ]);
  const html = `<!doctype html>
<html lang="en"><head><meta charset="utf-8">
<meta name="viewport" content="width=device-width,initial-scale=1,viewport-fit=cover">
<title>${esc(first)}'s HuddleFM Wrapped</title>
<meta name="color-scheme" content="light">
<style>
${fonts}
${css}
${st.css()}
${im.css()}
</style></head><body>
${st.svg()}
<main class="frame" aria-roledescription="story" data-who="${who}">
  <div class="chrome"><div class="prog"></div>
    <div class="bar-row">${mark(28)}<div class="tools">
      <button class="icon" type="button" data-act="copy" aria-label="Copy image of this page" title="Copy image">${COPY_ICON}</button>
      <button class="icon" type="button" data-act="save" aria-label="Save image of this page" title="Save image">${SAVE_ICON}</button>
      <button class="pause" type="button" aria-label="Pause"></button></div></div></div>
  ${list.map((page) => section(page, page.label === "Your card" ? "outro" : "")).join("\n")}
  <p class="toast" role="status"></p>
  <p class="sr" aria-live="polite" style="position:absolute;width:1px;height:1px;overflow:hidden;clip:rect(0 0 0 0)"></p>
</main>
<script>${screenshot}</script>
<script>${fitJs}${storyJs}</script>
</body></html>`;
  return { html, pages: list.length, style: st.describe(), name: first };
}

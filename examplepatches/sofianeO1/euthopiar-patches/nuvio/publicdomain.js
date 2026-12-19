// SF Public Domain - Internet Archive provider for Nuvio-compatible apps.
// Only searches Internet Archive film collections of public-domain works.

var IA_COLLECTIONS = [
  "feature_films",
  "Film_Noir",
  "SciFi_Horror",
  "Comedy_Films",
  "silent_films",
  "classic_cartoons",
  "animationandcartoons"
];

function normalize(text) {
  return String(text || "")
    .toLowerCase()
    .replace(/&/g, " and ")
    .replace(/[^a-z0-9 ]/g, " ")
    .replace(/\s+/g, " ")
    .trim();
}

async function getJson(url) {
  var res = await fetch(url, { headers: { "Accept": "application/json" } });
  if (!res || !res.ok) throw new Error("HTTP " + (res ? res.status : "?") + " for " + url);
  return await res.json();
}

async function getMovieInfo(tmdbId) {
  if (typeof TMDB_API_KEY === "undefined" || !TMDB_API_KEY) return null;
  var data = await getJson(
    "https://api.themoviedb.org/3/movie/" + tmdbId + "?api_key=" + TMDB_API_KEY
  );
  var year = data.release_date ? parseInt(data.release_date.substring(0, 4), 10) : null;
  var titles = [data.title, data.original_title].filter(function (t, i, all) {
    return t && all.indexOf(t) === i;
  });
  return { titles: titles, year: year };
}

async function searchArchive(title, year) {
  var cleanTitle = String(title).replace(/["\\]/g, " ");
  var query =
    'title:("' + cleanTitle + '") AND mediatype:(movies) AND collection:(' +
    IA_COLLECTIONS.join(" OR ") + ")";
  var url =
    "https://archive.org/advancedsearch.php?q=" + encodeURIComponent(query) +
    "&fl[]=identifier&fl[]=title&fl[]=year&fl[]=downloads&rows=15&output=json";
  var data = await getJson(url);
  var docs = (data.response && data.response.docs) || [];
  var wanted = normalize(title);

  return docs
    .filter(function (doc) {
      var t = normalize(doc.title);
      if (!t || (t.indexOf(wanted) === -1 && wanted.indexOf(t) === -1)) return false;
      if (year && doc.year) {
        var y = parseInt(doc.year, 10);
        if (!isNaN(y) && Math.abs(y - year) > 1) return false;
      }
      return true;
    })
    .sort(function (a, b) { return (b.downloads || 0) - (a.downloads || 0); })
    .slice(0, 4);
}

function qualityFrom(file) {
  var h = parseInt(file.height, 10);
  if (!isNaN(h)) {
    if (h >= 1000) return "1080p";
    if (h >= 700) return "720p";
    if (h >= 460) return "480p";
    return h + "p";
  }
  if (/512kb/i.test(file.name)) return "360p";
  return "SD";
}

function sizeFrom(bytes) {
  var b = parseInt(bytes, 10);
  if (isNaN(b)) return undefined;
  if (b > 1073741824) return (b / 1073741824).toFixed(2) + " GB";
  return Math.round(b / 1048576) + " MB";
}

async function streamsForItem(doc) {
  var meta = await getJson("https://archive.org/metadata/" + encodeURIComponent(doc.identifier));
  var files = meta.files || [];
  return files
    .filter(function (f) {
      return /\.mp4$/i.test(f.name) && !/sample|trailer/i.test(f.name);
    })
    .map(function (f) {
      var quality = qualityFrom(f);
      return {
        name: "Internet Archive",
        title: (doc.title || doc.identifier) + "\n" + quality + " • Pubblico dominio",
        url:
          "https://archive.org/download/" + encodeURIComponent(doc.identifier) + "/" +
          f.name.split("/").map(encodeURIComponent).join("/"),
        quality: quality,
        size: sizeFrom(f.size),
        provider: "sf-publicdomain",
        type: "direct"
      };
    });
}

function getStreams(tmdbId, mediaType, season, episode) {
  if (mediaType !== "movie") return Promise.resolve([]);

  return getMovieInfo(tmdbId)
    .then(async function (info) {
      if (!info || info.titles.length === 0) return [];
      var seen = {};
      var docs = [];
      for (var i = 0; i < info.titles.length; i++) {
        var found = await searchArchive(info.titles[i], info.year);
        found.forEach(function (d) {
          if (!seen[d.identifier]) { seen[d.identifier] = true; docs.push(d); }
        });
        if (docs.length > 0) break;
      }
      var results = await Promise.all(docs.map(function (d) {
        return streamsForItem(d).catch(function () { return []; });
      }));
      return [].concat.apply([], results);
    })
    .catch(function (error) {
      console.error("[SF Public Domain] " + error.message);
      return [];
    });
}

module.exports = { getStreams: getStreams };

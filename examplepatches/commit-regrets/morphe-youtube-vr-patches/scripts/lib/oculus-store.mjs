// scripts/lib/oculus-store.mjs
// The Meta Quest Store question this repository asks, in one place: which binary is the newest
// uploaded to the app's LIVE release channel. Two scripts read the answer -- the version
// checker (scripts/check-upstream-version.mjs) and the APK fetcher (scripts/fetch-stock-apk.mjs)
// -- and they must never disagree, so the request lives here.
//
// No login is involved: the app token below is Meta's own store client token, good for reading
// public app metadata. Downloading a binary is different -- that needs the user's own session
// (see fetch-stock-apk.mjs), which is why the two halves are separate.

export const APP_ID = '2002317119880945';
const STORE_ACCESS_TOKEN = 'OC|752908224809889|';
const GRAPHQL_ENDPOINT = 'https://graph.oculus.com/graphql';
const DOC_ID_RELEASE_CHANNELS = '3828663700542720';

export async function fetchLatestStoreBinary() {
  const body = new URLSearchParams({
    access_token: STORE_ACCESS_TOKEN,
    doc_id: DOC_ID_RELEASE_CHANNELS,
    variables: JSON.stringify({ applicationID: APP_ID }),
  });

  const res = await fetch(GRAPHQL_ENDPOINT, {
    method: 'POST',
    headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
    body: body.toString(),
  });

  if (!res.ok) {
    throw new Error(`Meta Quest Store API returned HTTP ${res.status}: ${res.statusText}`);
  }

  const data = await res.json();
  const channels = data?.data?.node?.release_channels?.nodes;
  if (!channels || channels.length === 0) {
    throw new Error('No release channels found in Meta Quest Store response');
  }

  const liveChannel = channels.find((c) => c.channel_name === 'LIVE') || channels[0];
  const binary = liveChannel.latest_supported_binary;
  if (!binary || !binary.version) {
    throw new Error(`No latest_supported_binary found in channel "${liveChannel.channel_name}"`);
  }

  return {
    channel: liveChannel.channel_name,
    channelId: liveChannel.id,
    version: binary.version,
    versionCode: binary.version_code,
    createdDate: binary.created_date ? new Date(binary.created_date * 1000).toISOString() : null,
    binaryId: binary.id,
  };
}

/*
 * Morphe Visual Settings Editor: web preview.
 *
 * Everything below reads catalogue.json, which tools/extract_catalogue.py generates from a
 * morphe-patches checkout. Nothing about a preference (key, type, default, title, summary,
 * entries, dependencies) is typed by hand here. This file only adds the *visual* layer:
 *
 *   SECTIONS   which catalogue screens feed each Live View tab
 *   ADAPTERS   which preference keys have a visual adapter, and of which kind
 *   SCENES     the mock YouTube UI each tab draws, tagging components with their key
 *
 * Any preference without an adapter falls back to its ordinary widget under "Misc".
 */
import "./motion.js"; // runs first: the files keep their old order (tools/esm/convert.js)
import { INAPP, expose } from "./env.js";
import { textOf } from "./text-plan.js";
import { hook } from "./hooks.js";
import { lifetime } from "./motion.js";
import { SCN, SCN_KNOWS } from "./stories/kit.js";
import { OFF_LIST, addYtApp, availOk, inVersion } from "./stories/version.js";
import { DEMOS } from "./demos/gestures.js";
import { isNote } from "./list-dialogs.js";
// Data, state and shared helpers: icons, screens, adapters, list designs, the component helper and the animation clock.
// The editor is split into plain scripts loaded in order (see index.html); they share one global scope.


// ------------------------------------------------------------------ icons
const P = {
  wifi: "M1 9l2 2c4.97-4.97 13.03-4.97 18 0l2-2C16.93 2.93 7.08 2.93 1 9zm8 8 3 3 3-3a4.237 4.237 0 0 0-6 0zm-4-4 2 2a7.074 7.074 0 0 1 10 0l2-2C15.14 9.14 8.87 9.14 5 13z",
  power: "M13 3h-2v10h2V3zm4.83 2.17-1.42 1.42A6.92 6.92 0 0 1 19 12c0 3.87-3.13 7-7 7s-7-3.13-7-7c0-2.17.99-4.1 2.58-5.42L6.17 5.17A8.93 8.93 0 0 0 3 12a9 9 0 0 0 18 0c0-2.74-1.23-5.18-3.17-6.83z",
  // Ghost mode (Morphe 2.5): a ghost with two eyes cut out
  ghost: "M4 22V10a8 8 0 0 1 16 0v12l-2.67-2-2.66 2L12 20l-2.67 2-2.66-2zM10.5 10.5a1.5 1.5 0 1 0-3 0 1.5 1.5 0 1 0 3 0zm6 0a1.5 1.5 0 1 0-3 0 1.5 1.5 0 1 0 3 0z",
  reset: "M12 5V1L7 6l5 5V7c3.31 0 6 2.69 6 6s-2.69 6-6 6-6-2.69-6-6H4c0 4.42 3.58 8 8 8s8-3.58 8-8-3.58-8-8-8z",
  cast: "M1 18v3h3c0-1.66-1.34-3-3-3zm0-4v2c2.76 0 5 2.24 5 5h2c0-3.87-3.13-7-7-7zm0-4v2c4.97 0 9 4.03 9 9h2c0-6.08-4.93-11-11-11zm20-7H3c-1.1 0-2 .9-2 2v3h2V5h18v14h-7v2h7c1.1 0 2-.9 2-2V5c0-1.1-.9-2-2-2z",
  cc: "M19 4H5c-1.11 0-2 .9-2 2v12c0 1.1.89 2 2 2h14c1.1 0 2-.9 2-2V6c0-1.1-.9-2-2-2zm-8 7H9.5v-.5h-2v3h2V13H11v1c0 .55-.45 1-1 1H7c-.55 0-1-.45-1-1v-4c0-.55.45-1 1-1h3c.55 0 1 .45 1 1v1zm7 0h-1.5v-.5h-2v3h2V13H18v1c0 .55-.45 1-1 1h-3c-.55 0-1-.45-1-1v-4c0-.55.45-1 1-1h3c.55 0 1 .45 1 1v1z",
  gear: "M19.14 12.94c.04-.3.06-.61.06-.94 0-.32-.02-.64-.07-.94l2.03-1.58a.49.49 0 0 0 .12-.61l-1.92-3.32a.49.49 0 0 0-.59-.22l-2.39.96c-.5-.38-1.03-.7-1.62-.94l-.36-2.54a.48.48 0 0 0-.48-.41h-3.84c-.24 0-.43.17-.47.41l-.36 2.54c-.59.24-1.13.57-1.62.94l-2.39-.96a.49.49 0 0 0-.59.22L2.74 8.87c-.12.21-.08.47.12.61l2.03 1.58c-.05.3-.09.63-.09.94s.02.64.07.94l-2.03 1.58a.49.49 0 0 0-.12.61l1.92 3.32c.12.22.37.29.59.22l2.39-.96c.5.38 1.03.7 1.62.94l.36 2.54c.05.24.24.41.48.41h3.84c.24 0 .44-.17.47-.41l.36-2.54c.59-.24 1.13-.56 1.62-.94l2.39.96c.22.08.47 0 .59-.22l1.92-3.32c.12-.22.07-.47-.12-.61l-2.01-1.58zM12 15.6a3.6 3.6 0 1 1 0-7.2 3.6 3.6 0 0 1 0 7.2z",
  down: "M7.41 8.59 12 13.17l4.59-4.58L18 10l-6 6-6-6 1.41-1.41z",
  full: "M7 14H5v5h5v-2H7v-3zm-2-4h2V7h3V5H5v5zm12 7h-3v2h5v-5h-2v3zM14 5v2h3v3h2V5h-5z",
  prev: "M6 6h2v12H6zm3.5 6 8.5 6V6z",
  next: "M6 18l8.5-6L6 6v12zM16 6v12h2V6h-2z",
  play: "M8 5v14l11-7z",
  pause: "M6 19h4V5H6v14zm8-14v14h4V5h-4z",
  like: "M1 21h4V9H1v12zm22-11c0-1.1-.9-2-2-2h-6.31l.95-4.57.03-.32c0-.41-.17-.79-.44-1.06L14.17 1 7.59 7.59C7.22 7.95 7 8.45 7 9v10c0 1.1.9 2 2 2h9c.83 0 1.54-.5 1.84-1.22l3.02-7.05c.09-.23.14-.47.14-.73v-2z",
  dislike: "M15 3H6c-.83 0-1.54.5-1.84 1.22l-3.02 7.05c-.09.23-.14.47-.14.73v2c0 1.1.9 2 2 2h6.31l-.95 4.57-.03.32c0 .41.17.79.44 1.06L9.83 23l6.59-6.59c.36-.36.58-.86.58-1.41V5c0-1.1-.9-2-2-2zm4 0v12h4V3h-4z",
  share: "M14 9V5l7 7-7 7v-4.1c-5 0-8.5 1.6-11 5.1 1-5 4-10 11-11z",
  dl: "M5 20h14v-2H5v2zM19 9h-4V3H9v6H5l7 7 7-7z",
  comment: "M21.99 4c0-1.1-.89-2-1.99-2H4c-1.1 0-2 .9-2 2v12c0 1.1.9 2 2 2h14l4 4-.01-18z",
  more: "M12 8c1.1 0 2-.9 2-2s-.9-2-2-2-2 .9-2 2 .9 2 2 2zm0 2c-1.1 0-2 .9-2 2s.9 2 2 2 2-.9 2-2-.9-2-2-2zm0 6c-1.1 0-2 .9-2 2s.9 2 2 2 2-.9 2-2-.9-2-2-2z",
  moreh: "M6 10c-1.1 0-2 .9-2 2s.9 2 2 2 2-.9 2-2-.9-2-2-2zm12 0c-1.1 0-2 .9-2 2s.9 2 2 2 2-.9 2-2-.9-2-2-2zm-6 0c-1.1 0-2 .9-2 2s.9 2 2 2 2-.9 2-2-.9-2-2-2z",
  home: "M10 20v-6h4v6h5v-8h3L12 3 2 12h3v8z",
  plus: "M19 13h-6v6h-2v-6H5v-2h6V5h2v6h6v2z",
  subs: "M20 8H4V6h16v2zm-2-6H6v2h12V2zm4 10v8c0 1.1-.9 2-2 2H4c-1.1 0-2-.9-2-2v-8c0-1.1.9-2 2-2h16c1.1 0 2 .9 2 2zm-6 4-6-3.27v6.53L16 16z",
  dragh: "M20 9H4v2h16V9zM4 15h16v-2H4v2z",
  you: "M12 12c2.21 0 4-1.79 4-4s-1.79-4-4-4-4 1.79-4 4 1.79 4 4 4zm0 2c-2.67 0-8 1.34-8 4v2h16v-2c0-2.66-5.33-4-8-4z",
  bell: "M12 22c1.1 0 2-.9 2-2h-4c0 1.1.89 2 2 2zm6-6v-5c0-3.07-1.64-5.64-4.5-6.32V4c0-.83-.67-1.5-1.5-1.5s-1.5.67-1.5 1.5v.68C7.63 5.36 6 7.92 6 11v5l-2 2v1h16v-1l-2-2z",
  // Transcript search (Morphe's morphe_transcript_search icon, its strokes as outlines), and the play triangle as an outline
  trsearch: "M11 2a9 9 0 1 0 0 18 9 9 0 0 0 0-18zm0 2a7 7 0 1 1 0 14 7 7 0 0 1 0-14zM17.37 15.95l4.34 4.34a1 1 0 0 1-1.42 1.42l-4.34-4.34zM7.6 8.55h6.8a.85.85 0 0 1 0 1.7H7.6a.85.85 0 0 1 0-1.7zM7.6 11.75h4.6a.85.85 0 0 1 0 1.7H7.6a.85.85 0 0 1 0-1.7z",
  playo: "M10 8.64L15.27 12 10 15.36V8.64M8 5v14l11-7L8 5z",
  search: "M15.5 14h-.79l-.28-.27A6.47 6.47 0 0 0 16 9.5 6.5 6.5 0 1 0 9.5 16c1.61 0 3.09-.59 4.23-1.57l.27.28v.79l5 4.99L20.49 19l-4.99-5zm-6 0C7.01 14 5 11.99 5 9.5S7.01 5 9.5 5 14 7.01 14 9.5 11.99 14 9.5 14z",
  mic: "M12 14c1.66 0 2.99-1.34 2.99-3L15 5c0-1.66-1.34-3-3-3S9 3.34 9 5v6c0 1.66 1.34 3 3 3zm5.3-3c0 3-2.54 5.1-5.3 5.1S6.7 14 6.7 11H5c0 3.41 2.72 6.23 6 6.72V21h2v-3.28c3.28-.48 6-3.3 6-6.72h-1.7z",
  loop: "M12 4V1L8 5l4 4V6c3.31 0 6 2.69 6 6 0 1.01-.25 1.97-.7 2.8l1.46 1.46A7.93 7.93 0 0 0 20 12c0-4.42-3.58-8-8-8zm0 14c-3.31 0-6-2.69-6-6 0-1.01.25-1.97.7-2.8L5.24 7.74A7.93 7.93 0 0 0 4 12c0 4.42 3.58 8 8 8v3l4-4-4-4v3z",
  mute: "M16.5 12c0-1.77-1.02-3.29-2.5-4.03v2.21l2.45 2.45c.03-.2.05-.41.05-.63zm2.5 0c0 .94-.2 1.82-.54 2.64l1.51 1.51A8.8 8.8 0 0 0 21 12c0-4.28-2.99-7.86-7-8.77v2.06c2.89.86 5 3.54 5 6.71zM4.27 3 3 4.27 7.73 9H3v6h4l5 5v-6.73l4.25 4.25c-.67.52-1.42.93-2.25 1.18v2.06a8.99 8.99 0 0 0 3.69-1.81L19.73 21 21 19.73l-9-9L4.27 3zM12 4 9.91 6.09 12 8.18V4z",
  vol: "M3 9v6h4l5 5V4L7 9H3zm13.5 3c0-1.77-1.02-3.29-2.5-4.03v8.05c1.48-.73 2.5-2.25 2.5-4.02zM14 3.23v2.06c2.89.86 5 3.54 5 6.71s-2.11 5.85-5 6.71v2.06c4.01-.91 7-4.49 7-8.77s-2.99-7.86-7-8.77z",
  bright: "M20 8.69V4h-4.69L12 .69 8.69 4H4v4.69L.69 12 4 15.31V20h4.69L12 23.31 15.31 20H20v-4.69L23.31 12 20 8.69zM12 18a6 6 0 1 1 0-12 6 6 0 0 1 0 12zm0-10a4 4 0 1 0 0 8 4 4 0 0 0 0-8z",
  pip: "M19 7h-8v6h8V7zm2-4H3c-1.1 0-2 .9-2 2v14c0 1.1.9 1.98 2 1.98h18c1.1 0 2-.88 2-1.98V5c0-1.1-.9-2-2-2zm0 16.01H3V4.98h18v14.03z",
  reload: "M17.65 6.35A7.96 7.96 0 0 0 12 4a8 8 0 1 0 7.73 10h-2.08A6 6 0 1 1 12 6c1.66 0 3.14.69 4.22 1.78L13 11h7V4l-2.35 2.35z",
  link: "M3.9 12c0-1.71 1.39-3.1 3.1-3.1h4V7H7c-2.76 0-5 2.24-5 5s2.24 5 5 5h4v-1.9H7c-1.71 0-3.1-1.39-3.1-3.1zM8 13h8v-2H8v2zm9-6h-4v1.9h4c1.71 0 3.1 1.39 3.1 3.1s-1.39 3.1-3.1 3.1h-4V17h4c2.76 0 5-2.24 5-5s-2.24-5-5-5z",
  speed: "M20.38 8.57l-1.23 1.85a8 8 0 0 1-.22 7.58H5.07A8 8 0 0 1 15.58 6.85l1.85-1.23A10 10 0 0 0 3.35 19a2 2 0 0 0 1.72 1h13.85a2 2 0 0 0 1.74-1 10 10 0 0 0-.27-10.44zm-9.79 6.84a2 2 0 0 0 2.83 0l5.66-8.49-8.49 5.66a2 2 0 0 0 0 2.83z",
  history: "M13 3c-4.97 0-9 4.03-9 9H1l3.89 3.89.07.14L9 12H6c0-3.87 3.13-7 7-7s7 3.13 7 7-3.13 7-7 7c-1.93 0-3.68-.79-4.94-2.06l-1.42 1.42C8.27 19.99 10.51 21 13 21c4.97 0 9-4.03 9-9s-4.03-9-9-9zm-1 5v5l4.28 2.54.72-1.21-3.5-2.08V8H12z",
  clock: "M12 2C6.5 2 2 6.5 2 12s4.5 10 10 10 10-4.5 10-10S17.5 2 12 2zm4.2 14.2L11 13V7h1.5v5.2l4.5 2.7-.8 1.3z",
  plist: "M3 10h11v2H3zm0-4h11v2H3zm0 8h7v2H3zm13-1v8l6-4z",
  save: "M14 10H3v2h11v-2zm0-4H3v2h11V6zm4 8v-4h-2v4h-4v2h4v4h2v-4h4v-2h-4zM3 16h7v-2H3v2z",
  crop: "M17 15h2V7c0-1.1-.9-2-2-2H9v2h8v8zM7 17V1H5v4H1v2h4v10c0 1.1.9 2 2 2h10v4h2v-4h4v-2H7z",
  flag: "M14.4 6 14 4H5v17h2v-7h5.6l.4 2h7V6z",
  remix: "M10.59 9.17 5.41 4 4 5.41l5.17 5.17 1.42-1.41zM14.5 4l2.04 2.04L4 18.59 5.41 20 17.96 7.46 20 9.5V4h-5.5zm.33 9.41-1.41 1.41 3.13 3.13L14.5 20H20v-5.5l-2.04 2.04-3.13-3.13z",
  clip: "M9.64 7.64c.23-.5.36-1.05.36-1.64a4 4 0 1 0-4 4c.59 0 1.14-.13 1.64-.36L10 12l-2.36 2.36A3.9 3.9 0 0 0 6 14a4 4 0 1 0 4 4c0-.59-.13-1.14-.36-1.64L12 14l7 7h3v-1L9.64 7.64zM6 8a2 2 0 1 1 0-4 2 2 0 0 1 0 4zm0 12a2 2 0 1 1 0-4 2 2 0 0 1 0 4zM19 3l-6 6 2 2 7-7V3z",
  shop: "M18 6h-2c0-2.21-1.79-4-4-4S8 3.79 8 6H6c-1.1 0-2 .9-2 2v12c0 1.1.9 2 2 2h12c1.1 0 2-.9 2-2V8c0-1.1-.9-2-2-2zm-6-2c1.1 0 2 .9 2 2h-4c0-1.1.9-2 2-2zm6 16H6V8h2v2h2V8h4v2h2V8h2v12z",
  spark: "M12 2l2.4 7.6L22 12l-7.6 2.4L12 22l-2.4-7.6L2 12l7.6-2.4z",
  music: "M12 3v10.55A4 4 0 1 0 14 17V7h4V3h-6z",
  info: "M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm1 15h-2v-6h2v6zm0-8h-2V7h2v2z",
  translate: "M12.87 15.07l-2.54-2.51.03-.03A17.5 17.5 0 0 0 14.07 6H17V4h-7V2H8v2H1v2h11.17C11.5 7.92 10.44 9.75 9 11.35 8.07 10.32 7.3 9.19 6.69 8h-2c.73 1.63 1.73 3.17 2.98 4.56l-5.09 5.02L4 19l5-5 3.11 3.11.76-2.04zM18.5 10h-2L12 22h2l1.12-3h4.75L21 22h2l-4.5-12zm-2.62 7 1.62-4.33L19.12 17h-3.24z",
  lock: "M18 8h-1V6c0-2.76-2.24-5-5-5S7 3.24 7 6v2H6c-1.1 0-2 .9-2 2v10c0 1.1.9 2 2 2h12c1.1 0 2-.9 2-2V10c0-1.1-.9-2-2-2zm-6 9c-1.1 0-2-.9-2-2s.9-2 2-2 2 .9 2 2-.9 2-2 2zm3.1-9H8.9V6c0-1.71 1.39-3.1 3.1-3.1s3.1 1.39 3.1 3.1v2z",
  // YouTube's sleep timer moon with its z (drawn after yt_outline_moon_z), and SponsorBlock's shield (morphe_sb_logo)
  moonz: "M12 3a9 9 0 1 0 9 9c0-.46-.04-.92-.1-1.36a5.39 5.39 0 0 1-4.4 2.26 5.4 5.4 0 0 1-5.4-5.4c0-1.81.89-3.42 2.26-4.4A9.1 9.1 0 0 0 12 3zm-2.4 2.43a7.4 7.4 0 0 0 9.1 9.1A7 7 0 1 1 9.6 5.43zM16 3h5.2v1.5L18 8.3h3.2V10H15.6V8.5l3.2-3.8H16z",
  sblogo: "M12.000145,2.0000008 C 8.8230689,1.9990926 5.6959192,2.7864027 2.9017488,4.2906678 2.3373945,4.5948398 1.9899198,5.1860103 2.000223,5.8244635 2.0930396,12.358829 5.4926743,18.31271 11.094442,21.749998 c 0.557183,0.333336 1.253849,0.333336 1.811031,0 5.601767,-3.438045 9.001096,-9.391169 9.094295,-15.9255345 0.01052,-0.6386247 -0.337035,-1.2300179 -0.9016,-1.5341683 -2.794107,-1.5040456 -5.92111,-2.2912233 -9.098023,-2.2902944 z m 0.08082,0.8705548 c 3.003625,0.013255 5.957553,0.7636027 8.599879,2.1845129 0.277414,0.151228 0.448533,0.4421907 0.44513,0.7568723 C 21.034684,12.23921 17.58825,17.8544 12.446767,21.009378 c -0.274165,0.167124 -0.619386,0.167124 -0.893551,0 C 6.4117365,17.854399 2.9652339,12.239209 2.8739372,5.8119397 2.8705209,5.4972741 3.0416092,5.2063196 3.3189962,5.0550685 6.0095892,3.608201 9.0224769,2.8570356 12.080969,2.8705556 Z M 9.6351953,6.7701615 v 8.3406435 l 7.2606727,-4.170358 z",
  timer: "M15 1H9v2h6V1zm-4 13h2V8h-2v6zm8.03-6.61 1.42-1.42c-.43-.51-.9-.99-1.41-1.41l-1.42 1.42A8.96 8.96 0 0 0 12 4a9 9 0 1 0 9 9c0-2.12-.74-4.07-1.97-5.61zM12 20a7 7 0 1 1 0-14 7 7 0 0 1 0 14z",
  help: "M11 18h2v-2h-2v2zm1-16C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm0 18c-4.41 0-8-3.59-8-8s3.59-8 8-8 8 3.59 8 8-3.59 8-8 8zm0-14c-2.21 0-4 1.79-4 4h2c0-1.1.9-2 2-2s2 .9 2 2c0 2-3 1.75-3 5h2c0-2.25 3-2.5 3-5 0-2.21-1.79-4-4-4z",
  tune: "M3 17v2h6v-2H3zM3 5v2h10V5H3zm10 16v-2h8v-2h-8v-2h-2v6h2zM7 9v2H3v2h4v2h2V9H7zm14 4v-2H11v2h10zm-6-4h2V7h4V5h-4V3h-2v6z",
  game: "M21.58 16.09l-1.09-7.66A4 4 0 0 0 16.53 5H7.47a4 4 0 0 0-3.96 3.43l-1.09 7.66A2.56 2.56 0 0 0 4.94 19c.68 0 1.32-.27 1.8-.75L9 16h6l2.25 2.25c.48.48 1.13.75 1.8.75a2.56 2.56 0 0 0 2.53-2.91zM11 11H9v2H8v-2H6v-1h2V8h1v2h2v1zm4-1a1 1 0 1 1 0-2 1 1 0 0 1 0 2zm2 3a1 1 0 1 1 0-2 1 1 0 0 1 0 2z",
  chat: "M20 2H4c-1.1 0-2 .9-2 2v18l4-4h14c1.1 0 2-.9 2-2V4c0-1.1-.9-2-2-2z",
  fire: "M13.5.67s.74 2.65.74 4.8c0 2.06-1.35 3.73-3.41 3.73-2.07 0-3.63-1.67-3.63-3.73l.03-.36C5.21 7.51 4 10.62 4 14c0 4.42 3.58 8 8 8s8-3.58 8-8C20 8.61 17.41 3.8 13.5.67z",
  close: "M19 6.41 17.59 5 12 10.59 6.41 5 5 6.41 10.59 12 5 17.59 6.41 19 12 13.41 17.59 19 19 17.59 13.41 12z",
  sort: "M3 18h6v-2H3v2zM3 6v2h18V6H3zm0 7h12v-2H3v2z",
  heart: "M12 21.35l-1.45-1.32C5.4 15.36 2 12.28 2 8.5 2 5.42 4.42 3 7.5 3c1.74 0 3.41.81 4.5 2.09C13.09 3.81 14.76 3 16.5 3 19.58 3 22 5.42 22 8.5c0 3.78-3.4 6.86-8.55 11.54L12 21.35z",
  dollar: "M11.8 10.9c-2.27-.59-3-1.2-3-2.15 0-1.09 1.01-1.85 2.7-1.85 1.78 0 2.44.85 2.5 2.1h2.21c-.07-1.72-1.12-3.3-3.21-3.81V3h-3v2.16c-1.94.42-3.5 1.68-3.5 3.61 0 2.31 1.91 3.46 4.7 4.13 2.5.6 3 1.48 3 2.41 0 .69-.49 1.79-2.7 1.79-2.06 0-2.87-.92-2.98-2.1h-2.2c.12 2.19 1.76 3.42 3.68 3.83V21h3v-2.15c1.95-.37 3.5-1.5 3.5-3.55 0-2.84-2.43-3.81-4.7-4.4z",
  emoji: "M11.99 2C6.47 2 2 6.48 2 12s4.47 10 9.99 10C17.52 22 22 17.52 22 12S17.52 2 11.99 2zM12 20c-4.42 0-8-3.58-8-8s3.58-8 8-8 8 3.58 8 8-3.58 8-8 8zm3.5-9c.83 0 1.5-.67 1.5-1.5S16.33 8 15.5 8 14 8.67 14 9.5s.67 1.5 1.5 1.5zm-7 0c.83 0 1.5-.67 1.5-1.5S9.33 8 8.5 8 7 8.67 7 9.5 7.67 11 8.5 11zm3.5 6.5c2.33 0 4.31-1.46 5.11-3.5H6.89c.8 2.04 2.78 3.5 5.11 3.5z",
  gift: "M20 6h-2.18c.11-.31.18-.65.18-1a2.996 2.996 0 0 0-5.5-1.65l-.5.67-.5-.68A3.01 3.01 0 0 0 9 2C7.34 2 6 3.34 6 5c0 .35.07.69.18 1H4c-1.11 0-1.99.89-1.99 2L2 19c0 1.11.89 2 2 2h16c1.11 0 2-.89 2-2V8c0-1.11-.89-2-2-2zm-5-2c.55 0 1 .45 1 1s-.45 1-1 1-1-.45-1-1 .45-1 1-1zM9 4c.55 0 1 .45 1 1s-.45 1-1 1-1-.45-1-1 .45-1 1-1zm11 15H4v-2h16v2zm0-5H4V8h5.08L7 10.83 8.62 12 12 7.4l3.38 4.6L17 10.83 14.92 8H20v6z",
  course: "M5 13.18v4L12 21l7-3.82v-4L12 17l-7-3.82zM12 3L1 9l11 6 9-4.91V17h2V9L12 3z",
  podcast: "M14 12c0 .74-.4 1.38-1 1.72V22h-2v-8.28c-.6-.35-1-.98-1-1.72 0-1.1.9-2 2-2s2 .9 2 2zm-2-6c-3.31 0-6 2.69-6 6 0 1.74.75 3.31 1.94 4.4l1.42-1.42A3.96 3.96 0 0 1 8 12c0-2.21 1.79-4 4-4s4 1.79 4 4c0 1.19-.53 2.25-1.36 2.98l1.42 1.42A5.96 5.96 0 0 0 18 12c0-3.31-2.69-6-6-6zm0-4C6.48 2 2 6.48 2 12c0 2.85 1.2 5.41 3.11 7.24l1.42-1.42A7.99 7.99 0 0 1 4 12c0-4.41 3.59-8 8-8s8 3.59 8 8c0 2.29-.98 4.36-2.53 5.82l1.42 1.42A9.97 9.97 0 0 0 22 12c0-5.52-4.48-10-10-10z",
  // Morphe's DeArrow button (dearrowbutton/drawable/morphe_yt_dearrow_bold.xml)
  dearrow: "M15.3167,11.9222 C15.3167,13.6784,13.8439,15.1565,12.0878,15.1565 C10.3317,15.1565,8.96963,13.6784,8.96963,11.9222 C8.96963,10.166,10.3317,8.73604,12.0878,8.73604 C13.8439,8.73604,15.3167,10.166,15.3167,11.9222 Z M12.0898,1 C9.11051,1,6.47604,2.46218,4.52344,4.45703 C2.57082,6.45189,1,9.14131,1,12.1855 C1,15.2298,2.21732,18.2805,4.16992,20.2754 C6.12253,22.2702,9.1099,22.9512,12.0898,22.9512 C15.0698,22.9512,17.5923,21.7956,19.5449,19.8008 C21.4975,17.8059,23,15.2298,23,12.1855 C23,9.14193,21.7364,6.32103,19.7832,4.32617 C17.8306,2.33133,15.0692,1,12.0898,1 Z M11.8906,3.42578 C14.2597,3.42578,16.3243,4.74678,17.877,6.29883 C19.4297,7.85087,20.4648,9.91599,20.4648,12.2852 C20.4648,14.6543,19.6836,16.9733,18.1309,18.5254 C16.5782,20.0774,14.259,20.5254,11.8906,20.5254 C9.52227,20.5254,7.53903,19.7415,5.98633,18.1895 C4.43363,16.6374,3.53516,14.6543,3.53516,12.2852 C3.53516,9.91599,4.17849,7.67581,5.73047,6.12305 C7.28245,4.57029,9.52154,3.42578,11.8906,3.42578 Z",
  shorts: "M17.77 10.32l-1.2-.5L18 9.06a3.74 3.74 0 0 0-3.5-6.62L6 6.94a3.74 3.74 0 0 0 .23 6.74l1.2.49L6 14.93a3.75 3.75 0 0 0 3.5 6.63l8.5-4.5a3.74 3.74 0 0 0-.23-6.74zM10 14.65v-5.3L15 12l-5 2.65z",
  queue: "M4 6h12v2H4zm0 4h12v2H4zm0 4h8v2H4zm10 0v6l5-3z",
  vr: "M20.74 6H3.21C2.55 6 2 6.57 2 7.28v10.44c0 .7.55 1.28 1.23 1.28h4.79c.52 0 .96-.33 1.14-.79l1.4-3.48c.23-.59.79-1.01 1.44-1.01s1.21.42 1.45 1.01l1.39 3.48c.19.46.63.79 1.11.79h4.79c.71 0 1.26-.57 1.26-1.28V7.28c0-.7-.55-1.28-1.26-1.28zM7.5 14.62c-1.17 0-2.13-.95-2.13-2.12 0-1.17.96-2.13 2.13-2.13s2.12.96 2.12 2.13-.95 2.12-2.12 2.12zm9 0c-1.17 0-2.13-.95-2.13-2.12 0-1.17.96-2.13 2.13-2.13s2.12.96 2.12 2.13-.95 2.12-2.12 2.12z",
  vibration: "M0 15h2V9H0v6zm3 2h2V7H3v10zm19-8v6h2V9h-2zm-3 8h2V7h-2v10zM16.5 3h-9C6.67 3 6 3.67 6 4.5v15c0 .83.67 1.5 1.5 1.5h9c.83 0 1.5-.67 1.5-1.5v-15c0-.83-.67-1.5-1.5-1.5zM16 19H8V5h8v14z",
  phone7: "M16.5 3h-9C6.67 3 6 3.67 6 4.5v15c0 .83.67 1.5 1.5 1.5h9c.83 0 1.5-.67 1.5-1.5v-15c0-.83-.67-1.5-1.5-1.5zM16 19H8V5h8v14z",
  image: "M21 19V5c0-1.1-.9-2-2-2H5c-1.1 0-2 .9-2 2v14c0 1.1.9 2 2 2h14c1.1 0 2-.9 2-2zM8.5 13.5l2.5 3.01L14.5 12l4.5 6H5l3.5-4.5z",
  font: "M2.5 4v3h5v12h3V7h5V4h-13zm19 5h-9v3h3v7h3v-7h3V9z",
  tv: "M21 3H3c-1.1 0-2 .9-2 2v12c0 1.1.9 2 2 2h5v2h8v-2h5c1.1 0 1.99-.9 1.99-2L23 5c0-1.1-.9-2-2-2zm0 14H3V5h18v12z",
  eye: "M12 4.5C7 4.5 2.73 7.61 1 12c1.73 4.39 6 7.5 11 7.5s9.27-3.11 11-7.5c-1.73-4.39-6-7.5-11-7.5zM12 17c-2.76 0-5-2.24-5-5s2.24-5 5-5 5 2.24 5 5-2.24 5-5 5zm0-8c-1.66 0-3 1.34-3 3s1.34 3 3 3 3-1.34 3-3-1.34-3-3-3z",
  gesture: "M9 11.24V7.5a2.5 2.5 0 0 1 5 0v3.74c1.21-.81 2-2.18 2-3.74C16 5.01 13.99 3 11.5 3S7 5.01 7 7.5c0 1.56.79 2.93 2 3.74zm9.84 4.63-4.54-2.26c-.17-.07-.35-.11-.54-.11H13v-6c0-.83-.67-1.5-1.5-1.5S10 6.67 10 7.5v10.74l-3.43-.72c-.08-.01-.15-.03-.24-.03-.31 0-.59.13-.79.33l-.79.8 4.94 4.94c.27.27.65.44 1.06.44h6.79c.75 0 1.33-.55 1.44-1.28l.75-5.27c.01-.07.02-.14.02-.2 0-.62-.38-1.16-.91-1.38z",
  layout: "M3 13h8V3H3v10zm0 8h8v-6H3v6zm10 0h8V11h-8v10zm0-18v6h8V3h-8z",
  palette: "M12 3a9 9 0 0 0 0 18c.83 0 1.5-.67 1.5-1.5 0-.39-.15-.74-.39-1.01-.23-.26-.38-.61-.38-.99 0-.83.67-1.5 1.5-1.5H16c2.76 0 5-2.24 5-5 0-4.42-4.03-8-9-8zm-5.5 9a1.5 1.5 0 1 1 0-3 1.5 1.5 0 0 1 0 3zm3-4a1.5 1.5 0 1 1 0-3 1.5 1.5 0 0 1 0 3zm5 0a1.5 1.5 0 1 1 0-3 1.5 1.5 0 0 1 0 3zm3 4a1.5 1.5 0 1 1 0-3 1.5 1.5 0 0 1 0 3z",
  layers: "M11.99 18.54l-7.37-5.73L3 14.07l9 7 9-7-1.63-1.27-7.38 5.74zM12 16l7.36-5.73L21 9l-9-7-9 7 1.63 1.27L12 16z",
  check: "M9 16.17 4.83 12l-1.42 1.41L9 19 21 7l-1.41-1.41z",
  toggle: "M17 7H7a5 5 0 0 0 0 10h10a5 5 0 0 0 0-10zm0 8a3 3 0 1 1 0-6 3 3 0 0 1 0 6z",
  arrow: "M12 4l-1.41 1.41L16.17 11H4v2h12.17l-5.58 5.59L12 20l8-8z",
  back: "M20 11H7.83l5.59-5.59L12 4l-8 8 8 8 1.41-1.41L7.83 13H20v-2z",
  expand: "M16.59 8.59 12 13.17 7.41 8.59 6 10l6 6 6-6z",
  phone: "M17 1.01 7 1c-1.1 0-2 .9-2 2v18c0 1.1.9 2 2 2h10c1.1 0 2-.9 2-2V3c0-1.1-.9-1.99-2-1.99zM17 19H7V5h10v14z",
  warning: "M1 21h22L12 2 1 21zm12-3h-2v-2h2v2zm0-4h-2v-4h2v4z",
  restart: "M12 5V1L7 6l5 5V7c3.31 0 6 2.69 6 6s-2.69 6-6 6-6-2.69-6-6H4c0 4.42 3.58 8 8 8s8-3.58 8-8-3.58-8-8-8z",
  up: "M4 12l1.41 1.41L11 7.83V20h2V7.83l5.58 5.59L20 12l-8-8-8 8z",
  bookmark: "M17 3H7c-1.1 0-2 .9-2 2v16l7-3 7 3V5c0-1.1-.9-2-2-2zm0 15-5-2.18L7 18V5h10v13z",
  // Morphe's own bookmark buttons (videobookmarksbutton/drawable)
  vbookmark: "M6,3h12c0.55,0 1,0.45 1,1v17l-7,-4 -7,4V4c0,-0.55 0.45,-1 1,-1zM7,5v12.55l5,-2.86 5,2.86V5z",
  vbooklib: "M3,5c0,-1.1 0.9,-2 2,-2h10c1.1,0 2,0.9 2,2v15l-7,-4 -7,4zM5,5v11.55l5,-2.86 5,2.86V5zM10,3h9c1.1,0 2,0.9 2,2v15l-4,-2.3v-2.3l2,1.15V5h-9z",
  // Morphe's own icons of the Series Tracker, video alignment, Niconico comments and Voice over buttons (their _bold drawables)
  series: "M4.07,22.2Q3.13,22.2 2.46,21.54Q1.8,20.87 1.8,19.93L1.8,10.07Q1.8,9.13 2.46,8.46Q3.13,7.8 4.07,7.8L19.93,7.8Q20.87,7.8 21.54,8.46Q22.2,9.13 22.2,10.07L22.2,19.93Q22.2,20.87 21.54,21.54Q20.87,22.2 19.93,22.2L4.07,22.2ZM4.07,19.93L19.93,19.93Q19.93,19.93 19.93,19.93Q19.93,19.93 19.93,19.93L19.93,10.07Q19.93,10.07 19.93,10.07Q19.93,10.07 19.93,10.07L4.07,10.07Q4.07,10.07 4.07,10.07Q4.07,10.07 4.07,10.07L4.07,19.93Q4.07,19.93 4.07,19.93Q4.07,19.93 4.07,19.93ZM10.88,18.4L15.29,15.48Q15.55,15.31 15.55,15Q15.55,14.69 15.29,14.52L10.88,11.6Q10.6,11.4 10.3,11.56Q10,11.71 10,12.06L10,17.94Q10,18.29 10.3,18.44Q10.6,18.6 10.88,18.4ZM5,6.8Q4.58,6.8 4.29,6.51Q4,6.22 4,5.8Q4,5.37 4.29,5.08Q4.58,4.8 5,4.8L19,4.8Q19.43,4.8 19.71,5.08Q20,5.37 20,5.8Q20,6.22 19.71,6.51Q19.43,6.8 19,6.8L5,6.8ZM8,3.8Q7.58,3.8 7.29,3.51Q7,3.22 7,2.8Q7,2.37 7.29,2.08Q7.58,1.8 8,1.8L16,1.8Q16.43,1.8 16.71,2.08Q17,2.37 17,2.8Q17,3.22 16.71,3.51Q16.43,3.8 16,3.8L8,3.8ZM4.07,19.93Q4.07,19.93 4.07,19.93Q4.07,19.93 4.07,19.93L4.07,10.07Q4.07,10.07 4.07,10.07Q4.07,10.07 4.07,10.07L4.07,10.07Q4.07,10.07 4.07,10.07Q4.07,10.07 4.07,10.07L4.07,19.93Q4.07,19.93 4.07,19.93Q4.07,19.93 4.07,19.93L4.07,19.93Z",
  altop: "M4.93,5.07Q4.46,5.07 4.13,4.74Q3.8,4.41 3.8,3.93Q3.8,3.46 4.13,3.13Q4.46,2.8 4.93,2.8L19.07,2.8Q19.54,2.8 19.87,3.13Q20.2,3.46 20.2,3.93Q20.2,4.41 19.87,4.74Q19.54,5.07 19.07,5.07L4.93,5.07ZM12,21.2Q11.52,21.2 11.19,20.87Q10.86,20.54 10.86,20.07L10.86,11.37L9.2,13.03Q8.88,13.35 8.4,13.35Q7.92,13.35 7.6,13.03Q7.29,12.72 7.29,12.24Q7.29,11.76 7.6,11.44L11.2,7.85Q11.37,7.68 11.57,7.6Q11.78,7.53 12,7.53Q12.22,7.53 12.43,7.6Q12.63,7.68 12.8,7.85L16.4,11.44Q16.71,11.76 16.71,12.24Q16.71,12.72 16.4,13.03Q16.08,13.35 15.6,13.35Q15.12,13.35 14.8,13.03L13.14,11.37L13.14,20.07Q13.14,20.54 12.81,20.87Q12.48,21.2 12,21.2Z",
  alcenter: "M10.86,18.46L10.18,19.14Q9.87,19.45 9.4,19.45Q8.93,19.45 8.6,19.12Q8.29,18.81 8.29,18.33Q8.29,17.85 8.6,17.53L11.2,14.94Q11.37,14.77 11.57,14.69Q11.78,14.62 12,14.62Q12.22,14.62 12.43,14.69Q12.63,14.77 12.8,14.94L15.4,17.53Q15.71,17.85 15.71,18.33Q15.71,18.81 15.38,19.14Q15.07,19.45 14.6,19.45Q14.13,19.45 13.82,19.14L13.14,18.46L13.14,21.34Q13.14,21.82 12.81,22.15Q12.48,22.48 12,22.48Q11.52,22.48 11.19,22.15Q10.86,21.82 10.86,21.34L10.86,18.46ZM4.93,13.14Q4.46,13.14 4.13,12.81Q3.8,12.48 3.8,12Q3.8,11.52 4.13,11.19Q4.46,10.86 4.93,10.86L19.07,10.86Q19.54,10.86 19.87,11.19Q20.2,11.52 20.2,12Q20.2,12.48 19.87,12.81Q19.54,13.14 19.07,13.14L4.93,13.14ZM10.86,5.54L10.86,2.66Q10.86,2.18 11.19,1.85Q11.52,1.52 12,1.52Q12.48,1.52 12.81,1.85Q13.14,2.18 13.14,2.66L13.14,5.54L13.82,4.86Q14.13,4.55 14.6,4.55Q15.07,4.55 15.4,4.88Q15.71,5.19 15.71,5.67Q15.71,6.15 15.4,6.47L12.8,9.06Q12.63,9.23 12.43,9.31Q12.22,9.38 12,9.38Q11.78,9.38 11.57,9.31Q11.37,9.23 11.2,9.06L8.6,6.47Q8.29,6.15 8.29,5.67Q8.29,5.19 8.62,4.86Q8.93,4.55 9.4,4.55Q9.87,4.55 10.18,4.86L10.86,5.54Z",
  albottom: "M4.93,21.2Q4.46,21.2 4.13,20.87Q3.8,20.54 3.8,20.07Q3.8,19.59 4.13,19.26Q4.46,18.93 4.93,18.93L19.07,18.93Q19.54,18.93 19.87,19.26Q20.2,19.59 20.2,20.07Q20.2,20.54 19.87,20.87Q19.54,21.2 19.07,21.2L4.93,21.2ZM12,16.47Q11.78,16.47 11.57,16.4Q11.37,16.32 11.2,16.15L7.6,12.56Q7.29,12.24 7.29,11.76Q7.29,11.28 7.6,10.97Q7.92,10.65 8.4,10.65Q8.88,10.65 9.2,10.97L10.86,12.63L10.86,3.93Q10.86,3.46 11.19,3.13Q11.52,2.8 12,2.8Q12.48,2.8 12.81,3.13Q13.14,3.46 13.14,3.93L13.14,12.63L14.8,10.97Q15.12,10.65 15.6,10.65Q16.08,10.65 16.4,10.97Q16.71,11.28 16.71,11.76Q16.71,12.24 16.4,12.56L12.8,16.15Q12.63,16.32 12.43,16.4Q12.22,16.47 12,16.47Z",
  nico: "M7,14Q7.42,14 7.71,13.71Q8,13.43 8,13Q8,12.57 7.71,12.29Q7.42,12 7,12Q6.58,12 6.29,12.29Q6,12.57 6,13Q6,13.43 6.29,13.71Q6.58,14 7,14ZM7,11Q7.42,11 7.71,10.71Q8,10.43 8,10Q8,9.57 7.71,9.29Q7.42,9 7,9Q6.58,9 6.29,9.29Q6,9.57 6,10Q6,10.43 6.29,10.71Q6.58,11 7,11ZM7,8Q7.42,8 7.71,7.71Q8,7.42 8,7Q8,6.58 7.71,6.29Q7.42,6 7,6Q6.58,6 6.29,6.29Q6,6.58 6,7Q6,7.42 6.29,7.71Q6.58,8 7,8ZM11,14L14,14Q14.43,14 14.71,13.71Q15,13.43 15,13Q15,12.57 14.71,12.29Q14.43,12 14,12L11,12Q10.57,12 10.29,12.29Q10,12.57 10,13Q10,13.43 10.29,13.71Q10.57,14 11,14ZM11,11L17,11Q17.43,11 17.71,10.71Q18,10.43 18,10Q18,9.57 17.71,9.29Q17.43,9 17,9L11,9Q10.57,9 10.29,9.29Q10,9.57 10,10Q10,10.43 10.29,10.71Q10.57,11 11,11ZM11,8L17,8Q17.43,8 17.71,7.71Q18,7.42 18,7Q18,6.58 17.71,6.29Q17.43,6 17,6L11,6Q10.57,6 10.29,6.29Q10,6.58 10,7Q10,7.42 10.29,7.71Q10.57,8 11,8ZM5.8,18.2L3.74,20.26Q3.19,20.8 2.5,20.51Q1.8,20.21 1.8,19.45L1.8,4.07Q1.8,3.13 2.46,2.46Q3.13,1.8 4.07,1.8L19.93,1.8Q20.87,1.8 21.54,2.46Q22.2,3.13 22.2,4.07L22.2,15.93Q22.2,16.87 21.54,17.54Q20.87,18.2 19.93,18.2L5.8,18.2ZM4.95,15.93L19.93,15.93Q19.93,15.93 19.93,15.93Q19.93,15.93 19.93,15.93L19.93,4.07Q19.93,4.07 19.93,4.07Q19.93,4.07 19.93,4.07L4.07,4.07Q4.07,4.07 4.07,4.07Q4.07,4.07 4.07,4.07L4.07,16.78L4.95,15.93ZM4.07,15.93L4.07,15.93L4.07,4.07Q4.07,4.07 4.07,4.07Q4.07,4.07 4.07,4.07L4.07,4.07Q4.07,4.07 4.07,4.07Q4.07,4.07 4.07,4.07L4.07,15.93Q4.07,15.93 4.07,15.93Q4.07,15.93 4.07,15.93L4.07,15.93Z",
  vot: "M23.19,8.58Q23.19,10.32 22.57,11.89Q21.96,13.47 20.9,14.74Q20.6,15.1 20.13,15.13Q19.67,15.15 19.32,14.79Q18.99,14.46 19.01,14Q19.03,13.54 19.31,13.16Q20.05,12.21 20.47,11.04Q20.89,9.86 20.89,8.58Q20.89,7.3 20.48,6.16Q20.07,5.01 19.33,4.06Q19.03,3.68 19.02,3.22Q19.02,2.76 19.35,2.41Q19.68,2.06 20.15,2.08Q20.62,2.09 20.92,2.45Q21.97,3.73 22.58,5.29Q23.19,6.85 23.19,8.58ZM18.55,8.59Q18.55,9.38 18.31,10.11Q18.06,10.84 17.62,11.46Q17.34,11.84 16.88,11.85Q16.41,11.86 16.06,11.5Q15.73,11.17 15.72,10.7Q15.71,10.23 15.93,9.79Q16.06,9.53 16.14,9.22Q16.22,8.92 16.22,8.59Q16.22,8.27 16.14,7.96Q16.06,7.66 15.93,7.38Q15.71,6.95 15.73,6.48Q15.74,6.02 16.08,5.69Q16.43,5.33 16.9,5.34Q17.37,5.35 17.64,5.74Q18.08,6.35 18.31,7.08Q18.55,7.81 18.55,8.59ZM9.02,12.79Q7.28,12.79 6.05,11.56Q4.81,10.33 4.81,8.59Q4.81,6.85 6.05,5.62Q7.28,4.38 9.02,4.38Q10.76,4.38 11.99,5.62Q13.22,6.85 13.22,8.59Q13.22,10.33 11.99,11.56Q10.76,12.79 9.02,12.79ZM0.81,18.92L0.81,18.18Q0.81,17.27 1.3,16.5Q1.78,15.73 2.53,15.36Q3.8,14.71 5.45,14.25Q7.09,13.79 9.02,13.79Q10.94,13.79 12.59,14.24Q14.23,14.7 15.51,15.35Q16.26,15.72 16.74,16.49Q17.22,17.27 17.22,18.18L17.22,18.92Q17.22,19.86 16.56,20.53Q15.89,21.19 14.95,21.19L3.09,21.19Q2.15,21.19 1.48,20.53Q0.81,19.86 0.81,18.92ZM3.09,18.92L14.95,18.92L14.95,18.21Q14.95,17.94 14.81,17.72Q14.67,17.51 14.45,17.38Q13.55,16.93 12.15,16.5Q10.75,16.07 9.02,16.07Q7.29,16.07 5.89,16.5Q4.49,16.94 3.59,17.38Q3.36,17.51 3.23,17.72Q3.09,17.94 3.09,18.21L3.09,18.92ZM9.02,10.52Q9.81,10.52 10.38,9.95Q10.95,9.38 10.95,8.59Q10.95,7.79 10.38,7.23Q9.81,6.66 9.02,6.66Q8.22,6.66 7.66,7.23Q7.09,7.79 7.09,8.59Q7.09,9.38 7.66,9.95Q8.22,10.52 9.02,10.52ZM9.02,8.59Q9.02,8.59 9.02,8.59Q9.02,8.59 9.02,8.59Q9.02,8.59 9.02,8.59Q9.02,8.59 9.02,8.59Q9.02,8.59 9.02,8.59Q9.02,8.59 9.02,8.59Q9.02,8.59 9.02,8.59Q9.02,8.59 9.02,8.59ZM9.02,18.92L9.02,18.92Q9.02,18.92 9.02,18.92Q9.02,18.92 9.02,18.92Q9.02,18.92 9.02,18.92Q9.02,18.92 9.02,18.92Q9.02,18.92 9.02,18.92Q9.02,18.92 9.02,18.92Q9.02,18.92 9.02,18.92Q9.02,18.92 9.02,18.92L9.02,18.92L9.02,18.92Z",
  pencil: "M3 17.25V21h3.75L17.81 9.94l-3.75-3.75L3 17.25zM20.71 7.04a1 1 0 0 0 0-1.41l-2.34-2.34a1 1 0 0 0-1.41 0l-1.83 1.83 3.75 3.75 1.83-1.83z",
  copy: "M16 1H4c-1.1 0-2 .9-2 2v14h2V3h12V1zm3 4H8c-1.1 0-2 .9-2 2v14c0 1.1.9 2 2 2h11c1.1 0 2-.9 2-2V7c0-1.1-.9-2-2-2zm0 16H8V7h11v14z",
  list: "M3 13h2v-2H3v2zm0 4h2v-2H3v2zm0-8h2V7H3v2zm4 4h14v-2H7v2zm0 4h14v-2H7v2zM7 7v2h14V7H7z",
  // a video's menu: Not interested (circle with a slash) and Don't recommend channel (circle with a minus)
  block: "M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zM4 12c0-4.42 3.58-8 8-8 1.85 0 3.55.63 4.9 1.69L5.69 16.9C4.63 15.55 4 13.85 4 12zm8 8c-1.85 0-3.55-.63-4.9-1.69L18.31 7.1C19.37 8.45 20 10.15 20 12c0 4.42-3.58 8-8 8z",
  minusc: "M7 11v2h10v-2H7zm5-9C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm0 18c-4.41 0-8-3.59-8-8s3.59-8 8-8 8 3.59 8 8-3.59 8-8 8z",
};
const I = (n, cls = "ico", extra = "") => `<svg class="${cls}" viewBox="0 0 24 24" ${extra}><path d="${P[n] || P.info}"/></svg>`;
const esc = s => String(s ?? "").replace(/[&<>"]/g, c => ({ "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;" }[c]));
// #RRGGBB or #AARRGGBB (Android's order) as CSS
const colCss = v => { const m = /^#([0-9a-f]{2})?([0-9a-f]{6})$/i.exec(String(v || "")); return m ? "#" + m[2] + (m[1] || "") : "#000"; };

// Dummy artwork: gradients only, no external images.
// The two main demo videos are small SVG scenes (an alpine lake at dusk, a city at night)
const svgArt = svg => `url('data:image/svg+xml,${encodeURIComponent(`<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 160 90" preserveAspectRatio="xMidYMid slice">${svg}</svg>`)}') center/cover no-repeat #1b1f3a`;
const ART_LAKE = svgArt(`<defs><linearGradient id="s" x1="0" y1="0" x2="0" y2="1"><stop offset="0" stop-color="#27325e"/><stop offset=".55" stop-color="#b3657f"/><stop offset="1" stop-color="#f3b27a"/></linearGradient>
<linearGradient id="w" x1="0" y1="0" x2="0" y2="1"><stop offset="0" stop-color="#6d5a8c"/><stop offset="1" stop-color="#1c2140"/></linearGradient></defs>
<rect width="160" height="58" fill="url(#s)"/><circle cx="112" cy="47" r="7" fill="#ffe2b0" opacity=".95"/>
<path d="M0 50 L22 30 L34 40 L52 22 L70 42 L84 32 L104 48 L124 28 L142 41 L160 33 V58 H0Z" fill="#6b5585"/>
<path d="M0 56 L18 44 L30 50 L46 38 L62 51 L80 42 L98 53 L118 40 L136 52 L160 44 V60 H0Z" fill="#43375f"/>
<rect y="58" width="160" height="32" fill="url(#w)"/><rect x="104" y="60" width="16" height="1.4" rx=".7" fill="#ffe2b0" opacity=".6"/><rect x="107" y="64" width="10" height="1.2" rx=".6" fill="#ffe2b0" opacity=".4"/><rect x="109" y="68" width="6" height="1" rx=".5" fill="#ffe2b0" opacity=".25"/>
<path d="M8 90 L14 66 L20 90Z M20 90 L27 60 L34 90Z M134 90 L141 63 L148 90Z M146 90 L151 70 L156 90Z" fill="#141830"/>`);
const ART_CITY = svgArt(`<defs><linearGradient id="n" x1="0" y1="0" x2="0" y2="1"><stop offset="0" stop-color="#26346e"/><stop offset=".55" stop-color="#7a5aa6"/><stop offset="1" stop-color="#e3958c"/></linearGradient></defs>
<rect width="160" height="90" fill="url(#n)"/>${[[12, 8], [30, 15], [52, 6], [76, 12], [98, 5], [120, 14], [146, 9], [64, 20], [138, 22]].map(([x, y]) => `<circle cx="${x}" cy="${y}" r=".6" fill="#fff" opacity=".8"/>`).join("")}

<path d="M0 90 V58 H10 V50 H20 V62 H28 V40 H40 V56 H48 V46 H58 V60 H66 V34 H74 V30 H80 V60 H90 V48 H102 V64 H110 V42 H122 V56 H132 V50 H144 V62 H152 V54 H160 V90Z" fill="#2a2546"/>
${[[30, 44], [34, 48], [30, 52], [68, 38], [72, 42], [68, 50], [76, 34], [92, 52], [98, 56], [112, 46], [118, 50], [114, 54], [136, 54], [50, 50], [14, 56]].map(([x, y]) => `<rect x="${x}" y="${y}" width="2" height="2" fill="#ffd36e" opacity=".85"/>`).join("")}`);
const ART = [
  ART_LAKE,
  "radial-gradient(circle at 30% 60%,#ff6b6b 0 18%,transparent 19%),linear-gradient(135deg,#232526,#414345)",
  "linear-gradient(160deg,#614385,#516395)",
  ART_CITY,
  "linear-gradient(135deg,#134e5e,#71b280)",
  "radial-gradient(circle at 40% 40%,#fff3 0 20%,transparent 21%),linear-gradient(135deg,#c94b4b,#4b134f)",
  "linear-gradient(180deg,#355c7d,#6c5b7b,#c06c84)",
  "radial-gradient(circle at 75% 70%,#f9d423 0 14%,transparent 15%),linear-gradient(135deg,#1f4037,#99f2c8)",
];
const AV = ["#e57373", "#64b5f6", "#81c784", "#ffb74d", "#ba68c8", "#4db6ac", "#f06292", "#a1887f"];
const VIDEOS = [
  { t: "Building a tiny cabin in the Norwegian forest", c: "Fjord & Timber", v: "1.2M views", a: "3 days ago", d: "18:42" },
  { t: "I tried every budget mechanical keyboard so you don't have to", c: "Switch Lab", v: "486K views", a: "1 week ago", d: "24:10" },
  { t: "Night train from Oslo to Bodø: 18 hours north", c: "Slow Rails", v: "2.9M views", a: "2 months ago", d: "41:05" },
  { t: "The physics of a perfect skipping stone", c: "Pocket Science", v: "731K views", a: "5 days ago", d: "12:37" },
  { t: "Lo-fi beats for late night coding", c: "Midnight Tapes", v: "9.1M views", a: "1 year ago", d: "2:00:00" },
  { t: "Restoring a 1974 film camera", c: "Darkroom Diaries", v: "212K views", a: "4 days ago", d: "16:03" },
];
const thumb = (i, style = "", extra = "") => `<div class="thumb" style="background:${ART[i % ART.length]};aspect-ratio:16/9;${style}">${extra}</div>`;
const av = (i, s = 36) => `<div class="av" style="width:${s}px;height:${s}px;background:${AV[i % AV.length]}"></div>`;

// ------------------------------------------------------------------ sections
// scopes: [screen, subScreen] pairs from the catalogue. A preference that has no adapter
// but lives in one of a section's scopes is listed under that section's Misc.
const SECTIONS = [
  { id: "player", icon: "play", title: "Player controls", scopes: [["PLAYER", "morphe_overlay_buttons_screen"]] },
  { id: "endscreen", icon: "tv", title: "End screen", scopes: [] },
  { id: "seekbar", icon: "gesture", title: "Seekbar&Gestures", scopes: [["SEEKBAR", null], ["PLAYER", "morphe_disable_haptic_feedback"]] },
  { id: "watch", icon: "like", title: "Watch page", scopes: [["PLAYER", "morphe_action_buttons_screen"], ["PLAYER", "morphe_hide_description_components_screen"]] },
  { id: "fullscreen", icon: "full", title: "Fullscreen", scopes: [["SWIPE_CONTROLS", null], ["PLAYER", "morphe_disable_fullscreen_gestures"]] },
  { id: "feed", icon: "home", title: "Home feed", scopes: [["FEED", null], ["FEED", "morphe_hide_filter_bar_screen"]] },
  { id: "shorts", icon: "shorts", title: "Shorts", scopes: [["SHORTS", null], ["SHORTS", "morphe_shorts_player_screen"], ["SHORTS_PLAYER", null]] }, // (Morphe 2.8 puts a row on the Shorts player screen itself)
  { id: "nav", icon: "layout", title: "Navigation", scopes: [["GENERAL", "morphe_navigation_bar_screen"], ["GENERAL", "morphe_toolbar_screen"]] },
  { id: "comments", icon: "comment", title: "Comments", scopes: [["PLAYER", "morphe_comments_screen"], ["PLAYER", "morphe_live_chat_screen"], ["PLAYER", "morphe_live_chat_translate_screen"],
    ["TRANSLATION", null]] }, // (Morphe 2.7's own screen for what was live chat, flying comments and post translation)
  { id: "flyout", icon: "tune", title: "Player menu", scopes: [["PLAYER", "morphe_hide_player_flyout"]] },
  { id: "captions", icon: "cc", title: "Captions", scopes: [["PLAYER", "morphe_captions_screen"], ["PLAYER", "morphe_captions_advanced"]] },
  { id: "miniplayer", icon: "pip", title: "Miniplayer", scopes: [["PLAYER", "morphe_miniplayer_screen"], ["PLAYER", "morphe_notification_media_screen"]] },
  { id: "misc", icon: "list", title: "Miscellaneous", scopes: null },
];

// Experimental grouped layout: six screens, each split into tabs that sit right under the live preview.
// A tab is one of the screens above, so switching tabs switches the preview (and its animations) too.
const GROUPS = [
  { id: "g_player", icon: "play", title: "Player", tabs: [["player", "Controls"], ["seekbar", "Seekbar&Gestures"], ["fullscreen", "Fullscreen"], ["flyout", "Player menu"], ["miniplayer", "Miniplayer"]] },
  { id: "g_playback", icon: "speed", title: "Playback", tabs: [["playback", "Video & audio"], ["behaviour", "Behaviour"], ["endscreen", "End screen"], ["captions", "Captions"], ["sponsorblock", "SponsorBlock"]] },
  { id: "g_watch", icon: "like", title: "Watch page", tabs: [["watch", "Actions"], ["description", "Description"], ["ambient", "Ambient mode"], ["comments", "Comments"], ["danmaku", "Flying comments"]] },
  { id: "g_feed", icon: "home", title: "Feed", tabs: [["feed", "Home"], ["shorts", "Shorts"], ["ads", "Ads"], ["dearrow", "DeArrow"]] },
  { id: "g_browse", icon: "layout", title: "Browsing", tabs: [["channel", "Channel page"], ["explore", "Explore menu"], ["nav", "Navigation"]] },
  { id: "g_app", icon: "palette", title: "App", tabs: [["look", "App look"], ["ghost", "Ghost mode"], ["snackbar", "Snackbar"], ["discord", "Discord"], ["misc", "Miscellaneous"]] },
];
let grouped = true; // tabs are the default layout; the menu toggle switches back to 24 screens
function setGrouped(v) { return (grouped = v); } // set from another file
const lastTab = {};
const groupOf = id => GROUPS.find(g => g.tabs.some(([t]) => t === id)) || GROUPS[GROUPS.length - 1];
// tabs follow Morphe's order unless they were rearranged (hold a tab, then drag it)
let tabOrder = {};
function setTabOrder(v) { return (tabOrder = v); } // set from another file
const tabsOf = g => { const base = g.tabs.filter(([t]) => SECTIONS.some(s => s.id === t)), o = tabOrder[g.id]; if (!o) return base; const pos = id => { const i = o.indexOf(id); return i < 0 ? 1e3 + base.findIndex(([t]) => t === id) : i; }; return base.toSorted((a, b) => pos(a[0]) - pos(b[0])); };

// the tab a group's card opens: the one shown last, else its first
const openingTab = g => { const tabs = tabsOf(g), was = lastTab[g.id]; return was && tabs.some(([t]) => t === was) ? was : tabs[0]?.[0]; };

// ------------------------------------------------------------------ adapters
// Kinds mirror the proposed native adapters:
//   vis       VisibilityPreview  (hide/show a component)
//   overlay   OverlayPreview     (overlay or card populated with dummy content)
//   gesture   GesturePreview     (animated touch demo, plays while selected)
//   layout    LayoutPreview      (arrangement / ordering choice)
//   style     StylePreview       (opacity, size, colour, shape)
//   behaviour BehaviourPreview   (playback behaviour, animated)
// Keys are written without the "morphe_" prefix.
const A = {};
// Hints the installed Morphe has outgrown (in the app, see app-pre.js): a list value this editor has
// no story for (Morphe adds and renames values often), or a story that failed on live data. Such a
// value is shown plainly: no comparison, no animation, never a guess drawn as if it were known.
const STALE_VALUES = {}; // key -> Set of values (as strings) the hints don't know
// Settings that only change a part of Morphe's own settings screen that the redesign replaces with its own
// (Dec 11, Max on Show search bar in settings: "we don't have this design in morphe redesign so this will have
// to be the first setting that should be omitted from our redesign"). The redesign leaves them out entirely: no
// card, no New entry, no search hit, no count; Morphe's own screen (Disable redesign) still has them.
// Liquid glass (Morphe 2.8) opens a pop-up with a preview of its own: "we should bypass the official one and use our
// lovely previews" (Max, Dec 25), so its settings are cards here (catalogue "via") and the row that opens it goes
const REDESIGN_OMITS = new Set(["morphe_settings_search_bar", "morphe_liquid_glass_settings"]);
function omitFromRedesign(cat) {
  if (!cat) return;
  // (nor the picture at the top of one of Morphe's screens: a row with no words and nothing drawn for it, Shorts liked heart's)
  const picture = p => !p.type && !p.title && !p.summary && /_preview$/.test(p.key) && !A[p.key];
  cat.preferences = (cat.preferences || []).filter(p => !REDESIGN_OMITS.has(p.key) && !picture(p));
  const n = cat.newSince;
  if (n) for (const f of ["keys", "reviewed"]) if (Array.isArray(n[f])) n[f] = n[f].filter(k => !REDESIGN_OMITS.has(k));
}
// Settings and list values Morphe added since the previews were last reviewed (catalogue "newSince", written by
// tools/extract_catalogue.py): each carries a green "New" tag, and until it gets a preview a press says "Preview
// unsupported yet" over the preview ("so I know what's new when checking")
// In a release they stay New for a week from the day Morphe added them, then quietly leave the list (Max, Dec 10:
// "Everything that was added in the last week of patches stays there, then quietly starts leaving the new list. This is for
// the release build NOT FOR PREVIEW/TESTING"): catalogue newSince.added / addedValues hold the days. The preview keeps
// them until they are reviewed (its build overrides newFresh), so Max can track what is finished.
const NEW_DAYS = 7;
// (only in the app: the web pages are the preview and the checks, which keep every setting New until it is reviewed)
let newFresh = day => !INAPP || !!(window.MorpheApp && MorpheApp.preview) || !day || Date.now() - Date.parse(day + "T00:00:00Z") < NEW_DAYS * 864e5;
hook("newFresh", f => { newFresh = f; newOf = null; });
let newOf = null;
// Only the badges expire. A setting or value still needs a real preview after its first week.
function newSince() {
  if (newOf && newOf.cat === CAT) return newOf;
  const n = CAT?.newSince || {}, unreviewed = new Set(n.keys || []);
  const choices = Object.create(null), vals = Object.create(null);
  for (const [k, values] of Object.entries(n.values || {})) {
    choices[k] = new Set(values.map(String));
    const fresh = values.filter(v => newFresh(n.addedValues?.[k]?.[v]));
    if (fresh.length) vals[k] = new Set(fresh.map(String));
  }
  // A release lists everything Morphe added in its last week, approved or not: only the preview drops a setting once Max
  // says to move it (Max, Dec 27: "in the actual patch ... the "new" tab is supposed to list all new options based on the
  // time limit that was set")
  const dated = !newFresh("2000-01-01"), moved = dated ? (n.reviewed || []).filter(k => n.added?.[k]) : [];
  return newOf = { cat: CAT, unreviewed, choices, keys: new Set([...unreviewed, ...moved].filter(k => newFresh(n.added?.[k]))), vals };
}
// (an info row Morphe added with a new screen, "About Duration filter", is no setting to review: it is drawn as a plain
// note with the settings it explains, never listed or tagged on its own)
// (nor is one a newer Morphe took out again: Unblurred thumbnails became Uncensor thumbnails before its week was over)
const isNewKey = k => newSince().keys.has(k) && !isNote(k) && !PREF[k]?.removedIn;
const isNewVal = (k, v) => !!newSince().vals[k]?.has(String(v));
const NEW_TAG = '<span class="tag new">New</span>';
const BROKEN = new Set(); // keys whose story threw
const hintOk = (k, ...vals) => {
  if (BROKEN.has(k)) return false;
  const choices = newSince().choices[k], stale = STALE_VALUES[k];
  return !(choices || stale) || !vals.some(v => {
    const value = String(v);
    return (stale?.has(value) || choices?.has(value)) && !SCN_KNOWS[k]?.has(value);
  });
};
// A story failed: it is not played again in this visit, and the error still reaches the console and the checks.
function hintFailed(k, err) { BROKEN.add(k); setTimeout(() => { throw err; }); }
// A setting whose kind changed under its key (a switch that became a list): every hint written for the
// old kind goes, and the setting is a plain row.
function dropHints(k) { delete A[k]; if (typeof SCN !== "undefined") delete SCN[k]; if (typeof DEMOS !== "undefined") delete DEMOS[k]; }
const def = (section, kind, keys, extra = {}) => keys.split(/\s+/).filter(Boolean).forEach(k => { A["morphe_" + k] = { section, kind, ...extra }; });

def("player", "vis", "hide_collapse_button hide_autoplay_button hide_captions_button hide_cast_button hide_settings_button hide_player_previous_next_buttons hide_fullscreen_button");
// Morphe's player overlay buttons (PlayerOverlayButton.addButton), the one list of them, in the order the preview's
// player draws them (scenes/player.js; also its CUSTOM_KEYS). row: where Morphe adds each one, "top" with addTopControl
// in the top row beside the video title (youtube_controls_layout, left of the top buttons; still so on 21.47), "bottom"
// with addPlayerBottomButton in the bottom row, left of Fullscreen (engine+ round 1: found by reading Morphe's code).
// icon: its I() icon (null: the scene writes a text in the button instead). area: its place in its row's box on the
// Player tab (list-fit.js AREAS; none: a card of its own after the areas). inDef: false, no A entry here (the def()
// below). result: turned on, its story stops and the player shows the button (select.js SHOWS_RESULT). also: the
// other setting the button's element stands for.
const PLAYER_BUTTONS = [
  { key: "copy_video_link_button", icon: "link", row: "bottom", area: 3 },
  { key: "playback_speed_dialog_button", icon: "speed", row: "bottom", area: 4 },
  { key: "video_quality_dialog_button", icon: null, row: "bottom", area: 5 },
  { key: "loop_video_button", icon: "loop", row: "top", area: 1 },
  { key: "mute_video_button", icon: "vol", row: "bottom", area: 1 },
  { key: "pip_button_overlay", icon: "pip", row: "top", area: 2 },
  { key: "reload_video_button", icon: "reload", row: "top", area: 3 },
  { key: "save_to_watch_later_button", icon: "clock", row: "top", area: 4 },
  { key: "playlist_panel_button", icon: "plist", row: "top", area: 5 },
  { key: "play_all_button", icon: "queue", row: "top", area: 6 },
  { key: "fullscreen_video_scale_button", icon: "crop", row: "bottom", area: 6, result: true },
  // (the Video delay button shows the delay itself as its text, VideoDelayDialogButton: String.valueOf(VIDEO_DELAY);
  // engine+ round 1: the preview showed a fixed "ms" and drew nothing for Video delay)
  { key: "video_delay_button_overlay", icon: null, row: "bottom", area: 2, also: "video_delay" },
  { key: "external_downloader_overlay_button", icon: "dl", row: "top", area: 7 },
  // Morphe 2.8's sleep timer (SleepTimerButton: opens YouTube's own sleep timer sheet) and 2.9's one SponsorBlock button
  // (SponsorBlockButton, in place of the two buttons before it; only while SponsorBlock is on). away: its card is on
  // another tab, so the Player tab's tray of buttons that are off leaves it out
  { key: "sleep_timer_button", icon: "moonz", row: "top", area: 8, result: true },
  { key: "sb_player_button", icon: "sblogo", row: "top", inDef: false, away: true },
  // Morphe 2.5's two: Replay slower (ReplayVideoButton) and Ghost mode's button (GhostPlayButton, only while Ghost mode is
  // on), both PlayerOverlayButton.addButton, in the bottom row left of Fullscreen like the others (turned on,
  // Show Replay slower button showed its button nowhere in the preview, only in its story)
  { key: "replay_video_button", icon: "restart", row: "bottom", inDef: false, result: true },
  { key: "ghost_play_player_button", icon: "ghost", row: "bottom", inDef: false, result: true },
  // Morphe 2.6's bookmarks (VideoBookmarkButton, PlayerOverlayButton.addButton): Bookmark (tap: bookmark the time, hold: the
  // video's bookmarks) and All bookmarks
  { key: "video_bookmarks_button", icon: "vbookmark", row: "bottom", inDef: false, result: true },
  { key: "video_bookmarks_library_button", icon: "vbooklib", row: "bottom", inDef: false, result: true },
  // the rest of Button positions (PlayerButton): DeArrow and Series Tracker go through PlayerTopButtons; their cards are on
  // other tabs, but for video alignment. Autoplay is a text button, video alignment shows the alignment set
  { key: "dearrow_vote_button", icon: "dearrow", row: "top", inDef: false, away: true },
  { key: "series_tracker_show_button", icon: "series", row: "top", inDef: false, away: true },
  { key: "autoplay_control", icon: null, row: "bottom", inDef: false, away: true },
  { key: "fullscreen_video_alignment_button", icon: null, row: "bottom", inDef: false, result: true },
  { key: "niconico_comments", icon: "nico", row: "bottom", inDef: false, away: true },
  { key: "vot_enabled", icon: "vot", row: "bottom", inDef: false, away: true },
];
def("player", "vis", PLAYER_BUTTONS.filter(b => b.inDef !== false).map(b => b.key).join(" "));
def("player", "style", "hide_player_control_buttons_background player_control_buttons_background_opacity player_overlay_opacity "
  + "player_top_buttons_background tint_player_icons glass_player_control_buttons glass_player_control_buttons_tint glass_player_control_buttons_tint_intensity glass_player_control_buttons_edge");
def("player", "layout", "player_buttons_layout");

def("endscreen", "overlay", "hide_end_screen_cards hide_autoplay_preview hide_end_screen_suggested_video");
def("endscreen", "vis", "hide_info_cards hide_channel_watermark hide_end_screen_store_banner");
def("endscreen", "behaviour", "autoplay_mode");

def("seekbar", "vis", "hide_seekbar hide_timestamp seekbar_thumbnail_preview hide_player_gesture_hints hide_chapters_button");
def("seekbar", "gesture", "tap_to_seek slide_to_seek disable_precise_seeking_gesture");
def("seekbar", "style", "seekbar_custom_color seekbar_custom_color_primary seekbar_custom_color_accent");

def("watch", "vis", "hide_channel_bar hide_join_membership_button hide_action_bar hide_like_dislike_button hide_like_count hide_share_button hide_remix_button hide_thanks_button hide_download_button hide_clip_button hide_save_button hide_report_button hide_shop_button hide_ask_button hide_hype_button hide_promote_button hide_stop_ads_button hide_more_button hide_comments_section hide_comments_preview_comment hide_info_panels");
def("watch", "overlay", "hide_player_related_videos");
def("watch", "layout", "video_action_bar_layout");
def("watch", "behaviour", "disable_like_subscribe_glow");

def("fullscreen", "vis", "hide_video_title hide_quick_actions hide_quick_actions_like_button hide_quick_actions_dislike_button hide_quick_actions_comments_button hide_quick_actions_save_button hide_quick_actions_share_button hide_quick_actions_more_button hide_quick_actions_playlist_button hide_quick_actions_mix_button hide_quick_actions_more_videos_button hide_quick_actions_ask_button hide_quick_actions_live_chat_button hide_live_chat_replay_button");
def("fullscreen", "overlay", "hide_player_related_videos_overlay");
def("fullscreen", "gesture", "swipe_left_zone swipe_right_zone swipe_seek");
def("fullscreen", "style", "fullscreen_video_scale swipe_overlay_style");

def("feed", "vis", "feed_watch_later_button native_queue_thumbnail_button hide_video_labels hide_filter_bar_in_feed hide_video_thumbnail hide_seekbar_thumbnail hide_view_count hide_upload_time hide_shorts_home hide_community_posts_home hide_mix_playlists hide_course_cards hide_playlist_cards hide_podcast_cards hide_live_streams hide_youtube_doodles");
def("feed", "layout", "feed_card_layout");
def("feed", "style", "feed_glass_badges");

def("shorts", "vis", "hide_shorts_like_button hide_shorts_comments_button hide_shorts_share_button hide_shorts_remix_button hide_shorts_sound_button hide_shorts_save_button hide_shorts_channel_bar hide_shorts_subscribe_button hide_shorts_join_button hide_shorts_video_title hide_shorts_sound_metadata_label hide_shorts_location_label hide_shorts_full_video_link_label hide_shorts_info_panel hide_shorts_tagged_products hide_shorts_shop_button hide_shorts_use_template_button hide_shorts_effect_button hide_shorts_green_screen_button hide_shorts_hashtag_button hide_shorts_super_thanks_button hide_shorts_ai_button hide_shorts_preview_comment hide_shorts_navigation_bar hide_shorts_use_sound_button hide_shorts_header hide_shorts_chat_button hide_shorts_gemini_button shorts_view_count");
def("shorts", "gesture", "disable_shorts_double_tap_to_like");

def("nav", "vis", "hide_navigation_bar hide_home_button hide_shorts_button hide_create_button hide_subscriptions_button hide_notifications_button hide_navigation_button_labels show_search_button show_settings_button show_watch_later_button show_downloads_button show_history_button hide_navigation_new_content_dot hide_you_button");
def("nav", "vis", "hide_toolbar_cast_button hide_toolbar_create_button hide_toolbar_notification_button hide_toolbar_search_button hide_toolbar_chat_button show_toolbar_settings_button hide_toolbar_companion_button");
def("nav", "layout", "swap_create_with_notifications_button header_logo navigation_buttons_order toolbar_buttons_order");
def("nav", "style", "narrow_navigation_buttons navigation_bar_style");

def("comments", "vis", "hide_comments_filter_bar_options hide_live_chat_ai_chat_summary hide_comments_community_guidelines hide_comments_channel_guidelines hide_comments_emoji_button hide_comments_timestamp_button hide_comments_gif_button hide_comments_thanks_button hide_comments_create_a_short_button hide_comments_dislike_button hide_comments_translate_button hide_comments_menu_button hide_live_chat_gift_button hide_comments_info_button");

def("flyout", "vis", "hide_player_flyout_quality hide_player_flyout_captions hide_player_flyout_speed hide_player_flyout_sleep_timer hide_player_flyout_loop_video hide_player_flyout_ambient_mode hide_player_flyout_lock_screen hide_player_flyout_stable_volume hide_player_flyout_audio_track hide_player_flyout_listen_with_youtube_music hide_player_flyout_watch_in_vr hide_player_flyout_on_the_go hide_player_flyout_additional_settings hide_player_flyout_help pip_button_flyout video_delay_button_flyout save_to_watch_later_flyout_button transcript_search_flyout");

def("captions", "style", "secondary_caption_language");
def("captions", "behaviour", "stable_caption_blocks");
def("captions", "vis", "captions_in_pip");

def("miniplayer", "layout", "miniplayer_type");
def("miniplayer", "vis", "miniplayer_hide_title miniplayer_hide_overlay_buttons hide_notification_media_prev_next disable_notification_media_seekbar");
def("miniplayer", "style", "miniplayer_disable_rounded_corners miniplayer_opacity miniplayer_width_dip");

// Stock (unpatched YouTube) value overrides, where "false" is not stock.
const STOCK = {
  morphe_seekbar_thumbnail_preview: true,
  morphe_swap_create_with_notifications_button: false,
  morphe_autoplay_mode: "AUTO",
  morphe_miniplayer_type: "DEFAULT",
  morphe_player_overlay_opacity: 100,
  morphe_player_control_buttons_background_opacity: 30,
  morphe_secondary_caption_language: "off",
  morphe_fullscreen_video_scale: "DEFAULT",
  morphe_video_action_bar_layout: "DEFAULT",
  morphe_feed_card_layout: "DEFAULT",
  morphe_header_logo: "DEFAULT",
  morphe_navigation_bar_style: "DEFAULT",
  morphe_miniplayer_opacity: 100,
  morphe_miniplayer_width_dip: 192,
  morphe_swipe_left_zone: "OFF",
  morphe_swipe_right_zone: "OFF",
};

const KIND_NAME = { vis: "VisibilityPreview", overlay: "OverlayPreview", gesture: "GesturePreview", layout: "LayoutPreview", style: "StylePreview", behaviour: "BehaviourPreview", fallback: "FallbackPreference", list: "FallbackPreference" };

// ------------------------------------------------------------------ state
let CAT, PREF = {}, mode = "mod", section = "player", selected = null;
function setSelected(v) { return (selected = v); } // set from another file
function setModeValue(v) { return (mode = v); } // set from another file
function setSection(v) { return (section = v); } // set from another file
function setCAT(v) { return (CAT = v); } // set from another file
// Setting values. THE ONE WAY a value changes is setPref(k, v) (or setPrefs for several): it records
// the key in changedPrefs. In the app, every save sends exactly those keys to Morphe and empties
// the set (app-post.js); the preview saves all its changed values to localStorage (boot.js). loadPrefs() is for values that come from outside (the
// defaults at start, saved values, a value Morphe kept): they are not changes to send back.
// `state` reads like a plain object (state[k], { ...state }, for...in), but writing state[k]
// directly throws, so no change can skip the save path.
// Every read of a value while a screen is drawn ahead is noted (ready.js), so a change drops only the screens that read it.
let prefReads = null;
function noteReads(set) { prefReads = set; }
const noteRead = k => { prefReads?.add(k); }; // (a row's lock was read: ext.lockOf)
const prefStore = {}, prefValues = new Proxy(prefStore, {
  get(t, k) { prefReads?.add(k); return t[k]; },
  ownKeys(t) { const ks = Reflect.ownKeys(t); if (prefReads) ks.forEach(k => prefReads.add(k)); return ks; },
});
const changedPrefs = new Set();
const state = new Proxy(prefValues, {
  set(t, k) { throw new TypeError(`Change settings with setPref(${JSON.stringify(String(k))}, value), not state[k] = value`); },
  deleteProperty(t, k) { throw new TypeError(`Settings can't be deleted (${String(k)})`); },
});
// A slider's value as Morphe reads it: SeekBarPreference.clampToRange keeps every read inside the range the
// slider registers (catalogue "range", from its SeekBarConfig); an empty or broken value reads as the default.
// Every preview that draws a slider's value reads it through here, so it moves over Morphe's range only.
function slid(k, raw = V(k)) {
  const n = Number(raw), d = Number(defaults[k]), r = PREF[k] && PREF[k].range;
  const v = raw === "" || raw == null || !Number.isFinite(n) ? (Number.isFinite(d) ? d : 0) : n;
  return r ? Math.max(r.min, Math.min(r.max, v)) : v;
}
function setPref(k, v) { if (prefValues[k] === v && k in prefValues) return; prefValues[k] = v; changedPrefs.add(k); }
// (several at once is a reset, an undo or an import: the app saves those whatever is locked meanwhile, app-post.js)
const bulkPrefs = new Set();
function setPrefs(values) { for (const k in values) { if (!Object.is(prefValues[k], values[k])) bulkPrefs.add(k); setPref(k, values[k]); } }
// A value Morphe keeps beside a setting, with no row of its own: the items it found on the screen the setting acts
// on (Settings menu filter: YouTube's settings items; Navigation and Toolbar buttons order: the bar's buttons). The
// app hands it over with the values and the setting's own dialog lists them (Settings menu filter asked
// to open YouTube's settings screen once, as the page dropped what Morphe had found because it has no row).
// It also covers the settings an editor dialog writes that have no row: Customize captions' size, place and styles
// (catalogue captionEditor, list-captions.js) and what a pick list saves beside its row (pick.save, pick.extras:
// the translation menu's favourites and switches). Morphe's values for them were dropped at load, so the caption
// editor opened on the defaults instead of the phone's values.
// Each with Morphe's default and the row that opens its dialog, so Reset, export and import count them like any setting.
let rowlessOf = null;
const rowless = () => rowlessOf && rowlessOf.cat === CAT ? rowlessOf.keys : (rowlessOf = { cat: CAT, keys: new Map([
  ...Object.values(CAT?.captionEditor?.settings || {}).map(x => [x.key, { def: x.default, owner: "morphe_caption_appearance_editor" }]),
  ...(CAT?.preferences || []).flatMap(x => x.pick ? [[x.pick.save, { def: x.pick.saveDefault ?? "", owner: x.key }], ...(x.pick.extras || []).map(e => [e.key, { def: e.default, owner: x.key }])] : []),
  ...Object.entries({ dark: "PURE_BLACK", light: "WHITE", dark_custom: "#0F0F0F", light_custom: "#FFFFFF", dark_foreground: "#FFFFFF", light_foreground: "#000000", dark_accent: "#FF0000", light_accent: "#FF0000" })
    .map(([k, def]) => ["morphe_theme_color_" + k, { def, owner: "morphe_theme_colors" }]), // (what Morphe's Theme colors dialog picks)
  ["morphe_settings_menu_filter_strings", { def: "", owner: "morphe_settings_menu_filter" }],
  ["morphe_series_tracker_completion_percent", { def: 92, owner: "morphe_series_tracker_completion" }],
  ["morphe_series_tracker_completion_seconds", { def: 30, owner: "morphe_series_tracker_completion" }],
].filter(([k, r]) => k && !(CAT.preferences || []).some(p => p.key === k) && (CAT.preferences || []).some(p => p.key === r.owner))) }).keys;
const isCompanion = k => /_discovered$/.test(k) || rowless().has(k);
// THE ONE CHECK of a value that comes from outside (a pasted text, saved values, what the app hands over, what was typed):
// the value as its setting's type, or undefined when it can't be one. The previews write colours and enum names into the
// page as they are, so a colour is only ever a colour here and an enum value only ever a name.
const HEX_COLOR = /^#([0-9a-f]{6}|[0-9a-f]{8})$/i;
function fitValue(k, v) {
  const p = PREF[k], d = p ? p.default : defaults[k], t = p ? p.type || p.valueType : typeof d;
  if (!t || t === "undefined") return v; // (no setting's value: what Morphe found on a screen)
  if (t === "boolean") return v === true || /^true$/i.test(v) ? true : v === false || /^false$/i.test(v) ? false : undefined;
  if (/^(integer|long|float|number)$/.test(t)) { const n = typeof v === "number" || typeof v === "string" && v.trim() ? Number(v) : NaN; return Number.isFinite(n) && (Number.isInteger(n) || !/^(integer|long)$/.test(t)) ? n : undefined; }
  if (v == null || typeof v === "object") return undefined;
  const s = String(v), named = (p?.entries || []).map(e => String(e.value));
  if (t === "enum") return /^\w+$/.test(s) ? s : undefined;
  // (a theme's text and accent can also be a colour of the phone: "@android:color/system_accent1_200")
  if ([d, ...named].some(x => HEX_COLOR.test(x))) return HEX_COLOR.test(s) || s === String(d) || named.includes(s) || !p && /^@[\w:/.]+$/.test(s) ? s : undefined;
  return s;
}
// a value that can't be the setting's counts as Morphe's default, as Morphe's own rows take it
const fromOutside = (k, v) => { const f = Object.is(v, defaults[k]) ? v : fitValue(k, v); return f === undefined ? defaults[k] : f; };
function loadPrefs(values) { for (const k in values) prefValues[k] = fromOutside(k, values[k]); }
const ghosts = new Set();
// Settings whose preview acts on an element another setting can hide. While one of them is selected,
// that element is drawn as a ghost (dimmed, dashed) even when your settings hide it, so the demo
// still has something to act on: a hidden seekbar still shows for tap to seek, thumbnails, colours.
const SEEKBAR_USERS = "tap_to_seek slide_to_seek seekbar_thumbnail_preview hide_player_gesture_hints disable_precise_seeking_gesture seekbar_custom_color seekbar_custom_color_primary seekbar_custom_color_accent custom_seekbar_thumb custom_seekbar_thumb_scale_type custom_seekbar_thumb_file disable_haptic_feedback_chapters disable_haptic_feedback_precise_seeking disable_haptic_feedback_seek_undo";
const NEEDS = Object.fromEntries(SEEKBAR_USERS.split(" ").map(k => ["morphe_" + k, ["morphe_hide_seekbar"]]));
NEEDS.morphe_swap_save_and_queue_actions = ["morphe_save_to_watch_later_button"];
NEEDS.morphe_video_quality_dialog_button_resolution = ["morphe_video_quality_dialog_button"];
NEEDS.morphe_show_settings_button_type = NEEDS.morphe_settings_button = ["morphe_hide_navigation_bar"]; // its story taps the bar's Settings button
NEEDS.morphe_post_like_dislike_buttons = ["morphe_hide_post_like_dislike_buttons", "morphe_hide_post_dislike_button"]; // the buttons its choices hide
NEEDS.morphe_clear_search_on_open = ["morphe_hide_toolbar_search_button"]; // its story taps Search
NEEDS.morphe_sb_create_new_segment_step = ["morphe_sb_create_new_segment"]; // the step acts in the editor that button opens
NEEDS.morphe_player_buttons_layout = ["pip_button_overlay", "loop_video_button", "copy_video_link_button", "mute_video_button"].map(k => "morphe_" + k); // (drawn only while none is on, scenes/player.js)
for (const k of ["while_scrolling", "duration"]) NEEDS["morphe_enhanced_ambient_mode_dim_" + k] = ["morphe_hide_player_related_videos"]; // their finger scrolls the videos that come next
for (const k of ["", "_delay"]) NEEDS["morphe_change_form_factor_car_display_hide_navigation_bar" + k] = ["morphe_hide_navigation_bar"]; // the bar that hides itself
const lentTo = (k, x) => !!k && (NEEDS[k] || []).includes(x) && !shown(x);
const LS = "morphe-visual-editor-v1";
// The App view's stand-in app (build_app_view.py) shares the page's storage with the web preview: its values, baseline
// and pending list have a place of their own, or opening it wiped the choices saved in the web view.
const LS_STATE = LS + (window.MorpheApp && window.MorpheApp.preview ? "-app" : "");
const store = {
  load() { try { return JSON.parse(localStorage.getItem(LS_STATE) || localStorage.getItem(LS) || "{}"); } catch { return {}; } },
  save() { try { localStorage.setItem(LS_STATE, JSON.stringify({ state: changedOnly(), section })); } catch { /* storage unavailable */ } },
};

// defaults Morphe works out while it runs, as its code does: the first choice this version offers
// (SplashAnimationPatch.getDefaultStyle: Morphe Glow 1 where the app has Rive animations, 21.30+, otherwise
// Morphe Color, since Morphe's patches include Custom branding)
// A default that is not one of the list's choices shows the choice Morphe uses for it (AiSearchTypePreference.getValue:
// Default checks the type in use, Gemma Embeddings on most phones, Gemini Nano where the phone has it).
const COMPUTED_DEFAULTS = { morphe_splash_screen_style: ["RIVE_GLOW_MORPHE", "MORPHE_COLOR"], morphe_settings_ai_search_type: ["GEMMA_EMBEDDINGS"],
  morphe_live_chat_translate_text_color: ["custom"], morphe_niconico_comments_translate_text_color: ["none"] };
function initialValue(p) {
  let d = p.default;
  const vals = (p.entries || []).map(e => e.value);
  if ((d == null || (p.type === "enum" && vals.length && !vals.includes(d))) && COMPUTED_DEFAULTS[p.key]) d = COMPUTED_DEFAULTS[p.key].find(v => vals.includes(v)) ?? d;
  if (p.type === "boolean") return d === true;
  if (p.type === "integer" || p.type === "long" || p.type === "float") {
    if (typeof d === "number") return d;
    if (vals.length) return Number(vals[0]);
    return 0;
  }
  if (p.type === "enum") {
    if (vals.length && !vals.includes(d)) return vals[0];
    return d;
  }
  // a default Morphe works out while it runs (computedDefault in the catalogue): a list opens on its first choice
  if (d == null && vals.length) return vals[0];
  return d ?? "";
}
const defaults = {};
function changedOnly() { const o = {}; for (const k in state) if (JSON.stringify(state[k]) !== JSON.stringify(defaults[k])) o[k] = state[k]; return o; }

const ad = k => A[k];
const isHideKey = k => /(^|_)hide_|^morphe_disable_|_disable_resuming$/.test(k) && !/^morphe_disable_.*(gesture|double_tap)/.test(k);
function stockOf(k) {
  if (k in STOCK) return STOCK[k];
  const p = PREF[k];
  if (!p) return false;
  if (p.type === "boolean") return false;
  return defaults[k];
}
// Switches Morphe 2.9 made into one list (Settings.migrateSwitchesToLists): old switch -> its list and the choices that do
// what the switch did. The preview's drawings read the switch; its value is the list's too, so both draw one part.
const MERGED = Object.fromEntries(Object.entries({
  disable_ambient_mode: ["disable_ambient_mode_where", "ALWAYS"], disable_fullscreen_ambient_mode: ["disable_ambient_mode_where", "FULLSCREEN", "ALWAYS"],
  dearrow_titles_icon: ["dearrow_icon", "TITLES", "TITLES_AND_THUMBNAILS"],
  disable_hdr_video: ["hdr_video", "DISABLE"], force_hdr_video: ["hdr_video", "FORCE"],
  hide_account_picture: ["you_tab_icon", "GENERIC"], hide_account_picture_as_library: ["you_tab_icon", "LIBRARY"],
  hide_notification_media_prev_next: ["notification_media_prev_next", "HIDE"], seek_notification_media_prev_next: ["notification_media_prev_next", "SEEK"],
  hide_post_like_dislike_buttons: ["post_like_dislike_buttons", "HIDE"], hide_post_dislike_button: ["post_like_dislike_buttons", "HIDE_DISLIKE"],
  hide_status_bar: ["hide_status_bar_mode", "ALWAYS"], hide_status_bar_tabletop: ["hide_status_bar_mode", "TABLETOP"],
  hide_subscribed_channels_bar: ["subscribed_channels_bar", "HIDE"], hide_subscribed_channels_bar_names: ["subscribed_channels_bar", "HIDE_NAMES"],
  ryd_feed_like_count: ["ryd_feed_likes", "COUNT", "BOTH"], ryd_feed_like_ratio: ["ryd_feed_likes", "PERCENTAGE", "BOTH"],
  show_settings_button: ["settings_button", "MORPHE_SETTINGS", "APP_SETTINGS"], show_settings_button_type: ["settings_button", "MORPHE_SETTINGS"],
  show_toolbar_settings_button: ["toolbar_settings_button", "MORPHE_SETTINGS", "APP_SETTINGS"], show_toolbar_settings_button_type: ["toolbar_settings_button", "MORPHE_SETTINGS"],
}).map(([k, [list, ...on]]) => ["morphe_" + k, ["morphe_" + list, new Set(on)]]));
const mergedOn = (k, get = x => prefValues[x]) => k in MERGED && MERGED[k][1].has(get(MERGED[k][0]));
// A switch whose list is here too has no row: Morphe shows the one or the other, and the preview, which knows both, showed
// Account picture, Show the tab as Library and 'You' tab icon at once (Max, Dec 27: "doesn't this setting conflict?")
const replaced = k => k in MERGED && MERGED[k][0] in PREF;
const rowOf = k => (replaced(k) ? MERGED[k][0] : k); // (the list takes the switch's place in the groups, the boxes and the preview)
// The preview's value: stock in Original. What is outside the preview (list, dialogs, page colour) reads state[k].
const V = k => (mode === "orig" ? stockOf(k) : (prefReads?.add(k), prefStore[k]) || (k in MERGED ? mergedOn(k) : prefStore[k])); // the hot read: straight from the values, not through the guard
function shown(k) { const v = V(k); return isHideKey(k) ? !v : !!v; }
// What `fn` reads with your settings, also while the preview shows Original: the stage's height, so the list below it never moves
const mine = fn => { const m = mode; mode = "mod"; try { return fn(); } finally { mode = m; } };
// Settings Morphe gives no parent although the part one hides sits inside the part another hides, so
// with that one hidden the other can never show (read from Morphe's filters). The editor locks them under
// it like a sub-setting (Subscribe button did nothing while Channel and Subscribe button was
// hidden). Only pairs where the outer setting removes every place the inner part can appear:
//   Subscribe button (|compact_channel_bar_animated_buttons.e) sits in the channel element that Channel
//   and Subscribe button removes (|compact_channel_bar.e), and that element is a compact_channel_bar,
//   which Hide channel bar removes everywhere (LayoutComponentsFilter matches the path).
const COVERED_BY = {
  morphe_hide_channel_profile_subscribe_button: "morphe_hide_channel_profile_button",
  morphe_hide_channel_profile_button: "morphe_hide_channel_bar",
};
function addCoveredParents(prefs) {
  const by = Object.fromEntries(prefs.map(p => [p.key, p]));
  for (const [k, outer] of Object.entries(COVERED_BY)) {
    const p = by[k]; if (!p || !by[outer]) continue;
    p.parents = p.parents || [];
    if (!p.parents.some(x => x.key === outer)) p.parents.push({ key: outer, mode: "not", covered: true });
  }
}
// Settings Morphe keeps available although, with another value, nothing they change can be seen: the editor locks
// them while so, as Morphe would with a rule of its own (the clause is added to Morphe's availability, so the lock
// line names the setting to change and "Take me there" leads to it; in the app too, after Morphe's own answer).
//   Swipe overlay text size: the minimal circle draws no text (SwipeControlsOverlayLayout, CircularProgressView
//   draws displayText only when !isMinimalStyle); the replay swipe preview still uses the size (showReplayFeedback).
//   ("should be omitted if Swipe overlay style without text is selected, no?")
// Each has the rule, the lock's line and the setting it leads to.
const SHOWS_NOTHING_UNLESS = {
  morphe_swipe_text_overlay_size: { rule: 'S("morphe_swipe_overlay_style") !== "CIRCULAR_MINIMAL" || (S("morphe_replay_video_button") && S("morphe_replay_video_swipe"))',
    need: "Needs a “Swipe overlay style” that shows text (the minimal circle shows none)", lead: "morphe_swipe_overlay_style" },
};
// A Morphe setting that works only with one of YouTube's own settings (its description: "only works if <thing> is turned
// off. You can change it in YouTube: Settings → … → <setting>") is locked the same way while YouTube's setting has its
// default, with the lock's line naming YouTube's setting; unlike other locked cards it stays shown (keepShown),
// as nothing in Morphe can unlock it. Like a device lock it has no button (an "It's off" button
// that told the editor YouTube's setting was changed "is not standard"); the line's tooltip says where to change it.
const YT_NEED = /only works if ([^.\n]+?) is turned (on|off)\b[\s\S]*?change it in YouTube:\s*([^\n]+)/i;
function ytAppRules(prefs) {
  for (const p of prefs) {
    const m = YT_NEED.exec(String(p.summary || "")); if (!m || SHOWS_NOTHING_UNLESS[p.key]) continue;
    const where = m[3].trim(), name = where.split(/\s*(?:→|->|>)\s*/).pop().trim(), want = m[2].toLowerCase() === "on";
    const id = "yt:" + name.toLowerCase().replace(/[^a-z0-9]+/g, "_");
    addYtApp(id, { title: name, where, def: !want, want });
    SHOWS_NOTHING_UNLESS[p.key] = { rule: `S("${id}") === ${want}`, need: `Works only while YouTube's own “${name}” is ${want ? "on" : "off"} (${where.replace(/\s*\(or [^)]*\)/, "")})`,
      short: `Needs YouTube's “${name}” ${want ? "on" : "off"}`, lead: id, yt: id, want, keepShown: true };
  }
}
function addEditorRules(prefs) {
  ytAppRules(prefs);
  const by = Object.fromEntries(prefs.map(p => [p.key, p]));
  for (const [k, { rule }] of Object.entries(SHOWS_NOTHING_UNLESS)) {
    const p = by[k]; if (!p || String(p.availability || "").includes(rule)) continue;
    p.availability = p.availability ? `(${p.availability}) && (${rule})` : `(${rule})`;
  }
}
function parentsOk(k) { return classicParentsOk(k) && availOk(k); }
function classicParentsOk(k) {
  const p = PREF[k]; if (!p || !p.parents || !p.parents.length) return true;
  const any = p.parents.filter(x => x.mode === "any");
  const rest = p.parents.filter(x => x.mode !== "any");
  const okRest = rest.every(x => x.mode === "not" ? !state[x.key] : !!state[x.key]);
  const okAny = !any.length || any.some(x => !!state[x.key]);
  return okRest && okAny;
}
hook("classicParentsOk", f => { classicParentsOk = f; }); // set from another file
// Morphe leaves a few titles blank because the row is a drawing of its own
const TITLE_FALLBACK = { morphe_swipe_zone_preview: "Preview the swipe zones", morphe_hide_aislist_attribution: "About AiSList",
  morphe_use_android_caption_style: "Use Android caption style",
  morphe_settings_menu_filter_strings: "Settings menu filter" }; // (a value with no row of its own: list-dialogs.js menuFilterDialog)
// Morphe draws a few notes without a title (the AI channel and keyword filters' "about" texts); the row takes
// "About" and its sub-screen's name, not its raw key ("hide aislist about")
const title = k => {
  const p = PREF[k]; if (!p) return TITLE_FALLBACK[k] || k;
  const t = (p.title && p.title.trim()) || TITLE_FALLBACK[k] || (p.widget === "NonInteractivePreference" && !p.type ? "About " + (p.subScreenTitle || "this screen") : k.replace(/^morphe_/, "").replace(/_/g, " "));
  return unitOf(k) && !/\(seconds\)$/i.test(t) ? `${t} (seconds)` : t;
};
// a setting whose choices are all "N seconds" (read from the app's own entries, so a new one is caught
// too): its title says "(seconds)" once and the choices are short ("0.5s"), so they fit on fewer lines
const unitCache = {};
const unitOf = k => {
  if (k in unitCache) return unitCache[k];
  if (!PREF[k]) return false;
  const e = PREF[k].entries || [];
  return (unitCache[k] = e.length > 1 && e.every(x => /^[\d.]+\s*seconds?$/.test(String(x.label))));
};
// ------------------------------------------------------------------ list designs
// Two looks for the settings list, picked at the bottom of the screen menu:
//   "toggles"  shown as "Morphe": Morphe's own titles; every on/off setting is a switch
//   "clean"    (default) titles without the leading Hide / Show / Enable / Disable, and a two-way
//              toggle that names both states ("Show | Hide", "On | Off")
// "clean" is derived at runtime from Morphe's title, so renamed or new settings convert by themselves.
// A setting it can't read (no title) keeps Morphe's look and is listed at the end of its screen.
let design = "clean";
function setDesign(v) { return (design = v); } // set from another file
const CLEAN_RE = /^(hide|show|enable|disable)\s+(.+)$/i;
const CLEAN_MODE = new Set(["morphe_native_snackbar"]);
// The engine's clean-design words (text-plan.js, written by engine/textcheck.js): a title or toggle words rewritten
// where Morphe's read wrong under the clean toggle (engine+: redundancies, contradictions, an Off / On
// tag shown in both states, unclear descriptions). The story's Off / On labels and "Needs ..." lines follow.
function cleanOf(k) {
  const c = cleanOf0(k), t = c && textOf(k);
  return t && (t.title || t.labels) ? { title: t.title || c.title, labels: t.labels || c.labels } : c;
}
function cleanOf0(k) {
  const p = PREF[k]; if (!p || p.type !== "boolean" || OFF_LIST.has(k)) return null;
  const t = p.title && p.title.trim(); if (!t) return null;
  const a = A[k], visual = !!a && (a.kind === "vis" || a.kind === "overlay");
  const m = CLEAN_RE.exec(t);
  if (!m) return { title: t, labels: ["Off", "On"] };
  const rest = m[2].trim(); if (!rest) return null;
  // "Show only in fullscreen" names no object: "Only in fullscreen: Hide | Show" would read backwards
  // (Show only = hidden elsewhere), so such a title keeps its words and Off / On
  // The same for a title that chooses how something is shown, not whether: "Show dislikes as percentage"
  // (Hide would hide no dislikes) and the snackbar setting (the messages show either way).
  // (nor a place: "Show on Shorts", the switch of Shorts liked heart)
  if (/^(only|on)\b/i.test(rest) || (/^show$/i.test(m[1]) && /\sas\s/i.test(rest)) || CLEAN_MODE.has(k)) return { title: t, labels: ["Off", "On"] };
  const nice = rest.charAt(0).toUpperCase() + rest.slice(1);
  const verb = m[1].toLowerCase();
  const labels = verb === "hide" ? ["Show", "Hide"] : verb === "show" ? ["Hide", "Show"]
    : verb === "enable" ? (visual ? ["Hide", "Show"] : ["Off", "On"]) : ["On", "Off"];
  return { title: nice, labels };
}
const shownTitle = k => (design === "clean" && cleanOf(k)?.title) || title(k);
// The word a setting's own toggle shows for a value (Hide/Show, Off/On, or On/Off for a "Disable X"
// turned into "X"). Every place that names a setting's state uses it, so the words always match the card.
const stateWord = (k, on) => { const c = design === "clean" && cleanOf(k); return c ? c.labels[on ? 1 : 0] : on ? "On" : "Off"; };
const cleanBroken = k => design === "clean" && PREF[k] && PREF[k].type === "boolean" && !OFF_LIST.has(k) && !cleanOf(k);
// Hide / Off always sit on the left and Show / On on the right; a thumb slides to the current one
const NEG_WORD = new Set(["Hide", "Off"]);
// a choice that turns the thing off (SponsorBlock's Disable): grey when chosen, like a default, never the green
// of a choice that does something, and it stays at the end of its row (controlFor)
const OFF_CHOICE = /^(disable|disabled|none|never|nothing)$/i;
// Rows whose toggle the editor works out from another setting's value (Match whole words: every keyword in quotes,
// list.js); select.js toggle() asks them first. { on(), flip() } by key.
const ROW_TOGGLES = {};
// Settings whose value no picture can show (Max refresh rate only caps how often Morphe redraws the comments):
// turning their wheel redraws nothing and flashes nothing (each step stuttered the preview)
const DRAWS_NOTHING = new Set(["morphe_niconico_comments_max_refresh_rate"]);
function toggleHTML(k) {
  const c = cleanOf(k), on = !!state[k], [l0, l1] = c.labels, cur = on ? l1 : l0;
  // (Off / On in that order; a pair written the other way round is turned; two choices, Create / Notifications, keep theirs)
  const [left, right] = NEG_WORD.has(l0) || !NEG_WORD.has(l1) ? [l0, l1] : [l1, l0];
  return `<button class="lt7" role="switch" data-sw="${k}" aria-checked="${on}" data-at="${cur === left ? "l" : "r"}" data-tone="${NEG_WORD.has(cur) ? "neg" : "pos"}" aria-label="${esc(c.title)}: ${cur}"><i></i><span>${left}</span><span>${right}</span></button>`;
}
function entryLabel(k, v) { const e = (PREF[k]?.entries || []).find(x => String(x.value) === String(v)); return e ? e.label : String(v); }

// ------------------------------------------------------------------ component helper
// C(key, inner, {blk, cls, style, tag}) wraps a component so it can be selected, ghosted or hidden.
function C(k, inner, o = {}) {
  const old = MERGED["morphe_" + k], full = old && (replaced("morphe_" + k) || !PREF["morphe_" + k]) ? old[0] : "morphe_" + k; // (the list has the row: the part is the list's)
  // a setting this YouTube version doesn't have: the stock element stays, but it isn't tied to a setting
  if (PREF[full] && !inVersion(full)) return `<${o.tag || "div"} class="${o.blk ? "blk" : ""}" style="position:relative;${o.style || ""}">${inner}</${o.tag || "div"}>`;
  const a = ad("morphe_" + k);
  const cls = ["c"];
  if (o.blk) cls.push("blk");
  if (o.cls) cls.push(o.cls);
  if (a && (a.kind === "vis" || a.kind === "overlay") && !shown("morphe_" + k)) cls.push("off");
  if (ghosts.has(full) || lentTo(selected, "morphe_" + k)) cls.push("ghost");
  // also: one or more other settings (space-separated) this element stands for in the preview
  const also = o.also ? o.also.split(" ").map(x => "morphe_" + x) : [];
  if (old && old[0] === full && PREF["morphe_" + k]) also.push("morphe_" + k);
  if (selected === full || also.includes(selected)) cls.push("sel");
  return `<${o.tag || "div"} class="${cls.join(" ")}" data-k="${full}" ${also.length ? `data-also="${also.join(" ")}"` : ""} data-label="${esc(title(full))}" style="${o.style || ""}">${inner}</${o.tag || "div"}>`;
}
const pb = (k, icon, o = {}) => C(k, `<div class="pbtn ${o.bg ? "ctrlbg" : ""}" style="${o.s ? `width:${o.s}px;height:${o.s}px` : ""}">${icon}</div>`, o);

// ------------------------------------------------------------------ animation clock
// One clock for every animation. Each kind of animation runs on its own track: "demo" (the live
// preview loops), "scenario" (an Off / On comparison's lifetime), "steps" (the steps of the
// comparison's current pass), "tut" and "tutPage" (the tutorial). Starting or stopping a track
// cancels everything still queued on it, and a callback from an older run can never fire, so one
// animation can't leak into, or cancel, the next one. Each run of a track is a lifetime (motion.js):
// clock.life(name) also holds the run's frames, listeners and motions, which end with it.
const clock = (() => {
  const tracks = {};
  const tr = name => tracks[name] || (tracks[name] = { run: 0, life: lifetime() });
  const api = {
    stop(name) { const t = tr(name); t.run++; t.life.dispose(); t.life = lifetime(); return t.run; },
    start(name) { return api.stop(name); },
    run: name => tr(name).run,
    alive: (name, run) => tr(name).run === run,
    life: name => tr(name).life,
    after: (name, ms, fn) => tr(name).life.timeout(fn, ms),
    every: (name, ms, fn) => tr(name).life.interval(fn, ms),
  };
  return api;
})();

// ------------------------------------------------------------------ haptics (iOS-like)
// (every design): light taps under the finger. tapFeel(kind):
//   "toggle" a setting switched (afterChange)   "tick" a slider moved a step
//   "snap"   a dragged tab or card took a new place   "lock" a locked setting was tried
//   "lift"   a hold picked up a tab or card to move
// In the app they are the phone's own system haptics (MorpheApp.haptic: crisp, and they follow the
// phone's touch-feedback setting); an older app or a browser gets a short vibration instead. Only in
// answer to the finger or a key: nothing buzzes on its own (a redraw, a demo, start-up), and two taps
// closer than 30 ms are one. The haptic settings' demos keep their own longer buzz (stories/kit.js buzz).
let feelAct = 0, feelLast = 0;
["pointerdown", "pointermove", "keydown", "input"].forEach(t => addEventListener(t, e => { if (t !== "pointermove" || e.buttons) feelAct = performance.now(); }, { capture: true, passive: true }));
const HAPTIC_MS = { toggle: 10, tick: 4, snap: 6, lock: 14, lift: 12 };
function tapFeel(kind) {
  const now = performance.now();
  if (now - feelAct > 1200 || now - feelLast < 30) return;
  feelLast = now;
  try { if (window.MorpheApp && typeof MorpheApp.haptic === "function") { MorpheApp.haptic(kind); return; } } catch { /* an older app: vibrate */ }
  try { navigator.vibrate && navigator.vibrate(HAPTIC_MS[kind] || 8); } catch { /* not supported */ }
}
// Exports, and window access to this file's names as when it was a classic script (the checks and the
// console use them, web/js/env.js). Generated by tools/esm/convert.js.
export {
  A,
  ART,
  AV,
  C,
  CAT,
  COMPUTED_DEFAULTS,
  DRAWS_NOTHING,
  GROUPS,
  I,
  KIND_NAME,
  LS,
  LS_STATE,
  MERGED,
  NEEDS,
  NEG_WORD,
  NEW_TAG,
  OFF_CHOICE,
  P,
  PLAYER_BUTTONS,
  PREF,
  ROW_TOGGLES,
  SECTIONS,
  SHOWS_NOTHING_UNLESS,
  STALE_VALUES,
  STOCK,
  V,
  VIDEOS,
  addCoveredParents,
  addEditorRules,
  av,
  bulkPrefs,
  changedOnly,
  changedPrefs,
  classicParentsOk,
  cleanBroken,
  cleanOf,
  clock,
  colCss,
  def,
  defaults,
  design,
  dropHints,
  entryLabel,
  esc,
  fitValue,
  fromOutside,
  ghosts,
  groupOf,
  grouped,
  hintFailed,
  hintOk,
  initialValue,
  isCompanion,
  isHideKey,
  isNewKey,
  isNewVal,
  lastTab,
  lentTo,
  loadPrefs,
  mergedOn,
  mine,
  mode,
  newSince,
  noteRead,
  noteReads,
  omitFromRedesign,
  openingTab,
  parentsOk,
  pb,
  prefValues,
  replaced,
  rowOf,
  rowless,
  section,
  selected,
  setCAT,
  setDesign,
  setGrouped,
  setModeValue,
  setPref,
  setPrefs,
  setSection,
  setSelected,
  setTabOrder,
  shown,
  shownTitle,
  slid,
  state,
  stateWord,
  stockOf,
  store,
  svgArt,
  tabOrder,
  tabsOf,
  tapFeel,
  thumb,
  title,
  toggleHTML,
  unitOf,
};
expose({
  A: () => A,
  ART: () => ART,
  ART_CITY: () => ART_CITY,
  ART_LAKE: () => ART_LAKE,
  AV: () => AV,
  BROKEN: () => BROKEN,
  C: () => C,
  CAT: () => CAT,
  CLEAN_MODE: () => CLEAN_MODE,
  CLEAN_RE: () => CLEAN_RE,
  COMPUTED_DEFAULTS: () => COMPUTED_DEFAULTS,
  COVERED_BY: () => COVERED_BY,
  DRAWS_NOTHING: () => DRAWS_NOTHING,
  GROUPS: () => GROUPS,
  HAPTIC_MS: () => HAPTIC_MS,
  HEX_COLOR: () => HEX_COLOR,
  I: () => I,
  KIND_NAME: () => KIND_NAME,
  LS: () => LS,
  LS_STATE: () => LS_STATE,
  MERGED: () => MERGED,
  NEEDS: () => NEEDS,
  NEG_WORD: () => NEG_WORD,
  NEW_DAYS: () => NEW_DAYS,
  NEW_TAG: () => NEW_TAG,
  OFF_CHOICE: () => OFF_CHOICE,
  P: () => P,
  PLAYER_BUTTONS: () => PLAYER_BUTTONS,
  PREF: () => PREF,
  REDESIGN_OMITS: () => REDESIGN_OMITS,
  ROW_TOGGLES: () => ROW_TOGGLES,
  SECTIONS: () => SECTIONS,
  SEEKBAR_USERS: () => SEEKBAR_USERS,
  SHOWS_NOTHING_UNLESS: () => SHOWS_NOTHING_UNLESS,
  STALE_VALUES: () => STALE_VALUES,
  STOCK: () => STOCK,
  TITLE_FALLBACK: () => TITLE_FALLBACK,
  V: () => V,
  VIDEOS: () => VIDEOS,
  YT_NEED: () => YT_NEED,
  ad: () => ad,
  addCoveredParents: () => addCoveredParents,
  addEditorRules: () => addEditorRules,
  av: () => av,
  bulkPrefs: () => bulkPrefs,
  changedOnly: () => changedOnly,
  changedPrefs: () => changedPrefs,
  classicParentsOk: () => classicParentsOk,
  cleanBroken: () => cleanBroken,
  cleanOf: () => cleanOf,
  cleanOf0: () => cleanOf0,
  clock: () => clock,
  colCss: () => colCss,
  def: () => def,
  defaults: () => defaults,
  design: () => design,
  dropHints: () => dropHints,
  entryLabel: () => entryLabel,
  esc: () => esc,
  feelAct: () => feelAct,
  feelLast: () => feelLast,
  fitValue: () => fitValue,
  fromOutside: () => fromOutside,
  ghosts: () => ghosts,
  groupOf: () => groupOf,
  grouped: () => grouped,
  hintFailed: () => hintFailed,
  hintOk: () => hintOk,
  initialValue: () => initialValue,
  isCompanion: () => isCompanion,
  isHideKey: () => isHideKey,
  isNewKey: () => isNewKey,
  isNewVal: () => isNewVal,
  lastTab: () => lastTab,
  lentTo: () => lentTo,
  loadPrefs: () => loadPrefs,
  mergedOn: () => mergedOn,
  mine: () => mine,
  mode: () => mode,
  newFresh: () => newFresh,
  newOf: () => newOf,
  newSince: () => newSince,
  noteRead: () => noteRead,
  noteReads: () => noteReads,
  omitFromRedesign: () => omitFromRedesign,
  openingTab: () => openingTab,
  parentsOk: () => parentsOk,
  pb: () => pb,
  prefReads: () => prefReads,
  prefStore: () => prefStore,
  prefValues: () => prefValues,
  replaced: () => replaced,
  rowOf: () => rowOf,
  rowless: () => rowless,
  rowlessOf: () => rowlessOf,
  section: () => section,
  selected: () => selected,
  setCAT: () => setCAT,
  setDesign: () => setDesign,
  setGrouped: () => setGrouped,
  setModeValue: () => setModeValue,
  setPref: () => setPref,
  setPrefs: () => setPrefs,
  setSection: () => setSection,
  setSelected: () => setSelected,
  setTabOrder: () => setTabOrder,
  shown: () => shown,
  shownTitle: () => shownTitle,
  slid: () => slid,
  state: () => state,
  stateWord: () => stateWord,
  stockOf: () => stockOf,
  store: () => store,
  svgArt: () => svgArt,
  tabOrder: () => tabOrder,
  tabsOf: () => tabsOf,
  tapFeel: () => tapFeel,
  thumb: () => thumb,
  title: () => title,
  toggleHTML: () => toggleHTML,
  unitCache: () => unitCache,
  unitOf: () => unitOf,
  ytAppRules: () => ytAppRules,
}, {
  CAT: v => (CAT = v),
  PREF: v => (PREF = v),
  design: v => (design = v),
  feelAct: v => (feelAct = v),
  feelLast: v => (feelLast = v),
  grouped: v => (grouped = v),
  mode: v => (mode = v),
  newFresh: v => (newFresh = v),
  newOf: v => (newOf = v),
  prefReads: v => (prefReads = v),
  rowlessOf: v => (rowlessOf = v),
  section: v => (section = v),
  selected: v => (selected = v),
  shown: v => (shown = v),
  tabOrder: v => (tabOrder = v),
});

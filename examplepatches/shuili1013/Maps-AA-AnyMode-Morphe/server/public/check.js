// For the app, which opens this page inside its form and takes the token over.
import { human } from "./human.js";
const app = window.Pamogug, token = await human(document.getElementById("human"), new URLSearchParams(location.search).get("lang") === "en" ? "en" : "zh-tw", on => on && app?.look());
if (token) app?.done(token); else app?.failed();

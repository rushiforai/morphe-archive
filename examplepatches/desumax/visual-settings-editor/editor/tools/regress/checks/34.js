"use strict";
const { open, ok, sleep } = require("../harness.js");
module.exports = [{
  name: "dec26-a-flick-goes-as-far-however-busy-the-page-is",
  report: "Dec 26 (Max: \"Yes fix the flick\", L-33): flicks right after a screen opened went unevenly far, 258 to 5,136 px for the same finger, and some were lost: the finger's speed was taken from when the page got round to each touch, not from when the finger was there",
  async run() {
    const { p, ctx, errors } = await open("app/index.html", { viewport: { width: 360, height: 632 }, touch: true });
    await p.evaluate(async () => { setPicker(false); goToSetting("morphe_hide_playlist_cards"); }); await sleep(1500);
    ok(await p.evaluate(() => { const sc = $("scroller"); return sc.scrollHeight - sc.clientHeight; }) > 3000, "setup: a long list");
    const cdp = await ctx.newCDPSession(p);
    // One finger: 20 px every 16 ms by its own time stamps, lifted `rest` ms after its last move. The page gets the touches `gaps` ms apart.
    const flick = async (gaps, rest = 8) => {
      await p.evaluate(() => { $("scroller").scrollTop = 200; }); await sleep(300);
      let at = Date.now() / 1000 - 1, y = 560;
      const send = (type, i) => cdp.send("Input.dispatchTouchEvent", { type, timestamp: at, touchPoints: type === "touchEnd" ? [] : [{ x: 180, y }] }).then(() => sleep(gaps[i % gaps.length]));
      await send("touchStart", 0);
      for (let i = 1; i <= 10; i++) { at += .016; y -= 20; await send("touchMove", i); }
      const s = await p.evaluate(() => $("scroller").scrollTop);
      at += rest / 1000; await send("touchEnd", 0); await sleep(2500);
      return Math.round(await p.evaluate(() => $("scroller").scrollTop) - s);
    };
    const want = await p.evaluate(() => Math.round(Math.abs(flingPlan(20 / .016 * SCROLL_K).dist)));
    for (const [how, gaps] of [["at once", [0]], ["as they came", [16]], ["late", [45]], ["in bursts", [0, 0, 70]]]) {
      const d = await flick(gaps); ok(Math.abs(d - want) < want * .05, `touches handed over ${how}: the flick went ${d}px, the finger's speed is worth ${want}`);
    }
    const still = await flick([0], 120); ok(Math.abs(still) < 3, `a finger that stood still before it lifted flicked the list ${still}px`);
    ok(!errors.length, errors.join("; "));
    await ctx.close();
  },
}];

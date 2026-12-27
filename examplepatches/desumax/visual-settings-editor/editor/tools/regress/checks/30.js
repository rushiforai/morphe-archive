"use strict";
const { open, ok } = require("../harness.js");
module.exports = [{
  name: "dec25-a-tabs-main-switch-leads-and-its-settings-are-cards-greyed-until-it-is-on",
  report: "Dec 25 (Max): \"Certain tabs have first a central setting that unlocks almost if not all the others ... at the top of the list is the toggle to turn it on without being a pill, similar to the info cards. Under it the settings are to be listed normally (not sub settings) but ... appear unavailable like greyed out until enabled\" (present and greyed, the faster of the two: Dec 26)",
  async run() {
    const { p, ctx, errors } = await open("app/index.html", { viewport: { width: 360, height: 632 }, touch: true }), bad = [];
    const tabs = await p.evaluate(() => Object.entries(MAIN_SWITCH));
    ok(tabs.length === 5, `setup: ${tabs.length} tabs with a main switch`);
    for (const [sec, m] of tabs) {
      const r = await p.evaluate(async ([sec, m]) => {
        const wait = ms => new Promise(y => setTimeout(y, ms)), row = k => document.querySelector(`#list .row[data-row="${k}"]`), under = () => [...document.querySelectorAll("#list .row.under")];
        const isOn = () => !!state[m] !== isHideKey(m), flip = async () => { row(m).querySelector("[data-sw]").click(); await wait(900); };
        setPicker(false); quickSection(sec); await wait(900); if (isOn()) await flip();
        const out = { first: document.querySelector("#list [data-row]").dataset.row, plain: getComputedStyle(row(m)).backgroundColor, n: under().length, want: KIDS[m].filter(k => !inlineSwOf(k)).length,
          nested: under().filter(r => r.closest(".kids")).length, awake: under().filter(r => !r.matches(".asleep")).map(r => r.dataset.row) };
        // a press on a grey control changes nothing and lights its card
        const c = under().map(r => [r, r.querySelector(".side > .lt7 [role], .side > .lt7, .ctl .opt:not([aria-pressed=true])")]).find(x => x[1]), k = c[0].dataset.row, was = state[k];
        c[1].dispatchEvent(new MouseEvent("click", { bubbles: true, cancelable: true })); await wait(300);
        out.pressed = [k, state[k] === was, selected === k];
        await flip(); await flip(); // (the main switch lit from here, and the other card back to its own height)
        const cards = under(), high = $("list").scrollHeight; await flip();
        out.on = isOn(); out.kept = under().filter((r, i) => r === cards[i]).length; out.high = $("list").scrollHeight - high;
        out.wrong = under().filter(r => r.matches(".asleep") === parentsOk(r.dataset.row)).map(r => r.dataset.row);
        const u = under().find(r => r.dataset.row === k), t = u.querySelector(".side > .lt7 [role], .side > .lt7, .ctl .opt:not([aria-pressed=true])");
        t.dispatchEvent(new MouseEvent("click", { bubbles: true, cancelable: true })); await wait(300); out.works = state[k] !== was;
        return out;
      }, [sec, m]);
      if (r.first !== m) bad.push(`${sec}: starts with ${r.first}`);
      if (r.plain !== "rgba(0, 0, 0, 0)") bad.push(`${sec}: its main switch is on a card (${r.plain})`);
      if (r.n !== r.want || !r.n) bad.push(`${sec}: ${r.n} of ${r.want} settings listed`);
      if (r.nested) bad.push(`${sec}: ${r.nested} settings are sub-settings`);
      if (r.awake.length) bad.push(`${sec}, off: not grey: ${r.awake}`);
      if (!r.pressed[1] || !r.pressed[2]) bad.push(`${sec}, off: a press on ${r.pressed[0]} (value kept ${r.pressed[1]}, card lit ${r.pressed[2]})`);
      if (!r.on || r.wrong.length) bad.push(`${sec}, on (${r.on}): grey or not against what it needs: ${r.wrong}`);
      if (r.kept < r.n) bad.push(`${sec}: the switch drew ${r.n - r.kept} of ${r.n} cards again`);
      if (Math.abs(r.high) > 2) bad.push(`${sec}: the list changed its height by ${r.high} px`);
      if (!r.works) bad.push(`${sec}, on: ${r.pressed[0]} cannot be changed`);
    }
    ok(!bad.length, bad.join(" | ")); ok(!errors.length, errors.join("; "));
    await ctx.close();
  },
}];

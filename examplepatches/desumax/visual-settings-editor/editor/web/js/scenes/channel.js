"use strict";
// The channel page.
import "./danmaku.js"; // runs first: the files keep their old order (tools/esm/convert.js)
import { I, ART, VIDEOS, thumb, av, C } from "../core.js";
import { SCENES } from "./shared.js";

SCENES.channel = () => `<div class="inner-scroll" style="background:#0f0f0f;height:350px;overflow-y:auto;scrollbar-width:thin">
  <div style="height:70px;background:${ART[3]}"></div>
  <div style="display:flex;gap:12px;padding:12px">${av(0, 64)}<div style="min-width:0"><div style="font-size:20px;font-weight:700">${VIDEOS[0].c}</div><div class="t2">@fjordtimber · 412K subscribers · 230 videos</div>
    ${C("hide_links_preview", `<div class="t2" style="color:#ddd;margin-top:4px">fjordtimber.no and 3 more links</div>`)}</div></div>
  <div style="display:flex;gap:8px;padding:0 12px 10px;flex-wrap:wrap">
    ${C("hide_subscribe_button_in_channel_page", `<span class="chip" style="background:#f1f1f1;color:#0f0f0f">Subscribe</span>`)}
    ${C("hide_join_button", `<span class="chip" style="background:transparent;border:1px solid #555">Join</span>`)}
    ${C("hide_store_button", `<span class="chip">${I("shop")} Store</span>`)}
    ${C("hide_community_button", `<span class="chip">${I("chat")} Community</span>`)}
  </div>
  <div style="display:flex;gap:18px;padding:6px 12px 0;border-bottom:1px solid #333;font-size:14px;font-weight:500">${["Home", "Videos", "Shorts", "Live", "Posts", "Store"].map((t, i) => `<span style="padding-bottom:8px;${i === 0 ? "border-bottom:2px solid #fff" : "color:#aaa"}">${t}</span>`).join("")}</div>
  ${C("hide_filter_bar_in_channel_page", `<div style="display:flex;gap:8px;padding:10px 12px">${["Latest", "Popular", "Oldest"].map((t, i) => `<span class="chip" style="height:28px;${i === 0 ? "background:#f1f1f1;color:#0f0f0f" : ""}">${t}</span>`).join("")}</div>`, { blk: 1 })}
  ${C("hide_members_shelf", `<div style="padding:8px 12px"><b style="font-size:15px">Members-only videos</b><div style="display:flex;gap:8px;margin-top:8px">${[4, 5].map(i => thumb(i, "width:150px;flex:none")).join("")}</div></div>`, { blk: 1 })}
  <div style="display:flex;gap:10px;padding:10px 12px"><div style="position:relative;width:150px;flex:none">${thumb(1)}${C("hide_members_only_videos", `<span style="position:absolute;left:4px;top:4px;background:#2ba640;font-size:10px;font-weight:700;padding:1px 5px;border-radius:3px">Members only</span>`, { tag: "span", style: "position:absolute;inset:0" })}</div><div><div class="t1" style="font-size:13px">Behind the build: the stove</div><div class="t2">Members only · 2 days ago</div></div></div>
  ${C("hide_posts_shelf", `<div style="margin:6px 12px 12px;border:1px solid #333;border-radius:12px;padding:12px"><b style="font-size:13px">Posts</b><div style="font-size:13px;margin-top:6px">Roof video drops Friday. What should we build next?</div></div>`, { blk: 1 })}
</div>`;

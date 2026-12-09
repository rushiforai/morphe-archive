(function(){
'use strict';
const o=__NITY_OPTIONS__,result=(status,extra={})=>({status,...extra});
if(!o.draw||!o.joined)return result('campaign_not_confirmed');
if(location.origin!=='https://idgame.shopee.com.my'||location.pathname!=='/newluckybox/iframe/1c9d5a600704fee5')return result('unsupported_campaign');
if(Date.now()>1797091199000)return result('campaign_expired');
if(document.visibilityState!=='visible')return result('hidden');
const visible=e=>!!e&&e.getBoundingClientRect().width>0&&e.getBoundingClientRect().height>0&&getComputedStyle(e).visibility!=='hidden'&&getComputedStyle(e).display!=='none';
const text=document.body.innerText;
if(/verification|captcha|sign in|log in|purchase|pay \d|buy taps/i.test(text))return result('needs_attention');
const campaign=Array.from(document.querySelectorAll('*')).some(e=>getComputedStyle(e).backgroundImage.includes('my-11134001-820l7-mvyrxq3phkp4e4.webp'));
if(!campaign)return result('campaign_changed');
const counts=text.match(/You have\s+(\d+)\s+taps left today/);
if(!counts)return result('counter_unavailable');
const remaining=Number(counts[1]);if(remaining>10)return result('unexpected_counter');
let s=window.__nityDrawRunner;if(!s||s.session!==o.session)s=window.__nityDrawRunner={session:o.session,taps:0,last:null,waiting:0,closed:false};
const prizes=Array.from(document.querySelectorAll('img[alt="prize-image"]')).filter(visible);
const closes=Array.from(document.querySelectorAll('img[alt="voucher-popup-close-button"]')).filter(visible);
if(prizes.length||closes.length){
 if(prizes.length!==1||closes.length!==1)return result('unknown_dialog');
 if(s.last===null)return result('existing_reward_popup');
 if(remaining!==s.last-1)return result('unconfirmed_result');
 const title=Array.from(document.querySelectorAll('[data-testid^="S.MainText-"]')).filter(visible);
 if(title.length!==1)return result('unknown_reward');
 const reward=title[0].textContent.trim().slice(0,120);
 if(!s.closed){s.closed=true;closes[0].click();return result('action',{action:'dismiss_confirmed_prize',reward,remaining});}
 return result('waiting_for_popup');
}
if(s.last!==null){
 if(remaining!==s.last-1){if(Date.now()-s.waiting>12000)return result('unconfirmed_result');return result('waiting_for_draw');}
 if(!s.closed){if(Date.now()-s.waiting>12000)return result('result_missing');return result('waiting_for_draw');}
 s.last=null;s.closed=false;
}
if(remaining===0)return result('free_taps_complete',{remaining});
if(s.taps>=10)return result('tap_limit');
const eggs=Array.from(document.querySelectorAll('img[alt="egg-box"]')).filter(visible);
if(eggs.length!==1)return result('unknown_control');
const b=eggs[0].closest('button');if(!b||!visible(b)||b.disabled)return result('loading');
const r=b.getBoundingClientRect();if(r.top<0||r.bottom>innerHeight)return result('control_outside_viewport');
if(o.dryRun)return result('planned',{remaining});
s.last=remaining;s.waiting=Date.now();s.closed=false;s.taps++;b.click();return result('action',{action:'free_tap',remaining});
})();

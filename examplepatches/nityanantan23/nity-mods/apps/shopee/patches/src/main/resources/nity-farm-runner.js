(function(options){
 'use strict';
 function result(status,extra){return Object.assign({status:status},extra||{});}
 if(location.origin!=='https://games.shopee.com.my'||location.pathname!=='/farm/')return result('wrong_origin');
 if(document.visibilityState!=='visible')return result('not_visible');
 if(!options||!options.session||!options.farm)return result('disabled');
 if(!window.egret||!Array.isArray(window.egret_stages)||egret_stages.length!==1)return result('loading');
 var state=window.__nityFarmRunner;
 if(!state||state.session!==options.session)state=window.__nityFarmRunner={session:options.session,water:0,harvest:false,picker:false,selected:false,planted:false};
 function visible(n){if(!n||!n.stage)return false;for(var p=n;p;p=p.parent)if(p.visible===false||p.alpha===0)return false;return true;}
 var nodes=[],all=[],overflow=false;
 function walk(n,depth){if(!n||depth>32||all.length>=5000){overflow=true;return;}all.push(n);if(visible(n))nodes.push(n);for(var c of n.$children||[])walk(c,depth+1);}
 walk(egret_stages[0],0);if(overflow)return result('unknown_scene');
 var labels=nodes.filter(n=>typeof n.text==='string').map(n=>n.text.trim());
 if(labels.includes('See My Coins')&&labels.some(t=>/^\d+ Coins?$/.test(t)))return result('reward_confirmation',{reward:labels.find(t=>/^\d+ Coins?$/.test(t))});
 function unique(list){return list.length===1?list[0]:null;}
 function fire(button,action){if(!visible(button)||button.enabled===false||!button.touchEnabled)return result('control_unavailable');if(options.dryRun)return result('planned',{action:action});var p=button.localToGlobal(button.width/2,button.height/2);var accepted=egret.TouchEvent.dispatchTouchEvent(button,egret.TouchEvent.TOUCH_TAP,true,true,p.x,p.y,0,false);return result(accepted?'action':'rejected',{action:action});}
 var main=unique(nodes.filter(n=>n.HarvestBtn&&n.PlantBtn));
 var pop=unique(all.filter(n=>n.name==='popLayer'));
 var popOpen=!!pop&&pop.$children&&pop.$children.some(visible);
 // A seed picker is recognized by both its dedicated list/Choose controls and item names.
 var picker=unique(nodes.filter(n=>n.ItemListBox&&n.ChooseBtn&&n.ChooseBtn.label==='Choose'&&visible(n.ChooseBtn)));
 if(picker){
  var crops=nodes.filter(n=>n.name==='cropItem');
  function hasName(n,text){var todo=[n],count=0;while(todo.length&&count++<100){var x=todo.pop();if(x.name==='cropItemName'&&x.text===text)return true;todo.push(...(x.$children||[]));}return false;}
  function coinAmount(n){var todo=[n],count=0;while(todo.length&&count++<100){var x=todo.pop();if(x.name==='cropItemName'&&typeof x.text==='string'){var m=x.text.trim().match(/^(\d+) Coins?(?:\s+OR\s+.+)?$/i);if(m)return Number(m[1]);}todo.push(...(x.$children||[]));}return 0;}
  var eligible=crops.filter(n=>(n.currentState==='normal'||n.currentState==='chosen')&&coinAmount(n)>0&&n.enabled!==false&&n.SeedPriceBox&&!visible(n.SeedPriceBox)&&n.RemindBtn&&!visible(n.RemindBtn));
  eligible.sort((a,b)=>coinAmount(b)-coinAmount(a));
  var seed=eligible[0];
  if(!seed)return result('seed_unavailable');
  if(!state.selected){var r=fire(seed,'select_highest_free_coin_seed');if(r.status==='action')state.selected=true;return r;}
  // Selection must visibly change before Choose can be invoked. Never trust the earlier tap alone.
  if(seed.selected!==true&&seed.currentState!=='chosen')return result('selection_unconfirmed');
  if(!state.planted){var r=fire(picker.ChooseBtn,'plant_highest_free_coin_seed');if(r.status==='action')state.planted=true;return r;}
  return result('waiting_for_plant');
 }
 if(popOpen)return result('unknown_dialog');
 if(!main)return result('unknown_scene');
 if(visible(main.HarvestBtn)&&main.HarvestBtn.label==='Harvest Now'){
  if(state.harvest)return result('waiting_for_reward');
  var r=fire(main.HarvestBtn,'harvest');if(r.status==='action')state.harvest=true;return r;
 }
 if(state.harvest)return result('harvest_result_unconfirmed');
 if(visible(main.PlantBtn)&&main.PlantBtn.label==='Pick New Seed'){
  if(state.picker)return result('waiting_for_picker');var r=fire(main.PlantBtn,'open_seed_picker');if(r.status==='action')state.picker=true;return r;
 }
 var kettle=unique(nodes.filter(n=>n.name==='kettle'));
 var control=unique(nodes.filter(n=>n.KettleWaters&&n.WaterNumber&&visible(n)));
 if(!kettle||!control||!main.WaterNumber||!visible(main.WaterNumber))return result('no_supported_control');
 var available=Number(control.WaterNumber.text),remaining=Number(main.WaterNumber.text);
 if(!Number.isFinite(available)||!Number.isFinite(remaining)||remaining<0)return result('unknown_water_state');
 if(state.pending){if(available>=state.pending.available&&remaining>=state.pending.remaining){if(Date.now()-state.pending.at>5000)return result('watering_unconfirmed');return result('waiting_for_water');}state.pending=null;}
 if(state.water>=3)return result('watering_complete',{waterActions:state.water,remaining:remaining});
 if(available<=0)return result('no_water',{remaining:remaining});
 if(control.isWatering)return result('watering_busy');
 var r=fire(control,'water');if(r.status==='action'){state.water++;state.pending={available:available,remaining:remaining,at:Date.now()};}return r;
})(__NITY_OPTIONS__)

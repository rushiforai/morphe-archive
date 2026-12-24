/* Compiled HBC99. Only direct, verified Metro owners are changed; all native data calls are cache-only. */
(function (global) {
    'use strict';
    if (global.LurkTwitchChat !== undefined || global[1998063107] !== undefined) return;
    let owners, original, overlayContext, columnContext, config = {}, installed = false;
    const received = new Map(), delayed = new Map(), snapshots = new WeakMap(), rowIndexes = new WeakMap();
    const WIDTHS = [20,25,35,40], LIMIT = 1000, catalogs = new Map(), stripes = new Map();
    let nextOwner = 0, columnWidth;
    const providerSubscribers = new Map();
    let providerTimer, providerToken;
    function stopProviders() {
        if (providerTimer !== undefined) global.clearTimeout(providerTimer);
        providerTimer=undefined;providerToken=undefined;
        const subscribers=Array.from(providerSubscribers.values());providerSubscribers.clear();
        for (const entry of subscribers) {
            entry.owner.active=false;data({op:'release',id:entry.owner.id});entry.refresh(value=>value+1);
        }
    }
    function pollProviders() {
        providerTimer=undefined;
        if (!providerSubscribers.size) return;
        const revision=data({op:'revision'});
        if (revision.active !== true || typeof revision.token !== 'string') {stopProviders();return;}
        if (revision.token !== providerToken) {
            providerToken=revision.token;
            for (const entry of providerSubscribers.values()) entry.refresh(value=>value+1);
        }
        if (providerSubscribers.size) providerTimer=global.setTimeout(pollProviders,2000);
    }
    function subscribeProvider(owner,refresh) {
        providerSubscribers.set(owner.id,{owner,refresh});
        if (providerTimer === undefined) providerTimer=global.setTimeout(pollProviders,2000);
        return ()=>{
            providerSubscribers.delete(owner.id);
            if (!providerSubscribers.size) {
                if (providerTimer !== undefined) global.clearTimeout(providerTimer);
                providerTimer=undefined;providerToken=undefined;
            }
        };
    }

    function bounded(map, key, value) {
        map.delete(key); map.set(key, value);
        if (map.size > LIMIT) map.delete(map.keys().next().value);
    }
    function data(value) {
        try { return JSON.parse(owners.native.NativeModules.TwitchRNFeedSettings.getLurkChatData(JSON.stringify(value))); }
        catch (_) { return {}; }
    }
    function settings() { const c = data({op:'config'}); return c.version === 1 ? c : {}; }
    // One native config read until something can have changed it: the native side calls invalidate()
    // when an activity resumes (Lurk settings is its own activity), and configure() reads it afresh.
    // Rows, bodies, timestamps and selectors then share it instead of each asking per render.
    let configStale = true;
    function cachedSettings() {
        if (configStale) { config = settings(); configStale = false; }
        return config;
    }
    // Keyword verdicts by line content, per config revision, so rerenders and the history selector
    // don't classify the same line again.
    const verdicts = new Map();
    function normal(line, masks) {
        return !!line && ['chat','firstchatter','channelpointsreward'].indexOf(line.type) >= 0 &&
            typeof line.id === 'string' && line.id.length > 0 && typeof line.user === 'string' &&
            typeof line.body === 'string' && line.body.length <= 10000 && !line.hidden && !line.isUnpublished &&
            !line.unpublished && !line.lowTrust && !line.isLowTrust && !line.automod && !line.isAutoMod &&
            !line.blocked && !(line.maskedRanges && line.maskedRanges.length) && !(masks && masks.length);
    }
    function proof(line) { return line.user + '\u0000' + line.body; }
    function key(channel,line) { return channel + '\u0000' + line.id; }
    function verdict(line) {
        if (!config.keywords || !line || typeof line.body !== 'string' || typeof line.user !== 'string') return 0;
        const id = line.id + '\u0000' + proof(line), cached = verdicts.get(id);
        if (cached && cached.revision === config.revision) return cached.value;
        const v = data({op:'verdict',user:line.user,body:line.body,id:line.id}).verdict;
        const value = v === 1 || v === 2 ? v : 0;
        bounded(verdicts,id,{revision:config.revision,value});
        return value;
    }
    function delayedPredicate(line,event) {
        config = cachedSettings();
        if (!config.deleted || !normal(line) || !event || ['delete','timeout','ban'].indexOf(event.kind) < 0) return undefined;
        const matches = event.kind === 'delete' ? line.id === event.targetMsgId : line.user.toLowerCase() === event.userLogin;
        if (!matches) return false;
        bounded(delayed,line,proof(line));
        line.deleted = true;
        return false; // Keep the original timer and release path; never publish early.
    }
    delayedPredicate[1998063109] = 1998063110;
    global[1998063107] = delayedPredicate;
    // The time by the Chat timestamps clock, as in Twitch's native chat. Twitch's own formatter here follows the phone's
    // 12 or 24-hour setting instead. Undefined for a line without a time.
    function clock(ts) {
        const date = new Date(ts), hours = date.getHours();
        if (hours !== hours) return undefined;
        return (config.clock === 1 ? hours % 12 || 12 : hours) + ':' + ('0' + date.getMinutes()).slice(-2);
    }
    // chat_text_size in percent; 0 (Twitch's default) and anything outside 50-200 leave the text as it is.
    function scale() {
        const s = config.scale;
        return config.appearance && typeof s === 'number' && s >= 50 && s <= 200 && s % 1 === 0 ? s / 100 : 1;
    }
    function textTree(tree, factor) {
        const R = owners.react;
        if (factor === 1 || !R.isValidElement(tree)) return tree;
        const changes = {};
        if (tree.type === owners.native.Text) {
            const style = owners.native.StyleSheet.flatten(tree.props.style) || {};
            const sizing = {};
            for (const name of ['fontSize','lineHeight']) if (typeof style[name] === 'number') sizing[name] = style[name] * factor;
            if (Object.keys(sizing).length) changes.style = [tree.props.style,sizing];
        }
        const children = tree.props.children;
        if (Array.isArray(children)) changes.children = children.map(child=>textTree(child,factor));
        else if (R.isValidElement(children)) changes.children = textTree(children,factor);
        return Object.keys(changes).length ? R.cloneElement(tree,changes) : tree;
    }
    function originalLine(props) {
        const message = props.message;
        if (!message || message.type !== undefined) return message;
        return canonicalLine(props);
    }
    function canonicalLine(props) {
        const message=props.message;
        if(!message)return undefined;
        // ChatLineComponent projects the row payload and omits its type. Recover only a matching
        // original store line; extension/callout rows without a store do not gain retention privileges.
        const state = props.chatStore && props.chatStore.getState();
        const lines = state && state.lines;
        if (!Array.isArray(lines)) return undefined;
        let index = rowIndexes.get(lines);
        if (!index) {
            index = new Map();
            for (const entry of lines.slice(-LIMIT)) if (entry && entry.line) index.set(entry.line.id,entry.line);
            rowIndexes.set(lines,index);
        }
        const line = index.get(message.id);
        return line && line.body === message.body && line.user === message.user ? line : undefined;
    }

    // The floating host omits store/channel in ChatLine's projected row. Scope authority to this
    // React tree and publish only the genuine original hook result after commit, never during render.
    function overlayHost(props) {
        const R=owners.react, channel=String(props.channelId || ''), login=String(props.channelLogin || '');
        const authority=R.useMemo(()=>({channel,login}),[channel,login]);
        const committed=R.useRef(null), pair=R.useState(null), binding=pair[0], setBinding=pair[1];
        R.useLayoutEffect(()=>{committed.current=authority;return ()=>{if(committed.current===authority)committed.current=null;};},[authority]);
        const publish=R.useMemo(()=>({
            attach(store,token) {if(committed.current===authority)setBinding({authority,store,token});},
            detach(token) {if(committed.current===authority)setBinding(old=>old && old.token===token ? null : old);}
        }),[authority]);
        const valid=/^[0-9]{1,12}$/.test(channel) && /^[a-z0-9_]{1,25}$/i.test(login);
        const value=R.useMemo(()=>valid ? {authority,publish,store:binding && binding.authority===authority ? binding.store : null} : null,[authority,publish,binding,valid]);
        // Preserve the original host component identity and all drag/collapse/scroll state.
        return R.createElement(overlayContext.Provider,{value},R.createElement(original.overlayHost,props));
    }
    function theatreStore(props) {
        const store=original.theatreStore(props), R=owners.react, context=R.useContext(overlayContext);
        const authority=context && context.authority, publish=context && context.publish;
        R.useEffect(()=>{
            if(!authority || authority.login!==String(props.channelLogin || '') || !store || typeof store.getState!=='function')return;
            const token={};publish.attach(store,token);return ()=>publish.detach(token);
        },[store,props.channelLogin,authority,publish]);
        return store;
    }
    function overlayRow(props,context) {
        if(!context || !context.store || (props.chatStore && props.chatStore!==context.store) ||
            (props.channelID!=null && String(props.channelID)!==context.authority.channel))return undefined;
        const next=Object.assign({},props,{chatStore:context.store,channelID:context.authority.channel});
        const line=canonicalLine(next), message=props.message;
        // A stale projected payload cannot borrow the current tree's canonical line/ownership.
        if(!line || !message || ['id','body','user','userId','sourceRoomID','deleted','hidden','isUnpublished'].some(name=>line[name]!==message[name]))return undefined;
        return next;
    }

    // The offline composer can open before the first message. It owns its own room subscription
    // without a chatter or badge lookup, and shares the catalog cache with message rows.
    // `viewed` is the channel whose chat is open; in a shared chat a row's `channel` can be another one.
    function useCatalog(enabled, channel, user, userId, composer, viewed) {
        const R = owners.react, ref = R.useRef(null), refresh = R.useState(0)[1];
        const owner = ref.current;
        R.useEffect(()=>{
            if (!enabled) return;
            // Each committed identity owns a distinct lease; retired effects cannot release its replacement.
            const lease={id:String(++nextOwner),channel,user,userId,active:false};
            lease.active = data({op:'acquire',id:lease.id,channel,user,userId,composer,viewed}).active === true;
            ref.current=lease;
            const unsubscribe=lease.active ? subscribeProvider(lease,refresh) : ()=>{};
            if (lease.active) refresh(value=>value+1);
            return ()=>{unsubscribe();lease.active=false;data({op:'release',id:lease.id});if(ref.current===lease)ref.current=null;};
        },[enabled,channel,user,userId,composer,viewed,config.revision]);
        if (!enabled || !owner || !owner.active || owner.channel!==channel || owner.user!==user || owner.userId!==userId) return null;
        let cached = catalogs.get(channel);
        const snapshot = data({op:'catalog',id:owner.id,generation:cached ? cached.generation : -1});
        if(snapshot.id!==owner.id || snapshot.channel!==channel || snapshot.user!==user || snapshot.userId!==userId) return null;
        if (snapshot.emotes && typeof snapshot.emotes === 'object') {
            cached = {generation:snapshot.generation,emotes:snapshot.emotes};
            catalogs.delete(channel);catalogs.set(channel,cached);
            if (catalogs.size > 16) catalogs.delete(catalogs.keys().next().value);
        }
        return {cached,snapshot,owner};
    }
    const providerID = id => typeof id === 'string' && /^lurk[7bfz][as]_.+/.test(id);
    const composerLists = new WeakMap();
    function chatData(...args) {
        const stock = original.chatData(...args), settings = cachedSettings();
        // useChatData(login, active, ..., userID, channelID, ...)
        const channel = String(args[4] || '');
        const enabled = !!(settings.emotes && (settings.picker || settings.bareMin) && /^[0-9]{1,12}$/.test(channel));
        const lease = useCatalog(enabled,channel,'','',true,channel);
        const catalog = lease && lease.cached;
        const sections = stock && stock.emoteSections, suggestions = stock && stock.emoteSuggestions;
        const additions = owners.react.useMemo(()=>{
            if (!catalog || !Array.isArray(sections) || !Array.isArray(suggestions)) return null;
            const seen = new Set(suggestions.map(e=>e.token));
            for (const section of sections) {
                if (Array.isArray(section.emotes)) for (const e of section.emotes) seen.add(e.token);
            }
            const titles = {'7':'7TV', b:'BetterTTV', f:'FrankerFaceZ', z:'FrankerFaceZ'};
            const groups = new Map(), extra = [];
            for (const token of Object.keys(catalog.emotes)) {
                const id = catalog.emotes[token];
                if (!providerID(id) || seen.has(token)) continue;
                const title = titles[id[4]], setID = 'lurk-' + title;
                if (!groups.has(title)) groups.set(title,{id:setID,category:'global',title,emotes:[]});
                const emote = {id,token,setID,type:'GLOBAL',assetType:id[5]==='a'?'ANIMATED':'STATIC'};
                groups.get(title).emotes.push(emote);
                extra.push(emote);
            }
            if (!extra.length) return null;
            const combined = suggestions.concat(extra);
            composerLists.set(combined,{stock:suggestions,settings});
            return {emoteSections:settings.picker ? sections.concat(Array.from(groups.values())) : sections,
                emoteSuggestions:combined};
        },[catalog,sections,suggestions,settings]);
        return additions ? Object.assign({},stock,additions) : stock;
    }
    function createEmoteProvider(list,...args) {
        const origin = composerLists.get(list);
        if (!origin) return original.completion(list,...args);
        const settings = origin.settings;
        const colon = original.completion(settings.picker ? list : origin.stock,...args);
        if (!settings.bareMin) return colon;
        // Reuse Twitch's rendering and replacement logic. Only the text to replace lacks the colon.
        const bare = original.completion(list,1,args[1]);
        return Object.assign({},colon,{getMatches(word) {
            if (typeof word !== 'string' || word.startsWith(':')) return colon.getMatches(word);
            if (word.length < settings.bareMin || !/^[a-z0-9]\S*$/i.test(word)) return null;
            const matches = bare.getMatches(':'+word);
            if (!Array.isArray(matches)) return null;
            const filtered = settings.anywhere ? matches :
                matches.filter(m=>m.replacement.toLowerCase().startsWith(word.toLowerCase()));
            return filtered.length ? filtered.map(m=>Object.assign({},m,{current:word})) : null;
        }});
    }

    function providers(props, origin) {
        const line = props.message;
        const channel = String(line.sourceRoomID || props.channelID || '');
        const enabled = !!config.providers && normal(origin,props.maskedRanges) && !line.deleted;
        const user = String(line.user || '').toLowerCase(), userId = String(line.userId || '');
        const lease = useCatalog(enabled,channel,user,userId,false,String(props.channelID || channel));
        if (!lease) return {};
        const {cached,snapshot,owner} = lease;
        const changes = {}, message = {}, native = Array.isArray(line.emotes) ? line.emotes : [];
        if (cached) {
            if (typeof props.onPressEmote === 'function') {
                changes.onPressEmote = (id,code,...rest)=>{
                    if (!providerID(id)) return props.onPressEmote(id,code,...rest);
                    if (owner.active && cached.emotes[code] === id) data({op:'emote',id:owner.id,emote:id,code});
                };
            }
            const chars = Array.from(line.body), added = [];
            for (let start=0; start<chars.length;) {
                if (/\s/.test(chars[start])) {start++;continue;}
                let end=start+1;while(end<chars.length && !/\s/.test(chars[end]))end++;
                const id=cached.emotes[chars.slice(start,end).join('')];
                if (providerID(id) &&
                    !native.some(span=>span.start<end && span.end>=start)) added.push({id,start,end:end-1});
                start=end;
            }
            if(added.length) message.emotes=native.concat(added).sort((a,b)=>a.start-b.start);
        }
        if (Array.isArray(snapshot.badges) && snapshot.badges.length) {
            const badges=Object.assign({},line.badges), registry=Object.assign({},props.badgeRegistry);
            snapshot.badges.slice(0,33).forEach((badge,index)=>{
                if (!badge || typeof badge.title!=='string' || typeof badge.url!=='string' ||
                    !/^(https:\/\/|data:image\/png;base64,)/.test(badge.url)) return;
                const set='lurk-provider-'+index, version='1', key=owners.badges.badgeKey(set,version);
                if (Object.prototype.hasOwnProperty.call(badges,set) || Object.prototype.hasOwnProperty.call(registry,key)) return;
                badges[set]=version;registry[key]={setID:set,version,title:badge.title,
                    image1x:badge.url,image2x:badge.url,image4x:badge.url};
            });
            message.badges=badges;changes.badgeRegistry=registry;
        }
        if(Object.keys(message).length) changes.message=Object.assign({},line,message);
        return changes;
    }

    function stripe(tree,channel,line,highlighted) {
        if (!config.appearance || !config.alternate || !line || !owners.react.isValidElement(tree)) return tree;
        let room=stripes.get(channel);
        if(!room) {
            room={next:false,rows:new Map()};stripes.set(channel,room);
            if(stripes.size>16)stripes.delete(stripes.keys().next().value);
        }
        if(!room.rows.has(line.id)) {bounded(room.rows,line.id,room.next);room.next=!room.next;}
        if(!room.rows.get(line.id) || highlighted) return tree;
        function style(stock) {
            const flat=owners.native.StyleSheet.flatten(stock)||{};
            return flat.backgroundColor && flat.backgroundColor!=='transparent' ? stock :
                [stock,{backgroundColor:'rgba(128,128,128,0.0784313725490196)'}];
        }
        const stock=tree.props.style;
        return owners.react.cloneElement(tree,{style:typeof stock==='function' ? state=>style(stock(state)) : style(stock)});
    }

    // Landscape chat width. Twitch splits the screen between video and chat here, for the column, the background behind
    // it and the zoom alike, and keeps the answer: the shares are read from it at every render, so they follow a
    // change in Lurk settings. A chat that the user widened, and a screen without video, keep Twitch's split.
    function chosenWidth() {
        if(columnWidth!==undefined)return columnWidth;
        const flags=cachedSettings();
        return flags.appearance && WIDTHS.indexOf(flags.width)>=0 ? flags.width : 0;
    }
    function columnSplit(options) {
        const stock=original.split(options);
        if(!options || options.expanded || !options.showsLocalVideo || !stock)return stock;
        return {get chat() {const width=chosenWidth();return width ? width+'%' : stock.chat;},
            get player() {const width=chosenWidth();return width ? (100-width)+'%' : stock.player;}};
    }
    function stage(props) {
        config=cachedSettings();
        const active=config.appearance && props.mode==='landscape-column-chat' &&
            !props.pipFloatSettled && !props.pipCompactFrame && !props.isTheatreDocked;
        const old=columnWidth;
        columnWidth=active && WIDTHS.indexOf(config.width)>=0 ? config.width : 0;
        let result;
        try {result=original.stage(props);} finally {columnWidth=old;}
        const R=owners.react, animated=owners.native.Animated && owners.native.Animated.View;
        const after=result.afterPlayerRegion;
        // Pinned foreground: Fragment[column[header?,chat View], siblings]. The column is a TheatreEntryChromeView, which
        // hands its style to an Animated.View.
        if(!R.isValidElement(after) || after.type!==R.Fragment || !Array.isArray(after.props.children))return result;
        const foreground=after.props.children[0];
        if(!animated || !R.isValidElement(foreground) || foreground.props.alwaysAnimated!==true ||
            !Array.isArray(foreground.props.children) || foreground.props.children.length!==2)return result;
        const header=foreground.props.children[0], content=foreground.props.children[1];
        if((header!=null && (!R.isValidElement(header) || header.type!==owners.native.View)) ||
            !R.isValidElement(content) || content.type!==owners.native.View)return result;
        const foregroundStyle=owners.native.StyleSheet.flatten(foreground.props.style)||{}, contentStyle=owners.native.StyleSheet.flatten(content.props.style)||{};
        if(foregroundStyle.flexDirection!=='column' || foregroundStyle.overflow!=='hidden' ||
            contentStyle.flex!==1 || contentStyle.minHeight!==0 || contentStyle.overflow!=='hidden')return result;
        const opacity=active && [25,50,75].indexOf(config.opacity)>=0 ? config.opacity : null;
        let root=result.beforePlayerRegion, color;
        if(opacity!==null) {
            // Pinned stage shape: Fragment[column background View[player,chat], optional extra].
            if(!R.isValidElement(root) || root.type!==R.Fragment || !Array.isArray(root.props.children) || root.props.children.length!==2)return result;
            const background=root.props.children[0];
            if(!R.isValidElement(background) || background.type!==owners.native.View || background.props.pointerEvents!=='none' ||
                background.props.accessibilityElementsHidden!==true || background.props.importantForAccessibility!=='no-hide-descendants' ||
                !Array.isArray(background.props.children) || background.props.children.length!==2)return result;
            const player=background.props.children[0],chat=background.props.children[1];
            if(!R.isValidElement(player) || player.type!==animated || !R.isValidElement(chat) || chat.type!==animated || chat.props.children!=null)return result;
            const style=owners.native.StyleSheet.flatten(chat.props.style)||{}, bodyColor=style.backgroundColor;
            if(bodyColor!==foregroundStyle.backgroundColor)return result;
            let rgb;
            if(typeof bodyColor==='string' && /^#[0-9a-f]{6}$/i.test(bodyColor))rgb=parseInt(bodyColor.slice(1),16);
            else if(typeof owners.native.processColor==='function')rgb=owners.native.processColor(bodyColor);
            if(typeof rgb!=='number')return result;
            color='rgba('+((rgb>>>16)&255)+','+((rgb>>>8)&255)+','+(rgb&255)+','+(opacity/100)+')';
            const children=background.props.children.slice();
            children[1]=R.cloneElement(chat,{style:[chat.props.style,{backgroundColor:'#000000'}]});
            const regions=root.props.children.slice();regions[0]=R.cloneElement(background,{children});
            root=R.cloneElement(root,{children:regions});
        }
        // Stable neutral Provider preserves chat state across opacity/default/exclusion changes.
        const children=foreground.props.children.slice();
        const provide=part=>R.cloneElement(part,{children:R.createElement(columnContext.Provider,{value:opacity},part.props.children)});
        if(header!=null)children[0]=provide(header);
        children[1]=provide(content);
        const regions=after.props.children.slice();
        regions[0]=R.cloneElement(foreground,{children,...(opacity===null ? {} : {style:[foreground.props.style,{backgroundColor:color}]})});
        return Object.assign({},result,{beforePlayerRegion:root,afterPlayerRegion:R.cloneElement(after,{children:regions})});
    }
    function classicColumn(props) {
        const R=owners.react, opacity=R.useContext(columnContext), result=original.classicColumn(props);
        if([25,50,75].indexOf(opacity)<0 || props.layoutMode!=='landscape-column-chat')return result;
        // Original column owns these covering fills; fallback/composer surfaces stay stock.
        if(!R.isValidElement(result) || result.type!==owners.native.View || result.props.testID!=='theatre-chat')return result;
        const boundary=result.props.children;
        if(!R.isValidElement(boundary) || boundary.props.name!=='RightColumn' || boundary.props.level!=='error' || typeof boundary.props.renderFallback!=='function')return result;
        const area=boundary.props.children;
        if(!R.isValidElement(area) || area.type!==owners.chatArea.ChatArea)return result;
        const rootStyle=owners.native.StyleSheet.flatten(result.props.style)||{}, areaStyle=owners.native.StyleSheet.flatten(area.props.style)||{};
        if(rootStyle.flex!==1 || areaStyle.flex!==1 || typeof rootStyle.backgroundColor!=='string' || rootStyle.backgroundColor!==areaStyle.backgroundColor)return result;
        const next=R.cloneElement(area,{style:[area.props.style,{backgroundColor:'transparent'}]});
        return R.cloneElement(result,{style:[result.props.style,{backgroundColor:'transparent'}],children:R.cloneElement(boundary,{children:next})});
    }
    // The CHAT label paints the column's color once more.
    function columnHeader(props) {
        const R=owners.react, opacity=R.useContext(columnContext), result=original.columnHeader(props);
        if([25,50,75].indexOf(opacity)<0 || !R.isValidElement(result) || result.type!==owners.native.View ||
            result.props.testID!=='chat-column-header')return result;
        return R.cloneElement(result,{style:[result.props.style,{backgroundColor:'transparent'}]});
    }

    function row(props) {
        config = cachedSettings();
        const R = owners.react;
        const context=R.useContext(overlayContext), scoped=context && overlayRow(props,context);
        if(scoped)props=scoped;
        const metrics = R.useContext(owners.metrics.ChatTextMetricsContext);
        const fontScale = R.useContext(owners.metrics.ChatFontScaleContext);
        const line = props.message, origin = context ? scoped && canonicalLine(props) : originalLine(props), channel = String(props.channelID || '');
        let next = props;
        const changes = providers(props,origin);
        if (config.timestamps) { changes.showTimestamp = true; changes.hideTimestamp = false; }
        if (normal(origin,props.maskedRanges) && !line.hidden && !line.isUnpublished) {
            if (!line.deleted) bounded(received,key(channel,line),proof(line));
            else if (config.deleted && !line.modActionType &&
                (received.get(key(channel,line)) === proof(line) || delayed.get(origin) === proof(line))) {
                changes.message = Object.assign({},line,{modActionType:'delete'});
                // The ordinary-viewer placeholder had no content actions. Retaining its body must
                // not turn URLs, emotes or reply/thread callbacks back on.
                changes.openURL = changes.onPressEmote = changes.onReply = changes.onOpenThread = undefined;
            }
        }
        const v = verdict(line);
        if (v === 1) changes.highlighted = true;
        if (Object.keys(changes).length) next = Object.assign({},props,changes);
        // Always call the same original function, including hidden rows, preserving its hook sequence.
        let tree = original.row.type ? original.row.type(next) : original.row(next);
        if (v === 2) return null;
        if(normal(origin,props.maskedRanges)) tree=stripe(tree,channel,line,v===1 || props.highlighted);
        const factor = scale();
        tree = textTree(tree,factor);
        if (factor !== 1) {
            const scaled = metrics && Object.assign({},metrics);
            if (scaled) for (const name of ['xHeight','ascender','descender','capHeight','attachmentHeight'])
                if (typeof scaled[name] === 'number') scaled[name] *= factor;
            tree = R.createElement(owners.metrics.ChatTextMetricsContext.Provider,{value:scaled},tree);
            tree = R.createElement(owners.metrics.ChatFontScaleContext.Provider,{value:fontScale * factor},tree);
        }
        return tree;
    }
    function body(props) {
        config = cachedSettings();
        const next = config.appearance && config.plain && props.action ? Object.assign({},props,{action:false}) : props;
        return textTree(original.body(next),scale());
    }
    function timestamp(props) {
        config = cachedSettings();
        let tree = original.timestamp(props);
        const time = config.timestamps ? clock(props.tmiSentTs) : undefined;
        if (time !== undefined && owners.react.isValidElement(tree))
            tree = owners.react.cloneElement(tree,{children:[time,'\u00a0']});
        return textTree(tree,scale());
    }
    function format(ts,...rest) {
        config = cachedSettings();
        const time = config.timestamps ? clock(ts) : undefined;
        return time !== undefined ? time : original.format(ts,...rest);
    }
    function selected(store,select) {
        config = cachedSettings();
        const c = config.keywords;
        const wrapped = owners.react.useMemo(()=>snapshot=>{
            if (!c || !Array.isArray(snapshot.lines)) return select(snapshot);
            let cached = snapshots.get(snapshot);
            // Config revision changes invalidate verdicts without altering the underlying store.
            if (!cached || cached.revision !== config.revision) {
                const lines = snapshot.lines.filter(entry=>verdict(entry.line) !== 2);
                cached = {revision:config.revision,value:lines.length === snapshot.lines.length ? snapshot : Object.assign({},snapshot,{lines})};
                snapshots.set(snapshot,cached);
            }
            return select(cached.value);
        },[select,c,config.revision]);
        return original.selector(store,wrapped);
    }
    function useStore(channel,options) {
        const store = original.store(channel,options);
        owners.react.useEffect(()=>{
            const id='store'+(++nextOwner), room=String(channel || '');
            const state=store && store.getState(), handlers=state && state._tmiClient && state._tmiClient.lineHandlers;
            // The original store is keyed by channel login; provider row leases separately use numeric IDs.
            if (!(handlers instanceof Set) || !/^[a-z0-9_]{1,25}$/i.test(room)) return;
            let active=data({op:'watch',id,channel:room}).active===true;
            if (!active) return;
            const incoming=line=>{
                const current=cachedSettings();
                if (!active || !current.keywords || !current.vibrate || !normal(line) || line.deleted || line.isHistorical) return;
                data({op:'live',id,channel:room,messageId:line.id,user:line.user,body:line.body});
            };
            handlers.add(incoming);
            return ()=>{active=false;handlers.delete(incoming);data({op:'unwatch',id});};
        },[store,channel]);
        return store;
    }
    // Compact stream info: with the video on its side, the channel buttons move from the row of their own up beside
    // the title. Upright, folded away, switched off or built differently, the bar stays as Twitch drew it.
    function channelMetadata(props) {
        const R=owners.react, flags=cachedSettings(), compact=flags.compactInfo===true && !props.isPortraitMetadata && !props.collapsed;
        const result=original.channelMetadata(props);
        if(!compact)return result;
        const is=(element,id)=>R.isValidElement(element) && element.props.testID===id;
        const parts=element=>R.isValidElement(element) && Array.isArray(element.props.children) ? element.props.children : [];
        const bar=parts(result);
        if(!is(result,'channel-metadata') || bar.length!==3 || !is(bar[0],'channel-metadata-collapsible'))return result;
        const body=bar[0].props.children, rows=parts(body), header=parts(rows[0]), lines=parts(header[1]);
        if(rows.length!==3 || header.length!==2 || lines.length!==3)return result;
        const short=flags.hideCategory===true, text=short && is(lines[2],'stream-category') ?
            R.cloneElement(header[1],{children:[lines[0],lines[1],null]}) : header[1];
        const row=[header[0],text], buttons=parts(bar[2]);
        let below=bar[2];
        if(is(bar[2],'channel-metadata-persistent-row') && buttons.length===2 && is(buttons[1],'channel-metadata-actions')) {
            // Twitch stretches the buttons over a row that fills the width; beside the title they are as wide as their text.
            const actions=buttons[1].props.children, wide=R.isValidElement(actions) && actions.props.expanded===true && Array.isArray(actions.props.buttons);
            row.push(buttons[0],R.cloneElement(buttons[1],{style:[buttons[1].props.style,{flex:0,maxWidth:'60%'}],
                children:wide ? R.cloneElement(actions,{expanded:false,buttons:actions.props.buttons.map(button=>Object.assign({},button,{fullWidth:false}))}) : actions}));
            below=null;
        }
        const top=R.cloneElement(rows[0],{children:row});
        return R.cloneElement(result,{children:[R.cloneElement(bar[0],{children:R.cloneElement(body,{children:[top,short ? null : rows[1],rows[2]]})}),bar[1],below]});
    }
    function restore() {
        if (!installed) return;
        stopProviders();
        owners.chatData.useChatData=original.chatData;owners.completion.createEmoteProvider=original.completion;
        owners.row.ChatMessageRow=original.row;owners.body.MessageBody=original.body;
        owners.time.TimestampPart=original.timestamp;owners.time.formatTimestamp=original.format;
        owners.store.useChatSelector=original.selector;owners.store.useChatStore=original.store;
        owners.stage.useClassicStagePresentation=original.stage;owners.split.resolveColumnSplit=original.split;
        owners.classicColumn.ClassicChatColumn=original.classicColumn;owners.columnHeader.ChatColumnHeader=original.columnHeader;owners.info.ChannelMetadata=original.channelMetadata;
        owners.overlayHost.OneChatOverlayHost=original.overlayHost;owners.theatreStore.useTheatreChatStore=original.theatreStore;
        installed=false;received.clear();delayed.clear();catalogs.clear();stripes.clear();verdicts.clear();
    }
    const api = {invalidate() { configStale = true; }, configure(raw) {
        const contract = JSON.parse(raw);
        if (!owners) {
            const found = {};
            for (const key of ['react','native','row','body','time','store','metrics','badges','stage','split','overlayHost','theatreStore','classicColumn','columnHeader','chatArea','chatData','completion','info']) found[key] = global.__r(contract[key]);
            for (const pair of [['row','ChatMessageRow'],['body','MessageBody'],['time','TimestampPart'],['time','formatTimestamp'],['store','useChatStore'],['store','useChatSelector'],['stage','useClassicStagePresentation'],['split','resolveColumnSplit'],['overlayHost','OneChatOverlayHost'],['theatreStore','useTheatreChatStore'],['classicColumn','ClassicChatColumn'],['columnHeader','ChatColumnHeader'],['chatData','useChatData'],['completion','createEmoteProvider'],['info','ChannelMetadata']]) {
                const descriptor = Object.getOwnPropertyDescriptor(found[pair[0]],pair[1]);
                if (!descriptor || !descriptor.writable || !descriptor.value) throw Error('Twitch chat owner contract: '+pair[1]);
            }
            if (typeof found.native.NativeModules.TwitchRNFeedSettings.getLurkChatData !== 'function') throw Error('Twitch chat native contract');
            if (typeof found.badges.badgeKey !== 'function') throw Error('Twitch chat badge contract');
            for(const name of ['createContext','createElement','useContext','useMemo','useRef','useState','useEffect','useLayoutEffect'])
                if(typeof found.react[name]!=='function')throw Error('Twitch chat React contract: '+name);
            if(typeof found.overlayHost.OneChatOverlayHost!=='function' || typeof found.theatreStore.useTheatreChatStore!=='function')throw Error('Twitch overlay owner contract');
            if(typeof found.classicColumn.ClassicChatColumn!=='function' || typeof found.chatArea.ChatArea!=='function')throw Error('Twitch column owner contract');
            owners=found;
            overlayContext=owners.react.createContext(null);columnContext=owners.react.createContext(null);
            original={chatData:owners.chatData.useChatData,completion:owners.completion.createEmoteProvider,
                row:owners.row.ChatMessageRow,body:owners.body.MessageBody,timestamp:owners.time.TimestampPart,
                format:owners.time.formatTimestamp,store:owners.store.useChatStore,selector:owners.store.useChatSelector,
                stage:owners.stage.useClassicStagePresentation,split:owners.split.resolveColumnSplit,
                overlayHost:owners.overlayHost.OneChatOverlayHost,theatreStore:owners.theatreStore.useTheatreChatStore,classicColumn:owners.classicColumn.ClassicChatColumn,columnHeader:owners.columnHeader.ChatColumnHeader,
                channelMetadata:owners.info.ChannelMetadata};
        }
        configStale=true;config=cachedSettings();
        if (!config.timestamps && !config.deleted && !config.keywords && !config.appearance && !config.providers &&
            !config.compactInfo) {restore();return;}
        if (installed) return;
        owners.chatData.useChatData=chatData;owners.completion.createEmoteProvider=createEmoteProvider;
        owners.row.ChatMessageRow=owners.react.memo(row);owners.body.MessageBody=body;
        owners.time.TimestampPart=timestamp;owners.time.formatTimestamp=format;
        owners.store.useChatSelector=selected;owners.store.useChatStore=useStore;
        owners.stage.useClassicStagePresentation=stage;owners.split.resolveColumnSplit=columnSplit;
        owners.classicColumn.ClassicChatColumn=classicColumn;owners.columnHeader.ChatColumnHeader=columnHeader;owners.info.ChannelMetadata=channelMetadata;
        owners.overlayHost.OneChatOverlayHost=overlayHost;owners.theatreStore.useTheatreChatStore=theatreStore;
        installed=true;
        global.console.log('Lurk Twitch: chat consumers installed');
    }};
    global.LurkTwitchChat=api;
    global.RN$registerCallableModule('LurkTwitchChat',()=>api);
    global.console.log('Lurk Twitch: compiled chat bootstrap registered');
    // Some of the replaced functions are React hooks that call hooks of their own. Replaced between two renders of a
    // mounted component they change its hooks, and React then fails the whole stream page ("This page didn't load").
    // The native side's configure() call is queued and can come after the first render, so this script, which runs
    // before any surface, installs itself. The queued call then finds everything in place.
    try {
        const modules = global.nativeModuleProxy, feed = modules && modules.TwitchRNFeedSettings;
        const contract = feed && feed.getLurkChatData(JSON.stringify({op:'contract'}));
        if (typeof contract === 'string' && contract !== '{}') api.configure(contract);
    } catch (error) { global.console.log('Lurk Twitch: chat not installed while loading: '+(error && error.message)); }
})(globalThis);

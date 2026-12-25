// Issue #23: exercise the real Free Nitro send transformation without asserting a rendering fix.
// Run: node tests/issue23_render_trace.cjs
'use strict';
const fs = require('node:fs');
const vm = require('node:vm');
const assert = require('node:assert/strict');
const src = fs.readFileSync('patches/src/main/resources/fifix/bootstrap.js', 'utf8');
function extract(start, end) {
    const a = src.indexOf(start), b = src.indexOf(end, a + 1);
    assert(a >= 0 && b > a, `missing ${start}`);
    return src.slice(a, b);
}
const funcs = extract('    function shareLink(name, uri)', '    function sendMessage(orig, self, args)');
const ctx = {
    Set, settings: {hyperlinks: false}, padding: false, enabled: key => key !== 'emojiPadding' || ctx.padding,
    user: {id:'1', premiumType:0},
    currentUser() { return ctx.user; },
    channelStore: {getChannel: () => ({guild_id:'10'})},
    emojiStore: {getCustomEmojiById: id => ({id, guildId:'20', animated:true, available:true})},
    capability: () => false,
};
vm.createContext(ctx);
vm.runInContext(funcs + '\nthis.convert = emojiMessage;', ctx);
const token = '<a:example:123456789012345678>';
const input = {content:token};
const gif = 'https://cdn.discordapp.com/emojis/123456789012345678.gif?size=48&quality=lossless';
assert.equal(ctx.convert(input, '42').content, gif, 'unavailable animated emoji becomes a GIF URL');
assert.equal(input.content, token, 'original message is not mutated');
ctx.capability = () => true;
assert.equal(ctx.convert(input, '42'), input, 'usable Nitro emoji stays a native emoji token');
ctx.capability = () => false;
assert.equal(ctx.convert({content:'`' + token + '`'}, '42').content, '`' + token + '`', 'inline code is not converted');
ctx.settings.hyperlinks = true;
assert.equal(ctx.convert(input, '42').content, '[example](' + gif + ')', 'masked link has a different message representation');
assert(src.includes('https://media.discordapp.net/stickers/'), 'Free Nitro sticker links use a distinct CDN path');
console.log('PASS #23: Free Nitro GIF link vs usable native emoji token; code and masked-link controls');
console.log('LIMIT: sender transformation only; no server unfurl, Android UI, or screenshot provenance tested.');

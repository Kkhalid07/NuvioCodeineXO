// Run from the repository root with node scripts/check-arabic.cjs.
const fs = require('node:fs');
const assert = require('node:assert/strict');
const read = path => fs.readFileSync(path, 'utf8');
const resources = 'composeApp/src/commonMain/composeResources';
const web = 'composeApp/src/desktopMain/resources';
function strings(locale) {
    const dir = resources + '/' + locale;
    const result = new Map();
    for (const file of fs.readdirSync(dir).filter(name => name.endsWith('.xml'))) {
        const source = read(dir + '/' + file);
        const entries = [...source.matchAll(/<(string|plurals)\s+name="([^"]+)"[^>]*>([\s\S]*?)<\/\1>/g)];
        assert.equal(entries.length, (source.match(/<(?:string|plurals)\s/g) || []).length, file);
        for (const [, kind, key, value] of entries) {
            assert(!result.has(key), 'duplicate ' + key);
            assert(value.trim(), 'empty ' + key);
            result.set(key, { kind, file, value });
        }
    }
    return result;
}
function placeholders(text) {
    return [...text.matchAll(/%(?:\d+\$)?[dsf]|\{[a-zA-Z_]+\}/g)].map(m => m[0]).sort();
}
const base = strings('values');
const ar = strings('values-ar');
let matched = 0, same = 0, plural = 0;
for (const [key, item] of base) {
    if (item.file === 'strings_usenet.xml') continue; // Android-only, AppFeaturePolicy.desktop
    const entry = ar.get(key);
    assert(entry, 'missing ' + key);
    assert.equal(entry.kind, item.kind, key);
    if (item.kind === 'string') {
        assert.deepEqual(placeholders(entry.value), placeholders(item.value), key);
        if (item.value === entry.value) same++;
    } else {
        const quantities = text => Object.fromEntries([...text.matchAll(/<item quantity="(\w+)">([\s\S]*?)<\/item>/g)].map(m => [m[1], m[2]]));
        const source = quantities(item.value);
        const target = quantities(entry.value);
        assert(target.other, key);
        for (const [quantity, value] of Object.entries(target)) {
            // Arabic may spell the count out in zero, singular and dual forms.
            const expected = placeholders(source[quantity] || source.other);
            if (['zero','one','two'].includes(quantity) && !placeholders(value).length && expected.length === 1 && /d$/.test(expected[0])) continue;
            assert.deepEqual(placeholders(value), expected, key + ' ' + quantity);
        }
        plural++;
    }
    matched++;
}
const script = read(web + '/ui-ar.js');
const labels = JSON.parse(script.match(/Object\.freeze\((\{[\s\S]*?\})\);/)[1]);
for (const [name, value] of Object.entries(labels)) {
    assert(/[\u0600-\u06ff]/.test(value), name);
    assert.deepEqual(placeholders(name), placeholders(value), name);
}
for (const name of ['player-ui/controls.js', 'player-ui/party.js','remote/index.html','player-ui/controls.html']) {
    const text = read(web + '/' + name);
    for (const [, , key] of text.matchAll(/uiCopy\[(["'])(.*?)\1\]/g)) assert(Object.hasOwn(labels, key), name + ': ' + key);
    if (name.endsWith('.html')) assert(text.includes('/* __NUVIO_UI_COPY__ */'));
    if (name.endsWith('.js')) new Function(text);
}
console.log({ base:base.size, arabic:ar.size, windows:matched, plural, same, webLabels:Object.keys(labels).length });

const player = read(web + '/player-ui/controls.js');
const segment = (from, to) => {
    const a = player.indexOf(from), b = player.indexOf(to, a + from.length);
    assert(a >= 0 && b > a, from);
    return player.slice(a,b);
};
const shortcuts = new Function(
    segment('const defaultShortcutBindings =', 'let shortcutSteps =') +
    segment('const shortcutModifierKeys =', 'let cheatSheetOverlay =') +
    'return { shortcutActionForEvent, shortcutCommandForAction, shortcutBindings };'
)();
for (const [chord, expected] of Object.entries(shortcuts.shortcutBindings)) {
    const parts = chord.split('+');
    const code = parts.pop();
    const event = { code, key: code, ctrlKey: parts.includes('Ctrl'), shiftKey: parts.includes('Shift'), altKey: parts.includes('Alt') };
    assert.equal(shortcuts.shortcutActionForEvent(event), expected, chord);
}
for (const [key,action] of Object.entries({
    KeyI:'streamStats', KeyY:'miniPlayer', KeyP:'pictureInPicture', KeyR:'resize',
    Backquote:'speedPanel', KeyW:'partyPanel', Equal:'eyeFilterPanel', Space:'togglePlay',
    ArrowRight:'seekForward', ArrowLeft:'seekBack', ArrowUp:'volumeUp', ArrowDown:'volumeDown',
})) assert.equal(shortcuts.shortcutActionForEvent({code:key}), action);
for (const [key,action] of [['seekBack','keyboardSeekBack'], ['seekForward','keyboardSeekForward']]) {
    assert.equal(shortcuts.shortcutCommandForAction(key), action);
}
for (const lang of ['ar','en']) {
    const menu = ['Playback speed','Aspect ratio','Picture in Picture','Mini player','Watch party','Playback statistics','Eye filter'];
    const elements = menu.map(data => ({
        childNodes:[{nodeType:3,data}], hasAttribute:()=>false, classList:{add(){}}
    }));
    const document = { documentElement:{lang}, querySelectorAll:()=>elements };
    const copy = new Function('document','Node',script + '\nreturn uiCopy;')(document,{TEXT_NODE:3});
    menu.forEach((key,i)=>{
        const expected = lang === 'ar' ? labels[key] : key;
        assert.equal(copy[key],expected);
        assert.equal(elements[i].childNodes[0].data,expected);
    });
}
console.log('Checked shortcuts:', Object.keys(shortcuts.shortcutBindings).length);

// Exercise the real drawer handler and horizontal chip scrolling without a player session.
const drawerHandler = player.slice(
    player.indexOf('codeineQuickDrawer.addEventListener("keydown"'),
    player.indexOf('codeineQuickDrawer.addEventListener("keyup"')
);
const scrollHandler = player.slice(
    player.indexOf('const scrollChildIntoContainer ='),
    player.indexOf('const appendFilterChip =')
);
for (const rtl of [true, false]) {
    const doc = {};
    const items = Array.from({length: 3}, () => ({
        focus() { doc.activeElement = this; }
    }));
    let keydown;
    const drawer = {addEventListener(type, callback) { if (type === 'keydown') keydown = callback; }};
    new Function('document', 'codeineQuickDrawer', 'rtlMenus', 'quickMenuItems',
        'isQuickMenuOpen', 'isPlayerBackKey', drawerHandler)(doc, drawer, rtl, () => items, true, () => false);
    const press = key => keydown({key, code: key, preventDefault() {}, stopImmediatePropagation() {}});
    items[0].focus();
    press(rtl ? 'ArrowLeft' : 'ArrowRight');
    assert.equal(doc.activeElement, items[1]);
    press(rtl ? 'ArrowRight' : 'ArrowLeft');
    assert.equal(doc.activeElement, items[0]);
    press('End');
    assert.equal(doc.activeElement, items[2]);
    press('Home');
    assert.equal(doc.activeElement, items[0]);

    const scroll = new Function('getComputedStyle', scrollHandler + '\nreturn scrollChildIntoContainer;')(
        () => ({direction: rtl ? 'rtl' : 'ltr'})
    );
    const row = {offsetLeft: 10, scrollLeft: rtl ? -20 : 20, getBoundingClientRect: () => ({right: 300})};
    const chip = {offsetLeft: 110, getBoundingClientRect: () => ({right: 220})};
    scroll(row, chip);
    assert.equal(row.scrollLeft, rtl ? -100 : 100);
}
console.log('Drawer keys and filter scrolling passed for RTL and LTR');

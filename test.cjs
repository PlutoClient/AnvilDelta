const test=require('node:test'), assert=require('node:assert/strict');
const {regionName,parse,compare,example}=require('./engine.js');
function file(sector=2,stamp=1) {
    const bytes=new Uint8Array(16384), view=new DataView(bytes.buffer);
    view.setUint32(0,sector*256+1);
    view.setUint32(4096,stamp);
    view.setUint32(sector*4096,2);
    bytes.set([3,10],sector*4096+4);
    return bytes;
}
test('negative region coordinates and final block positions',()=>{
    assert.deepEqual(regionName('r.-1.2.mca'),[-1,2]);
    const r=compare(file(),file(),-1,2);
    assert.equal(r[0].x,-32);
    assert.equal(r[1023].z,95);
    assert.equal(r[1023].x,-1);
    assert.throws(()=>regionName('not.mca'));
});
test('relocation and padding do not change the payload',()=>{
    const other=file(3);
    other[16383]=88;
    assert.equal(compare(file(),other,0,0)[0].state,'Same');
    assert.equal(compare(file(),file(3,2),0,0)[0].state,'Time only');
    other[3*4096+5]=11;
    assert.equal(compare(file(),other,0,0)[0].state,'Rewritten');
});
test('bad lengths and overlaps are reported',()=>{
    const bytes=file(), view=new DataView(bytes.buffer);
    view.setUint32(4,513);
    assert.ok(parse(bytes)[0].issue);
    assert.ok(parse(bytes)[1].issue);
    view.setUint32(8192,4093);
    assert.match(parse(bytes)[1].issue,/size/);
    assert.throws(()=>parse(bytes.slice(0,4096)));
});
test('external records are never silently equal',()=>{
    const bytes=file();
    bytes[8196]=130;
    assert.equal(compare(bytes,bytes,0,0)[0].state,'External');
});
test('demo exercises all ordinary differences',()=>{
    const states=new Set(compare(example(false),example(true),0,0).map(r=>r.state));
    for(const k of ['Same','New','Missing','Rewritten','Time only','Empty']) assert.ok(states.has(k));
});

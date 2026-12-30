'use strict';
const Anvil = (() => {
    const sector = 4096;
    function regionName(name) {
        const match = /^r\.(-?\d+)\.(-?\d+)\.mca$/i.exec(name);
        if (!match) throw Error('Use the original name, for example r.-1.2.mca.');
        const coords = match.slice(1).map(Number);
        if (coords.some(n => Math.abs(n)>100000)) throw Error('Region coordinates out of range.');
        return coords;
    }

    function parse(bytes) {
        if (bytes.length < sector * 2) throw Error('Incomplete region header. Select a full .mca file.');
        const view = new DataView(bytes.buffer, bytes.byteOffset, bytes.byteLength);
        const chunks = [];
        const owners = new Map();
        for (let i = 0; i < 1024; i++) {
            const entry = view.getUint32(4*i);
            const start = entry >>> 8;
            const count = entry & 255;
            const chunk = {stamp:view.getUint32(sector+4*i), start, count, present:entry!==0, issue:''};
            chunks.push(chunk);
            if (!entry) continue;
            if (start<2 || !count || (start+count)*sector>bytes.length) {
                chunk.issue='Invalid sector range';
                continue;
            }
            for (let n=start; n<start+count; n++) {
                if (owners.has(n)) {
                    chunk.issue='Overlapping sectors';
                    chunks[owners.get(n)].issue='Overlapping sectors';
                } else owners.set(n,i);
            }
            const pos = start * sector;
            const length = view.getUint32(pos);
            if (length<1 || length+4>count*sector) {
                chunk.issue='Invalid record size';
                continue;
            }
            const marker = bytes[pos+4];
            chunk.external = Boolean(marker & 128);
            chunk.codec = marker & 127;
            if (!chunk.external && length===1) chunk.issue='Empty internal payload';
            chunk.payload = bytes.subarray(pos+4,pos+4+length);
        }
        return chunks;
    }

    function status(a,b) {
        if (a.issue || b.issue) return 'Inspect';
        if (a.external || b.external) return 'External';
        if (!a.present) return b.present?'New':'Empty';
        if (!b.present) return 'Missing';
        if (a.payload.length!==b.payload.length) return 'Rewritten';
        for (let j=0;j<a.payload.length;j++) {
            if (a.payload[j]!==b.payload[j]) return 'Rewritten';
        }
        return a.stamp===b.stamp?'Same':'Time only';
    }

    function compare(before,after,rx,rz) {
        const old=parse(before), next=parse(after);
        return old.map((a,i)=>{
            const b=next[i];
            const x=rx*32+i%32, z=rz*32+Math.floor(i/32);
            return {x,z,state:status(a,b),a,b};
        });
    }

    // Small synthetic records exercise the container format without game assets.
    function example(after) {
        const bytes = new Uint8Array(1026*sector);
        const view = new DataView(bytes.buffer);
        let start=2;
        for (let i=0;i<1024;i++) {
            const x=i%32-15, z=Math.floor(i/32)-14;
            const r=Math.hypot(x,z);
            if (r>12 && !(after && Math.abs(x-z)<3 && z>0)) continue;
            if (after && x < -6 && z < 0 && z > -6) continue;
            const changed=after && (r<4 || Math.abs(x+z)<1.5);
            view.setUint32(i*4,start*256+1);
            view.setUint32(sector+i*4,1728000000+(after && (changed||i%13===0)?7200:0));
            view.setUint32(start*sector,3);
            bytes.set([3,i%256,changed?1:0],start*sector+4);
            start++;
        }
        return bytes;
    }
    return {regionName,parse,compare,example};
})();
if (typeof module!=='undefined') module.exports=Anvil;

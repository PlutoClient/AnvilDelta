package dev.plutoclient.anvildelta;

import java.io.*;
import java.nio.file.*;
import java.nio.*;
import java.util.*;
import java.util.regex.*;
import java.time.Instant;

final class Core {
    static final int SECTOR=4096;
    static final Pattern NAME=Pattern.compile("r\\.(-?\\d+)\\.(-?\\d+)\\.mca");
    static final String[] STATES={"Empty","Same","Time only","New","Missing","Rewritten","External","Inspect"};
    static final int[] COLORS={0xff172438,0xff485976,0xffac8bff,0xff5ce4c8,0xffff8780,0xffffc861,0xff72bdff,0xffff73d2};
    record Row(int x,int z,int state,long oldTime,long newTime,String issue) {
        String shortLabel() { return STATES[state]+"   "+x+", "+z; }
        String detail() {
            return "X "+x*16+"  Z "+z*16+"   "+shortLabel()+"   "+issue;
        }
    }
    static int[] position(String name) {
        Matcher m=NAME.matcher(name);
        if(!m.matches()) throw new IllegalArgumentException("Use an original r.X.Z.mca filename.");
        int x=Integer.parseInt(m.group(1)),z=Integer.parseInt(m.group(2));
        if(Math.abs((long)x)>100000 || Math.abs((long)z)>100000) throw new IllegalArgumentException("Bad region coordinates.");
        return new int[]{x,z};
    }
    static class Entry {
        long timestamp;
        int offset,len;
        String error="";
        boolean external;
    }
    static Entry[] index(byte[] bytes) {
        if(bytes.length<8192) throw new IllegalArgumentException("Incomplete region header.");
        var b=ByteBuffer.wrap(bytes);
        var slots=new Entry[1024];
        int[] owners=new int[bytes.length/SECTOR];
        for(int i=0;i<1024;i++) {
            Entry e=slots[i]=new Entry();
            e.timestamp=Integer.toUnsignedLong(b.getInt(SECTOR+i*4));
            int loc=b.getInt(4*i);
            if(loc==0) continue;
            int sector=loc>>>8,n=loc&255;
            if(sector<2 || n==0 || sector+n>owners.length) {
                e.error="Invalid sector range";continue;
            }
            for(int j=sector;j<sector+n;j++) {
                if(owners[j]>0) e.error=slots[owners[j]-1].error="Overlapping sectors";
                owners[j]=i+1;
            }
            e.offset=sector*SECTOR+4;
            e.len=b.getInt(e.offset-4);
            if(e.len<1 || e.len>n*SECTOR-4) {e.error="Bad record size";continue;}
            e.external=bytes[e.offset]<0;
            if(!e.external && e.len==1) e.error="Empty payload";
        }
        return slots;
    }
    static Row[] diff(byte[] a,byte[] b,int rx,int rz) {
        var before=index(a); var after=index(b);
        var out=new Row[1024];
        for(int i=0;i<1024;i++) {
            var p=before[i]; var q=after[i];
            int state;
            if(!p.error.isEmpty() || !q.error.isEmpty()) state=7;
            else if(p.external || q.external) state=6;
            else if(p.offset==0) state=q.offset==0?0:3;
            else if(q.offset==0) state=4;
            else if(!Arrays.equals(a,p.offset,p.offset+p.len,b,q.offset,q.offset+q.len)) state=5;
            else state=p.timestamp==q.timestamp?1:2;
            String problem=(p.error.isEmpty()?"":"old: "+p.error+" ")+(q.error.isEmpty()?"":"new: "+q.error);
            out[i]=new Row(rx*32+i%32,rz*32+i/32,state,p.timestamp,q.timestamp,problem);
        }
        return out;
    }
    static byte[] read(Path path) throws IOException {
        if(!Files.isRegularFile(path) || Files.size(path)>128L*1024*1024)
            throw new IOException("Choose a regular .mca file up to 128 MiB per copy.");
        return Files.readAllBytes(path);
    }
    static Row[] compare(Path older,Path newer) throws IOException {
        var xy=position(older.getFileName().toString());
        if(!older.getFileName().equals(newer.getFileName())) throw new IOException("Region names must match.");
        if(Files.isSameFile(older,newer)) throw new IOException("Select two different backup copies.");
        return diff(read(older),read(newer),xy[0],xy[1]);
    }
    static String date(long epoch) { return epoch==0?"unknown":Instant.ofEpochSecond(epoch).toString(); }
}

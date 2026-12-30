package dev.plutoclient.anvildelta;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Text;
import java.nio.file.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import static dev.plutoclient.anvildelta.Core.*;

public final class Tool extends Panel {
    Path first;
    Row[] records;
    int selected=-1;
    List<Integer> shown=new ArrayList<>();
    public Tool() { super("Drop old .mca then new .mca from matching backups. Filter by state below.",""); }
    @Override void controls() {
        action("Reset",4,this::start);
        action("From folder",4,this::folder);
        action("Filter",4,this::filter);
        action("CSV",4,this::export);
    }
    @Override void start() {
        records=null; first=null; selected=-1; input("");
        reset("Waiting for older backup  /  read only");
        lines.add("Drag a region file onto this screen, then drop the newer copy.");
        lines.add("Or click Folder, then place matching files in old/ and new/.");
        lines.add("For From folder, type the filename above, e.g. r.-1.2.mca.");
        lines.add("Use the same dimension and folder type in each backup.");
        lines.add("A rewrite means different bytes, not necessarily changed terrain.");
        lines.add("External .mcc records are not opened. Limit 128 MiB per file.");
        attempt(()->{Files.createDirectories(dir.resolve("old"));Files.createDirectories(dir.resolve("new"));});
    }
    void folder() {
        String name=input();
        position(name);
        scan(dir.resolve("old").resolve(name),dir.resolve("new").resolve(name));
    }
    @Override void dropped(List<Path> paths) {
        require(paths.size()==1,"Drop one file at a time, older copy first.");
        Path p=paths.getFirst(); position(p.getFileName().toString());
        if(first==null) {
            first=p;
            records=null; selected=-1;
            reset("Older copy: "+p.getFileName());
            lines.add("Now drop the newer backup of the same region.");
            lines.add("Reset to choose another older copy.");
        } else scan(first,p);
    }
    void scan(Path a,Path b) {
        job("Comparing stored records...",()->compare(a,b),result->{
            records=result; first=null; selected=-1;
            input(""); filter();
        });
    }
    @Override void enter() { if(records==null) folder(); else filter(); }
    void filter() {
        require(records!=null,"Load a region pair first.");
        String query=input().toLowerCase(Locale.ROOT);
        shown.clear();
        int[] counts=new int[STATES.length];
        for(int i=0;i<1024;i++) {
            Row r=records[i]; counts[r.state()]++;
            if(query.isEmpty()?r.state()>1:query.equals("all") || r.shortLabel().toLowerCase(Locale.ROOT).contains(query)) shown.add(i);
        }
        reset("New "+counts[3]+"   Missing "+counts[4]+"   Rewritten "+counts[5]+"   Time "+counts[2]+"   Inspect "+counts[7]+"   External "+counts[6]);
        for(int id:shown) lines.add(records[id].shortLabel());
        info("Click a cell for block coordinates. Filter 'all' includes unchanged and empty slots.");
    }
    @Override int rowColor(int i) {
        if(records==null) return INK;
        int k=records[shown.get(i)].state();
        return k<2?MUTED:COLORS[k];
    }
    @Override int diagramSize() { return records==null?0:192; }
    @Override void paint(DrawContext c,int x,int y,int s,int mx,int my) {
        for(int i=0;i<1024;i++) {
            int col=i%32,row=i/32;
            int a=x+col*s/32,b=y+row*s/32,d=x+(col+1)*s/32,f=y+(row+1)*s/32;
            c.fill(a,b,d-(s>=128?1:0),f-(s>=128?1:0),i==selected?INK:COLORS[records[i].state()]);
            if(mx>=a && mx<d && my>=b && my<f) {
                Row v=records[i];
                setTooltip(Text.literal(v.detail()+"\nOld "+date(v.oldTime())+"\nNew "+date(v.newTime())));
            }
        }
    }
    @Override void onRow(int i) { if(records!=null) select(shown.get(i)); }
    @Override void onGraphic(int x,int y,int s) {
        if(records!=null) select(((x+1)*32-1)/s+32*(((y+1)*32-1)/s));
    }
    void select(int i) { selected=i; info(records[i].detail()); }
    void export() {
        require(records!=null,"Load two backups first.");
        Row[] snapshot=records;
        save(timed("chunks","csv"),()->{
            StringBuilder out=new StringBuilder(csv("Chunk X","Chunk Z","Min X","Min Z","State","Old UTC","New UTC","Issue"));
            for(Row v:snapshot) out.append(csv(v.x(),v.z(),v.x()*16,v.z()*16,STATES[v.state()],date(v.oldTime()),date(v.newTime()),v.issue()));
            return out.toString().getBytes(StandardCharsets.UTF_8);
        });
    }
}

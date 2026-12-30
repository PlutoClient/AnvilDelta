package dev.plutoclient.anvildelta;

import java.nio.ByteBuffer;
import static dev.plutoclient.anvildelta.Core.*;

public class Checks {
    static byte[] sample(int sector,int stamp) {
        var b=ByteBuffer.allocate(16384);
        b.putInt(0,sector*256+1);
        b.putInt(4096,stamp);
        b.putInt(sector*4096,2);
        b.put(sector*4096+4,(byte)3);
        b.put(sector*4096+5,(byte)10);
        return b.array();
    }
    public static void main(String[] args) {
        var a=sample(2,1);
        var b=sample(3,1);
        var rows=diff(a,b,-1,2);
        assert rows[0].state()==1;
        assert rows[0].x()==-32 && rows[1023].z()==95;
        assert diff(a,sample(3,2),0,0)[0].state()==2;
        b[12293]=11;
        assert diff(a,b,0,0)[0].state()==5;
        b[12292]=(byte)130;
        assert diff(a,b,0,0)[0].state()==6;
        ByteBuffer.wrap(a).putInt(4,513);
        assert !index(a)[0].error.isEmpty() && !index(a)[1].error.isEmpty();
        assert position("r.-1.2.mca")[0]==-1;
        assert diff(new byte[8192],sample(2,0),0,0)[0].state()==3;
        assert diff(sample(2,0),new byte[8192],0,0)[0].state()==4;
    }
}

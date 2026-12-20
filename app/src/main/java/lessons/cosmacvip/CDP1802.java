package lessons.cosmacvip;

public class CDP1802 {

    private static int FETCH=0;
    private static int EXEC1=1;
    private static int EXEC2=2;
    private static int IDLE=3;

    private CosmacVip cosmacVip;
    public int intReq;
    public int dmaReq;
    private int status;

    // registers
    private int d;
    private int[] r = new int[16];
    private int p, x;
    private int t;
    private int ie;
    private int i, n;
    public int ef1, ef2, ef3, ef4;
    public volatile int q;
    private int df;

    public CDP1802(CosmacVip cv) {
        cosmacVip=cv;
        reset();
    }

    public void reset() {
        status=FETCH;

        p=0;
        x=0;
        r[0]=0;
        q=0;
        if (cosmacVip.qView !=null)
            cosmacVip.qView.status = LEDView.OFF;
        ie=1;
    }

    public void machineCycle() {
        int xx;

        if (status==FETCH) {
            if (dmaReq==1) {
                cosmacVip.cdp1861.dma(cosmacVip.read(r[0]));
                r[0]=(r[0]+1)&0xffff;
                // dmaReq = 0;
                return;
            }
            if (intReq==1 && ie==1) {
                t=(x<<4)|p;
                p=1;
                x=2;
                ie=0;
                // intReq = 0;
                return;
            }
            int fetch=cosmacVip.read(r[p])&0xff;
            r[p]=(r[p]+1)&0xffff;
            i=(fetch>>4)&0x0f;
            n=fetch&0x0f;
            status=EXEC1;
            return;
        }

        if (status==IDLE) {
            if (dmaReq==1) {
                status=FETCH;
                cosmacVip.cdp1861.dma(cosmacVip.read(r[0]));
                r[0]=(r[0]+1)&0xffff;
                // dmaReq = 0;
                return;
            }
            if (intReq==1 && ie==1) {
                status=FETCH;
                t=(x<<4)|p;
                p=1;
                x=2;
                ie=0;
                // intReq = 0;
                return;
            }
            return;
        }

        if (status==EXEC1) {
            switch (i) {
                case 0:
                    if (n==0) {
                        status=IDLE;
                        return;
                    }
                    d = cosmacVip.read(r[n])&0xff;
                    break;
                case 1:
                    r[n]=(r[n]+1)&0xffff;
                    break;
                case 2:
                    r[n]=(r[n]-1)&0xffff;
                    break;
                case 3:
                    switch (n) {
                        case 0:  // BR
                            r[p] = (r[p]&0xff00)|(cosmacVip.read(r[p])&0xff);
                            break;
                        case 1:  // BQ
                            if (q==1)  r[p] = (r[p]&0xff00)|(cosmacVip.read(r[p])&0xff);
                            else  r[p]=(r[p]+1)&0xffff;
                            break;
                        case 2:  // BZ
                            if (d==0)  r[p] = (r[p]&0xff00)|(cosmacVip.read(r[p])&0xff);
                            else  r[p]=(r[p]+1)&0xffff;
                            break;
                        case 3:  // BDF BPZ BGE
                            if (df==1)  r[p] = (r[p]&0xff00)|(cosmacVip.read(r[p])&0xff);
                            else  r[p]=(r[p]+1)&0xffff;
                            break;
                        case 4:  // B1
                            if (ef1==1)  r[p] = (r[p]&0xff00)|(cosmacVip.read(r[p])&0xff);
                            else  r[p]=(r[p]+1)&0xffff;
                            break;
                        case 5:  // B2
                            if (ef2==1)  r[p] = (r[p]&0xff00)|(cosmacVip.read(r[p])&0xff);
                            else  r[p]=(r[p]+1)&0xffff;
                            break;
                        case 6:  // B3
                            if (ef3==1)  r[p] = (r[p]&0xff00)|(cosmacVip.read(r[p])&0xff);
                            else  r[p]=(r[p]+1)&0xffff;
                            break;
                        case 7:  // B4
                            if (ef4==1)  r[p] = (r[p]&0xff00)|(cosmacVip.read(r[p])&0xff);
                            else  r[p]=(r[p]+1)&0xffff;
                            break;
                        case 8:  // NBR SKP
                            r[p]=(r[p]+1)&0xffff;
                            break;
                        case 9:  // BNQ
                            if (q==0)  r[p] = (r[p]&0xff00)|(cosmacVip.read(r[p])&0xff);
                            else  r[p]=(r[p]+1)&0xffff;
                            break;
                        case 0xA:  // BNZ
                            if (d!=0)  r[p] = (r[p]&0xff00)|(cosmacVip.read(r[p])&0xff);
                            else  r[p]=(r[p]+1)&0xffff;
                            break;
                        case 0xB:  // BNF BM BL
                            if (df==0)  r[p] = (r[p]&0xff00)|(cosmacVip.read(r[p])&0xff);
                            else  r[p]=(r[p]+1)&0xffff;
                            break;
                        case 0xC:  // BN1
                            if (ef1==0)  r[p] = (r[p]&0xff00)|(cosmacVip.read(r[p])&0xff);
                            else  r[p]=(r[p]+1)&0xffff;
                            break;
                        case 0xD:  // BN2
                            if (ef2==0)  r[p] = (r[p]&0xff00)|(cosmacVip.read(r[p])&0xff);
                            else  r[p]=(r[p]+1)&0xffff;
                            break;
                        case 0xE:  // BN3
                            if (ef3==0)  r[p] = (r[p]&0xff00)|(cosmacVip.read(r[p])&0xff);
                            else  r[p]=(r[p]+1)&0xffff;
                            break;
                        case 0xF:  // BN4
                            if (ef4==0)  r[p] = (r[p]&0xff00)|(cosmacVip.read(r[p])&0xff);
                            else  r[p]=(r[p]+1)&0xffff;
                            break;
                    }
                    break;
                case 4:
                    d = cosmacVip.read(r[n])&0xff;
                    r[n]=(r[n]+1)&0xffff;
                    break;
                case 5:  // STR
                    cosmacVip.write(r[n], (byte)d);
                    break;
                case 6:
                    switch (n) {
                        case 0:  // IRX
                            r[x]=(r[x]+1)&0xffff;
                            break;
                        case 1:  // OUT 1
                            cosmacVip.cdp1861.display = CDP1861.OFF;
                            r[x]=(r[x]+1)&0xffff;
                            break;
                        case 2:  // OUT 2
                            cosmacVip.cd4515.datum = cosmacVip.read(r[x]) & 0x0f;
                            if (cosmacVip.buttonstatus[cosmacVip.cd4515.datum]==1)  ef3=1;
                            else  ef3=0;
                            r[x]=(r[x]+1)&0xffff;
                            break;
                        case 3:  // OUT 3
                            r[x]=(r[x]+1)&0xffff;
                            break;
                        case 4:  // OUT 4
                            cosmacVip.cd4013.status = CD4013.UNSET;
                            r[x]=(r[x]+1)&0xffff;
                            break;
                        case 5:  // OUT 5
                            r[x]=(r[x]+1)&0xffff;
                            break;
                        case 6:  // OUT 6
                            r[x]=(r[x]+1)&0xffff;
                            break;
                        case 7:  // OUT 7
                            r[x]=(r[x]+1)&0xffff;
                            break;
                        case 8:
                            break;
                        case 9:  // IN 1
                            cosmacVip.cdp1861.display = CDP1861.ON;
                            break;
                        case 0xA:  // IN 2
                        case 0xB:  // IN 3
                        case 0xC:  // IN 4
                        case 0xD:  // IN 5
                        case 0xE:  // IN 6
                        case 0xF:  // IN 7
                    }
                    break;
                case 7:
                    switch (n) {
                        case 0:  // RET
                            xx=x;
                            x = (cosmacVip.read(r[xx])>>4)&0x0f;
                            p = cosmacVip.read(r[xx])&0x0f;
                            r[xx]=(r[xx]+1)&0xffff;
                            ie=1;
                            break;
                        case 1:  // DIS
                            xx=x;
                            x = (cosmacVip.read(r[xx])>>4)&0x0f;
                            p = cosmacVip.read(r[xx])&0x0f;
                            r[xx]=(r[xx]+1)&0xffff;
                            ie=0;
                            break;
                        case 2:  // LDXA
                            d = cosmacVip.read(r[x])&0xff;
                            r[x]=(r[x]+1)&0xffff;
                            break;
                        case 3:  // STXD
                            cosmacVip.write(r[x], (byte)d);
                            r[x]=(r[x]-1)&0xffff;
                            break;
                        case 4:  // ADC
                            d += (cosmacVip.read(r[x])&0xff) + df;
                            if (d > 0xff)  df=1;
                            else  df=0;
                            d &= 0xff;
                            break;
                        case 5:  // SDB
                            d = ((cosmacVip.read(r[x])&0xff)|0x0100) -d -(1-df);
                            if (d > 0xff)  df=1;
                            else df=0;
                            d &= 0xff;
                            break;
                        case 6:  // SHRC RSHR
                            d |= df<<8;
                            df = d&1;
                            d = d>>1;
                            break;
                        case 7:  // SMB
                            d = (d|0x0100) -(cosmacVip.read(r[x])&0xff) -(1-df);
                            if (d > 0xff)  df=1;
                            else df=0;
                            d &= 0xff;
                            break;
                        case 8:  // SAV
                            cosmacVip.write(r[x], (byte)t);
                            break;
                        case 9:  // MARK
                            t = (x<<4) | p;
                            cosmacVip.write(r[2], (byte)t);
                            x = p;
                            r[2]=(r[2]-1)&0xffff;
                            break;
                        case 0xA:  // REQ
                            q = 0;
                            cosmacVip.qView.status = LEDView.OFF;
                            break;
                        case 0xB:  // SEQ
                            q = 1;
                            cosmacVip.qView.status = LEDView.ON;
                            break;
                        case 0xC:  // ADCI
                            d += (cosmacVip.read(r[p])&0xff) +df;
                            if (d > 0xff)  df=1;
                            else df=0;
                            d &= 0xff;
                            r[p]=(r[p]+1)&0xffff;
                            break;
                        case 0xD:  // SDBI
                            d = ((cosmacVip.read(r[p])&0xff)|0x0100) -d -(1-df);
                            if (d > 0xff)  df=1;
                            else df=0;
                            d &= 0xff;
                            r[p]=(r[p]+1)&0xffff;
                            break;
                        case 0xE:  // SHLC RSHL
                            d = d<<1;
                            d |= df;
                            if (d > 0xff)  df=1;
                            else df=0;
                            d &= 0xff;
                            break;
                        case 0xF:  // SMBI
                            d = (d|0x0100) -(cosmacVip.read(r[p])&0xff) -(1-df);
                            if (d > 0xff)  df=1;
                            else df=0;
                            d &= 0xff;
                            r[p]=(r[p]+1)&0xffff;
                            break;
                    }
                    break;
                case 8:  // GLO
                    d = r[n]&0xff;
                    break;
                case 9:  // GHI
                    d = (r[n]>>8)&0xff;
                    break;
                case 0xA:  // PLO
                    r[n] = (r[n]&0xff00) | (d&0xff);
                    break;
                case 0xB:  // PHI
                    r[n] = (r[n]&0x00ff) | ((d&0xff) <<8);
                    break;
                case 0xC:
                    switch (n) {
                        case 0:  // LBR
                            r[p] = ((cosmacVip.read(r[p])&0xff)<<8) | (cosmacVip.read(r[p]+1)&0xff);
                            break;
                        case 1:  // LBQ
                            if (q==1)
                                r[p] = ((cosmacVip.read(r[p])&0xff)<<8) | (cosmacVip.read(r[p]+1)&0xff);
                            else  r[p]=(r[p]+2)&0xffff;
                            break;
                        case 2:  // LBZ
                            if (d==0)
                                r[p] = ((cosmacVip.read(r[p])&0xff)<<8) | (cosmacVip.read(r[p]+1)&0xff);
                            else  r[p]=(r[p]+2)&0xffff;
                            break;
                        case 3:  // LBDF
                            if (df==1)
                                r[p] = ((cosmacVip.read(r[p])&0xff)<<8) | (cosmacVip.read(r[p]+1)&0xff);
                            else  r[p]=(r[p]+2)&0xffff;
                            break;
                        case 4:  // NOP
                            break;
                        case 5:
                            if (q==0)  r[p]=(r[p]+2)&0xffff;
                            break;
                        case 6:  // LSNZ
                            if (d!=0)  r[p]=(r[p]+2)&0xffff;
                            break;
                        case 7:  // LSNF
                            if (df==0)  r[p]=(r[p]+2)&0xffff;
                            break;
                        case 8:  // NLBR LSKP
                            r[p]=(r[p]+2)&0xffff;
                            break;
                        case 9:  // LBNQ
                            if (q==0)
                                r[p] = ((cosmacVip.read(r[p])&0xff)<<8) | (cosmacVip.read(r[p]+1)&0xff);
                            else  r[p]=(r[p]+2)&0xffff;
                            break;
                        case 0xA:  // LBNZ
                             if (d!=0)
                                r[p] = ((cosmacVip.read(r[p])&0xff)<<8) | (cosmacVip.read(r[p]+1)&0xff);
                            else  r[p]=(r[p]+2)&0xffff;
                            break;
                        case 0xB:  // LBNF
                            if (df==0)
                                r[p] = ((cosmacVip.read(r[p])&0xff)<<8) | (cosmacVip.read(r[p]+1)&0xff);
                            else  r[p]=(r[p]+2)&0xffff;
                            break;
                        case 0xC:  // LSIE
                            if (ie==1)  r[p]=(r[p]+2)&0xffff;
                            break;
                        case 0xD:  // LSQ
                            if (q==1)  r[p]=(r[p]+2)&0xffff;
                            break;
                        case 0xE:  // LSZ
                            if (d==0)  r[p]=(r[p]+2)&0xffff;
                            break;
                        case 0xF:  // LSDF
                            if (df==1)  r[p]=(r[p]+2)&0xffff;
                            break;
                    }
                    status = EXEC2;  // CNs needs 3 machine cycles
                    return;
                case 0xD:  // SETP
                    p = n;
                    break;
                case 0xE:  // SETX
                    x = n;
                    break;
                case 0xF:
                    switch (n) {
                        case 0:  // LDX
                            d = cosmacVip.read(r[x])&0xff;
                            break;
                        case 1:  // OR
                            d |=  cosmacVip.read(r[x])&0xff;
                            break;
                        case 2:  // AND
                            d &=  cosmacVip.read(r[x])&0xff;
                            break;
                        case 3:  // XOR
                            d ^=  cosmacVip.read(r[x])&0xff;
                            break;
                        case 4:  // ADD
                            d +=  cosmacVip.read(r[x])&0xff;
                            if (d > 0xff)  df=1;
                            else df=0;
                            d &= 0xff;
                            break;
                        case 5:  // SD
                            d = ((cosmacVip.read(r[x])&0xff)|0x0100) - d;
                            if (d > 0xff)  df=1;
                            else df=0;
                            d &= 0xff;
                            break;
                        case 6:  // SHR
                            df = d&1;
                            d = d>>1;
                            break;
                        case 7:  // SM
                            d = (d|0x0100) -(cosmacVip.read(r[x])&0xff);
                            if (d > 0xff)  df=1;
                            else df=0;
                            d &= 0xff;
                            break;
                        case 8: // LDI
                            d = cosmacVip.read(r[p])&0xff;
                            r[p]=(r[p]+1)&0xffff;
                            break;
                        case 9:  // ORI
                            d |=  cosmacVip.read(r[p])&0xff;
                            r[p]=(r[p]+1)&0xffff;
                            break;
                        case 0xA:  // ANI
                            d &=  cosmacVip.read(r[p])&0xff;
                            r[p]=(r[p]+1)&0xffff;
                            break;
                        case 0xB:  // XRI
                            d ^=  cosmacVip.read(r[p])&0xff;
                            r[p]=(r[p]+1)&0xffff;
                            break;
                        case 0xC:  // ADI
                            d +=  cosmacVip.read(r[p])&0xff;
                            if (d > 0xff)  df=1;
                            else df=0;
                            d &= 0xff;
                            r[p]=(r[p]+1)&0xffff;
                            break;
                        case 0xD: // SDI
                            d = ((cosmacVip.read(r[p])&0xff)|0x0100) -d;
                            if (d > 0xff)  df=1;
                            else df=0;
                            d &= 0xff;
                            r[p]=(r[p]+1)&0xffff;
                            break;
                        case 0xE: // SHL
                            d = d<<1;
                            if (d > 0xff)  df=1;
                            else df=0;
                            d &= 0xff;
                            break;
                        case 0xF: // SMI
                            d = (d|0x0100) -(cosmacVip.read(r[p])&0xff);
                            if (d > 0xff)  df=1;
                            else df=0;
                            d &= 0xff;
                            r[p]=(r[p]+1)&0xffff;
                            break;
                    }
                    break;
            }
            status = FETCH;
            return;
        }

        if (status == EXEC2) {
            status = FETCH;
            return;
        }

    }

}

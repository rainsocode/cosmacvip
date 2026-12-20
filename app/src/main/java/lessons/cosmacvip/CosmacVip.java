package lessons.cosmacvip;

public class CosmacVip {

    public VipView vipView;
    public LEDView pwrView, qView, tapeView;
    public int[] buttonstatus = new int[0x10];

    public CDP1802 cdp1802;  // cpu
    public CDP1861 cdp1861;  // vip
    public CDPR566 cdpr566;  // rom
    public I2114 i2114;  // ram
    public CD4013 cd4013;  // address latch
    public CD4515 cd4515;  // keyboard latch
    public CA555 ca555;  // beeper
    public TapeDeck tapeDeck;

    public CosmacVip() {
        cdp1802 = new CDP1802(this);  // cpu
        cdp1861 = new CDP1861(this);  // vip
        cdpr566 = new CDPR566(this);  // rom
        i2114 = new I2114(this);  // ram
        cd4013 = new CD4013(this);  // address latch
        cd4515 = new CD4515(this);  // keyboard latch
        ca555 = new CA555(this);  // beeper
        tapeDeck = new TapeDeck(this);
    }

    public void reset() {
        cdp1802.reset();
        cdp1861.reset();
    }

    public void run() {
        cd4013.status=CD4013.SET;
    }

    public void machineCycle() {
        cdp1861.machineCycle();
        cdp1802.machineCycle();
        tapeDeck.machineCycle();
    }

    public byte read(int addr) {
        if (addr<0x0200 && cd4013.status==CD4013.SET)  return cdpr566.read(addr);
        if (addr<0x1000 && cd4013.status==CD4013.UNSET)  return i2114.read(addr);
        if (0x8000<=addr && addr<0x8200)  return cdpr566.read(addr-0x8000);
        return 0;
    }

    public void write(int addr, byte datum) {
        if (addr<0x1000)  i2114.write(addr, datum);
    }

    public void invalidateLEDViews() {
        pwrView.invalidate();
        qView.invalidate();
        tapeView.invalidate();
        tapeView.status = LEDView.OFF;
        if (cdp1861.display == cdp1861.OFF) {
            vipView.clearPixels();
            vipView.invalidate();
        }
    }
}

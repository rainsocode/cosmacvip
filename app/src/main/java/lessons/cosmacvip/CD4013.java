package lessons.cosmacvip;


public class CD4013 {

    public static int UNSET=0;
    public static int SET=1;

    private CosmacVip cosmacVip;
    public int status;

    public CD4013(CosmacVip cv) {
        cosmacVip=cv;
    }

}

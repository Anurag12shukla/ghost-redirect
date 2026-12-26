package dev.anurag.ghost;
public class ContractTest {
    static class Renamed { private String whatever; private boolean ok; }
    static class Ambiguous { String first,second; }
    public static void main(String[] args) throws Exception {
        assert DownloadContract.urlField(Renamed.class).getName().equals("whatever");
        try {DownloadContract.urlField(Ambiguous.class);throw new AssertionError();}
        catch(NoSuchFieldException expected){}
        assert DownloadContract.valid("https://example.com/a?b=1");
        for(String s:new String[]{"blob:https://example.com","http://example.com","https://user@example.com","https://",null})
            assert !DownloadContract.valid(s);
        Object[] a=new Object[39];
        a[1]="LEGACY_DOWNLOAD";a[2]="test";a[12]=1000L;a[18]=new Object();
        a[6]=a[11]=a[20]=a[35]=false;a[23]=true;a[24]=a[34]=0;
        assert DownloadContract.eligible(a,2000);
        assert !DownloadContract.eligible(a,32000);
        assert !DownloadContract.eligible(new Object[40],2000);
        for(int i:new int[]{6,11,20,23,35}){
            Object[] copy=a.clone();copy[i]=!(Boolean)a[i];
            assert !DownloadContract.eligible(copy,2000);
        }
        for(int i:new int[]{24,34}){
            Object[] copy=a.clone();copy[i]=1;
            assert !DownloadContract.eligible(copy,2000);
        }
        a[1]="LEGACY_DOWNLOAD_INCOGNITO";
        assert !DownloadContract.eligible(a,2000);
        System.out.println("Download contract checks passed");
    }
}

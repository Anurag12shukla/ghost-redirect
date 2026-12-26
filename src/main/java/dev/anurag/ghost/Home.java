package dev.anurag.ghost;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.webkit.*;
import java.net.URI;
import java.nio.charset.StandardCharsets;

public final class Home extends Activity {
    private WebView view;
    private static final String PKG="com.xychr.ghostdownloader";
    private Intent draft(String link) {
        return new Intent(Intent.ACTION_SEND).setClassName(PKG,PKG+".DraftActivity")
            .setType("text/plain").putExtra(Intent.EXTRA_TEXT,link);
    }
    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        view=new WebView(this);
        view.setBackgroundColor(0xff101014);
        view.setOnApplyWindowInsetsListener((v,i)->{
            v.setPadding(i.getSystemWindowInsetLeft(),i.getSystemWindowInsetTop(),
                         i.getSystemWindowInsetRight(),i.getSystemWindowInsetBottom());
            return i;
        });
        setContentView(view);
        WebSettings s=view.getSettings();
        s.setAllowFileAccess(false);
        s.setAllowContentAccess(false);
        s.setBlockNetworkLoads(true);
        s.setJavaScriptEnabled(true);
        view.setWebViewClient(new WebViewClient(){
            @Override public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest r){return true;}
        });
        view.addJavascriptInterface(new Actions(),"Device");
        try(java.io.InputStream in=getAssets().open("home.html");
            java.util.Scanner reader=new java.util.Scanner(in,StandardCharsets.UTF_8.name())){
            String html=reader.useDelimiter("\\A").next();
            view.loadDataWithBaseURL(null,html,"text/html","UTF-8",null);
        } catch(java.io.IOException e){finish();}
    }
    public final class Actions {
        @JavascriptInterface public boolean ready(){
            try {
                android.content.pm.ActivityInfo a=getPackageManager().getActivityInfo(draft("").getComponent(),0);
                return a.enabled && a.exported && a.applicationInfo.enabled;
            } catch(Exception e){return false;}
        }
        @JavascriptInterface public boolean send(String url){
            try {
                URI u=URI.create(url);
                if(!"https".equalsIgnoreCase(u.getScheme()) || u.getHost()==null || u.getRawUserInfo()!=null) return false;
                startActivity(draft(url));
                return true;
            } catch(RuntimeException e){return false;}
        }
    }
    @Override protected void onResume(){
        super.onResume();
        if(view!=null) view.evaluateJavascript("window.refresh && refresh()",null);
    }
    @Override protected void onDestroy(){
        if(view!=null) view.destroy();
        super.onDestroy();
    }
}

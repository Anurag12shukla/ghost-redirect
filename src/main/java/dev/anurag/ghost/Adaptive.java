package dev.anurag.ghost;

import android.app.*;
import android.content.*;
import android.os.*;
import java.lang.ref.WeakReference;
import java.lang.reflect.*;
import java.util.*;
import de.robv.android.xposed.*;

/** Match Chrome's own cancel action with a fresh item, in either arrival order. */
final class Adaptive {
    private static final String PREFIX="org.chromium.chrome.browser.download.";
    private static final String GHOST="com.xychr.ghostdownloader";
    private final Handler main=new Handler(Looper.getMainLooper());
    private WeakReference<Activity> foreground=new WeakReference<>(null);
    private final Map<String,Entry> pending=new HashMap<>();
    private final Set<String> launched=new LinkedHashSet<>();
    private boolean installed;
    private static final class Entry {
        String url;
        PendingIntent cancel;
    }

    boolean attach(Activity activity){
        foreground=new WeakReference<>(activity);
        if(installed)return true;
        XC_MethodHook.Unhook first=null;
        try {
            Method factory=DownloadContract.discover(activity.getClassLoader());
            Field spec=DownloadContract.urlField(factory.getParameterTypes()[18]);
            first=XposedBridge.hookMethod(factory,new XC_MethodHook(){
                protected void afterHookedMethod(MethodHookParam p) throws Throwable {
                    if(p.hasThrowable() || p.getResult()==null ||
                        !DownloadContract.NS.equals(p.args[1]))return;
                    String id=(String)p.args[2];
                    if(id==null || id.isEmpty())return;
                    if(!DownloadContract.eligible(p.args,System.currentTimeMillis())){
                        main.post(()->pending.remove(id));
                        return;
                    }
                    String link=(String)spec.get(p.args[18]);
                    if(DownloadContract.valid(link))main.post(()->join(id,link,null));
                    else main.post(()->pending.remove(id));
                }
            });
            XposedHelpers.findAndHookMethod(PendingIntent.class,"getService",Context.class,
                int.class,Intent.class,int.class,new XC_MethodHook(){
                    protected void afterHookedMethod(MethodHookParam p){
                        Intent i=(Intent)p.args[2];
                        if(i==null || !(PREFIX+"DOWNLOAD_CANCEL").equals(i.getAction())
                           || i.getComponent()==null || !"com.android.chrome".equals(i.getComponent().getPackageName())
                           || !DownloadContract.NS.equals(i.getStringExtra(PREFIX+"DownloadContentId_Namespace"))
                           || i.getBooleanExtra(PREFIX+"IS_OFF_THE_RECORD",true))return;
                        PendingIntent action=(PendingIntent)p.getResult();
                        String id=i.getStringExtra(PREFIX+"DownloadContentId_Id");
                        if(id!=null && !id.isEmpty() && action!=null &&
                           "com.android.chrome".equals(action.getCreatorPackage()))
                            main.post(()->join(id,null,action));
                    }
                });
            installed=true;
        } catch(Throwable error){
            if(first!=null)first.unhook();
            XposedBridge.log("GhostRedirect: adaptive unavailable "+error.getClass().getSimpleName());
        }
        return installed;
    }

    private void join(String id,String url,PendingIntent action){
        if(launched.contains(id))return;
        Entry e=pending.get(id);
        if(e==null){
            if(pending.size()>=64)return;
            Entry fresh=new Entry();
            pending.put(id,fresh);
            e=fresh;
            main.postDelayed(()->{
                if(pending.remove(id,fresh) && fresh.url!=null)
                    XposedBridge.log("GhostRedirect: no matching cancel action");
            },5000);
        }
        if(url!=null)e.url=url;
        if(action!=null){
            // Never send a token reused for a different item.
            pending.entrySet().removeIf(pair->!id.equals(pair.getKey()) && action.equals(pair.getValue().cancel));
            e.cancel=action;
        }
        if(e.url==null || e.cancel==null)return;
        pending.remove(id);
        Activity a=foreground.get();
        if(a==null || a.isFinishing() || a.isDestroyed() || !a.hasWindowFocus())return;
        launched.add(id);
        if(launched.size()>256)launched.remove(launched.iterator().next());
        try {
            a.startActivity(new Intent(Intent.ACTION_SEND).setClassName(GHOST,GHOST+".DraftActivity")
                    .setType("text/plain").putExtra(Intent.EXTRA_TEXT,e.url));
        } catch(RuntimeException failure){
            XposedBridge.log("GhostRedirect: Ghost launch failed");
            return;
        }
        try {e.cancel.send(); XposedBridge.log("GhostRedirect: adaptive cancellation requested");}
        catch(Exception failure){XposedBridge.log("GhostRedirect: check Chrome for duplicate");}
    }
}

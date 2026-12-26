package dev.anurag.ghost;

import android.app.Activity;
import android.content.Intent;
import android.os.Looper;
import java.net.URI;
import java.util.*;
import java.lang.ref.WeakReference;
import de.robv.android.xposed.*;
import static de.robv.android.xposed.XposedHelpers.*;

final class Auto {
    private static final String BASE="org.chromium.components.offline_items_collection.";
    private static final String GHOST="com.xychr.ghostdownloader";
    private WeakReference<Activity> foreground=new WeakReference<>(null);
    private boolean reported;
    private final LinkedHashSet<String> seen=new LinkedHashSet<>();
    boolean installed;
    void attach(Activity a){
        foreground=new WeakReference<>(a);
        bind(a.getClassLoader());
    }
    synchronized void bind(ClassLoader loader) {
        if(installed)return;
        try {
            Class<?> bridge=findClass(BASE+"OfflineContentAggregatorBridge",loader);
            Class<?> id=findClass("se6",loader);
            Class<?> itemType=findClass(BASE+"OfflineItem",loader);
            for(String field:new String[]{"U","g0","s0","o0","Y","z0","y0","r0","m0"})
                itemType.getField(field);
            id.getField("a");
            id.getField("b");
            final java.lang.reflect.Method cancel=bridge.getMethod("b",id);
            cancel.setAccessible(true);
            XC_MethodHook callback=new XC_MethodHook(){
                protected void afterHookedMethod(MethodHookParam p){
                    if(p.hasThrowable() || Looper.myLooper()!=Looper.getMainLooper())return;
                    Object arg=p.args[0];
                    if(arg instanceof List){
                        for(Object item: new ArrayList<>((List<?>)arg)) route(p.thisObject,item,cancel);
                    }else route(p.thisObject,arg,cancel);
                }
            };
            for(String name:new String[]{"onItemsAdded","onItemUpdated"}){
                if(!XposedBridge.hookAllMethods(bridge,name,callback).isEmpty()) installed=true;
            }
            XposedBridge.log(installed?"GhostRedirect: auto callbacks installed":"GhostRedirect: auto methods unavailable");
        }catch(Throwable e){XposedBridge.log("GhostRedirect: auto unavailable "+e.getClass().getSimpleName());}
    }
    private void route(Object bridge,Object item,java.lang.reflect.Method cancel){
        try {
            Activity a=foreground.get();
            if(a==null || a.isFinishing() || a.isDestroyed() || !a.getWindow().getDecorView().isShown())return;
            Object id=getObjectField(item,"U");
            if(id==null || !"LEGACY_DOWNLOAD".equals(getObjectField(id,"a")))return;
            String key=(String)getObjectField(id,"b");
            if(key==null || key.isEmpty() || seen.contains(key))return;
            long age=System.currentTimeMillis()-getLongField(item,"g0");
            if(age<0 || age>30000 || getIntField(item,"s0")!=0)return;
            if(
                getBooleanField(item,"o0") || getBooleanField(item,"Y") ||
                getBooleanField(item,"z0") || getIntField(item,"y0")!=0 ||
                !getBooleanField(item,"r0")) {
                if(!reported){
                    reported=true;
                    XposedBridge.log("GhostRedirect: filtered by privacy, safety or gesture checks");
                }
                return;
            }
            Object url=getObjectField(item,"m0");
            if(url==null)return;
            String link=(String)getObjectField(url,"a");
            URI u=URI.create(link);
            if(!"https".equalsIgnoreCase(u.getScheme()) || u.getHost()==null || u.getRawUserInfo()!=null)return;
            seen.add(key);
            if(seen.size()>256)seen.remove(seen.iterator().next());
            XposedBridge.log("GhostRedirect: launching Ghost draft");
            a.startActivity(new Intent(Intent.ACTION_SEND).setClassName(GHOST,GHOST+".DraftActivity")
                .setType("text/plain").putExtra(Intent.EXTRA_TEXT,link));
            // Leave the observer loop before calling back into native download code.
            new android.os.Handler(Looper.getMainLooper()).post(()->{
                try {cancel.invoke(bridge,id); XposedBridge.log("GhostRedirect: cancellation requested");}
                catch(Throwable e){XposedBridge.log("GhostRedirect: check Chrome for a duplicate");}
            });
        }catch(Throwable e){XposedBridge.log("GhostRedirect: auto skipped "+e.getClass().getSimpleName());}
    }
}

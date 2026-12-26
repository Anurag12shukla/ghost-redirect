package dev.anurag.ghost;

import android.app.Activity;
import android.widget.Toast;
import de.robv.android.xposed.*;
import de.robv.android.xposed.callbacks.XC_LoadPackage;

public final class Redirect implements IXposedHookLoadPackage {
    private boolean shown;
    @Override public void handleLoadPackage(XC_LoadPackage.LoadPackageParam p) {
        if (!"com.android.chrome".equals(p.packageName) || !p.packageName.equals(p.processName)) return;
        Auto auto=new Auto();
        Adaptive adaptive=new Adaptive();
        XposedHelpers.findAndHookMethod(Activity.class,"onPostResume",new XC_MethodHook(){
            protected void afterHookedMethod(MethodHookParam hook) throws Throwable {
                Activity a=(Activity)hook.thisObject;
                android.content.pm.PackageInfo info=a.getPackageManager().getPackageInfo(p.packageName,0);
                boolean match=info.getLongVersionCode()==815411204L && "159.0.8154.112".equals(info.versionName);
                if(match) auto.attach(a);
                boolean fallback = !auto.installed && adaptive.attach(a);
                if(!shown){
                    shown=true;
                    String state="Ghost Redirect 0.6 · "+(auto.installed?"159 bound":fallback?"Adaptive bound":"Manual only");
                    XposedBridge.log(state);
                    Toast.makeText(a,state,Toast.LENGTH_LONG).show();
                }
            }
        });
    }
}

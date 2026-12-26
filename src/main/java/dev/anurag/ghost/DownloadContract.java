package dev.anurag.ghost;

import java.lang.reflect.*;
import java.net.URI;
import java.util.ArrayList;

/** JNI argument layout. Only accept a complete, known layout. */
final class DownloadContract {
    static final String NS="LEGACY_DOWNLOAD";
    static final String BASE="org.chromium.components.offline_items_collection.";
    static final String SHAPE="ASSSSIZZZZJZJJJZSSGGZSGZIIIZZJJJIJIZZZD";

    static String shape(Class<?>[] types) {
        StringBuilder out=new StringBuilder();
        for(Class<?> t:types){
            out.append(t==ArrayList.class?'A':t==String.class?'S':t==int.class?'I':
                    t==long.class?'J':t==boolean.class?'Z':t==double.class?'D':
                    t.getName().equals("org.chromium.url.GURL")?'G':'?');
        }
        return out.toString();
    }

    static Method discover(ClassLoader loader) throws ReflectiveOperationException {
        Class<?> owner=loader.loadClass(BASE+"bridges.OfflineItemBridge");
        Method match=null;
        for(Method method:owner.getDeclaredMethods()){
            if(!Modifier.isStatic(method.getModifiers()) ||
               !method.getReturnType().getName().equals(BASE+"OfflineItem") ||
               !SHAPE.equals(shape(method.getParameterTypes()))) continue;
            if(match!=null) throw new NoSuchMethodException("ambiguous layout");
            match=method;
        }
        if(match==null) throw new NoSuchMethodException("unsupported layout");
        return match;
    }

    static Field urlField(Class<?> type) throws NoSuchFieldException {
        Field match=null;
        for(Field f:type.getDeclaredFields()){
            if(Modifier.isStatic(f.getModifiers()) || f.getType()!=String.class)continue;
            if(match!=null)throw new NoSuchFieldException("ambiguous URL");
            match=f;
        }
        if(match==null)throw new NoSuchFieldException("missing URL");
        match.setAccessible(true);
        return match;
    }

    static boolean eligible(Object[] args,long now){
        if(args.length!=SHAPE.length() || !NS.equals(args[1]) ||
                !(args[2] instanceof String) || ((String)args[2]).isEmpty())return false;
        long age=now-(Long)args[12];
        return age>=0 && age<=30000 && !(Boolean)args[6] && !(Boolean)args[11]
                && !(Boolean)args[20] && (Boolean)args[23] && (Integer)args[24]==0
                && (Integer)args[34]==0 && !(Boolean)args[35] && args[18]!=null;
    }

    static boolean valid(String link){
        if(link==null)return false;
        try {
            URI u=URI.create(link);
            return "https".equalsIgnoreCase(u.getScheme()) && u.getHost()!=null && u.getRawUserInfo()==null;
        } catch(IllegalArgumentException e){return false;}
    }
}

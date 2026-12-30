package com.ratagym.app;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;
import org.json.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.text.Normalizer;
import java.util.*;

final class Engine {
    static { System.loadLibrary("engine"); }
    private static native byte[] apply(byte[] request);
    private final SharedPreferences storage;
    final Map<String, JSONObject> catalog = new LinkedHashMap<>();
    final Map<String, String> keywords = new HashMap<>();
    final JSONArray routines, history;
    JSONObject active, currentPlan;
    int index;
    static final String STAIRS="rg-stairs";
    static final String[] MACHINES={"wger-1618","wger-1615",STAIRS};
    static boolean cardio(String id) {
        for(String machine:MACHINES)if(machine.equals(id))return true;
        return false;
    }
    static int minutes(JSONObject workout,String id) {
        int sum=0;
        JSONArray activities=workout.optJSONArray("cardio");
        if(activities!=null)for(int i=0;i<activities.length();i++){
            JSONObject item=activities.optJSONObject(i);
            if(id==null||id.equals(item.optString("id")))sum+=item.optInt("minutes");
        }
        return sum;
    }
    static boolean hasRecords(JSONObject workout){
        return workout.optJSONArray("sets").length()>0 || minutes(workout,null)>0;
    }
    boolean saveMinutes(int historyIndex,String id,int minutes){
        return run("cardio",id,minutes,0,historyIndex,0,0);
    }
    JSONObject profile;
    static final int UNKNOWN_REST = 601;

    void saveProfile(int weight, int height, String build) {
        profile=obj("body100",weight,"cm",height,"build",build);
        storage.edit().putString("profile",profile.toString()).apply();
    }

    // Keep legacy records usable without inventing old weights or timer settings.
    static void upgrade(JSONObject workout) {
        if(!workout.has("cardio"))put(workout,"cardio",new JSONArray());
        if(!workout.has("body100")) put(workout,"body100",0);
        JSONArray sets=workout.optJSONArray("sets");
        for(int i=0;i<sets.length();i++){
            JSONObject entry=sets.optJSONObject(i);
            if(!entry.has("pause")) put(entry,"pause",UNKNOWN_REST);
        }
    }

    static long now() { return System.currentTimeMillis()/1000; }
    static JSONObject obj(Object... args) {
        JSONObject o = new JSONObject();
        for (int i=0;i<args.length;i+=2) put(o,(String)args[i],args[i+1]);
        return o;
    }
    static void put(JSONObject o, String key, Object v) {
        try { o.put(key,v); } catch(JSONException ex) { throw new IllegalArgumentException(ex); }
    }
    static JSONObject copy(JSONObject o) {
        try { return new JSONObject(o.toString()); } catch(JSONException ex) { throw new IllegalArgumentException(ex); }
    }
    static JSONObject plan(String title, String... ids) {
        return obj("title",title,"ids",new JSONArray(Arrays.asList(ids)),"goals",obj());
    }
    static JSONObject goal(JSONObject plan, String id) {
        JSONObject goals = plan.optJSONObject("goals");
        if(cardio(id)){
            if(!goals.has(id)||!goals.optJSONObject(id).has("minutes"))put(goals,id,obj("minutes",10));
        }else if (!goals.has(id)) put(goals,id,obj("sets",3,"reps",10,"rest",90));
        return goals.optJSONObject(id);
    }
    static String fold(String s) {
        return Normalizer.normalize(s,Normalizer.Form.NFD).replaceAll("\\p{M}","").toLowerCase(Locale.ROOT);
    }
    static String read(Context c, String path) throws IOException {
        try (InputStream in=c.getAssets().open(path); ByteArrayOutputStream out=new ByteArrayOutputStream()) {
            byte[] bytes=new byte[8192];
            int n;
            while ((n=in.read(bytes))!=-1) out.write(bytes,0,n);
            return out.toString("UTF-8");
        }
    }
    Engine(Context c) throws IOException, JSONException {
        storage=c.getSharedPreferences("gym-v1",Context.MODE_PRIVATE);
        JSONArray list=new JSONArray(read(c,"exercises.json"));
        list.put(obj("id",STAIRS,"name","Escalera eléctrica","alias","Escaladora StairMaster Stair climber",
                     "equipment","Máquina","steps",new JSONArray(),"credits",obj("name",obj(),"steps",obj())));
        for(int i=0;i<list.length();i++) {
            JSONObject x=list.getJSONObject(i);
            String id=x.getString("id");
            if(cardio(id))put(x,"region","Cardio");
            catalog.put(id,x);
            keywords.put(id,fold(x.optString("name")+" "+x.optString("alias")+" "+x.optString("muscles")+" "+x.optString("equipment")+" "+x.optString("region")));
        }
        profile=new JSONObject(storage.getString("profile","{}"));
        history=new JSONArray(storage.getString("history","[]"));
        for(int i=0;i<history.length();i++)upgrade(history.getJSONObject(i));
        routines=new JSONArray(storage.getString("routines","[]"));
        if (!storage.contains("routines")) {
            routines.put(plan("Empuje","wger-73","everkinetic-42","wger-348","everkinetic-960"));
            routines.put(plan("Tirón","wger-475","wger-81","wger-1117","wger-91"));
            routines.put(plan("Piernas","everkinetic-485","wger-371","wger-364","everkinetic-1034"));
            savePlans();
        }
        if (storage.contains("session")) {
            JSONObject saved=new JSONObject(storage.getString("session","{}"));
            active=saved.getJSONObject("workout");
            upgrade(active);
            currentPlan=saved.getJSONObject("routine");
            index=saved.getInt("index");
        }
    }
    void savePlans() { storage.edit().putString("routines",routines.toString()).apply(); }
    void persist() {
        storage.edit().putString("session",obj("workout",active,"routine",currentPlan,"index",index).toString()).apply();
    }
    void discard() {
        active=null; currentPlan=null; index=0;
        storage.edit().remove("session").apply();
    }
    String selected() { return active.optJSONArray("plan").optString(index); }
    boolean start(JSONObject routine) {
        if(active!=null) return false;
        currentPlan=copy(routine);
        index=0;
        active=obj("title",routine.optString("title"),"plan",routine.optJSONArray("ids"),"started",0,"ended",0,
                   "body100",profile.optInt("body100"),"seconds",90,"rest",0,"volume",0,"reps",0,"sets",new JSONArray(),"cardio",new JSONArray());
        if(command("start","",0,0)) return true;
        active=null; currentPlan=null;
        return false;
    }
    boolean command(String action, String id, int a, int b) {
        return run(action,id,a,b,-1,0,0);
    }
    boolean correct(int historyIndex,int slot,String id,int mass,int reps,int pause) {
        return run("correct",id,mass,reps,historyIndex,slot,pause);
    }
    private boolean run(String action,String id,int a,int b,int historyIndex,int slot,int pause) {
        try {
            JSONObject state=copy(historyIndex<0?active:history.getJSONObject(historyIndex));
            if(action.equals("log")) put(state,"seconds",goal(currentPlan,id).optInt("rest"));
            JSONObject q=obj("action",action,"state",state,"id",id,"a",a,"b",b,"now",now(),"slot",slot,"pause",pause);
            byte[] out=apply(q.toString().getBytes(StandardCharsets.UTF_8));
            if(out==null) return false;
            JSONObject updated=new JSONObject(new String(out,StandardCharsets.UTF_8));
            if(historyIndex>=0) {
                history.put(historyIndex,updated);
                storage.edit().putString("history",history.toString()).apply();
            } else if(action.equals("finish")) {
                history.put(updated);
                storage.edit().putString("history",history.toString()).remove("session").apply();
                active=null; currentPlan=null; index=0;
            } else {
                active=updated;
                if(action.equals("add")) {
                    currentPlan.optJSONArray("ids").put(id);
                    index=active.optJSONArray("plan").length()-1;
                }
                persist();
            }
            return true;
        } catch(JSONException ex) { Log.e("RataGym","Invalid workout",ex); return false; }
    }
    JSONObject last(String id, boolean includeCurrent) {
        for(int i=history.length()-(includeCurrent?0:1);i>=0;i--) {
            JSONObject w=i==history.length()?active:history.optJSONObject(i);
            if (w==null) continue;
            JSONArray entries=w.optJSONArray("sets");
            for(int j=entries.length()-1;j>=0;j--) if(id.equals(entries.optJSONObject(j).optString("id"))) return entries.optJSONObject(j);
        }
        return null;
    }
}

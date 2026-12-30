package com.ratagym.app;

import java.util.*;

// One exercise in one session. All weights are in hundredths of a kilogram.
final class Performance {
    static int adjustMass(int current,int delta) {
        return Math.max(0,Math.min(200000,current+delta));
    }

    long peak,volume;
    int reps,sets;
    final Map<Integer,Integer> weightAtReps=new TreeMap<>();
    final Map<Integer,Integer> repsAtWeight=new TreeMap<>();

    void record(int weight,int repetitions){
        peak=Math.max(peak,weight);
        volume+=(long)weight*repetitions;
        reps+=repetitions;
        sets++;
        weightAtReps.merge(repetitions,weight,Math::max);
        repsAtWeight.merge(weight,repetitions,Math::max);
    }
    // Pick the largest shared repetition count, or heaviest shared load.
    // This avoids cherry-picking the biggest positive change.
    static Integer shared(Map<Integer,Integer> a,Map<Integer,Integer> b){
        Integer match=null;
        for(Integer key:a.keySet())if(b.containsKey(key)&&(match==null||key>match))match=key;
        return match;
    }
    double relative(int body100){
        return body100>0&&peak>0?(double)peak/body100:0;
    }
}

package com.ratagym.app;

import java.util.*;

// The routine keeps its training order. Sections only reference positions in it.
final class RoutineExercises {
    // Bits 0..6 represent Monday..Sunday. Older routines have no assigned days.
    static final String[] DAYS={"Lunes","Martes","Miércoles","Jueves","Viernes","Sábado","Domingo"};
    static final String[] SHORT={"L","M","X","J","V","S","D"};
    static int weekday(int calendarDay){return (calendarDay+5)%7;}
    static boolean scheduled(int mask,int day){return (mask & (1<<day))!=0;}
    static String days(int mask){
        if(mask==0)return "Sin día fijo";
        if(mask==127)return "Todos los días";
        List<String> labels=new ArrayList<>();
        for(int i=0;i<DAYS.length;i++)if(scheduled(mask,i)){
            labels.add(Integer.bitCount(mask)<=2?DAYS[i]:DAYS[i].substring(0,3));
        }
        return String.join(" · ",labels);
    }
    static int featured(int[] masks,int day,int sessions){
        int count=0;
        for(int i=0;i<masks.length;i++){
            if(scheduled(masks[i],day))return i;
            if(masks[i]==0)count++;
        }
        if(count>0){
            int pick=sessions%count;
            for(int i=0;i<masks.length;i++)if(masks[i]==0 && pick--==0)return i;
        }
        return -1;
    }

    private static String first(String text) {
        int comma=text.indexOf(',');
        return (comma<0 ? text : text.substring(0,comma)).trim();
    }
    static String zone(String regions,String muscles) {
        String region=first(regions);
        if(!region.isEmpty())return region;
        String muscle=first(muscles);
        return muscle.isEmpty()?"Otros":muscle;
    }
    static Map<String,List<Integer>> sections(List<String> zones) {
        Map<String,List<Integer>> result=new LinkedHashMap<>();
        for(int i=0;i<zones.size();i++) {
            result.computeIfAbsent(zones.get(i),key->new ArrayList<>()).add(i);
        }
        return result;
    }

    // Existing entries belong to the editor. Only newly checked entries can be toggled here.
    static final class Selection {
        static final int LIMIT=100;
        private final Set<String> existing;
        private final LinkedHashSet<String> pending=new LinkedHashSet<>();
        Selection(Collection<String> current){existing=new HashSet<>(current);}
        boolean inRoutine(String id){return existing.contains(id);}
        boolean checked(String id){return pending.contains(id);}
        int count(){return pending.size();}
        List<String> additions(){return new ArrayList<>(pending);}
        boolean toggle(String id){
            if(inRoutine(id))return false;
            if(pending.remove(id))return true;
            if(existing.size()+pending.size()>=LIMIT)return false;
            return pending.add(id);
        }
    }
}

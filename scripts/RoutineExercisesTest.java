package com.ratagym.app;

import java.util.*;
import static com.ratagym.app.RoutineExercises.*;

public class RoutineExercisesTest {
    public static void main(String[] args) {
        assert weekday(Calendar.MONDAY)==0 && weekday(Calendar.WEDNESDAY)==2 && weekday(Calendar.SUNDAY)==6;
        int wed=1<<2, fri=1<<4;
        assert days(wed).equals("Miércoles");
        assert days(wed|fri).equals("Miércoles · Viernes");
        assert days(0).equals("Sin día fijo") && days(127).equals("Todos los días");
        assert scheduled(wed|fri,2) && scheduled(wed|fri,4) && !scheduled(wed|fri,0);
        assert featured(new int[]{},2,0)==-1;
        assert featured(new int[]{0,0,0},2,4)==1;
        assert featured(new int[]{0,wed,0},2,1)==1;
        assert featured(new int[]{0,wed,0},1,1)==2;
        assert featured(new int[]{wed,fri},0,1)==-1;
        assert featured(new int[]{wed,wed|fri},4,0)==1;
        assert zone("Espalda, Hombros","Trapecios").equals("Espalda");
        assert zone("","Pecho").equals("Pecho");
        assert zone("","").equals("Otros");
        List<String> training=Arrays.asList("Hombros","Espalda","Hombros","Piernas");
        Map<String,List<Integer>> groups=sections(training);
        assert new ArrayList<>(groups.keySet()).equals(Arrays.asList("Hombros","Espalda","Piernas"));
        assert groups.get("Hombros").equals(Arrays.asList(0,2));
        assert groups.get("Espalda").equals(Collections.singletonList(1));
        assert training.get(2).equals("Hombros");
        Selection pick=new Selection(Collections.singletonList("press"));
        assert !pick.toggle("press");
        assert pick.toggle("remo") && pick.toggle("curl") && pick.toggle("sentadilla");
        assert pick.checked("remo") && pick.count()==3;
        assert pick.toggle("curl") && !pick.checked("curl");
        assert pick.toggle("curl");
        assert pick.additions().equals(Arrays.asList("remo","sentadilla","curl"));
        for(int i=4;i<100;i++)assert pick.toggle("other-"+i);
        assert !pick.toggle("extra") && pick.count()==99;
        assert pick.toggle("remo") && pick.toggle("extra") && pick.count()==99;
        System.out.println("Routine checks passed");
    }
}

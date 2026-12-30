package com.ratagym.app;

import java.util.*;
import static com.ratagym.app.RoutineExercises.*;

public class RoutineExercisesTest {
    public static void main(String[] args) {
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

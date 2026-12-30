package com.ratagym.app;

public class PerformanceTest {
    public static void main(String[] args) {
        int weight=0;
        for(int step:new int[]{1000,500,250,250,-500})weight=Performance.adjustMass(weight,step);
        assert weight==1500;
        assert Performance.adjustMass(125,-250)==0;
        assert Performance.adjustMass(199999,1000)==200000;
        assert Performance.adjustMass(1234,250)==1484;
        Performance old=new Performance(), current=new Performance();
        old.record(5000,10);
        old.record(5500,6);
        current.record(5250,10);
        current.record(5500,8);
        current.record(5250,6);
        int reps=Performance.shared(old.weightAtReps,current.weightAtReps);
        assert reps==10;
        assert current.weightAtReps.get(reps)-old.weightAtReps.get(reps)==250;
        int load=Performance.shared(old.repsAtWeight,current.repsAtWeight);
        assert load==5500;
        assert current.repsAtWeight.get(load)-old.repsAtWeight.get(load)==2;
        assert current.peak==5500 && current.sets==3 && current.volume==128000;
        assert current.relative(8000)==0.6875 && current.relative(0)==0;
        Performance bodyweight=new Performance();
        bodyweight.record(0,12);
        assert bodyweight.relative(8000)==0;
        assert Performance.shared(old.weightAtReps,bodyweight.weightAtReps)==null;
        assert Performance.shared(old.repsAtWeight,bodyweight.repsAtWeight)==null;
        System.out.println("Performance checks passed");
    }
}

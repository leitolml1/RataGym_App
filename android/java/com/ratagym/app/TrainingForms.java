package com.ratagym.app;

import android.app.AlertDialog;
import android.text.*;
import android.view.View;
import android.widget.*;
import org.json.*;
import java.math.BigDecimal;
import static com.ratagym.app.Engine.*;

abstract class TrainingForms extends GymUI {
    static final int NUMBER=InputType.TYPE_CLASS_NUMBER;
    EditText field(LinearLayout l,String key,String value,int type){
        LinearLayout col=flex(l);label(col,key);space(col,6);
        return add(col,input("",value,type),F,W);
    }
    int number(EditText e) {
        try{return Integer.parseInt(e.getText().toString());}catch(Exception err){return -1;}
    }
    ScrollView wrap(View child) {
        ScrollView sc=new ScrollView(this);sc.addView(child);return sc;
    }

    EditText massField(LinearLayout row,String label,String value) {
        EditText field=field(row,label,value,NUMBER|InputType.TYPE_NUMBER_FLAG_DECIMAL);
        field.setKeyListener(android.text.method.DigitsKeyListener.getInstance("0123456789.,"));
        field.setRawInputType(NUMBER|InputType.TYPE_NUMBER_FLAG_DECIMAL);
        return field;
    }
    int parseMass(EditText field, boolean profile) {
        String value=field.getText().toString().trim().replace(',','.');
        if(profile && value.isEmpty())return 0;
        try {
            int mass=new BigDecimal(value).movePointRight(2).intValueExact();
            if(mass>=(profile?1:0) && mass<=(profile?100000:200000))return mass;
        }catch(NumberFormatException | ArithmeticException ignored){}
        field.setError(profile?"Ingresá un peso positivo en kg o dejá el campo vacío":"De 0 a 2000 kg, hasta 2 decimales");
        return -1;
    }
    void weightButtons(LinearLayout parent,EditText input) {
        for(int sign:new int[]{1,-1}){
            space(parent,7);
            LinearLayout buttons=row(parent);
            for(int step:new int[]{250,500,1000}){
                if(buttons.getChildCount()>0)space(buttons,7);
                String amount=kg(step)+" kg";
                TextView button=btn((sign==1?"+":"−")+amount,false,()->{
                    int current=input.length()==0?0:parseMass(input,false);
                    if(current<0)return;
                    int result=Performance.adjustMass(current,sign*step);
                    input.setError(null);
                    input.setText(kg(result));input.setSelection(input.length());
                });
                button.setContentDescription((sign>0?"Sumar ":"Restar ")+amount);
                button.setTextColor(sign>0?TEXT:DIM);
                button.setBackground(bg(sign>0?0xff343434:0xff202020,12));
                pad(button,2,4);button.setMinHeight(dp(46));
                button.setAutoSizeTextTypeUniformWithConfiguration(11,15,1,android.util.TypedValue.COMPLEX_UNIT_SP);
                single(button);add(buttons,button,0,46,1);
            }
        }
    }
    int parseMinutes(EditText field) {
        int value=number(field);
        if(value<1||value>1440){field.setError("De 1 a 1440 minutos");return -1;}
        return value;
    }
    EditText minuteField(LinearLayout parent,String label,int value){
        EditText input=field(row(parent),label,""+value,NUMBER);
        space(parent,8);
        LinearLayout buttons=row(parent);
        for(int step:new int[]{-5,-1,1,5}){
            if(buttons.getChildCount()>0)space(buttons,6);
            TextView b=btn((step>0?"+":"−")+Math.abs(step),false,()->{
                int v=Math.min(1440,Math.max(1,Math.max(0,number(input))+step));
                input.setError(null);input.setText(""+v);input.setSelection(input.length());
            });
            b.setContentDescription((step>0?"Sumar ":"Restar ")+Math.abs(step)+" min");
            add(buttons,b,0,48,1);
        }
        return input;
    }
    void durationDialog(String id,JSONObject plan,int historyIndex,Runnable saved){
        boolean editing=plan==null;
        int value=editing?minutes(gym.history.optJSONObject(historyIndex),id):goal(plan,id).optInt("minutes");
        LinearLayout content=box(false);pad(content,20,16);
        EditText field=minuteField(content,editing?"Minutos realizados":"Objetivo en minutos",value);
        AlertDialog d=new AlertDialog.Builder(this).setTitle(name(id)).setView(wrap(content))
            .setNegativeButton("Cancelar",null).setPositiveButton("Guardar",null).create();
        d.show();
        d.getButton(-1).setOnClickListener(v->{
            int amount=parseMinutes(field);
            if(amount<0)return;
            if(editing){
                if(!gym.saveMinutes(historyIndex,id,amount)){toast("No se pudieron guardar los minutos");return;}
            }else{
                put(goal(plan,id),"minutes",amount);
                if(plan==gym.currentPlan)gym.persist();
            }
            d.dismiss();saved.run();
        });
    }
    int parseRest(EditText minutes,EditText seconds,boolean optional) {
        boolean emptyMin=minutes.length()==0,emptySec=seconds.length()==0;
        if(optional && emptyMin && emptySec)return UNKNOWN_REST;
        int m=emptyMin?0:number(minutes),s=emptySec?0:number(seconds);
        if(s<0 || s>59){seconds.setError("0 a 59");return -1;}
        if(m<0 || m>10 || m*60+s>600){minutes.setError("Máximo 10 min");return -1;}
        return m*60+s;
    }
    void profile(Runnable prev) {
        page(prev);header("Mi perfil");space(body,15);
        JSONObject p=gym.profile;
        LinearLayout panel=card(body);title(panel,"Datos personales",19);space(panel,8);
        note(panel,"Son opcionales y se guardan en este teléfono.");
        space(panel,16);LinearLayout values=row(panel);
        EditText weight=massField(values,"Peso (kg)",p.optInt("body100")==0?"":kg(p.optInt("body100")));
        space(values,10);
        EditText height=field(values,"Altura (cm)",p.optInt("cm")==0?"":p.optString("cm"),NUMBER);
        space(panel,16);label(panel,"Contextura");space(panel,6);
        EditText build=add(panel,input("Describila con tus palabras",p.optString("build"),InputType.TYPE_CLASS_TEXT),F,W);
        build.setFilters(new InputFilter[]{new InputFilter.LengthFilter(60)});
        space(body,22);title(body,"Cómo se usa tu peso",19);space(body,8);
        note(body,"Al empezar cada sesión se guarda tu peso de ese día. Si levantás 60 kg y pesás 80 kg, la carga equivale a 0,75 veces tu peso corporal.");
        space(body,10);
        note(body,"La altura y la contextura quedan como referencia. Los indicadores se calculan con las series que registrás. Los cambios de perfil se aplican a nuevos entrenamientos.");
        add(footer(),btn("Guardar perfil",true,()->{
            int mass=parseMass(weight,true);
            if(mass<0)return;
            int cm=height.length()==0?0:number(height);
            if(height.length()>0 && (cm<1 || cm>300)){height.setError("Ingresá centímetros o dejá el campo vacío");return;}
            gym.saveProfile(mass,cm,build.getText().toString().trim());
            toast("Perfil guardado");prev.run();
        }),F,W);
    }
    static String planned(JSONObject entry) {
        int pause=entry.optInt("pause",UNKNOWN_REST);
        return pause==UNKNOWN_REST?"Sin dato de descanso":pause==0?"Sin descanso":"Descanso "+time(pause);
    }
    void editEntry(int historyIndex,int slot,Runnable saved) {
        JSONObject w=historyIndex<0?gym.active:gym.history.optJSONObject(historyIndex);
        JSONObject e=w.optJSONArray("sets").optJSONObject(slot);
        String id=e.optString("id");
        LinearLayout content=box(false);pad(content,20,14);
        title(content,name(id),17);space(content,15);
        LinearLayout values=row(content);
        EditText weight=massField(values,"Peso (kg)",kg(e.optInt("kg100")));space(values,10);
        EditText reps=field(values,"Reps.",""+e.optInt("reps"),NUMBER);
        weightButtons(content,weight);
        space(content,18);title(content,"Descanso programado",16);space(content,10);
        int pause=e.optInt("pause",UNKNOWN_REST);
        boolean unknown=pause==UNKNOWN_REST;
        LinearLayout times=row(content);
        EditText min=field(times,"Minutos",unknown?"":""+pause/60,NUMBER);space(times,10);
        EditText sec=field(times,"Segundos",unknown?"":""+pause%60,NUMBER);
        space(content,9);
        note(content,unknown?"Sin dato previo. Dejá ambos campos vacíos para conservarlo así.":"De 0 a 10 minutos. Solo cambia esta serie.");
        AlertDialog d=new AlertDialog.Builder(this).setTitle("Editar serie").setView(wrap(content))
            .setNegativeButton("Cancelar",null).setPositiveButton("Guardar",null).create();
        d.show();
        d.getButton(-1).setOnClickListener(view->{
            int mass=parseMass(weight,false),r=number(reps),rest=parseRest(min,sec,unknown);
            if(mass<0 || rest<0)return;
            if(r<1 || r>9999){reps.setError("1 a 9999");return;}
            if(!gym.correct(historyIndex,slot,id,mass,r,rest)){toast("No se pudo actualizar la serie");return;}
            d.dismiss();saved.run();toast("Serie actualizada");
        });
    }
}

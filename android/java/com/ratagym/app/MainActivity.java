package com.ratagym.app;

import android.app.*;
import android.content.*;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.os.*;
import android.text.*;
import android.view.*;
import android.widget.*;
import org.json.*;

import java.util.*;
import static com.ratagym.app.Engine.*;

public final class MainActivity extends TrainingForms {
    TextView elapsed, countdown, restLabel;
    LinearLayout restBar;
    long lastDeadline;
    int draftIndex;
    JSONObject draft;
    String query="", region="Todos";
    int listOffset;
    static final String[] ZONES={"Todos","Pecho","Espalda","Piernas","Brazos","Hombros","Tronco"};

    final Handler handler=new Handler(Looper.getMainLooper());
    final Runnable tick=new Runnable(){
        public void run(){
            if(gym!=null && gym.active!=null) {
                long now=now(), deadline=gym.active.optLong("rest");
                if(elapsed!=null) elapsed.setText(time(Math.max(0,now-gym.active.optLong("started"))));
                if(countdown!=null) {
                    restBar.setVisibility(deadline>now?View.VISIBLE:View.GONE);
                    if(deadline>now)countdown.setText(time(deadline-now));
                }
                if(deadline>0 && lastDeadline==deadline && deadline<=now) {
                    root.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
                    toast("Descanso terminado");
                }
                lastDeadline=deadline>now?deadline:0;
            }
            handler.postDelayed(this,500);
        }
    };
    @Override protected void onCreate(Bundle saved) {
        super.onCreate(saved);
        Window win=getWindow();
        if(Build.VERSION.SDK_INT>=30) win.setDecorFitsSystemWindows(false);
        else win.getDecorView().setSystemUiVisibility(1792);
        win.setStatusBarColor(Color.TRANSPARENT);win.setNavigationBarColor(Color.TRANSPARENT);
        root=box(false);root.setBackgroundColor(BG);
        root.setOnApplyWindowInsetsListener((v,i)->{
            v.setPadding(i.getSystemWindowInsetLeft(),i.getSystemWindowInsetTop(),i.getSystemWindowInsetRight(),i.getSystemWindowInsetBottom());
            return i;
        });
        setContentView(root);
        try {gym=new Engine(this);} catch(Exception e){throw new IllegalStateException("Catálogo",e);}
        home();
    }
    @Override protected void onResume(){super.onResume();tick.run();}
    @Override protected void onPause(){handler.removeCallbacks(tick);super.onPause();}
    @Override void page(Runnable prev) {
        super.page(prev); elapsed=null;countdown=null;restBar=null;restLabel=null;
    }
    void nav(int selected) {
        if(gym.active!=null && selected!=0) add(footer(),btn("Continuar entrenamiento",true,this::session),F,W);
        line(root);
        LinearLayout nav=row(root);nav.setBackgroundColor(0xff141414);pad(nav,6,8);
        String[] names={"Entrenar","Ejercicios","Progreso"},icons={"gym","book","chart"};
        for(int i=0;i<3;i++){
            int n=i,color=i==selected?ACCENT:DIM;
            LinearLayout tab=flex(nav);tab.setGravity(Gravity.CENTER);
            ImageView icon=add(tab,icon(icons[i],color),50,30);pad(icon,11,3);
            if(i==selected) icon.setBackground(bg(0xff343434,16));
            space(tab,4);add(tab,text(names[i],12,color,true),W,W);
            click(tab,()->{if(n==0)home();else if(n==1)browse(0,true);else progress();});
        }
    }
    ColorMatrix mono(){ ColorMatrix m=new ColorMatrix();m.setSaturation(0);return m; }
    static String exercises(int n) {return n+(n==1?" ejercicio":" ejercicios");}
    static String series(int n) {return n+(n==1?" serie":" series");}
    void home(){
        page(null);
        LinearLayout top=row(body);
        add(top,new ImageView(this),45,45).setImageResource(drawable("mark"));space(top,10);
        TextView word=add(top,text("RataGym",26,TEXT,true),0,48,1);
        word.setTypeface(Typeface.create("sans-serif-black",Typeface.ITALIC));word.setLetterSpacing(-.045f);
        link(top,"Perfil",()->profile(this::home));
        action(top,"info","Acerca de RataGym",this::about);
        space(body,18);
        LinearLayout dates=row(body);
        Calendar c=Calendar.getInstance();c.add(Calendar.DATE,-((c.get(Calendar.DAY_OF_WEEK)+5)%7));
        Set<String> done=new HashSet<>();
        for(int i=0;i<gym.history.length();i++)done.add(date(gym.history.optJSONObject(i).optLong("ended"),"yyyyMMdd"));
        for(String day:new String[]{"L","M","X","J","V","S","D"}){
            LinearLayout item=flex(dates);item.setGravity(Gravity.CENTER);
            String key=date(c.getTimeInMillis()/1000,"yyyyMMdd");
            boolean today=key.equals(date(now(),"yyyyMMdd"));
            add(item,text(day,11,today?ACCENT:DIM,true),W,W);space(item,7);
            TextView num=add(item,text(""+c.get(Calendar.DATE),15,today?INK:TEXT,true),34,34);
            num.setGravity(Gravity.CENTER);num.setBackground(bg(today?ACCENT:CARD,18));
            space(item,4);add(item,new View(this),5,5).setBackground(bg(done.contains(key)?ACCENT:Color.TRANSPARENT,3));
            c.add(Calendar.DATE,1);
        }
        space(body,16);
        boolean ongoing=gym.active!=null;
        int count=gym.routines.length();
        int featured=count==0?-1:gym.history.length()%count;
        JSONObject routine=ongoing?gym.currentPlan:featured<0?null:gym.routines.optJSONObject(featured);
        String title=routine==null?"Tu rutina":routine.optString("title");
        Runnable go=ongoing?this::session:routine==null?()->editor(-1):()->start(routine);
        FrameLayout hero=add(body,new FrameLayout(this),F,W);
        GradientDrawable fill=new GradientDrawable(GradientDrawable.Orientation.TL_BR,new int[]{0xfffafafa,0xffcecece});
        fill.setCornerRadius(dp(24));hero.setBackground(fill);hero.setClipToOutline(true);
        View pattern=new View(this){
            protected void onDraw(Canvas canvas){
                Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);p.setColor(0x32ffffff);p.setStrokeWidth(dp(18));
                for(int i=0;i<5;i++)canvas.drawLine(getWidth()-dp(i*30),0,getWidth()-dp(90+i*30),getHeight(),p);
            }};
        hero.addView(pattern,new FrameLayout.LayoutParams(F,F));
        ImageView art=new ImageView(this);
        String pic=featured==2?"everkinetic-485":featured==1?"wger-91":"everkinetic-42";
        if(routine!=null){
            JSONArray ids=routine.optJSONArray("ids");
            String id=ongoing?gym.selected():ids.optString(0);
            if(!ongoing && contains(ids,pic))id=pic;
            if(id.equals("everkinetic-42")||id.equals("everkinetic-485")||id.equals("wger-91"))
                art.setImageBitmap(bitmap(id+".webp"));
            else setThumb(art,id);
        }else art.setImageResource(drawable("mark"));
        art.setColorFilter(new ColorMatrixColorFilter(mono()));art.setScaleType(ImageView.ScaleType.FIT_END);
        FrameLayout.LayoutParams image=new FrameLayout.LayoutParams(dp(181),dp(196),Gravity.END|Gravity.BOTTOM);
        image.width=Math.min(dp(167),getResources().getDisplayMetrics().widthPixels*43/100);image.rightMargin=dp(3);image.bottomMargin=-dp(4);hero.addView(art,image);
        LinearLayout copy=box(false);hero.addView(copy,new FrameLayout.LayoutParams(F,W));pad(copy,19,21);
        label(copy,ongoing?"En curso":"Entrenamiento de hoy").setTextColor(INK);
        space(copy,12);
        TextView heading=title(copy,title,34);heading.setTextColor(INK);heading.setMaxLines(2);
        heading.setEllipsize(TextUtils.TruncateAt.END);heading.setPadding(0,0,dp(125),0);heading.setLetterSpacing(-.035f);
        space(copy,4);
        add(copy,text(routine==null?"Empezá desde cero":exercises(routine.optJSONArray("ids").length()),14,INK,false),W,W);
        space(copy,24);
        LinearLayout cta=add(copy,box(true),W,47);cta.setBackground(bg(INK,15));pad(cta,15,0);
        add(cta,icon("play",ACCENT),18,18);space(cta,7);add(cta,text(ongoing?"Continuar":routine==null?"Crear rutina":"Empezar",15,TEXT,true),W,W);
        click(hero,go);
        space(body,18);
        LinearLayout section=row(body);add(section,text("Mis rutinas",21,TEXT,true),0,46,1);
        link(section,"＋ Nueva",()->editor(-1));
        space(body,4);
        String[] covers={"everkinetic-42","wger-91","everkinetic-485"};
        for(int i=0;i<count;i++) {
            int index=i;
            JSONObject p=gym.routines.optJSONObject(i);JSONArray ids=p.optJSONArray("ids");
            LinearLayout item=row(body);item.setBackground(bg(CARD,18));pad(item,12,11);
            String cover=ids.optString(0);
            if(i<3 && contains(ids,covers[i])) cover=covers[i];
            thumb(item,cover,58);space(item,13);
            LinearLayout meta=flex(item);single(title(meta,p.optString("title"),17));space(meta,5);
            int total=0;
            for(int j=0;j<ids.length();j++)total+=goal(p,ids.optString(j)).optInt("sets");
            note(meta,exercises(ids.length())+"   ·   "+series(total));
            add(item,icon("next",DIM),22,22);click(item,()->routine(index));space(body,10);
        }
        add(body,btn("Entrenamiento libre",false,()->browse(0,true)),F,W);
        nav(0);
    }
    static boolean contains(JSONArray ids,String id){
        for(int i=0;i<ids.length();i++)if(ids.optString(i).equals(id))return true;
        return false;
    }
    void about(){
        page(this::home);header("RataGym");space(body,16);
        title(body,"Tu registro local",22);
        note(body,"Versión 0.3 · Motor Blood. Tus rutinas y entrenamientos se guardan en este dispositivo. Al desinstalar la app se borran.");
        space(body,24);title(body,"Ejercicios y licencias",20);space(body,8);
        TextView credits=note(body,"open-exercises-3d 1.2.0 (CC BY-SA 4.0), de wger, Everkinetic y exercises-dataset. Modelo de Z-Anatomy (Gauthier Kervyn) y BodyParts3D, © The Database Center for Life Science. Selección y formato en español adaptados para RataGym. Algunas traducciones son automáticas.\n\nhttps://github.com/yupipi93/open-exercises-3d");
        credits.setTextIsSelectable(true);
        for(String f:new String[]{"LICENSE","LICENSES/CC-BY-SA-3.0.txt","LICENSES/MIT-exercises-dataset.txt","AUTHORS.md","SOURCES.md"}){
            link(body,f,()->{page(this::about);header("Créditos");try{note(body,read(this,f));}catch(Exception ex){toast("No disponible");}});
        }
    }
    void start(JSONObject p) {
        if(gym.active!=null){confirm("Ya hay un entrenamiento en curso","Continuar",this::session);return;}
        if(gym.start(p))session();else toast("No se pudo iniciar la sesión");
    }
    void routine(int index){
        JSONObject p=gym.routines.optJSONObject(index);
        page(this::home);action(header(p.optString("title")),"edit","Editar rutina",()->editor(index));
        space(body,12);label(body,"Series × repeticiones   ·   Descanso");
        JSONArray ids=p.optJSONArray("ids");space(body,8);
        for(int i=0;i<ids.length();i++){
            String id=ids.optString(i);
            exerciseRow(body,id,goalText(goal(p,id)),()->detail(id,()->routine(index),null,null));line(body);
        }
        link(body,"Editar rutina",()->editor(index));
        add(footer(),btn("Empezar entrenamiento",true,()->start(p)),F,W);
    }
    void editor(int index) {
        draftIndex=index;draft=index<0?plan(""):copy(gym.routines.optJSONObject(index));edit();
    }
    void edit(){
        page(()->confirm("¿Salir sin guardar los cambios?","Salir",this::home));
        header(draftIndex<0?"Nueva rutina":"Editar rutina");
        space(body,14);label(body,"Nombre");space(body,7);
        EditText name=add(body,input("Ej. Torso del lunes",draft.optString("title"),InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_FLAG_CAP_SENTENCES),F,W);
        name.setFilters(new InputFilter[]{new InputFilter.LengthFilter(45)});
        watch(name,()->put(draft,"title",name.getText().toString()));
        space(body,22);label(body,"Ejercicios en orden");space(body,8);
        JSONArray ids=draft.optJSONArray("ids");
        for(int i=0;i<ids.length();i++){
            int ix=i;String id=ids.optString(i);
            LinearLayout item=card(body);LinearLayout head=row(item);
            thumb(head,id,46);space(head,10);add(head,text(name(id),15,TEXT,true),0,W,1);
            if(i>0) action(head,"up","Subir ejercicio",()->{
                try {ids.put(ix,ids.optString(ix-1));ids.put(ix-1,id);} catch(JSONException e){throw new IllegalStateException(e);}
                edit();
            });
            action(head,"close","Quitar ejercicio",()->{ids.remove(ix);edit();});
            space(item,10);
            TextView change=btn(goalText(goal(draft,id))+"    ✎",false,()->configure(draft,id,this::edit));
            change.setTextColor(ACCENT);add(item,change,F,W);space(body,10);
        }
        add(body,btn("＋  Añadir ejercicio",false,()->browse(1,true)),F,W);
        if(draftIndex>=0)link(body,"Eliminar rutina",()->confirm("¿Eliminar esta rutina?","Eliminar",()->{
            gym.routines.remove(draftIndex);gym.savePlans();home();
        })).setTextColor(RED);
        add(footer(),btn("Guardar rutina",true,()->{
            String title=draft.optString("title").trim();
            if(title.isEmpty()){name.setError("Escribí un nombre");name.requestFocus();return;}
            if(ids.length()==0){toast("Añadí al menos un ejercicio");return;}
            put(draft,"title",title);
            try{gym.routines.put(draftIndex<0?gym.routines.length():draftIndex,draft);}catch(JSONException e){throw new IllegalStateException(e);}
            gym.savePlans();home();
        }),F,W);
    }
    void configure(JSONObject plan,String id,Runnable done) {
        JSONObject g=goal(plan,id);int s=g.optInt("rest");
        LinearLayout content=box(false);pad(content,20,14);
        LinearLayout a=row(content);
        EditText sets=field(a,"Series",""+g.optInt("sets"),NUMBER);space(a,10);
        EditText reps=field(a,"Reps.",""+g.optInt("reps"),NUMBER);
        space(content,22);title(content,"Descanso entre series",16);space(content,10);
        LinearLayout b=row(content);
        EditText minutes=field(b,"Minutos",""+s/60,NUMBER);space(b,10);
        EditText seconds=field(b,"Segundos",""+s%60,NUMBER);
        space(content,8);note(content,"De 0 a 10 minutos. Usá 0:00 para desactivar.");
        AlertDialog d=new AlertDialog.Builder(this).setTitle(name(id)).setView(wrap(content)).setNegativeButton("Cancelar",null).setPositiveButton("Aplicar",null).create();
        d.show();
        d.getButton(-1).setOnClickListener(v->{
            int n=number(sets),r=number(reps);
            if(n<1 || n>99){sets.setError("1 a 99");return;}
            if(r<1 || r>9999){reps.setError("1 a 9999");return;}
            int total=parseRest(minutes,seconds,false);
            if(total<0)return;
            if(plan==gym.currentPlan && total!=s && !gym.command("rest",id,total,0)){toast("No se pudo cambiar el descanso");return;}
            put(g,"sets",n);put(g,"reps",r);put(g,"rest",total);
            if(plan==gym.currentPlan)gym.persist();
            d.dismiss();done.run();
        });
    }
    // mode 0: library, 1: routine editor, 2: running workout
    void browse(int mode,boolean reset) {
        if(reset){region="Todos";query="";listOffset=0;}
        page(mode==1?this::edit:mode==2?this::session:null);
        header(mode==0?"Ejercicios":"Añadir ejercicio");space(body,12);
        EditText search=add(body,input("Buscar ejercicio, músculo o equipo",query,InputType.TYPE_CLASS_TEXT),F,W);
        space(body,14);
        HorizontalScrollView hs=add(body,new HorizontalScrollView(this),F,W);hs.setHorizontalScrollBarEnabled(false);
        LinearLayout filters=box(true);hs.addView(filters);
        space(body,14);TextView count=label(body,"");
        // Recycle rows, including the decoded thumbnails, while scrolling.
        ListView list=new ListView(this);list.setDividerHeight(0);list.setVerticalScrollBarEnabled(false);
        root.removeView(scroll);scroll.removeView(body);
        body.setPadding(dp(18),dp(12),dp(18),dp(7));add(root,body,F,W);
        add(root,list,F,0,1);pad(list,18,0);
        if(mode==0) nav(1);
        ArrayList<String> matches=new ArrayList<>();
        BaseAdapter adapter=new BaseAdapter(){
            public int getCount(){return matches.size();}
            public String getItem(int i){return matches.get(i);}
            public long getItemId(int i){return i;}
            public View getView(int i,View old,ViewGroup parent) {
                LinearLayout row=(LinearLayout)old;
                if(row==null){
                    row=box(true);pad(row,0,9);
                    thumb(row,getItem(i),60);space(row,13);
                    LinearLayout info=flex(row);title(info,"",16);space(info,5);single(note(info,""));
                    add(row,icon("next",DIM),19,19);
                }
                String id=getItem(i);JSONObject x=gym.catalog.get(id);
                setThumb((ImageView)row.getChildAt(0),id);
                LinearLayout info=(LinearLayout)row.getChildAt(2);
                ((TextView)info.getChildAt(0)).setText(x.optString("name"));
                ((TextView)info.getChildAt(2)).setText(x.optString("region")+"   ·   "+x.optString("equipment"));
                return row;
            }
        };
        list.setAdapter(adapter);
        Runnable filter=()->{
            String term=fold(query.trim());matches.clear();
            for(String id:gym.catalog.keySet()){
                JSONObject x=gym.catalog.get(id);
                if(!region.equals("Todos")&&!x.optString("region").contains(region))continue;
                boolean include=true;
                for(String word:term.split(" +"))if(!gym.keywords.get(id).contains(word))include=false;
                if(include) matches.add(id);
            }
            Collections.sort(matches,(a,b)->name(a).compareToIgnoreCase(name(b)));
            count.setText(matches.isEmpty()?"Sin resultados":exercises(matches.size()).toUpperCase(ES));
            adapter.notifyDataSetChanged();list.setSelection(listOffset);
            for(int i=0;i<filters.getChildCount();i+=2) {
                TextView t=(TextView)filters.getChildAt(i);boolean sel=t.getText().toString().equals(region);
                t.setBackground(bg(sel?ACCENT:TILE,18));t.setTextColor(sel?INK:TEXT);
            }
        };
        for(String z:ZONES){
            TextView t=add(filters,text(z,14,TEXT,true),W,38);pad(t,15,0);
            click(t,()->{region=z;listOffset=0;filter.run();});space(filters,8);
            if(z.equals(region))hs.post(()->hs.scrollTo(Math.max(0,t.getLeft()-dp(36)),0));
        }
        watch(search,()->{query=search.getText().toString();listOffset=0;filter.run();});filter.run();
        list.setOnItemClickListener((p,v,i,key)->{
            listOffset=list.getFirstVisiblePosition();
            String id=matches.get(i);
            detail(id,()->browse(mode,false),mode==1?"Añadir a la rutina":gym.active!=null?"Añadir al entrenamiento":"Entrenar ahora",()->{
                if(mode==1){
                    JSONArray ids=draft.optJSONArray("ids");
                    if(contains(ids,id)){toast("El ejercicio ya está en la rutina");return;}
                    if(ids.length()>=100){toast("Máximo 100 ejercicios");return;}
                    ids.put(id);edit();configure(draft,id,this::edit);
                }else if(gym.active!=null) {
                    JSONArray ids=gym.active.optJSONArray("plan");
                    if(contains(ids,id)){
                        for(int j=0;j<ids.length();j++) if(ids.optString(j).equals(id))gym.index=j;
                        gym.persist();session();
                    }else if(gym.command("add",id,0,0)) session();else toast("No se pudo añadir");
                }else start(plan("Sesión libre",id));
            });
        });
    }
    void detail(String id,Runnable prev,String action,Runnable go){
        page(prev);header("Técnica");
        JSONObject x=gym.catalog.get(id);space(body,10);
        demo(body,id,244);space(body,16);label(body,x.optString("region"));
        space(body,6);title(body,name(id),24);space(body,8);
        note(body,x.optString("muscles")+"   ·   "+x.optString("equipment"));
        if(!x.optString("secondary").isEmpty())note(body,"También trabaja "+x.optString("secondary").toLowerCase(ES));
        space(body,20);title(body,"Cómo hacerlo",19);space(body,12);
        JSONArray steps=x.optJSONArray("steps");
        if(steps.length()==0)note(body,"Este ejercicio no tiene instrucciones disponibles.");
        for(int i=0;i<steps.length();i++){
            LinearLayout item=row(body);item.setGravity(Gravity.TOP);
            add(item,text(""+(i+1),16,ACCENT,true),30,W);
            TextView instruction=add(item,text(steps.optString(i),16,TEXT,false),0,W,1);
            instruction.setLineSpacing(dp(4),1);space(body,14);
        }
        JSONObject credits=x.optJSONObject("credits");
        for(String key:new String[]{"name","steps"}){
            JSONObject c=credits.optJSONObject(key);
            if(c.has("author"))note(body,(key.equals("name")?"Nombre":"Pasos")+" · "+c.optString("author")+" · "+c.optString("license")+(c.optString("status").equals("machine")?" · Traducción automática":"")).setTextSize(12);
        }
        if(gym.last(id,false)!=null) link(body,"Ver progreso del ejercicio",()->exerciseProgress(id,byExercise().get(id),()->detail(id,prev,action,go)));
        if(go!=null)add(footer(),btn(action,true,go),F,W);
    }
    void select(int i){gym.index=i;gym.persist();session();}
    void session(){
        page(this::home);
        JSONObject w=gym.active;JSONArray ids=w.optJSONArray("plan"),sets=w.optJSONArray("sets");
        String id=gym.selected();JSONObject goal=goal(gym.currentPlan,id);
        LinearLayout top=header(w.optString("title"));
        elapsed=add(top,text(time(Math.max(0,now()-w.optLong("started"))),14,DIM,true),W,W);
        link(top,sets.length()>0?"Finalizar":"Salir",()->{
            if(sets.length()==0) confirm("¿Descartar esta sesión vacía?","Descartar",()->{gym.discard();home();});
            else confirm("¿Guardar y finalizar el entrenamiento?","Guardar",()->{
                if(gym.command("finish","",0,0))summary(gym.history.length()-1,this::home);
                else toast("No se pudo guardar");
            });
        });
        LinearLayout chooser=row(body);
        action(chooser,"list","Ver ejercicios",()->{
            String[] names=new String[ids.length()+1];
            for(int i=0;i<ids.length();i++)names[i]=name(ids.optString(i));
            names[ids.length()]="+ Añadir ejercicio";
            new AlertDialog.Builder(this).setTitle("Ejercicios").setItems(names,(d,i)->{
                if(i==ids.length())browse(2,true);else select(i);
            }).show();
        });
        add(chooser,text("Ejercicio "+(gym.index+1)+" de "+ids.length(),14,DIM,true),0,W,1);
        if(gym.index>0)action(chooser,"back","Anterior",()->select(gym.index-1));
        if(gym.index+1<ids.length())action(chooser,"next","Siguiente",()->select(gym.index+1));
        action(chooser,"plus","Añadir ejercicio",()->browse(2,true));
        demo(body,id,175);
        space(body,10);LinearLayout heading=row(body);
        add(heading,text(name(id),20,TEXT,true),0,W,1);
        action(heading,"info","Ver técnica",()->detail(id,this::session,null,null));
        int n=0;
        for(int i=0;i<sets.length();i++)if(sets.optJSONObject(i).optString("id").equals(id))n++;
        LinearLayout config=row(body);config.setBackground(bg(CARD,12));pad(config,12,0);
        add(config,icon("clock",ACCENT),18,18);space(config,9);
        add(config,text(goalText(goal),14,ACCENT,true),0,44,1);
        add(config,icon("edit",DIM),18,18);
        click(config,()->configure(gym.currentPlan,id,this::session));
        space(body,16);
        LinearLayout enter=row(body);
        JSONObject prev=gym.last(id,true);
        EditText mass=massField(enter,"Peso (kg)",prev==null?"0":kg(prev.optInt("kg100")));
        space(enter,12);
        EditText reps=field(enter,"Repeticiones",""+(n>0?prev.optInt("reps"):goal.optInt("reps")),NUMBER);
        Runnable save=()->record(id,mass,reps);
        space(body,12);
        add(body,btn("Registrar serie "+(n+1)+(n<goal.optInt("sets")?" de "+goal.optInt("sets"):" extra"),true,save),F,W);
        JSONObject prior=gym.last(id,false);
        if(prior!=null){space(body,8);note(body,"Última sesión   ·   "+description(prior));}
        if(n>=goal.optInt("sets")){
            space(body,10);
            if(gym.index+1<ids.length())add(body,btn("Siguiente ejercicio  →",false,()->select(gym.index+1)),F,W);
            else note(body,"Objetivo de series alcanzado").setTextColor(ACCENT);
        }
        space(body,16);
        LinearLayout count=row(body);
        add(count,text(series(n)+(n==1?" registrada":" registradas"),16,TEXT,true),0,44,1);

        int number=0;
        for(int i=0;i<sets.length();i++){
            JSONObject set=sets.optJSONObject(i);
            if(!id.equals(set.optString("id")))continue;
            int ix=i;line(body);LinearLayout item=row(body);
            add(item,text(""+(++number),14,DIM,true),28,40);
            entryValues(item,set,-1,ix,this::session);
            action(item,"close","Quitar serie",()->confirm("¿Quitar esta serie?","Quitar",()->{
                if(gym.command("remove","",ix,0))session();
            }));
        }
        link(body,"Descartar entrenamiento",()->confirm("¿Descartar la sesión y sus series?","Descartar",()->{gym.discard();home();})).setTextColor(RED);
        restBar=row(root);restBar.setBackgroundColor(CARD);pad(restBar,10,8);
        add(restBar,btn("−15 s",false,()->adjust(-15)),W,W);
        LinearLayout clock=flex(restBar);clock.setGravity(Gravity.CENTER);
        add(clock,text("DESCANSO",11,DIM,true),W,W);
        long remaining=w.optLong("rest")-now();
        countdown=add(clock,text(time(Math.max(remaining,0)),21,TEXT,true),W,W);
        add(restBar,btn("+15 s",false,()->adjust(15)),W,W);space(restBar,6);
        link(restBar,"Saltar",()->{if(gym.command("skip","",0,0))restBar.setVisibility(View.GONE);});
        if(remaining<=0)restBar.setVisibility(View.GONE);
    }
    void adjust(int seconds){
        if(gym.active.optLong("rest")<=now())return;
        int current=gym.active.optInt("seconds");
        int adjusted=Math.min(600,Math.max(0,current+seconds));
        if(adjusted==current){toast("Máximo 10 minutos");return;}
        if(gym.command("rest","",adjusted,0)){
            long remaining=gym.active.optLong("rest")-now();
            if(remaining<=0)restBar.setVisibility(View.GONE);
            else countdown.setText(time(remaining));
            if(restLabel!=null && restLabel.getTag()!=null){
                JSONObject latest=gym.active.optJSONArray("sets").optJSONObject((Integer)restLabel.getTag());
                restLabel.setText(planned(latest));
            }
        }
    }
    String description(JSONObject set){return kg(set.optLong("kg100"))+" kg   ×   "+set.optInt("reps")+" reps";}
    void entryValues(LinearLayout row,JSONObject set,int historyIndex,int slot,Runnable refresh) {
        LinearLayout values=flex(row);pad(values,0,10);
        title(values,description(set),16);space(values,4);TextView plannedTime=note(values,planned(set));
        if(historyIndex<0 && slot==gym.active.optJSONArray("sets").length()-1){
            restLabel=plannedTime;restLabel.setTag(slot);
        }
        Runnable edit=()->editEntry(historyIndex,slot,refresh);
        click(values,edit);action(row,"edit","Editar serie",edit);
    }
    void record(String id,EditText mass,EditText reps){
        int weight=parseMass(mass,false);
        if(weight<0)return;
        int r=number(reps);
        if(r<1 || r>9999){reps.setError("De 1 a 9999");return;}
        if(gym.command("log",id,weight,r)){
            root.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);session();

        }else toast("No se pudo registrar la serie");
    }
    void stat(LinearLayout parent,String label,String val){
        LinearLayout l=flex(parent);label(l,label);space(l,7);
        TextView t=title(l,val,21);t.setTextColor(ACCENT);single(t);
        t.setAutoSizeTextTypeUniformWithConfiguration(11,21,1,android.util.TypedValue.COMPLEX_UNIT_SP);
    }
    // A point is a completed session, not a single set or a calendar day.
    static final class Point {
        long when;
        int body100,historyIndex;
        final Performance metrics=new Performance();
        final ArrayList<Integer> slots=new ArrayList<>();
    }
    Map<String,ArrayList<Point>> byExercise(){
        Map<String,ArrayList<Point>> results=new LinkedHashMap<>();
        for(int i=0;i<gym.history.length();i++){
            JSONObject w=gym.history.optJSONObject(i);JSONArray entries=w.optJSONArray("sets");
            Map<String,Point> session=new LinkedHashMap<>();
            for(int j=0;j<entries.length();j++){
                JSONObject e=entries.optJSONObject(j);String id=e.optString("id");
                Point p=session.get(id);
                if(p==null){
                    p=new Point();session.put(id,p);p.when=w.optLong("ended");p.historyIndex=i;p.body100=w.optInt("body100");
                    if(!results.containsKey(id))results.put(id,new ArrayList<>());
                    results.get(id).add(p);
                }
                p.metrics.record(e.optInt("kg100"),e.optInt("reps"));
                p.slots.add(j);
            }
        }
        return results;
    }
    String ratio(Point p){
        return String.format(ES,"%.2f × tu peso",p.metrics.relative(p.body100));
    }
    void comparison(LinearLayout parent,Point last,Point prior){
        space(parent,16);label(parent,"Frente a la sesión anterior");space(parent,6);
        Performance a=last.metrics,b=prior.metrics;
        Integer reps=Performance.shared(a.weightAtReps,b.weightAtReps);
        Integer weight=Performance.shared(a.repsAtWeight,b.repsAtWeight);
        if(reps!=null){
            int delta=a.weightAtReps.get(reps)-b.weightAtReps.get(reps);
            title(parent,(delta>0?"+":"")+kg(delta)+" kg a "+reps+" reps",17);space(parent,5);
        }
        if(weight!=null){
            int delta=a.repsAtWeight.get(weight)-b.repsAtWeight.get(weight);
            title(parent,(delta>0?"+":"")+delta+(Math.abs(delta)==1?" rep":" reps")+(weight==0?" sin carga externa":" con "+kg(weight)+" kg"),17);
            space(parent,5);
        }
        if(weight==null && reps==null)note(parent,"Cambiaron tanto los pesos como las repeticiones. No hay series equivalentes.");
        long volume=a.volume-b.volume;
        note(parent,"Volumen "+(volume>0?"+":"")+kg(volume)+" kg   ·   "+series(b.sets)+" → "+series(a.sets));
    }
    void exerciseProgress(String id,ArrayList<Point> points,Runnable prev){
        page(prev);header("Progreso por ejercicio");
        space(body,12);title(body,name(id),24);space(body,15);
        long peak=0;
        for(Point p:points) peak=Math.max(peak,p.metrics.peak);
        int n=points.size();Point last=points.get(n-1);
        LinearLayout card=card(body);LinearLayout metrics=row(card);
        stat(metrics,"Récord",kg(peak)+" kg");stat(metrics,"Última",kg(last.metrics.peak)+" kg");
        stat(metrics,"Sesiones",""+n);space(card,12);
        if(n>1)comparison(card,last,points.get(n-2));
        else note(card,"Tu primera marca. La próxima sesión permitirá comparar series.");
        if(last.metrics.relative(last.body100)>0){
            space(card,14);label(card,"Carga máxima relativa");space(card,4);
            title(card,ratio(last)+" ("+kg(last.body100)+" kg)",16);
        }else if(last.body100==0 && last.metrics.peak>0){
            note(card,"Sin peso corporal registrado en esta sesión.");
        }
        space(card,22);label(card,"Peso máximo por sesión (kg)");space(card,10);
        int from=Math.max(0,n-8);
        long max=0;
        for(int i=from;i<n;i++)max=Math.max(max,points.get(i).metrics.peak);
        HorizontalScrollView hs=add(card,new HorizontalScrollView(this),F,W);
        LinearLayout bars=box(true);hs.addView(bars);
        for(int i=from;i<n;i++){
            Point p=points.get(i);
            LinearLayout bar=add(bars,box(false),61,154);bar.setGravity(Gravity.BOTTOM|Gravity.CENTER_HORIZONTAL);
            add(bar,text(kg(p.metrics.peak),12,TEXT,true),W,W);space(bar,5);
            View fill=add(bar,new View(this),29,Math.max(3,(int)(100*p.metrics.peak/Math.max(1,max))));
            fill.setBackground(bg(i==n-1?TEXT:0xff888888,6));
            space(bar,7);add(bar,text(date(p.when,"dd/MM"),11,DIM,false),W,W);
        }
        hs.post(()->hs.fullScroll(View.FOCUS_RIGHT));
        space(body,20);title(body,"Detalle por sesión",19);space(body,6);note(body,"Volumen = peso × repeticiones de cada serie, sumado por sesión.");
        for(int i=n-1;i>=0;i--){
            Point p=points.get(i);space(body,12);
            LinearLayout panel=card(body);label(panel,date(p.when,"d MMM yyyy  ·  HH:mm"));space(panel,9);
            title(panel,series(p.metrics.sets)+"   ·   "+p.metrics.reps+" reps   ·   "+kg(p.metrics.volume)+" kg",16);
            if(p.metrics.relative(p.body100)>0)note(panel,ratio(p)+"   ·   "+kg(p.body100)+" kg de peso corporal");
            space(panel,8);
            JSONArray entries=gym.history.optJSONObject(p.historyIndex).optJSONArray("sets");
            for(int slot:p.slots){
                line(panel);
                entryValues(row(panel),entries.optJSONObject(slot),p.historyIndex,slot,()->exerciseProgress(id,byExercise().get(id),prev));
            }
        }
    }
    void progress(){
        page(null);link(header("Progreso"),"Mi perfil",()->profile(this::progress));space(body,15);
        JSONArray h=gym.history;int n=h.length();long total=0;int sets=0;
        for(int i=0;i<n;i++){
            JSONObject w=h.optJSONObject(i);total+=w.optLong("volume");sets+=w.optJSONArray("sets").length();
        }
        LinearLayout panel=card(body);LinearLayout values=row(panel);
        stat(values,"Sesiones",""+n);stat(values,"Series",""+sets);stat(values,"Vol. (kg)",kg(total));
        if(n>0) {
            space(body,24);title(body,"Por ejercicio",20);space(body,6);
            Map<String,ArrayList<Point>> stats=byExercise();
            ArrayList<String> keys=new ArrayList<>(stats.keySet());
            Collections.sort(keys,(a,b)->Long.compare(stats.get(b).get(stats.get(b).size()-1).when,stats.get(a).get(stats.get(a).size()-1).when));
            for(String id:keys){
                ArrayList<Point> points=stats.get(id);long peak=0;
                for(Point p:points)peak=Math.max(peak,p.metrics.peak);
                exerciseRow(body,id,"Récord "+kg(peak)+" kg   ·   Última "+kg(points.get(points.size()-1).metrics.peak)+" kg",()->exerciseProgress(id,points,this::progress));line(body);
            }
        }
        space(body,24);title(body,"Historial",20);space(body,12);
        if(n==0)note(body,"Al finalizar tu primer entrenamiento vas a ver acá tus series, pesos y repeticiones.");
        for(int i=n-1;i>=0;i--){
            int index=i;JSONObject w=h.optJSONObject(i);
            LinearLayout r=row(body);pad(r,0,12);LinearLayout info=flex(r);
            label(info,date(w.optLong("ended"),"d MMM yyyy  ·  HH:mm"));space(info,6);
            title(info,w.optString("title"),18);space(info,5);
            note(info,series(w.optJSONArray("sets").length())+"   ·   "+kg(w.optLong("volume"))+" kg   ·   "+time(w.optLong("ended")-w.optLong("started")));
            add(r,icon("next",DIM),22,22);line(body);click(r,()->summary(index,this::progress));
        }
        nav(2);
    }
    void summary(int index,Runnable prev){
        JSONObject w=gym.history.optJSONObject(index);JSONArray sets=w.optJSONArray("sets");
        page(prev);header("Entrenamiento guardado");space(body,18);
        label(body,date(w.optLong("ended"),"d 'de' MMMM yyyy  ·  HH:mm"));
        space(body,8);title(body,w.optString("title"),26);space(body,14);
        LinearLayout panel=card(body),r=row(panel);
        stat(r,"Tiempo",time(w.optLong("ended")-w.optLong("started")));
        stat(r,"Reps.",""+w.optInt("reps"));stat(r,"Vol. (kg)",kg(w.optLong("volume")));
        space(body,20);
        JSONArray ids=w.optJSONArray("plan");
        for(int i=0;i<ids.length();i++){
            String id=ids.optString(i);
            LinearLayout group=null;
            for(int j=0;j<sets.length();j++){
                JSONObject s=sets.optJSONObject(j);
                if(!id.equals(s.optString("id")))continue;
                if(group==null){
                    group=card(body);space(body,12);
                    LinearLayout top=row(group);thumb(top,id,46);space(top,10);
                    add(top,text(name(id),17,TEXT,true),0,W,1);
                    action(top,"info","Ver técnica",()->detail(id,()->summary(index,prev),null,null));
                    space(group,8);
                }
                line(group);
                entryValues(row(group),s,index,j,()->summary(index,prev));
            }
        }
        add(footer(),btn("Volver al inicio",true,this::home),F,W);
    }
}

package br.freirecup.app;

import android.app.*;
import android.os.Bundle;
import android.content.*;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.*;
import android.view.inputmethod.InputMethodManager;
import android.widget.*;
import org.json.*;
import java.util.*;

public class MainActivity extends Activity {
    final int BG=0xff0b0b14, SURFACE=0xff171727, SURFACE2=0xff211f36,
        PURPLE=0xff8b5cf6, PURPLE2=0xff6236c9, PINK=0xfff04485,
        GOLD=0xffffcf5a, CYAN=0xff36d9f2, GREEN=0xff37d69a,
        RED=0xffff526d, MUTED=0xffa7a5bb, WHITE=0xfff7f5ff;
    JSONObject data;
    LinearLayout root, body;
    String tab="Início", morePage="";
    String[] mainTabs={"Início","Torneios","Equipes","Partidas","Ranking","Mais"};

    public void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().setStatusBarColor(BG);
        getWindow().setNavigationBarColor(BG);
        getWindow().getDecorView().setSystemUiVisibility(0);
        try {
            data=new JSONObject(getPreferences(0).getString("data","{\"events\":[],\"teams\":[],\"results\":[]}"));
        } catch(Exception e) { data=new JSONObject(); }
        ensureArrays();
        show();
    }

    void ensureArrays() {
        arr("events"); arr("teams"); arr("results"); arr("schedule"); arr("prizes");
    }
    JSONArray arr(String key) {
        JSONArray a=data.optJSONArray(key);
        if(a==null) { a=new JSONArray(); try { data.put(key,a); } catch(Exception ignored) {} }
        return a;
    }
    void save() { getPreferences(0).edit().putString("data",data.toString()).apply(); }
    int dp(int n) { return (int)(n*getResources().getDisplayMetrics().density+0.5f); }

    GradientDrawable shape(int color,int radius) {
        GradientDrawable d=new GradientDrawable(); d.setColor(color); d.setCornerRadius(dp(radius)); return d;
    }
    GradientDrawable gradient(int[] colors,int radius) {
        GradientDrawable d=new GradientDrawable(GradientDrawable.Orientation.TL_BR,colors);
        d.setCornerRadius(dp(radius)); return d;
    }
    TextView txt(String s,int size,int color) {
        TextView t=new TextView(this); t.setText(s); t.setTextColor(color); t.setTextSize(size);
        t.setPadding(dp(2),dp(3),dp(2),dp(3)); return t;
    }
    TextView bold(String s,int size,int color) {
        TextView t=txt(s,size,color); t.setTypeface(null,Typeface.BOLD); return t;
    }
    LinearLayout column() {
        LinearLayout l=new LinearLayout(this); l.setOrientation(LinearLayout.VERTICAL); return l;
    }
    LinearLayout row() {
        LinearLayout l=new LinearLayout(this); l.setOrientation(LinearLayout.HORIZONTAL);
        l.setGravity(Gravity.CENTER_VERTICAL); return l;
    }
    void gap(LinearLayout parent,int h) {
        View v=new View(this); parent.addView(v,new LinearLayout.LayoutParams(1,dp(h)));
    }
    LinearLayout card(int color) {
        LinearLayout l=column(); l.setPadding(dp(14),dp(13),dp(14),dp(13));
        l.setBackground(shape(color,18)); return l;
    }
    void marginAdd(LinearLayout parent,View child,int bottom) {
        LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);
        p.bottomMargin=dp(bottom); parent.addView(child,p);
    }
    TextView action(String label,int fill,int textColor,Runnable run) {
        TextView t=bold(label,13,textColor); t.setGravity(Gravity.CENTER);
        t.setPadding(dp(15),dp(12),dp(15),dp(12)); t.setBackground(shape(fill,13));
        t.setOnClickListener(v->run.run()); return t;
    }
    TextView outlineAction(String label,Runnable run) {
        TextView t=bold(label,12,GOLD); t.setGravity(Gravity.CENTER);
        t.setPadding(dp(13),dp(9),dp(13),dp(9));
        GradientDrawable d=shape(SURFACE2,12); d.setStroke(dp(1),0xff514875); t.setBackground(d);
        t.setOnClickListener(v->run.run()); return t;
    }
    void section(LinearLayout parent,String title,String hint) {
        LinearLayout r=row();
        TextView a=bold(title,19,WHITE); r.addView(a,new LinearLayout.LayoutParams(0,-2,1));
        if(hint!=null) r.addView(txt(hint,11,MUTED));
        marginAdd(parent,r,10);
    }
    void pill(LinearLayout parent,String label,int color) {
        TextView t=bold(label,10,color); t.setPadding(dp(9),dp(5),dp(9),dp(5));
        t.setBackground(shape(0xff2a2840,30)); parent.addView(t);
    }
    void show() {
        morePage="";
        render();
    }
    void render() {
        root=column(); root.setBackgroundColor(BG);
        root.setPadding(dp(16),dp(8),dp(16),0);
        setContentView(root);
        topBar();

        ScrollView scroll=new ScrollView(this);
        scroll.setFillViewport(false);
        scroll.setClipToPadding(false);
        scroll.setPadding(0,dp(6),0,dp(8));
        body=column();
        scroll.addView(body,new ScrollView.LayoutParams(-1,-2));
        root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));

        if(!morePage.isEmpty()) renderMorePage();
        else if(tab.equals("Início")) home();
        else if(tab.equals("Torneios")) events();
        else if(tab.equals("Equipes")) teams();
        else if(tab.equals("Partidas")) results();
        else if(tab.equals("Ranking")) ranking();
        else more();

        bottomBar();
    }
    void topBar() {
        LinearLayout r=row(); r.setPadding(0,dp(5),0,dp(7));
        LinearLayout brand=column();
        TextView title=bold("♛  FREIRE CUP",22,GOLD); title.setLetterSpacing(0.03f);
        brand.addView(title);
        TextView sub=bold("ARENA  •  ESPORTS",9,MUTED); sub.setLetterSpacing(0.18f); brand.addView(sub);
        r.addView(brand,new LinearLayout.LayoutParams(0,-2,1));
        TextView live=bold("●  PAINEL",10,GREEN); live.setPadding(dp(10),dp(8),dp(10),dp(8));
        live.setBackground(shape(0xff17332e,24)); r.addView(live);
        TextView avatar=bold("FC",13,WHITE); avatar.setGravity(Gravity.CENTER);
        avatar.setBackground(gradient(new int[]{PURPLE,PINK},40));
        LinearLayout.LayoutParams ap=new LinearLayout.LayoutParams(dp(38),dp(38));
        ap.leftMargin=dp(9); r.addView(avatar,ap);
        root.addView(r);
    }
    void bottomBar() {
        LinearLayout nav=row(); nav.setGravity(Gravity.CENTER);
        nav.setPadding(dp(2),dp(7),dp(2),dp(7)); nav.setBackground(shape(0xff171625,17));
        String[] icons={"⌂","🏆","🛡","🎮","🏅","☷"};
        for(int i=0;i<mainTabs.length;i++) {
            final String name=mainTabs[i];
            LinearLayout item=column(); item.setGravity(Gravity.CENTER);
            boolean selected=tab.equals(name) && morePage.isEmpty();
            TextView icon=bold(icons[i],18,selected?GOLD:MUTED);
            icon.setGravity(Gravity.CENTER);
            TextView label=bold(name,9,selected?GOLD:MUTED);
            label.setGravity(Gravity.CENTER);
            item.addView(icon); item.addView(label);
            if(selected) item.setBackground(shape(0xff302747,12));
            LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,-2,1);
            p.setMargins(dp(2),0,dp(2),0); nav.addView(item,p);
            item.setOnClickListener(v->{tab=name;morePage="";render();});
        }
        LinearLayout.LayoutParams np=new LinearLayout.LayoutParams(-1,-2);
        np.topMargin=dp(7); np.bottomMargin=dp(9); root.addView(nav,np);
    }
    void pageTitle(String title,String subtitle) {
        body.addView(bold(title,25,WHITE));
        TextView s=txt(subtitle,12,MUTED); s.setPadding(dp(2),dp(2),dp(2),dp(12)); body.addView(s);
    }
    void hero() {
        LinearLayout h=column(); h.setPadding(dp(18),dp(18),dp(18),dp(18));
        h.setBackground(gradient(new int[]{0xff542eaa,0xff853ee0,0xffdc4389},22));
        LinearLayout top=row();
        TextView badge=bold("TEMPORADA 2026",10,WHITE);
        badge.setPadding(dp(9),dp(6),dp(9),dp(6)); badge.setBackground(shape(0x55333333,30));
        top.addView(badge,new LinearLayout.LayoutParams(0,-2,1));
        TextView trophy=bold("🏆",34,WHITE); top.addView(trophy);
        h.addView(top);
        gap(h,8);
        h.addView(bold("A arena dos campeões.",24,WHITE));
        TextView desc=txt("Organize campeonatos, gerencie equipes e acompanhe cada ponto da disputa.",12,0xfff3eaff);
        h.addView(desc);
        gap(h,14);
        LinearLayout actions=row();
        TextView create=action("＋  CRIAR CAMPEONATO",WHITE,0xff532c9e,()->newEvent());
        actions.addView(create,new LinearLayout.LayoutParams(-2,-2));
        TextView see=txt("  VER TORNEIOS  ›",11,WHITE); actions.addView(see);
        see.setOnClickListener(v->{tab="Torneios";render();});
        h.addView(actions);
        marginAdd(body,h,18);
    }
    void statCards() {
        LinearLayout r=row();
        addStat(r,"TORNEIOS",String.valueOf(arr("events").length()),PURPLE);
        addStat(r,"EQUIPES",String.valueOf(arr("teams").length()),CYAN);
        addStat(r,"PARTIDAS",String.valueOf(arr("results").length()),PINK);
        marginAdd(body,r,20);
    }
    void addStat(LinearLayout parent,String label,String value,int accent) {
        LinearLayout c=card(SURFACE); c.setGravity(Gravity.CENTER);
        View bar=new View(this); bar.setBackground(shape(accent,5));
        c.addView(bar,new LinearLayout.LayoutParams(dp(30),dp(4)));
        gap(c,6); c.addView(bold(value,22,WHITE)); c.addView(bold(label,9,MUTED));
        LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,-2,1);
        p.setMargins(dp(3),0,dp(3),0); parent.addView(c,p);
    }
    void home() {
        TextView hello=bold("OLÁ, ORGANIZADOR 👋",12,CYAN);
        hello.setLetterSpacing(0.08f); marginAdd(body,hello,7);
        hero(); statCards();
        section(body,"Campeonatos em destaque","VER TODOS");
        if(arr("events").length()==0) {
            LinearLayout empty=card(SURFACE);
            empty.addView(bold("Sua arena começa aqui",16,WHITE));
            empty.addView(txt("Crie seu primeiro campeonato para cadastrar equipes e lançar partidas.",12,MUTED));
            gap(empty,10); empty.addView(action("＋  NOVO CAMPEONATO",PURPLE,WHITE,()->newEvent()));
            marginAdd(body,empty,18);
        } else {
            for(int i=Math.max(0,arr("events").length()-2);i<arr("events").length();i++) {
                eventCard(arr("events").optString(i),false);
            }
        }
        section(body,"Acesso rápido",null);
        LinearLayout quick=row();
        quickTile(quick,"🛡","Equipes",CYAN,()->{tab="Equipes";render();});
        quickTile(quick,"🎮","Partidas",PINK,()->{tab="Partidas";render();});
        quickTile(quick,"🏅","Ranking",GOLD,()->{tab="Ranking";render();});
        marginAdd(body,quick,18);
        section(body,"Últimos resultados","HISTÓRICO");
        if(arr("results").length()==0) body.addView(txt("Ainda não há resultados registrados.",12,MUTED));
        else {
            for(int i=arr("results").length()-1;i>=Math.max(0,arr("results").length()-3);i--) {
                JSONObject x=arr("results").optJSONObject(i);
                resultCard(x);
            }
        }
    }
    void quickTile(LinearLayout parent,String icon,String label,int accent,Runnable run) {
        LinearLayout c=card(SURFACE); c.setGravity(Gravity.CENTER);
        TextView ic=bold(icon,22,accent); c.addView(ic);
        c.addView(bold(label,11,WHITE));
        c.setOnClickListener(v->run.run());
        LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,-2,1);
        p.setMargins(dp(3),0,dp(3),0); parent.addView(c,p);
    }

    void events() {
        pageTitle("Campeonatos","Crie eventos e acompanhe suas competições.");
        LinearLayout feature=card(0xff241b3c);
        feature.setBackground(gradient(new int[]{0xff302052,0xff211a36},20));
        TextView eyebrow=bold("🏆  CENTRAL DE COMPETIÇÕES",10,GOLD); feature.addView(eyebrow);
        gap(feature,4); feature.addView(bold("Sua próxima grande disputa começa aqui.",17,WHITE));
        gap(feature,10); feature.addView(action("＋  CRIAR CAMPEONATO",PURPLE,WHITE,()->newEvent()));
        marginAdd(body,feature,18);
        section(body,"Meus campeonatos",arr("events").length()+" NO TOTAL");
        if(arr("events").length()==0) {
            LinearLayout empty=card(SURFACE);
            empty.addView(bold("Nenhum campeonato ainda",16,WHITE));
            empty.addView(txt("Toque em criar campeonato para começar.",12,MUTED));
            marginAdd(body,empty,10);
        } else for(int i=arr("events").length()-1;i>=0;i--) eventCard(arr("events").optString(i),true);
    }
    void eventCard(String name,boolean full) {
        LinearLayout c=card(SURFACE);
        LinearLayout top=row();
        TextView ico=bold("🏆",21,GOLD); ico.setGravity(Gravity.CENTER);
        ico.setBackground(shape(0xff30274a,13));
        LinearLayout.LayoutParams ip=new LinearLayout.LayoutParams(dp(44),dp(44)); top.addView(ico,ip);
        LinearLayout labels=column(); labels.setPadding(dp(10),0,0,0);
        labels.addView(bold(name,16,WHITE));
        labels.addView(txt(teamCount(name)+" equipes  •  "+resultCount(name)+" partidas",11,MUTED));
        top.addView(labels,new LinearLayout.LayoutParams(0,-2,1));
        pill(top,"ATIVO",GREEN); c.addView(top);
        if(full) {
            gap(c,12);
            LinearLayout actions=row();
            actions.addView(outlineAction("VER EQUIPES",()->{tab="Equipes";render();}));
            View spacer=new View(this); actions.addView(spacer,new LinearLayout.LayoutParams(0,1,1));
            actions.addView(outlineAction("RANKING  ›",()->{tab="Ranking";render();}));
            c.addView(actions);
        }
        marginAdd(body,c,10);
    }
    int teamCount(String event) {
        int n=0; for(int i=0;i<arr("teams").length();i++) if(arr("teams").optJSONObject(i).optString("event").equals(event)) n++; return n;
    }
    int resultCount(String event) {
        int n=0; for(int i=0;i<arr("results").length();i++) if(arr("results").optJSONObject(i).optString("event").equals(event)) n++; return n;
    }
    void newEvent() {
        EditText name=field("Nome do campeonato");
        new AlertDialog.Builder(this).setTitle("Novo campeonato").setView(name)
            .setNegativeButton("Cancelar",null).setPositiveButton("Criar",(d,w)->{
                String s=name.getText().toString().trim();
                if(s.isEmpty()){message("Informe o nome do campeonato.");return;}
                arr("events").put(s); save(); render();
            }).show();
    }

    Spinner eventPicker(LinearLayout box) {
        Spinner sp=new Spinner(this);
        ArrayList<String> names=new ArrayList<>();
        for(int i=0;i<arr("events").length();i++) names.add(arr("events").optString(i));
        ArrayAdapter<String> ad=new ArrayAdapter<>(this,android.R.layout.simple_spinner_dropdown_item,names);
        sp.setAdapter(ad); box.addView(sp); return sp;
    }
    EditText field(String hint) {
        EditText e=new EditText(this); e.setSingleLine(true); e.setTextColor(WHITE);
        e.setHintTextColor(MUTED); e.setHint(hint); e.setTextSize(14);
        e.setPadding(dp(12),dp(7),dp(12),dp(7)); e.setBackground(shape(0xff28263a,12));
        return e;
    }
    void teams() {
        pageTitle("Equipes","Gerencie os times que disputam seus campeonatos.");
        LinearLayout add=card(0xff1c2638);
        add.addView(bold("🛡  CADASTRO DE EQUIPES",11,CYAN));
        gap(add,5); add.addView(txt("Monte a lista de participantes da sua arena.",12,MUTED));
        gap(add,10); add.addView(action("＋  CADASTRAR EQUIPE",0xff176c83,WHITE,()->newTeam()));
        marginAdd(body,add,18);
        section(body,"Times cadastrados",arr("teams").length()+" EQUIPES");
        if(arr("teams").length()==0) body.addView(txt("Nenhuma equipe cadastrada. Crie um campeonato primeiro.",12,MUTED));
        for(int i=0;i<arr("teams").length();i++) {
            JSONObject t=arr("teams").optJSONObject(i);
            LinearLayout c=card(SURFACE); LinearLayout r=row();
            TextView avatar=bold("⚡",20,CYAN); avatar.setGravity(Gravity.CENTER);
            avatar.setBackground(shape(0xff183442,13));
            r.addView(avatar,new LinearLayout.LayoutParams(dp(42),dp(42)));
            LinearLayout info=column(); info.setPadding(dp(11),0,0,0);
            info.addView(bold(t.optString("name"),15,WHITE));
            info.addView(txt(t.optString("event"),11,MUTED));
            r.addView(info,new LinearLayout.LayoutParams(0,-2,1));
            TextView tag=bold("TIME",9,CYAN); tag.setPadding(dp(8),dp(5),dp(8),dp(5)); tag.setBackground(shape(0xff17313a,20)); r.addView(tag);
            c.addView(r); marginAdd(body,c,9);
        }
    }
    void newTeam() {
        LinearLayout form=column(); Spinner ev=eventPicker(form);
        gap(form,10); EditText name=field("Nome da equipe"); form.addView(name);
        new AlertDialog.Builder(this).setTitle("Cadastrar equipe").setView(form)
            .setNegativeButton("Cancelar",null).setPositiveButton("Salvar",(d,w)->{
                if(ev.getSelectedItem()==null||name.getText().toString().trim().isEmpty()) {
                    message("Crie um campeonato e informe o nome da equipe."); return;
                }
                JSONObject o=new JSONObject();
                try {o.put("event",ev.getSelectedItem().toString());o.put("name",name.getText().toString().trim());}
                catch(Exception ignored){}
                arr("teams").put(o); save(); render();
            }).show();
    }

    void results() {
        pageTitle("Central de partidas","Lance resultados e acompanhe o desempenho dos times.");
        LinearLayout score=card(0xff20203a);
        score.addView(bold("⚡  SISTEMA DE PONTUAÇÃO",11,GOLD));
        gap(score,5);
        score.addView(txt("1 ponto por abate  •  1º lugar: 12 pts  •  2º: 9 pts  •  3º: 8 pts",12,WHITE));
        marginAdd(body,score,14);
        LinearLayout add=card(0xff281d3d);
        add.addView(bold("REGISTRAR NOVA PARTIDA",14,WHITE));
        add.addView(txt("Informe campeonato, equipe, colocação e abates.",11,MUTED));
        gap(add,9); add.addView(action("＋  LANÇAR RESULTADO",PURPLE,WHITE,()->newResult()));
        marginAdd(body,add,18);
        section(body,"Histórico de resultados",arr("results").length()+" REGISTROS");
        if(arr("results").length()==0) body.addView(txt("Os resultados lançados aparecerão aqui.",12,MUTED));
        for(int i=arr("results").length()-1;i>=0;i--) resultCard(arr("results").optJSONObject(i));
    }
    void resultCard(JSONObject x) {
        LinearLayout c=card(SURFACE); LinearLayout r=row();
        TextView icon=bold("🎮",20,PINK); icon.setGravity(Gravity.CENTER);
        icon.setBackground(shape(0xff392034,12));
        r.addView(icon,new LinearLayout.LayoutParams(dp(42),dp(42)));
        LinearLayout info=column(); info.setPadding(dp(10),0,0,0);
        info.addView(bold(x.optString("name"),14,WHITE));
        info.addView(txt(x.optString("event")+"  •  Partida "+x.optInt("round"),10,MUTED));
        r.addView(info,new LinearLayout.LayoutParams(0,-2,1));
        LinearLayout score=column(); score.setGravity(Gravity.CENTER);
        score.addView(bold((x.optInt("kills")+placement(x.optInt("place")))+" pts",15,GOLD));
        score.addView(txt(x.optInt("kills")+" abates",10,MUTED)); r.addView(score);
        c.addView(r); marginAdd(body,c,8);
    }
    void newResult() {
        LinearLayout form=column(); Spinner ev=eventPicker(form);
        Spinner team=new Spinner(this); form.addView(team);
        Runnable refresh=()->{
            ArrayList<String> names=new ArrayList<>();
            if(ev.getSelectedItem()!=null) for(int i=0;i<arr("teams").length();i++) {
                JSONObject t=arr("teams").optJSONObject(i);
                if(t.optString("event").equals(ev.getSelectedItem().toString())) names.add(t.optString("name"));
            }
            team.setAdapter(new ArrayAdapter<>(this,android.R.layout.simple_spinner_dropdown_item,names));
        };
        ev.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener(){
            public void onNothingSelected(AdapterView<?> a){}
            public void onItemSelected(AdapterView<?> a,View v,int p,long id){refresh.run();}
        });
        refresh.run(); gap(form,8);
        EditText round=field("Número da partida"), place=field("Colocação (1 a 48)"), kills=field("Quantidade de abates");
        for(EditText e:new EditText[]{round,place,kills}) { e.setInputType(2); form.addView(e); gap(form,7); }
        new AlertDialog.Builder(this).setTitle("Registrar resultado").setView(form)
            .setNegativeButton("Cancelar",null).setPositiveButton("Salvar",(d,w)->{
                try {
                    int p=Integer.parseInt(place.getText().toString());
                    int k=Integer.parseInt(kills.getText().toString());
                    int r=Integer.parseInt(round.getText().toString());
                    if(p<1||p>48||k<0||r<1||ev.getSelectedItem()==null||team.getSelectedItem()==null) throw new Exception();
                    String event=ev.getSelectedItem().toString(), name=team.getSelectedItem().toString();
                    for(int i=0;i<arr("results").length();i++) {
                        JSONObject old=arr("results").optJSONObject(i);
                        if(old.optString("event").equals(event)&&old.optString("name").equals(name)&&old.optInt("round")==r) {
                            message("Resultado já registrado para essa equipe e partida."); return;
                        }
                    }
                    JSONObject x=new JSONObject(); x.put("event",event); x.put("name",name);
                    x.put("round",r); x.put("place",p); x.put("kills",k);
                    arr("results").put(x); save(); render();
                } catch(Exception e) { message("Confira os campos e tente novamente."); }
            }).show();
    }
    int placement(int p) {
        int[] pts={12,9,8,7,6,5,4,3,2,1};
        return (p>=1&&p<=10)?pts[p-1]:0;
    }

    Map<String,int[]> rankingData(String event) {
        Map<String,int[]> map=new HashMap<>();
        for(int i=0;i<arr("teams").length();i++) {
            JSONObject t=arr("teams").optJSONObject(i);
            if(t.optString("event").equals(event)) map.put(t.optString("name"),new int[3]);
        }
        for(int i=0;i<arr("results").length();i++) {
            JSONObject x=arr("results").optJSONObject(i);
            if(!x.optString("event").equals(event)) continue;
            int[] s=map.get(x.optString("name")); if(s==null) continue;
            int k=x.optInt("kills"); s[0]+=k+placement(x.optInt("place")); s[1]+=k;
            if(x.optInt("place")==1) s[2]++;
        }
        return map;
    }
    List<String> sortedNames(Map<String,int[]> map) {
        List<String> names=new ArrayList<>(map.keySet());
        Collections.sort(names,(a,b)->{
            int[] x=map.get(a),y=map.get(b);
            for(int j=0;j<3;j++) if(x[j]!=y[j]) return Integer.compare(y[j],x[j]);
            return a.compareToIgnoreCase(b);
        });
        return names;
    }
    void ranking() {
        pageTitle("Ranking geral","Acompanhe quem está dominando a competição.");
        if(arr("events").length()==0) {
            LinearLayout c=card(SURFACE); c.addView(bold("Ainda sem classificação",17,WHITE));
            c.addView(txt("Crie um campeonato, cadastre equipes e lance os resultados.",12,MUTED)); marginAdd(body,c,10); return;
        }
        LinearLayout pick=card(SURFACE); pick.addView(bold("CAMPEONATO",10,MUTED));
        Spinner ev=eventPicker(pick); marginAdd(body,pick,14);
        LinearLayout out=column(); body.addView(out);
        Runnable paint=()->{
            out.removeAllViews();
            if(ev.getSelectedItem()==null) return;
            Map<String,int[]> map=rankingData(ev.getSelectedItem().toString());
            List<String> names=sortedNames(map);
            if(names.size()==0) {out.addView(txt("Cadastre equipes e lance resultados para montar o ranking.",12,MUTED));return;}
            section(out,"Pódio dos campeões",names.size()+" EQUIPES");
            LinearLayout podium=row();
            int[] order=names.size()>=3?new int[]{1,0,2}:names.size()==2?new int[]{1,0}:new int[]{0};
            for(int idx:order) if(idx<names.size()) {
                String name=names.get(idx); int[] stats=map.get(name);
                int color=idx==0?0xff4b3820:idx==1?0xff303148:0xff3c2937;
                LinearLayout c=card(color); c.setGravity(Gravity.CENTER);
                c.addView(bold(idx==0?"👑":idx==1?"🥈":"🥉",25,WHITE));
                c.addView(bold(name,12,WHITE));
                c.addView(bold(stats[0]+" pts",16,idx==0?GOLD:WHITE));
                c.addView(txt((idx+1)+"º lugar",9,MUTED));
                LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,-2,1);
                p.setMargins(dp(2),0,dp(2),0); podium.addView(c,p);
            }
            marginAdd(out,podium,17);
            section(out,"Classificação completa",null);
            for(int i=0;i<names.size();i++) {
                String name=names.get(i); int[] s=map.get(name);
                LinearLayout c=card(SURFACE); LinearLayout r=row();
                TextView pos=bold(String.format(Locale.getDefault(),"%02d",i+1),18,i==0?GOLD:CYAN);
                pos.setGravity(Gravity.CENTER); pos.setBackground(shape(0xff2a2940,11));
                r.addView(pos,new LinearLayout.LayoutParams(dp(43),dp(43)));
                LinearLayout info=column(); info.setPadding(dp(10),0,0,0);
                info.addView(bold(name,14,WHITE));
                info.addView(txt(s[1]+" abates  •  "+s[2]+" Booyahs",10,MUTED));
                r.addView(info,new LinearLayout.LayoutParams(0,-2,1));
                r.addView(bold(s[0]+" pts",15,GOLD));
                c.addView(r); marginAdd(out,c,8);
            }
        };
        ev.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener(){
            public void onNothingSelected(AdapterView<?> a){}
            public void onItemSelected(AdapterView<?> a,View v,int p,long id){paint.run();}
        });
        paint.run();
    }

    void more() {
        pageTitle("Mais opções","Ferramentas para administrar sua arena.");
        String[][] items={{"📅","Agenda","Organize as próximas partidas."},{"💰","Premiações","Cadastre valores e prêmios."},
            {"📜","Regras","Consulte o regulamento."},{"👤","Perfil","Dados do organizador."},
            {"⚙️","Configurações","Preferências do aplicativo."},{"📊","Estatísticas","Resumo da competição."}};
        for(int i=0;i<items.length;i+=2) {
            LinearLayout r=row();
            for(int j=i;j<Math.min(i+2,items.length);j++) {
                final String key=items[j][1];
                LinearLayout c=card(SURFACE);
                TextView ic=bold(items[j][0],25,key.equals("Premiações")?GOLD:CYAN); c.addView(ic);
                gap(c,5); c.addView(bold(key,15,WHITE)); c.addView(txt(items[j][2],10,MUTED));
                c.setOnClickListener(v->{morePage=key;render();});
                LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,dp(125),1);
                p.setMargins(dp(3),0,dp(3),dp(8)); r.addView(c,p);
            }
            body.addView(r);
        }
    }
    void renderMorePage() {
        LinearLayout back=row();
        TextView b=bold("‹  VOLTAR",12,CYAN); b.setPadding(dp(2),dp(7),dp(2),dp(10));
        b.setOnClickListener(v->{morePage="";render();}); back.addView(b); body.addView(back);
        if(morePage.equals("Agenda")) agenda();
        else if(morePage.equals("Premiações")) prizes();
        else if(morePage.equals("Regras")) rules();
        else if(morePage.equals("Perfil")) profile();
        else if(morePage.equals("Configurações")) settings();
        else if(morePage.equals("Estatísticas")) statistics();
    }
    void agenda() {
        pageTitle("Agenda","Datas importantes da sua competição.");
        LinearLayout c=card(0xff20203a); c.addView(bold("📅  PLANEJAMENTO DA ARENA",14,CYAN));
        c.addView(txt("Organize horários de partidas, inscrições e finais.",11,MUTED));
        gap(c,10); c.addView(action("＋  ADICIONAR COMPROMISSO",PURPLE,WHITE,()->newSchedule()));
        marginAdd(body,c,14);
        section(body,"Próximos compromissos",arr("schedule").length()+" ITENS");
        for(int i=arr("schedule").length()-1;i>=0;i--) {
            JSONObject x=arr("schedule").optJSONObject(i);
            LinearLayout item=card(SURFACE); item.addView(bold(x.optString("title"),15,WHITE));
            item.addView(txt(x.optString("date")+"  •  "+x.optString("event"),11,MUTED)); marginAdd(body,item,8);
        }
        if(arr("schedule").length()==0) body.addView(txt("Sua agenda ainda está vazia.",12,MUTED));
    }
    void newSchedule() {
        LinearLayout f=column(); EditText title=field("Nome do compromisso"), date=field("Data e horário (ex.: 20/01 às 19h)");
        f.addView(title); gap(f,8); f.addView(date);
        new AlertDialog.Builder(this).setTitle("Novo compromisso").setView(f).setNegativeButton("Cancelar",null)
            .setPositiveButton("Salvar",(d,w)->{
                if(title.getText().toString().trim().isEmpty()||date.getText().toString().trim().isEmpty()){message("Preencha o nome e a data.");return;}
                JSONObject x=new JSONObject(); try{x.put("title",title.getText().toString().trim());x.put("date",date.getText().toString().trim());x.put("event","FREIRE CUP");}catch(Exception ignored){}
                arr("schedule").put(x);save();render();
            }).show();
    }
    void prizes() {
        pageTitle("Premiações","Organize os prêmios de cada campeonato.");
        LinearLayout c=card(0xff30233c); c.addView(bold("💰  PREMIAÇÃO EM DESTAQUE",14,GOLD));
        c.addView(txt("Defina os valores e mantenha tudo organizado para os participantes.",11,MUTED));
        gap(c,10); c.addView(action("＋  CADASTRAR PREMIAÇÃO",0xffa75a27,WHITE,()->newPrize()));
        marginAdd(body,c,15);
        section(body,"Premiações cadastradas",arr("prizes").length()+" ITENS");
        for(int i=arr("prizes").length()-1;i>=0;i--) {
            JSONObject x=arr("prizes").optJSONObject(i); LinearLayout item=card(SURFACE); LinearLayout r=row();
            TextView ic=bold("🏆",22,GOLD); r.addView(ic);
            LinearLayout info=column(); info.setPadding(dp(10),0,0,0); info.addView(bold(x.optString("event"),14,WHITE));
            info.addView(txt(x.optString("notes"),10,MUTED)); r.addView(info,new LinearLayout.LayoutParams(0,-2,1));
            r.addView(bold(x.optString("amount"),16,GOLD)); item.addView(r); marginAdd(body,item,8);
        }
        if(arr("prizes").length()==0) body.addView(txt("Nenhuma premiação cadastrada.",12,MUTED));
    }
    void newPrize() {
        LinearLayout f=column(); Spinner ev=eventPicker(f); gap(f,8);
        EditText amount=field("Valor total (ex.: R$ 500,00)"), notes=field("Distribuição (ex.: 1º R$ 300 / 2º R$ 200)");
        f.addView(amount); gap(f,8); f.addView(notes);
        new AlertDialog.Builder(this).setTitle("Cadastrar premiação").setView(f).setNegativeButton("Cancelar",null)
            .setPositiveButton("Salvar",(d,w)->{
                if(ev.getSelectedItem()==null||amount.getText().toString().trim().isEmpty()){message("Selecione um campeonato e informe o valor.");return;}
                JSONObject x=new JSONObject(); try{x.put("event",ev.getSelectedItem().toString());x.put("amount",amount.getText().toString().trim());x.put("notes",notes.getText().toString().trim());}catch(Exception ignored){}
                arr("prizes").put(x);save();render();
            }).show();
    }
    void rules() {
        pageTitle("Regulamento","Regras oficiais e orientações dos campeonatos.");
        String rules=data.optString("rules","• Respeite todos os participantes e organizadores.\\n\\n• É proibido utilizar programas ou vantagens indevidas.\\n\\n• Os resultados devem ser enviados corretamente após cada partida.\\n\\n• A organização é responsável por validar a classificação.\\n\\n• Casos não previstos serão avaliados pela administração da FREIRE CUP.");
        LinearLayout c=card(SURFACE); c.addView(bold("📜  REGRAS DA ARENA",14,GOLD));
        TextView content=txt(rules,13,WHITE); content.setPadding(dp(2),dp(12),dp(2),dp(12)); c.addView(content);
        c.addView(action("✎  EDITAR REGULAMENTO",PURPLE,WHITE,()->editRules())); marginAdd(body,c,12);
    }
    void editRules() {
        EditText e=new EditText(this); e.setText(data.optString("rules","Regras oficiais da FREIRE CUP")); e.setTextColor(WHITE);
        e.setHintTextColor(MUTED); e.setMinLines(7); e.setGravity(Gravity.TOP); e.setPadding(dp(12),dp(10),dp(12),dp(10)); e.setBackground(shape(0xff28263a,12));
        new AlertDialog.Builder(this).setTitle("Editar regulamento").setView(e).setNegativeButton("Cancelar",null)
            .setPositiveButton("Salvar",(d,w)->{try{data.put("rules",e.getText().toString());}catch(Exception ignored){} save();render();}).show();
    }
    void profile() {
        pageTitle("Perfil do organizador","Personalize os dados exibidos na sua arena.");
        LinearLayout c=card(SURFACE); TextView avatar=bold("FC",28,WHITE); avatar.setGravity(Gravity.CENTER);
        avatar.setBackground(gradient(new int[]{PURPLE,PINK},45));
        LinearLayout.LayoutParams ap=new LinearLayout.LayoutParams(dp(68),dp(68)); c.addView(avatar,ap);
        gap(c,8); EditText name=field("Nome do organizador"); name.setText(data.optString("organizer",""));
        EditText nick=field("Apelido / nome da arena"); nick.setText(data.optString("nickname",""));
        c.addView(name); gap(c,8); c.addView(nick); gap(c,12);
        c.addView(action("SALVAR PERFIL",PURPLE,WHITE,()->{
            try{data.put("organizer",name.getText().toString().trim());data.put("nickname",nick.getText().toString().trim());}catch(Exception ignored){}
            save();message("Perfil salvo com sucesso.");
        })); marginAdd(body,c,10);
    }
    void settings() {
        pageTitle("Configurações","Informações e preferências do aplicativo.");
        LinearLayout c=card(SURFACE);
        c.addView(bold("FREIRE CUP  •  ARENA",18,GOLD));
        c.addView(txt("Versão 5.0  •  Aplicativo do organizador",12,MUTED));
        gap(c,12); c.addView(bold("SEUS DADOS",12,CYAN));
        c.addView(txt("Campeonatos, equipes, resultados, agenda, premiações e perfil ficam salvos neste aparelho.",12,WHITE));
        gap(c,12); c.addView(txt("Dica: não desinstale o aplicativo para preservar os dados locais.",11,MUTED));
        marginAdd(body,c,10);
    }
    void statistics() {
        pageTitle("Estatísticas","Visão geral dos dados cadastrados na FREIRE CUP.");
        statCards();
        LinearLayout c=card(SURFACE);
        c.addView(bold("DESEMPENHO DA ARENA",14,WHITE));
        gap(c,8);
        c.addView(txt("Equipes por campeonato, partidas lançadas e premiações cadastradas.",12,MUTED));
        for(int i=0;i<arr("events").length();i++) {
            String e=arr("events").optString(i);
            c.addView(bold(e,13,WHITE));
            c.addView(txt(teamCount(e)+" equipes  •  "+resultCount(e)+" partidas",11,CYAN));
        }
        marginAdd(body,c,10);
    }
    void message(String s) { Toast.makeText(this,s,Toast.LENGTH_LONG).show(); }
}
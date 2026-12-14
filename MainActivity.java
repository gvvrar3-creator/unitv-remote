package br.com.eter.unitv;

import android.app.Activity;
import android.os.Bundle;
import android.hardware.ConsumerIrManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.content.res.ColorStateList;
import android.view.Gravity;
import android.view.View;
import android.view.HapticFeedbackConstants;
import android.widget.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends Activity {
    private final int BG=0xff101823, PANEL=0xff192635, KEY=0xff26384a, INK=0xfff1f6fc, MUTED=0xff9aafc2, ACCENT=0xff66e5c4;
    private ConsumerIrManager ir;
    private TextView status;
    private boolean ready;
    private volatile boolean busy;
    private final ExecutorService worker=Executors.newSingleThreadExecutor();
    private int d(float n){ return Math.round(n*getResources().getDisplayMetrics().density); }
    private GradientDrawable shape(int color,int radius){ GradientDrawable g=new GradientDrawable();g.setColor(color);g.setCornerRadius(d(radius));return g; }
    private TextView text(String s,int size,int color,boolean bold){ TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);t.setGravity(Gravity.CENTER);if(bold)t.setTypeface(Typeface.create("sans-serif-medium",Typeface.NORMAL));return t; }
    private LinearLayout column(){LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.VERTICAL);return l;}
    private LinearLayout row(){LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.HORIZONTAL);l.setGravity(Gravity.CENTER);return l;}
    private void gap(LinearLayout l,int h){View v=new View(this);l.addView(v,new LinearLayout.LayoutParams(1,d(h)));}
    private void add(LinearLayout l,View v,int h){l.addView(v,new LinearLayout.LayoutParams(-1,h<0?h:d(h)));}
    private void cell(LinearLayout l,View v,int h){LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,d(h),1);p.setMargins(d(5),d(4),d(5),d(4));l.addView(v,p);}
    private View button(String label,String name,String code,int bg,int fg,int radius){
        TextView b=text(label, label.length()>6?16:25,fg,true);
        b.setContentDescription(name);b.setClickable(true);b.setFocusable(true);
        b.setBackground(new RippleDrawable(ColorStateList.valueOf(0x44ffffff),shape(bg,radius),null));
        b.setOnClickListener(v->{v.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);send(name,code);});
        return b;
    }
    private void keys(LinearLayout root,View a,View b,int h){LinearLayout r=row();cell(r,a,h);cell(r,b,h);add(root,r,-2);}
    private void nav(LinearLayout root,View a,View b,View c){LinearLayout r=row();cell(r,a,69);cell(r,b,69);cell(r,c,69);add(root,r,-2);}
    @Override public void onCreate(Bundle state){
        super.onCreate(state);
        getWindow().setStatusBarColor(BG);getWindow().setNavigationBarColor(BG);
        ir=(ConsumerIrManager)getSystemService(CONSUMER_IR_SERVICE);
        try{ready=ir!=null&&ir.hasIrEmitter();}catch(Exception e){ready=false;}
        ScrollView scroll=new ScrollView(this);scroll.setFillViewport(true);scroll.setBackgroundColor(BG);
        LinearLayout outer=column();outer.setGravity(Gravity.CENTER_HORIZONTAL);outer.setPadding(d(20),d(16),d(20),d(20));scroll.addView(outer);
        LinearLayout root=column();int w=getResources().getDisplayMetrics().widthPixels-d(40);outer.addView(root,new LinearLayout.LayoutParams(Math.min(w,d(440)),-2));
        TextView brand=text("U N I T V   /   S 1",13,ACCENT,true);add(root,brand,24);
        add(root,text("Controle remoto",30,INK,true),48);
        status=text(ready?"●  Infravermelho disponível":"●  Emissor IR não encontrado",13,ready?ACCENT:0xffff777d,false);status.setBackground(shape(PANEL,14));add(root,status,40);
        gap(root,16);
        keys(root,button("⏻  Power","Power","00FFC03F",0xff723a47,0xffffe6e9,20),button("Mute","Mute","00FF10EF",KEY,INK,20),66);
        gap(root,12);
        LinearLayout pad=column();pad.setPadding(d(8),d(8),d(8),d(8));pad.setBackground(shape(PANEL,32));
        nav(pad,new View(this),button("↑","Cima","00FF629D",KEY,INK,24),new View(this));
        nav(pad,button("←","Esquerda","00FFE21D",KEY,INK,24),button("OK","Enter","00FFAA55",ACCENT,BG,28),button("→","Direita","00FFA857",KEY,INK,24));
        nav(pad,new View(this),button("↓","Baixo","00FF6897",KEY,INK,24),new View(this));add(root,pad,-2);
        gap(root,12);
        keys(root,button("↶ Voltar","Voltar","00FF02FD",KEY,INK,18),button("Mouse","Mouse","00FF12ED",KEY,INK,18),60);
        gap(root,12);add(root,text("V O L U M E",12,MUTED,true),24);
        keys(root,button("−","Volume menos","00FFB04F",KEY,INK,20),button("+","Volume mais","00FF08F7",KEY,INK,20),64);
        gap(root,10);add(root,text("IR 38 kHz  •  Offline  •  v1.0",12,MUTED,false),28);
        setContentView(scroll);
    }
    static int[] nec(String hex){
        long v=Long.parseLong(hex,16);int[] p=new int[67];p[0]=9000;p[1]=4500;
        for(int i=0;i<32;i++){p[2+i*2]=560;p[3+i*2]=((v>>>(31-i))&1)==1?1690:560;}p[66]=560;return p;
    }
    private void send(String name,String code){
        if(!ready){status.setText("Emissor infravermelho indisponível");return;}
        if(busy)return;busy=true;status.setText("Enviando: "+name);
        worker.execute(()->{try{ir.transmit(38000,nec(code));runOnUiThread(()->status.setText("●  Enviado: "+name));}catch(Exception e){runOnUiThread(()->status.setText("Falha na transmissão IR"));}finally{busy=false;}});
    }
    @Override protected void onDestroy(){worker.shutdown();super.onDestroy();}
}

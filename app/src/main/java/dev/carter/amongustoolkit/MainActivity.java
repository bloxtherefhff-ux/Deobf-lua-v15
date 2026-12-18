package dev.carter.amongustoolkit;
import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.View;
import android.widget.*;
public class MainActivity extends Activity {
    private TextView result;
    private final int bg=0xff0a0a0e, panel=0xff191116, accent=0xffff4155;
    public void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().setStatusBarColor(bg); getWindow().setNavigationBarColor(bg);
        ScrollView scroll=new ScrollView(this);
        LinearLayout root=new LinearLayout(this); root.setOrientation(1); root.setPadding(40,48,40,40); root.setBackgroundColor(bg); scroll.addView(root);
        addText(root,"AMONGUS TOOLKIT",25,accent,true);
        addText(root,"ANDROID • ROOT DIAGNOSTICS • COSMETIC PREVIEW",11,0xffaaaaaa,false);
        addCard(root,"GAME DETECTION","Check whether the official Among Us app is installed.","CHECK GAME",v->show("Among Us: "+(GameDetector.isInstalled(this)?"installed":"not detected")+"\nPackage: com.innersloth.spacemafia"));
        addCard(root,"ROOT DIAGNOSTICS","Read-only root access and KernelSU path check.","CHECK ROOT",v->show(RootDiagnostics.check()));
        addCard(root,"COSMETIC PREVIEW","Local color swatches only. No game files or online matches are changed.","PREVIEW INFO",v->show("Preview-only feature. These colors do not unlock or apply in-game cosmetics."));
        addText(root,"CREWMATE COLOR SWATCHES",16,Color.WHITE,true);
        LinearLayout colors=new LinearLayout(this);
        int[] palette={0xffe53935,0xff1e88e5,0xff43a047,0xffffc107,0xff8e24aa,0xffeeeeee};
        for(int c:palette){ View s=new View(this); s.setBackgroundColor(c); LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,48,1); p.setMargins(3,8,3,8); colors.addView(s,p); }
        root.addView(colors);
        result=addText(root,"STATUS: READY",13,0xffcccccc,false);
        setContentView(scroll);
    }
    private void addCard(LinearLayout root,String title,String desc,String label,View.OnClickListener click){
        LinearLayout box=new LinearLayout(this); box.setOrientation(1); box.setPadding(28,24,28,24); box.setBackgroundColor(panel);
        LinearLayout.LayoutParams bp=new LinearLayout.LayoutParams(-1,-2); bp.setMargins(0,22,0,0); root.addView(box,bp);
        addText(box,title,16,accent,true); addText(box,desc,13,0xffcccccc,false);
        Button button=new Button(this); button.setText(label); button.setTextColor(Color.WHITE); button.setBackgroundTintList(android.content.res.ColorStateList.valueOf(0xff8f2034)); button.setOnClickListener(click); box.addView(button);
    }
    private TextView addText(LinearLayout parent,String value,int size,int color,boolean bold){
        TextView t=new TextView(this); t.setText(value); t.setTextSize(size); t.setTextColor(color); if(bold)t.setTypeface(Typeface.DEFAULT,Typeface.BOLD);
        LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2); p.setMargins(0,0,0,10); parent.addView(t,p); return t;
    }
    private void show(String value){ result.setText("STATUS: RESULT\n"+value); }
}
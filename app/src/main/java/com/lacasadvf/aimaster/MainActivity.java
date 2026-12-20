package com.lacasadvf.aimaster;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

public class MainActivity extends Activity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER_HORIZONTAL);
        root.setPadding(28, 48, 28, 28);
        root.setBackgroundColor(0xFF101820);

        TextView title = new TextView(this);
        title.setText("AI MASTER");
        title.setTextColor(0xFFFFFFFF);
        title.setTextSize(30);
        title.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        title.setGravity(Gravity.CENTER);
        root.addView(title, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        TextView status = new TextView(this);
        status.setText("Prototype 0.1.0\\n\\nYour assistant foundation is installed.\\n\\nNext: add the floating control, then request screen-capture and accessibility permissions with clear user consent.");
        status.setTextColor(0xFFE2E8F0);
        status.setTextSize(16);
        status.setGravity(Gravity.CENTER);
        status.setPadding(8, 32, 8, 32);
        root.addView(status, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        Button info = new Button(this);
        info.setText("About this prototype");
        info.setOnClickListener(v -> status.setText(
                "AI MASTER is an early prototype. It does not control games yet.\\n\\nScreen capture and touch automation will require explicit Android permissions and will include a visible stop control."));
        root.addView(info, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        setContentView(root);
    }
}

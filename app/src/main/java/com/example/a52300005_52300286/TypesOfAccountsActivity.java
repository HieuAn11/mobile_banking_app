package com.example.a52300005_52300286;

import android.graphics.Color;
import android.os.Bundle;
import android.widget.FrameLayout;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;

public class TypesOfAccountsActivity extends AppCompatActivity {

    TextView tabChecking, tabSaving, tabMortgage;
    FrameLayout accFrame;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_types_of_accounts);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        tabChecking = findViewById(R.id.tvChecking);
        tabSaving = findViewById(R.id.tvSaving);
        tabMortgage = findViewById(R.id.tvMortgage);
        accFrame = findViewById(R.id.accountFrame);

        // Mở mặc định tab "Thanh toan"
        replaceFragment(new CheckingFragment());
        highlightTab(tabChecking);
    }
    private void replaceFragment(Fragment fragment) {
        FragmentTransaction transaction = getSupportFragmentManager().beginTransaction();
        transaction.setCustomAnimations(android.R.anim.fade_in, android.R.anim.fade_out);
        transaction.replace(R.id.accountFrame, fragment);
        transaction.commit();
    }

    private void highlightTab(TextView selectedTab) {
        TextView[] allTabs = {tabChecking, tabSaving, tabMortgage};
        for (TextView tab : allTabs) {
            if (tab == selectedTab) {
                tab.setBackgroundResource(R.drawable.tab_bg_active);
                tab.setTextColor(Color.WHITE);
            } else {
                tab.setBackgroundResource(R.drawable.tab_bg_inactive);
                tab.setTextColor(Color.parseColor("#AAAAAA"));
            }
        }
    }
}
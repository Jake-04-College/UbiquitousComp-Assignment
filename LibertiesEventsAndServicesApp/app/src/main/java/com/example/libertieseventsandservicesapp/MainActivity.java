package com.example.libertieseventsandservicesapp;

import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.libertieseventsandservicesapp.data.FirebaseLogic;
import com.example.libertieseventsandservicesapp.ui.login.LoginFragment;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class MainActivity extends AppCompatActivity {
    private FrameLayout contentContainer;
    private BottomNavigationView navigation;
    private FirebaseLogic firebaseLogic;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        firebaseLogic = FirebaseLogic.getInstance();

        View root = findViewById(R.id.main);
        ViewCompat.setOnApplyWindowInsetsListener(root, (view, windowInsets) -> {
            Insets bars = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars());
            view.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return windowInsets;
        });

        contentContainer = findViewById(R.id.content_container);
        navigation = findViewById(R.id.bottom_navigation);
        navigation.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_home) {
                showTextPage("Home");
            } else if (id == R.id.nav_events) {
                showTextPage("Events");
            } else if (id == R.id.nav_services) {
                showTextPage("Services");
            } else if (id == R.id.nav_profile) {
                showProfileOrLogin();
            } else {
                return false;
            }
            return true;
        });
        showTextPage("Home");
    }

    private void showProfileOrLogin() {
        if (firebaseLogic.isLoggedIn()) {
            showProfilePage(null);
        } else {
            showLoginPage();
        }
    }

    public void onLoginSucceeded(String displayName) {
        showProfilePage(displayName);
        if (navigation != null) {
            navigation.setSelectedItemId(R.id.nav_profile);
        }
    }

    private void showProfilePage(String displayName) {
        String message = (displayName == null || displayName.trim().isEmpty())
                ? "Your profile" : "Welcome, " + displayName;
        clearContent();

        LinearLayout profile = new LinearLayout(this);
        profile.setOrientation(LinearLayout.VERTICAL);
        profile.setGravity(Gravity.CENTER);

        TextView title = new TextView(this);
        title.setGravity(Gravity.CENTER);
        title.setTextSize(24);
        title.setText(message);
        profile.addView(title, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT));

        Button logoutButton = new Button(this);
        logoutButton.setText(R.string.logout);
        LinearLayout.LayoutParams buttonParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        buttonParams.topMargin = (int) (16 * getResources().getDisplayMetrics().density);
        profile.addView(logoutButton, buttonParams);

        logoutButton.setOnClickListener(v -> {
            firebaseLogic.logout();
            getSupportFragmentManager().popBackStackImmediate(null,
                    androidx.fragment.app.FragmentManager.POP_BACK_STACK_INCLUSIVE);
            showLoginPage();
        });

        contentContainer.addView(profile, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT));
    }

    private void showTextPage(String text) {
        clearContent();
        TextView title = new TextView(this);
        title.setGravity(Gravity.CENTER);
        title.setTextSize(24);
        title.setText(text);
        contentContainer.addView(title, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT));
    }

    private void showLoginPage() {
        clearContent();
        getSupportFragmentManager().beginTransaction()
                .replace(R.id.content_container, new LoginFragment())
                .commit();
    }

    private void clearContent() {
        androidx.fragment.app.Fragment currentFragment = getSupportFragmentManager()
                .findFragmentById(R.id.content_container);
        if (currentFragment != null) {
            getSupportFragmentManager().beginTransaction().remove(currentFragment).commit();
        }
        contentContainer.removeAllViews();
    }
}

package ensaf.calculatrice;
import android.os.Bundle; import android.content.*; import android.graphics.*; import android.view.*; import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import com.google.android.material.navigation.NavigationView;
import java.math.*;

public class MainActivity extends AppCompatActivity {
    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_main);
        statusBar(this, 0xFFF3F6FB, true);
        EditText login = findViewById(R.id.et_login);
        EditText password = findViewById(R.id.et_password);
        TextView message = findViewById(R.id.tv_message);
        findViewById(R.id.btnvalider).setOnClickListener(v -> {
            String name = login.getText().toString().trim();
            String code = password.getText().toString();
            if (name.isEmpty()) {
                message.setText("Entrez votre nom");
            } else if (!code.matches("\\d{8,}")) {
                message.setText("Le code doit contenir au moins 8 chiffres");
            } else {
                Toast.makeText(this, "Bonjour " + name + " !", Toast.LENGTH_SHORT).show();
                startActivity(new Intent(this, StandardActivity.class));
                finish();
            }
        });
    }

    private static void statusBar(AppCompatActivity a, int color, boolean darkIcons) {
        Window w = a.getWindow();
        w.setStatusBarColor(color);
        new androidx.core.view.WindowInsetsControllerCompat(w, w.getDecorView())
                .setAppearanceLightStatusBars(darkIcons);
    }

    static void setupMenu(AppCompatActivity a, int current) {
        DrawerLayout drawer = a.findViewById(R.id.drawer_layout);
        a.findViewById(R.id.btn_menu).setOnClickListener(v -> drawer.openDrawer(GravityCompat.START));
        NavigationView nav = a.findViewById(R.id.navigation_view);
        android.graphics.drawable.StateListDrawable selection = new android.graphics.drawable.StateListDrawable();
        selection.addState(new int[]{android.R.attr.state_checked},
                new android.graphics.drawable.ColorDrawable(0xFFDBEAFE));
        nav.setItemBackground(selection);
        nav.setCheckedItem(current);
        drawer.setStatusBarBackgroundColor(0xFF2563EB);
        statusBar(a, 0xFF2563EB, false);
        nav.setNavigationItemSelectedListener(item -> {
            drawer.closeDrawer(GravityCompat.START);
            int id = item.getItemId();
            if (id == current) return false;
            if (id == R.id.nav_logout) {
                a.startActivity(new Intent(a, MainActivity.class)
                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK));
                return false;
            }
            Class<?> target = id == R.id.nav_standard ? StandardActivity.class
                    : id == R.id.nav_scientific ? ScientificActivity.class
                    : id == R.id.nav_devises ? DevisesActivity.class : GraphActivity.class;
            a.startActivity(new Intent(a, target).addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT));
            return false;
        });
    }

    static String fmt(double v) {
        if (v == 0) return "0";
        BigDecimal n = BigDecimal.valueOf(v).round(new MathContext(12)).stripTrailingZeros();
        double m = Math.abs(v);
        return m >= 1e15 || m < 1e-9 ? n.toString() : n.toPlainString();
    }
}
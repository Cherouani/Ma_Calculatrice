package ensaf.calculatrice;
import android.os.Bundle; import android.content.*; import android.graphics.*; import android.view.*; import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.GravityCompat;

public class ScientificActivity extends AppCompatActivity {
    private TextView preview, result;
    private String expression = "";
    private boolean degrees = true;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_scientific);
        setupMenu();
        preview = findViewById(R.id.tv_expression);
        result = findViewById(R.id.tv_result);
        Button second = findViewById(R.id.btn_second);
        View page1 = findViewById(R.id.grid_page1), page2 = findViewById(R.id.grid_page2);
        second.setOnClickListener(v -> {
            boolean showSecond = page2.getVisibility() == View.GONE;
            page1.setVisibility(showSecond ? View.GONE : View.VISIBLE);
            page2.setVisibility(showSecond ? View.VISIBLE : View.GONE);
        });
        int[] ids = {R.id.btn_clear, R.id.btn_del, R.id.btn_percent, R.id.btn_divide, R.id.btn7,
                R.id.btn8, R.id.btn9, R.id.btn_multiply, R.id.btn4, R.id.btn5, R.id.btn6,
                R.id.btn_subtract, R.id.btn1, R.id.btn2, R.id.btn3, R.id.btn_add, R.id.btn_sign,
                R.id.btn0, R.id.btn_dot, R.id.btn_equal, R.id.btn_mode, R.id.btn_sqrt,
                R.id.btn_abs, R.id.btn_inverse, R.id.btn_power, R.id.btn_sin, R.id.btn_cos,
                R.id.btn_tan, R.id.btn_asin, R.id.btn_acos, R.id.btn_atan, R.id.btn_sinh,
                R.id.btn_cosh, R.id.btn_tanh, R.id.btn_ln, R.id.btn_log, R.id.btn_exp,
                R.id.btn_ten_power, R.id.btn_square, R.id.btn_pi, R.id.btn_e, R.id.btn_left,
                R.id.btn_right, R.id.btn_factorial};
        String[] keys = ("C ⌫ % ÷ 7 8 9 × 4 5 6 - 1 2 3 + ± 0 . = "
                + "DEG √ abs inv ^ sin cos tan asin acos atan sinh cosh tanh ln log exp ten x² π e ( ) !").split(" ");
        for (int i = 0; i < ids.length; i++) {
            String key = keys[i];
            findViewById(ids[i]).setOnClickListener(v -> press(key));
        }
    }
    private void setupMenu() {
        androidx.drawerlayout.widget.DrawerLayout drawer = findViewById(R.id.drawer_layout);
        com.google.android.material.navigation.NavigationView nav = findViewById(R.id.navigation_view);
        drawer.setStatusBarBackgroundColor(0xFF2563EB);
        findViewById(R.id.btn_menu).setOnClickListener(v -> drawer.openDrawer(GravityCompat.START));
        nav.setCheckedItem(R.id.nav_scientific);
        nav.setNavigationItemSelectedListener(item -> {
            drawer.closeDrawer(GravityCompat.START);
            int id = item.getItemId();
            if (id == R.id.nav_scientific) return true;
            Class<?> target = id == R.id.nav_standard ? StandardActivity.class
                    : id == R.id.nav_devises ? DevisesActivity.class
                    : id == R.id.nav_graph ? GraphActivity.class : MainActivity.class;
            Intent intent = new Intent(this, target);
            intent.addFlags(target == MainActivity.class
                    ? Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK
                    : Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
            startActivity(intent);
            return false;
        });
    }

    private static String fmt(double v) {
        if (v == 0) return "0";
        java.math.BigDecimal n = java.math.BigDecimal.valueOf(v)
                .round(new java.math.MathContext(12)).stripTrailingZeros();
        double m = Math.abs(v);
        return m >= 1e15 || m < 1e-9 ? n.toString() : n.toPlainString();
    }

    private boolean done;

    private void press(String k) {
        if (k.equals("DEG")) {
            degrees = !degrees;
            ((Button) findViewById(R.id.btn_mode)).setText(degrees ? "DEG" : "RAD");
            return;
        }

        if (done && !"+-×÷^%!)⌫=".contains(k)) expression = "";
        done = false;
        switch (k) {
            case "C": expression = ""; break;
            case "⌫": expression = expression.replaceFirst(
                    "((sqrt|square|abs|inv|a?(sin|cos|tan)h?|ln|log|exp|ten)\\(|pi|.)$", ""); break;
            case "=":
                if (expression.isEmpty()) return;
                double r = evaluate(expression, degrees);
                if (Double.isNaN(r)) { result.setText("Error"); return; }
                preview.setText(pretty(expression) + " =");
                expression = fmt(r);
                result.setText(expression);
                done = true;
                return;
            case "√": expression += "sqrt("; break;
            case "x²": expression += "square("; break;
            case "π": expression += "pi"; break;
            case "×": expression += "*"; break;
            case "÷": expression += "/"; break;
            case "±": expression += "(-"; break;
            default: expression += k.length() > 1 ? k + "(" : k;
        }
        preview.setText("");
        result.setText(expression.isEmpty() ? "0" : pretty(expression));
    }

    private static String pretty(String s) {
        return s.replace("sqrt(", "√(").replace("square(", "sqr(").replace("pi", "π")
                .replace("*", "×").replace("/", "÷");
    }

    private static String source;
    private static boolean useDegrees;
    private static double variableX;
    private static int pos;

    static double evaluate(String s, boolean deg) { return evaluate(s, deg, Double.NaN); }


    static double evaluate(String s, boolean deg, double x) {
        source = s;
        useDegrees = deg;
        variableX = x;
        pos = 0;
        try {
            double r = sum();
            return pos == s.length() && !Double.isInfinite(r) ? r : Double.NaN;
        } catch (IllegalArgumentException e) { return Double.NaN; }
    }

    private static char peek() { return pos < source.length() ? source.charAt(pos) : 0; }
    private static boolean eat(char c) { if (peek() != c) return false; pos++; return true; }
    private static double sum() {
        double r = term();
        while (true) {
            if (eat('+')) r += term();
            else if (eat('-')) r -= term();
            else return r;
        }
    }
    private static double term() {
        double r = unary();
        while (true) {
            if (eat('*')) r *= unary();
            else if (eat('/')) r /= unary();
            else if (peek() == '(' || Character.isLetter(peek())) r *= power();
            else return r;
        }
    }
    private static double unary() {
        if (eat('-')) return -unary();
        if (eat('+')) return unary();
        return power();
    }
    private static double power() {
        double r = primary();
        while (true) {
            if (eat('%')) r /= 100;
            else if (eat('!')) r = factorial(r);
            else break;
        }
        return eat('^') ? Math.pow(r, unary()) : r;
    }
    private static double group() {
        double r = sum();
        if (!eat(')') && pos < source.length()) throw new IllegalArgumentException();
        return r;
    }
    private static double primary() {
        if (eat('(')) return group();
        if (eat('x')) return variableX;
        if (Character.isDigit(peek()) || peek() == '.') return number();
        if (source.startsWith("pi", pos)) { pos += 2; return Math.PI; }
        if (peek() == 'e' && !source.startsWith("exp", pos)) { pos++; return Math.E; }
        int start = pos;
        while (Character.isLetter(peek())) pos++;
        String name = source.substring(start, pos);
        if (!eat('(')) throw new IllegalArgumentException();
        return apply(name, group());
    }
    private static double number() {
        int start = pos;
        while (Character.isDigit(peek()) || peek() == '.') pos++;
        if (eat('E')) { if (!eat('-')) eat('+'); while (Character.isDigit(peek())) pos++; }
        return Double.parseDouble(source.substring(start, pos));
    }
    private static double apply(String f, double v) {
        double a = useDegrees ? Math.toRadians(v) : v, r;
        switch (f) {
            case "sin": return clean(Math.sin(a));
            case "cos": return clean(Math.cos(a));
            case "tan": return Math.abs(Math.cos(a)) < 1e-10 ? Double.NaN : clean(Math.tan(a));
            case "asin": r = Math.asin(v); break;
            case "acos": r = Math.acos(v); break;
            case "atan": r = Math.atan(v); break;
            case "sinh": return Math.sinh(v);
            case "cosh": return Math.cosh(v);
            case "tanh": return Math.tanh(v);
            case "sqrt": return Math.sqrt(v);
            case "abs": return Math.abs(v);
            case "inv": return 1 / v;
            case "square": return v * v;
            case "ln": return Math.log(v);
            case "log": return Math.log10(v);
            case "exp": return Math.exp(v);
            case "ten": return Math.pow(10, v);
            default: throw new IllegalArgumentException();
        }
        return useDegrees ? Math.toDegrees(r) : r;
    }
    private static double clean(double v) { return Math.abs(v) < 1e-12 ? 0 : v; }
    private static double factorial(double n) {
        if (n < 0 || n > 170 || n != Math.floor(n)) throw new IllegalArgumentException();
        double r = 1;
        for (int i = 2; i <= n; i++) r *= i;
        return r;
    }
}

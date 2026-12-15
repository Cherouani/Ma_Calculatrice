package ensaf.calculatrice;
import android.os.Bundle; import android.content.*; import android.graphics.*; import android.view.*; import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;

public class StandardActivity extends AppCompatActivity {
    private TextView history, result;
    private String input = "0", operator = "";
    private double first;
    private boolean replace = true, hasOperand;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_standard);
        MainActivity.setupMenu(this, R.id.nav_standard);
        history = findViewById(R.id.tv_expression);
        result = findViewById(R.id.tv_result);
        int[] ids = {R.id.btn_clear, R.id.btn_del, R.id.btn_percent, R.id.btn_divide, R.id.btn7,
                R.id.btn8, R.id.btn9, R.id.btn_multiply, R.id.btn4, R.id.btn5, R.id.btn6,
                R.id.btn_subtract, R.id.btn1, R.id.btn2, R.id.btn3, R.id.btn_add, R.id.btn_sign,
                R.id.btn0, R.id.btn_dot, R.id.btn_equal};
        String[] keys = "C ⌫ % ÷ 7 8 9 × 4 5 6 - 1 2 3 + ± 0 . =".split(" ");
        for (int i = 0; i < ids.length; i++) {
            String key = keys[i];
            findViewById(ids[i]).setOnClickListener(v -> press(key));
        }
    }
    private void press(String k) {
        switch (k) {
            case "C": reset(); history.setText(""); show(); break;
            case "⌫":
                if (replace) break;
                input = input.substring(0, input.length() - 1);
                if (input.isEmpty() || input.equals("-")) input = "0";
                show();
                break;
            case "±": set(-value()); break;
            case "%": set(value() / 100); replace = true; hasOperand = true; break;
            case "=": calculate(); break;
            case "+": case "-": case "×": case "÷": choose(k); break;
            default: type(k);
        }
    }
    private double value() { return Double.parseDouble(input); }
    private void set(double v) { input = MainActivity.fmt(v); show(); }
    private void show() { result.setText(input); }
    private void reset() { input = "0"; operator = ""; first = 0; replace = true; hasOperand = false; }

    private void type(String s) {
        if (replace) input = "0";
        replace = false;
        hasOperand = true;
        if (s.equals(".")) { if (!input.contains(".")) input += s; }
        else input = input.equals("0") ? s : input + s;
        show();
    }
    private void choose(String op) {
        if (!operator.isEmpty() && hasOperand && !calculate()) return;
        first = value();
        operator = op;
        history.setText(MainActivity.fmt(first) + " " + op);
        replace = true;
        hasOperand = false;
    }
    private boolean calculate() {
        if (operator.isEmpty()) return true;
        double second = value(), r;
        switch (operator) {
            case "+": r = first + second; break;
            case "-": r = first - second; break;
            case "×": r = first * second; break;
            default:  r = first / second;
        }
        if (Double.isNaN(r) || Double.isInfinite(r)) {
            reset();
            result.setText("Error");
            return false;
        }
        history.setText(MainActivity.fmt(first) + " " + operator + " " + MainActivity.fmt(second) + " =");
        operator = "";
        replace = true;
        hasOperand = false;
        set(r);
        return true;
    }
}
package ensaf.calculatrice;
import android.os.Bundle; import android.content.*; import android.graphics.*; import android.view.*; import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;

public class DevisesActivity extends AppCompatActivity {
    private static final String[] LABELS = {"MAD - Dirham marocain", "EUR - Euro",
            "USD - Dollar américain", "GBP - Livre sterling", "CAD - Dollar canadien", "CHF - Franc suisse"};
    private static final double[] RATES = {1.0, 0.092, 0.10, 0.079, 0.14, 0.088}; // pour 1 MAD
    private EditText amount;
    private Spinner from, to;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_devises);
        MainActivity.setupMenu(this, R.id.nav_devises);
        amount = findViewById(R.id.montant);
        from = findViewById(R.id.deviseDepart);
        to = findViewById(R.id.deviseArrivee);
        ArrayAdapter<String> adapter = new ArrayAdapter<String>(this, android.R.layout.simple_spinner_item, LABELS) {
            @Override public View getView(int i, View v, ViewGroup parent) { return dark(super.getView(i, v, parent)); }
            @Override public View getDropDownView(int i, View v, ViewGroup parent) { return dark(super.getDropDownView(i, v, parent)); }
        };
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        from.setAdapter(adapter);
        to.setAdapter(adapter);
        to.setSelection(1);
        findViewById(R.id.convertir).setOnClickListener(v ->
                convert(from.getSelectedItemPosition(), to.getSelectedItemPosition()));
        findViewById(R.id.inverser).setOnClickListener(v -> {
            int a = from.getSelectedItemPosition(), b = to.getSelectedItemPosition();
            from.setSelection(b);
            to.setSelection(a);
            convert(b, a);
        });
    }
    private static View dark(View v) { ((TextView) v).setTextColor(0xFF1E293B); return v; }

    private void convert(int a, int b) {
        try {
            double v = Double.parseDouble(amount.getText().toString().trim().replace(",", "."));
            if (v < 0 || Double.isNaN(v) || Double.isInfinite(v)) throw new NumberFormatException();
            ((TextView) findViewById(R.id.resultat)).setText(String.format("%,.2f %s",
                    v / RATES[a] * RATES[b], LABELS[b].substring(0, 3)));
        } catch (NumberFormatException e) {
            amount.setError("Montant invalide");
        }
    }
}

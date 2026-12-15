package ensaf.calculatrice;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.os.Bundle;
import android.view.MotionEvent;
import android.view.View;
import android.widget.EditText;
import android.widget.FrameLayout;

import androidx.appcompat.app.AppCompatActivity;

public class GraphActivity extends AppCompatActivity {
    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_graph);
        MainActivity.setupMenu(this, R.id.nav_graph);
        EditText function = findViewById(R.id.et_function);
        GraphView graph = new GraphView(this);
        ((FrameLayout) findViewById(R.id.graph_container)).addView(graph);
        findViewById(R.id.btn_plot).setOnClickListener(v -> {
            String f = function.getText().toString().toLowerCase().replace(" ", "")
                    .replace(",", ".").replace("×", "*").replace("÷", "/");
            boolean valid = false;
            for (double x : new double[]{-2.5, -0.5, 0.5, 2.5})
                valid |= !Double.isNaN(ScientificActivity.evaluate(f, false, x));
            if (!valid) { function.setError("Fonction invalide"); return; }
            graph.function = f;
            graph.invalidate();
        });
        findViewById(R.id.btn_zoom_in).setOnClickListener(v -> graph.zoom(1.5f));
        findViewById(R.id.btn_zoom_out).setOnClickListener(v -> graph.zoom(1 / 1.5f));
        findViewById(R.id.btn_plot).performClick();
    }

    static class GraphView extends View {
        String function = "";
        private float scale = 100, dx, dy, lastX, lastY;
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        GraphView(Context c) { super(c); }

        void zoom(float k) {
            float next = Math.max(10, Math.min(2000, scale * k));
            dx *= next / scale;
            dy *= next / scale;
            scale = next;
            invalidate();
        }
        private void line(Canvas c, int color, float width, float x1, float y1, float x2, float y2)
        {
            paint.setColor(color);
            paint.setStrokeWidth(width);
            c.drawLine(x1, y1, x2, y2, paint);
        }
        @Override protected void onDraw(Canvas c) {
            int w = getWidth(), h = getHeight();
            float ox = w / 2f + dx, oy = h / 2f + dy;
            int step = 1;
            while (step * scale < 60) step *= 2;
            paint.setTextSize(28);
            for (int i = (int) Math.floor(-ox / scale / step) * step; ox + i * scale < w; i += step)
            {
                float x = ox + i * scale;
                line(c, 0xFFDCE3EE, 1, x, 0, x, h);
                paint.setColor(Color.GRAY);
                c.drawText(String.valueOf(i), x + 4, oy + 30, paint);
            }
            for (int i = (int) Math.floor((oy - h) / scale / step) * step; oy - i * scale > 0; i += step)
            {
                float y = oy - i * scale;
                line(c, 0xFFDCE3EE, 1, 0, y, w, y);
                paint.setColor(Color.GRAY);
                if (i != 0) c.drawText(String.valueOf(i), ox + 4, y - 4, paint);
            }
            line(c, 0xFF52606D, 3, 0, oy, w, oy);
            line(c, 0xFF52606D, 3, ox, 0, ox, h);
            float previous = Float.NaN;
            for (int px = 0; px <= w; px += 2) {
                double y = ScientificActivity.evaluate(function, false, (px - ox) / scale);
                float py = (float) (oy - y * scale);
                if (!Float.isNaN(py) && !Float.isNaN(previous) && Math.abs(py - previous) < h)
                    line(c, 0xFF2563EB, 6, px - 2, previous, px, py);
                previous = py;
            }
        }
        @Override public boolean onTouchEvent(MotionEvent e) {
            if (e.getAction() == MotionEvent.ACTION_MOVE) {
                dx += e.getX() - lastX;
                dy += e.getY() - lastY;
                invalidate();
            }
            lastX = e.getX();
            lastY = e.getY();
            return true;
        }
    }
}

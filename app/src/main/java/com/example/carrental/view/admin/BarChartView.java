package com.example.carrental.view.admin;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;

import java.util.ArrayList;
import java.util.List;

/** Histogramme simple dessiné à la main (aucune bibliothèque externe). */
public class BarChartView extends View {

    private final Paint barPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint valuePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint labelPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint linePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF rect = new RectF();

    private List<String> labels = new ArrayList<>();
    private List<Integer> values = new ArrayList<>();

    public BarChartView(Context context) {
        super(context);
        init();
    }

    public BarChartView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    private void init() {
        float d = getResources().getDisplayMetrics().density;
        barPaint.setColor(0xFF2E7D32);

        valuePaint.setColor(0xFF444444);
        valuePaint.setTextAlign(Paint.Align.CENTER);
        valuePaint.setTextSize(12 * d);
        valuePaint.setFakeBoldText(true);

        labelPaint.setColor(0xFF777777);
        labelPaint.setTextAlign(Paint.Align.CENTER);
        labelPaint.setTextSize(12 * d);

        linePaint.setColor(0x33000000);
        linePaint.setStrokeWidth(1 * d);
    }

    public void setData(List<String> labels, List<Integer> values) {
        this.labels = labels;
        this.values = values;
        invalidate();
    }

    public void setBarColor(int color) {
        barPaint.setColor(color);
        invalidate();
    }

    public void setTextColor(int color) {
        valuePaint.setColor(color);
        labelPaint.setColor(color);
        linePaint.setColor((color & 0x00FFFFFF) | 0x33000000);
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        int n = values.size();
        if (n == 0) return;

        float d = getResources().getDisplayMetrics().density;
        float largeur = getWidth();
        float hauteur = getHeight();
        float marge = 8 * d;
        float haut = 22 * d;               // place pour le chiffre au-dessus de la plus grande barre
        float bas = hauteur - 24 * d;      // place pour les mois en dessous

        int max = 1;
        for (int v : values) max = Math.max(max, v);

        float colonne = (largeur - 2 * marge) / n;
        float largeurBarre = colonne * 0.55f;

        for (int i = 0; i < n; i++) {
            int valeur = values.get(i);
            float hBarre = valeur == 0 ? 2 * d : (bas - haut) * valeur / max;
            float gauche = marge + i * colonne + (colonne - largeurBarre) / 2;
            float centre = gauche + largeurBarre / 2;

            rect.set(gauche, bas - hBarre, gauche + largeurBarre, bas);
            canvas.drawRoundRect(rect, 6 * d, 6 * d, barPaint);

            canvas.drawText(String.valueOf(valeur), centre, bas - hBarre - 5 * d, valuePaint);
            canvas.drawText(labels.get(i), centre, hauteur - 6 * d, labelPaint);
        }
        canvas.drawLine(marge, bas, largeur - marge, bas, linePaint);
    }
}

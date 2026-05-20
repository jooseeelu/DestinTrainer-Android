package com.destintrainer.views;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;

public class GraficaResenasView extends View {

    private int[] estrellas = {0, 0, 0, 0, 0}; // índice 0 = 5★, índice 4 = 1★ (orden Amazon)

    private final Paint paintBarra  = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint paintFondo  = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint paintTexto  = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint paintEst    = new Paint(Paint.ANTI_ALIAS_FLAG);

    public GraficaResenasView(Context context, AttributeSet attrs) {
        super(context, attrs);
        paintFondo.setColor(Color.parseColor("#2a2a2a"));
        paintBarra.setColor(Color.parseColor("#C9A84C"));
        paintTexto.setColor(Color.parseColor("#aaaaaa"));
        paintTexto.setTextAlign(Paint.Align.LEFT);
        paintEst.setColor(Color.parseColor("#C9A84C"));
        paintEst.setTextAlign(Paint.Align.LEFT);
    }

    // n5 = reseñas de 5 estrellas, n1 = reseñas de 1 estrella
    public void setDatos(int n1, int n2, int n3, int n4, int n5) {
        estrellas[0] = n5;
        estrellas[1] = n4;
        estrellas[2] = n3;
        estrellas[3] = n2;
        estrellas[4] = n1;
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        int w = getWidth();
        int h = getHeight();

        int maxVal = 0;
        int total  = 0;
        for (int v : estrellas) {
            if (v > maxVal) maxVal = v;
            total += v;
        }

        if (total == 0) {
            paintTexto.setTextSize(28f);
            paintTexto.setTextAlign(Paint.Align.CENTER);
            paintTexto.setColor(Color.parseColor("#888888"));
            canvas.drawText("Sin reseñas aún", w / 2f, h / 2f, paintTexto);
            paintTexto.setTextAlign(Paint.Align.LEFT);
            return;
        }

        float paddingLeft   = 20f;
        float paddingRight  = 20f;
        float paddingTop    = 12f;
        float paddingBottom = 12f;

        float filaH     = (h - paddingTop - paddingBottom) / 5f;
        float barMargin = filaH * 0.18f;
        float barH      = filaH - barMargin * 2f;

        // Ancho reservado para etiqueta estrellas (izq) y número (der)
        float labelW  = 90f;
        float numW    = 40f;
        float barAreaW = w - paddingLeft - paddingRight - labelW - numW - 12f;

        String[] labels = {"5 ★", "4 ★", "3 ★", "2 ★", "1 ★"};

        for (int i = 0; i < 5; i++) {
            float y = paddingTop + i * filaH;

            // Etiqueta estrellas
            paintEst.setTextSize(26f);
            canvas.drawText(labels[i], paddingLeft, y + filaH / 2f + 9f, paintEst);

            float barX = paddingLeft + labelW;
            float barY = y + barMargin;

            // Fondo de barra
            RectF fondoRect = new RectF(barX, barY, barX + barAreaW, barY + barH);
            canvas.drawRoundRect(fondoRect, barH / 2f, barH / 2f, paintFondo);

            // Barra rellena
            if (maxVal > 0 && estrellas[i] > 0) {
                float fillW = (estrellas[i] / (float) maxVal) * barAreaW;
                RectF barRect = new RectF(barX, barY, barX + fillW, barY + barH);
                canvas.drawRoundRect(barRect, barH / 2f, barH / 2f, paintBarra);
            }

            // Número a la derecha
            paintTexto.setTextSize(24f);
            paintTexto.setColor(Color.parseColor("#aaaaaa"));
            canvas.drawText(String.valueOf(estrellas[i]),
                    barX + barAreaW + 8f,
                    y + filaH / 2f + 8f,
                    paintTexto);
        }
    }
}
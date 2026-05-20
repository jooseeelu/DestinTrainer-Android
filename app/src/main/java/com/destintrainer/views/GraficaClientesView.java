package com.destintrainer.views;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;

public class GraficaClientesView extends View {

    private int[] niveles = {0, 0, 0, 0, 0};

    private final Paint paintBarra = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint paintTexto = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint paintEje   = new Paint(Paint.ANTI_ALIAS_FLAG);

    private final int[] colores = {
            Color.parseColor("#5C4A1E"),  // nivel 1 - dorado muy oscuro
            Color.parseColor("#8B6914"),  // nivel 2 - dorado oscuro
            Color.parseColor("#C9A84C"),  // nivel 3 - dorado corporativo
            Color.parseColor("#E8C96A"),  // nivel 4 - dorado claro
            Color.parseColor("#FFE599")   // nivel 5 - dorado muy claro
    };

    private final String[] estrellas = {"★", "★★", "★★★", "★★★★", "★★★★★"};

    public GraficaClientesView(Context context, AttributeSet attrs) {
        super(context, attrs);
        paintTexto.setTextAlign(Paint.Align.CENTER);
        paintTexto.setColor(Color.WHITE);
        paintEje.setColor(Color.parseColor("#444444"));
        paintEje.setStrokeWidth(1.5f);
    }

    public void setDatos(int n1, int n2, int n3, int n4, int n5) {
        niveles[0] = n1;
        niveles[1] = n2;
        niveles[2] = n3;
        niveles[3] = n4;
        niveles[4] = n5;
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        int w = getWidth();
        int h = getHeight();

        float paddingLeft   = 24f;
        float paddingRight  = 24f;
        float paddingTop    = 36f;   // espacio para el número encima de cada barra
        float paddingBottom = 52f;   // espacio para estrellas y etiqueta Nv.X

        float areaW = w - paddingLeft - paddingRight;
        float areaH = h - paddingTop - paddingBottom;


        //  Linea base eje X
        float baseY = paddingTop + areaH;
        canvas.drawLine(paddingLeft, baseY, paddingLeft + areaW, baseY, paintEje);



        // Máximo para escalar
        int maxVal = 0;
        for (int v : niveles) if (v > maxVal) maxVal = v;

        if (maxVal == 0) {
            paintTexto.setTextSize(28f);
            paintTexto.setColor(Color.parseColor("#888888"));
            canvas.drawText("Sin clientes registrados", w / 2f, h / 2f, paintTexto);
            return;
        }

        float celda    = areaW / 5f;
        float margen   = celda * 0.22f;

        for (int i = 0; i < 5; i++) {
            float cellX = paddingLeft + i * celda;
            float cx    = cellX + celda / 2f;

            float barH  = (niveles[i] / (float) maxVal) * areaH;
            float left  = cellX + margen;
            float right = cellX + celda - margen;
            float top   = baseY - barH;

            paintBarra.setColor(colores[i]);

            if (niveles[i] > 0) {
                float radio = (right - left) * 0.25f;
                // Parte superior redondeada
                canvas.drawRoundRect(new RectF(left, top, right, baseY), radio, radio, paintBarra);
                // Rellena la parte inferior para que las esquinas de abajo sean rectas
                canvas.drawRect(new RectF(left, top + radio, right, baseY), paintBarra);
            }

            //Número encima de la barra
            paintTexto.setTextSize(26f);
            if (niveles[i] > 0) {
                paintTexto.setColor(Color.WHITE);
                canvas.drawText(String.valueOf(niveles[i]), cx, top - 8f, paintTexto);
            } else {
                paintTexto.setColor(Color.parseColor("#555555"));
                canvas.drawText("0", cx, baseY - 8f, paintTexto);
            }

            //Estrellas debajo del eje X
            paintTexto.setTextSize(18f);
            paintTexto.setColor(Color.parseColor("#C9A84C"));
            canvas.drawText(estrellas[i], cx, baseY + 24f, paintTexto);

            //etiqueta Nv.X
            paintTexto.setTextSize(19f);
            paintTexto.setColor(Color.parseColor("#888888"));
            canvas.drawText("Nv." + (i + 1), cx, baseY + 44f, paintTexto);
        }
    }
}
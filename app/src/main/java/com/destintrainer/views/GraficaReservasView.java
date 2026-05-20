package com.destintrainer.views;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;

public class GraficaReservasView extends View {

    private int pendientes = 0, confirmadas = 0, canceladas = 0, completadas = 0;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint paintTexto = new Paint(Paint.ANTI_ALIAS_FLAG);

    public GraficaReservasView(Context context, AttributeSet attrs) {
        super(context, attrs);
        paintTexto.setColor(Color.WHITE);
        paintTexto.setTextSize(28f);
        paintTexto.setTextAlign(Paint.Align.CENTER);
    }

    public void setDatos(int p, int c, int ca, int co) {
        this.pendientes = p; this.confirmadas = c;
        this.canceladas = ca; this.completadas = co;
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        int total = pendientes + confirmadas + canceladas + completadas;
        if (total == 0) return;

        float cx = getWidth() / 2f;
        float cy = getHeight() / 2f;
        float radio = Math.min(cx, cy) - 20f;
        RectF oval = new RectF(cx - radio, cy - radio, cx + radio, cy + radio);

        float[] valores = {pendientes, confirmadas, canceladas, completadas};
        int[] colores = {
                Color.parseColor("#C9A84C"),  // pendiente - dorado
                Color.parseColor("#4CAF50"),  // confirmada - verde
                Color.parseColor("#F44336"),  // cancelada - rojo
                Color.parseColor("#64B5F6")   // completada - azul
        };
        String[] etiquetas = {"Pend.", "Conf.", "Canc.", "Comp."};

        float angulo = -90f;
        for (int i = 0; i < valores.length; i++) {
            if (valores[i] == 0) continue;
            float sweep = (valores[i] / total) * 360f;
            paint.setColor(colores[i]);
            canvas.drawArc(oval, angulo, sweep, true, paint);
            angulo += sweep;
        }

        //Circulo central blanco (dona)
        paint.setColor(Color.parseColor("#0a0a0a"));
        canvas.drawCircle(cx, cy, radio * 0.5f, paint);


        //total en el centro
        paintTexto.setTextSize(radio * 0.28f);
        canvas.drawText(String.valueOf(total), cx, cy + paintTexto.getTextSize() / 3, paintTexto);
        paintTexto.setTextSize(radio * 0.14f);
        paintTexto.setColor(Color.parseColor("#888888"));
        canvas.drawText("reservas", cx, cy + paintTexto.getTextSize() * 2.5f, paintTexto);

        //Leyenda abajo
        float leyX = 20f;
        float leyY = getHeight() - 10f;
        paintTexto.setTextSize(24f);
        for (int i = 0; i < valores.length; i++) {
            if (valores[i] == 0) continue;
            paint.setColor(colores[i]);
            canvas.drawCircle(leyX + 10, leyY - 8, 8, paint);
            paintTexto.setColor(Color.parseColor("#aaaaaa"));
            paintTexto.setTextAlign(Paint.Align.LEFT);
            canvas.drawText(etiquetas[i] + " " + (int)valores[i], leyX + 24, leyY, paintTexto);
            leyX += 130f;
        }
    }
}
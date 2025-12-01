package com.example.xo_project;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.view.View;

public class WinningLineView extends View {

    private Paint paint;
    private float startX, startY, endX, endY;
    private boolean drawLine = false;

    public WinningLineView(Context context, AttributeSet attrs) {
        super(context, attrs);
        paint = new Paint();
        paint.setColor(Color.RED);
        paint.setStrokeWidth(10f);
    }

    public void drawWinningLine(int startRow, int startCol, int endRow, int endCol) {
        int cellWidth = getWidth() / 3;
        int cellHeight = getHeight() / 3;

        startX = cellWidth / 2f + startCol * cellWidth;
        startY = cellHeight / 2f + startRow * cellHeight;
        endX = cellWidth / 2f + endCol * cellWidth;
        endY = cellHeight / 2f + endRow * cellHeight;

        drawLine = true;
        invalidate();
    }

    public void clear() {
        drawLine = false;
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (drawLine) {
            canvas.drawLine(startX, startY, endX, endY, paint);
        }
    }
}

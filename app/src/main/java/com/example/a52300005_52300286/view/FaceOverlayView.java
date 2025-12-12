package com.example.a52300005_52300286.view;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.graphics.Rect;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;

public class FaceOverlayView extends View {

    private final Paint overlayPaint = new Paint();
    private final Paint clearPaint = new Paint();
    private Rect faceRect;
    private boolean isValid = false;

    public FaceOverlayView(Context context, AttributeSet attrs) {
        super(context, attrs);

        overlayPaint.setColor(0x80000000);

        clearPaint.setXfermode(
                new PorterDuffXfermode(PorterDuff.Mode.CLEAR)
        );
        clearPaint.setAntiAlias(true);

        setLayerType(LAYER_TYPE_HARDWARE, null);
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);

//        float width = w * 0.7f;
//        float height = h * 0.45f;
//
//        float left = (w - width) / 2f;
//        float top = (h - height) / 2.2f;

        int frameWidth = (int) (w * 0.7f);
        int frameHeight = (int) (h * 0.45f);

        int left = (w - frameWidth) / 2;
        int top = (h - frameHeight) / 2;

        faceRect = new Rect(
                left,
                top,
                left + frameWidth,
                top + frameHeight
        );
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        canvas.saveLayer(null, null);

        // overlay
        canvas.drawRect(0, 0, getWidth(), getHeight(), overlayPaint);

        // cut hole
        canvas.drawOval(new RectF(faceRect), clearPaint);

        // border
        Paint borderPaint = new Paint();
        borderPaint.setStyle(Paint.Style.STROKE);
        borderPaint.setStrokeWidth(6f);
        borderPaint.setAntiAlias(true);
        borderPaint.setColor(
                isValid ? 0xFF00FF00 : 0xFFFF4444
        );

        canvas.drawOval(new RectF(faceRect), borderPaint);

        canvas.restore();
    }



    public void setFrameValid(boolean valid) {
        this.isValid = valid;
        invalidate();
    }
    public Rect getFrameRect() {
        return faceRect;
    }
}


package com.mediatek.FMRadio;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;

/** Flat vector glyphs for the controls; android:tag picks the shape. */
public class IconView extends View {
    private final Paint mPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path mPath = new Path();
    private final RectF mRect = new RectF();
    private boolean mLit = true;

    public IconView(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    void setLit(boolean lit) {
        mLit = lit;
        invalidate();
    }

    @Override
    protected void drawableStateChanged() {
        super.drawableStateChanged();
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        String shape = String.valueOf(getTag());
        float size = Math.min(getWidth() - getPaddingLeft() - getPaddingRight(),
                getHeight() - getPaddingTop() - getPaddingBottom());
        canvas.translate((getWidth() - size) / 2, (getHeight() - size) / 2);
        canvas.scale(size / 100f, size / 100f);

        int color = mLit ? 0xffe8e8e8 : 0xff666666;
        if (!isEnabled()) {
            color = 0xff444444;
        } else if (isPressed()) {
            color = 0xff33b5e5;
        }
        mPaint.setColor(color);
        mPaint.setStrokeCap(Paint.Cap.ROUND);
        mPaint.setStrokeWidth(9);
        mPath.reset();

        if (shape.equals("power")) {
            mPaint.setStyle(Paint.Style.STROKE);
            mRect.set(10, 12, 90, 92);
            canvas.drawArc(mRect, -55, 290, false, mPaint);
            canvas.drawLine(50, 5, 50, 46, mPaint);
        } else if (shape.equals("speaker")) {
            mPaint.setStyle(Paint.Style.FILL);
            mPath.moveTo(6, 35);
            mPath.lineTo(24, 35);
            mPath.lineTo(48, 12);
            mPath.lineTo(48, 88);
            mPath.lineTo(24, 65);
            mPath.lineTo(6, 65);
            mPath.close();
            canvas.drawPath(mPath, mPaint);
            mPaint.setStyle(Paint.Style.STROKE);
            mPaint.setStrokeWidth(7);
            mRect.set(38, 30, 72, 70);
            canvas.drawArc(mRect, -55, 110, false, mPaint);
            mRect.set(30, 14, 94, 86);
            canvas.drawArc(mRect, -55, 110, false, mPaint);
        } else if (shape.equals("headphones")) {
            mPaint.setStyle(Paint.Style.STROKE);
            mRect.set(14, 10, 86, 100);
            canvas.drawArc(mRect, 180, 180, false, mPaint);
            mPaint.setStyle(Paint.Style.FILL);
            mRect.set(8, 52, 30, 90);
            canvas.drawRoundRect(mRect, 9, 9, mPaint);
            mRect.set(70, 52, 92, 90);
            canvas.drawRoundRect(mRect, 9, 9, mPaint);
        } else if (shape.equals("menu")) {
            mPaint.setStyle(Paint.Style.FILL);
            for (int y = 18; y <= 82; y += 32) {
                canvas.drawCircle(50, y, 10, mPaint);
            }
        } else {
            boolean left = shape.equals("left");
            mPaint.setStyle(Paint.Style.FILL);
            mPath.moveTo(left ? 18 : 82, 50);
            mPath.lineTo(left ? 78 : 22, 6);
            mPath.lineTo(left ? 78 : 22, 94);
            mPath.close();
            canvas.drawPath(mPath, mPaint);
        }
    }
}

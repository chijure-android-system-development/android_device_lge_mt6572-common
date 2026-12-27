package com.mediatek.FMRadio;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Shader;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;

/** Sliding frequency scale with a fixed needle. Drag it to tune. */
public class DialView extends View {
    interface Listener {
        /** done is false while the finger is still moving. */
        void onDial(int tenths, boolean done);
    }

    private static final float TICK = 9;   // dp between 0.1 MHz marks

    private final Paint mPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final float mDp;
    private Listener mListener;
    private float mPosition = FmService.MIN;
    private float mTouchX;
    private float mTouchPosition;
    private boolean mDragging;

    public DialView(Context context, AttributeSet attrs) {
        super(context, attrs);
        mDp = context.getResources().getDisplayMetrics().density;
    }

    void setListener(Listener listener) {
        mListener = listener;
    }

    void setFrequency(int tenths) {
        if (!mDragging) {
            mPosition = tenths;
            invalidate();
        }
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        mPaint.setShader(new LinearGradient(0, 0, 0, h,
                new int[] {0xff101010, 0xff56606c, 0xff1d2b3d, 0xff0c131d},
                new float[] {0, 0.45f, 0.62f, 1}, Shader.TileMode.CLAMP));
    }

    @Override
    protected void onDraw(Canvas canvas) {
        int width = getWidth();
        int height = getHeight();
        canvas.drawRect(0, 0, width, height, mPaint);

        Shader background = mPaint.getShader();
        mPaint.setShader(null);
        float step = TICK * mDp;
        float middle = width / 2f;
        int half = (int) (middle / step) + 6;
        mPaint.setTextAlign(Paint.Align.CENTER);
        mPaint.setTextSize(17 * mDp);
        for (int f = (int) mPosition - half; f <= (int) mPosition + half; f++) {
            if (f < FmService.MIN || f > FmService.MAX) {
                continue;
            }
            float x = middle + (f - mPosition) * step;
            boolean major = f % 5 == 0;
            mPaint.setStrokeWidth(mDp);
            mPaint.setColor(major ? 0xffeeeeee : 0xffaab0b8);
            canvas.drawLine(x, height * (major ? 0.38f : 0.42f), x, height * 0.58f, mPaint);
            if (major) {
                mPaint.setColor(Math.abs(x - middle) < 2 * step ? 0xffffffff : 0xff9a9fa6);
                canvas.drawText(FmActivity.format(f), x, height * 0.27f, mPaint);
            }
        }
        mPaint.setColor(0xffff3b20);
        mPaint.setStrokeWidth(2 * mDp);
        canvas.drawLine(middle, height * 0.33f, middle, height, mPaint);
        mPaint.setShader(background);
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (!isEnabled()) {
            return false;
        }
        int action = event.getActionMasked();
        if (action == MotionEvent.ACTION_DOWN) {
            mDragging = true;
            mTouchX = event.getX();
            mTouchPosition = mPosition;
            return true;
        }
        if (!mDragging) {
            return false;
        }
        mPosition = mTouchPosition + (mTouchX - event.getX()) / (TICK * mDp);
        mPosition = Math.max(FmService.MIN, Math.min(FmService.MAX, mPosition));
        boolean done = action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL;
        if (done) {
            mDragging = false;
            mPosition = Math.round(mPosition);
        }
        invalidate();
        if (mListener != null) {
            mListener.onDial(Math.round(mPosition), done);
        }
        return true;
    }
}

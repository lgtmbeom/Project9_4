package com.cookandroid.project9_1;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.MotionEvent;
import android.view.SubMenu;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {
    private static final int LINE = 1;
    private static final int CIRCLE = 2;
    private static final int RECTANGLE = 3;
    private static final int COLOR_RED = 4;
    private static final int COLOR_GREEN = 5;
    private static final int COLOR_BLUE = 6;

    private static int curShape = LINE;
    private static int curColor = Color.RED;

    private MyGraphicView graphicView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        graphicView = new MyGraphicView(this);
        setContentView(graphicView);
        setTitle("간단 그림판");
    }

    public boolean onCreateOptionsMenu(Menu menu) {
        super.onCreateOptionsMenu(menu);
        menu.add(0, LINE, 0, "선 추가");
        menu.add(0, CIRCLE, 0, "원 추가");
        menu.add(0, RECTANGLE, 0, "사각형 추가");

        SubMenu colorMenu = menu.addSubMenu("색상 변경 >>");
        colorMenu.add(0, COLOR_RED, 0, "빨강");
        colorMenu.add(0, COLOR_GREEN, 0, "초록");
        colorMenu.add(0, COLOR_BLUE, 0, "파랑");
        return true;
    }

    public boolean onOptionsItemSelected(MenuItem item) {
        switch (item.getItemId()) {
            case LINE:
                curShape = LINE;
                graphicView.invalidate();
                return true;
            case CIRCLE:
                curShape = CIRCLE;
                graphicView.invalidate();
                return true;
            case RECTANGLE:
                curShape = RECTANGLE;
                graphicView.invalidate();
                return true;
            case COLOR_RED:
                curColor = Color.RED;
                return true;
            case COLOR_GREEN:
                curColor = Color.GREEN;
                return true;
            case COLOR_BLUE:
                curColor = Color.BLUE;
                return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private static class MyGraphicView extends View {
        int startX = -1, startY = -1, stopX = -1, stopY = -1;
        private final List<Shape> shapeList = new ArrayList<>();

        public MyGraphicView(Context context) {
            super(context);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);

            Paint paint = new Paint();
            paint.setAntiAlias(true);
            paint.setStrokeWidth(5);
            paint.setStyle(Paint.Style.STROKE);

            for (Shape shape : shapeList) {
                shape.draw(canvas, paint);
            }
        }

        @Override
        public boolean onTouchEvent(MotionEvent event) {
            switch (event.getAction()) {
                case MotionEvent.ACTION_DOWN:
                    startX = (int) event.getX();
                    startY = (int) event.getY();
                    break;
                case MotionEvent.ACTION_MOVE:
                    stopX = (int) event.getX();
                    stopY = (int) event.getY();
                    break;
                case MotionEvent.ACTION_UP:
                    stopX = (int) event.getX();
                    stopY = (int) event.getY();
                    shapeList.add(createShape(startX, startY, stopX, stopY));
                    invalidate();
                    break;
            }
            return true;
        }

        private Shape createShape(int startX, int startY, int stopX, int stopY) {
            switch (curShape) {
                case LINE:
                    return new Line(startX, startY, stopX, stopY, curColor);
                case CIRCLE:
                    return new Circle(startX, startY, stopX, stopY, curColor);
                case RECTANGLE:
                    return new Rect(startX, startY, stopX, stopY, curColor);
            }
            return new Line(startX, startY, stopX, stopY, curColor);
        }
    }

    private abstract static class Shape {
        protected final int startX;
        protected final int startY;
        protected final int stopX;
        protected final int stopY;
        protected final int color;

        protected Shape(int startX, int startY, int stopX, int stopY, int color) {
            this.startX = startX;
            this.startY = startY;
            this.stopX = stopX;
            this.stopY = stopY;
            this.color = color;
        }

        protected abstract void draw(Canvas canvas, Paint paint);
    }

    private static class Line extends Shape {
        protected Line(int startX, int startY, int stopX, int stopY, int color) {
            super(startX, startY, stopX, stopY, color);
        }

        @Override
        protected void draw(Canvas canvas, Paint paint) {
            paint.setColor(color);
            canvas.drawLine(startX, startY, stopX, stopY, paint);
        }
    }

    private static class Circle extends Shape {
        protected Circle(int startX, int startY, int stopX, int stopY, int color) {
            super(startX, startY, stopX, stopY, color);
        }

        @Override
        protected void draw(Canvas canvas, Paint paint) {
            paint.setColor(color);
            float radius = (float) Math.hypot(stopX - startX, stopY - startY);
            canvas.drawCircle(startX, startY, radius, paint);
        }
    }

    private static class Rect extends Shape {
        protected Rect(int startX, int startY, int stopX, int stopY, int color) {
            super(startX, startY, stopX, stopY, color);
        }

        @Override
        protected void draw(Canvas canvas, Paint paint) {
            paint.setColor(color);
            int left = Math.min(startX, stopX);
            int top = Math.min(startY, stopY);
            int right = Math.max(startX, stopX);
            int bottom = Math.max(startY, stopY);
            canvas.drawRect(left, top, right, bottom, paint);
        }
    }
}

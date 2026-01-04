package com.max.quarto;


import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.media.MediaPlayer;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.ValueEventListener;

import java.util.concurrent.atomic.AtomicBoolean;

public class CustomView extends View {

    enum Piece {
        L_WHITE_SQUARE_HOLLOW,
        L_WHITE_SQUARE_SOLID,
        L_WHITE_CIRCLE_HOLLOW,
        L_WHITE_CIRCLE_SOLID,
        S_WHITE_SQUARE_HOLLOW,
        S_WHITE_SQUARE_SOLID,
        S_WHITE_CIRCLE_HOLLOW,
        S_WHITE_CIRCLE_SOLID,
        L_BLACK_SQUARE_HOLLOW,
        L_BLACK_SQUARE_SOLID,
        L_BLACK_CIRCLE_HOLLOW,
        L_BLACK_CIRCLE_SOLID,
        S_BLACK_SQUARE_HOLLOW,
        S_BLACK_SQUARE_SOLID,
        S_BLACK_CIRCLE_HOLLOW,
        S_BLACK_CIRCLE_SOLID,
        NONE
    }

    public String text = "";
    private Piece chosen = null;
    private final String SPL = "-", F = "";
    private int squareSize, boardX, boardY, avY, ls, ss, circ, lso, sso, lc, sc;
    final private int NUM = 4, INC = 1, LAST = NUM - 1, DIV = 2, TOT = 16;
    final private float BOARD_MOD = 0.7F, Y_MOD = 0.8F, SW = 6, L_MOD = 0.7F, S_MOD = 0.4F;
    private boolean player = true, curr = true;
    private Paint gridPaint, blackStrokePaint, whiteStrokePaint, whitePaint, blackPaint;
    private Piece[][] board = {
            {Piece.NONE,Piece.NONE,Piece.NONE,Piece.NONE},
            {Piece.NONE,Piece.NONE,Piece.NONE,Piece.NONE},
            {Piece.NONE,Piece.NONE,Piece.NONE,Piece.NONE},
            {Piece.NONE,Piece.NONE,Piece.NONE,Piece.NONE}
    }, availables = {
            {Piece.L_WHITE_SQUARE_HOLLOW, Piece.L_WHITE_SQUARE_SOLID, Piece.L_WHITE_CIRCLE_HOLLOW, Piece.L_WHITE_CIRCLE_SOLID},
            {Piece.S_WHITE_SQUARE_HOLLOW, Piece.S_WHITE_SQUARE_SOLID, Piece.S_WHITE_CIRCLE_HOLLOW, Piece.S_WHITE_CIRCLE_SOLID},
            {Piece.L_BLACK_SQUARE_HOLLOW, Piece.L_BLACK_SQUARE_SOLID, Piece.L_BLACK_CIRCLE_HOLLOW, Piece.L_BLACK_CIRCLE_SOLID},
            {Piece.S_BLACK_SQUARE_HOLLOW, Piece.S_BLACK_SQUARE_SOLID, Piece.S_BLACK_CIRCLE_HOLLOW, Piece.S_BLACK_CIRCLE_SOLID}
    };
    public DatabaseReference databaseReference;

    public CustomView(Context context) {
        super(context);
    }

    public CustomView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public void changePlayer() {
        player = false;
        databaseReference.addValueEventListener(new ValueEventListener() {

            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                if (dataSnapshot.exists()) {
                    Object val = dataSnapshot.getValue();
                    if (val != null) {
                        String m = val.toString();
                        if (!m.equals(F) && !m.equals(text)) {
                            String[] vl = m.split(SPL);
                            for (int i = 0; i < NUM; i++) {
                                for (int j = 0; j < NUM; j++) {
                                    if (availables[i][j] != Piece.values()[Integer.parseInt(vl[TOT + j * NUM + i])]) {
                                        chosen = availables[i][j];
                                        curr = !curr;
                                        availables[i][j] = Piece.values()[Integer.parseInt(vl[TOT + j * NUM + i])];
                                    }
                                }
                            }
                            databaseReference.removeEventListener(this);
                            invalidate();
                        }
                    }
                }
            }

            public void onCancelled(@NonNull DatabaseError databaseError) {}
        });
        init();
    }

    private void init() {
        float width = getResources().getDisplayMetrics().widthPixels, height = getResources().getDisplayMetrics().heightPixels, min = Math.min(width, height) * BOARD_MOD;
        squareSize = (int) (min / NUM);
        boardX = (int) (width - min) / DIV;
        boardY = (int) ((height - min) * Y_MOD);
        avY = (int) (boardY - NUM * squareSize / BOARD_MOD);
        ls = (int) (squareSize * L_MOD);
        ss = (int) (squareSize * S_MOD);
        lso = ((squareSize - ls) / DIV);
        sso = ((squareSize - ss) / DIV);
        circ = squareSize / DIV;
        lc = ls / DIV;
        sc = ss / DIV;
        gridPaint = new Paint();
        blackStrokePaint = new Paint();
        whiteStrokePaint = new Paint();
        whitePaint = new Paint();
        blackPaint = new Paint();
        gridPaint.setColor(ContextCompat.getColor(getContext(), R.color.grid));
        blackPaint.setColor(ContextCompat.getColor(getContext(), R.color.black));
        blackStrokePaint.setColor(ContextCompat.getColor(getContext(), R.color.black));
        whitePaint.setColor(ContextCompat.getColor(getContext(), R.color.white));
        whiteStrokePaint.setColor(ContextCompat.getColor(getContext(), R.color.white));
        blackStrokePaint.setStyle(Paint.Style.STROKE);
        whiteStrokePaint.setStyle(Paint.Style.STROKE);
        blackStrokePaint.setStrokeWidth(SW);
        whiteStrokePaint.setStrokeWidth(SW);
    }

    @Override
    protected void onDraw(@NonNull Canvas canvas) {
        super.onDraw(canvas);
        for (int i = 0; i < NUM; i++) {
            for (int j = 0; j < NUM; j++) {
                canvas.drawRect(boardX + i * squareSize, boardY + j * squareSize, boardX + (i + INC) * squareSize, boardY + (j + INC) * squareSize, gridPaint);
                canvas.drawRect(boardX + i * squareSize, boardY + j * squareSize, boardX + (i + INC) * squareSize, boardY + (j + INC) * squareSize, blackStrokePaint);
                switch (board[j][i]) {
                    case L_WHITE_SQUARE_HOLLOW:
                        canvas.drawRect(boardX + i * squareSize + lso, boardY + j * squareSize + lso, boardX + i * squareSize + lso + ls, boardY + j * squareSize + lso + ls, whiteStrokePaint);
                        break;
                    case L_WHITE_SQUARE_SOLID:
                        canvas.drawRect(boardX + i * squareSize + lso, boardY + j * squareSize + lso, boardX + i * squareSize + lso + ls, boardY + j * squareSize + lso + ls, whitePaint);
                        break;
                    case L_BLACK_SQUARE_HOLLOW:
                        canvas.drawRect(boardX + i * squareSize + lso, boardY + j * squareSize + lso, boardX + i * squareSize + lso + ls, boardY + j * squareSize + lso + ls, blackStrokePaint);
                        break;
                    case L_BLACK_SQUARE_SOLID:
                        canvas.drawRect(boardX + i * squareSize + lso, boardY + j * squareSize + lso, boardX + i * squareSize + lso + ls, boardY + j * squareSize + lso + ls, blackPaint);
                        break;
                    case S_WHITE_SQUARE_HOLLOW:
                        canvas.drawRect(boardX + i * squareSize + sso, boardY + j * squareSize + sso, boardX + i * squareSize + sso + ss, boardY + j * squareSize + sso + ss, whiteStrokePaint);
                        break;
                    case S_WHITE_SQUARE_SOLID:
                        canvas.drawRect(boardX + i * squareSize + sso, boardY + j * squareSize + sso, boardX + i * squareSize + sso + ss, boardY + j * squareSize + sso + ss, whitePaint);
                        break;
                    case S_BLACK_SQUARE_HOLLOW:
                        canvas.drawRect(boardX + i * squareSize + sso, boardY + j * squareSize + sso, boardX + i * squareSize + sso + ss, boardY + j * squareSize + sso + ss, blackStrokePaint);
                        break;
                    case S_BLACK_SQUARE_SOLID:
                        canvas.drawRect(boardX + i * squareSize + sso, boardY + j * squareSize + sso, boardX + i * squareSize + sso + ss, boardY + j * squareSize + sso + ss, blackPaint);
                        break;
                    case L_WHITE_CIRCLE_HOLLOW:
                        canvas.drawCircle(boardX + i * squareSize + circ, boardY + j * squareSize + circ, lc, whiteStrokePaint);
                        break;
                    case L_WHITE_CIRCLE_SOLID:
                        canvas.drawCircle(boardX + i * squareSize + circ, boardY + j * squareSize + circ, lc, whitePaint);
                        break;
                    case L_BLACK_CIRCLE_HOLLOW:
                        canvas.drawCircle(boardX + i * squareSize + circ, boardY + j * squareSize + circ, lc, blackStrokePaint);
                        break;
                    case L_BLACK_CIRCLE_SOLID:
                        canvas.drawCircle(boardX + i * squareSize + circ, boardY + j * squareSize + circ, lc, blackPaint);
                        break;
                    case S_WHITE_CIRCLE_HOLLOW:
                        canvas.drawCircle(boardX + i * squareSize + circ, boardY + j * squareSize + circ, sc, whiteStrokePaint);
                        break;
                    case S_WHITE_CIRCLE_SOLID:
                        canvas.drawCircle(boardX + i * squareSize + circ, boardY + j * squareSize + circ, sc, whitePaint);
                        break;
                    case S_BLACK_CIRCLE_HOLLOW:
                        canvas.drawCircle(boardX + i * squareSize + circ, boardY + j * squareSize + circ, sc, blackStrokePaint);
                        break;
                    case S_BLACK_CIRCLE_SOLID:
                        canvas.drawCircle(boardX + i * squareSize + circ, boardY + j * squareSize + circ, sc, blackPaint);
                        break;
                }
                switch (availables[j][i]) {
                    case L_WHITE_SQUARE_HOLLOW:
                        canvas.drawRect(boardX + i * squareSize + lso, avY + j * squareSize + lso, boardX + i * squareSize + lso + ls, avY + j * squareSize + lso + ls, whiteStrokePaint);
                        break;
                    case L_WHITE_SQUARE_SOLID:
                        canvas.drawRect(boardX + i * squareSize + lso, avY + j * squareSize + lso, boardX + i * squareSize + lso + ls, avY + j * squareSize + lso + ls, whitePaint);
                        break;
                    case L_BLACK_SQUARE_HOLLOW:
                        canvas.drawRect(boardX + i * squareSize + lso, avY + j * squareSize + lso, boardX + i * squareSize + lso + ls, avY + j * squareSize + lso + ls, blackStrokePaint);
                        break;
                    case L_BLACK_SQUARE_SOLID:
                        canvas.drawRect(boardX + i * squareSize + lso, avY + j * squareSize + lso, boardX + i * squareSize + lso + ls, avY + j * squareSize + lso + ls, blackPaint);
                        break;
                    case S_WHITE_SQUARE_HOLLOW:
                        canvas.drawRect(boardX + i * squareSize + sso, avY + j * squareSize + sso, boardX + i * squareSize + sso + ss, avY + j * squareSize + sso + ss, whiteStrokePaint);
                        break;
                    case S_WHITE_SQUARE_SOLID:
                        canvas.drawRect(boardX + i * squareSize + sso, avY + j * squareSize + sso, boardX + i * squareSize + sso + ss, avY + j * squareSize + sso + ss, whitePaint);
                        break;
                    case S_BLACK_SQUARE_HOLLOW:
                        canvas.drawRect(boardX + i * squareSize + sso, avY + j * squareSize + sso, boardX + i * squareSize + sso + ss, avY + j * squareSize + sso + ss, blackStrokePaint);
                        break;
                    case S_BLACK_SQUARE_SOLID:
                        canvas.drawRect(boardX + i * squareSize + sso, avY + j * squareSize + sso, boardX + i * squareSize + sso + ss, avY + j * squareSize + sso + ss, blackPaint);
                        break;
                    case L_WHITE_CIRCLE_HOLLOW:
                        canvas.drawCircle(boardX + i * squareSize + circ, avY + j * squareSize + circ, lc, whiteStrokePaint);
                        break;
                    case L_WHITE_CIRCLE_SOLID:
                        canvas.drawCircle(boardX + i * squareSize + circ, avY + j * squareSize + circ, lc, whitePaint);
                        break;
                    case L_BLACK_CIRCLE_HOLLOW:
                        canvas.drawCircle(boardX + i * squareSize + circ, avY + j * squareSize + circ, lc, blackStrokePaint);
                        break;
                    case L_BLACK_CIRCLE_SOLID:
                        canvas.drawCircle(boardX + i * squareSize + circ, avY + j * squareSize + circ, lc, blackPaint);
                        break;
                    case S_WHITE_CIRCLE_HOLLOW:
                        canvas.drawCircle(boardX + i * squareSize + circ, avY + j * squareSize + circ, sc, whiteStrokePaint);
                        break;
                    case S_WHITE_CIRCLE_SOLID:
                        canvas.drawCircle(boardX + i * squareSize + circ, avY + j * squareSize + circ, sc, whitePaint);
                        break;
                    case S_BLACK_CIRCLE_HOLLOW:
                        canvas.drawCircle(boardX + i * squareSize + circ, avY + j * squareSize + circ, sc, blackStrokePaint);
                        break;
                    case S_BLACK_CIRCLE_SOLID:
                        canvas.drawCircle(boardX + i * squareSize + circ, avY + j * squareSize + circ, sc, blackPaint);
                        break;
                }
            }
        }
    }

    public void makeMove(float x, float y) {
        if (curr != player) {
            return;
        }
        int i = (int) ((x - boardX) / squareSize), j = (int) ((y - boardY) / squareSize) - INC, aj = (int) ((y - avY) / squareSize) - INC;
        if (chosen == null) {
            if (i >= 0 && i < NUM && aj >= 0 && aj < NUM && availables[aj][i] != Piece.NONE) {
                chosen = availables[aj][i];
                curr = !curr;
                availables[aj][i] = Piece.NONE;
                invalidate();
                MediaPlayer mediaPlayer = MediaPlayer.create(this.getContext(), R.raw.sound);
                mediaPlayer.start();
                updFBDB();
            }
        } else {
            if (i >= 0 && i < NUM && j >= 0 && j < NUM && board[j][i] == Piece.NONE) {
                board[j][i] = chosen;
                chosen = null;
                MediaPlayer mediaPlayer = MediaPlayer.create(this.getContext(), R.raw.sound);
                mediaPlayer.start();
                invalidate();
                updFBDB();
                AtomicBoolean n = new AtomicBoolean(false), fl = new AtomicBoolean(true), fsq = new AtomicBoolean(true), fs = new AtomicBoolean(true), fc = new AtomicBoolean(true), fw = new AtomicBoolean(true), fb = new AtomicBoolean(true), fh = new AtomicBoolean(true), fsl = new AtomicBoolean(true);
                for (int ii = 0; ii < NUM; ii++) {
                    check(ii, j, n, fl, fsq, fs, fc, fw, fb, fh, fsl);
                }
                if (!n.get() && (fl.get() || fsq.get() || fs.get() || fc.get() || fw.get() || fb.get() || fh.get() || fsl.get())) {
                    endGame();
                }
                uncheck(n, fl, fsq, fs, fc, fw, fb, fh, fsl);
                for (int jj = 0; jj < NUM; jj++) {
                    check(i, jj, n, fl, fsq, fs, fc, fw, fb, fh, fsl);
                }
                if (!n.get() && (fl.get() || fsq.get() || fs.get() || fc.get() || fw.get() || fb.get() || fh.get() || fsl.get())) {
                    endGame();
                }
                if (i == j) {
                    uncheck(n, fl, fsq, fs, fc, fw, fb, fh, fsl);
                    for (int k = 0; k < NUM; k++) {
                        check(k, k, n, fl, fsq, fs, fc, fw, fb, fh, fsl);
                    }
                    if (!n.get() && (fl.get() || fsq.get() || fs.get() || fc.get() || fw.get() || fb.get() || fh.get() || fsl.get())) {
                        endGame();
                    }
                }
                if (i == LAST - j) {
                    uncheck(n, fl, fsq, fs, fc, fw, fb, fh, fsl);
                    for (int k = 0; k < NUM; k++) {
                        check(k, LAST - k, n, fl, fsq, fs, fc, fw, fb, fh, fsl);
                    }
                    if (!n.get() && (fl.get() || fsq.get() || fs.get() || fc.get() || fw.get() || fb.get() || fh.get() || fsl.get())) {
                        endGame();
                    }
                }
            }
        }
    }

    private void endGame() {
        for (int i = 0; i < NUM; i++) {
            for (int j = 0; j < NUM; j++) {
                availables[j][i] = Piece.NONE;
                invalidate();
            }
        }
        MediaPlayer mediaPlayer = MediaPlayer.create(this.getContext(), R.raw.win);
        mediaPlayer.start();
        updFBDB();
    }

    private void uncheck(AtomicBoolean n, AtomicBoolean fl, AtomicBoolean fsq, AtomicBoolean fs, AtomicBoolean fc, AtomicBoolean fw, AtomicBoolean fb, AtomicBoolean fh, AtomicBoolean fsl) {
        n.set(false);
        fl.set(true);
        fsq.set(true);
        fs.set(true);
        fc.set(true);
        fw.set(true);
        fb.set(true);
        fh.set(true);
        fsl.set(true);
    }

    private void check(int i, int j, AtomicBoolean n, AtomicBoolean fl, AtomicBoolean fsq, AtomicBoolean fs, AtomicBoolean fc, AtomicBoolean fw, AtomicBoolean fb, AtomicBoolean fh, AtomicBoolean fsl) {
        switch (board[j][i]) {
            case NONE:
                n.set(true);
                break;
            case L_WHITE_SQUARE_HOLLOW:
                fs.set(false);
                fb.set(false);
                fc.set(false);
                fsl.set(false);
                break;
            case L_WHITE_SQUARE_SOLID:
                fs.set(false);
                fb.set(false);
                fc.set(false);
                fh.set(false);
                break;
            case L_BLACK_SQUARE_HOLLOW:
                fs.set(false);
                fw.set(false);
                fc.set(false);
                fsl.set(false);
                break;
            case L_BLACK_SQUARE_SOLID:
                fs.set(false);
                fw.set(false);
                fc.set(false);
                fh.set(false);
                break;
            case S_WHITE_SQUARE_HOLLOW:
                fl.set(false);
                fb.set(false);
                fc.set(false);
                fsl.set(false);
                break;
            case S_WHITE_SQUARE_SOLID:
                fl.set(false);
                fb.set(false);
                fc.set(false);
                fh.set(false);
                break;
            case S_BLACK_SQUARE_HOLLOW:
                fl.set(false);
                fw.set(false);
                fc.set(false);
                fsl.set(false);
                break;
            case S_BLACK_SQUARE_SOLID:
                fl.set(false);
                fw.set(false);
                fc.set(false);
                fh.set(false);
                break;
            case L_WHITE_CIRCLE_HOLLOW:
                fs.set(false);
                fb.set(false);
                fsq.set(false);
                fsl.set(false);
                break;
            case L_WHITE_CIRCLE_SOLID:
                fs.set(false);
                fb.set(false);
                fsq.set(false);
                fh.set(false);
                break;
            case L_BLACK_CIRCLE_HOLLOW:
                fs.set(false);
                fw.set(false);
                fsq.set(false);
                fsl.set(false);
                break;
            case L_BLACK_CIRCLE_SOLID:
                fs.set(false);
                fw.set(false);
                fsq.set(false);
                fh.set(false);
                break;
            case S_WHITE_CIRCLE_HOLLOW:
                fl.set(false);
                fb.set(false);
                fsq.set(false);
                fsl.set(false);
                break;
            case S_WHITE_CIRCLE_SOLID:
                fl.set(false);
                fb.set(false);
                fsq.set(false);
                fh.set(false);
                break;
            case S_BLACK_CIRCLE_HOLLOW:
                fl.set(false);
                fw.set(false);
                fsq.set(false);
                fsl.set(false);
                break;
            case S_BLACK_CIRCLE_SOLID:
                fl.set(false);
                fw.set(false);
                fsq.set(false);
                fh.set(false);
                break;
        }
    }

    private void updFBDB() {
        String pos = F;
        for (int i = 0; i < NUM; i++) {
            for (int j = 0; j < NUM; j++) {
                pos += board[j][i].ordinal() + SPL;
            }
        }
        for (int i = 0; i < NUM; i++) {
            for (int j = 0; j < NUM; j++) {
                pos += availables[j][i].ordinal() + SPL;
            }
        }
        databaseReference.setValue(pos);
        String finalPos = pos;
        databaseReference.addValueEventListener(new ValueEventListener() {

            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                if (dataSnapshot.exists()) {
                    Object val = dataSnapshot.getValue();
                    if (val != null) {
                        String m = val.toString();
                        if (!m.equals(finalPos)) {
                            String[] vl = m.split(SPL);
                            for (int i = 0; i < NUM; i++) {
                                for (int j = 0; j < NUM; j++) {
                                    if (board[i][j] != Piece.values()[Integer.parseInt(vl[j * NUM + i])]) {
                                        board[i][j] = Piece.values()[Integer.parseInt(vl[j * NUM + i])];
                                    }
                                    if (availables[i][j] != Piece.values()[Integer.parseInt(vl[TOT + j * NUM + i])]) {
                                        chosen = availables[i][j];
                                        curr = !curr;
                                        availables[i][j] = Piece.values()[Integer.parseInt(vl[TOT + j * NUM + i])];
                                    }
                                }
                            }
                            invalidate();
                        }
                    }
                }
            }

            public void onCancelled(@NonNull DatabaseError databaseError) {}
        });
    }

}

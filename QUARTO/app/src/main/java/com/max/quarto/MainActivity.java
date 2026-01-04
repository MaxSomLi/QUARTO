package com.max.quarto;

import android.content.Context;
import android.os.Bundle;
import android.text.ClipboardManager;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.GestureDetector;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class MainActivity extends AppCompatActivity implements GestureDetector.OnGestureListener {

    private final int UP_TO_PASS = 100000, LEN = 5;
    private String text;
    private final String ZERO = "0", F = "";
    CustomView cv;
    protected GestureDetector gestureDetector;
    protected DatabaseReference databaseReference;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            gestureDetector = new GestureDetector(this, this);
            return insets;
        });
        cv = findViewById(R.id.cv);
        Button create = findViewById(R.id.create_button), join = findViewById(R.id.join_button), copy = findViewById(R.id.copy_button);
        TextView pass = findViewById(R.id.pass), name = findViewById(R.id.name);
        EditText type = findViewById(R.id.type);
        create.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                create.setVisibility(View.GONE);
                join.setVisibility(View.GONE);
                name.setVisibility(View.GONE);
                long p = System.currentTimeMillis() % UP_TO_PASS;
                text = String.valueOf(p);
                while (text.length() < LEN) {
                    text = ZERO + text;
                }
                cv.text = text;
                cv.databaseReference = FirebaseDatabase.getInstance().getReference().child(text);
                pass.setText(text);
                cv.changePlayer();
                pass.setVisibility(View.VISIBLE);
                databaseReference = FirebaseDatabase.getInstance().getReference().child(text);
                databaseReference.setValue(text);
                copy.setVisibility(View.VISIBLE);
                copy.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        copy.setVisibility(View.GONE);
                        pass.setVisibility(View.GONE);
                        ClipboardManager clipboard = (android.text.ClipboardManager) getBaseContext().getSystemService(Context.CLIPBOARD_SERVICE);
                        clipboard.setText(text);
                    }
                });
                databaseReference.addValueEventListener(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                        if (dataSnapshot.exists()) {
                            Object val = dataSnapshot.getValue();
                            if (val != null) {
                                String m = val.toString();
                                if (m.equals(F)) {
                                    pass.setVisibility(View.GONE);
                                    copy.setVisibility(View.GONE);
                                    cv.setVisibility(View.VISIBLE);
                                    databaseReference.removeEventListener(this);
                                }
                            }
                        }
                    }

                    public void onCancelled(@NonNull DatabaseError databaseError) {}
                });
            }
        });
        join.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                create.setVisibility(View.GONE);
                join.setVisibility(View.GONE);
                type.setVisibility(View.VISIBLE);
                name.setVisibility(View.GONE);
                type.addTextChangedListener(new TextWatcher() {
                    public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

                    public void onTextChanged(CharSequence s, int start, int before, int count) {}

                    @Override
                    public void afterTextChanged(Editable s) {
                        if (s.length() == LEN) {
                            DatabaseReference dbr = FirebaseDatabase.getInstance().getReference().child(String.valueOf(s));
                            dbr.addListenerForSingleValueEvent(new ValueEventListener() {
                                @Override
                                public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                                    if (dataSnapshot.exists()) {
                                        cv.text = String.valueOf(s);
                                        cv.databaseReference = FirebaseDatabase.getInstance().getReference().child(cv.text);
                                        type.setVisibility(View.GONE);
                                        cv.setVisibility(View.VISIBLE);
                                        dbr.setValue(F);
                                        dbr.removeEventListener(this);
                                    }
                                }

                                public void onCancelled(@NonNull DatabaseError databaseError) {}
                            });
                        }
                    }
                });
            }
        });
    }

    @Override
    protected void onDestroy() {
        databaseReference.removeValue();
        super.onDestroy();
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        return gestureDetector.onTouchEvent(event);
    }

    @Override
    public void onLongPress(@NonNull MotionEvent event) {
        cv.makeMove(event.getX(), event.getY());
    }

    public boolean onDown(@NonNull MotionEvent event) {
        return false;
    }

    public void onShowPress(@NonNull MotionEvent e) {}

    public boolean onSingleTapUp(@NonNull MotionEvent e) {
        return false;
    }

    public boolean onScroll(@Nullable MotionEvent e1, @NonNull MotionEvent e2, float distanceX, float distanceY) {
        return false;
    }

    public boolean onFling(@Nullable MotionEvent e1, @NonNull MotionEvent e2, float velocityX, float velocityY) {
        return false;
    }
}
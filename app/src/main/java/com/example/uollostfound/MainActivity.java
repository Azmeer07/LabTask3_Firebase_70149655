package com.example.uollostfound;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.Collections;

public class MainActivity extends AppCompatActivity {

    private RecyclerView rvItems;
    private LinearLayout emptyView;
    private final ArrayList<LostItem> itemList = new ArrayList<>();
    private LostItemAdapter adapter;

    private DatabaseReference ref;
    private ValueEventListener itemsListener;   // kept in a field so we can remove it

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        rvItems   = findViewById(R.id.rvItems);
        emptyView = findViewById(R.id.emptyView);
        Button btnPostAnItem = findViewById(R.id.btnPostAnItem);

        btnPostAnItem.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, PostItemActivity.class)));

        ref = FirebaseDatabase.getInstance().getReference("LostFound");

        adapter = new LostItemAdapter(itemList, this::markAsReturned);
        rvItems.setLayoutManager(new LinearLayoutManager(this));
        rvItems.setAdapter(adapter);

        // Live read: runs now, and again every time anything under LostFound changes
        itemsListener = new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                itemList.clear();
                for (DataSnapshot child : snapshot.getChildren()) {
                    LostItem item = child.getValue(LostItem.class);
                    if (item != null) itemList.add(item);
                }
                Collections.reverse(itemList);       // push keys are time-ordered → newest first
                adapter.notifyDataSetChanged();

                boolean empty = !snapshot.hasChildren();
                emptyView.setVisibility(empty ? View.VISIBLE : View.GONE);
                rvItems.setVisibility(empty ? View.GONE : View.VISIBLE);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(MainActivity.this,
                        "Database error: " + error.getMessage(), Toast.LENGTH_LONG).show();
            }
        };
        ref.addValueEventListener(itemsListener);
    }

    // Writes "Returned" to this item's status child only
    private void markAsReturned(LostItem item) {
        if ("Returned".equals(item.getStatus())) {
            Toast.makeText(this, "Already marked as Returned", Toast.LENGTH_SHORT).show();
            return;
        }
        ref.child(item.getId()).child("status").setValue("Returned");
        Toast.makeText(this, item.getItemName() + " marked as Returned", Toast.LENGTH_SHORT).show();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (ref != null && itemsListener != null) {
            ref.removeEventListener(itemsListener);
        }
    }
}
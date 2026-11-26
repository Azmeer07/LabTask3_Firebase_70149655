package com.example.uollostfound;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class PostItemActivity extends AppCompatActivity {

    private EditText etItemName, etLocation, etContact;
    private RadioGroup rgType;
    private Button btnPost;
    private DatabaseReference ref;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_post_item);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        etItemName = findViewById(R.id.etItemName);
        etLocation = findViewById(R.id.etLocation);
        etContact  = findViewById(R.id.etContact);
        rgType     = findViewById(R.id.rgType);
        btnPost    = findViewById(R.id.btnPost);

        findViewById(R.id.tvHeader).setOnClickListener(v -> finish());

        // Reference to the "LostFound" node in the Realtime Database
        ref = FirebaseDatabase.getInstance().getReference("LostFound");

        btnPost.setOnClickListener(v -> postItem());
    }

    private void postItem() {
        String name     = etItemName.getText().toString().trim();
        String location = etLocation.getText().toString().trim();
        String contact  = etContact.getText().toString().trim();

        // Refuse empty fields
        boolean valid = true;
        if (contact.isEmpty())  { etContact.setError("Contact is required");    etContact.requestFocus();  valid = false; }
        if (location.isEmpty()) { etLocation.setError("Location is required");  etLocation.requestFocus(); valid = false; }
        if (name.isEmpty())     { etItemName.setError("Item name is required"); etItemName.requestFocus(); valid = false; }
        if (!valid) return;

        String type = (rgType.getCheckedRadioButtonId() == R.id.rbFound) ? "Found" : "Lost";

        // push() creates a new unique, time-ordered key
        String key = ref.push().getKey();
        if (key == null) {
            Toast.makeText(this, "Could not create a key", Toast.LENGTH_SHORT).show();
            return;
        }

        LostItem item = new LostItem(key, name, type, location, contact, "Open");

        btnPost.setEnabled(false);
        btnPost.setText("Posting...");

        // Write the item under LostFound/<key>, with a completion listener
        ref.child(key).setValue(item, (error, dbRef) -> {
            if (error == null) {
                Toast.makeText(PostItemActivity.this, "Item posted", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(PostItemActivity.this,
                        "Failed: " + error.getMessage(), Toast.LENGTH_LONG).show();
                btnPost.setEnabled(true);
                btnPost.setText("Post Item");
            }
        });
    }
}
package com.example.myapplication

import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import android.view.ViewGroup
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class ContactsActivity : AppCompatActivity() {

    private lateinit var db: FirebaseFirestore
    private lateinit var auth: FirebaseAuth
    private val contactList = mutableListOf<HashMap<String, String>>()
    private val displayList = mutableListOf<String>()
    private lateinit var adapter: ArrayAdapter<String>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_contacts)

        db = FirebaseFirestore.getInstance()
        auth = FirebaseAuth.getInstance()

        val nameInput = findViewById<EditText>(R.id.nameInput)
        val phoneInput = findViewById<EditText>(R.id.phoneInput)
        val addBtn = findViewById<Button>(R.id.addBtn)
        val listView = findViewById<ListView>(R.id.contactsListView)
        val countText = findViewById<TextView>(R.id.contactCountText) // ✅ shows how many contacts

        adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, displayList)
        listView.adapter = adapter

        loadContacts(countText)

        addBtn.setOnClickListener {
            val name = nameInput.text.toString().trim()
            val phone = phoneInput.text.toString().trim()

            if (name.isEmpty() || phone.isEmpty()) {
                Toast.makeText(this, "Fill all fields", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val userId = auth.currentUser?.uid ?: return@setOnClickListener
            addBtn.isEnabled = false
            addBtn.text = "Saving..."

            db.collection("users").document(userId).collection("safeCircle")
                .add(hashMapOf("name" to name, "phone" to phone))
                .addOnSuccessListener {
                    Toast.makeText(this, "✅ Contact saved — will receive SOS", Toast.LENGTH_SHORT).show()
                    nameInput.text.clear()
                    phoneInput.text.clear()
                    addBtn.isEnabled = true
                    addBtn.text = "Add Contact"
                    loadContacts(countText)
                }
                .addOnFailureListener {
                    Toast.makeText(this, "❌ Failed to save", Toast.LENGTH_SHORT).show()
                    addBtn.isEnabled = true
                    addBtn.text = "Add Contact"
                }
        }

        // ✅ Long press to delete
        listView.setOnItemLongClickListener { _, _, position, _ ->
            val contact = contactList[position]
            android.app.AlertDialog.Builder(this)
                .setTitle("Delete Contact")
                .setMessage("Remove ${contact["name"]}?\nThey will no longer receive SOS.")
                .setPositiveButton("Delete") { _, _ ->
                    deleteContact(contact["id"] ?: "", countText)
                }
                .setNegativeButton("Cancel", null)
                .show()
            true
        }
    }

    private fun loadContacts(countText: TextView) {
        val userId = auth.currentUser?.uid ?: return
        db.collection("users").document(userId).collection("safeCircle")
            .get()
            .addOnSuccessListener { result ->
                contactList.clear()
                displayList.clear()
                for (doc in result) {
                    val name = doc.getString("name") ?: ""
                    val phone = doc.getString("phone") ?: ""
                    contactList.add(hashMapOf("id" to doc.id, "name" to name, "phone" to phone))
                    displayList.add("👤 $name  •  📞 $phone")
                }
                adapter.notifyDataSetChanged()
                // ✅ Show contact count
                countText.text = "🆘 SOS will be sent to ${contactList.size} contact(s)"
            }
            .addOnFailureListener {
                Toast.makeText(this, "Failed to load contacts", Toast.LENGTH_SHORT).show()
            }
    }

    private fun deleteContact(id: String, countText: TextView) {
        val userId = auth.currentUser?.uid ?: return
        db.collection("users").document(userId).collection("safeCircle").document(id)
            .delete()
            .addOnSuccessListener {
                Toast.makeText(this, "Contact removed", Toast.LENGTH_SHORT).show()
                loadContacts(countText)
            }
            .addOnFailureListener {
                Toast.makeText(this, "Failed to delete", Toast.LENGTH_SHORT).show()
            }
    }
}
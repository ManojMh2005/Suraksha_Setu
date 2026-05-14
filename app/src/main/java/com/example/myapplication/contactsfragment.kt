package com.example.myapplication

import android.os.Bundle
import android.view.*
import android.widget.*
import androidx.fragment.app.Fragment
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class ContactsFragment : Fragment() {

    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()
    private lateinit var listView: ListView
    private val contactList = mutableListOf<HashMap<String, String>>()
    private val displayList = mutableListOf<String>()
    private lateinit var adapter: ArrayAdapter<String>

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val view = inflater.inflate(R.layout.fragment_contacts, container, false)

        listView = view.findViewById(R.id.contactsListView)
        val nameInput = view.findViewById<EditText>(R.id.nameInput)
        val phoneInput = view.findViewById<EditText>(R.id.phoneInput)
        val addBtn = view.findViewById<Button>(R.id.addContactBtn)

        adapter = ArrayAdapter(requireContext(), android.R.layout.simple_list_item_1, displayList)
        listView.adapter = adapter

        loadContacts()

        addBtn.setOnClickListener {
            val name = nameInput.text.toString().trim()
            val phone = phoneInput.text.toString().trim()
            if (name.isEmpty() || phone.isEmpty()) {
                Toast.makeText(context, "Please fill both fields", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            val userId = auth.currentUser?.uid ?: return@setOnClickListener
            db.collection("users").document(userId).collection("contacts")
                .add(hashMapOf("name" to name, "phone" to phone))
                .addOnSuccessListener {
                    Toast.makeText(context, "Contact added", Toast.LENGTH_SHORT).show()
                    nameInput.text.clear()
                    phoneInput.text.clear()
                    loadContacts()
                }
                .addOnFailureListener {
                    Toast.makeText(context, "Failed to add contact", Toast.LENGTH_SHORT).show()
                }
        }

        listView.setOnItemLongClickListener { _, _, position, _ ->
            val contact = contactList[position]
            android.app.AlertDialog.Builder(requireContext())
                .setTitle("Delete Contact")
                .setMessage("Remove ${contact["name"]}?")
                .setPositiveButton("Delete") { _, _ ->
                    deleteContact(contact["id"] ?: "")
                }
                .setNegativeButton("Cancel", null)
                .show()
            true
        }

        return view
    }

    private fun loadContacts() {
        val userId = auth.currentUser?.uid ?: return
        db.collection("users").document(userId).collection("contacts")
            .get()
            .addOnSuccessListener { result ->
                contactList.clear()
                displayList.clear()
                for (doc in result) {
                    contactList.add(hashMapOf(
                        "id" to doc.id,
                        "name" to (doc.getString("name") ?: ""),
                        "phone" to (doc.getString("phone") ?: "")
                    ))
                    displayList.add("${doc.getString("name")}  •  ${doc.getString("phone")}")
                }
                adapter.notifyDataSetChanged()
            }
            .addOnFailureListener {
                Toast.makeText(context, "Failed to load contacts", Toast.LENGTH_SHORT).show()
            }
    }

    private fun deleteContact(id: String) {
        val userId = auth.currentUser?.uid ?: return
        db.collection("users").document(userId).collection("contacts").document(id)
            .delete()
            .addOnSuccessListener {
                Toast.makeText(context, "Contact removed", Toast.LENGTH_SHORT).show()
                loadContacts()
            }
            .addOnFailureListener {
                Toast.makeText(context, "Failed to delete contact", Toast.LENGTH_SHORT).show()
            }
    }
}

package com.example.habbit.ui

import android.os.Bundle
import android.text.TextUtils
import android.util.Patterns
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.habbit.R
import com.example.habbit.data.SessionManager

class SignupFragment : Fragment() {
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? = inflater.inflate(R.layout.fragment_signup, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        val firstNameInput = view.findViewById<android.widget.EditText>(R.id.firstName)
        val lastNameInput = view.findViewById<android.widget.EditText>(R.id.lastName)
        val emailInput = view.findViewById<android.widget.EditText>(R.id.email)
        val passwordInput = view.findViewById<android.widget.EditText>(R.id.password)
        val signupButton = view.findViewById<View>(R.id.signupButton)
        val loginButton = view.findViewById<View>(R.id.loginButton)
        
        signupButton?.setOnClickListener {
            val firstName = firstNameInput?.text?.toString()?.trim()
            val lastName = lastNameInput?.text?.toString()?.trim()
            val email = emailInput?.text?.toString()?.trim()
            val password = passwordInput?.text?.toString()?.trim()
            
            if (validateInput(firstName, lastName, email, password)) {
                val session = SessionManager(requireContext())
                
                // Check if email already exists
                if (session.email == email) {
                    Toast.makeText(requireContext(), "Email already exists. Please use a different email.", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }
                
                // Save user data
                session.firstName = firstName
                session.lastName = lastName
                session.email = email
                session.password = password
                session.accountCreated = true
                session.isLoggedIn = true
                
                Toast.makeText(requireContext(), "Account created successfully!", Toast.LENGTH_SHORT).show()
                findNavController().navigate(R.id.homeFragment)
            }
        }
        
        loginButton?.setOnClickListener {
            findNavController().navigateUp()
        }
    }
    
    private fun validateInput(firstName: String?, lastName: String?, email: String?, password: String?): Boolean {
        if (TextUtils.isEmpty(firstName)) {
            Toast.makeText(requireContext(), "Please enter your first name", Toast.LENGTH_SHORT).show()
            return false
        }
        
        if (TextUtils.isEmpty(lastName)) {
            Toast.makeText(requireContext(), "Please enter your last name", Toast.LENGTH_SHORT).show()
            return false
        }
        
        if (TextUtils.isEmpty(email)) {
            Toast.makeText(requireContext(), "Please enter your email", Toast.LENGTH_SHORT).show()
            return false
        }
        
        if (!Patterns.EMAIL_ADDRESS.matcher(email!!).matches()) {
            Toast.makeText(requireContext(), "Please enter a valid email", Toast.LENGTH_SHORT).show()
            return false
        }
        
        if (TextUtils.isEmpty(password)) {
            Toast.makeText(requireContext(), "Please enter your password", Toast.LENGTH_SHORT).show()
            return false
        }
        
        if (password!!.length < 6) {
            Toast.makeText(requireContext(), "Password must be at least 6 characters", Toast.LENGTH_SHORT).show()
            return false
        }
        
        return true
    }
}







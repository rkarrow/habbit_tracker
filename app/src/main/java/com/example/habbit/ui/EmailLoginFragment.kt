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

class EmailLoginFragment : Fragment() {
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? = inflater.inflate(R.layout.fragment_login_email, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        val emailInput = view.findViewById<android.widget.EditText>(R.id.emailInput)
        val passwordInput = view.findViewById<android.widget.EditText>(R.id.passwordInput)
        val loginButton = view.findViewById<View>(R.id.emailNext)
        val signupButton = view.findViewById<View>(R.id.signupButton)
        
        loginButton?.setOnClickListener {
            val email = emailInput?.text?.toString()?.trim()
            val password = passwordInput?.text?.toString()?.trim()
            
            if (validateInput(email, password)) {
                val session = SessionManager(requireContext())
                if (session.login(email!!, password!!)) {
                    Toast.makeText(requireContext(), "Login successful!", Toast.LENGTH_SHORT).show()
                    findNavController().navigate(R.id.homeFragment)
                } else {
                    Toast.makeText(requireContext(), "Invalid email or password", Toast.LENGTH_SHORT).show()
                }
            }
        }
        
        signupButton?.setOnClickListener {
            findNavController().navigate(R.id.action_email_to_signup)
        }
    }
    
    private fun validateInput(email: String?, password: String?): Boolean {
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




package org.hyperskill.simplebankmanager

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import android.widget.Toast.LENGTH_SHORT
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import org.hyperskill.simplebankmanager.UserMenuFragment.Companion.USER_MENU_BALANCE_KEY
import org.hyperskill.simplebankmanager.UserMenuFragment.Companion.USER_MENU_USERNAME_KEY
import org.hyperskill.simplebankmanager.databinding.FragmentLoginBinding

class LoginFragment : Fragment() {

    private lateinit var binding: FragmentLoginBinding

    private lateinit var username: String
    private lateinit var password: String
    private var balance: Double = LOGIN_DEFAULT_BALANCE

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentLoginBinding.inflate(inflater)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        username = requireActivity().intent.getStringExtra(LOGIN_USERNAME_KEY)
            ?: LOGIN_DEFAULT_USERNAME
        password = requireActivity().intent.getStringExtra(LOGIN_PASSWORD_KEY)
            ?: LOGIN_DEFAULT_PASSWORD
        balance = requireActivity().intent.getDoubleExtra(LOGIN_BALANCE_KEY, LOGIN_DEFAULT_BALANCE)

        setupViews()
    }

    private fun setupViews() {
        binding.loginButton.setOnClickListener {

            val isValid = binding.loginUsername.text.toString() == username
                    && binding.loginPassword.text.toString() == password

            showToastLong(
                if (isValid) {
                    getString(R.string.logged_in_message)
                } else {
                    getString(R.string.invalid_credentials_message)
                }
            )

            if (isValid) {
                findNavController().navigate(
                    R.id.action_loginFragment_to_userMenuFragment,
                    bundleOf(
                        USER_MENU_USERNAME_KEY to username,
                        USER_MENU_BALANCE_KEY to balance
                    )
                )
            }
        }
    }

    private fun showToastLong(textMessage: String) {
        Toast.makeText(requireContext(), textMessage, LENGTH_SHORT).show()
    }

    companion object {
        private const val LOGIN_USERNAME_KEY = "username"
        private const val LOGIN_PASSWORD_KEY = "password"
        private const val LOGIN_BALANCE_KEY = "balance"

        private const val LOGIN_DEFAULT_USERNAME = "Lara"
        private const val LOGIN_DEFAULT_PASSWORD = "1234"
        private const val LOGIN_DEFAULT_BALANCE = 100.00
    }
}
package org.hyperskill.simplebankmanager

import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.annotation.RequiresApi
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.fragment.app.setFragmentResult
import androidx.navigation.fragment.findNavController
import org.hyperskill.simplebankmanager.UserMenuFragment.Companion.USER_MENU_BALANCE_KEY
import org.hyperskill.simplebankmanager.databinding.FragmentTransferFundsBinding


class TransferFundsFragment : Fragment() {

    private lateinit var binding: FragmentTransferFundsBinding

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentTransferFundsBinding.inflate(inflater)
        return binding.root
    }

    @RequiresApi(Build.VERSION_CODES.N)
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.transferFundsButton.setOnClickListener {

            var isValid = true

            binding.transferFundsAccountEditText.apply {
                if (this.text.isNullOrBlank()) {
                    this.error = getString(R.string.account_error)
                    isValid = false
                    return@apply
                }

                if (!isValidAccount(this.text.toString())) {
                    this.error = getString(R.string.account_error)
                    isValid = false
                }
            }

            binding.transferFundsAmountEditText.apply {
                if (this.text.isNullOrBlank()) {
                    this.error = getString(R.string.amount_error)
                    isValid = false
                    return@apply
                }

                if (!(this.text.toString().toDouble() > 0.00)) {
                    this.error = getString(R.string.amount_error)
                    isValid = false
                }
            }

            if (!isValid) return@setOnClickListener

            tryToDoTransfer()
        }
    }

    @RequiresApi(Build.VERSION_CODES.N)
    private fun tryToDoTransfer() {
        val realBalance =
            arguments?.getDouble(TRANSFER_FUNDS_BALANCE_KEY) ?: TRANSFER_FUNDS_DEFAULT_BALANCE

        binding.transferFundsAmountEditText.text.toString().also {
            if (it.toDouble() > realBalance) {
                Toast.makeText(
                    requireContext(),
                    getString(
                        R.string.not_enough_funds_to_transfer,
                        makeDoubleFormat(it.toDouble())
                    ),
                    Toast.LENGTH_SHORT
                ).show()
            } else {
                Toast.makeText(
                    requireContext(),
                    getString(
                        R.string.transferred_to_account,
                        makeDoubleFormat(it.toDouble()),
                        binding.transferFundsAccountEditText.text
                    ),
                    Toast.LENGTH_SHORT
                ).show()

                val resultBalance = realBalance.minus(it.toDouble())

                setFragmentResult(
                    TRANSFER_REQUEST_KEY,
                    bundleOf(USER_MENU_BALANCE_KEY to resultBalance)
                )
                findNavController().popBackStack()
            }
        }
    }

    private val patternCheckingAccount = Regex("^${PREFIX_CHECKING_ACCOUNT}\\d{4}$")
    private val patternSavingAccount = Regex("^${PREFIX_SAVING_ACCOUNT}\\d{4}$")

    private fun isValidAccount(input: String) =
        patternCheckingAccount.matches(input) || patternSavingAccount.matches(input)

    companion object {
        private const val PREFIX_SAVING_ACCOUNT = "sa"
        private const val PREFIX_CHECKING_ACCOUNT = "ca"

        const val TRANSFER_FUNDS_BALANCE_KEY = "transfer_funds_balance"

        private const val TRANSFER_FUNDS_DEFAULT_BALANCE = 0.00

        const val TRANSFER_REQUEST_KEY = "transfer_request_key"
    }

}
package org.hyperskill.simplebankmanager

import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.annotation.RequiresApi
import androidx.fragment.app.Fragment
import org.hyperskill.simplebankmanager.databinding.FragmentCalculateExchangeBinding


class CalculateExchangeFragment : Fragment() {

    private lateinit var binding: FragmentCalculateExchangeBinding

    private val defaultMap = mapOf(
        "EUR" to mapOf(
            "GBP" to 0.5,
            "USD" to 2.0
        ),
        "GBP" to mapOf(
            "EUR" to 2.0,
            "USD" to 4.0
        ),
        "USD" to mapOf(
            "EUR" to 0.5,
            "GBP" to 0.25
        )
    )

    private var currenciesMap: Map<String, Map<String, Double>> = emptyMap()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentCalculateExchangeBinding.inflate(inflater)
        return binding.root
    }

    @RequiresApi(Build.VERSION_CODES.N)
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        currenciesMap = requireActivity().intent.extras?.getSerializable(
            EXCHANGE_MAP_KEY
        ) as? HashMap<String, HashMap<String, Double>> ?: defaultMap

        setViews()
    }

    @RequiresApi(Build.VERSION_CODES.N)
    private fun setViews() {

        setSpinners()

        binding.calculateExchangeButton.setOnClickListener {
            if (binding.calculateExchangeAmountEditText.text.isNullOrBlank()) {
                Toast.makeText(
                    requireContext(),
                    getString(R.string.exchange_enter_amount), Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }

            val selectedFrom = binding.calculateExchangeFromSpinner.selectedItem.toString()
            val selectedTo = binding.calculateExchangeToSpinner.selectedItem.toString()

            val coefficient = currenciesMap
                .get(binding.calculateExchangeFromSpinner.selectedItem)
                ?.get(binding.calculateExchangeToSpinner.selectedItem)?.toDouble() ?: 0.0

            val enteredAmount = binding.calculateExchangeAmountEditText.text.toString().toDouble()

            binding.calculateExchangeDisplayTextView.text =
                getString(
                    R.string.display_result,
                    getSymbol(selectedFrom),
                    makeDoubleFormat(enteredAmount),
                    getSymbol(selectedTo),
                    makeDoubleFormat(enteredAmount * coefficient)
                )

        }
    }

    private fun getSymbol(value: String): String =
        when (value) {
            "EUR" -> "€"
            "USD" -> "$"
            "GBP" -> "£"
            else -> ""
        }

    private fun setSpinners() {
        val currencies = currenciesMap.keys.toList()

        val exchangeFromSpinner = binding.calculateExchangeFromSpinner
        val exchangeToSpinner = binding.calculateExchangeToSpinner

        ArrayAdapter(
            requireContext(),
            android.R.layout.simple_spinner_item,
            currencies
        ).also { adapter ->
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)

            exchangeFromSpinner.adapter = adapter
            exchangeToSpinner.adapter = adapter
        }

        val listener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(
                parent: AdapterView<*>?,
                view: View?,
                position: Int,
                id: Long
            ) {
                if (exchangeFromSpinner.selectedItem.toString() == exchangeToSpinner.selectedItem.toString()) {
                    exchangeToSpinner.setSelection((position + 1).mod(currenciesMap.size))
                    Toast.makeText(
                        requireContext(),
                        getString(R.string.cannot_convert_to_same_currency),
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        exchangeFromSpinner.onItemSelectedListener = listener
        exchangeToSpinner.onItemSelectedListener = listener
    }

    companion object {
        private const val EXCHANGE_MAP_KEY = "exchangeMap"
    }

}
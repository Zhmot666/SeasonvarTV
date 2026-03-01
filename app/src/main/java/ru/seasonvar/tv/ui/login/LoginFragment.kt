package ru.seasonvar.tv.ui.login

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.fragment.app.Fragment
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import ru.seasonvar.tv.R
import ru.seasonvar.tv.SeasonvarApp
import ru.seasonvar.tv.data.repository.SeasonvarRepository

class LoginFragment : Fragment() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_login, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val loginInput = view.findViewById<EditText>(R.id.login_input)
        val passwordInput = view.findViewById<EditText>(R.id.password_input)
        val loginBtn = view.findViewById<Button>(R.id.login_btn)
        val cancelBtn = view.findViewById<Button>(R.id.cancel_btn)
        val errorText = view.findViewById<TextView>(R.id.login_error)
        val repo = (requireContext().applicationContext as SeasonvarApp).seasonvarRepository
        loginBtn.setOnClickListener {
            errorText.visibility = View.GONE
            val login = loginInput.text.toString()
            val password = passwordInput.text.toString()
            if (login.isBlank() || password.isBlank()) {
                errorText.text = "Введите логин и пароль"
                errorText.visibility = View.VISIBLE
                return@setOnClickListener
            }
            loginBtn.isEnabled = false
            scope.launch {
                val result = withContext(Dispatchers.IO) { repo.login(login, password) }
                loginBtn.isEnabled = true
                result.fold(
                    onSuccess = {
                        (requireActivity() as? ru.seasonvar.tv.ui.MainActivity)?.pendingRefreshAfterLogin = true
                        parentFragmentManager.setFragmentResult(KEY_LOGIN_SUCCESS, Bundle())
                        requireActivity().supportFragmentManager.popBackStack()
                    },
                    onFailure = { e ->
                        errorText.text = e.message ?: getString(R.string.error_network)
                        errorText.visibility = View.VISIBLE
                    }
                )
            }
        }
        cancelBtn.setOnClickListener { requireActivity().supportFragmentManager.popBackStack() }
        loginBtn.isFocusable = true
        cancelBtn.isFocusable = true
    }

    companion object {
        const val KEY_LOGIN_SUCCESS = "login_success"
    }
}

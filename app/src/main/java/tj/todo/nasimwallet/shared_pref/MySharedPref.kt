package tj.todo.nasimwallet.shared_pref

import android.content.Context
import android.content.SharedPreferences

object MySharedPref {

    private const val PREF_NAME = "my_app_prefs"
    private const val KEY_HAS_REGISTERED = "has_registered"
    private const val KEY_MOBILE_PHONE = "has_mobile_phone"
    private const val KEY_BALANCE = "has_balance"

    private var sharedPreferences: SharedPreferences? = null



    fun init(context: Context) {
        sharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
    }

    fun getHasRegistered(): Boolean {
        return sharedPreferences?.getBoolean(KEY_HAS_REGISTERED, false) ?: false
    }

    fun setHasRegistered(value: Boolean) {
        sharedPreferences?.edit()?.putBoolean(KEY_HAS_REGISTERED, value)?.apply()
    }

    fun setMobilePhone(phoneNumber: String) {
        sharedPreferences?.edit()?.putString(KEY_MOBILE_PHONE, phoneNumber)?.apply()
    }

    fun getMobilePhone() : String {
        return sharedPreferences?.getString(KEY_MOBILE_PHONE,"") ?: ""
    }

    fun setBalance(balance: String?) {
        sharedPreferences?.edit()?.putString(KEY_BALANCE,balance)?.apply()
    }

    fun getBalance() : String {
        return sharedPreferences?.getString(KEY_BALANCE,"") ?: ""
    }
}

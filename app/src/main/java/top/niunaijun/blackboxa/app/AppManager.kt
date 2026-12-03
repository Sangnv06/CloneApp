package top.niunaijun.blackboxa.app

import android.content.Context
import android.content.SharedPreferences
import android.util.Log
import top.niunaijun.blackboxa.view.main.BlackBoxLoader

object AppManager {
    private const val TAG = "SangReClone"

    @Volatile
    private var coreReady = false

    @Volatile
    private var lastError: String? = null

    @JvmStatic
    val mBlackBoxLoader by lazy {
        BlackBoxLoader()
    }

    @JvmStatic
    val mBlackBoxCore by lazy {
        mBlackBoxLoader.getBlackBoxCore()
    }

    @JvmStatic
    val mRemarkSharedPreferences: SharedPreferences by lazy {
        App.getContext().getSharedPreferences("UserRemark", Context.MODE_PRIVATE)
    }

    fun isCoreReady(): Boolean = coreReady

    fun getLastError(): String? = lastError

    fun setLastError(message: String?) {
        lastError = message
    }

    private fun recordFailure(stage: String, error: Throwable) {
        coreReady = false
        lastError = "$stage: ${error.javaClass.simpleName}: ${error.message ?: "không có thông tin chi tiết"}"
        Log.e(TAG, lastError, error)
    }

    fun doAttachBaseContext(context: Context) {
        coreReady = false
        lastError = null
        try {
            mBlackBoxLoader.attachBaseContext(context)
            mBlackBoxLoader.addLifecycleCallback()
        } catch (error: Throwable) {
            recordFailure("Không khởi tạo được lõi nhân bản", error)
        }
    }

    fun doOnCreate(context: Context) {
        if (lastError != null) {
            Log.e(TAG, "Bỏ qua khởi tạo onCreate vì lõi nhân bản chưa sẵn sàng: $lastError")
            return
        }
        try {
            mBlackBoxLoader.doOnCreate(context)
            initThirdService(context)
            coreReady = true
            lastError = null
            Log.i(TAG, "Virtualization engine initialized")
        } catch (error: Throwable) {
            recordFailure("Không hoàn tất khởi tạo lõi nhân bản", error)
        }
    }

    private fun initThirdService(context: Context) {}
}

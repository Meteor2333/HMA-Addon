package cc.meteormc.hmapro

import android.util.Log
import cc.meteormc.hmapro.common.Constants
import cc.meteormc.hmapro.manager.ManagerMain
import cc.meteormc.hmapro.system.SystemServerMain
import cc.meteormc.xposedkit.XLog
import cc.meteormc.xposedkit.XposedModule
import cc.meteormc.xposedkit.annotation.ModuleRegister
import cc.meteormc.xposedkit.param.PackageLoadedParam
import cc.meteormc.xposedkit.param.ProcessLoadedParam
import cc.meteormc.xposedkit.param.ReloadingParam
import cc.meteormc.xposedkit.param.SystemServerStartingParam
import cc.meteormc.xposedkit.param.reload.ReloadSavedState

@ModuleRegister(
    targetApi = 102,
    staticScope = true,
    autoReload = true
)
object HmaAddonModule : XposedModule {
    init {
        if (BuildConfig.DEBUG){
            XLog.updateLevel(Log.VERBOSE)
        }
    }

    private var isSystemServer = false
    private var reloadData: ReloadSavedState? = null

    override fun onProcessLoaded(param: ProcessLoadedParam) {
        super.onProcessLoaded(param)
        isSystemServer = param.isSystemServer
        if (param.isReloading) {
            reloadData = param.reloadInfo!!.savedState
        }
    }

    override fun onPackageLoaded(param: PackageLoadedParam) {
        val packageName = param.packageName
        val classLoader = param.classLoader
        if (isSystemServer) {
            SystemServerMain.init(
                packageName,
                classLoader,
                reloadData
            )
        }

        if (!param.isFirstPackage) return
        if (packageName != Constants.HMA_PACKAGE) return
        ManagerMain.init(classLoader, param.appInfo)
    }

    override fun onSystemServerStarting(param: SystemServerStartingParam) {
        SystemServerMain.init(
            Constants.SYSTEM_PACKAGE,
            param.classLoader,
            reloadData
        )
    }

    override fun onReloading(param: ReloadingParam): Boolean {
        if (isSystemServer) {
            SystemServerMain.reload(param.savedState)
            return true
        }

        return false
    }
}
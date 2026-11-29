package cc.meteormc.hmapro.manager.hooker

import cc.meteormc.xposedkit.hook.BaseHooker
import cc.meteormc.xposedkit.hook.HookerContext

object BackupHooker : BaseHooker<HookerContext>() {
    override fun HookerContext.hook() {
        // todo: 全量备份功能
//        ManagerMain.preferences.fullBackup
    }
}
package toni.doesittick.foundation.config;

import toni.doesittick.DoesItTick;
import toni.lib.config.ConfigBase;
import toni.lib.config.ConfigType;

/** config/does_it_tick-common.toml, read and written by TxniLib's ConfigBase. */
public class AllConfigs {
    private static CCommon common;

    public static CCommon common() {
        return common;
    }

    public static void register() {
        if (common == null) common = ConfigBase.register(DoesItTick.MOD_ID, ConfigType.COMMON, CCommon::new);
    }
}

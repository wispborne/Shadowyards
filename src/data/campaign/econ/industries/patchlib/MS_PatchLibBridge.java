package data.campaign.econ.industries.patchlib;

import patchlib.api.PatchLib;

/** Only called when the patchlib mod is enabled, so PatchLib's classes are never loaded without it. */
public final class MS_PatchLibBridge {
    private MS_PatchLibBridge() {
    }

    public static boolean isHookEnabled() {
        return PatchLib.isPatchEnabled(MS_HeavyIndustryBlockPatch.class);
    }
}

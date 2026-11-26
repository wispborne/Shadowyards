package data.campaign.econ.industries.patchlib;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.econ.Industry;
import com.fs.starfarer.api.campaign.econ.MarketAPI;
import com.fs.starfarer.api.impl.campaign.econ.impl.BaseIndustry;
import data.campaign.econ.industries.MS_HeavyIndustryBlock;
import patchlib.api.context.AfterContext;
import patchlib.api.match.ClassMatch;
import patchlib.api.match.MethodMatch;
import patchlib.api.patch.After;
import patchlib.api.patch.Patch;

/**
 * Blocks Heavy Industry and Orbital Works on markets with Modular Fabricators. HeavyIndustry inherits both methods from
 * BaseIndustry; the subtype match also covers other mods' plugins that override them.
 * Handlers must never throw into the game: on any error they keep the original result.
 */
@Patch(target = @ClassMatch(subtype = BaseIndustry.class))
public class MS_HeavyIndustryBlockPatch {
    private static volatile boolean errorLogged = false;

    @After(target = @MethodMatch(methodName = "isAvailableToBuild", parameterCount = 0))
    public static void isAvailableToBuild(AfterContext context) {
        try {
            if (!Boolean.TRUE.equals(context.getReturnValue())) return;
            Object self = context.getSelf();
            if (!(self instanceof Industry)) return;
            Industry ind = (Industry) self;
            if (MS_HeavyIndustryBlock.isBlocked(ind.getId(), ind.getMarket())) {
                context.setReturnValue(false);
            }
        } catch (Throwable t) {
            logOnce(t);
        }
    }

    @After(target = @MethodMatch(methodName = "getUnavailableReason", parameterCount = 0))
    public static void getUnavailableReason(AfterContext context) {
        try {
            Object self = context.getSelf();
            if (!(self instanceof Industry)) return;
            Industry ind = (Industry) self;
            MarketAPI market = ind.getMarket();
            // When vanilla's checks block the build, keep vanilla's reason.
            if (MS_HeavyIndustryBlock.isBlocked(ind.getId(), market) && MS_HeavyIndustryBlock.passesBaseChecks(market)) {
                context.setReturnValue(MS_HeavyIndustryBlock.REASON);
            }
        } catch (Throwable t) {
            logOnce(t);
        }
    }

    private static void logOnce(Throwable t) {
        if (errorLogged) return;
        errorLogged = true;
        try {
            Global.getLogger(MS_HeavyIndustryBlockPatch.class).error(
                    "Shadowyards: Heavy Industry hook failed; keeping the original result. Later errors are not logged.", t);
        } catch (Throwable ignored) {
        }
    }
}

package data.campaign.econ.industries;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.econ.Industry;
import com.fs.starfarer.api.campaign.econ.MarketAPI;
import com.fs.starfarer.api.impl.campaign.econ.impl.HeavyIndustry;
import com.fs.starfarer.api.impl.campaign.ids.Industries;
import com.fs.starfarer.api.impl.campaign.ids.Tags;
import com.fs.starfarer.api.loading.IndustrySpecAPI;
import data.campaign.econ.MS_industries;
import data.campaign.econ.industries.patchlib.MS_PatchLibBridge;
import org.apache.log4j.Logger;

/**
 * Keeps Modular Fabricators and Heavy Industry / Orbital Works off the same market. MS_modularFac blocks one direction.
 * For the other, MS_HeavyIndustryBlockPatch is used when PatchLib is enabled, so other mods' Heavy Industry plugins
 * keep working. Otherwise HI and OW get MS_heavyIndustryChecker, unless another mod already replaced their plugin.
 * PatchLib is optional: only the patchlib package names its classes, and it is only loaded when the mod is enabled.
 */
public final class MS_HeavyIndustryBlock {
    public static final String REASON = "Modular Fabricators already present";
    private static final Logger log = Global.getLogger(MS_HeavyIndustryBlock.class);
    private static final String[] FABRICATORS = {
        MS_industries.MODULARFACTORIES, MS_industries.PARALLEL_PRODUCTION, MS_industries.MILITARY_LINES, MS_industries.SHIPYARDS};

    private MS_HeavyIndustryBlock() {
    }

    public static boolean hasModularFab(MarketAPI market) {
        if (market == null) return false;
        for (String id : FABRICATORS) {
            if (market.hasIndustry(id)) return true;
        }
        return false;
    }

    public static boolean hasHeavyIndustry(MarketAPI market) {
        return market != null && (market.hasIndustry(Industries.HEAVYINDUSTRY) || market.hasIndustry(Industries.ORBITALWORKS));
    }

    public static boolean isHeavyIndustryId(String id) {
        return Industries.HEAVYINDUSTRY.equals(id) || Industries.ORBITALWORKS.equals(id);
    }

    public static boolean isBlocked(String industryId, MarketAPI market) {
        return isHeavyIndustryId(industryId) && hasModularFab(market);
    }

    /** BaseIndustry's checks: Population, and no MARKET_NO_INDUSTRIES_ALLOWED tag. */
    public static boolean passesBaseChecks(MarketAPI market) {
        return market != null && !market.hasTag(Tags.MARKET_NO_INDUSTRIES_ALLOWED) && market.hasIndustry(Industries.POPULATION);
    }

    private static boolean done = false;

    /** Runs on the first onGameLoad: the self-test needs Global.getFactory(), which is null in onApplicationLoad. */
    public static void setup() {
        if (done) return;
        done = true;
        String why;
        if (!Global.getSettings().getModManager().isModEnabled("patchlib")) {
            why = "PatchLib is not enabled";
        } else {
            try {
                if (!MS_PatchLibBridge.isHookEnabled()) {
                    why = "the PatchLib patch is disabled";
                } else if (selfTest()) {
                    log.info("Shadowyards: Heavy Industry block uses the PatchLib hook.");
                    return;
                } else {
                    why = "the hook failed its self-test";
                }
            } catch (Throwable t) {
                why = "PatchLib setup failed: " + t;
            }
        }
        log.info("Shadowyards: Heavy Industry block uses the plugin swap (" + why + ").");
        for (String id : new String[]{Industries.HEAVYINDUSTRY, Industries.ORBITALWORKS}) {
            IndustrySpecAPI spec = Global.getSettings().getIndustrySpec(id);
            if (spec == null) continue;
            String plugin = spec.getPluginClass();
            if (HeavyIndustry.class.getName().equals(plugin)) {
                spec.setPluginClass(MS_heavyIndustryChecker.class.getName());
                log.info("Shadowyards: " + id + " plugin set to MS_heavyIndustryChecker.");
            } else {
                log.info("Shadowyards: " + id + " plugin is " + plugin + " (another mod); not replaced.");
            }
        }
    }

    /** Asks fresh HI and OW plugins on two throwaway markets whether they can be built. The sector is untouched. */
    private static boolean selfTest() {
        try {
            MarketAPI plain = Global.getFactory().createMarket("ms_hi_selftest_plain", "Shadowyards self-test", 4);
            plain.getIndustries().add(plain.instantiateIndustry(Industries.POPULATION));
            MarketAPI fab = Global.getFactory().createMarket("ms_hi_selftest_fab", "Shadowyards self-test", 4);
            fab.getIndustries().add(fab.instantiateIndustry(Industries.POPULATION));
            fab.getIndustries().add(fab.instantiateIndustry(MS_industries.MODULARFACTORIES));

            Industry hiPlain = plain.instantiateIndustry(Industries.HEAVYINDUSTRY);
            Industry hiFab = fab.instantiateIndustry(Industries.HEAVYINDUSTRY);
            Industry owFab = fab.instantiateIndustry(Industries.ORBITALWORKS);
            boolean ok = hiPlain.isAvailableToBuild() && !hiFab.isAvailableToBuild() && !owFab.isAvailableToBuild()
                    && REASON.equals(hiFab.getUnavailableReason());
            if (!ok) {
                log.info("Shadowyards: Heavy Industry hook self-test failed (plain HI=" + hiPlain.isAvailableToBuild()
                        + ", fab HI=" + hiFab.isAvailableToBuild() + ", fab OW=" + owFab.isAvailableToBuild()
                        + ", reason=\"" + hiFab.getUnavailableReason() + "\").");
            }
            return ok;
        } catch (Throwable t) {
            log.warn("Shadowyards: Heavy Industry hook self-test threw " + t, t);
            return false;
        }
    }
}

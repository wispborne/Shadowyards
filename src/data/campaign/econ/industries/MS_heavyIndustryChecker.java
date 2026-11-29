package data.campaign.econ.industries;

import com.fs.starfarer.api.impl.campaign.econ.impl.HeavyIndustry;

/**
 * Heavy Industry / Orbital Works plugin used without the PatchLib hook (see MS_HeavyIndustryBlock).
 * Keep this class: saves store Heavy Industry objects of this class.
 */
public class MS_heavyIndustryChecker extends HeavyIndustry {

    @Override
    public boolean isAvailableToBuild() {
        if (!super.isAvailableToBuild()) return false;
        return !MS_HeavyIndustryBlock.hasModularFab(market);
    }

    @Override
    public String getUnavailableReason() {
        if (!super.isAvailableToBuild()) return super.getUnavailableReason();
        return MS_HeavyIndustryBlock.REASON;
    }
}

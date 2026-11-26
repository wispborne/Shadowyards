package data.hullmods;

import com.fs.starfarer.api.combat.BaseHullMod;
import com.fs.starfarer.api.combat.MutableShipStatsAPI;
import com.fs.starfarer.api.combat.ShipAPI;
import com.fs.starfarer.api.combat.ShipAPI.HullSize;

public class MS_chargeCycler extends BaseHullMod {
    private final float RATE = 1.15f;
    
    @Override
    public String getDescriptionParam(int index, HullSize hullSize) {
	if (index == 0) {
            return "" + Math.round((RATE - 1) * 100); // round: (RATE - 1) * 100 is 14.999998
        }
        return null;
    }
    
    @Override
    public String getUnapplicableReason(ShipAPI ship) {
        return "Must be installed on a Shadowyards ship";
    }
    
    @Override
    public boolean isApplicableToShip(ShipAPI ship) {
        return (ship.getHullSpec().getHullId().startsWith("ms_"));
    }
    
    @Override
    public void applyEffectsBeforeShipCreation(HullSize hullSize, MutableShipStatsAPI stats, String id) {
        // A stat modifier shows in refit and stacks with other ammo regen bonuses.
        stats.getEnergyAmmoRegenMult().modifyMult(id, RATE);
    }
}

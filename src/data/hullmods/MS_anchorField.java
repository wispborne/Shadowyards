package data.hullmods;

import com.fs.starfarer.api.combat.BaseHullMod;
import com.fs.starfarer.api.combat.MutableShipStatsAPI;
import com.fs.starfarer.api.combat.ShipAPI;
import com.fs.starfarer.api.combat.ShipAPI.HullSize;
import java.util.HashSet;
import java.util.Set;
import org.magiclib.util.MagicIncompatibleHullmods;

public class MS_anchorField extends BaseHullMod {
    public static final float VISIBILITY = 20f;
        
    private static final Set<String> BLOCKED_HULLMODS = new HashSet<>();
    static {
        // These hullmods will automatically be removed
        BLOCKED_HULLMODS.add("converted_hangar");
    }
	
    @Override
    public void applyEffectsBeforeShipCreation(HullSize hullSize, MutableShipStatsAPI stats, String id) {
	stats.getSensorProfile().modifyMult(id, 1 - VISIBILITY * 0.01f);
    }
        
    @Override
    public void applyEffectsAfterShipCreation(ShipAPI ship, String id){
        for (String tmp : BLOCKED_HULLMODS) {
            if (ship.getVariant().getHullMods().contains(tmp)) {
                MagicIncompatibleHullmods.removeHullmodWithWarning(ship.getVariant(), tmp, id);
            }
        }
    }
	
    @Override
    public String getDescriptionParam(int index, HullSize hullSize) {
        if (index == 0) return "" + (int) VISIBILITY + "%";
            return null;
    }
}

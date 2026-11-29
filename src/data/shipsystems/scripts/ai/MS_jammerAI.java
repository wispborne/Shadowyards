package data.shipsystems.scripts.ai;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.combat.CombatEngineAPI;
import com.fs.starfarer.api.combat.ShipAPI;
import com.fs.starfarer.api.combat.ShipSystemAIScript;
import com.fs.starfarer.api.combat.ShipSystemAPI;
import com.fs.starfarer.api.combat.ShipwideAIFlags;
import org.lazywizard.lazylib.MathUtils;
import org.lwjgl.util.vector.Vector2f;
import com.fs.starfarer.api.util.IntervalUtil;

public class MS_jammerAI implements ShipSystemAIScript {

    private ShipSystemAPI system;
    private ShipAPI ship;

    //Sets an interval for once every 1-1.5 seconds. (meaning the code will only run once this interval has elapsed, not every frame)
    private final IntervalUtil tracker = new IntervalUtil(1f, 1.5f);

    @Override
    public void init(ShipAPI ship, ShipSystemAPI system, ShipwideAIFlags flags, CombatEngineAPI engine) {
        this.ship = ship;
        this.system = system;
    }

    @Override
    public void advance(float amount, Vector2f missileDangerDir, Vector2f collisionDangerDir, ShipAPI target) {
        tracker.advance(amount);

        //Once the interval has elapsed...
        if (tracker.intervalElapsed()) {
            //The range at which the jammer works. Should match the radius in MS_jammer.
            float activ_range = 1200f;

            int ships_hostile = 0;
            for (ShipAPI shp : Global.getCombatEngine().getShips()) {
                if (!shp.isAlive()) {
                    continue;
                }
                if (shp.getOwner() != ship.getOwner() && MathUtils.getDistance(shp, ship) <= activ_range) {
                    ships_hostile++;
                }
            }

            float fluxLevel = ship.getFluxTracker().getFluxLevel();

            if (!system.isActive()) {
                //The random check spreads out activations.
                if (ships_hostile >= 3 && fluxLevel <= 0.85f && ((float) Math.random() > 0.25f)) {
                    ship.useSystem();
                }
            } else if (ships_hostile <= 1 || fluxLevel >= 0.9f) {
                //Using a toggle system again turns it off.
                ship.useSystem();
            }
        }
    }
}

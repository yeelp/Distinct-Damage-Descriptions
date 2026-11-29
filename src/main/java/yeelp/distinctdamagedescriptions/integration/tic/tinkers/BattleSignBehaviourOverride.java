package yeelp.distinctdamagedescriptions.integration.tic.tinkers;

import com.google.common.collect.Sets;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.DamageSource;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import yeelp.distinctdamagedescriptions.event.calculation.ShieldBlockEvent;
import yeelp.distinctdamagedescriptions.handlers.Handler;
import yeelp.distinctdamagedescriptions.registries.DDDRegistries;

import java.util.Set;
import java.util.UUID;

public final class BattleSignBehaviourOverride extends Handler {
    private static final Set<UUID> DID_SUCCESSFULLY_BLOCK = Sets.newHashSet();

    @SubscribeEvent(priority = EventPriority.HIGHEST, receiveCanceled = true)
    public void onBattlesignBlock(ShieldBlockEvent evt) {
        if(isNotMelee(evt.getSource())) {
            return;
        }
        if(DDDRegistries.trackers.isTracking("battlesign", evt.getDefender())) {
            DID_SUCCESSFULLY_BLOCK.add(evt.getDefender().getPersistentID());
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void overrideBattlesignUsage(LivingHurtEvent evt) {
        EntityLivingBase defender = evt.getEntityLiving();
        if(!DDDRegistries.trackers.isTracking("battlesign", defender)) {
            return;
        }
        if(isNotMelee(evt.getSource())) {
            return;
        }
        UUID uuid = defender.getPersistentID();
        if(DID_SUCCESSFULLY_BLOCK.remove(uuid)) {
            //we must replicate the reduction behaviour ourselves on a successful block.
            evt.setAmount(evt.getAmount() * 0.7f);
        }
    }

    //We aim to fire after DDD calcs for hurt stage which will allow us to use the modified damage.
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void applyBattleSignReflection(LivingHurtEvent evt) {
        DamageSource src = evt.getSource();
        //apply same checks Battlesign does to determine if damage can be reduced/reflected.
        if(isNotMelee(src)) {
            return;
        }
        EntityLivingBase defender = evt.getEntityLiving();
        Entity attacker = src.getTrueSource();
        //this effectively replicates Battlesign#shouldBlockDamage(Entity) plus a check that the true source exists
        //which BattleSign does as well, but slightly later. We can do it now.
        if(attacker == null || !DDDRegistries.trackers.isTracking("battlesign", defender)) {
            return;
        }
        //BattleSigns (at least in 1.12.2) reflect half the damage dealt.
        //DDD will already have overridden the event damage here
        attacker.attackEntityFrom(DamageSource.causeThornsDamage(defender), evt.getAmount() / 2.0f);
    }

    private static boolean isNotMelee(DamageSource src) {
        return src.isExplosion() || src.isProjectile() || src.isUnblockable() || src.isMagicDamage();
    }
}

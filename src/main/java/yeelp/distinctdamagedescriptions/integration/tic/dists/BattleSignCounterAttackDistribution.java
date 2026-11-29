package yeelp.distinctdamagedescriptions.integration.tic.dists;

import com.google.common.collect.ImmutableSet;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EntityDamageSource;
import yeelp.distinctdamagedescriptions.api.DDDAPI;
import yeelp.distinctdamagedescriptions.api.DDDDamageType;
import yeelp.distinctdamagedescriptions.api.impl.dists.DDDAbstractPredefinedDistribution;
import yeelp.distinctdamagedescriptions.capability.IDDDCombatTracker;
import yeelp.distinctdamagedescriptions.capability.IDamageDistribution;
import yeelp.distinctdamagedescriptions.registries.DDDRegistries;

import javax.annotation.Nonnull;
import java.util.Optional;
import java.util.Set;

public class BattleSignCounterAttackDistribution extends DDDAbstractPredefinedDistribution {

	public BattleSignCounterAttackDistribution() {
		super("battlesignCounter", Source.BUILTIN);
	}

	@Override
	public boolean enabled() {
		return true;
	}

	@Override
	public Set<DDDDamageType> getTypes(@Nonnull DamageSource src, @Nonnull EntityLivingBase target) {
		if(check(src, target)) {
			return getDist((EntityPlayer) src.getTrueSource()).getCategories();
		}
		return ImmutableSet.of();
	}

	@Override
	public Optional<IDamageDistribution> getDamageDistribution(@Nonnull DamageSource src, @Nonnull EntityLivingBase target) {
		if(check(src, target)) {
			return Optional.of(getDist((EntityPlayer) src.getTrueSource()));
		}
		return Optional.empty();
	}

	private static boolean check(DamageSource src, EntityLivingBase target) {
		if(src.getTrueSource() instanceof EntityLivingBase && src instanceof EntityDamageSource) {
			EntityLivingBase entity = (EntityLivingBase) src.getTrueSource();
			EntityDamageSource source = (EntityDamageSource) src;
			//battlesign damage only occurs when already taking damage, as opposed to normal thorns damage, which typically occurs after, so we can check if a calculation is present.
			return DDDAPI.accessor.getDDDCombatTracker(target).map(IDDDCombatTracker::getCurrentCalculation).isPresent() && DDDRegistries.trackers.isTracking("battlesign", entity) && source.getIsThornsDamage();
		}
		return false;
	}

	@SuppressWarnings("OptionalGetWithoutIsPresent")
    private static IDamageDistribution getDist(EntityPlayer player) {
		// safe because the tracker guarantees a battlesign is being held
		return DDDAPI.accessor.getDamageDistribution(player.getActiveItemStack()).get();
	}

	@Override
	public int priority() {
		return Integer.MAX_VALUE;
	}
}

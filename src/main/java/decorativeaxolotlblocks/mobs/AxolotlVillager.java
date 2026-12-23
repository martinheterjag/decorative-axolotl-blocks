package decorativeaxolotlblocks.mobs;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.animal.axolotl.Axolotl;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.npc.villager.VillagerProfession;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;

/**
 * A villager with an axolotl's head and an axolotl's tail fin. It takes jobs, trades, sleeps and
 * breeds like a villager; its children are axolotl villagers too. Each one has a head of a colour of
 * its own, chosen from its id.
 */
public class AxolotlVillager extends Villager {
	public AxolotlVillager(final EntityType<? extends Villager> type, final Level level) {
		super(type, level);
	}

	/**
	 * Counts as a villager where vanilla's villager AI asks for one by type (to breed, gossip, trade
	 * with and look at other villagers), so axolotl villagers live together like villagers.
	 */
	@Override
	public boolean is(final EntityType<?> type) {
		return type == EntityTypes.VILLAGER || super.is(type);
	}

	/** The colour of its head, the same every time for the same villager. */
	public Axolotl.Variant headVariant() {
		Axolotl.Variant[] variants = Axolotl.Variant.values();
		return variants[Math.floorMod(this.getUUID().hashCode(), variants.length)];
	}

	@Override
	public @Nullable Villager getBreedOffspring(final ServerLevel level, final AgeableMob partner) {
		Villager vanilla = super.getBreedOffspring(level, partner);
		AxolotlVillager baby = new AxolotlVillager(AxolotlMobs.VILLAGER, level);
		if (vanilla != null) {
			baby.setVillagerData(vanilla.getVillagerData().withProfession(level.registryAccess(), VillagerProfession.NONE));
		}
		baby.setVillagerDataFinalized(true);
		return baby;
	}
}

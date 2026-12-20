package decorativeaxolotlblocks.chests;

import java.util.List;

import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.entity.ContainerUser;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.ChestLidController;
import net.minecraft.world.level.block.entity.ContainerOpenersCounter;
import net.minecraft.world.level.block.entity.LidBlockEntity;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/** The contents of an axolotl chest: 54 slots, as many as a double chest, opened and animated like a chest. */
public class AxolotlChestBlockEntity extends RandomizableContainerBlockEntity implements LidBlockEntity {
	public static final int SIZE = 54;
	private static final int EVENT_SET_OPEN_COUNT = 1;
	private static final Component DEFAULT_NAME = Component.translatable("container.decorative_axolotl_blocks.axolotl_chest");

	private NonNullList<ItemStack> items = NonNullList.withSize(SIZE, ItemStack.EMPTY);
	private final ChestLidController lid = new ChestLidController();
	private final ContainerOpenersCounter openers = new ContainerOpenersCounter() {
		@Override
		protected void onOpen(final Level level, final BlockPos pos, final BlockState state) {
			playSound(level, pos, SoundEvents.CHEST_OPEN);
		}

		@Override
		protected void onClose(final Level level, final BlockPos pos, final BlockState state) {
			playSound(level, pos, SoundEvents.CHEST_CLOSE);
		}

		@Override
		protected void openerCountChanged(final Level level, final BlockPos pos, final BlockState state, final int previous, final int current) {
			level.blockEvent(pos, state.getBlock(), EVENT_SET_OPEN_COUNT, current);
		}

		@Override
		public boolean isOwnContainer(final Player player) {
			return player.containerMenu instanceof ChestMenu menu && menu.getContainer() == AxolotlChestBlockEntity.this;
		}
	};

	public AxolotlChestBlockEntity(final BlockPos pos, final BlockState state) {
		super(AxolotlChests.BLOCK_ENTITY, pos, state);
	}

	@Override
	public int getContainerSize() {
		return SIZE;
	}

	@Override
	protected Component getDefaultName() {
		return DEFAULT_NAME;
	}

	@Override
	protected void loadAdditional(final ValueInput input) {
		super.loadAdditional(input);
		this.items = NonNullList.withSize(SIZE, ItemStack.EMPTY);
		if (!this.tryLoadLootTable(input)) {
			ContainerHelper.loadAllItems(input, this.items);
		}
	}

	@Override
	protected void saveAdditional(final ValueOutput output) {
		super.saveAdditional(output);
		if (!this.trySaveLootTable(output)) {
			ContainerHelper.saveAllItems(output, this.items);
		}
	}

	public static void lidAnimateTick(final Level level, final BlockPos pos, final BlockState state, final AxolotlChestBlockEntity chest) {
		chest.lid.tickLid();
	}

	private static void playSound(Level level, BlockPos pos, SoundEvent sound) {
		level.playSound(null, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, sound, SoundSource.BLOCKS, 0.5F,
			level.getRandom().nextFloat() * 0.1F + 0.9F);
	}

	@Override
	public boolean triggerEvent(final int b0, final int b1) {
		if (b0 == EVENT_SET_OPEN_COUNT) {
			this.lid.shouldBeOpen(b1 > 0);
			return true;
		}
		return super.triggerEvent(b0, b1);
	}

	@Override
	public void startOpen(final ContainerUser user) {
		if (!this.remove && !user.getLivingEntity().isSpectator()) {
			this.openers.incrementOpeners(user.getLivingEntity(), this.getLevel(), this.getBlockPos(), this.getBlockState(), user.getContainerInteractionRange());
		}
	}

	@Override
	public void stopOpen(final ContainerUser user) {
		if (!this.remove && !user.getLivingEntity().isSpectator()) {
			this.openers.decrementOpeners(user.getLivingEntity(), this.getLevel(), this.getBlockPos(), this.getBlockState());
		}
	}

	@Override
	public List<ContainerUser> getEntitiesWithContainerOpen() {
		return this.openers.getEntitiesWithContainerOpen(this.getLevel(), this.getBlockPos());
	}

	public int openerCount() {
		return this.openers.getOpenerCount();
	}

	public void recheckOpen() {
		if (!this.remove) {
			this.openers.recheckOpeners(this.getLevel(), this.getBlockPos(), this.getBlockState());
		}
	}

	@Override
	protected NonNullList<ItemStack> getItems() {
		return this.items;
	}

	@Override
	protected void setItems(final NonNullList<ItemStack> items) {
		this.items = items;
	}

	@Override
	public float getOpenNess(final float partialTicks) {
		return this.lid.getOpenness(partialTicks);
	}

	@Override
	protected AbstractContainerMenu createMenu(final int containerId, final Inventory inventory) {
		return ChestMenu.sixRows(containerId, inventory, this);
	}
}

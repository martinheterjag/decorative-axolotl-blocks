package decorativeaxolotlblocks;

import com.mojang.serialization.Codec;

import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;

/** The metal an axolotl statue is made of. Each statue is crafted from 8 blocks of its metal and a bucket of axolotl. */
public enum StatueMaterial implements StringRepresentable {
	GOLD("gold", "golden_axolotl_statue", "gold_block", "diamond_block", MapColor.GOLD, NoteBlockInstrument.BELL, "needs_iron_tool"),
	IRON("iron", "iron_axolotl_statue", "iron_block", "gold_block", MapColor.METAL, NoteBlockInstrument.IRON_XYLOPHONE, "needs_stone_tool"),
	COPPER("copper", "copper_axolotl_statue", "copper_block", "iron_block", MapColor.COLOR_ORANGE, NoteBlockInstrument.HARP, "needs_stone_tool");

	private final String name;
	private final String blockName;
	private final String metalBlock;
	private final String eyeBlock;
	private final MapColor mapColor;
	private final NoteBlockInstrument instrument;
	private final String toolTag;

	StatueMaterial(String name, String blockName, String metalBlock, String eyeBlock, MapColor mapColor, NoteBlockInstrument instrument, String toolTag) {
		this.name = name;
		this.blockName = blockName;
		this.metalBlock = metalBlock;
		this.eyeBlock = eyeBlock;
		this.mapColor = mapColor;
		this.instrument = instrument;
		this.toolTag = toolTag;
	}

	@Override
	public String getSerializedName() {
		return name;
	}

	/** Block id path, e.g. {@code golden_axolotl_statue}. */
	public String blockName() {
		return blockName;
	}

	/** The vanilla block the statue is made of, e.g. {@code gold_block}. */
	public String metalBlock() {
		return metalBlock;
	}

	/** The vanilla block the eyes are made of, a different one so they stand out: diamond on gold, gold on iron, iron on copper. */
	public String eyeBlock() {
		return eyeBlock;
	}

	public MapColor mapColor() {
		return mapColor;
	}

	public NoteBlockInstrument instrument() {
		return instrument;
	}

	public SoundType sound() {
		return this == COPPER ? SoundType.COPPER : SoundType.METAL;
	}

	public static final Codec<StatueMaterial> CODEC = StringRepresentable.fromEnum(StatueMaterial::values);
}

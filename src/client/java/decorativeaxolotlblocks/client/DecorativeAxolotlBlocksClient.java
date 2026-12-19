package decorativeaxolotlblocks.client;

import decorativeaxolotlblocks.DecorativeAxolotlBlocks;
import decorativeaxolotlblocks.ModBlocks;
import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.minecraft.client.renderer.special.SpecialModelRenderers;

public class DecorativeAxolotlBlocksClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		BlockEntityRenderers.register(ModBlocks.AXOLOTL_GLASS_BLOCK_ENTITY, AxolotlGlassRenderer::new);
		SpecialModelRenderers.ID_MAPPER.put(DecorativeAxolotlBlocks.id("stuffed_axolotl"), StuffedAxolotlSpecialRenderer.Unbaked.MAP_CODEC);
	}
}

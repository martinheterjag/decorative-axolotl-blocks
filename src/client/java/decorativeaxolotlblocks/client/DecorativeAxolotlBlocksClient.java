package decorativeaxolotlblocks.client;

import java.util.LinkedHashSet;
import java.util.Set;

import decorativeaxolotlblocks.DecorativeAxolotlBlocks;
import decorativeaxolotlblocks.ModBlocks;
import decorativeaxolotlblocks.StatueMaterial;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.minecraft.client.renderer.special.SpecialModelRenderers;

public class DecorativeAxolotlBlocksClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		BlockEntityRenderers.register(ModBlocks.AXOLOTL_GLASS_BLOCK_ENTITY, AxolotlGlassRenderer::new);
		BlockEntityRenderers.register(ModBlocks.AXOLOTL_STATUE_BLOCK_ENTITY, AxolotlStatueRenderer::new);
		SpecialModelRenderers.ID_MAPPER.put(DecorativeAxolotlBlocks.id("stuffed_axolotl"), StuffedAxolotlSpecialRenderer.Unbaked.MAP_CODEC);
		SpecialModelRenderers.ID_MAPPER.put(DecorativeAxolotlBlocks.id("axolotl_statue"), AxolotlStatueSpecialRenderer.Unbaked.MAP_CODEC);
		// Statue textures are generated from the metal block textures; the texture manager rebuilds them on every resource reload.
		ClientLifecycleEvents.CLIENT_STARTED.register(client -> {
			Set<String> blocks = new LinkedHashSet<>();
			for (StatueMaterial material : StatueMaterial.values()) {
				blocks.add(material.metalBlock());
				blocks.add(material.eyeBlock());
			}
			for (String block : blocks) {
				client.getTextureManager().registerAndLoad(AxolotlStatueTexture.id(block), new AxolotlStatueTexture(block));
			}
		});
	}
}

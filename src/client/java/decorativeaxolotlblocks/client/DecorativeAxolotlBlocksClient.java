package decorativeaxolotlblocks.client;

import java.util.LinkedHashSet;
import java.util.Set;

import decorativeaxolotlblocks.DecorativeAxolotlBlocks;
import decorativeaxolotlblocks.ModBlocks;
import decorativeaxolotlblocks.StatueMaterial;
import decorativeaxolotlblocks.client.vehicle.AxolotlBoatRenderer;
import decorativeaxolotlblocks.client.vehicle.AxolotlMinecartRenderer;
import decorativeaxolotlblocks.client.vehicle.AxolotlVehicleModels;
import decorativeaxolotlblocks.client.vehicle.AxolotlVehicleTexture;
import decorativeaxolotlblocks.client.vehicle.VehicleKind;
import decorativeaxolotlblocks.vehicle.AxolotlVehicles;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.animal.axolotl.Axolotl;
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
		registerVehicles();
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
			for (Axolotl.Variant variant : Axolotl.Variant.values()) {
				for (VehicleKind kind : VehicleKind.values()) {
					client.getTextureManager().registerAndLoad(AxolotlVehicleTexture.id(kind, variant), new AxolotlVehicleTexture(kind, variant));
				}
			}
		});
	}

	private static void registerVehicles() {
		for (Axolotl.Variant variant : Axolotl.Variant.values()) {
			ModelLayerLocation minecartLayer = new ModelLayerLocation(DecorativeAxolotlBlocks.id(VehicleKind.MINECART.path(variant)), "main");
			ModelLayerRegistry.registerModelLayer(minecartLayer, AxolotlVehicleModels::minecart);
			Identifier minecartTexture = AxolotlVehicleTexture.id(VehicleKind.MINECART, variant);
			EntityRendererRegistry.register(AxolotlVehicles.MINECARTS.get(variant),
				context -> new AxolotlMinecartRenderer(context, minecartLayer, minecartTexture));

			ModelLayerLocation boatLayer = new ModelLayerLocation(DecorativeAxolotlBlocks.id(VehicleKind.BOAT.path(variant)), "main");
			ModelLayerRegistry.registerModelLayer(boatLayer, AxolotlVehicleModels::boat);
			EntityRendererRegistry.register(AxolotlVehicles.BOATS.get(variant), context -> new AxolotlBoatRenderer(context, boatLayer));
		}
	}
}

package decorativeaxolotlblocks.client;

import java.util.LinkedHashSet;
import java.util.Set;

import decorativeaxolotlblocks.client.dragon.AxolotlDragonRenderer;
import decorativeaxolotlblocks.dimension.AxolotlDragons;
import decorativeaxolotlblocks.DecorativeAxolotlBlocks;
import decorativeaxolotlblocks.ModBlocks;
import decorativeaxolotlblocks.StatueMaterial;
import decorativeaxolotlblocks.client.vehicle.AxolotlBoatRenderer;
import decorativeaxolotlblocks.client.vehicle.AxolotlMinecartRenderer;
import decorativeaxolotlblocks.client.vehicle.AxolotlVehicleModels;
import decorativeaxolotlblocks.client.vehicle.AxolotlVehicleTexture;
import decorativeaxolotlblocks.client.vehicle.VehicleKind;
import decorativeaxolotlblocks.vehicle.AxolotlVehicles;
import decorativeaxolotlblocks.client.chest.AxolotlChestLidModel;
import decorativeaxolotlblocks.client.chest.AxolotlChestRenderer;
import decorativeaxolotlblocks.client.chest.AxolotlChestTexture;
import decorativeaxolotlblocks.client.lantern.AxolotlLanternModels;
import decorativeaxolotlblocks.client.lantern.AxolotlLanternRenderer;
import decorativeaxolotlblocks.client.lantern.AxolotlLanternSpecialRenderer;
import decorativeaxolotlblocks.lanterns.AxolotlLanterns;
import decorativeaxolotlblocks.client.pot.PottedAxolotlRenderer;
import decorativeaxolotlblocks.client.pot.PottedAxolotlSpecialRenderer;
import decorativeaxolotlblocks.pots.AxolotlPots;
import decorativeaxolotlblocks.chests.AxolotlChests;
import decorativeaxolotlblocks.client.mob.AxolotlMobRenderers;
import decorativeaxolotlblocks.client.mob.MobTextures;
import decorativeaxolotlblocks.mobs.AxolotlMobs;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import decorativeaxolotlblocks.client.clothing.ClothingModels;
import decorativeaxolotlblocks.client.cushion.AxolotlCushionModel;
import decorativeaxolotlblocks.client.cushion.AxolotlCushionRenderer;
import decorativeaxolotlblocks.client.cushion.AxolotlCushionTexture;
import decorativeaxolotlblocks.cushions.AxolotlCushions;
import decorativeaxolotlblocks.client.clothing.ClothingTextures;
import decorativeaxolotlblocks.client.clothing.GeneratedTexture;
import decorativeaxolotlblocks.client.clothing.HoodRenderer;
import decorativeaxolotlblocks.client.clothing.PantsRenderer;
import decorativeaxolotlblocks.client.clothing.SlipperRenderer;
import decorativeaxolotlblocks.clothing.AxolotlClothing;
import decorativeaxolotlblocks.clothing.ClothingPiece;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.ArmorRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayers;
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
		ModelLayerLocation dragonLayer = new ModelLayerLocation(DecorativeAxolotlBlocks.id("axolotl_dragon"), "main");
		ModelLayerRegistry.registerModelLayer(dragonLayer, decorativeaxolotlblocks.client.dragon.AxolotlDragonModel::createLayer);
		EntityRendererRegistry.register(AxolotlDragons.TYPE, context -> new AxolotlDragonRenderer(context, dragonLayer));
		BlockEntityRenderers.register(ModBlocks.AXOLOTL_GLASS_BLOCK_ENTITY, AxolotlGlassRenderer::new);
		BlockEntityRenderers.register(ModBlocks.AXOLOTL_STATUE_BLOCK_ENTITY, AxolotlStatueRenderer::new);
		SpecialModelRenderers.ID_MAPPER.put(DecorativeAxolotlBlocks.id("stuffed_axolotl"), StuffedAxolotlSpecialRenderer.Unbaked.MAP_CODEC);
		SpecialModelRenderers.ID_MAPPER.put(DecorativeAxolotlBlocks.id("axolotl_statue"), AxolotlStatueSpecialRenderer.Unbaked.MAP_CODEC);
		SpecialModelRenderers.ID_MAPPER.put(DecorativeAxolotlBlocks.id("axolotl_lantern"), AxolotlLanternSpecialRenderer.Unbaked.MAP_CODEC);
		BlockEntityRenderers.register(AxolotlLanterns.BLOCK_ENTITY, AxolotlLanternRenderer::new);
		SpecialModelRenderers.ID_MAPPER.put(DecorativeAxolotlBlocks.id("potted_axolotl"), PottedAxolotlSpecialRenderer.Unbaked.MAP_CODEC);
		BlockEntityRenderers.register(AxolotlPots.BLOCK_ENTITY, PottedAxolotlRenderer::new);
		registerVehicles();
		registerClothing();
		EntityRendererRegistry.register(AxolotlMobs.COW, AxolotlMobRenderers.Cow::new);
		EntityRendererRegistry.register(AxolotlMobs.HORSE, AxolotlMobRenderers.Horse::new);
		EntityRendererRegistry.register(AxolotlMobs.SHEEP, AxolotlMobRenderers.Sheep::new);
		EntityRendererRegistry.register(AxolotlMobs.TURTLE, AxolotlMobRenderers.Turtle::new);
		EntityRendererRegistry.register(AxolotlMobs.ENDERLOTL, AxolotlMobRenderers.Enderlotl::new);
		EntityRendererRegistry.register(AxolotlMobs.VILLAGER, AxolotlMobRenderers.Villager::new);
		AxolotlBedColors.register();
		ModelLayerLocation chestLayer = new ModelLayerLocation(DecorativeAxolotlBlocks.id("axolotl_chest_lid"), "main");
		ModelLayerRegistry.registerModelLayer(chestLayer, AxolotlChestLidModel::createLayer);
		BlockEntityRenderers.register(AxolotlChests.BLOCK_ENTITY, context -> new AxolotlChestRenderer(context, chestLayer));
		ModelLayerLocation cushionLayer = new ModelLayerLocation(DecorativeAxolotlBlocks.id("axolotl_cushion"), "main");
		ModelLayerRegistry.registerModelLayer(cushionLayer, AxolotlCushionModel::createLayer);
		for (Axolotl.Variant variant : Axolotl.Variant.values()) {
			EntityRendererRegistry.register(AxolotlCushions.TYPES.get(variant), context -> new AxolotlCushionRenderer(context, cushionLayer, variant));
		}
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
			for (MobTextures texture : MobTextures.values()) {
				registerTexture(client, texture.id(false), r -> texture.paint(r, false));
				if (texture.hasBaby()) {
					registerTexture(client, texture.id(true), r -> texture.paint(r, true));
				}
			}
			for (Axolotl.Variant variant : Axolotl.Variant.values()) {
				registerTexture(client, ClothingTextures.armorTexture("humanoid", variant), r -> ClothingTextures.sweater(r, variant));
				registerTexture(client, ClothingTextures.armorTexture("humanoid_leggings", variant), r -> ClothingTextures.pants(r, variant));
				registerTexture(client, ClothingTextures.hoodTexture(variant), r -> ClothingTextures.hood(r, variant));
				registerTexture(client, AxolotlCushionTexture.id(variant), r -> AxolotlCushionTexture.paint(r, variant));
				registerTexture(client, AxolotlChestTexture.id(variant), r -> AxolotlChestTexture.paint(r, variant));
				for (boolean baby : new boolean[] {false, true}) {
					for (boolean soul : new boolean[] {false, true}) {
						registerTexture(client, AxolotlLanternModels.glowTexture(variant, baby, soul), r -> AxolotlLanternModels.paintGlow(r, variant, baby, soul));
					}
				}
				for (VehicleKind kind : VehicleKind.values()) {
					client.getTextureManager().registerAndLoad(AxolotlVehicleTexture.id(kind, variant), new AxolotlVehicleTexture(kind, variant));
				}
			}
		});
	}

	private static void registerTexture(Minecraft client, Identifier id, GeneratedTexture.Painter painter) {
		client.getTextureManager().registerAndLoad(id, new GeneratedTexture(id, painter));
	}

	/**
	 * Sweaters and pants are drawn by vanilla from their equipment asset and generated textures.
	 * Hoods and slippers have their own shapes, so they get armour renderers.
	 */
	private static void registerClothing() {
		ModelLayerLocation hoodLayer = new ModelLayerLocation(DecorativeAxolotlBlocks.id("axolotl_hood"), "main");
		ModelLayerLocation legsLayer = new ModelLayerLocation(DecorativeAxolotlBlocks.id("axolotl_slippers"), "main");
		ModelLayerRegistry.registerModelLayer(hoodLayer, ClothingModels::hood);
		ModelLayerRegistry.registerModelLayer(legsLayer, ClothingModels::legs);
		ModelLayerRegistry.registerModelLayer(ClothingModels.TAIL_LAYER, ClothingModels::tail);
		for (Axolotl.Variant variant : Axolotl.Variant.values()) {
			ArmorRenderer.register(context -> new HoodRenderer(new HumanoidModel<>(FlatFaces.showFrontFromBehind(context.bakeLayer(hoodLayer))), ClothingTextures.hoodTexture(variant)),
				AxolotlClothing.item(ClothingPiece.HOOD, variant));
			ArmorRenderer.register(context -> new SlipperRenderer(new HumanoidModel<>(context.bakeLayer(legsLayer)),
					new StuffedAdultAxolotlModel(FlatFaces.showFrontFromBehind(context.bakeLayer(ModelLayers.AXOLOTL)), 0.0F, SlipperRenderer.TAIL_LIFT), variant),
				AxolotlClothing.item(ClothingPiece.SLIPPERS, variant));
			ArmorRenderer.register(context -> new PantsRenderer(context, ClothingTextures.hoodTexture(variant)), AxolotlClothing.item(ClothingPiece.PANTS, variant));
		}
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

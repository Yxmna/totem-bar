package io.github.yxmna.totembar;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Items;

public class TotemBarClient implements ClientModInitializer {

	private static final Identifier LAYER_ID = Identifier.fromNamespaceAndPath("totembar", "totem_bar");

	private static final Identifier TEX_FULL  = Identifier.fromNamespaceAndPath("totembar", "textures/gui/sprites/totem.png");
	private static final Identifier TEX_EMPTY = Identifier.fromNamespaceAndPath("totembar", "textures/gui/sprites/totem_empty.png");

	@Override
	public void onInitializeClient() {
		TotemBarConfig.load();
		HudElementRegistry.attachElementAfter(
				VanillaHudElements.FOOD_BAR,
				LAYER_ID,
				TotemBarClient::render
		);
	}

	private static void render(GuiGraphicsExtractor ctx, DeltaTracker tickCounter) {
		if (!TotemBarConfig.enabled) return;

		Minecraft client = Minecraft.getInstance();
		if (client.player == null || client.gui.hud.isHidden()) return;
		if (client.player.isCreative() || client.player.isSpectator()) return;

		int totInventory = 0;
		var inventory = client.player.getInventory();
		for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
			if (inventory.getItem(slot).is(Items.TOTEM_OF_UNDYING)) {
				totInventory += inventory.getItem(slot).count();
			}
		}
		int handTotems = 0;
		if (client.player.getMainHandItem().is(Items.TOTEM_OF_UNDYING)) handTotems++;
		if (client.player.getOffhandItem().is(Items.TOTEM_OF_UNDYING)) handTotems++;

		drawIcons(ctx, totInventory, handTotems);
	}

	private static void drawIcons(GuiGraphicsExtractor ctx, int totInventory, int hand) {
		int iconSize = 9;
		int xSpace = -1;
		int ySpace = 1;
		int yOffset = 30;
		int xOffset = 91;

		int step = iconSize + xSpace;
		int total = Math.min(totInventory, 10);
		if (TotemBarConfig.renderMode == TotemBarConfig.RenderMode.INVENTORY_ONLY) {
			total = total - hand;
		}
		if (total <= 0) return;

		Minecraft client = Minecraft.getInstance();
		int sw = ctx.guiWidth();
		int sh = ctx.guiHeight();

		int rightEdge = sw / 2 + xOffset;
		int totalWidth = iconSize + (total - 1) * step;
		int x0 = rightEdge - totalWidth;

		int y = sh - yOffset - ySpace - (iconSize * 2);
		y -= getTotemBarYOffset(client, iconSize + ySpace);

		for (int i = 0; i < total; i++) {
			boolean isFull = switch (TotemBarConfig.renderMode) {
				case INVENTORY_ONLY -> true;
				case COMBINED -> i >= (total - hand);
			};
			Identifier tex = isFull ? TEX_FULL : TEX_EMPTY;

			ctx.blit(
					tex,
					x0 + i * step,
					y,
					x0 + i * step + iconSize,
					y + iconSize,
					0f, 1f, 0f, 1f
			);
		}
	}

	private static int getTotemBarYOffset(Minecraft client, int spacing) {
		if (client.player == null) return 0;
		int offset = TotemBarConfig.yOffset;

		boolean airBar = client.player.isUnderWater() || client.player.getAirSupply() < client.player.getMaxAirSupply();
		if (airBar) offset += spacing;

		var vehicle = client.player.getVehicle();
		if (vehicle instanceof LivingEntity mount) {
			float hp = mount.getMaxHealth();
			if (hp > 0f) {
				if (hp > 20f) {
					int extraLines = (int) Math.ceil((hp - 20f) / 20f);
					offset += extraLines * spacing;
				}
				if (FabricLoader.getInstance().isModLoaded("bettermounthud")) {
					offset += spacing;
				}
			}
		}
		return offset;
	}
}

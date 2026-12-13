package de.donutfinance;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class FinanceHudMod implements ClientModInitializer {
	public static final String MOD_ID = "donut-finance-hud";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	/** Menue erst im naechsten Tick oeffnen, sonst schliesst der Chat es sofort wieder. */
	private static boolean openNextTick = false;

	@Override
	public void onInitializeClient() {
		Parser.load();

		// Kleine Leiste oben links
		HudElementRegistry.attachElementBefore(
			VanillaHudElements.CHAT,
			Identifier.fromNamespaceAndPath(MOD_ID, "finance_bar"),
			HudBar::extract
		);

		// Jede Server-Nachricht pruefen und direkt verrechnen
		ClientReceiveMessageEvents.GAME.register((message, overlay) -> {
			if (overlay) return;
			Parser.handle(message.getString());
		});

		// /fin  -> Menue auf; /fin reload | debug | reset
		ClientCommandRegistrationCallback.EVENT.register((dispatcher, buildContext) ->
			dispatcher.register(ClientCommands.literal("fin")
				.executes(ctx -> {
					openNextTick = true;
					return 1;
				})
				.then(ClientCommands.literal("reload").executes(ctx -> {
					Parser.load();
					ctx.getSource().sendFeedback(Component.literal("Muster neu geladen."));
					return 1;
				}))
				.then(ClientCommands.literal("debug").executes(ctx -> {
					Parser.debug = !Parser.debug;
					ctx.getSource().sendFeedback(Component.literal(
						"Debug " + (Parser.debug ? "an (nicht erkannte $-Nachrichten stehen in logs/latest.log)" : "aus")));
					return 1;
				}))
				.then(ClientCommands.literal("reset").executes(ctx -> {
					Ledger.clearToday();
					ctx.getSource().sendFeedback(Component.literal("Heutige Eintraege geloescht."));
					return 1;
				}))
			));

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			if (openNextTick) {
				openNextTick = false;
				Minecraft.getInstance().gui.setScreen(new FinanceScreen());
			}
		});
	}
}

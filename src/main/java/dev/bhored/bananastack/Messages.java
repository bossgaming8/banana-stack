package dev.bhored.bananastack;

import java.util.List;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerPlayer;

/**
 * Everything Banana Stack says to players, in the Banana Sandwich chat colours (owner's V1 on the missed-lines sheet,
 * 21 Dec 2026): names white, action-bar words and dots quiet grey, chat sentences light grey, buttons aqua and
 * underlined, nothing gold, yellow or bold. A chat line starts with the source word {@code [Stack]}.
 */
final class Messages {
	/** Player names, and keys and commands in chat. */
	static final int NAME = 0xFFFFFF;
	/** Action-bar words, the dots between them, and keys in the action bar. */
	static final int QUIET = 0x9AA5B5;
	/** Sentences in chat. */
	static final int BODY = 0xC3CCD8;
	/** The brackets around the source word. */
	static final int BRACKET = 0x8E98A8;
	/** The source word {@code Stack}, and "on". */
	static final int MINT = 0x9BFFCB;
	/** Buttons: underlined, never bold. */
	static final int BUTTON = 0x7FE3FF;

	private Messages() {
	}

	/** Action-bar words. */
	static MutableComponent text(String text) {
		return Component.literal(text).withColor(QUIET);
	}

	/** Chat sentences. */
	static MutableComponent body(String text) {
		return Component.literal(text).withColor(BODY);
	}

	static MutableComponent name(ServerPlayer player) {
		return Component.literal(player.getPlainTextName()).withColor(NAME);
	}

	/** A key in the action bar, as quiet as the words around it ("Riding Bhored · Shift to hop off"). */
	static MutableComponent key(String key) {
		return Component.keybind(key).withColor(QUIET);
	}

	/** A key in chat, white. */
	static MutableComponent chatKey(String key) {
		return Component.keybind(key).withColor(NAME);
	}

	/** {@code [Stack] } at the start of a chat line. */
	static MutableComponent source() {
		return Component.literal("[").withColor(BRACKET)
			.append(Component.literal("Stack").withColor(MINT))
			.append(Component.literal("] ").withColor(BRACKET));
	}

	/** An aqua underlined button that runs {@code command}. */
	static MutableComponent button(String label, String command, String hover) {
		return Component.literal(label).withStyle(style -> style
			.withColor(BUTTON)
			.withUnderlined(true)
			.withClickEvent(new ClickEvent.RunCommand(command))
			.withHoverEvent(new HoverEvent.ShowText(body(hover))));
	}

	private static MutableComponent dot() {
		return Component.literal(" · ").withColor(QUIET);
	}

	private static void actionBar(ServerPlayer player, Component message) {
		if (StackConfig.get().messages) {
			player.sendOverlayMessage(message);
		}
	}

	static void mounted(ServerPlayer rider, ServerPlayer top, ServerPlayer bottom, int size) {
		MutableComponent riding = size <= 2
			? text("Riding ").append(name(top))
			: text("Stacked on ").append(name(top)).append(dot()).append(text(size + " high"));
		actionBar(rider, riding.append(dot()).append(key("key.sneak")).append(text(" to hop off")));

		if (top == bottom) {
			actionBar(top, name(rider).append(text(" hopped on")).append(dot()).append(key("key.sneak")).append(text(" to shake them off")));
			return;
		}
		actionBar(top, name(rider).append(text(" is riding on you")));
		actionBar(bottom, name(rider).append(text(" joined your stack")).append(dot()).append(text(size + " high")));
	}

	/** Told once a session to anyone who gets ridden, so nobody has to put up with it without knowing how to stop it. */
	static void howToStop(ServerPlayer player) {
		if (!StackConfig.get().messages) {
			return;
		}
		player.sendSystemMessage(source()
			.append(chatKey("key.sneak"))
			.append(body(" shakes everyone off your head. Rather not be ridden? "))
			.append(button("/stack off", "/stack off", "Stop people from riding you")));
	}

	static void refused(ServerPlayer rider, Mounting.Refusal refusal, ServerPlayer other, int maxStackSize) {
		actionBar(rider, switch (refusal) {
			case TURNED_OFF -> name(other).append(text(" has riding turned off"));
			case NOT_ALLOWED -> text("You're not allowed to ride other players");
			case NOT_BEHIND -> text("Get behind ").append(name(other)).append(text(" to hop on"));
			case BUSY -> name(other).append(text(" can't carry anyone right now"));
			case FULL -> text("This stack is full (" + maxStackSize + " max)");
			case NO_ROOM -> text("No room up there");
		});
	}

	static void dropped(List<ServerPlayer> riders, ServerPlayer cause, Stacks.Reason reason) {
		for (ServerPlayer rider : riders) {
			MutableComponent message = switch (reason) {
				case SHAKEN_OFF -> name(cause).append(text(" shook everyone off"));
				case BUMPED -> text("Bonk! No room up there");
				case TURNED_OFF -> name(cause).append(text(" turned riding off"));
				case TELEPORTED -> name(cause).append(text(" teleported away"));
				case LEFT_GAME -> name(cause).append(text(" left the game"));
				case DIED -> name(cause).append(text(" can't carry you any more"));
				case UNAVAILABLE -> text("The stack came apart");
			};
			actionBar(rider, message);
		}
		if (reason == Stacks.Reason.SHAKEN_OFF && !riders.isEmpty()) {
			actionBar(cause, text(riders.size() == 1 ? "Shook off 1 rider" : "Shook off " + riders.size() + " riders"));
		}
	}
}

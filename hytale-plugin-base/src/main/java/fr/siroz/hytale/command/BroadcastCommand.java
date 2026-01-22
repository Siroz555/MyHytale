package fr.siroz.hytale.command;

import com.hypixel.hytale.codec.validation.Validators;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.protocol.SoundCategory;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.asset.type.soundevent.config.SoundEvent;
import com.hypixel.hytale.server.core.command.system.AbstractCommand;
import com.hypixel.hytale.server.core.command.system.CommandContext;
import com.hypixel.hytale.server.core.command.system.arguments.system.RequiredArg;
import com.hypixel.hytale.server.core.command.system.arguments.types.ArgTypes;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.Universe;
import com.hypixel.hytale.server.core.universe.world.SoundUtil;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import com.hypixel.hytale.server.core.util.EventTitleUtil;
import java.awt.Color;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import javax.annotation.Nonnull;

public final class BroadcastCommand extends AbstractCommand {

	private final RequiredArg<String> titleArg;
	private final RequiredArg<String> subtitleArg;

	public BroadcastCommand() {
		super("broadcast", "Broadcast command");
		this.setPermissionGroups("OP");
		this.titleArg = this.withRequiredArg("title", "The title message to broadcast", ArgTypes.STRING)
				.addValidator(Validators.nonEmptyString());
		this.subtitleArg = this.withRequiredArg("subtitle", "The subtitle message to broadcast", ArgTypes.STRING)
				.addValidator(Validators.nonEmptyString());
	}

	@Nonnull
	@Override
	protected CompletableFuture<Void> execute(@Nonnull CommandContext context) {
		String title = context.get(titleArg);
		String subtitle = context.get(subtitleArg);

		Universe universe = Universe.get();
		for (PlayerRef playerRef : universe.getPlayers()) {
			UUID uuid = playerRef.getWorldUuid();
			if (uuid == null) continue;

			World world = universe.getWorld(uuid);
			if (world == null) continue;

			EntityStore store = world.getEntityStore();
			Ref<EntityStore> entityRef = playerRef.getReference();
			if (entityRef == null) continue;

			EventTitleUtil.showEventTitleToPlayer(playerRef, Message.raw(title), Message.raw(subtitle), true);
			// Discovery_Z1_Medium_Stereo
			int soundIndex = SoundEvent.getAssetMap().getIndex("SFX_Discovery_Z1_Medium");
			SoundUtil.playSoundEvent2d(entityRef, soundIndex, SoundCategory.UI, store.getStore());
		}

		context.sendMessage(Message.raw("Successfully broadcasted!").color(Color.GREEN));
		return CompletableFuture.completedFuture(null);
	}
}

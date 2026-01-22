package fr.siroz.hytale.command;

import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.command.system.CommandContext;
import com.hypixel.hytale.server.core.command.system.basecommands.AbstractPlayerCommand;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import fr.siroz.hytale.HytalePlugin;
import fr.siroz.hytale.config.PluginConfig;
import java.awt.Color;
import javax.annotation.Nonnull;

public final class MainCommand extends AbstractPlayerCommand {

	public MainCommand() {
		super("myHytale", "MyHytale Main Command");
		this.setPermissionGroups("OP");
		this.addSubCommand(new ConfigCommandCollection());
	}

	@Override
	protected void execute(@Nonnull CommandContext context, @Nonnull Store<EntityStore> store, @Nonnull Ref<EntityStore> ref, @Nonnull PlayerRef playerRef, @Nonnull World world) {
		PluginConfig config = HytalePlugin.get().getConfig().get();
		sendStatusMessage(playerRef, "Magnet", config.isMagnetEnabled());
		sendStatusMessage(playerRef, "Notify", config.isNotifyEnabled());
	}

	private void sendStatusMessage(@Nonnull PlayerRef playerRef, String name, boolean enabled) {
		String status = enabled ? "ON" : "OFF";
		Color color = enabled ? Color.GREEN : Color.RED;
		playerRef.sendMessage(Message.raw(" - " + name + ": ").insert(Message.raw(status).color(color)));
	}
}

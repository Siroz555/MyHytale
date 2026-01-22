package fr.siroz.hytale.command;

import com.hypixel.hytale.common.util.StringUtil;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.command.system.CommandContext;
import com.hypixel.hytale.server.core.command.system.arguments.system.RequiredArg;
import com.hypixel.hytale.server.core.command.system.arguments.types.ArgTypes;
import com.hypixel.hytale.server.core.command.system.basecommands.AbstractCommandCollection;
import com.hypixel.hytale.server.core.command.system.basecommands.AbstractPlayerCommand;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import fr.siroz.hytale.HytalePlugin;
import fr.siroz.hytale.config.PluginConfig;
import java.awt.Color;
import java.util.function.BiConsumer;
import java.util.function.Predicate;
import javax.annotation.Nonnull;

final class ConfigCommandCollection extends AbstractCommandCollection {

	ConfigCommandCollection() {
		super("config", "Manage MyHytale configuration");
		this.requirePermission("OP");

		this.addToggleCommand("magnet", "Toggle magnet",
				PluginConfig::isMagnetEnabled,
				PluginConfig::setMagnetEnabled
		);
		this.addToggleCommand("notify", "Toggle notify",
				PluginConfig::isNotifyEnabled,
				PluginConfig::setNotifyEnabled
		);
	}

	private void addToggleCommand(
			@Nonnull String name,
			@Nonnull String description,
			@Nonnull Predicate<PluginConfig> getter,
			@Nonnull BiConsumer<PluginConfig, Boolean> setter
	) {
		this.addSubCommand(new GenericToggleCommand(name, description, getter, setter));
	}

	private static final class GenericToggleCommand extends AbstractPlayerCommand {

		private final RequiredArg<Boolean> arg;
		private final Predicate<PluginConfig> getter;
		private final BiConsumer<PluginConfig, Boolean> setter;
		private final String featureName;

		GenericToggleCommand(
				@Nonnull String name,
				@Nonnull String description,
				@Nonnull Predicate<PluginConfig> getter,
				@Nonnull BiConsumer<PluginConfig, Boolean> setter
		) {
			super(name, description);
			this.featureName = StringUtil.capitalize(name, '!');
			this.arg = this.withRequiredArg("value", "Enable/Disable " + featureName, ArgTypes.BOOLEAN);
			this.getter = getter;
			this.setter = setter;
		}

		@Override
		protected void execute(
				@Nonnull CommandContext context,
				@Nonnull Store<EntityStore> store,
				@Nonnull Ref<EntityStore> ref,
				@Nonnull PlayerRef playerRef,
				@Nonnull World world
		) {
			boolean newValue = context.get(this.arg);
			PluginConfig config = HytalePlugin.get().getConfig().get();

			setter.accept(config, newValue);
			boolean actualState = getter.test(config);

			String message = featureName + " is now " + (actualState ? "enabled" : "disabled");
			playerRef.sendMessage(Message.raw(message).color(actualState ? Color.GREEN : Color.RED));
		}
	}
}

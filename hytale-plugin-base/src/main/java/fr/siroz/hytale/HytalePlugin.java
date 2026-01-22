package fr.siroz.hytale;

import com.hypixel.hytale.logger.HytaleLogger;
import com.hypixel.hytale.server.core.plugin.JavaPlugin;
import com.hypixel.hytale.server.core.plugin.JavaPluginInit;
import com.hypixel.hytale.server.core.util.Config;
import fr.siroz.hytale.command.BroadcastCommand;
import fr.siroz.hytale.command.HealCommand;
import fr.siroz.hytale.command.MainCommand;
import fr.siroz.hytale.config.PluginConfig;
import fr.siroz.hytale.system.BreakBlockEventSystem;
import fr.siroz.hytale.system.MagnetTickingSystem;
import javax.annotation.Nonnull;

public class HytalePlugin extends JavaPlugin {

	public static final HytaleLogger LOGGER = HytaleLogger.forEnclosingClass();

	private static HytalePlugin instance;
	private final Config<PluginConfig> config;

	public HytalePlugin(@Nonnull JavaPluginInit init) {
		super(init);
		instance = this;
		this.config = this.withConfig("PluginConfig", PluginConfig.CODEC);
	}

	@Override
	protected void setup() {
		super.setup();
		LOGGER.atInfo().log("Loading HytalePlugin (v%s)..", this.getManifest().getVersion().toString());
		// Configuration
		config.save();
		// Commands
		this.getCommandRegistry().registerCommand(new MainCommand());
		this.getCommandRegistry().registerCommand(new BroadcastCommand());
		this.getCommandRegistry().registerCommand(new HealCommand());
		// Systems
		this.getEntityStoreRegistry().registerSystem(new MagnetTickingSystem());
		this.getEntityStoreRegistry().registerSystem(new BreakBlockEventSystem());

		LOGGER.atInfo().log("Loading HytalePlugin successful.");
	}

	public static HytalePlugin get() {
		return instance;
	}

	public Config<PluginConfig> getConfig() {
		return config;
	}
}

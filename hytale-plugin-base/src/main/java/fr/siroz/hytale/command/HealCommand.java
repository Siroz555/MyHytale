package fr.siroz.hytale.command;

import com.hypixel.hytale.codec.validation.Validators;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.command.system.CommandContext;
import com.hypixel.hytale.server.core.command.system.arguments.system.OptionalArg;
import com.hypixel.hytale.server.core.command.system.arguments.types.ArgTypes;
import com.hypixel.hytale.server.core.command.system.basecommands.AbstractTargetPlayerCommand;
import com.hypixel.hytale.server.core.modules.entitystats.EntityStatMap;
import com.hypixel.hytale.server.core.modules.entitystats.EntityStatValue;
import com.hypixel.hytale.server.core.modules.entitystats.asset.DefaultEntityStatTypes;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

public final class HealCommand extends AbstractTargetPlayerCommand {

	private final OptionalArg<Float> amountArg;

	public HealCommand() {
		super("heal", "Heal an target player");
		this.setPermissionGroups("OP");
		this.amountArg = this.withOptionalArg("amount", "Set the amount to heal", ArgTypes.FLOAT)
				.addValidator(Validators.greaterThan(0f));
	}

	@Override
	protected void execute(
			@Nonnull CommandContext context,
			@Nullable Ref<EntityStore> sourceRef,
			@Nonnull Ref<EntityStore> ref,
			@Nonnull PlayerRef playerRef,
			@Nonnull World world,
			@Nonnull Store<EntityStore> store
	) {

		EntityStatMap stats = store.getComponent(ref, EntityStatMap.getComponentType());
		if (stats == null) {
			context.sendMessage(Message.raw("This target cant be healed"));
			return;
		}

		int healthIndex = DefaultEntityStatTypes.getHealth();
		EntityStatValue health = stats.get(healthIndex);
		if (health == null) {
			context.sendMessage(Message.raw("This target cant be healed"));
			return;
		}

		Float amount = this.amountArg.get(context);
		float healAmount; // clamp
		if (amount == null) {
			healAmount = health.getMax() - health.getMin();
		} else {
			healAmount = amount;
		}

		stats.addStatValue(healthIndex, healAmount);
		playerRef.sendMessage(Message.raw("Healed!"));
	}
}
